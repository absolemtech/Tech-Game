package com.example.ui.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.example.data.AppPreferences
import java.io.IOException

/** Eventos hápticos discretos — pulsos cortos, nunca patrones largos/insistentes. */
private enum class HapticEvent { CLICK, CONFIRM, REJECT, HIGHLIGHT }

/**
 * Efectos cortos. `assetFile` es una ruta dentro de `assets/` (NO `res/raw`): así
 * un asset ausente falla con IOException capturable en vez de romper la build.
 * Producción (P2) todavía no colocó los .ogg reales — ver assets/audio/README.md.
 */
private enum class SfxEvent(val assetFile: String) {
    CLICK("audio/sfx_click.ogg"),
    CORRECT("audio/sfx_correct.ogg"),
    ERROR("audio/sfx_error.ogg"),
    CHEST("audio/sfx_chest.ogg"),
    LEVEL_UP("audio/sfx_levelup.ogg")
}

/**
 * Única puerta de entrada a música, efectos y vibración (P2). Contrato:
 *  - Nunca toca el volumen GLOBAL del dispositivo, solo el de sus propios players.
 *  - Assets ausentes (placeholders sin proveer aún) NUNCA crashean: se loguean y
 *    la acción correspondiente queda silenciosa hasta que se coloquen los .ogg reales.
 *  - `applyPreferences` es la única forma de cambiar toggles/volúmenes en caliente.
 *  - Lifecycle: `onAppBackground`/`onAppForeground`/`release` deben llamarse desde
 *    la Activity (ver MainActivity) — este manager no se auto-observa.
 */
class SoundManager private constructor(private val appContext: Context) {

    private var preferences: AppPreferences = AppPreferences()

    private var musicPlayer: MediaPlayer? = null
    private var musicPrepared = false
    private var musicAssetMissing = false
    private var wasMusicPlayingBeforeFocusLoss = false

    private var soundPool: SoundPool? = null
    private val sfxSoundIds = mutableMapOf<SfxEvent, Int>()

    private val audioManager: AudioManager? =
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var focusRequest: AudioFocusRequest? = null

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    init {
        setupSoundPool()
    }

