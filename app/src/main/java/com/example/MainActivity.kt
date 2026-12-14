package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GamePhase
import com.example.ui.components.DrawnCardActionDialog
import com.example.ui.components.GameOverDialog
import com.example.ui.components.MultiplicationChallengeDialog
import com.example.ui.components.RulesDialog
import com.example.ui.components.WildColorPickerDialog
import com.example.ui.screens.GameBoardScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.UnoZarbTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnoZarbTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    UnoMathApp()
                }
            }
        }
    }
}

@Composable
fun UnoMathApp(viewModel: GameViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.phase != GamePhase.SETUP) {
        BackHandler {
            viewModel.backToSetup()
        }
    }

    when (uiState.phase) {
        GamePhase.SETUP -> {
            SetupScreen(
                selectedBotCount = uiState.selectedBotCount,
                isMuted = uiState.isMuted,
                onSelectBotCount = viewModel::selectBotCount,
                onStartGame = { viewModel.startNewGame() },
                onShowRules = { viewModel.setShowRules(true) },
                onToggleMute = viewModel::toggleMute
            )
        }

        GamePhase.PLAYING, GamePhase.GAME_OVER -> {
            GameBoardScreen(
                uiState = uiState,
                onCardTapped = viewModel::onHumanCardTapped,
                onDrawCard = viewModel::onHumanDrawCard,
                onCallUno = viewModel::onHumanCallUno,
                onShowRules = { viewModel.setShowRules(true) },
                onToggleMute = viewModel::toggleMute,
                onBackToSetup = viewModel::backToSetup
            )
        }
    }

    uiState.pendingMultiplication?.let { pending ->
        MultiplicationChallengeDialog(
            pending = pending,
            onSubmitAnswer = viewModel::onSubmitMultiplicationAnswer,
            onCancel = viewModel::onCancelMultiplication
        )
    }

    if (uiState.pendingWildColor != null) {
        WildColorPickerDialog(
            onSelectColor = viewModel::onWildColorSelected
        )
    }

    uiState.drawnCardPrompt?.let { prompt ->
        DrawnCardActionDialog(
            prompt = prompt,
            onPlayCard = viewModel::onPlayDrawnCard,
            onPass = viewModel::onPassAfterDraw
        )
    }

    if (uiState.showRulesDialog) {
        RulesDialog(onDismiss = { viewModel.setShowRules(false) })
    }

    val winner = uiState.winner
    if (uiState.phase == GamePhase.GAME_OVER && winner != null) {
        GameOverDialog(
            winner = winner,
            totalQuestions = uiState.totalQuestionsAnswered,
            correctAnswers = uiState.correctAnswersCount,
            turnsPlayed = uiState.turnsPlayed,
            onPlayAgain = { viewModel.startNewGame() },
            onBackToSetup = viewModel::backToSetup
        )
    }
}
