package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.speech.tts.TextToSpeech
import com.example.R
import java.util.Locale

class OfflineAudioEngine(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsArabicReady: Boolean = false

    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<SfxType, Int>()
    private var ambientPlayer: MediaPlayer? = null
    private var activeRawPlayer: MediaPlayer? = null

    @Volatile
    var sfxVolume: Float = 0.85f

    @Volatile
    var musicVolume: Float = 0.45f
        set(value) {
            field = value
            ambientPlayer?.setVolume(value * 0.25f, value * 0.25f)
        }

    enum class SfxType {
        TAP, STEP, SUCCESS, WRONG, COLLECT, UNLOCK, VOICE_CHIME
    }

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attrs)
            .build()

        soundIds[SfxType.TAP] = soundPool.load(appContext, R.raw.sfx_tap, 1)
        soundIds[SfxType.STEP] = soundPool.load(appContext, R.raw.sfx_step, 1)
        soundIds[SfxType.SUCCESS] = soundPool.load(appContext, R.raw.sfx_success, 1)
        soundIds[SfxType.WRONG] = soundPool.load(appContext, R.raw.sfx_wrong, 1)
        soundIds[SfxType.COLLECT] = soundPool.load(appContext, R.raw.sfx_collect, 1)
        soundIds[SfxType.UNLOCK] = soundPool.load(appContext, R.raw.sfx_unlock, 1)
        soundIds[SfxType.VOICE_CHIME] = soundPool.load(appContext, R.raw.sfx_voice_chime, 1)

        try {
            tts = TextToSpeech(appContext, this)
        } catch (_: Throwable) {
            ttsArabicReady = false
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val res = tts?.setLanguage(Locale("ar"))
            ttsArabicReady = res != TextToSpeech.LANG_MISSING_DATA &&
                res != TextToSpeech.LANG_NOT_SUPPORTED
            tts?.setSpeechRate(0.88f)
        } else {
            ttsArabicReady = false
        }
    }

    fun playSfx(type: SfxType) {
        if (sfxVolume <= 0.01f) return
        val id = soundIds[type] ?: return
        soundPool.play(id, sfxVolume, sfxVolume, 1, 0, 1.0f)
    }

    /**
     * Plays Arabic pronunciation offline:
     * 1. If a packaged raw audio resource name is provided, plays it.
     * 2. Uses offline device Arabic TTS if available.
     * 3. Gracefully plays the gentle voice chime so the UI remains responsive even if the device
     *    lacks an installed Arabic TTS voice pack.
     * Returns true if full spoken TTS or raw asset played, false if chime fallback was used.
     */
    fun speakArabic(arabicText: String, audioAssetPath: String = ""): Boolean {
        val cleanText = if (audioAssetPath.startsWith("tts:")) {
            audioAssetPath.removePrefix("tts:").ifBlank { arabicText }
        } else {
            arabicText
        }

        if (audioAssetPath.startsWith("raw:")) {
            val rawName = audioAssetPath.removePrefix("raw:")
            val resId = appContext.resources.getIdentifier(rawName, "raw", appContext.packageName)
            if (resId != 0) {
                try {
                    activeRawPlayer?.let { prev ->
                        try {
                            if (prev.isPlaying) prev.stop()
                            prev.release()
                        } catch (_: Throwable) {}
                    }
                    activeRawPlayer = null
                    val mp = MediaPlayer.create(appContext, resId)
                    if (mp != null) {
                        activeRawPlayer = mp
                        mp.setVolume(sfxVolume, sfxVolume)
                        mp.setOnCompletionListener { completed ->
                            if (activeRawPlayer === completed) activeRawPlayer = null
                            try { completed.release() } catch (_: Throwable) {}
                        }
                        mp.setOnErrorListener { errored, _, _ ->
                            if (activeRawPlayer === errored) activeRawPlayer = null
                            try { errored.release() } catch (_: Throwable) {}
                            true
                        }
                        mp.start()
                        return true
                    }
                } catch (_: Throwable) {
                    // Fallback below
                }
            }
        }

        if (ttsArabicReady && cleanText.isNotBlank()) {
            try {
                tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "rihla_${cleanText.hashCode()}")
                return true
            } catch (_: Throwable) {
                // Fallback to offline chime
            }
        }

        playSfx(SfxType.VOICE_CHIME)
        return false
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {}
        try {
            activeRawPlayer?.release()
            activeRawPlayer = null
        } catch (_: Throwable) {}
        try {
            ambientPlayer?.release()
            ambientPlayer = null
        } catch (_: Throwable) {}
        soundPool.release()
    }
}
