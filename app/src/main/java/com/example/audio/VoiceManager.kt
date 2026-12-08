package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.data.AppLanguage
import com.example.data.DialogueLine
import com.example.data.GameSettings
import java.util.Locale

/**
 * Character-aware voice manager supporting:
 * 1) Prerecorded audio clips placed under assets/voices/{sd|en}/{clipId}.mp3 (or .ogg/.wav)
 * 2) Native Android TextToSpeech with distinct pitch/rate per character and Sindhi/Urdu/English locales
 * 3) Graceful callback to procedural Web Audio fallback cadence when a Sindhi TTS pack is absent
 */
class VoiceManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var mediaPlayer: MediaPlayer? = null
    private var sindhiTtsAvailable = false
    private var fallbackTtsLocale: Locale? = null
    private var onFallbackAudioNeeded: ((speakerId: String, syllableCount: Int) -> Unit)? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.w(TAG, "TTS initialization skipped: ${e.message}")
        }
    }

    fun setFallbackAudioCallback(cb: (speakerId: String, syllableCount: Int) -> Unit) {
        onFallbackAudioNeeded = cb
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            ttsReady = false
            return
        }
        val engine = tts ?: return
        ttsReady = true

        // Check for genuine Sindhi locale first, then regional Arabic-script phonetic fallbacks
        val sdLocales = listOf(
            Locale.Builder().setLanguage("sd").setRegion("PK").build(),
            Locale.Builder().setLanguage("sd").build()
        )
        for (loc in sdLocales) {
            val res = engine.isLanguageAvailable(loc)
            if (res >= TextToSpeech.LANG_AVAILABLE) {
                sindhiTtsAvailable = true
                fallbackTtsLocale = loc
                break
            }
        }
        if (!sindhiTtsAvailable) {
            val ur = Locale.Builder().setLanguage("ur").setRegion("PK").build()
            if (engine.isLanguageAvailable(ur) >= TextToSpeech.LANG_AVAILABLE) {
                fallbackTtsLocale = ur
            }
        }
    }

    fun isNativeSindhiVoiceAvailable(): Boolean = sindhiTtsAvailable

    fun speakDialogue(line: DialogueLine, language: AppLanguage, settings: GameSettings) {
        stop()
        if (!settings.masterSound || settings.voiceVolume <= 0.02f) return

        // 1. Check prerecorded character voice asset first
        val assetPlayed = tryPlayPrerecordedAsset(
            langCode = language.code,
            speakerId = line.speakerId,
            clipId = line.clipId,
            volume = settings.voiceVolume
        )
        if (assetPlayed) return

        val text = line.text(language).trim()
        if (text.isEmpty()) return

        val profile = voiceProfileFor(line.speakerId)

        // 2. Try native Android TextToSpeech
        val engine = tts
        if (ttsReady && engine != null) {
            val targetLocale = if (language == AppLanguage.SINDHI) {
                fallbackTtsLocale
            } else {
                Locale.US
            }

            if (targetLocale != null) {
                val res = engine.setLanguage(targetLocale)
                if (res >= TextToSpeech.LANG_AVAILABLE) {
                    engine.setPitch(profile.first)
                    engine.setSpeechRate(profile.second)
                    val params = Bundle().apply {
                        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.voiceVolume)
                    }
                    val spoken = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, line.clipId)
                    if (spoken == TextToSpeech.SUCCESS) {
                        return
                    }
                }
            }
        }

        // 3. Fallback expressive character cadence tone via Web Audio
        if (settings.fallbackVoiceChime) {
            val syllables = text.split(" ").size.coerceIn(3, 12)
            onFallbackAudioNeeded?.invoke(line.speakerId, syllables)
        }
    }

    fun speakSample(speakerId: String, text: String, language: AppLanguage, settings: GameSettings) {
        speakDialogue(
            DialogueLine(
                clipId = "sample_$speakerId",
                speakerId = speakerId,
                speakerEn = speakerId,
                speakerSd = speakerId,
                textEn = text,
                textSd = text
            ),
            language = language,
            settings = settings
        )
    }

    private fun tryPlayPrerecordedAsset(
        langCode: String,
        speakerId: String,
        clipId: String,
        volume: Float
    ): Boolean {
        val candidates = listOf(
            "voices/$langCode/$speakerId/$clipId.mp3",
            "voices/$langCode/$speakerId/$clipId.ogg",
            "voices/$langCode/$clipId.mp3"
        )
        for (path in candidates) {
            try {
                val afd = context.assets.openFd(path)
                val mp = MediaPlayer().apply {
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                    setVolume(volume, volume)
                    setOnCompletionListener { it.release(); if (mediaPlayer === it) mediaPlayer = null }
                    prepare()
                    start()
                }
                mediaPlayer = mp
                return true
            } catch (_: Exception) {
                // Prerecorded clip not bundled; try next candidate or TTS/fallback
            }
        }
        return false
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun release() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        ttsReady = false
    }

    private fun voiceProfileFor(speakerId: String): Pair<Float, Float> = when (speakerId) {
        "ahmed" -> 0.96f to 0.94f
        "ali" -> 1.08f to 0.99f
        "aamir" -> 0.86f to 0.90f
        "ashan" -> 1.15f to 1.05f
        "nazeer" -> 0.80f to 0.86f
        "azeez" -> 0.90f to 0.90f
        "umar" -> 1.02f to 0.92f
        "baag" -> 0.82f to 0.92f
        "doctor" -> 0.94f to 0.92f
        "patient", "villager" -> 1.05f to 0.96f
        "enemy", "boss" -> 0.72f to 0.96f
        else -> 1.0f to 0.95f
    }

    companion object {
        private const val TAG = "SindhiVoiceManager"
    }
}
