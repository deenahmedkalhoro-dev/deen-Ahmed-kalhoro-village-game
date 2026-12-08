package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class GameProgressRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProgress(): GameProgress {
        val langCode = prefs.getString(KEY_LANG, null)
        val lang = when (langCode) {
            AppLanguage.SINDHI.code -> AppLanguage.SINDHI
            AppLanguage.ENGLISH.code -> AppLanguage.ENGLISH
            else -> null
        }
        val completedRaw = prefs.getString(KEY_COMPLETED, "") ?: ""
        val completed = completedRaw
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..9 }
            .toSet()
        val highest = prefs.getInt(KEY_HIGHEST_LEVEL, 1).coerceIn(1, 9)
        val lastPlayed = prefs.getInt(KEY_LAST_LEVEL, highest).coerceIn(1, highest)

        return GameProgress(
            language = lang,
            highestUnlockedLevel = highest,
            completedLevels = completed,
            lastPlayedLevel = lastPlayed,
            totalWheatHarvested = prefs.getInt(KEY_WHEAT, 0),
            totalGoatsCared = prefs.getInt(KEY_GOATS, 0),
            totalEnemiesDefeated = prefs.getInt(KEY_ENEMIES, 0),
            heroScore = prefs.getInt(KEY_SCORE, 0)
        )
    }

    fun saveProgress(progress: GameProgress) {
        prefs.edit()
            .putString(KEY_LANG, progress.language?.code)
            .putInt(KEY_HIGHEST_LEVEL, progress.highestUnlockedLevel.coerceIn(1, 9))
            .putString(KEY_COMPLETED, progress.completedLevels.sorted().joinToString(","))
            .putInt(KEY_LAST_LEVEL, progress.lastPlayedLevel.coerceIn(1, 9))
            .putInt(KEY_WHEAT, progress.totalWheatHarvested)
            .putInt(KEY_GOATS, progress.totalGoatsCared)
            .putInt(KEY_ENEMIES, progress.totalEnemiesDefeated)
            .putInt(KEY_SCORE, progress.heroScore)
            .apply()
    }

    fun loadSettings(): GameSettings {
        val q = prefs.getString(KEY_QUALITY, GraphicsQuality.MEDIUM.id)
        val quality = GraphicsQuality.entries.firstOrNull { it.id == q } ?: GraphicsQuality.MEDIUM
        val w = prefs.getString(KEY_WEATHER, WeatherMode.CLEAR.id)
        val weather = WeatherMode.entries.firstOrNull { it.id == w } ?: WeatherMode.CLEAR

        return GameSettings(
            masterSound = prefs.getBoolean(KEY_MASTER_SOUND, true),
            musicVolume = prefs.getFloat(KEY_MUSIC_VOL, 0.55f).coerceIn(0f, 1f),
            sfxVolume = prefs.getFloat(KEY_SFX_VOL, 0.85f).coerceIn(0f, 1f),
            voiceVolume = prefs.getFloat(KEY_VOICE_VOL, 0.95f).coerceIn(0f, 1f),
            graphicsQuality = quality,
            dayNightCycle = prefs.getBoolean(KEY_DAY_NIGHT, true),
            weatherMode = weather,
            showSubtitles = prefs.getBoolean(KEY_SUBTITLES, true),
            fallbackVoiceChime = prefs.getBoolean(KEY_VOICE_FALLBACK, true)
        )
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putBoolean(KEY_MASTER_SOUND, settings.masterSound)
            .putFloat(KEY_MUSIC_VOL, settings.musicVolume)
            .putFloat(KEY_SFX_VOL, settings.sfxVolume)
            .putFloat(KEY_VOICE_VOL, settings.voiceVolume)
            .putString(KEY_QUALITY, settings.graphicsQuality.id)
            .putBoolean(KEY_DAY_NIGHT, settings.dayNightCycle)
            .putString(KEY_WEATHER, settings.weatherMode.id)
            .putBoolean(KEY_SUBTITLES, settings.showSubtitles)
            .putBoolean(KEY_VOICE_FALLBACK, settings.fallbackVoiceChime)
            .apply()
    }

    fun progressToJson(progress: GameProgress): String {
        val obj = JSONObject()
        obj.put("language", progress.language?.code ?: "en")
        obj.put("highestUnlockedLevel", progress.highestUnlockedLevel)
        obj.put("lastPlayedLevel", progress.lastPlayedLevel)
        obj.put("completedLevels", JSONArray(progress.completedLevels.sorted()))
        obj.put("heroScore", progress.heroScore)
        obj.put("totalWheatHarvested", progress.totalWheatHarvested)
        obj.put("totalGoatsCared", progress.totalGoatsCared)
        obj.put("totalEnemiesDefeated", progress.totalEnemiesDefeated)
        return obj.toString()
    }

    fun settingsToJson(settings: GameSettings): String {
        val obj = JSONObject()
        obj.put("masterSound", settings.masterSound)
        obj.put("musicVolume", settings.musicVolume.toDouble())
        obj.put("sfxVolume", settings.sfxVolume.toDouble())
        obj.put("voiceVolume", settings.voiceVolume.toDouble())
        obj.put("graphicsQuality", settings.graphicsQuality.id)
        obj.put("dayNightCycle", settings.dayNightCycle)
        obj.put("weatherMode", settings.weatherMode.id)
        obj.put("fallbackVoiceChime", settings.fallbackVoiceChime)
        return obj.toString()
    }

    fun resetProgress(keepLanguage: AppLanguage?): GameProgress {
        val fresh = GameProgress(language = keepLanguage)
        saveProgress(fresh)
        return fresh
    }

    companion object {
        private const val PREFS_NAME = "haji_jawan_kalhoro_save_v1"
        private const val KEY_LANG = "language"
        private const val KEY_HIGHEST_LEVEL = "highest_unlocked_level"
        private const val KEY_COMPLETED = "completed_levels"
        private const val KEY_LAST_LEVEL = "last_played_level"
        private const val KEY_WHEAT = "wheat_harvested"
        private const val KEY_GOATS = "goats_cared"
        private const val KEY_ENEMIES = "enemies_defeated"
        private const val KEY_SCORE = "hero_score"

        private const val KEY_MASTER_SOUND = "master_sound"
        private const val KEY_MUSIC_VOL = "music_vol"
        private const val KEY_SFX_VOL = "sfx_vol"
        private const val KEY_VOICE_VOL = "voice_vol"
        private const val KEY_QUALITY = "graphics_quality"
        private const val KEY_DAY_NIGHT = "day_night"
        private const val KEY_WEATHER = "weather"
        private const val KEY_SUBTITLES = "subtitles"
        private const val KEY_VOICE_FALLBACK = "voice_fallback"
    }
}
