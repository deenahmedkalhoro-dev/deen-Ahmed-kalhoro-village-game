package com.example.data

enum class AppLanguage(val code: String) {
    SINDHI("sd"),
    ENGLISH("en")
}

enum class GraphicsQuality(val id: String) {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high")
}

enum class WeatherMode(val id: String) {
    CLEAR("clear"),
    BREEZE("breeze"),
    RAIN("rain")
}

enum class VehicleMode(val id: String) {
    FOOT("foot"),
    BIKE("bike"),
    HORSE("horse"),
    TRACTOR("tractor")
}

enum class GameScreen {
    LANGUAGE_SELECT,
    MAIN_MENU,
    LEVEL_SELECT,
    VILLAGE_GUIDE,
    PLAYING,
    FINAL_CELEBRATION
}

data class BiText(
    val en: String,
    val sd: String
) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) sd else en
}

data class LevelDefinition(
    val number: Int,
    val title: BiText,
    val subtitle: BiText,
    val description: BiText,
    val locationFocus: BiText,
    val iconKey: String,
    val unlockReward: BiText
)

data class CharacterProfile(
    val id: String,
    val name: BiText,
    val role: BiText,
    val bio: BiText,
    val sampleLine: BiText,
    val accentHex: Long,
    val voicePitch: Float,
    val voiceRate: Float
)

data class LandmarkInfo(
    val id: String,
    val name: BiText,
    val description: BiText,
    val worldX: Float,
    val worldZ: Float,
    val colorHex: Long
)

data class LibraryBook(
    val id: String,
    val title: BiText,
    val author: BiText,
    val pages: List<BiText>
)

data class GameSettings(
    val masterSound: Boolean = true,
    val musicVolume: Float = 0.55f,
    val sfxVolume: Float = 0.85f,
    val voiceVolume: Float = 0.95f,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val dayNightCycle: Boolean = true,
    val weatherMode: WeatherMode = WeatherMode.CLEAR,
    val showSubtitles: Boolean = true,
    val fallbackVoiceChime: Boolean = true
)

data class GameProgress(
    val language: AppLanguage? = null,
    val highestUnlockedLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val lastPlayedLevel: Int = 1,
    val totalWheatHarvested: Int = 0,
    val totalGoatsCared: Int = 0,
    val totalEnemiesDefeated: Int = 0,
    val heroScore: Int = 0
)

data class ObjectiveItem(
    val id: String,
    val labelEn: String,
    val labelSd: String,
    val current: Int,
    val target: Int,
    val completed: Boolean
) {
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) labelSd else labelEn
}

data class MinimapBlip(
    val x: Float,
    val z: Float,
    val type: String, // landmark, npc, target, enemy, vehicle, goat
    val label: String = ""
)

data class InventoryState(
    val wheat: Int = 0,
    val seeds: Int = 6,
    val waterCans: Int = 4,
    val goatFeed: Int = 5,
    val milk: Int = 0,
    val medkits: Int = 2
)

data class DialogueLine(
    val clipId: String,
    val speakerId: String,
    val speakerEn: String,
    val speakerSd: String,
    val textEn: String,
    val textSd: String
) {
    fun speaker(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) speakerSd else speakerEn
    fun text(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) textSd else textEn
}

data class HudSnapshot(
    val levelNumber: Int = 1,
    val health: Int = 100,
    val maxHealth: Int = 100,
    val stamina: Int = 100,
    val maxStamina: Int = 100,
    val playerX: Float = 0f,
    val playerZ: Float = 0f,
    val playerYaw: Float = 0f,
    val cameraYaw: Float = 0f,
    val speedKmh: Int = 0,
    val vehicleMode: VehicleMode = VehicleMode.FOOT,
    val carryingPassenger: Boolean = false,
    val carryingGoat: Boolean = false,
    val timeOfDayLabel: String = "Morning",
    val timeHour: Float = 9.5f,
    val weatherMode: WeatherMode = WeatherMode.CLEAR,
    val currentZoneEn: String = "Village Square",
    val currentZoneSd: String = "ڳوٺ جو چوڪ",
    val interactPromptEn: String = "",
    val interactPromptSd: String = "",
    val interactType: String = "",
    val canFight: Boolean = true,
    val isBlocking: Boolean = false,
    val rendererMode: String = "WebGL",
    val objectives: List<ObjectiveItem> = emptyList(),
    val targetAngleRad: Float? = null,
    val targetDistanceM: Int? = null,
    val blips: List<MinimapBlip> = emptyList(),
    val inventory: InventoryState = InventoryState(),
    val score: Int = 0,
    val toastEn: String = "",
    val toastSd: String = "",
    val isGameReady: Boolean = false,
    val isPlayerDown: Boolean = false
)

data class LevelCompleteInfo(
    val levelNumber: Int,
    val scoreEarned: Int,
    val hasNextLevel: Boolean
)
