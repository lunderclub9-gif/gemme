package com.example

import android.os.Bundle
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
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameScene
import com.example.game.GameViewModel
import com.example.game.GameViewModel.KeyControl
import com.example.game.ui.DesertGameCanvas
import com.example.game.ui.CampaignIntroScreen
import com.example.game.ui.SoldierGrowthScreen
import com.example.game.ui.DesertHudOverlay
import com.example.game.ui.GameOverScreen
import com.example.game.ui.MainMenuScreen
import com.example.game.ui.PauseOverlay
import com.example.game.ui.TouchControlsOverlay
import com.example.game.ui.VictoryScreen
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
            KeyEvent.KEYCODE_P -> {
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
    val hud by viewModel.hudState.collectAsStateWithLifecycle()
    val introVisible by viewModel.campaignIntroVisible.collectAsStateWithLifecycle()
    val profileVisible by viewModel.soldierProfileVisible.collectAsStateWithLifecycle()
    val soldierProgress by viewModel.soldierProgress.collectAsStateWithLifecycle()

    // Dedicated 60 FPS frame ticker synced to display vsync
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

    BackHandler(enabled = introVisible || profileVisible || hud.scene != GameScene.MAIN_MENU) {
        if (introVisible || profileVisible) {
            viewModel.onReturnToMenu()
        } else when (hud.scene) {
            GameScene.DESERT_LEVEL -> viewModel.onTogglePause()
            GameScene.GAME_OVER, GameScene.VICTORY -> viewModel.onReturnToMenu()
            GameScene.MAIN_MENU -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (introVisible) {
            CampaignIntroScreen(onDeploy = viewModel::onBeginMission, onBack = viewModel::onReturnToMenu)
        } else if (profileVisible) {
            SoldierGrowthScreen(progress = soldierProgress, onUpgrade = viewModel::onUpgradeSoldier, onContinue = viewModel::onCloseSoldierProfile)
        } else when (hud.scene) {
            GameScene.MAIN_MENU -> {
                MainMenuScreen(
                    highScore = hud.highScore,
                    muted = hud.muted,
                    onPlay = viewModel::onStartGame,
                    onToggleMute = viewModel::onToggleMute,
                )
            }
            GameScene.DESERT_LEVEL, GameScene.GAME_OVER, GameScene.VICTORY -> {
                DesertGameCanvas(
                    engine = viewModel.engine,
                    frameVersion = viewModel.frameVersion,
                )
                if (hud.scene == GameScene.DESERT_LEVEL && !hud.paused) {
                    DesertHudOverlay(
                        hud = hud,
                        onPause = viewModel::onTogglePause,
                        onToggleMute = viewModel::onToggleMute,
                    )
                    TouchControlsOverlay(
                        onMoveX = viewModel::onJoystickMove,
                        onJumpChanged = viewModel::onJumpButtonChanged,
                        onCrouchChanged = viewModel::onCrouchButtonChanged,
                        onShootChanged = viewModel::onShootButtonChanged,
                    )
                }
                if (hud.scene == GameScene.DESERT_LEVEL && hud.paused) {
                    PauseOverlay(
                        score = hud.score,
                        kills = hud.kills,
                        muted = hud.muted,
                        onResume = viewModel::onTogglePause,
                        onRestart = viewModel::onStartGame,
                        onMenu = viewModel::onReturnToMenu,
                        onToggleMute = viewModel::onToggleMute,
                    )
                }
                if (hud.scene == GameScene.GAME_OVER) {
                    GameOverScreen(
                        hud = hud,
                        onRetry = viewModel::onStartGame,
                        onMenu = viewModel::onReturnToMenu,
                    )
                }
                if (hud.scene == GameScene.VICTORY) {
                    VictoryScreen(
                        hud = hud,
                        onPlayAgain = viewModel::onStartGame,
                        onMenu = viewModel::onReturnToMenu,
                        onProfile = viewModel::onOpenSoldierProfile,
                    )
                }
            }
        }
    }
}