    private fun setupSoundPool() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build()
        soundPool = pool
        SfxEvent.entries.forEach { event ->
            try {
                appContext.assets.openFd(event.assetFile).use { afd ->
                    sfxSoundIds[event] = pool.load(afd, 1)
                }
            } catch (e: IOException) {
                Log.i("SoundManager", "SFX asset ausente (placeholder, no rompe nada): ${event.assetFile}")
            }
        }
    }

    /** Única forma de cambiar toggles/volúmenes. Aplica inmediatamente. */
    fun applyPreferences(prefs: AppPreferences) {
        val musicJustEnabled = !preferences.musicEnabled && prefs.musicEnabled
        preferences = prefs
        val vol = volumeFraction(prefs.musicVolume)
        musicPlayer?.setVolume(vol, vol)
        when {
            !prefs.musicEnabled -> pauseMusic()
            musicPlayer == null -> startMusic()
            musicJustEnabled -> resumeMusicIfAllowed()
        }
    }

    private fun volumeFraction(percent: Int): Float = percent.coerceIn(0, 100) / 100f

    private fun startMusic() {
        if (!preferences.musicEnabled || musicAssetMissing) return
        val player = MediaPlayer()
        try {
            appContext.assets.openFd("audio/music_loop.ogg").use { afd ->
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
        } catch (e: IOException) {
            Log.i("SoundManager", "Música ausente (placeholder, no rompe nada): audio/music_loop.ogg")
            musicAssetMissing = true
            player.release()
            return
        }
        player.isLooping = true
        val vol = volumeFraction(preferences.musicVolume)
        player.setVolume(vol, vol)
        player.setOnPreparedListener {
            musicPrepared = true
            if (preferences.musicEnabled && requestAudioFocus()) {
                try { it.start() } catch (ex: IllegalStateException) { /* estado inválido, ignorar */ }
            }
        }
        try {
            player.prepareAsync()
            musicPlayer = player
        } catch (e: IllegalStateException) {
            player.release()
        }
    }

    private fun resumeMusicIfAllowed() {
        if (!preferences.musicEnabled) return
        val player = musicPlayer
        if (player == null) {
            startMusic()
            return
        }
        if (musicPrepared && requestAudioFocus()) {
            try {
                if (!player.isPlaying) player.start()
            } catch (e: IllegalStateException) { /* estado inválido, ignorar */ }
        }
    }

    private fun pauseMusic() {
        val player = musicPlayer ?: return
        if (!musicPrepared) return
        try {
            if (player.isPlaying) player.pause()
        } catch (e: IllegalStateException) { /* estado inválido, ignorar */ }
    }

    private fun requestAudioFocus(): Boolean {
        val am = audioManager ?: return true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attrs)
                .setOnAudioFocusChangeListener { change -> handleFocusChange(change) }
                .build()
            focusRequest = request
            return am.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
        @Suppress("DEPRECATION")
        val result = am.requestAudioFocus(
            { change -> handleFocusChange(change) },
            AudioManager.STREAM_MUSIC,
            AudioManager.AUDIOFOCUS_GAIN
        )
        return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    private fun handleFocusChange(focusChange: Int) {
        val vol = volumeFraction(preferences.musicVolume)
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                wasMusicPlayingBeforeFocusLoss = musicPlayer?.isPlaying == true
                pauseMusic()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                musicPlayer?.setVolume(vol * 0.3f, vol * 0.3f)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                musicPlayer?.setVolume(vol, vol)
                if (wasMusicPlayingBeforeFocusLoss && preferences.musicEnabled) resumeMusicIfAllowed()
                wasMusicPlayingBeforeFocusLoss = false
            }
        }
    }

    /** Enviar a segundo plano: pausa música (no libera reproductores). */
    fun onAppBackground() {
        pauseMusic()
    }

    /** Volver a primer plano: reanuda música SOLO si sigue habilitada. */
    fun onAppForeground() {
        if (preferences.musicEnabled) resumeMusicIfAllowed()
    }

    /** Libera TODOS los reproductores. Llamar solo desde Activity.onDestroy(). */
    fun release() {
        musicPlayer?.release()
        musicPlayer = null
        musicPrepared = false
        soundPool?.release()
        soundPool = null
        sfxSoundIds.clear()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager?.abandonAudioFocusRequest(it) }
        }
        focusRequest = null
    }

    private fun playSfx(event: SfxEvent) {
        if (!preferences.soundEffectsEnabled) return
        val pool = soundPool ?: return
        val id = sfxSoundIds[event] ?: return // asset ausente todavía: silencioso
        val vol = volumeFraction(preferences.soundEffectsVolume)
        pool.play(id, vol, vol, 1, 0, 1f)
    }

    private fun vibrate(event: HapticEvent) {
        if (!preferences.hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        // Pulsos cortos y discretos — nada de patrones largos ni por recomposición/timers.
        val millis = when (event) {
            HapticEvent.CLICK -> 15L
            HapticEvent.CONFIRM -> 25L
            HapticEvent.REJECT -> 40L
            HapticEvent.HIGHLIGHT -> 35L
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(millis)
        }
    }

    // === API pública consumida por GameViewModel — nombres/firmas preservados ===
    fun playClick() { playSfx(SfxEvent.CLICK); vibrate(HapticEvent.CLICK) }
    fun playLevelUp() { playSfx(SfxEvent.LEVEL_UP); vibrate(HapticEvent.HIGHLIGHT) }
    fun playOpenChest() { playSfx(SfxEvent.CHEST); vibrate(HapticEvent.HIGHLIGHT) }
    fun playMatchSuccess() { playSfx(SfxEvent.CORRECT); vibrate(HapticEvent.CONFIRM) }
    fun playError() { playSfx(SfxEvent.ERROR); vibrate(HapticEvent.REJECT) }

    companion object {
        @Volatile
        private var instance: SoundManager? = null

        fun getInstance(context: Context): SoundManager {
            return instance ?: synchronized(this) {
                instance ?: SoundManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
