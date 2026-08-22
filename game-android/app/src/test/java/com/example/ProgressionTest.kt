package com.example

import com.example.data.AbsoAdvisor
import com.example.data.ComponentTier
import com.example.data.ComponentType
import com.example.data.GameCurriculum
import com.example.data.HardwareCatalog
import com.example.data.MatchDifficulty
import com.example.data.MatcherContent
import com.example.data.MilestoneCatalog
import com.example.data.MilestoneCondition
import com.example.data.PlayerState
import com.example.data.ProgressionEngine
import com.example.data.QuestionResult
import com.example.data.QuizQuestion
import com.example.data.RewardRules
import org.junit.Assert.*
import org.junit.Test

/**
 * Prompt B: arquitectura de recompensas (hitos + módulos), consejos de Abso,
 * minijuego Unir Conceptos y metadatos de Stock. Todo puro/testeable sin Android.
 */
class ProgressionTest {

  // ============ HITOS: condiciones e idempotencia ============

  @Test
  fun first_lesson_milestone_triggers_after_one_lesson() {
    val firstLessonId = GameCurriculum.modules.first().id
    val state = PlayerState(completedLessonIds = setOf(firstLessonId))
    val newly = ProgressionEngine.newlyCompletedMilestones(state)
    assertTrue("Debe disparar 'primer paso'", newly.any { it.id == "ms_first_lesson" })
  }

  @Test
  fun milestone_not_re_awarded_when_already_claimed() {
    val firstLessonId = GameCurriculum.modules.first().id
    val state = PlayerState(
      completedLessonIds = setOf(firstLessonId),
      claimedMilestones = setOf("ms_first_lesson")
    )
    val newly = ProgressionEngine.newlyCompletedMilestones(state)
    assertFalse("Un hito reclamado NO se vuelve a otorgar", newly.any { it.id == "ms_first_lesson" })
  }

  @Test
  fun stars_milestone_uses_total_stars() {
    val state = PlayerState(lessonStars = mapOf("a" to 3, "b" to 3, "c" to 3, "d" to 1))
    assertEquals(10, ProgressionEngine.totalStars(state))
    val newly = ProgressionEngine.newlyCompletedMilestones(state)
    assertTrue(newly.any { it.id == "ms_ten_stars" })
  }

  @Test
  fun milestone_ids_are_unique_and_stable() {
    val ids = MilestoneCatalog.milestones.map { it.id }
    assertEquals(ids.size, ids.toSet().size)
  }

  // ============ P2: progressValue — fuente única para MilestonesScreen ============

  @Test
  fun progress_value_matches_each_condition_type() {
    val state = PlayerState(
      completedLessonIds = setOf("a", "b", "c"),
      lessonStars = mapOf("a" to 3, "b" to 2),
      xp = 450 // nivel 5
    )
    assertEquals(3, ProgressionEngine.progressValue(state, MilestoneCondition.LESSONS_COMPLETED))
    assertEquals(5, ProgressionEngine.progressValue(state, MilestoneCondition.TOTAL_STARS))
    assertEquals(5, ProgressionEngine.progressValue(state, MilestoneCondition.ACCOUNT_LEVEL))
    assertEquals(ProgressionEngine.modulesCompleted(state),
      ProgressionEngine.progressValue(state, MilestoneCondition.MODULES_COMPLETED))
  }

  // ============ P3: hitos de encargos (1/3/9), idempotencia ============

  @Test
  fun workshop_milestones_trigger_at_1_3_and_9_completions() {
    fun completedIds(n: Int) = (1..n).map { "contract_$it" }.toSet()

    assertTrue(ProgressionEngine.newlyCompletedMilestones(
      PlayerState(completedWorkshopContractIds = completedIds(1))
    ).any { it.id == "ms_first_workshop_contract" })

    assertTrue(ProgressionEngine.newlyCompletedMilestones(
      PlayerState(completedWorkshopContractIds = completedIds(3))
    ).any { it.id == "ms_three_workshop_contracts" })

    assertTrue(ProgressionEngine.newlyCompletedMilestones(
      PlayerState(completedWorkshopContractIds = completedIds(9))
    ).any { it.id == "ms_all_workshop_contracts" })
  }

