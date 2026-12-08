package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.BilingualStrings
import com.example.ui.components.BottomTouchControls
import com.example.ui.components.DialogueSubtitleCard
import com.example.ui.components.LevelCompleteDialog
import com.example.ui.components.LibraryBookDialog
import com.example.ui.components.PauseDialog
import com.example.ui.components.PlayerDownDialog
import com.example.ui.components.TopGameHud
import com.example.ui.theme.AjrakIndigoDark
import com.example.ui.theme.SandMuted
import com.example.ui.theme.SindhGold
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel

private const val ASSET_HOST = "appassets.androidplatform.net"
private const val ENTRY_URL = "https://$ASSET_HOST/assets/game/index.html"

private class AndroidGameBridge(
    private val viewModel: GameViewModel
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onGameReady(rendererMode: String) {
        mainHandler.post { viewModel.onWebGameReady(rendererMode) }
    }

    @JavascriptInterface
    fun onHudUpdate(json: String) {
        mainHandler.post { viewModel.onWebHudUpdate(json) }
    }

    @JavascriptInterface
    fun onDialogue(json: String) {
        mainHandler.post { viewModel.onWebDialogue(json) }
    }

    @JavascriptInterface
    fun onOpenLibrary() {
        mainHandler.post { viewModel.onWebOpenLibrary() }
    }

    @JavascriptInterface
    fun onLevelComplete(json: String) {
        mainHandler.post { viewModel.onWebLevelComplete(json) }
    }

    @JavascriptInterface
    fun onFinalCelebration(earned: Int) {
        mainHandler.post { viewModel.onWebFinalCelebration(earned) }
    }

    @JavascriptInterface
    fun onError(msg: String) {
        mainHandler.post { viewModel.onWebGameReady("3D Fallback") }
    }
}

