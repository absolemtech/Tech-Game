package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameStateManager
import com.example.data.PlayerState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * P4.2.3 — Racha diaria por día CALENDARIO (`yyyy-MM-dd`), no por timestamp.
 * `GameStateManager.computeStreakState` es la regla pura (sin persistir);
 * `updateStreak` la aplica y persiste. Ver `data/GameState.kt`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StreakTest {

  private fun manager() = GameStateManager(ApplicationProvider.getApplicationContext())

  private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
  private val adapter = moshi.adapter(PlayerState::class.java)

  private fun prefs() = ApplicationProvider.getApplicationContext<Application>()
    .getSharedPreferences("pc_builder_game_prefs", Context.MODE_PRIVATE)

  private fun writeRawPrimary(json: String) {
    prefs().edit().putString("player_state", json).commit()
  }

  // ============ Reglas puras (computeStreakState) ============

  @Test
  fun first_ever_login_sets_streak_to_1() {
    val state = PlayerState(currentStreak = 0, lastPlayDate = "")
    val result = manager().computeStreakState(state, "2026-08-22")
    assertEquals(1, result.currentStreak)
    assertEquals("2026-08-22", result.lastPlayDate)
  }

  @Test
  fun same_calendar_day_does_not_change_streak() {
    val state = PlayerState(currentStreak = 5, lastPlayDate = "2026-08-22")
    val result = manager().computeStreakState(state, "2026-08-22")
    assertEquals(5, result.currentStreak)
    assertEquals("2026-08-22", result.lastPlayDate)
    assertEquals("Sin cambios reales: debe ser el mismo estado", state, result)
  }

  @Test
  fun next_calendar_day_increments_streak_by_1() {
    val state = PlayerState(currentStreak = 5, lastPlayDate = "2026-08-22")
    val result = manager().computeStreakState(state, "2026-08-23")
    assertEquals(6, result.currentStreak)
    assertEquals("2026-08-23", result.lastPlayDate)
  }

  @Test
  fun next_day_across_month_boundary_still_increments() {
    val state = PlayerState(currentStreak = 3, lastPlayDate = "2026-08-31")
    val result = manager().computeStreakState(state, "2026-09-01")
    assertEquals(4, result.currentStreak)
  }

  @Test
  fun next_day_across_leap_year_february_still_increments() {
    // 2028 es bisiesto: 29 de febrero existe.
    val state = PlayerState(currentStreak = 2, lastPlayDate = "2028-02-28")
    val result = manager().computeStreakState(state, "2028-02-29")
    assertEquals(3, result.currentStreak)
    val next = manager().computeStreakState(result, "2028-03-01")
    assertEquals(4, next.currentStreak)
  }

  @Test
  fun multi_day_gap_resets_streak_to_1() {
    val state = PlayerState(currentStreak = 10, lastPlayDate = "2026-08-01")
    val result = manager().computeStreakState(state, "2026-08-05")
    assertEquals(1, result.currentStreak)
    assertEquals("2026-08-05", result.lastPlayDate)
  }

  @Test
  fun invalid_stored_lastPlayDate_resets_streak_to_1() {
    val state = PlayerState(currentStreak = 99, lastPlayDate = "not-a-date")
    val result = manager().computeStreakState(state, "2026-08-22")
    assertEquals(1, result.currentStreak)
    assertEquals("2026-08-22", result.lastPlayDate)
  }

  @Test
  fun invalid_stored_lastPlayDate_nonexistent_calendar_day_resets_to_1() {
    // Formato correcto (yyyy-MM-dd) pero fecha inexistente: 30 de febrero.
    val state = PlayerState(currentStreak = 42, lastPlayDate = "2026-02-30")
    val result = manager().computeStreakState(state, "2026-08-22")
    assertEquals(1, result.currentStreak)
  }

  @Test
  fun clock_set_backwards_resets_streak_to_1() {
    val state = PlayerState(currentStreak = 8, lastPlayDate = "2026-08-22")
    val result = manager().computeStreakState(state, "2026-08-20")
    assertEquals(1, result.currentStreak)
    assertEquals("2026-08-20", result.lastPlayDate)
  }

  @Test
  fun empty_default_PlayerState_is_treated_as_first_login() {
    val result = manager().computeStreakState(PlayerState(), "2026-08-22")
    assertEquals(1, result.currentStreak)
    assertEquals("2026-08-22", result.lastPlayDate)
  }

  // ============ updateStreak (persiste) ============

  @Test
  fun updateStreak_persists_the_computed_result() {
    val mgr = manager()
    val state = PlayerState(currentStreak = 1, lastPlayDate = "2026-08-21")
    writeRawPrimary(adapter.toJson(state))

    val result = mgr.updateStreak(state, "2026-08-22")
    assertEquals(2, result.currentStreak)

    val onDisk = adapter.fromJson(prefs().getString("player_state", null)!!)!!
    assertEquals(2, onDisk.currentStreak)
    assertEquals("2026-08-22", onDisk.lastPlayDate)
  }

  @Test
  fun updateStreak_same_day_does_not_touch_disk() {
    val mgr = manager()
    val state = PlayerState(currentStreak = 4, lastPlayDate = "2026-08-22")
    writeRawPrimary(adapter.toJson(state))
    val primaryBefore = prefs().getString("player_state", null)

    mgr.updateStreak(state, "2026-08-22")

    assertEquals("Mismo día: no debe re-escribir el primario", primaryBefore, prefs().getString("player_state", null))
  }

  // ============ Arranque tras recuperación/reset (P4.2.2 + P4.2.3, regla 8) ============

  private fun vm() = com.example.ui.viewmodel.GameViewModel(
    ApplicationProvider.getApplicationContext<Application>()
  )

  @Test
  fun boot_after_backup_recovery_applies_calendar_gap_rule_not_a_blind_increment() {
    // El backup quedó "viejo" (racha 5, hace varios días) -- el arranque tras
    // recuperar NO debe simplemente sumar 1 a ciegas: debe aplicar la misma
    // regla de calendario y, como hay gap > 1 día, reiniciar a 1.
    val backupState = PlayerState(gold = 300, currentStreak = 5, lastPlayDate = "2020-01-01")
    prefs().edit()
      .putString("player_state", "{corrupt")
      .putString("player_state_backup", adapter.toJson(backupState))
      .commit()

    val v = vm()

    assertEquals(300, v.playerState.value.gold)
    assertEquals("Gap de varios años -> racha reinicia a 1, no +1 ciego", 1, v.playerState.value.currentStreak)
  }

  @Test
  fun boot_after_reset_after_corruption_starts_streak_at_1() {
    prefs().edit()
      .putString("player_state", "{corrupt")
      .putString("player_state_backup", "{also corrupt")
      .commit()

    val v = vm()

    assertEquals(1, v.playerState.value.currentStreak)
  }
}
