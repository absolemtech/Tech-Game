package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameStateManager
import com.example.data.PlayerState
import com.example.data.PlayerStateLoadResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val PREFS_NAME = "pc_builder_game_prefs"
private const val KEY_PRIMARY = "player_state"
private const val KEY_BACKUP = "player_state_backup"

/**
 * P4.2.2 — Protección de partidas: primario + `player_state_backup`, escritura
 * con `commit()` (nunca `apply()`), carga con fallback tipado
 * (`PlayerStateLoadResult`). Ver `data/GameState.kt` (`GameStateManager`).
 *
 * `GameStateManager.forceCommitFailureForTests` es un seam `internal` SOLO
 * para tests: Robolectric's shadow `SharedPreferences.Editor.commit()`
 * siempre devuelve `true` (I/O en memoria), así que es la única forma de
 * ejercitar el camino "el commit falló" sin inyectar un `SharedPreferences`
 * falso completo. No se usa en ningún call site de producción.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PersistenceIntegrityTest {

  private fun manager() = GameStateManager(ApplicationProvider.getApplicationContext())

  private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
  private val adapter = moshi.adapter(PlayerState::class.java)

  private fun prefs() = ApplicationProvider.getApplicationContext<Application>()
    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun writeRawPrimary(json: String?) {
    val editor = prefs().edit()
    if (json == null) editor.remove(KEY_PRIMARY) else editor.putString(KEY_PRIMARY, json)
    editor.commit()
  }

  private fun writeRawBackup(json: String?) {
    val editor = prefs().edit()
    if (json == null) editor.remove(KEY_BACKUP) else editor.putString(KEY_BACKUP, json)
    editor.commit()
  }

  private fun readRawPrimary(): String? = prefs().getString(KEY_PRIMARY, null)
  private fun readRawBackup(): String? = prefs().getString(KEY_BACKUP, null)

  private fun json(state: PlayerState) = adapter.toJson(state)

  private val garbage = "{not valid json at all"

  // ============ Carga: primario válido ============

  @Test
  fun primary_valid_loads_normally_as_Loaded() {
    val state = PlayerState(gold = 250, xp = 900)
    writeRawPrimary(json(state))

    val result = manager().loadPlayerState()
    assertTrue(result is PlayerStateLoadResult.Loaded)
    assertEquals(250, result.state.gold)
    assertEquals(900, result.state.xp)
  }

  @Test
  fun no_primary_and_no_backup_is_Fresh_not_a_reset() {
    // Nunca hubo save -- distinto de "corrupto": no debe reportarse como
    // ResetAfterCorruption (ese estado implica progreso perdido real).
    // Fresh SOLO cuando NI el primario NI el backup existen.
    val result = manager().loadPlayerState()
    assertTrue(result is PlayerStateLoadResult.Fresh)
    assertEquals(0, result.state.gold)
  }

  @Test
  fun primary_missing_but_backup_present_is_a_corrupt_backup_case_not_Fresh() {
    // El backup EXISTE (aunque sea basura) -> ya no es "nunca hubo nada".
    writeRawBackup(garbage)

    val result = manager().loadPlayerState()
    assertFalse("Si el backup existe (aunque sea inválido), no es Fresh", result is PlayerStateLoadResult.Fresh)
    assertTrue(result is PlayerStateLoadResult.ResetAfterCorruption)
  }

  // ============ Carga: primario ausente/corrupto + backup válido ============

  @Test
  fun primary_missing_backup_valid_recovers_from_backup() {
    // Primario NUNCA existió (no es que esté corrupto) pero el backup sí es
    // válido -- igual debe recuperar, no reportar Fresh ni perder el progreso.
    val backupState = PlayerState(gold = 600, xp = 300)
    writeRawPrimary(null)
    writeRawBackup(json(backupState))

    val result = manager().loadPlayerState()
    assertTrue(result is PlayerStateLoadResult.RecoveredFromBackup)
    assertEquals(600, result.state.gold)
    assertEquals(300, result.state.xp)
  }

  // ============ Carga: primario corrupto + backup válido ============

  @Test
  fun primary_corrupt_backup_valid_recovers_from_backup() {
    val backupState = PlayerState(gold = 500, xp = 1200)
    writeRawPrimary(garbage)
    writeRawBackup(json(backupState))

    val result = manager().loadPlayerState()
    assertTrue(result is PlayerStateLoadResult.RecoveredFromBackup)
    assertEquals(500, result.state.gold)
    assertEquals(1200, result.state.xp)
  }

  @Test
  fun recovered_backup_state_is_restored_as_new_primary_without_touching_backup() {
    val backupState = PlayerState(gold = 777)
    writeRawPrimary(garbage)
    writeRawBackup(json(backupState))
    val backupJsonBefore = readRawBackup()

    manager().loadPlayerState()

    val primaryAfter = readRawPrimary()
    assertNotNull(primaryAfter)
    assertTrue("El primario debe reflejar el estado recuperado del backup",
      primaryAfter!!.contains("777"))
    assertEquals("La recuperación NUNCA debe rotar/tocar el backup", backupJsonBefore, readRawBackup())
  }

  // ============ Carga: primario válido, backup presente (no debe tocarse) ============

  @Test
  fun loading_a_valid_primary_never_touches_an_existing_backup() {
    writeRawPrimary(json(PlayerState(gold = 10)))
    writeRawBackup(json(PlayerState(gold = 99999))) // backup deliberadamente distinto
    val backupBefore = readRawBackup()

    manager().loadPlayerState()

    assertEquals("Cargar un primario válido no debe rotar el backup", backupBefore, readRawBackup())
  }

  // ============ Carga: ambos corruptos / ambos ausentes ============

  @Test
  fun primary_corrupt_backup_also_corrupt_resets_clean() {
    writeRawPrimary(garbage)
    writeRawBackup(garbage)

    val result = manager().loadPlayerState()
    assertTrue(result is PlayerStateLoadResult.ResetAfterCorruption)
    assertEquals(0, result.state.gold)
    assertTrue(result.state.completedLessonIds.isEmpty())
  }

  @Test
  fun primary_corrupt_backup_missing_resets_clean() {
    writeRawPrimary(garbage)
    writeRawBackup(null)

    val result = manager().loadPlayerState()
    assertTrue(result is PlayerStateLoadResult.ResetAfterCorruption)
  }

  @Test
  fun reset_after_corruption_never_overwrites_the_corrupt_backup_with_garbage_or_clears_it() {
    writeRawPrimary(garbage)
    writeRawBackup(garbage)

    manager().loadPlayerState()

    // El reset persiste el primario limpio, pero el backup (ya corrupto, sin
    // nada válido para promover) queda exactamente como estaba -- no se
    // "limpia" ni se sobreescribe con basura nueva.
    assertEquals(garbage, readRawBackup())
    assertNotEquals(garbage, readRawPrimary())
  }

  // ============ Guardado: promueve el primario válido anterior a backup ============

  @Test
  fun save_promotes_previous_valid_primary_to_backup() {
    val mgr = manager()
    val stateA = PlayerState(gold = 100)
    writeRawPrimary(json(stateA))

    val stateB = mgr.addXpAndGold(stateA, addedXp = 0, addedGold = 50)

    assertEquals(150, stateB.gold)
    val backupJson = readRawBackup()
    assertNotNull("El primario anterior (A) debe promoverse a backup", backupJson)
    assertTrue(backupJson!!.contains("\"gold\":100"))
    assertTrue("El primario debe ser el nuevo estado (B)", readRawPrimary()!!.contains("\"gold\":150"))
  }

  @Test
  fun save_never_promotes_invalid_json_to_backup() {
    val mgr = manager()
    writeRawPrimary(garbage) // primario "actual" corrupto al momento del save
    writeRawBackup(null)

    mgr.addXpAndGold(PlayerState(), addedXp = 0, addedGold = 10)

    assertNull("JSON inválido nunca debe promoverse a backup", readRawBackup())
  }

  @Test
  fun atomic_save_updates_primary_and_backup_together() {
    // Garantía estructural: un único Editor.commit() escribe primario+backup.
    val mgr = manager()
    var state = PlayerState(gold = 1)
    writeRawPrimary(json(state))
    state = mgr.addXpAndGold(state, addedXp = 0, addedGold = 1) // gold=2, backup <- gold=1
    state = mgr.addXpAndGold(state, addedXp = 0, addedGold = 1) // gold=3, backup <- gold=2

    assertTrue(readRawPrimary()!!.contains("\"gold\":3"))
    assertTrue(readRawBackup()!!.contains("\"gold\":2"))
  }

  // ============ Fallo de escritura: no avanzar, devolver el estado anterior ============

  @Test
  fun commit_failure_returns_the_previous_state_unchanged() {
    val mgr = manager()
    val previous = PlayerState(gold = 100, xp = 50)
    writeRawPrimary(json(previous))

    mgr.forceCommitFailureForTests = true
    val result = mgr.addXpAndGold(previous, addedXp = 10, addedGold = 20)

    assertEquals("Si el commit falla, el mutador debe devolver el estado ANTERIOR sin avanzar",
      previous, result)
    assertEquals(100, result.gold)
    assertEquals(50, result.xp)
  }

  @Test
  fun commit_failure_leaves_disk_untouched() {
    val mgr = manager()
    val previous = PlayerState(gold = 100)
    writeRawPrimary(json(previous))
    val primaryBefore = readRawPrimary()
    val backupBefore = readRawBackup()

    mgr.forceCommitFailureForTests = true
    mgr.addXpAndGold(previous, addedXp = 0, addedGold = 999)

    assertEquals("Primario en disco no debe cambiar si el commit falló", primaryBefore, readRawPrimary())
    assertEquals("Backup en disco no debe cambiar si el commit falló", backupBefore, readRawBackup())
  }

  @Test
  fun commit_failure_on_outcome_returning_mutator_reports_rejection_not_a_stale_success() {
    val mgr = manager()
    val previous = PlayerState(gold = 1000, inventoryItemIds = listOf("cpu_intel_i3", "cpu_intel_i3"))
    writeRawPrimary(json(previous))

    mgr.forceCommitFailureForTests = true
    val outcome = mgr.sellDuplicateComponents(previous, "cpu_intel_i3", sellAll = false)

    assertEquals(com.example.data.SellDuplicatesOutcome.Rejected, outcome)
  }

  // ============ Compatibilidad: loadState() sigue funcionando ============

  @Test
  fun loadState_backward_compatible_delegates_to_loadPlayerState() {
    val backupState = PlayerState(gold = 321)
    writeRawPrimary(garbage)
    writeRawBackup(json(backupState))

    val state = manager().loadState()
    assertEquals("loadState() debe delegar y devolver el estado recuperado", 321, state.gold)
  }

  @Test
  fun loadState_on_valid_primary_matches_typed_loadPlayerState() {
    writeRawPrimary(json(PlayerState(gold = 42, xp = 7)))
    val viaLoadState = manager().loadState()
    assertEquals(42, viaLoadState.gold)
    assertEquals(7, viaLoadState.xp)
  }

  // ============ Arranque (GameViewModel.init) no debe rotar backup ============

  private fun vm() = com.example.ui.viewmodel.GameViewModel(
    ApplicationProvider.getApplicationContext<Application>()
  )

  @Test
  fun boot_after_RecoveredFromBackup_does_not_rotate_the_backup() {
    val backupState = PlayerState(gold = 555, xp = 100)
    writeRawPrimary(garbage)
    writeRawBackup(json(backupState))
    val backupJsonBefore = readRawBackup()

    // init corre acá adentro: carga (recupera de backup) y calcula racha.
    val v = vm()

    assertEquals(555, v.playerState.value.gold)
    assertEquals(
      "El arranque tras recuperar de backup NO debe rotar/pisar ese mismo backup",
      backupJsonBefore, readRawBackup()
    )
    assertNotNull(
      "Debe haber un aviso de recuperación para el jugador",
      v.saveIntegrityNotice.value
    )
  }

  @Test
  fun boot_after_ResetAfterCorruption_does_not_write_a_backup_in_the_same_sequence() {
    writeRawPrimary(garbage)
    writeRawBackup(garbage)
    val backupJsonBefore = readRawBackup() // ya corrupto, pero debe seguir IGUAL

    val v = vm()

    assertEquals(0, v.playerState.value.gold)
    assertEquals(
      "El arranque tras un reset por corrupción no debe escribir/rotar el backup en esta misma secuencia",
      backupJsonBefore, readRawBackup()
    )
    assertNotNull(
      "Debe haber un aviso de progreso perdido para el jugador",
      v.saveIntegrityNotice.value
    )
  }
}
