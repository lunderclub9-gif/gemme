package com.example.game

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppScreen {
    CINEMATIC,
    MAIN_MENU,
    CHAPTER_SELECT,
    BRIEFING,
    MISSION,
    AFTERMATH,
    PROFILE,
    SETTINGS,
    ACHIEVEMENTS,
    LOADOUT,
    INVENTORY,
    ENDING_GALLERY,
}

data class MissionOutcome(
    val victory: Boolean,
    val chapter: Int,
    val title: String,
    val reward: MissionReward? = null,
    val aftermath: List<CampaignLine> = emptyList(),
    val decision: CampaignDecision? = null,
    val decisionChosen: String? = null,
    val decisionSummary: String = "",
    val ending: RiftCampaign.CampaignEnding? = null,
    val defeatReason: String = "",
    val nextChapter: Int? = null,
    val isFinale: Boolean = false,
    val newAchievements: List<Achievement> = emptyList(),
    val endlessResult: EndlessRunResult? = null,
)

data class UiState(
    val screen: AppScreen = AppScreen.MAIN_MENU,
    val hud: GameHudSnapshot = GameHudSnapshot(),
    val campaign: CampaignSave = CampaignSave(),
    val endless: EndlessSave = EndlessSave(),
    val settings: GameSettings = GameSettings(),
    val achievements: List<Achievement> = Achievements.evaluate(CampaignSave(), EndlessSave()),
    val selectedChapter: Int = 1,
    val briefingLineIndex: Int = 0,
    val activeFieldLine: CampaignLine? = null,
    val pendingTutorial: Boolean = false,
    val outcome: MissionOutcome? = null,
    val showNewCampaignConfirm: Boolean = false,
    val notice: String? = null,
    val hapticTick: Int = 0,
    val version: String = "1.0",
    val cinematicCue: CinematicCue? = null,
    val cinematicPaused: Boolean = false,
    val cinematicReturnsToMenu: Boolean = false,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val repository = SaveRepository(application.filesDir)
    private val audio = RetroAudioEngine()
    private val cinematicAudio = CinematicAudioEngine()
    private val adGate: AdGate = DisabledAdGate

    private val campaignLoad = repository.loadCampaign()
    private val endlessLoad = repository.loadEndless()
    private val settingsLoad = repository.loadSettings()

    private var campaign: CampaignSave = migrateLegacy(campaignLoad.data)
    private var endless: EndlessSave = endlessLoad.data
    private var settings: GameSettings = settingsLoad.data

    val engine: GameEngine = GameEngine(onSoundEvent = ::handleSoundEvent).apply {
        highScore = endless.highScore
    }

    // Input state
    private var touchMoveX: Float = 0f
    private var touchJumpHeld: Boolean = false
    private var touchCrouchHeld: Boolean = false
    private var touchShootHeld: Boolean = false
    private var keyLeft: Boolean = false
    private var keyRight: Boolean = false
    private var keyJumpHeld: Boolean = false
    private var keyCrouchHeld: Boolean = false
    private var keyShootHeld: Boolean = false
    private var touchEchoHeld: Boolean = false
    private var keyEchoHeld: Boolean = false
    private var queuedJumpPress: Boolean = false

    private var fieldLineTimer: Float = 0f
    private var lastSeenCheckpointVersion: Int = 0
    private var lastHudHp: Int = GameConstants.PLAYER_MAX_HP
    private var pendingVolley: Int = 0
    private var cinematicLifecyclePaused: Boolean = false

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    var frameVersion by mutableLongStateOf(0L)
        private set

    /** Playback position of the opening cinematic. Rendered directly by the canvas. */
    var cinematicTime by mutableFloatStateOf(0f)
        private set

    init {
        val s = _uiState.value.settings
        audio.setVolumes(s.musicVolume, s.sfxVolume)
        audio.setMuted(s.muted)
        engine.setSoldierProgress(campaign.soldier)
        engine.screenShakeEnabled = s.screenShake
        engine.highQuality = s.highQuality
        if (_uiState.value.screen == AppScreen.CINEMATIC) startCinematicAudio()
    }

    private fun buildInitialState(): UiState {
        val savedSettings = settingsLoad.data
        val savedEndless = endlessLoad.data
        val savedCampaign = migrateLegacy(campaignLoad.data)
        val sync = Achievements.sync(savedCampaign, savedEndless)
        if (sync.first != savedCampaign) {
            campaign = sync.first
            repository.saveCampaign(campaign)
        }
        val initialHud = engine.getHudSnapshot(muted = savedSettings.muted)
        // First launch of a new install opens with the cinematic introduction.
        val showIntro = !savedSettings.introSeen && !savedCampaign.started
        return UiState(
            screen = if (showIntro) AppScreen.CINEMATIC else AppScreen.MAIN_MENU,
            hud = initialHud,
            campaign = campaign,
            endless = savedEndless,
            settings = savedSettings,
            achievements = Achievements.evaluate(campaign, savedEndless),
            version = appVersion(),
            cinematicCue = if (showIntro) CinematicScript.cueAt(0f) else null,
        )
    }

    /** One-time migration of SharedPreferences data from the earlier build. */
    private fun migrateLegacy(loaded: CampaignSave): CampaignSave {
        if (prefs.getBoolean(KEY_MIGRATED, false)) return loaded
        prefs.edit().putBoolean(KEY_MIGRATED, true).apply()
        var updated = loaded
        if (loaded.soldier == SoldierProgress()) {
            val legacySoldier = SoldierProgress(
                xp = prefs.getInt("soldier_xp", 0),
                level = prefs.getInt("soldier_level", 1),
                points = prefs.getInt("soldier_points", 0),
                vitality = prefs.getInt("soldier_vitality", 0),
                weapon = prefs.getInt("soldier_weapon", 0),
                tactics = prefs.getInt("soldier_tactics", 0),
            )
            if (legacySoldier != SoldierProgress()) {
                updated = updated.copy(soldier = legacySoldier).sanitized()
                repository.saveCampaign(updated)
            }
        }
        var legacyEndless = endlessLoad.data
        val legacyHigh = prefs.getInt("high_score", 0)
        if (legacyHigh > legacyEndless.highScore) {
            legacyEndless = legacyEndless.copy(highScore = legacyHigh)
            repository.saveEndless(legacyEndless)
        }
        endless = legacyEndless
        if (prefs.getBoolean("muted", false) && settingsLoad.data.muted.not()) {
            settings = settingsLoad.data.copy(muted = true)
            repository.saveSettings(settings)
        }
        return updated
    }

    private fun appVersion(): String = try {
        getApplication<Application>().packageManager.getPackageInfo(getApplication<Application>().packageName, 0).versionName ?: "1.0"
    } catch (_: Exception) {
        "1.0"
    }

    // ---------------------------------------------------------------------
    // Sound and persistence helpers
    // ---------------------------------------------------------------------

    private fun handleSoundEvent(event: SoundEvent) {
        audio.play(event)
        if (event == SoundEvent.VICTORY || event == SoundEvent.GAME_OVER) {
            audio.setMusicEnabled(false)
        }
    }

    private fun persistCampaign() {
        repository.saveCampaign(campaign)
    }

    private fun persistSettings() {
        repository.saveSettings(settings)
    }

    private fun persistEndless() {
        repository.saveEndless(endless)
    }

    private fun syncAchievements(): List<Achievement> {
        val (updated, newly) = Achievements.sync(campaign, endless)
        if (updated != campaign) {
            campaign = updated
            persistCampaign()
        }
        return newly
    }

    private fun updateState(transform: (UiState) -> UiState) {
        val current = _uiState.value
        val next = transform(current)
        if (next != current) _uiState.value = next
    }

    private fun refreshFromMemory(extra: (UiState) -> UiState = { it }) {
        val sync = Achievements.sync(campaign, endless)
        if (sync.first != campaign) {
            campaign = sync.first
            persistCampaign()
        }
        val hud = engine.getHudSnapshot(muted = settings.muted)
        val next = _uiState.value.copy(
            hud = hud,
            campaign = campaign,
            endless = endless,
            settings = settings,
            achievements = Achievements.evaluate(campaign, endless),
        )
        _uiState.value = extra(next)
    }

    /** Saves the latest safe checkpoint from the active campaign mission. */
    private fun persistCheckpoint() {
        if (engine.mode != GameMode.CAMPAIGN) return
        if (engine.scene != GameScene.DESERT_LEVEL) return
        if (!engine.player.alive) return
        drainEvidence()
        val cp = engine.currentCheckpoint()
        campaign = campaign.copy(
            started = true,
            chapter = engine.chapter,
            checkpointX = cp.x,
            checkpointHp = cp.hp,
            checkpointScore = cp.score,
            checkpointKills = cp.kills,
        )
        persistCampaign()
        updateState { it.copy(campaign = campaign) }
    }

    private fun drainEvidence() {
        if (engine.collectedEvidence.isEmpty()) return
        val newOnes = engine.collectedEvidence.toList()
        engine.collectedEvidence.clear()
        val updated = campaign.evidence + newOnes
        if (updated != campaign.evidence) {
            campaign = campaign.copy(evidence = updated, started = true)
            persistCampaign()
            updateState { it.copy(campaign = campaign) }
        }
    }

    // ---------------------------------------------------------------------
    // Main menu and navigation
    // ---------------------------------------------------------------------

    private fun isAtChapterStart(save: CampaignSave): Boolean =
        save.checkpointX <= 165f && save.checkpointScore == 0 && save.checkpointKills == 0

    fun onContinueCampaign() {
        val save = campaign
        if (!save.started) {
            openBriefing(1)
            return
        }
        val chapter = save.chapter.coerceIn(1, RiftCampaign.CHAPTER_COUNT)
        if (isAtChapterStart(save)) {
            openBriefing(chapter)
        } else {
            startMission(chapter, save.toCheckpoint())
        }
    }

    private fun cinematicGain(s: GameSettings = settings): Float = CinematicAudioEngine.gainFor(s)

    private fun startCinematicAudio() {
        audio.setMusicEnabled(false)
        audio.setMusicTheme(0)
        cinematicTime = 0f
        cinematicLifecyclePaused = false
        cinematicAudio.start({ cinematicTime }, cinematicGain())
    }

    private fun beginCinematic(returnsToMenu: Boolean) {
        if (_uiState.value.screen == AppScreen.CINEMATIC) return
        startCinematicAudio()
        refreshFromMemory {
            it.copy(
                screen = AppScreen.CINEMATIC,
                cinematicPaused = false,
                cinematicReturnsToMenu = returnsToMenu,
                cinematicCue = CinematicScript.cueAt(0f),
                showNewCampaignConfirm = false,
                pendingTutorial = false,
                activeFieldLine = null,
                outcome = null,
            )
        }
    }

    /** Replays the opening cinematic from the main menu. */
    fun onOpenCinematic() {
        if (_uiState.value.screen != AppScreen.MAIN_MENU) return
        audio.play(SoundEvent.MENU_CLICK)
        beginCinematic(returnsToMenu = true)
    }

    fun onSkipCinematic() {
        if (_uiState.value.screen != AppScreen.CINEMATIC) return
        audio.play(SoundEvent.MENU_CLICK)
        finishCinematic()
    }

    private fun finishCinematic() {
        if (_uiState.value.screen != AppScreen.CINEMATIC) return
        val toMenu = _uiState.value.cinematicReturnsToMenu
        cinematicLifecyclePaused = false
        cinematicAudio.stop()
        if (!settings.introSeen) {
            settings = settings.copy(introSeen = true)
            persistSettings()
        }
        if (toMenu) {
            refreshFromMemory {
                it.copy(
                    screen = AppScreen.MAIN_MENU,
                    cinematicPaused = false,
                    cinematicReturnsToMenu = false,
                    cinematicCue = null,
                )
            }
        } else {
            refreshFromMemory()
            openBriefing(1)
        }
    }

    fun onToggleCinematicPause() {
        if (_uiState.value.screen != AppScreen.CINEMATIC) return
        val paused = !_uiState.value.cinematicPaused
        updateState { it.copy(cinematicPaused = paused) }
        if (paused) cinematicAudio.pause() else if (!cinematicLifecyclePaused) cinematicAudio.resume()
    }

    fun onRequestNewCampaign() {
        if (!campaign.started) {
            if (!settings.introSeen) beginCinematic(returnsToMenu = false) else confirmNewCampaign()
        } else {
            updateState { it.copy(showNewCampaignConfirm = true) }
        }
    }

    fun onCancelNewCampaign() {
        updateState { it.copy(showNewCampaignConfirm = false) }
    }

    fun onConfirmNewCampaign() {
        confirmNewCampaign()
    }

    private fun confirmNewCampaign() {
        campaign = CampaignSave(started = true, achievements = campaign.achievements)
        persistCampaign()
        audio.play(SoundEvent.MENU_CLICK)
        updateState { it.copy(showNewCampaignConfirm = false) }
        if (!settings.introSeen) beginCinematic(returnsToMenu = false) else openBriefing(1)
    }

    fun onOpenChapterSelect() {
        audio.play(SoundEvent.MENU_CLICK)
        updateState { it.copy(screen = AppScreen.CHAPTER_SELECT, showNewCampaignConfirm = false) }
    }

    fun onSelectChapter(chapter: Int) {
        if (!RiftCampaign.isChapterUnlocked(chapter, campaign.completedChapters)) return
        audio.play(SoundEvent.MENU_CLICK)
        openBriefing(chapter)
    }

    private fun openBriefing(chapter: Int) {
        val safe = chapter.coerceIn(1, RiftCampaign.CHAPTER_COUNT)
        audio.setMusicEnabled(false)
        audio.play(SoundEvent.RADIO_BEEP)
        _uiState.value = _uiState.value.copy(
            screen = AppScreen.BRIEFING,
            selectedChapter = safe,
            briefingLineIndex = 0,
            outcome = null,
            showNewCampaignConfirm = false,
            pendingTutorial = false,
            activeFieldLine = null,
            cinematicCue = null,
            cinematicPaused = false,
            cinematicReturnsToMenu = false,
        )
    }

    fun onBriefingNext() {
        val current = _uiState.value
        if (current.screen != AppScreen.BRIEFING) return
        val mission = RiftCampaign.mission(current.selectedChapter) ?: return
        if (current.briefingLineIndex < mission.dialogue.lastIndex) {
            audio.play(SoundEvent.MENU_CLICK)
            updateState { it.copy(briefingLineIndex = current.briefingLineIndex + 1) }
        } else {
            startMission(current.selectedChapter, null)
        }
    }

    fun onBriefingBack() {
        audio.play(SoundEvent.UI_BACK)
        updateState { it.copy(screen = AppScreen.MAIN_MENU) }
    }

    private fun CampaignSave.toCheckpoint(): CheckpointSnapshot = CheckpointSnapshot(
        chapter = chapter,
        x = checkpointX,
        hp = clampedCheckpointHp(),
        score = checkpointScore,
        kills = checkpointKills,
    )

    private fun startMission(chapter: Int, checkpoint: CheckpointSnapshot?) {
        val safeChapter = chapter.coerceIn(1, RiftCampaign.CHAPTER_COUNT)
        val m = RiftCampaign.mission(safeChapter) ?: return
        resetTransientInputs()
        engine.setSoldierProgress(campaign.soldier)
        engine.screenShakeEnabled = settings.screenShake
        engine.highQuality = settings.highQuality
        engine.highScore = 0
        engine.startCampaign(safeChapter, checkpoint)
        lastSeenCheckpointVersion = engine.checkpointVersion
        lastHudHp = engine.player.hp
        fieldLineTimer = 0f
        pendingVolley = 0

        val isFreshChapterStart = checkpoint == null || checkpoint.x <= 165f
        if (isFreshChapterStart) {
            campaign = campaign.copy(
                started = true,
                chapter = safeChapter,
                checkpointX = 150f,
                checkpointHp = engine.player.maxHp,
                checkpointScore = 0,
                checkpointKills = 0,
            )
        } else {
            campaign = campaign.copy(started = true, chapter = safeChapter)
        }
        persistCampaign()

        val tutorialNeeded = !settings.tutorialSeen && safeChapter == 1
        if (tutorialNeeded) engine.setPaused(true)
        audio.setMusicTheme(themeForMission(m))
        audio.setMusicEnabled(!tutorialNeeded)
        updateState {
            it.copy(
                screen = AppScreen.MISSION,
                selectedChapter = safeChapter,
                pendingTutorial = tutorialNeeded,
                activeFieldLine = null,
                outcome = null,
                showNewCampaignConfirm = false,
                hapticTick = it.hapticTick,
            )
        }
        refreshFromMemory()
    }

    private fun themeForMission(m: CampaignMission): Int = when (m.palette.motif) {
        StageMotif.FROZEN -> 1
        StageMotif.LAB -> 2
        StageMotif.RIFT -> if (m.number >= 11) 1 else 2
        else -> 0
    }

    // ---------------------------------------------------------------------
    // In-mission controls
    // ---------------------------------------------------------------------

    fun onTutorialDismiss() {
        if (!_uiState.value.pendingTutorial) return
        settings = settings.copy(tutorialSeen = true)
        persistSettings()
        audio.play(SoundEvent.MENU_CLICK)
        engine.setPaused(false)
        audio.setMusicEnabled(true)
        updateState { it.copy(pendingTutorial = false) }
        refreshFromMemory()
    }

    fun onTogglePause() {
        if (_uiState.value.screen != AppScreen.MISSION) return
        if (_uiState.value.pendingTutorial) return
        engine.togglePause()
        if (engine.paused) {
            if (engine.mode == GameMode.CAMPAIGN) persistCheckpoint()
            audio.setMusicEnabled(false)
        } else {
            audio.setMusicEnabled(true)
        }
        refreshFromMemory()
    }

    fun onRetryFromCheckpoint() {
        if (engine.mode != GameMode.CAMPAIGN) return
        resetTransientInputs()
        startMission(campaign.chapter, campaign.toCheckpoint())
    }

    fun onRestartChapter() {
        if (engine.mode != GameMode.CAMPAIGN) {
            onRestartEndless()
            return
        }
        startMission(campaign.chapter, null)
    }

    fun onEndlessStart() {
        resetTransientInputs()
        engine.setSoldierProgress(campaign.soldier)
        engine.screenShakeEnabled = settings.screenShake
        engine.highQuality = settings.highQuality
        engine.highScore = endless.highScore
        engine.startEndless()
        lastHudHp = engine.player.hp
        fieldLineTimer = 0f
        pendingVolley = 0
        audio.setMusicTheme(3)
        audio.setMusicEnabled(true)
        updateState {
            it.copy(
                screen = AppScreen.MISSION,
                pendingTutorial = false,
                activeFieldLine = null,
                outcome = null,
                showNewCampaignConfirm = false,
            )
        }
        refreshFromMemory()
    }

    fun onRestartEndless() {
        if (engine.mode == GameMode.ENDLESS) onEndlessStart()
    }

    fun onQuitToMenu() {
        if (_uiState.value.screen == AppScreen.MISSION) {
            if (engine.mode == GameMode.ENDLESS && engine.scene == GameScene.DESERT_LEVEL) {
                recordEndlessRun(quit = true)
            } else if (engine.mode == GameMode.CAMPAIGN) {
                persistCheckpoint()
            }
        }
        audio.setMusicEnabled(false)
        audio.setMusicTheme(0)
        engine.returnToMainMenu()
        resetTransientInputs()
        updateState {
            it.copy(
                screen = AppScreen.MAIN_MENU,
                pendingTutorial = false,
                activeFieldLine = null,
                outcome = null,
                showNewCampaignConfirm = false,
            )
        }
        refreshFromMemory()
    }

    fun onAppPaused() {
        if (_uiState.value.screen == AppScreen.CINEMATIC) {
            cinematicLifecyclePaused = true
            cinematicAudio.pause()
            persistSettings()
            return
        }
        if (engine.scene == GameScene.DESERT_LEVEL) {
            if (!engine.paused) engine.setPaused(true)
            if (engine.mode == GameMode.CAMPAIGN) persistCheckpoint()
        }
        persistSettings()
        audio.setMusicEnabled(false)
        refreshFromMemory()
    }

    fun onAppResumed() {
        val s = _uiState.value
        if (s.screen == AppScreen.CINEMATIC) {
            val wasPaused = cinematicLifecyclePaused
            cinematicLifecyclePaused = false
            if (wasPaused && !s.cinematicPaused) cinematicAudio.resume()
            return
        }
        if (s.screen == AppScreen.MISSION && engine.scene == GameScene.DESERT_LEVEL && !engine.paused) {
            audio.setMusicEnabled(true)
        }
    }

    fun onToggleMute() {
        val newMuted = !settings.muted
        settings = settings.copy(muted = newMuted)
        audio.setMuted(newMuted)
        cinematicAudio.setGain(cinematicGain(settings))
        persistSettings()
        refreshFromMemory()
    }

    // ---------------------------------------------------------------------
    // Profile, upgrades, settings, achievements
    // ---------------------------------------------------------------------

    fun onOpenProfile() {
        audio.play(SoundEvent.MENU_CLICK)
        updateState { it.copy(screen = AppScreen.PROFILE) }
    }

    fun onCloseProfile() {
        audio.play(SoundEvent.UI_BACK)
        updateState { it.copy(screen = AppScreen.MAIN_MENU) }
    }

    fun onUpgradeSoldier(stat: String) {
        val updated = campaign.soldier.upgrade(stat)
        if (updated == campaign.soldier) return
        campaign = campaign.copy(soldier = updated)
        engine.setSoldierProgress(updated)
        persistCampaign()
        audio.play(SoundEvent.UPGRADE)
        syncAchievements()
        refreshFromMemory()
    }

    fun onOpenSettings() {
        audio.play(SoundEvent.MENU_CLICK)
        updateState { it.copy(screen = AppScreen.SETTINGS) }
    }

    fun onCloseSettings() {
        audio.play(SoundEvent.UI_BACK)
        updateState { it.copy(screen = AppScreen.MAIN_MENU) }
    }

    fun onSettingsChange(newSettings: GameSettings) {
        val clean = newSettings.sanitized()
        if (clean == settings) return
        settings = clean
        audio.setVolumes(clean.musicVolume, clean.sfxVolume)
        audio.setMuted(clean.muted)
        cinematicAudio.setGain(cinematicGain(clean))
        engine.screenShakeEnabled = clean.screenShake
        engine.highQuality = clean.highQuality
        persistSettings()
        refreshFromMemory()
    }

    fun onOpenAchievements() {
        audio.play(SoundEvent.MENU_CLICK)
        updateState { it.copy(screen = AppScreen.ACHIEVEMENTS) }
    }

    fun onCloseAchievements() {
        audio.play(SoundEvent.UI_BACK)
        updateState { it.copy(screen = AppScreen.MAIN_MENU) }
    }

    fun onOpenLoadout() {
        audio.play(SoundEvent.MENU_CLICK)
        updateState { it.copy(screen = AppScreen.LOADOUT) }
    }

    fun onCloseLoadout() {
        audio.play(SoundEvent.UI_BACK)
        updateState { it.copy(screen = AppScreen.MAIN_MENU) }
    }

    fun onOpenInventory() {
        audio.play(SoundEvent.MENU_CLICK)
        updateState { it.copy(screen = AppScreen.INVENTORY) }
    }

    fun onCloseInventory() {
        audio.play(SoundEvent.UI_BACK)
        updateState { it.copy(screen = AppScreen.MAIN_MENU) }
    }

    fun onOpenEndingGallery() {
        audio.play(SoundEvent.MENU_CLICK)
        updateState { it.copy(screen = AppScreen.ENDING_GALLERY) }
    }

    fun onCloseEndingGallery() {
        audio.play(SoundEvent.UI_BACK)
        updateState { it.copy(screen = AppScreen.MAIN_MENU) }
    }

    fun onDismissNotice() {
        updateState { it.copy(notice = null) }
    }

    // ---------------------------------------------------------------------
    // Outcome, decisions, victory and defeat
    // ---------------------------------------------------------------------

    fun onChooseDecision(optionId: String) {
        val outcome = _uiState.value.outcome ?: return
        val decision = outcome.decision ?: return
        if (outcome.decisionChosen != null) return
        if (optionId != decision.optionA.id && optionId != decision.optionB.id) return
        val consequence = RiftCampaign.decisionOutcome(decision.id, optionId)
        campaign = campaign.copy(
            decisions = campaign.decisions + (decision.id to optionId),
            rescued = campaign.rescued + consequence.addRescued,
            evidence = campaign.evidence + consequence.addEvidence,
        )
        var ending = outcome.ending
        if (decision.id == "ch12_final") {
            val resolved = RiftCampaign.resolveEnding(
                decisions = campaign.decisions,
                evidenceCount = campaign.evidence.size,
                rescued = campaign.rescued,
                allChaptersComplete = campaign.allComplete,
                aftertraceCount = campaign.aftertraceEvents.size,
                worldState = campaign.aftertraceEvents,
            )
            ending = resolved
            campaign = campaign.copy(endingId = resolved.id, endingTitle = resolved.title)
        }
        persistCampaign()
        audio.play(SoundEvent.MENU_CLICK)
        val newly = syncAchievements()
        val updatedOutcome = outcome.copy(
            decisionChosen = optionId,
            decisionSummary = consequence.summary,
            ending = ending,
            newAchievements = (outcome.newAchievements + newly).distinctBy { it.id },
        )
        refreshFromMemory { it.copy(outcome = updatedOutcome) }
    }

    fun onOutcomeContinue() {
        val outcome = _uiState.value.outcome ?: return
        if (!outcome.victory) {
            onQuitToMenu()
            return
        }
        if (outcome.decision != null && outcome.decisionChosen == null) return
        val next = outcome.nextChapter
        if (next != null) {
            openBriefing(next)
        } else {
            onQuitToMenu()
        }
    }

    fun onOutcomeChapterSelect() {
        engine.returnToMainMenu()
        audio.setMusicEnabled(false)
        audio.setMusicTheme(0)
        updateState { it.copy(screen = AppScreen.CHAPTER_SELECT, outcome = null, activeFieldLine = null) }
        refreshFromMemory()
    }

    fun onOutcomeProfile() {
        engine.returnToMainMenu()
        audio.setMusicEnabled(false)
        updateState { it.copy(screen = AppScreen.PROFILE, outcome = null, activeFieldLine = null) }
        refreshFromMemory()
    }

    private fun onChapterVictory() {
        val ch = engine.chapter
        val m = RiftCampaign.mission(ch) ?: return
        drainEvidence()
        val evidenceThisChapter = m.evidence.count { it.id in campaign.evidence }
        val perfect = engine.damageTakenThisRun == 0
        val xpReward = m.xpReward + evidenceThisChapter * 15
        val bonusPoints = if (perfect) 1 else 0
        val after = campaign.soldier.addMissionReward(xpReward, bonusPoints)
        val reward = MissionReward(
            chapter = ch,
            xpAwarded = xpReward,
            evidenceFound = evidenceThisChapter,
            evidenceTotal = m.evidence.size,
            bonusPoints = bonusPoints,
            xpBonus = evidenceThisChapter * 15,
            perfect = perfect,
            newLevel = after.level,
            pointsAfter = after.points,
        )
        val next = RiftCampaign.nextChapter(ch)
        val completed = campaign.completedChapters + ch
        val maxHp = GameConstants.PLAYER_MAX_HP + after.vitalityBonusHp
        campaign = campaign.copy(
            started = true,
            chapter = next ?: ch,
            checkpointX = 150f,
            checkpointHp = maxHp,
            checkpointScore = 0,
            checkpointKills = 0,
            completedChapters = completed,
            unlockedChapters = (campaign.unlockedChapters + ch + listOfNotNull(next))
                .filter { it in 1..RiftCampaign.CHAPTER_COUNT }.toSet(),
            soldier = after,
            missionsCompleted = campaign.missionsCompleted + 1,
            enemiesDefeated = campaign.enemiesDefeated + engine.kills.coerceAtLeast(0),
            perfectExtractions = campaign.perfectExtractions + (if (perfect) 1 else 0),
            totalScore = campaign.totalScore + engine.score.coerceAtLeast(0),
        )
        val newly = syncAchievements()
        persistCampaign()
        adGate.onChapterCompleted(completed.size, System.currentTimeMillis())
        val ending = if (next == null && m.decision == null) {
            RiftCampaign.resolveEnding(campaign.decisions, campaign.evidence.size, campaign.rescued, campaign.allComplete, aftertraceCount = campaign.aftertraceEvents.size, worldState = campaign.aftertraceEvents)
        } else null
        val outcome = MissionOutcome(
            victory = true,
            chapter = ch,
            title = m.title,
            reward = reward,
            aftermath = m.aftermath,
            decision = m.decision,
            nextChapter = next,
            isFinale = next == null,
            newAchievements = newly,
            ending = ending,
        )
        refreshFromMemory {
            it.copy(
                screen = AppScreen.AFTERMATH,
                outcome = outcome,
                activeFieldLine = null,
                pendingTutorial = false,
            )
        }
    }

    private fun onCampaignDefeat() {
        campaign = campaign.copy(campaignDeaths = campaign.campaignDeaths + 1)
        persistCampaign()
        val outcome = MissionOutcome(
            victory = false,
            chapter = engine.chapter,
            title = engine.mission.title,
            defeatReason = engine.defeatReason.ifBlank { "ELIAS VOSS DOWN" },
        )
        refreshFromMemory { it.copy(outcome = outcome, activeFieldLine = null) }
    }

    private fun recordEndlessRun(quit: Boolean) {
        if (engine.mode != GameMode.ENDLESS) return
        val score = engine.score
        val wave = engine.wave
        val time = engine.survivalSeconds
        val kills = engine.kills
        if (score == 0 && wave == 0 && kills == 0 && time < 1f) return
        val before = endless
        endless = before.recordRun(score, wave, time, kills).sanitized()
        persistEndless()
        val newly = syncAchievements()
        if (quit) {
            refreshFromMemory()
            return
        }
        val result = EndlessRunResult(
            score = score,
            wave = wave,
            timeSeconds = time,
            kills = kills,
            isNewBestScore = score > before.highScore,
            isNewBestWave = wave > before.bestWave,
            isNewBestTime = time > before.bestTimeSeconds,
        )
        val outcome = MissionOutcome(
            victory = false,
            chapter = 0,
            title = "ENDLESS SURVIVAL",
            defeatReason = engine.defeatReason.ifBlank { "OVERRUN" },
            endlessResult = result,
            newAchievements = newly,
        )
        refreshFromMemory { it.copy(outcome = outcome) }
    }

    // ---------------------------------------------------------------------
    // Frame update
    // ---------------------------------------------------------------------

    fun onJoystickMove(dx: Float) {
        touchMoveX = dx.coerceIn(-1f, 1f)
    }

    fun onJumpButtonChanged(pressed: Boolean) {
        if (pressed && !touchJumpHeld) queuedJumpPress = true
        touchJumpHeld = pressed
    }

    fun onCrouchButtonChanged(pressed: Boolean) {
        touchCrouchHeld = pressed
    }

    fun onShootButtonChanged(pressed: Boolean) {
        touchShootHeld = pressed
    }

    fun onEchoButtonChanged(pressed: Boolean) {
        touchEchoHeld = pressed
    }

    fun onWeaponSwitchPressed() {
        engine.switchWeapon()
    }

    fun onMedkitPressed() {
        engine.useMedkit()
    }

    fun onMinePressed() {
        engine.plantMine()
    }

    fun onDronePressed() {
        engine.deployReconDrone()
    }

    fun onShieldPressed() {
        engine.activateShield()
    }

    fun onKeyState(key: KeyControl, pressed: Boolean) {
        when (key) {
            KeyControl.LEFT -> keyLeft = pressed
            KeyControl.RIGHT -> keyRight = pressed
            KeyControl.JUMP -> {
                if (pressed && !keyJumpHeld) queuedJumpPress = true
                keyJumpHeld = pressed
            }
            KeyControl.CROUCH -> keyCrouchHeld = pressed
            KeyControl.SHOOT -> keyShootHeld = pressed
            KeyControl.ECHO -> keyEchoHeld = pressed
        }
    }

    fun tickFrame(dtSeconds: Float) {
        val state = _uiState.value
        if (state.screen == AppScreen.CINEMATIC) {
            if (!state.cinematicPaused && !cinematicLifecyclePaused) {
                val total = CinematicScript.TOTAL_DURATION
                val next = (cinematicTime + dtSeconds).coerceAtMost(total)
                cinematicTime = next
                val cue = CinematicScript.cueAt(next)
                if (cue != state.cinematicCue) updateState { it.copy(cinematicCue = cue) }
                if (next >= total) finishCinematic()
            }
            return
        }
        if (state.screen != AppScreen.MISSION) return

        val keyMoveX = (if (keyRight) 1f else 0f) - (if (keyLeft) 1f else 0f)
        val combinedMoveX = if (kotlin.math.abs(touchMoveX) > 0.05f) touchMoveX else keyMoveX
        val input = PlayerInput(
            moveX = combinedMoveX,
            jumpHeld = touchJumpHeld || keyJumpHeld,
            jumpJustPressed = queuedJumpPress,
            crouchHeld = touchCrouchHeld || keyCrouchHeld,
            shootHeld = touchShootHeld || keyShootHeld,
            echoHeld = touchEchoHeld || keyEchoHeld,
        )
        queuedJumpPress = false

        val prevScene = engine.scene
        val prevHp = engine.player.hp

        engine.update(dtSeconds, input)
        frameVersion += 1L

        if (engine.pendingFieldLines.isNotEmpty()) {
            if (fieldLineTimer <= 0f) {
                val line = engine.pendingFieldLines.removeFirst()
                fieldLineTimer = 4.4f
                updateState { it.copy(activeFieldLine = line) }
            }
        } else if (fieldLineTimer > 0f) {
            fieldLineTimer -= dtSeconds
            if (fieldLineTimer <= 0f) {
                updateState { it.copy(activeFieldLine = null) }
            }
        }
        if (engine.mode == GameMode.CAMPAIGN) {
            drainEvidence()
            if (engine.checkpointVersion != lastSeenCheckpointVersion && engine.scene == GameScene.DESERT_LEVEL) {
                lastSeenCheckpointVersion = engine.checkpointVersion
                persistCheckpoint()
            }
        }

        if (prevScene == GameScene.DESERT_LEVEL && engine.scene == GameScene.VICTORY && engine.mode == GameMode.CAMPAIGN) {
            onChapterVictory()
        } else if (prevScene == GameScene.DESERT_LEVEL && engine.scene == GameScene.GAME_OVER) {
            if (engine.mode == GameMode.ENDLESS) recordEndlessRun(quit = false) else onCampaignDefeat()
        }

        val nextHud = engine.getHudSnapshot(muted = settings.muted)
        var haptic = _uiState.value.hapticTick
        if (engine.player.hp < prevHp && settings.haptics) {
            haptic += 1
            pendingVolley = haptic
        }
        val current = _uiState.value
        val hapticChanged = haptic != current.hapticTick
        val hud = if (hapticChanged) nextHud.copy(hapticTick = haptic) else nextHud
        if (hapticChanged || hudDiffers(current.hud, hud)) {
            _uiState.value = current.copy(hud = hud, hapticTick = haptic)
        }
    }

    private fun hudDiffers(a: GameHudSnapshot, b: GameHudSnapshot): Boolean =
        a.scene != b.scene || a.mode != b.mode || a.paused != b.paused ||
            a.score != b.score || a.hp != b.hp || a.maxHp != b.maxHp || a.kills != b.kills ||
            a.scene != b.scene || a.isNewRecord != b.isNewRecord || a.highScore != b.highScore ||
            a.chapterNumber != b.chapterNumber || a.objectiveDetail != b.objectiveDetail ||
            a.objectiveComplete != b.objectiveComplete || a.bossVisible != b.bossVisible ||
            a.bossHp != b.bossHp || a.bossName != b.bossName || a.wave != b.wave ||
            a.waveBreak != b.waveBreak || a.showEscort != b.showEscort || a.escortHp != b.escortHp ||
            a.distanceMeters != b.distanceMeters || a.muted != b.muted ||
            kotlin.math.abs(a.displayedHp - b.displayedHp) > 0.4f ||
            kotlin.math.abs(a.progress - b.progress) > 0.008f ||
            kotlin.math.abs(a.objectiveProgress - b.objectiveProgress) > 0.008f ||
            a.echoActive != b.echoActive || a.echoReady != b.echoReady ||
            a.echoAdaptStacks != b.echoAdaptStacks ||
            kotlin.math.abs(a.echoCharge - b.echoCharge) > 0.5f ||
            kotlin.math.abs(a.echoTimeLeft - b.echoTimeLeft) > 0.05f

    // ---------------------------------------------------------------------
    // Back handling and lifecycle
    // ---------------------------------------------------------------------

    /** Returns true when the back action was consumed. */
    fun onBackPressed(): Boolean {
        val s = _uiState.value
        return when (s.screen) {
            AppScreen.CINEMATIC -> {
                if (s.cinematicPaused) onToggleCinematicPause() else onSkipCinematic()
                true
            }
            AppScreen.MAIN_MENU -> {
                if (s.showNewCampaignConfirm) {
                    onCancelNewCampaign()
                    true
                } else false
            }
            AppScreen.MISSION -> {
                when {
                    s.pendingTutorial -> { onTutorialDismiss(); true }
                    s.outcome?.endlessResult != null -> { onQuitToMenu(); true }
                    engine.scene == GameScene.GAME_OVER || engine.scene == GameScene.VICTORY -> { onQuitToMenu(); true }
                    else -> { onTogglePause(); true }
                }
            }
            AppScreen.BRIEFING -> { onBriefingBack(); true }
            AppScreen.AFTERMATH -> { onQuitToMenu(); true }
            AppScreen.CHAPTER_SELECT -> {
                audio.play(SoundEvent.UI_BACK)
                updateState { it.copy(screen = AppScreen.MAIN_MENU) }
                true
            }
            AppScreen.PROFILE -> { onCloseProfile(); true }
            AppScreen.SETTINGS -> { onCloseSettings(); true }
            AppScreen.ACHIEVEMENTS -> { onCloseAchievements(); true }
            AppScreen.LOADOUT -> { onCloseLoadout(); true }
            AppScreen.INVENTORY -> { onCloseInventory(); true }
            AppScreen.ENDING_GALLERY -> { onCloseEndingGallery(); true }
        }
    }

    private fun resetTransientInputs() {
        touchMoveX = 0f
        touchJumpHeld = false
        touchCrouchHeld = false
        touchShootHeld = false
        keyLeft = false
        keyRight = false
        keyJumpHeld = false
        keyCrouchHeld = false
        keyShootHeld = false
        touchEchoHeld = false
        keyEchoHeld = false
        queuedJumpPress = false
    }

    override fun onCleared() {
        super.onCleared()
        if (engine.mode == GameMode.CAMPAIGN) persistCheckpoint()
        persistSettings()
        audio.setMusicEnabled(false)
        audio.release()
        cinematicAudio.release()
    }

    enum class KeyControl { LEFT, RIGHT, JUMP, CROUCH, SHOOT, ECHO }

    companion object {
        private const val PREFS_NAME = "rift_runner_prefs"
        private const val KEY_MIGRATED = "migrated_v2"
    }
}
