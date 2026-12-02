package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameViewModel
import com.example.game.ScreenRoute
import com.example.ui.screens.GameOverModalOverlay
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PauseModalOverlay
import com.example.ui.screens.SettingsAndGuideModal
import com.example.ui.theme.PulseBlocksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            PulseBlocksTheme {
                PulseBlocksApp()
            }
        }
    }
}

@Composable
fun PulseBlocksApp(
    gameViewModel: GameViewModel = viewModel(),
) {
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(haptics) {
        gameViewModel.registerHapticHandler { type ->
            when (type) {
                GameViewModel.HapticType.PICKUP -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                GameViewModel.HapticType.PLACE -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                GameViewModel.HapticType.CLEAR,
                GameViewModel.HapticType.MEGA -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = uiState.currentScreen,
            animationSpec = tween(durationMillis = 300),
            label = "screen_crossfade",
        ) { screen ->
            when (screen) {
                ScreenRoute.HOME -> {
                    HomeScreen(
                        uiState = uiState,
                        onSelectMode = gameViewModel::selectMode,
                        onStartGame = { gameViewModel.startGame() },
                        onOpenSettings = { gameViewModel.setShowSettings(true) },
                    )
                }
                ScreenRoute.GAME -> {
                    GameScreen(
                        uiState = uiState,
                        onUpdateBoardMetrics = gameViewModel::updateBoardMetrics,
                        onStartDrag = gameViewModel::startDrag,
                        onUpdateDrag = gameViewModel::updateDrag,
                        onEndDrag = gameViewModel::endDrag,
                        onTogglePause = gameViewModel::togglePause,
                        onToggleSound = gameViewModel::toggleSound,
                    )
                }
            }
        }

        PauseModalOverlay(
            visible = uiState.currentScreen == ScreenRoute.GAME && uiState.isPaused && !uiState.isGameOver,
            soundEnabled = uiState.soundEnabled,
            hapticsEnabled = uiState.hapticsEnabled,
            onResume = gameViewModel::togglePause,
            onRestart = { gameViewModel.startGame(uiState.selectedMode) },
            onHome = gameViewModel::returnHome,
            onToggleSound = gameViewModel::toggleSound,
            onToggleHaptics = gameViewModel::toggleHaptics,
        )

        GameOverModalOverlay(
            uiState = uiState,
            onPlayAgain = { gameViewModel.startGame(uiState.selectedMode) },
            onHome = gameViewModel::returnHome,
        )

        SettingsAndGuideModal(
            visible = uiState.showSettingsModal,
            soundEnabled = uiState.soundEnabled,
            hapticsEnabled = uiState.hapticsEnabled,
            onToggleSound = gameViewModel::toggleSound,
            onToggleHaptics = gameViewModel::toggleHaptics,
            onDismiss = { gameViewModel.setShowSettings(false) },
        )
    }
}
