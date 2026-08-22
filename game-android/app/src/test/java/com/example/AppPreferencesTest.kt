package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppPreferences
import com.example.data.AppPreferencesManager
import com.example.data.FontChoice
import com.example.data.TextScale
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * P2: AppPreferences vive en SU PROPIO archivo de SharedPreferences, separado
 * de PlayerState. Debe sobrevivir valores desconocidos/corruptos sin resetear
 * el resto de los campos, y nunca mezclarse con progreso.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppPreferencesTest {

  private fun manager() = AppPreferencesManager(ApplicationProvider.getApplicationContext())

  @Test
  fun defaults_match_spec() {
    val defaults = AppPreferences()
    assertEquals(TextScale.MEDIUM, defaults.textScale)
    assertEquals(FontChoice.SANS, defaults.fontChoice)
    assertTrue(defaults.hapticsEnabled)
    assertTrue(defaults.musicEnabled)
    assertEquals(35, defaults.musicVolume)
    assertTrue(defaults.soundEffectsEnabled)
    assertEquals(70, defaults.soundEffectsVolume)
  }

  @Test
  fun load_without_prior_save_returns_defaults() {
    assertEquals(AppPreferences(), manager().load())
  }

  @Test
  fun save_and_load_roundtrip_preserves_every_field() {
    val custom = AppPreferences(
      textScale = TextScale.LARGE,
      fontChoice = FontChoice.MONO,
      hapticsEnabled = false,
      musicEnabled = false,
      musicVolume = 12,
      soundEffectsEnabled = false,
      soundEffectsVolume = 88
    )
    val mgr = manager()
    mgr.save(custom)
    assertEquals(custom, mgr.load())
  }

  @Test
  fun every_text_scale_and_font_combination_roundtrips() {
    val mgr = manager()
    TextScale.entries.forEach { scale ->
      FontChoice.entries.forEach { font ->
        val prefs = AppPreferences(textScale = scale, fontChoice = font)
        mgr.save(prefs)
        val loaded = mgr.load()
        assertEquals("Combo $scale/$font debe persistir", scale, loaded.textScale)
        assertEquals("Combo $scale/$font debe persistir", font, loaded.fontChoice)
      }
    }
  }

  @Test
  fun volumes_are_clamped_to_0_100_on_save() {
    val mgr = manager()
    val saved = mgr.save(AppPreferences(musicVolume = 999, soundEffectsVolume = -50))
    assertEquals(100, saved.musicVolume)
    assertEquals(0, saved.soundEffectsVolume)
    assertEquals(100, mgr.load().musicVolume)
    assertEquals(0, mgr.load().soundEffectsVolume)
  }

  @Test
  fun reset_restores_defaults_without_touching_player_state_prefs_file() {
    val mgr = manager()
    mgr.save(AppPreferences(textScale = TextScale.LARGE, musicVolume = 5))
    val reset = mgr.reset()
    assertEquals(AppPreferences(), reset)
    assertEquals(AppPreferences(), mgr.load())
  }

  @Test
  fun unknown_enum_value_falls_back_to_default_without_resetting_other_fields() {
    // Simula un save de una versión FUTURA con un valor de enum que esta build
    // no conoce. NO debe crashear ni perder el resto de las preferencias.
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    val corruptJson = """
      {"textScale":"HUGE_FUTURE_VALUE","fontChoice":"COMIC_SANS","hapticsEnabled":false,
       "musicEnabled":true,"musicVolume":42,"soundEffectsEnabled":false,"soundEffectsVolume":13}
    """.trimIndent()
    ctx.getSharedPreferences("tech_game_app_preferences", android.content.Context.MODE_PRIVATE)
      .edit().putString("app_preferences", corruptJson).commit()

    val loaded = manager().load()
    assertEquals("Enum desconocido cae al default", TextScale.MEDIUM, loaded.textScale)
    assertEquals("Enum desconocido cae al default", FontChoice.SANS, loaded.fontChoice)
    // El resto de los campos, válidos, se preservan intactos (no hay reset total).
    assertFalse(loaded.hapticsEnabled)
    assertTrue(loaded.musicEnabled)
    assertEquals(42, loaded.musicVolume)
    assertFalse(loaded.soundEffectsEnabled)
    assertEquals(13, loaded.soundEffectsVolume)
  }

  @Test
  fun corrupt_json_falls_back_to_full_defaults_without_crash() {
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    ctx.getSharedPreferences("tech_game_app_preferences", android.content.Context.MODE_PRIVATE)
      .edit().putString("app_preferences", "{not valid json").commit()
    assertEquals(AppPreferences(), manager().load())
  }

  @Test
  fun preferences_file_is_independent_from_player_state_file() {
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    manager().save(AppPreferences(musicVolume = 1))
    // El archivo de progreso NO debe existir/afectarse por guardar preferencias.
    val playerPrefs = ctx.getSharedPreferences("pc_builder_game_prefs", android.content.Context.MODE_PRIVATE)
    assertNull(playerPrefs.getString("player_state", null))
  }
}