  @Test
  fun workshop_milestone_not_re_awarded_once_claimed() {
    val state = PlayerState(
      completedWorkshopContractIds = setOf("abso_01_office"),
      claimedMilestones = setOf("ms_first_workshop_contract")
    )
    assertFalse(ProgressionEngine.newlyCompletedMilestones(state).any { it.id == "ms_first_workshop_contract" })
  }

  @Test
  fun workshop_milestone_two_completions_does_not_trigger_three_threshold() {
    val state = PlayerState(completedWorkshopContractIds = setOf("a", "b"))
    val newly = ProgressionEngine.newlyCompletedMilestones(state)
    assertTrue(newly.any { it.id == "ms_first_workshop_contract" })
    assertFalse(newly.any { it.id == "ms_three_workshop_contracts" })
  }

  @Test
  fun progress_value_reaching_target_matches_newly_completed() {
    // La MISMA regla debe decidir "está completo" (newlyCompletedMilestones) y
    // "cuánto falta" (progressValue) — no pueden divergir.
    val firstLessonId = GameCurriculum.modules.first().id
    val state = PlayerState(completedLessonIds = setOf(firstLessonId))
    val milestone = MilestoneCatalog.milestones.first { it.id == "ms_first_lesson" }
    val progress = ProgressionEngine.progressValue(state, milestone.condition)
    assertTrue(progress >= milestone.target)
    assertTrue(ProgressionEngine.newlyCompletedMilestones(state).any { it.id == "ms_first_lesson" })
  }

  @Test
  fun milestone_component_rewards_reference_real_catalog_items() {
    MilestoneCatalog.milestones.forEach { m ->
      m.reward.componentId?.let {
        assertNotNull("Hito ${m.id} apunta a ítem inexistente $it", HardwareCatalog.getItem(it))
      }
    }
  }

  // ============ MÓDULOS: completado y premio temático ============

  @Test
  fun module_not_complete_until_all_lessons_done() {
    val moduleLessons = GameCurriculum.modules.filter { it.moduleNumber == 1 }
    val partial = PlayerState(completedLessonIds = setOf(moduleLessons.first().id))
    assertFalse(ProgressionEngine.isModuleFullyCompleted(partial, 1))
    val full = PlayerState(completedLessonIds = moduleLessons.map { it.id }.toSet())
    assertTrue(ProgressionEngine.isModuleFullyCompleted(full, 1))
  }

  @Test
  fun module_reward_matches_theme_category() {
    // Módulo 1 = CPU, módulo 3 = GPU, módulo 4 = RAM, módulo 2 = PSU, módulo 5 = STORAGE
    val highLevel = PlayerState(xp = 2000) // nivel alto: desbloquea todo
    mapOf(1 to ComponentType.CPU, 2 to ComponentType.PSU, 3 to ComponentType.GPU,
          4 to ComponentType.RAM, 5 to ComponentType.STORAGE).forEach { (mod, type) ->
      val reward = ProgressionEngine.moduleReward(highLevel, mod)
      assertNotNull("Módulo $mod debe dar premio", reward)
      assertEquals("Premio de módulo $mod debe ser categoría $type", type, reward!!.type)
    }
  }

  // ============ BALANCE: early game no recibe gama alta ============

  @Test
  fun early_game_module_reward_is_not_high_tier() {
    // Jugador nivel 1 completa módulo CPU: el premio no puede ser EPIC/LEGENDARY
    val newbie = PlayerState()
    assertEquals("Jugador nuevo arranca en nivel 1", 1, newbie.level)
    val reward = ProgressionEngine.moduleReward(newbie, 1)
    assertNotNull(reward)
    assertTrue("Nivel 1 no debe recibir gama alta: ${reward!!.name} (${reward.tier})",
      reward.tier.ordinal <= ComponentTier.RARE.ordinal)
    assertTrue("El premio debe estar desbloqueado para el nivel", reward.unlockLevel <= newbie.level)
  }

