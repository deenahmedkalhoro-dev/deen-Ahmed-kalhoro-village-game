package com.example

import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.GameScreen
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.FinalCelebrationScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.LanguageSelectScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.VillageGuideScreen
import com.example.ui.theme.HajiJawanKalhoroTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()
    private var activeWebView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            HajiJawanKalhoroTheme(isSindhi = uiState.language == AppLanguage.SINDHI) {
                HajiJawanKalhoroApp(
                    viewModel = viewModel,
                    onWebViewReady = { activeWebView = it }
                )
            }
        }
    }

    // Forward hardware keyboard controls (WASD, Space, Shift, E, F, K, B) cleanly when playing on desktop/Chromebook/emulator
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val wv = activeWebView
        if (wv != null && viewModel.uiState.value.screen == GameScreen.PLAYING) {
            val code = mapKeyCode(keyCode)
            if (code != null) {
                wv.evaluateJavascript("window.dispatchEvent(new KeyboardEvent('keydown', {code:'$code'}));", null)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        val wv = activeWebView
        if (wv != null && viewModel.uiState.value.screen == GameScreen.PLAYING) {
            val code = mapKeyCode(keyCode)
            if (code != null) {
                wv.evaluateJavascript("window.dispatchEvent(new KeyboardEvent('keyup', {code:'$code'}));", null)
                return true
            }
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun mapKeyCode(keyCode: Int): String? = when (keyCode) {
        KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP -> "KeyW"
        KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> "KeyS"
        KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_DPAD_LEFT -> "KeyA"
        KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_DPAD_RIGHT -> "KeyD"
        KeyEvent.KEYCODE_SPACE -> "Space"
        KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> "ShiftLeft"
        KeyEvent.KEYCODE_E -> "KeyE"
        KeyEvent.KEYCODE_F -> "KeyF"
        KeyEvent.KEYCODE_K -> "KeyK"
        KeyEvent.KEYCODE_B -> "KeyB"
        KeyEvent.KEYCODE_C -> "KeyC"
        else -> null
    }
}

@Composable
private fun HajiJawanKalhoroApp(
    viewModel: GameViewModel,
    onWebViewReady: (WebView?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Crossfade(
        targetState = uiState.screen,
        animationSpec = tween(240),
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            GameScreen.LANGUAGE_SELECT -> LanguageSelectScreen(
                onSelectLanguage = { lang -> viewModel.selectLanguage(lang, goToMainMenu = true) }
            )

            GameScreen.MAIN_MENU -> MainMenuScreen(
                language = uiState.language,
                progress = uiState.progress,
                onContinue = { viewModel.startOrContinueGame(continueLast = true) },
                onStartNew = { viewModel.startOrContinueGame(continueLast = false) },
                onSelectLevel = { viewModel.navigateTo(GameScreen.LEVEL_SELECT) },
                onOpenGuide = { viewModel.navigateTo(GameScreen.VILLAGE_GUIDE) },
                onOpenSettings = { viewModel.toggleSettings(true) },
                onToggleLanguage = {
                    val next = if (uiState.language == AppLanguage.SINDHI) AppLanguage.ENGLISH else AppLanguage.SINDHI
                    viewModel.selectLanguage(next, goToMainMenu = false)
                }
            )

            GameScreen.LEVEL_SELECT -> LevelSelectScreen(
                language = uiState.language,
                progress = uiState.progress,
                snackbarMessage = uiState.snackbarMessage,
                onClearSnackbar = { viewModel.clearSnackbar() },
                onSelectLevel = { num -> viewModel.launchLevel(num) },
                onBack = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
            )

            GameScreen.VILLAGE_GUIDE -> VillageGuideScreen(
                language = uiState.language,
                onSpeakSample = { id, text -> viewModel.playCharacterSample(id, text) },
                onBack = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
            )

            GameScreen.PLAYING -> GamePlayScreen(
                uiState = uiState,
                viewModel = viewModel,
                onWebViewReady = onWebViewReady,
                onExitToMenu = { viewModel.navigateTo(GameScreen.MAIN_MENU) },
                onGoToLevels = { viewModel.navigateTo(GameScreen.LEVEL_SELECT) }
            )

            GameScreen.FINAL_CELEBRATION -> FinalCelebrationScreen(
                language = uiState.language,
                progress = uiState.progress,
                onReplayLevels = { viewModel.navigateTo(GameScreen.LEVEL_SELECT) },
                onMainMenu = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
            )
        }
    }

    if (uiState.showSettings) {
        SettingsDialog(
            language = uiState.language,
            settings = uiState.settings,
            onSelectLanguage = { lang -> viewModel.selectLanguage(lang, goToMainMenu = false) },
            onUpdateSettings = { viewModel.updateSettings(it) },
            onResetProgress = { viewModel.resetAllProgress() },
            onDismiss = { viewModel.toggleSettings(false) }
        )
    }
}