private fun mimeForPath(path: String): String = when {
    path.endsWith(".html") -> "text/html"
    path.endsWith(".js") -> "application/javascript"
    path.endsWith(".css") -> "text/css"
    path.endsWith(".json") -> "application/json"
    path.endsWith(".png") -> "image/png"
    path.endsWith(".jpg") || path.endsWith(".jpeg") -> "image/jpeg"
    path.endsWith(".mp3") -> "audio/mpeg"
    path.endsWith(".ogg") -> "audio/ogg"
    else -> "application/octet-stream"
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GamePlayScreen(
    uiState: GameUiState,
    viewModel: GameViewModel,
    onWebViewReady: (WebView?) -> Unit,
    onExitToMenu: () -> Unit,
    onGoToLevels: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isRunActive by remember { mutableStateOf(false) }
    var lastJoyX by remember { mutableStateOf(0f) }
    var lastJoyY by remember { mutableStateOf(0f) }

    BackHandler {
        when {
            uiState.showLibrary -> viewModel.closeLibrary()
            uiState.showSettings -> viewModel.toggleSettings(false)
            uiState.activeDialogue != null -> viewModel.advanceDialogue()
            uiState.isPaused -> viewModel.setPaused(false)
            else -> viewModel.setPaused(true)
        }
    }

    fun eval(js: String) {
        webViewRef?.evaluateJavascript(js, null)
    }

    // Dispatch queued JS commands from ViewModel
    LaunchedEffect(uiState.pendingJsCommand, webViewRef) {
        val cmd = uiState.pendingJsCommand
        val wv = webViewRef
        if (cmd != null && wv != null) {
            wv.evaluateJavascript(cmd.script, null)
            viewModel.consumeJsCommand(cmd.id)
        }
    }

    // Pause / resume WebView cleanly with Activity lifecycle
    DisposableEffect(lifecycleOwner, webViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            onWebViewReady(null)
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("AndroidBridge")
                destroy()
            }
            webViewRef = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AjrakIndigoDark)) {
        // 1. Hardware-accelerated Three.js / WebGL 3D Viewport
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(AndroidColor.parseColor("#0B1526"))
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        cacheMode = WebSettings.LOAD_DEFAULT
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        allowFileAccess = false
                        allowContentAccess = false
                    }
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            val uri = request?.url ?: return null
                            if (uri.host == ASSET_HOST && uri.path?.startsWith("/assets/") == true) {
                                val relPath = uri.path!!.removePrefix("/assets/")
                                return try {
                                    val stream = ctx.assets.open(relPath)
                                    val mime = mimeForPath(relPath)
                                    val headers = mapOf("Access-Control-Allow-Origin" to "*")
                                    WebResourceResponse(mime, "UTF-8", 200, "OK", headers, stream)
                                } catch (_: Exception) {
                                    WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", null, null)
                                }
                            }
                            return super.shouldInterceptRequest(view, request)
                        }
                    }
                    addJavascriptInterface(AndroidGameBridge(viewModel), "AndroidBridge")
                    loadUrl(ENTRY_URL)
                    webViewRef = this
                    onWebViewReady(this)
                }
            }
        )

        // 2. Transparent drag surface for smooth 3rd-person camera rotation anywhere outside buttons/joystick
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        eval("window.GameBridge && window.GameBridge.rotateCamera(${dragAmount.x}, ${dragAmount.y});")
                    }
                }
        )

        // 3. Loading overlay while Three.js 3D village initializes
        if (!uiState.hud.isGameReady) {
            Box(
                modifier = Modifier.fillMaxSize().background(AjrakIndigoDark),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(32.dp)
                ) {
                    CircularProgressIndicator(color = SindhGold, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = BilingualStrings.gameTitle.get(uiState.language),
                        style = MaterialTheme.typography.titleLarge,
                        color = SindhGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = BilingualStrings.loadingWorld.get(uiState.language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SandMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // 4. Live Compose HUD & Touch Controls inside safe drawing insets
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                TopGameHud(
                    language = uiState.language,
                    hud = uiState.hud,
                    masterSound = uiState.settings.masterSound,
                    showInventory = uiState.showInventory,
                    onToggleInventory = { viewModel.toggleInventory() },
                    onCycleCamera = { eval("window.GameBridge && window.GameBridge.cycleCamera();") },
                    onCycleTime = { eval("window.GameBridge && window.GameBridge.cycleTimeOfDay();") },
                    onCycleWeather = { eval("window.GameBridge && window.GameBridge.cycleWeather();") },
                    onToggleSound = { viewModel.toggleMute() },
                    onPause = { viewModel.setPaused(true) },
                    onUseMedkit = { eval("window.GameBridge && window.GameBridge.useMedkit();") },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                val dialogue = uiState.activeDialogue
                if (dialogue != null && uiState.settings.showSubtitles) {
                    DialogueSubtitleCard(
                        language = uiState.language,
                        line = dialogue,
                        remainingCount = uiState.dialogueQueue.size,
                        onReplay = { viewModel.replayCurrentDialogue() },
                        onNext = { viewModel.advanceDialogue() },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                } else if (!uiState.isPaused && uiState.levelCompleteInfo == null && !uiState.hud.isPlayerDown) {
                    BottomTouchControls(
                        language = uiState.language,
                        hud = uiState.hud,
                        isRunActive = isRunActive,
                        onJoystick = { x, y ->
                            lastJoyX = x; lastJoyY = y
                            eval("window.GameBridge && window.GameBridge.setInput($x, $y, $isRunActive);")
                        },
                        onToggleRun = {
                            isRunActive = !isRunActive
                            eval("window.GameBridge && window.GameBridge.setInput($lastJoyX, $lastJoyY, $isRunActive);")
                        },
                        onJump = { eval("window.GameBridge && window.GameBridge.jump();") },
                        onInteract = { eval("window.GameBridge && window.GameBridge.interact();") },
                        onPunch = { eval("window.GameBridge && window.GameBridge.punch();") },
                        onKick = { eval("window.GameBridge && window.GameBridge.kick();") },
                        onBlockChange = { b -> eval("window.GameBridge && window.GameBridge.setBlock($b);") },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        // 5. Overlays & Modals
        if (uiState.showLibrary) {
            LibraryBookDialog(
                language = uiState.language,
                onDismiss = { viewModel.closeLibrary() }
            )
        }

        if (uiState.isPaused && !uiState.showSettings) {
            PauseDialog(
                language = uiState.language,
                levelNumber = uiState.activeLevelNumber,
                onResume = { viewModel.setPaused(false) },
                onRestart = { viewModel.launchLevel(uiState.activeLevelNumber) },
                onSettings = { viewModel.toggleSettings(true) },
                onMainMenu = onExitToMenu
            )
        }

        uiState.levelCompleteInfo?.let { info ->
            LevelCompleteDialog(
                language = uiState.language,
                info = info,
                onNextLevel = { viewModel.launchLevel(info.levelNumber + 1) },
                onLevelSelect = onGoToLevels
            )
        }

        if (uiState.hud.isPlayerDown) {
            PlayerDownDialog(
                language = uiState.language,
                onRetry = { viewModel.launchLevel(uiState.activeLevelNumber) },
                onMainMenu = onExitToMenu
            )
        }
    }
}