  @Test
  fun drop_pool_never_includes_locked_tier_for_low_level() {
    val pool = HardwareCatalog.dropPool(playerLevel = 1, maxTier = ComponentTier.RARE)
    assertTrue(pool.all { it.tier.ordinal <= ComponentTier.RARE.ordinal })
    assertTrue(pool.all { it.unlockLevel <= 1 })
  }

  @Test
  fun low_level_gpu_module_reward_never_legendary() {
    // Requisito explícito de Etapa D: jugador nivel bajo que completa módulo GPU
    // (módulo 3) no puede recibir LEGENDARY.
    val newbie = PlayerState()
    repeat(30) {
      val reward = ProgressionEngine.moduleReward(newbie, 3, random = kotlin.random.Random(it))
      assertNotNull(reward)
      assertEquals(ComponentType.GPU, reward!!.type)
      assertNotEquals("Semilla $it: no debe dar LEGENDARY a nivel 1", ComponentTier.LEGENDARY, reward.tier)
      assertNotEquals("Semilla $it: no debe dar EPIC a nivel 1", ComponentTier.EPIC, reward.tier)
    }
  }

  @Test
  fun module_reward_respects_unlock_level_for_drawn_tier() {
    val midLevel = PlayerState(xp = 1500) // nivel 16: EPIC ya con peso, LEGENDARY no
    repeat(30) {
      val reward = ProgressionEngine.moduleReward(midLevel, 1, random = kotlin.random.Random(it))
      assertNotNull(reward)
      assertTrue("unlockLevel debe respetar el nivel del jugador",
        reward!!.unlockLevel <= midLevel.level)
      assertNotEquals(ComponentTier.LEGENDARY, reward.tier)
    }
  }

  // === Sorteo ponderado: fallback determinista sin candidatos en el tier sorteado ===

  @Test
  fun pick_reward_item_falls_back_when_drawn_tier_has_no_candidates() {
    // Nivel 31: la tabla de pesos ofrece COMMON/RARE/EPIC/LEGENDARY, pero el
    // predicado `eligible` solo deja pasar COMMON. Cualquiera sea el tier
    // sorteado, debe degradar hasta encontrar COMMON — nunca null, nunca otro tier.
    repeat(25) { seed ->
      val item = HardwareCatalog.pickRewardItem(
        level = 31,
        eligible = { it.tier == ComponentTier.COMMON },
        random = kotlin.random.Random(seed)
      )
      assertEquals("Semilla $seed debe degradar a COMMON", ComponentTier.COMMON, item.tier)
    }
  }

  @Test
  fun pick_reward_item_never_returns_null_even_with_impossible_theme() {
    // Categoría real (CPU) pero nivel altísimo: siempre debe resolver algo, nunca crashear.
    val item = HardwareCatalog.pickRewardItem(
      level = 500,
      eligible = HardwareCatalog::eligibleForChestReward,
      preferredType = ComponentType.CPU,
      random = kotlin.random.Random(42)
    )
    assertEquals(ComponentType.CPU, item.type)
  }

  // ============ CONSEJOS DE ABSO ============

  private fun q(tip: String = "") = QuizQuestion(
    "q1", "¿Qué hace la RAM?", listOf("Trabaja rápido", "Guarda para siempre"), 0,
    "La RAM ayuda a trabajar rápido, pero no guarda tus archivos para siempre.", tip
  )

  @Test
  fun abso_tip_uses_custom_tip_when_present() {
    val result = QuestionResult(q(tip = "Tip a medida"), null, false, true)
    assertTrue(AbsoAdvisor.tipFor(result, 0).contains("Tip a medida"))
  }

  @Test
  fun abso_tip_falls_back_to_explanation() {
    val result = QuestionResult(q(), 1, false, false)
    assertTrue(AbsoAdvisor.tipFor(result, 0).contains("trabajar rápido"))
  }

