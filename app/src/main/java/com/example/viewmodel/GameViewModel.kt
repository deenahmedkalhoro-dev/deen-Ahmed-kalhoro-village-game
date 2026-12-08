package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.audio.VoiceManager
import com.example.data.AppLanguage
import com.example.data.DialogueLine
import com.example.data.GameProgress
import com.example.data.GameProgressRepository
import com.example.data.GameScreen
import com.example.data.GameSettings
import com.example.data.GraphicsQuality
import com.example.data.HudSnapshot
import com.example.data.InventoryState
import com.example.data.LevelCompleteInfo
import com.example.data.MinimapBlip
import com.example.data.ObjectiveItem
import com.example.data.VehicleMode
import com.example.data.WeatherMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

data class GameUiState(
    val screen: GameScreen = GameScreen.LANGUAGE_SELECT,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val progress: GameProgress = GameProgress(),
    val settings: GameSettings = GameSettings(),
    val activeLevelNumber: Int = 1,
    val hud: HudSnapshot = HudSnapshot(),
    val isPaused: Boolean = false,
    val showSettings: Boolean = false,
    val showInventory: Boolean = false,
    val showLibrary: Boolean = false,
    val dialogueQueue: List<DialogueLine> = emptyList(),
    val levelCompleteInfo: LevelCompleteInfo? = null,
    val pendingJsCommand: JsCommand? = null,
    val isNativeSindhiVoice: Boolean = false,
    val snackbarMessage: String? = null
) {
    val activeDialogue: DialogueLine? get() = dialogueQueue.firstOrNull()
}

