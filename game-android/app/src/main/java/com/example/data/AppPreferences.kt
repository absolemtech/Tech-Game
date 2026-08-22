package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/** Escala de tamaño de texto aplicada globalmente desde el tema Compose. */
enum class TextScale(val multiplier: Float) {
    SMALL(0.90f),
    MEDIUM(1.00f),
    LARGE(1.15f)
}

/** Familia tipográfica aplicada globalmente desde el tema Compose. */
enum class FontChoice {
    SANS,
    SERIF,
    MONO
}

/**
 * Preferencias de accesibilidad/audio del jugador. Contrato independiente del
 * progreso: NUNCA mezclar con PlayerState ni persistir en el mismo archivo.
 * Restaurar progreso no toca esto, y viceversa (ver AppPreferencesManager).
 */
data class AppPreferences(
    val textScale: TextScale = TextScale.MEDIUM,
    val fontChoice: FontChoice = FontChoice.SANS,
    val hapticsEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicVolume: Int = 35,
    val soundEffectsEnabled: Boolean = true,
    val soundEffectsVolume: Int = 70
)

/**
 * DTO interno de persistencia: los enums viajan como String, NUNCA como enum
 * directo. Motivo: si una versión futura agrega/renombra un valor y un save
 * viejo (o corrupto) trae un string desconocido, un enum adapter estricto de
 * Moshi lanza excepción y pierde el objeto COMPLETO. Con String, cada campo se
 * resuelve a su default por separado en `AppPreferencesManager.load()` sin
 * afectar al resto de las preferencias.
 */
private data class PersistedAppPreferences(
    val textScale: String = TextScale.MEDIUM.name,
    val fontChoice: String = FontChoice.SANS.name,
    val hapticsEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicVolume: Int = 35,
    val soundEffectsEnabled: Boolean = true,
    val soundEffectsVolume: Int = 70
)

/**
 * Persistencia de AppPreferences en SU PROPIO archivo de SharedPreferences,
 * separado por completo del progreso del jugador (`pc_builder_game_prefs`).
 */
class AppPreferencesManager(private val context: Context) {
    private val prefsName = "tech_game_app_preferences"
    private val keyPrefs = "app_preferences"

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(PersistedAppPreferences::class.java)

    private fun prefs(): SharedPreferences =
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    fun load(): AppPreferences {
        val json = prefs().getString(keyPrefs, null) ?: return AppPreferences()
        val persisted = try {
            adapter.fromJson(json)
        } catch (e: Exception) {
            Log.e("AppPreferencesManager", "Error parsing preferences", e)
            null
        } ?: return AppPreferences()

        return AppPreferences(
            textScale = TextScale.entries.find { it.name == persisted.textScale } ?: TextScale.MEDIUM,
            fontChoice = FontChoice.entries.find { it.name == persisted.fontChoice } ?: FontChoice.SANS,
            hapticsEnabled = persisted.hapticsEnabled,
            musicEnabled = persisted.musicEnabled,
            musicVolume = persisted.musicVolume.coerceIn(0, 100),
            soundEffectsEnabled = persisted.soundEffectsEnabled,
            soundEffectsVolume = persisted.soundEffectsVolume.coerceIn(0, 100)
        )
    }

    fun save(preferences: AppPreferences): AppPreferences {
        val sanitized = preferences.copy(
            musicVolume = preferences.musicVolume.coerceIn(0, 100),
            soundEffectsVolume = preferences.soundEffectsVolume.coerceIn(0, 100)
        )
        val persisted = PersistedAppPreferences(
            textScale = sanitized.textScale.name,
            fontChoice = sanitized.fontChoice.name,
            hapticsEnabled = sanitized.hapticsEnabled,
            musicEnabled = sanitized.musicEnabled,
            musicVolume = sanitized.musicVolume,
            soundEffectsEnabled = sanitized.soundEffectsEnabled,
            soundEffectsVolume = sanitized.soundEffectsVolume
        )
        prefs().edit().putString(keyPrefs, adapter.toJson(persisted)).apply()
        return sanitized
    }

    /** Restablece SOLO ajustes. No toca oro, XP, stock, hitos ni taller (PlayerState). */
    fun reset(): AppPreferences = save(AppPreferences())
}