  @Test
  fun abso_tip_has_mentor_prefix_not_exam_format() {
    val result = QuestionResult(q(), 1, false, false)
    val tip = AbsoAdvisor.tipFor(result, 0)
    // Debe sonar a mentor, no a corrección: prefijo de Abso, sin "Correcta:" etc.
    assertTrue(tip.startsWith("Consejo de Abso:") || tip.startsWith("Pista de técnico:") ||
               tip.startsWith("Ojo con esto:") || tip.startsWith("Abso te recuerda:"))
  }

  @Test
  fun abso_caps_tips_to_avoid_text_wall() {
    assertEquals(3, AbsoAdvisor.MAX_TIPS)
  }

  // ============ UNIR CONCEPTOS ============

  @Test
  fun matcher_pool_has_variety_including_peripherals() {
    val ids = MatcherContent.pairs.map { it.id }
    listOf("keyboard", "mouse", "headset", "mic", "webcam", "streamdeck", "thermalpaste", "monitor", "case")
      .forEach { assertTrue("Falta periférico $it en el pool", ids.contains(it)) }
  }

  @Test
  fun matcher_early_rounds_are_easy_only() {
    assertTrue(MatcherContent.difficultiesForRound(0).all { it == MatchDifficulty.EASY })
    assertTrue("Rondas avanzadas incluyen HARD",
      MatcherContent.difficultiesForRound(3).contains(MatchDifficulty.HARD))
  }

  @Test
  fun matcher_time_pressure_increases_with_round() {
    assertTrue(MatcherContent.secondsForRound(0) > MatcherContent.secondsForRound(3))
  }

  @Test
  fun matcher_picks_correct_count_and_no_intra_round_repeats() {
    val round = MatcherContent.pickRound(1, emptySet())
    assertEquals(MatcherContent.PAIRS_PER_ROUND, round.size)
    assertEquals("Sin pares repetidos en la misma ronda", round.size, round.map { it.id }.toSet().size)
  }

  @Test
  fun matcher_avoids_recently_used_when_alternatives_exist() {
    // Marca casi todos los EASY como recientes; la ronda 0 (EASY) debe recurrir a
    // otros ids no recientes antes que repetir.
    val easyIds = MatcherContent.pairs.filter { it.difficulty == MatchDifficulty.EASY }.map { it.id }
    val recent = easyIds.dropLast(2).toSet() // deja 2 EASY libres
    val round = MatcherContent.pickRound(0, recent)
    val reused = round.count { it.id in recent }
    assertTrue("Debe preferir ids no recientes cuando existen alternativas", reused <= 2)
  }

  @Test
  fun matcher_reward_is_moderate() {
    // La recompensa base del matcher no debe superar a la de una lección normal
    // (evita farmeo) y el bonus de velocidad tiene techo fijo.
    assertTrue("Oro base moderado", com.example.ui.viewmodel.GameViewModel.MATCHER_BASE_GOLD in 1..30)
    assertTrue("XP base moderado", com.example.ui.viewmodel.GameViewModel.MATCHER_BASE_XP in 1..40)
    assertTrue("Bonus de velocidad tiene techo",
      com.example.ui.viewmodel.GameViewModel.MATCHER_MAX_TIME_BONUS in 1..20)
  }

  // ============ STOCK: metadatos derivados sin crash ============

  @Test
  fun stock_detail_labels_never_crash_for_any_catalog_item() {
    HardwareCatalog.items.forEach { item ->
      assertNotNull(HardwareCatalog.categoryLabel(item.type))
      assertNotNull(HardwareCatalog.roleLabel(item))
      assertNotNull(HardwareCatalog.recommendedUse(item))
      assertNotNull(HardwareCatalog.stageLabel(item))
      // compatibilityHint puede ser null (campo opcional) — no debe lanzar
      HardwareCatalog.compatibilityHint(item)
    }
  }

  @Test
  fun stock_item_with_no_specs_returns_null_hint_not_crash() {
    val bare = com.example.data.HardwareItem(
      id = "bare", name = "Pieza básica", type = ComponentType.CPU,
      tier = ComponentTier.COMMON, price = 10, description = "Sin specs."
    )
    assertNull(HardwareCatalog.compatibilityHint(bare))
    assertNotNull(HardwareCatalog.roleLabel(bare))
  }
}