data class JsCommand(val id: Long, val script: String)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = GameProgressRepository(application)
    val voiceManager = VoiceManager(application)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var jsSeq = 0L

    init {
        val savedProgress = repo.loadProgress()
        val savedSettings = repo.loadSettings()
        val lang = savedProgress.language ?: AppLanguage.ENGLISH

        voiceManager.setFallbackAudioCallback { speakerId, syllables ->
            dispatchJs("window.GameBridge && window.GameBridge.playVoiceCadence('${speakerId}', $syllables);")
        }

        // Always greet with Language Selection on very first launch; let user switch anytime
        val startScreen = if (savedProgress.language == null) {
            GameScreen.LANGUAGE_SELECT
        } else {
            GameScreen.MAIN_MENU
        }

        _uiState.value = GameUiState(
            screen = startScreen,
            language = lang,
            progress = savedProgress,
            settings = savedSettings,
            activeLevelNumber = savedProgress.lastPlayedLevel,
            isNativeSindhiVoice = voiceManager.isNativeSindhiVoiceAvailable()
        )
    }

    private fun dispatchJs(script: String) {
        jsSeq++
        _uiState.update { it.copy(pendingJsCommand = JsCommand(jsSeq, script)) }
    }

    fun consumeJsCommand(id: Long) {
        _uiState.update {
            if (it.pendingJsCommand?.id == id) it.copy(pendingJsCommand = null) else it
        }
    }

    fun selectLanguage(lang: AppLanguage, goToMainMenu: Boolean = true) {
        val updatedProgress = _uiState.value.progress.copy(language = lang)
        repo.saveProgress(updatedProgress)
        _uiState.update {
            it.copy(
                language = lang,
                progress = updatedProgress,
                screen = if (goToMainMenu && it.screen == GameScreen.LANGUAGE_SELECT) GameScreen.MAIN_MENU else it.screen,
                isNativeSindhiVoice = voiceManager.isNativeSindhiVoiceAvailable()
            )
        }
        dispatchJs("window.GameBridge && window.GameBridge.setLanguage('${lang.code}');")
    }

    fun openLanguageScreen() {
        voiceManager.stop()
        _uiState.update { it.copy(screen = GameScreen.LANGUAGE_SELECT, showSettings = false) }
    }

    fun navigateTo(screen: GameScreen) {
        voiceManager.stop()
        if (screen != GameScreen.PLAYING) {
            dispatchJs("window.GameBridge && window.GameBridge.setPaused(true);")
        }
        _uiState.update {
            it.copy(
                screen = screen,
                isPaused = false,
                levelCompleteInfo = null,
                showLibrary = false,
                dialogueQueue = emptyList()
            )
        }
    }

    fun startOrContinueGame(continueLast: Boolean) {
        val target = if (continueLast) {
            _uiState.value.progress.lastPlayedLevel.coerceIn(1, _uiState.value.progress.highestUnlockedLevel)
        } else {
            1
        }
        launchLevel(target)
    }

    fun launchLevel(levelNumber: Int) {
        val unlocked = _uiState.value.progress.highestUnlockedLevel
        if (levelNumber > unlocked) {
            val hint = if (_uiState.value.language == AppLanguage.SINDHI) {
                "مرحلو $levelNumber کولڻ لاءِ اڳيون مرحلو مڪمل ڪريو"
            } else {
                "Complete Level ${levelNumber - 1} first to unlock Level $levelNumber"
            }
            _uiState.update { it.copy(snackbarMessage = hint) }
            return
        }
        voiceManager.stop()
        val updatedProgress = _uiState.value.progress.copy(lastPlayedLevel = levelNumber)
        repo.saveProgress(updatedProgress)
        val alreadyPlaying = _uiState.value.screen == GameScreen.PLAYING
        _uiState.update {
            it.copy(
                screen = GameScreen.PLAYING,
                activeLevelNumber = levelNumber,
                progress = updatedProgress,
                isPaused = false,
                showLibrary = false,
                showInventory = false,
                levelCompleteInfo = null,
                dialogueQueue = emptyList(),
                hud = it.hud.copy(
                    levelNumber = levelNumber,
                    isPlayerDown = false,
                    isGameReady = if (alreadyPlaying) it.hud.isGameReady else false
                )
            )
        }
        if (alreadyPlaying) {
            dispatchJs("window.GameBridge && window.GameBridge.loadLevel($levelNumber);")
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun setPaused(paused: Boolean) {
        _uiState.update { it.copy(isPaused = paused) }
        dispatchJs("window.GameBridge && window.GameBridge.setPaused($paused);")
        if (paused) voiceManager.stop()
    }

    fun toggleSettings(open: Boolean) {
        _uiState.update { it.copy(showSettings = open) }
        if (_uiState.value.screen == GameScreen.PLAYING) {
            dispatchJs("window.GameBridge && window.GameBridge.setPaused(${open || _uiState.value.isPaused});")
        }
    }

    fun toggleInventory() {
        _uiState.update { it.copy(showInventory = !it.showInventory) }
    }

    fun closeLibrary() {
        _uiState.update { it.copy(showLibrary = false) }
        dispatchJs("window.GameBridge && window.GameBridge.setPaused(false);")
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(_uiState.value.settings)
        repo.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
        val json = escapeJs(repo.settingsToJson(next))
        dispatchJs("window.GameBridge && window.GameBridge.applySettings('$json');")
    }

    fun setGraphicsQuality(q: GraphicsQuality) = updateSettings { it.copy(graphicsQuality = q) }
    fun setWeatherMode(w: WeatherMode) = updateSettings { it.copy(weatherMode = w) }
    fun toggleMute() = updateSettings { it.copy(masterSound = !it.masterSound) }

    fun resetAllProgress() {
        voiceManager.stop()
        val fresh = repo.resetProgress(_uiState.value.language)
        _uiState.update {
            it.copy(
                progress = fresh,
                activeLevelNumber = 1,
                showSettings = false,
                levelCompleteInfo = null
            )
        }
        val json = escapeJs(repo.progressToJson(fresh))
        dispatchJs("window.GameBridge && window.GameBridge.syncProgress('$json');")
    }

    fun playCharacterSample(speakerId: String, text: String) {
        voiceManager.speakSample(speakerId, text, _uiState.value.language, _uiState.value.settings)
    }

    fun replayCurrentDialogue() {
        val line = _uiState.value.activeDialogue ?: return
        voiceManager.speakDialogue(line, _uiState.value.language, _uiState.value.settings)
    }

    fun advanceDialogue() {
        voiceManager.stop()
        val remaining = _uiState.value.dialogueQueue.drop(1)
        _uiState.update { it.copy(dialogueQueue = remaining) }
        if (remaining.isNotEmpty()) {
            voiceManager.speakDialogue(remaining.first(), _uiState.value.language, _uiState.value.settings)
        } else {
            dispatchJs("window.GameBridge && window.GameBridge.setDialogueOpen(false);")
        }
    }

    // Callbacks invoked from WebView JavascriptInterface (posted onto main thread or thread-safe StateFlow updates)
    fun onWebGameReady(rendererMode: String) {
        val st = _uiState.value
        val sJson = escapeJs(repo.settingsToJson(st.settings))
        val pJson = escapeJs(repo.progressToJson(st.progress))
        _uiState.update {
            it.copy(
                hud = it.hud.copy(isGameReady = true, rendererMode = rendererMode),
                isNativeSindhiVoice = voiceManager.isNativeSindhiVoiceAvailable()
            )
        }
        dispatchJs(
            "window.GameBridge.setLanguage('${st.language.code}');" +
                "window.GameBridge.applySettings('$sJson');" +
                "window.GameBridge.syncProgress('$pJson');" +
                "window.GameBridge.loadLevel(${st.activeLevelNumber});"
        )
    }

    fun onWebHudUpdate(jsonStr: String) {
        try {
            val o = JSONObject(jsonStr)
            val objsArr = o.optJSONArray("objs") ?: JSONArray()
            val objs = ArrayList<ObjectiveItem>(objsArr.length())
            for (i in 0 until objsArr.length()) {
                val jo = objsArr.getJSONObject(i)
                val c = jo.optInt("c", 0)
                val t = jo.optInt("t", 1)
                objs.add(
                    ObjectiveItem(
                        id = jo.optString("id"),
                        labelEn = jo.optString("le"),
                        labelSd = jo.optString("ls"),
                        current = c,
                        target = t,
                        completed = c >= t
                    )
                )
            }
            val blipsArr = o.optJSONArray("blips") ?: JSONArray()
            val blips = ArrayList<MinimapBlip>(blipsArr.length())
            for (i in 0 until blipsArr.length()) {
                val jb = blipsArr.getJSONObject(i)
                blips.add(
                    MinimapBlip(
                        x = jb.optDouble("x", 0.0).toFloat(),
                        z = jb.optDouble("z", 0.0).toFloat(),
                        type = jb.optString("t", "landmark"),
                        label = jb.optString("l", "")
                    )
                )
            }
            val invObj = o.optJSONObject("inv")
            val inv = if (invObj != null) {
                InventoryState(
                    wheat = invObj.optInt("wheat", 0),
                    seeds = invObj.optInt("seeds", 0),
                    waterCans = invObj.optInt("waterCans", 0),
                    goatFeed = invObj.optInt("goatFeed", 0),
                    milk = invObj.optInt("milk", 0),
                    medkits = invObj.optInt("medkits", 0)
                )
            } else InventoryState()

            val vehId = o.optString("veh", "foot")
            val veh = VehicleMode.entries.firstOrNull { it.id == vehId } ?: VehicleMode.FOOT
            val wId = o.optString("w", "clear")
            val wm = WeatherMode.entries.firstOrNull { it.id == wId } ?: WeatherMode.CLEAR

            val ta = if (o.isNull("ta")) null else o.optDouble("ta").toFloat()
            val td = if (o.isNull("td")) null else o.optInt("td")

            _uiState.update { st ->
                st.copy(
                    hud = HudSnapshot(
                        levelNumber = o.optInt("lv", st.activeLevelNumber),
                        health = o.optInt("hp", 100),
                        stamina = o.optInt("st", 100),
                        playerX = o.optDouble("px", 0.0).toFloat(),
                        playerZ = o.optDouble("pz", 0.0).toFloat(),
                        playerYaw = o.optDouble("py", 0.0).toFloat(),
                        cameraYaw = o.optDouble("cy", 0.0).toFloat(),
                        speedKmh = o.optInt("spd", 0),
                        vehicleMode = veh,
                        carryingPassenger = o.optBoolean("pass", false),
                        carryingGoat = o.optBoolean("goat", false),
                        timeHour = o.optDouble("hr", 9.0).toFloat(),
                        weatherMode = wm,
                        currentZoneEn = o.optString("ze", "Haji Jawan Kalhoro"),
                        currentZoneSd = o.optString("zs", "حاجي جوان ڪلهوڙو"),
                        interactPromptEn = o.optString("ie", ""),
                        interactPromptSd = o.optString("is", ""),
                        interactType = o.optString("it", ""),
                        isBlocking = o.optBoolean("blk", false),
                        rendererMode = o.optString("rm", st.hud.rendererMode),
                        objectives = objs,
                        targetAngleRad = ta,
                        targetDistanceM = td,
                        blips = blips,
                        inventory = inv,
                        score = o.optInt("sc", 0),
                        toastEn = o.optString("te", ""),
                        toastSd = o.optString("ts", ""),
                        isGameReady = true,
                        isPlayerDown = o.optBoolean("dn", false)
                    )
                )
            }
        } catch (_: Exception) {
        }
    }

    fun onWebDialogue(jsonStr: String) {
        try {
            val arr = JSONArray(jsonStr)
            val lines = ArrayList<DialogueLine>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                lines.add(
                    DialogueLine(
                        clipId = o.optString("clipId", "line_$i"),
                        speakerId = o.optString("speakerId", "ahmed"),
                        speakerEn = o.optString("speakerEn", ""),
                        speakerSd = o.optString("speakerSd", ""),
                        textEn = o.optString("textEn", ""),
                        textSd = o.optString("textSd", "")
                    )
                )
            }
            if (lines.isNotEmpty()) {
                _uiState.update { it.copy(dialogueQueue = lines) }
                voiceManager.speakDialogue(lines.first(), _uiState.value.language, _uiState.value.settings)
            }
        } catch (_: Exception) {
        }
    }

    fun onWebOpenLibrary() {
        _uiState.update { it.copy(showLibrary = true) }
        dispatchJs("window.GameBridge && window.GameBridge.setPaused(true);")
    }

    fun onWebLevelComplete(jsonStr: String) {
        try {
            val o = JSONObject(jsonStr)
            val lv = o.optInt("levelNumber", _uiState.value.activeLevelNumber)
            val earned = o.optInt("scoreEarned", 200)
            val wheat = o.optInt("wheat", 0)
            val prev = _uiState.value.progress
            val nextHighest = maxOf(prev.highestUnlockedLevel, (lv + 1).coerceAtMost(9))
            val updated = prev.copy(
                highestUnlockedLevel = nextHighest,
                completedLevels = prev.completedLevels + lv,
                lastPlayedLevel = nextHighest,
                totalWheatHarvested = maxOf(prev.totalWheatHarvested, wheat),
                heroScore = prev.heroScore + earned
            )
            repo.saveProgress(updated)
            _uiState.update {
                it.copy(
                    progress = updated,
                    levelCompleteInfo = LevelCompleteInfo(
                        levelNumber = lv,
                        scoreEarned = earned,
                        hasNextLevel = lv < 9
                    )
                )
            }
            dispatchJs("window.GameBridge && window.GameBridge.setHighestUnlocked($nextHighest);")
        } catch (_: Exception) {
        }
    }

    fun onWebFinalCelebration(earned: Int) {
        val prev = _uiState.value.progress
        val updated = prev.copy(
            highestUnlockedLevel = 9,
            completedLevels = prev.completedLevels + 9,
            lastPlayedLevel = 9,
            heroScore = prev.heroScore + earned
        )
        repo.saveProgress(updated)
        _uiState.update {
            it.copy(
                progress = updated,
                screen = GameScreen.FINAL_CELEBRATION,
                levelCompleteInfo = null
            )
        }
    }

    fun getSettingsJson(): String = repo.settingsToJson(_uiState.value.settings)
    fun getProgressJson(): String = repo.progressToJson(_uiState.value.progress)

    private fun escapeJs(s: String): String =
        s.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "")

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
