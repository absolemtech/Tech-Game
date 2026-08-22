package com.example

import com.example.data.ComponentTier
import com.example.data.ComponentType
import com.example.data.HardwareCatalog
import com.example.data.RewardRules
import com.example.data.StarScoring
import org.junit.Assert.*
import org.junit.Test

/**
 * Sistema de estrellas (StarScoring): reglas fijas y explicables.
 * 0★ <3 correctas | 1★ =3 | 2★ =4 | 3★ =5 sin timeouts y en <= FAST_TIME_SEC.
 */
class LessonScoringTest {

  @Test
  fun test_perfect_fast_run_gives_three_stars() {
    val r = StarScoring.calculate(correct = 5, total = 5, timeouts = 0, totalTimeSec = 60)
    assertEquals(3, r.stars)
    assertNull("Con 3 estrellas no hay hint de mejora", r.nextStarHint)
  }

  @Test
  fun test_perfect_but_slow_caps_at_two_stars() {
    val r = StarScoring.calculate(5, 5, 0, StarScoring.FAST_TIME_SEC + 1)
    assertEquals(2, r.stars)
    assertTrue("Debe explicar que faltó velocidad", r.reasons.any { it.contains("velocidad") })
  }

  @Test
  fun test_perfect_with_timeout_caps_at_two_stars() {
    val r = StarScoring.calculate(5, 5, 1, 50)
    assertEquals(2, r.stars)
    assertTrue(r.reasons.any { it.contains("timeout") })
  }

  @Test
  fun test_four_correct_gives_two_stars() {
    assertEquals(2, StarScoring.calculate(4, 5, 0, 30).stars)
  }

  @Test
  fun test_three_correct_gives_one_star() {
    assertEquals(1, StarScoring.calculate(3, 5, 0, 30).stars)
  }

  @Test
  fun test_two_correct_fails_with_zero_stars() {
    val r = StarScoring.calculate(2, 5, 2, 90)
    assertEquals(0, r.stars)
    assertNotNull("Nivel fallado debe dar hint de qué hacer", r.nextStarHint)
  }

  @Test
  fun test_boundary_exact_fast_time_still_three_stars() {
    assertEquals(3, StarScoring.calculate(5, 5, 0, StarScoring.FAST_TIME_SEC).stars)
  }

  // === Reglas de recompensa ===

  @Test
  fun test_gold_multiplier_grows_with_stars() {
    assertTrue(RewardRules.goldMultiplier(3) > RewardRules.goldMultiplier(2))
    assertTrue(RewardRules.goldMultiplier(2) > RewardRules.goldMultiplier(1))
    assertEquals(1.0, RewardRules.goldMultiplier(1), 0.0)
  }

  // === Catálogo de hardware ===

  @Test
  fun test_catalog_ids_are_unique() {
    val ids = HardwareCatalog.items.map { it.id }
    assertEquals("IDs duplicados en el catálogo", ids.size, ids.toSet().size)
  }

  @Test
  fun test_every_map_category_has_droppable_common_item_for_new_players() {
    // Cada mapa temático debe poder soltar algo a un jugador nivel 1 con 1 estrella
    listOf(ComponentType.CPU, ComponentType.PSU, ComponentType.GPU, ComponentType.RAM, ComponentType.STORAGE)
      .forEach { type ->
        val pool = HardwareCatalog.dropPool(playerLevel = 1, maxTier = ComponentTier.COMMON, preferredType = type)
        assertTrue("Sin drops COMMON nivel 1 para $type", pool.isNotEmpty())
      }
  }

  @Test
  fun test_locked_collector_items_never_in_drop_pool() {
    val pool = HardwareCatalog.dropPool(playerLevel = 99, maxTier = ComponentTier.LEGENDARY)
    assertFalse("El X3D es de colección: no debe caer como drop", pool.any { it.id == "cpu_amd_r7_x3d" })
  }

