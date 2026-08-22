package com.example

import com.example.data.PlayerState
import com.example.data.TriageCatalog
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/**
 * P2: catálogo de Diagnóstico Técnico ampliado (3 → 12 casos) + selector de
 * turnos. Puro/sin Android — determinista vía semillas fijas, sin estadística
 * frágil (spec explícita: no "N tiradas dentro de ±X%").
 */
class TriageCatalogTest {

  @Test
  fun catalog_has_12_unique_ids_and_valid_answers() {
    assertEquals(12, TriageCatalog.tickets.size)
    val ids = TriageCatalog.tickets.map { it.id }
    assertEquals("IDs únicos", ids.size, ids.toSet().size)
    TriageCatalog.tickets.forEach { t ->
      assertTrue("${t.id}: correctIndex fuera de rango", t.correctIndex in t.options.indices)
      assertTrue("${t.id}: debe tener al menos 2 opciones", t.options.size >= 2)
    }
  }

  @Test
  fun protected_ids_t1_to_t3_are_preserved() {
    listOf("t_1", "t_2", "t_3").forEach { id ->
      assertNotNull("Id protegido faltante: $id", TriageCatalog.tickets.find { it.id == id })
    }
  }

  @Test
  fun new_ids_t4_to_t12_are_consecutive_and_present() {
    (4..12).forEach { n ->
      assertNotNull("Falta id consecutivo t_$n", TriageCatalog.tickets.find { it.id == "t_$n" })
    }
  }

  @Test
  fun catalog_distribution_is_4_4_4_by_difficulty() {
    val byDifficulty = TriageCatalog.tickets.groupingBy { it.difficulty }.eachCount()
    assertEquals(4, byDifficulty["Principiante"])
    assertEquals(4, byDifficulty["Medio"])
    assertEquals(4, byDifficulty["Avanzado"])
  }

  @Test
  fun turn_has_exactly_ticket_per_turn_unique_cases() {
    val state = PlayerState()
    repeat(10) { seed ->
      val turn = TriageCatalog.pickTurn(state, Random(seed))
      assertEquals(TriageCatalog.TICKETS_PER_TURN, turn.size)
      assertEquals("Sin ids repetidos dentro del turno", turn.size, turn.map { it.id }.toSet().size)
    }
  }

  @Test
  fun turn_is_sorted_by_difficulty_ascending() {
    val state = PlayerState()
    val rank = mapOf("Principiante" to 0, "Medio" to 1, "Avanzado" to 2)
    repeat(10) { seed ->
      val turn = TriageCatalog.pickTurn(state, Random(seed))
      val ranks = turn.map { rank.getValue(it.difficulty) }
      assertEquals("Turno debe venir ordenado por dificultad", ranks.sorted(), ranks)
    }
  }

  @Test
  fun turn_prioritizes_pending_over_resolved() {
    // Resolvemos 9 de los 12 (dejamos 3 pendientes) — el turno de 5 SIEMPRE debe
    // incluir esos 3 pendientes, completando con 2 resueltos.
    val pendingIds = setOf("t_1", "t_5", "t_10")
    val resolvedIds = TriageCatalog.tickets.map { it.id }.toSet() - pendingIds
    val state = PlayerState(completedTriageTicketIds = resolvedIds)
    repeat(10) { seed ->
      val turn = TriageCatalog.pickTurn(state, Random(seed))
      val turnIds = turn.map { it.id }.toSet()
      assertTrue("Turno debe incluir TODOS los pendientes: $pendingIds", turnIds.containsAll(pendingIds))
      assertEquals(TriageCatalog.TICKETS_PER_TURN, turn.size)
    }
  }

  @Test
  fun turn_fills_with_resolved_when_all_resolved() {
    val allIds = TriageCatalog.tickets.map { it.id }.toSet()
    val state = PlayerState(completedTriageTicketIds = allIds)
    val turn = TriageCatalog.pickTurn(state, Random(1))
    assertEquals("Sin pendientes: igual arma turno completo con resueltos",
      TriageCatalog.TICKETS_PER_TURN, turn.size)
  }

  @Test
  fun turn_selection_is_deterministic_for_fixed_seed() {
    val state = PlayerState()
    val turnA = TriageCatalog.pickTurn(state, Random(42)).map { it.id }
    val turnB = TriageCatalog.pickTurn(state, Random(42)).map { it.id }
    assertEquals("Misma semilla debe dar el mismo turno", turnA, turnB)
  }
}
