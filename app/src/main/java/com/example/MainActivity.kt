package com.example

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.GameMode
import com.example.game.GameScene
import com.example.game.GameViewModel
import com.example.game.GameViewModel.KeyControl
import com.example.game.MissionOutcome
import com.example.game.ui.AchievementsScreen
import com.example.game.ui.AftermathScreen
import com.example.game.ui.BriefingScreen
import com.example.game.ui.ChapterSelectScreen
import com.example.game.ui.CinematicScreen
import com.example.game.ui.DefeatOverlay
import com.example.game.ui.DesertGameCanvas
import com.example.game.ui.EndlessResultOverlay
import com.example.game.ui.EndingGalleryScreen
import com.example.game.ui.InventoryScreen
import com.example.game.ui.LoadoutScreen
import com.example.game.ui.FieldDialogueOverlay
import com.example.game.ui.MainMenuScreen
import com.example.game.ui.MissionHudOverlay
import com.example.game.ui.NewCampaignConfirmDialog
import com.example.game.ui.PauseOverlay
import com.example.game.ui.SettingsScreen
import com.example.game.ui.SoldierProfileScreen
import com.example.game.ui.TouchControlsOverlay
import com.example.game.ui.TutorialOverlay
import com.example.ui.theme.RiftRunnerTheme

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        setContent {
            RiftRunnerTheme {
                RiftRunnerApp(viewModel = gameViewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        gameViewModel.onAppResumed()
    }

    override fun onPause() {
        super.onPause()
        gameViewModel.onAppPaused()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (event?.repeatCount == 0 && mapAndDispatchKey(keyCode, pressed = true)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (mapAndDispatchKey(keyCode, pressed = false)) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun mapAndDispatchKey(keyCode: Int, pressed: Boolean): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                gameViewModel.onKeyState(KeyControl.LEFT, pressed); true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                gameViewModel.onKeyState(KeyControl.RIGHT, pressed); true
            }
            KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_SPACE -> {
                gameViewModel.onKeyState(KeyControl.JUMP, pressed); true
            }
            KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> {
                gameViewModel.onKeyState(KeyControl.CROUCH, pressed); true
            }
            KeyEvent.KEYCODE_J, KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_ENTER -> {
                gameViewModel.onKeyState(KeyControl.SHOOT, pressed); true
            }
            KeyEvent.KEYCODE_Q -> {
                gameViewModel.onKeyState(KeyControl.ECHO, pressed); true
            }
            KeyEvent.KEYCODE_P, KeyEvent.KEYCODE_ESCAPE -> {
                if (pressed) gameViewModel.onTogglePause(); true
            }
            else -> false
        }
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
fun RiftRunnerApp(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current

    // Dedicated 60 FPS frame ticker synced to display vsync.
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nowNanos ->
                val dt = if (lastNanos == 0L) 1f / 60f else ((nowNanos - lastNanos) / 1_000_000_000f)
                lastNanos = nowNanos
                viewModel.tickFrame(dt.coerceIn(0f, 0.05f))
            }
        }
    }

    // Optional haptic feedback when Elias takes damage.
    LaunchedEffect(state.hapticTick) {
        if (state.hapticTick > 0 && state.settings.haptics) {
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        }
    }

    BackHandler(enabled = state.screen != AppScreen.MAIN_MENU || state.showNewCampaignConfirm) {
        viewModel.onBackPressed()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.screen) {
            AppScreen.CINEMATIC -> {
                CinematicScreen(
                    time = { viewModel.cinematicTime },
                    cue = state.cinematicCue,
                    paused = state.cinematicPaused,
                    muted = state.settings.muted,
                    onSkip = viewModel::onSkipCinematic,
                    onTogglePause = viewModel::onToggleCinematicPause,
                    onToggleMute = viewModel::onToggleMute,
                )
            }
            AppScreen.MAIN_MENU -> {
                MainMenuScreen(
                    state = state,
                    onContinue = viewModel::onContinueCampaign,
                    onNewCampaign = viewModel::onRequestNewCampaign,
                    onEndless = viewModel::onEndlessStart,
                    onProfile = viewModel::onOpenProfile,
                    onSettings = viewModel::onOpenSettings,
                    onLoadout = viewModel::onOpenLoadout,
                    onInventory = viewModel::onOpenInventory,
                    onEndingGallery = viewModel::onOpenEndingGallery,
                    onOpenCinematic = viewModel::onOpenCinematic,
                    onToggleMute = viewModel::onToggleMute,
                )
                if (state.showNewCampaignConfirm) {
                    NewCampaignConfirmDialog(
                        onConfirm = viewModel::onConfirmNewCampaign,
                        onCancel = viewModel::onCancelNewCampaign,
                    )
                }
            }
            AppScreen.CHAPTER_SELECT -> {
                ChapterSelectScreen(
                    state = state,
                    onSelectChapter = viewModel::onSelectChapter,
                    onBack = { viewModel.onBackPressed() },
                )
            }
            AppScreen.BRIEFING -> {
                BriefingScreen(
                    chapter = state.selectedChapter,
                    lineIndex = state.briefingLineIndex,
                    onNext = viewModel::onBriefingNext,
                    onBack = viewModel::onBriefingBack,
                )
            }
            AppScreen.MISSION -> {
                DesertGameCanvas(
                    engine = viewModel.engine,
                    frameVersion = viewModel.frameVersion,
                )
                val hud = state.hud
                val activeGameplay = hud.scene == GameScene.DESERT_LEVEL && !hud.paused && !state.pendingTutorial
                if (activeGameplay) {
                    MissionHudOverlay(
                        hud = hud,
                        onPause = viewModel::onTogglePause,
                        onToggleMute = viewModel::onToggleMute,
                    )
                    TouchControlsOverlay(
                        onMoveX = viewModel::onJoystickMove,
                        onJumpChanged = viewModel::onJumpButtonChanged,
                        onCrouchChanged = viewModel::onCrouchButtonChanged,
                        onShootChanged = viewModel::onShootButtonChanged,
                        onEchoChanged = viewModel::onEchoButtonChanged,
                        onWeaponSwitch = viewModel::onWeaponSwitchPressed,
                        onMedkit = viewModel::onMedkitPressed,
                        onMine = viewModel::onMinePressed,
                        onDrone = viewModel::onDronePressed,
                        onShield = viewModel::onShieldPressed,
                        controlScale = state.settings.controlScale,
                        controlAlpha = state.settings.controlAlpha,
                    )
                    state.activeFieldLine?.let { line ->
                        FieldDialogueOverlay(line = line)
                    }
                }
                if (state.pendingTutorial) {
                    TutorialOverlay(onDismiss = viewModel::onTutorialDismiss)
                } else if (hud.scene == GameScene.DESERT_LEVEL && hud.paused) {
                    PauseOverlay(
                        hud = hud,
                        muted = state.settings.muted,
                        onResume = viewModel::onTogglePause,
                        onRestart = if (hud.mode == GameMode.ENDLESS) viewModel::onRestartEndless else viewModel::onRetryFromCheckpoint,
                        onMenu = viewModel::onQuitToMenu,
                        onToggleMute = viewModel::onToggleMute,
                    )
                } else if (hud.scene == GameScene.GAME_OVER) {
                    if (hud.mode == GameMode.ENDLESS && state.outcome?.endlessResult != null) {
                        EndlessResultOverlay(
                            outcome = state.outcome!!,
                            state = state,
                            onPlayAgain = viewModel::onEndlessStart,
                            onMenu = viewModel::onQuitToMenu,
                        )
                    } else if (hud.mode == GameMode.CAMPAIGN) {
                        val outcome = state.outcome ?: MissionOutcome(
                            victory = false,
                            chapter = hud.chapterNumber,
                            title = hud.chapterTitle,
                            defeatReason = "ELIAS VOSS DOWN",
                        )
                        DefeatOverlay(
                            outcome = outcome,
                            hud = hud,
                            onRetryCheckpoint = viewModel::onRetryFromCheckpoint,
                            onRestartChapter = viewModel::onRestartChapter,
                            onMenu = viewModel::onQuitToMenu,
                        )
                    }
                }
            }
            AppScreen.AFTERMATH -> {
                val outcome = state.outcome
                if (outcome != null) {
                    AftermathScreen(
                        outcome = outcome,
                        state = state,
                        onChooseDecision = viewModel::onChooseDecision,
                        onContinue = viewModel::onOutcomeContinue,
                        onChapterSelect = viewModel::onOutcomeChapterSelect,
                        onProfile = viewModel::onOutcomeProfile,
                    )
                }
            }
            AppScreen.PROFILE -> {
                SoldierProfileScreen(
                    state = state,
                    onUpgrade = viewModel::onUpgradeSoldier,
                    onAchievements = viewModel::onOpenAchievements,
                    onBack = viewModel::onCloseProfile,
                )
            }
            AppScreen.SETTINGS -> {
                SettingsScreen(
                    settings = state.settings,
                    onChange = viewModel::onSettingsChange,
                    onBack = viewModel::onCloseSettings,
                )
            }
            AppScreen.ACHIEVEMENTS -> {
                AchievementsScreen(state = state, onBack = viewModel::onCloseAchievements)
            }
            AppScreen.LOADOUT -> {
                LoadoutScreen(state = state, engine = viewModel.engine, onBack = viewModel::onCloseLoadout)
            }
            AppScreen.INVENTORY -> {
                InventoryScreen(state = state, engine = viewModel.engine, onBack = viewModel::onCloseInventory)
            }
            AppScreen.ENDING_GALLERY -> {
                EndingGalleryScreen(state = state, engine = viewModel.engine, onBack = viewModel::onCloseEndingGallery)
            }
        }
    }
}