  @Test
  fun test_cpu_gamut_progression_exists() {
    // Gamas pedidas por producto: i3/i5/i7 + R3/R5/R7 y modelo de datos listo para R9/X3D
    listOf("cpu_intel_i3", "cpu_intel_i5", "cpu_intel_i7", "cpu_amd_r3", "cpu_amd_r5", "cpu_amd_r7", "cpu_amd_r9", "cpu_amd_r7_x3d")
      .forEach { id -> assertNotNull("Falta $id en catálogo", HardwareCatalog.getItem(id)) }
  }

  @Test
  fun test_unlock_levels_are_valid() {
    HardwareCatalog.items.forEach {
      assertTrue("${it.id}: unlockLevel inválido", it.unlockLevel >= 1)
    }
  }

  // === Etapa D: gating de rareza en cofres (RewardRules.chestTierWeights) ===

  @Test
  fun chest_weights_level_1_only_common_and_rare() {
    val w = RewardRules.chestTierWeights(1)
    assertEquals(mapOf(ComponentTier.COMMON to 80, ComponentTier.RARE to 20), w)
    assertEquals(100, w.values.sum())
  }

  @Test
  fun chest_weights_level_11_adds_epic_no_legendary() {
    val w = RewardRules.chestTierWeights(11)
    assertEquals(mapOf(ComponentTier.COMMON to 60, ComponentTier.RARE to 32, ComponentTier.EPIC to 8), w)
    assertFalse("LEGENDARY no debe aparecer todavía", w.containsKey(ComponentTier.LEGENDARY))
    assertEquals(100, w.values.sum())
  }

  @Test
  fun chest_weights_level_31_adds_low_legendary() {
    val w = RewardRules.chestTierWeights(31)
    assertEquals(3, w[ComponentTier.LEGENDARY])
    assertEquals(100, w.values.sum())
  }

  @Test
  fun chest_weights_level_51_common_persists_legendary_capped() {
    val w = RewardRules.chestTierWeights(51)
    assertTrue("COMMON nunca desaparece", w.containsKey(ComponentTier.COMMON))
    assertTrue("LEGENDARY <= 10% incluso en endgame", (w[ComponentTier.LEGENDARY] ?: 0) <= 10)
    assertEquals(100, w.values.sum())
  }

  @Test
  fun chest_weights_below_level_1_treated_as_level_1() {
    assertEquals(RewardRules.chestTierWeights(1), RewardRules.chestTierWeights(0))
    assertEquals(RewardRules.chestTierWeights(1), RewardRules.chestTierWeights(-5))
  }

  @Test
  fun chest_weights_never_contain_zero_weight_tier() {
    listOf(1, 5, 11, 25, 31, 45, 51, 200).forEach { lvl ->
      RewardRules.chestTierWeights(lvl).values.forEach { w ->
        assertTrue("Nivel $lvl no debe tener tier con peso 0", w > 0)
      }
    }
  }

  @Test
  fun next_locked_tier_reports_epic_then_legendary_then_null() {
    assertEquals(ComponentTier.EPIC, RewardRules.nextLockedTier(1)?.first)
    assertEquals(11, RewardRules.nextLockedTier(1)?.second)
    assertEquals(ComponentTier.LEGENDARY, RewardRules.nextLockedTier(11)?.first)
    assertEquals(31, RewardRules.nextLockedTier(11)?.second)
    assertNull("Nivel 31+ ya tiene todo disponible", RewardRules.nextLockedTier(31))
  }

  // === Etapa D: unlockLevel normalizado en todo el catálogo ===

  @Test
  fun high_tier_catalog_items_require_unlock_level_above_one() {
    HardwareCatalog.items.filter { it.tier != ComponentTier.COMMON }.forEach {
      assertTrue("${it.id} (${it.tier}) debería tener unlockLevel > 1, tiene ${it.unlockLevel}",
        it.unlockLevel > 1)
    }
  }

  @Test
  fun legendary_catalog_items_have_late_unlock_level() {
    HardwareCatalog.items.filter { it.tier == ComponentTier.LEGENDARY }.forEach {
      assertTrue("${it.id} es LEGENDARY pero desbloquea muy temprano (${it.unlockLevel})",
        it.unlockLevel >= 30)
    }
  }
}
