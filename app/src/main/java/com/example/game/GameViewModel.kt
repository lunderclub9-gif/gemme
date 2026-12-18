package com.example.game

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val audio = RetroAudioEngine()

    val engine: GameEngine = GameEngine(onSoundEvent = ::handleSoundEvent).apply {
        highScore = prefs.getInt(KEY_HIGH_SCORE, 0)
    }

    // Touch input state
    private var touchMoveX: Float = 0f
    private var touchJumpHeld: Boolean = false
    private var touchCrouchHeld: Boolean = false
    private var touchShootHeld: Boolean = false

    // Keyboard input state
    private var keyLeft: Boolean = false
    private var keyRight: Boolean = false
    private var keyJumpHeld: Boolean = false
    private var keyCrouchHeld: Boolean = false
    private var keyShootHeld: Boolean = false

    private var queuedJumpPress: Boolean = false

    private val _hudState = MutableStateFlow(engine.getHudSnapshot(muted = prefs.getBoolean(KEY_MUTED, false)))
    val hudState: StateFlow<GameHudSnapshot> = _hudState.asStateFlow()

    // Incremented every simulation tick so Compose Canvas redraws crisply at 60 FPS
    var frameVersion by mutableLongStateOf(0L)
        private set

    init {
        val startMuted = prefs.getBoolean(KEY_MUTED, false)
        audio.setMuted(startMuted)
    }

    private fun handleSoundEvent(event: SoundEvent) {
        audio.play(event)
        if (event == SoundEvent.VICTORY || event == SoundEvent.GAME_OVER) {
            audio.setMusicEnabled(false)
            saveHighScore()
        }
    }

    fun onStartGame() {
        engine.startNewGame()
        resetTransientInputs()
        audio.setMusicEnabled(true)
        syncSnapshot()
    }

    fun onTogglePause() {
        engine.togglePause()
        audio.setMusicEnabled(engine.scene == GameScene.DESERT_LEVEL && !engine.paused)
        syncSnapshot()
    }

    fun onAppPaused() {
        if (engine.scene == GameScene.DESERT_LEVEL && !engine.paused) {
            engine.setPaused(true)
            syncSnapshot()
        }
        audio.setMusicEnabled(false)
    }

    fun onAppResumed() {
        if (engine.scene == GameScene.DESERT_LEVEL && !engine.paused) {
            audio.setMusicEnabled(true)
        }
    }

    fun onReturnToMenu() {
        saveHighScore()
        engine.returnToMainMenu()
        resetTransientInputs()
        audio.setMusicEnabled(false)
        syncSnapshot()
    }

    fun onToggleMute() {
        val newMuted = !audio.muted
        audio.setMuted(newMuted)
        prefs.edit().putBoolean(KEY_MUTED, newMuted).apply()
        syncSnapshot()
    }

    fun onJoystickMove(dx: Float) {
        touchMoveX = dx.coerceIn(-1f, 1f)
    }

    fun onJumpButtonChanged(pressed: Boolean) {
        if (pressed && !touchJumpHeld) {
            queuedJumpPress = true
        }
        touchJumpHeld = pressed
    }

    fun onCrouchButtonChanged(pressed: Boolean) {
        touchCrouchHeld = pressed
    }

    fun onShootButtonChanged(pressed: Boolean) {
        touchShootHeld = pressed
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
        }
    }

    fun tickFrame(dtSeconds: Float) {
        val keyMoveX = (if (keyRight) 1f else 0f) - (if (keyLeft) 1f else 0f)
        val combinedMoveX = if (kotlin.math.abs(touchMoveX) > 0.05f) touchMoveX else keyMoveX
        val input = PlayerInput(
            moveX = combinedMoveX,
            jumpHeld = touchJumpHeld || keyJumpHeld,
            jumpJustPressed = queuedJumpPress,
            crouchHeld = touchCrouchHeld || keyCrouchHeld,
            shootHeld = touchShootHeld || keyShootHeld,
        )
        queuedJumpPress = false

        val prevScore = engine.score
        val prevHp = engine.player.hp
        val prevScene = engine.scene
        val prevKills = engine.kills

        engine.update(dtSeconds, input)
        frameVersion += 1L

        // Avoid redundant StateFlow emissions if nothing relevant to HUD changed
        val current = _hudState.value
        val next = engine.getHudSnapshot(muted = audio.muted)
        if (prevScore != next.score ||
            prevHp != next.hp ||
            prevScene != next.scene ||
            prevKills != next.kills ||
            current.paused != next.paused ||
            current.muted != next.muted ||
            current.distanceMeters != next.distanceMeters ||
            current.waveWarning != next.waveWarning ||
            kotlin.math.abs(current.displayedHp - next.displayedHp) > 0.4f
        ) {
            _hudState.value = next
            if (next.highScore > prefs.getInt(KEY_HIGH_SCORE, 0)) {
                saveHighScore()
            }
        }
    }

    private fun syncSnapshot() {
        _hudState.value = engine.getHudSnapshot(muted = audio.muted)
        frameVersion += 1L
    }

    private fun saveHighScore() {
        val currentBest = prefs.getInt(KEY_HIGH_SCORE, 0)
        if (engine.highScore > currentBest) {
            prefs.edit().putInt(KEY_HIGH_SCORE, engine.highScore).apply()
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
        queuedJumpPress = false
    }

    override fun onCleared() {
        super.onCleared()
        saveHighScore()
        audio.release()
    }

    enum class KeyControl { LEFT, RIGHT, JUMP, CROUCH, SHOOT }

    companion object {
        private const val PREFS_NAME = "rift_runner_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_MUTED = "muted"
    }
}
