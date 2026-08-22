package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.CompatibilityEngine
import com.example.data.ComponentTier
import com.example.data.ComponentType
import com.example.data.GameCurriculum
import com.example.data.GameStateManager
import com.example.data.HardwareCatalog
import com.example.data.HardwareItem
import com.example.data.PlayerState
import com.example.data.RewardRules
import com.example.data.TriageCatalog
import com.example.data.WorkshopContract
import com.example.data.WorkshopContractCatalog
import com.example.data.WorkshopContractEngine
import com.example.data.SellDuplicatesOutcome
import com.example.data.WorkshopDeliveryOutcome
import com.example.data.WorkshopRejectionReason
import com.example.ui.viewmodel.GameViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Suite de estabilización (Prompt A): economía de cofres, validación de builds
 * incompletas y máquina de estados del modo Diagnóstico Técnico.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StabilizationTest {

  private fun manager() = GameStateManager(ApplicationProvider.getApplicationContext())
  private fun vm() = GameViewModel(ApplicationProvider.getApplicationContext<Application>())

  /** Escribe oro directamente en el save del contexto de test, sin jugar niveles. */
  private fun seedGold(amount: Int) {
    manager().addXpAndGold(PlayerState(), addedXp = 0, addedGold = amount)
  }

  private val seedMoshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
  private val seedPlayerStateAdapter = seedMoshi.adapter(PlayerState::class.java)

  /** Escribe un PlayerState arbitrario directo al save — para armar estados P3 sin jugar. */
  private fun seedState(state: PlayerState) {
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    ctx.getSharedPreferences("pc_builder_game_prefs", android.content.Context.MODE_PRIVATE)
      .edit().putString("player_state", seedPlayerStateAdapter.toJson(state)).commit()
  }

  /** PlayerState listo para entregar `contractId`: nivel suficiente, prerrequisitos
   *  encadenados marcados como completados, y la build de referencia del catálogo
   *  tanto en inventario como montada. */
  private fun readyStateFor(contractId: String, extraGold: Int = 0): PlayerState {
    val contract = WorkshopContractCatalog.findById(contractId)!!
    val chain = generateSequence(contract.prerequisiteId) { id ->
      WorkshopContractCatalog.findById(id)?.prerequisiteId
    }.toSet()
    val assembled = contract.referenceBuildIds.mapKeys { it.key.name }
    return PlayerState(
      gold = extraGold,
      xp = (contract.level - 1) * 100,
      completedWorkshopContractIds = chain,
      activeWorkshopContractId = contractId,
      inventoryItemIds = contract.referenceBuildIds.values.toList(),
      assembledPcIds = assembled
    )
  }

  // ============ ECONOMÍA: contrato del precio del cofre (P = CHEST_PRICE) ============

  @Test
  fun chest_price_is_300_single_source_of_truth() {
    assertEquals(300, RewardRules.CHEST_PRICE)
  }

  // ============ P4: venta de duplicados ============

  @Test
  fun sell_prices_match_spec_by_rarity() {
    assertEquals(50, RewardRules.sellPrice(ComponentTier.COMMON))
    assertEquals(100, RewardRules.sellPrice(ComponentTier.RARE))
    assertEquals(200, RewardRules.sellPrice(ComponentTier.EPIC))
    assertEquals(350, RewardRules.sellPrice(ComponentTier.LEGENDARY))
  }

  @Test
  fun sell_one_duplicate_keeps_one_copy_and_credits_exact_gold() {
    val mgr = manager()
    val state = PlayerState(inventoryItemIds = listOf("cpu_intel_i3", "cpu_intel_i3", "cpu_intel_i3"))
    val outcome = mgr.sellDuplicateComponents(state, "cpu_intel_i3", sellAll = false)
    val sold = outcome as SellDuplicatesOutcome.Sold
    assertEquals(1, sold.quantitySold)
    assertEquals(50, sold.goldEarned)
    assertEquals(2, sold.state.inventoryItemIds.count { it == "cpu_intel_i3" }) // conserva 2 (vendió 1 de 3)
  }

  @Test
  fun sell_all_duplicates_keeps_exactly_one_copy() {
    val mgr = manager()
    val state = PlayerState(inventoryItemIds = listOf("cpu_intel_i3", "cpu_intel_i3", "cpu_intel_i3", "cpu_intel_i3"))
    val outcome = mgr.sellDuplicateComponents(state, "cpu_intel_i3", sellAll = true)
    val sold = outcome as SellDuplicatesOutcome.Sold
    assertEquals(3, sold.quantitySold) // 4 - 1 conservada
    assertEquals(150, sold.goldEarned) // 3 * 50
    assertEquals(1, sold.state.inventoryItemIds.count { it == "cpu_intel_i3" })
  }

  @Test
  fun cannot_sell_the_last_copy() {
    val mgr = manager()
    val state = PlayerState(inventoryItemIds = listOf("cpu_intel_i3"))
    assertEquals(SellDuplicatesOutcome.Rejected, mgr.sellDuplicateComponents(state, "cpu_intel_i3", sellAll = false))
    assertEquals(SellDuplicatesOutcome.Rejected, mgr.sellDuplicateComponents(state, "cpu_intel_i3", sellAll = true))
  }

  @Test
  fun cannot_sell_item_not_owned_at_all() {
    val mgr = manager()
    assertEquals(SellDuplicatesOutcome.Rejected, mgr.sellDuplicateComponents(PlayerState(), "cpu_intel_i3", sellAll = false))
  }

  @Test
  fun selling_duplicates_of_one_item_never_touches_other_stock() {
    val mgr = manager()
    val state = PlayerState(inventoryItemIds = listOf("cpu_intel_i3", "cpu_intel_i3", "ram_corsair_8"))
    val outcome = mgr.sellDuplicateComponents(state, "cpu_intel_i3", sellAll = true) as SellDuplicatesOutcome.Sold
    assertTrue("ram_corsair_8" in outcome.state.inventoryItemIds)
    assertEquals(1, outcome.state.inventoryItemIds.count { it == "ram_corsair_8" })
  }

  @Test
  fun purchase_fails_with_zero_balance_and_deducts_nothing() {
    val result = manager().openChest(PlayerState(gold = 0))
    assertNull(result)
  }

  @Test
  fun purchase_fails_with_299_and_state_untouched() {
    val state = PlayerState(gold = RewardRules.CHEST_PRICE - 1)
    val result = manager().openChest(state)
    assertNull("299 < 300 debe rechazarse", result)
    assertEquals("Una compra fallida no toca el saldo original", 299, state.gold)
    assertTrue(state.inventoryItemIds.isEmpty())
  }

  @Test
  fun purchase_succeeds_with_exact_balance_leaving_zero() {
    val result = manager().openChest(PlayerState(gold = RewardRules.CHEST_PRICE))
    assertNotNull(result)
    assertEquals(0, result!!.first.gold)
    assertEquals(1, result.first.inventoryItemIds.size)
  }

  @Test
  fun purchase_with_780_coins_succeeds_leaving_480() {
    // Caso de aceptación P4.1: 780 monedas, cofre de 300 -> queda 480.
    val result = manager().openChest(PlayerState(gold = 780))
    assertNotNull("780 >= 300: la compra DEBE permitirse", result)
    assertEquals("Descuento exacto de 300", 480, result!!.first.gold)
    assertEquals("Entrega exactamente 1 ítem", 1, result.first.inventoryItemIds.size)
  }

  @Test
  fun purchase_with_1000_leaves_700() {
    val result = manager().openChest(PlayerState(gold = 1000))
    assertEquals(700, result!!.first.gold)
  }

  @Test
  fun delivered_item_always_exists_in_catalog() {
    val result = manager().openChest(PlayerState(gold = 1000))
    val id = result!!.first.inventoryItemIds.first()
    assertNotNull(HardwareCatalog.getItem(id))
    assertEquals(result.second.id, id)
  }

  @Test
  fun free_claim_consumes_claim_not_gold() {
    // Mecánica dormida pero con contrato cerrado: claim gratis no cobra oro
    val result = manager().openChest(PlayerState(gold = 10, claimsRemaining = 1))
    assertNotNull(result)
    assertEquals(10, result!!.first.gold)
    assertEquals(0, result.first.claimsRemaining)
  }

  // ============ ETAPA D: gating de rareza en cofres por nivel ============

  @Test
  fun chest_at_level_1_never_delivers_epic_or_legendary() {
    // Estructural, no estadístico: RewardRules.chestTierWeights(1) ni siquiera
    // contiene EPIC/LEGENDARY como key, así que 40 semillas distintas alcanzan
    // para probar que openChest jamás las entrega a un jugador nuevo.
    repeat(40) { seed ->
      val result = manager().openChest(PlayerState(gold = RewardRules.CHEST_PRICE), kotlin.random.Random(seed))
      assertNotNull(result)
      val tier = result!!.second.tier
      assertTrue("Semilla $seed entregó $tier a nivel 1",
        tier == ComponentTier.COMMON || tier == ComponentTier.RARE)
    }
  }

  @Test
  fun chest_gating_is_the_single_source_for_ui_and_logic() {
    // El item entregado siempre respeta unlockLevel para el nivel del jugador.
    val highRoller = PlayerState(gold = RewardRules.CHEST_PRICE, xp = 3500) // nivel 36
    repeat(20) { seed ->
      val result = manager().openChest(highRoller, kotlin.random.Random(seed))
      assertNotNull(result)
      assertTrue(result!!.second.unlockLevel <= highRoller.level)
    }
  }

  // ============ ETAPA D: triggerChestOpen a nivel ViewModel ============

  // triggerChestOpen despacha en viewModelScope (Dispatchers.Main) tras un delay
  // de UX. Se reemplaza Main por un StandardTestDispatcher propio y se avanza su
  // scheduler directamente (sin runTest, para no crear un scheduler distinto).
  private lateinit var mainDispatcher: TestDispatcher

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  @Before
  fun setMainDispatcher() {
    mainDispatcher = StandardTestDispatcher()
    Dispatchers.setMain(mainDispatcher)
  }

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  @After
  fun resetMainDispatcher() {
    Dispatchers.resetMain()
  }

  @Test
  fun vm_chest_open_299_gold_fails_and_deducts_nothing() {
    seedGold(299)
    val v = vm()
    v.triggerChestOpen()
    mainDispatcher.scheduler.advanceUntilIdle()
    assertEquals(299, v.playerState.value.gold)
    assertTrue(v.playerState.value.inventoryItemIds.isEmpty())
  }

  @Test
  fun vm_chest_open_300_gold_succeeds_leaving_zero() {
    seedGold(300)
    val v = vm()
    v.triggerChestOpen()
    mainDispatcher.scheduler.advanceUntilIdle()
    assertEquals(0, v.playerState.value.gold)
    assertEquals(1, v.playerState.value.inventoryItemIds.size)
  }

  @Test
  fun vm_chest_open_780_gold_leaves_480_and_persists_item() {
    seedGold(780)
    val v = vm()
    v.triggerChestOpen()
    mainDispatcher.scheduler.advanceUntilIdle()
    assertEquals(480, v.playerState.value.gold)
    assertEquals(1, v.playerState.value.inventoryItemIds.size)
    val newItemId = v.playerState.value.inventoryItemIds.first()
    assertNotNull(HardwareCatalog.getItem(newItemId))
  }

  @Test
  fun vm_chest_open_at_level_1_never_delivers_high_tier() {
    seedGold(RewardRules.CHEST_PRICE * 5)
    val v = vm()
    repeat(5) {
      v.triggerChestOpen()
      mainDispatcher.scheduler.advanceUntilIdle()
      val item = v.recentGachaItem.value
      assertNotNull(item)
      assertTrue("Nivel 1 no debe recibir ${item!!.tier} por cofre",
        item.tier == ComponentTier.COMMON || item.tier == ComponentTier.RARE)
      v.dismissGachaDialog()
    }
  }

  // ============ ETAPA D: migración de "build_boot_complete" ============

  @Test
  fun legacy_build_boot_complete_migrates_to_flag_and_stops_polluting_lessons() {
    val legacyJson = """
      {"gold":10,"xp":0,
       "completedLessonIds":["lesson_1_cpu_1","lesson_1_cpu_2","lesson_1_cpu_3","lesson_1_cpu_4","build_boot_complete"],
       "currentStreak":0,"lastPlayDate":"","isHardcoreMode":false,"hp":3,
       "unlockedCategories":[1],"claimsRemaining":0,
       "inventoryItemIds":[],"assembledPcIds":{}}
    """.trimIndent()
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    ctx.getSharedPreferences("pc_builder_game_prefs", android.content.Context.MODE_PRIVATE)
      .edit().putString("player_state", legacyJson).commit()

    val state = GameStateManager(ctx).loadState()
    assertEquals("La migración sube saves legacy al schema actual", 4, state.schemaVersion)
    assertTrue("Debe migrar a hasBuiltFirstPc = true", state.hasBuiltFirstPc)
    assertFalse("El id ficticio no debe quedar en completedLessonIds",
      state.completedLessonIds.contains("build_boot_complete"))
    assertEquals("Las 4 lecciones reales se conservan", 4, state.completedLessonIds.size)
    assertFalse("4 lecciones reales NO deben disparar el hito de 5",
      com.example.data.ProgressionEngine.newlyCompletedMilestones(state).any { it.id == "ms_five_lessons" })
  }

  @Test
  fun fresh_save_without_legacy_flag_has_has_built_first_pc_false() {
    val state = manager().resetProgress(PlayerState())
    assertFalse(state.hasBuiltFirstPc)
  }

  // ============ P2: migración de schema v2 → v3 ============

  @Test
  fun schema_v2_save_migrates_to_v3_preserving_everything() {
    // JSON "v2" (P1): con schemaVersion, SIN completedTriageTicketIds (campo nuevo P2).
    val v2Json = """
      {"schemaVersion":2,"gold":500,"xp":1234,
       "completedLessonIds":["lesson_1_cpu_1","lesson_1_cpu_2","lesson_1_cpu_3"],
       "currentStreak":7,"lastPlayDate":"2026-07-29","lastDailyBonusDate":"2026-07-29",
       "lessonStars":{"lesson_1_cpu_1":3,"lesson_1_cpu_2":2},
       "claimedMilestones":["ms_first_lesson"],"claimedModuleRewards":[],
       "isHardcoreMode":false,"hp":3,"unlockedCategories":[1],"claimsRemaining":0,
       "inventoryItemIds":["cpu_intel_i3"],"assembledPcIds":{"CPU":"cpu_intel_i3"},
       "hasBuiltFirstPc":true}
    """.trimIndent()
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    ctx.getSharedPreferences("pc_builder_game_prefs", android.content.Context.MODE_PRIVATE)
      .edit().putString("player_state", v2Json).commit()

    val state = GameStateManager(ctx).loadState()
    assertEquals("Migra al schema actual", 4, state.schemaVersion)
    assertEquals(500, state.gold)
    assertEquals(1234, state.xp)
    assertEquals(3, state.completedLessonIds.size)
    assertEquals(7, state.currentStreak)
    assertEquals(mapOf("lesson_1_cpu_1" to 3, "lesson_1_cpu_2" to 2), state.lessonStars)
    assertEquals(setOf("ms_first_lesson"), state.claimedMilestones)
    assertEquals(listOf("cpu_intel_i3"), state.inventoryItemIds)
    assertEquals(mapOf("CPU" to "cpu_intel_i3"), state.assembledPcIds)
    assertTrue(state.hasBuiltFirstPc)
    // Campo nuevo de P2 con default seguro, sin romper nada de lo anterior.
    assertTrue("Save sin completedTriageTicketIds debe cargar con set vacío",
      state.completedTriageTicketIds.isEmpty())
    // Campos nuevos de P3 con defaults seguros.
    assertTrue(state.completedWorkshopContractIds.isEmpty())
    assertNull(state.activeWorkshopContractId)
    assertTrue(state.savedWorkshopBuilds.isEmpty())
    assertNull(state.bestWorkshopBuild)
  }

  // ============ P3: migración de schema v3 → v4 ============

  @Test
  fun schema_v3_save_migrates_to_v4_preserving_everything_including_p2_fields() {
    val v3Json = """
      {"schemaVersion":3,"gold":800,"xp":3500,
       "completedLessonIds":["lesson_1_cpu_1"],
       "currentStreak":2,"lastPlayDate":"2026-08-01","lastDailyBonusDate":"2026-08-01",
       "lessonStars":{"lesson_1_cpu_1":3},
       "claimedMilestones":["ms_first_lesson"],"claimedModuleRewards":[],
       "isHardcoreMode":false,"hp":3,"unlockedCategories":[1],"claimsRemaining":0,
       "inventoryItemIds":["cpu_intel_i3","gpu_rtx_4090"],"assembledPcIds":{"CPU":"cpu_intel_i3"},
       "hasBuiltFirstPc":true,"completedTriageTicketIds":["t_1","t_2"]}
    """.trimIndent()
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    ctx.getSharedPreferences("pc_builder_game_prefs", android.content.Context.MODE_PRIVATE)
      .edit().putString("player_state", v3Json).commit()

    val state = GameStateManager(ctx).loadState()
    assertEquals(4, state.schemaVersion)
    // Progreso preexistente (incluye campos de P2) intacto.
    assertEquals(800, state.gold)
    assertEquals(3500, state.xp)
    assertEquals(setOf("lesson_1_cpu_1"), state.completedLessonIds)
    assertEquals(2, state.currentStreak)
    assertEquals(setOf("ms_first_lesson"), state.claimedMilestones)
    assertEquals(listOf("cpu_intel_i3", "gpu_rtx_4090"), state.inventoryItemIds)
    assertEquals(mapOf("CPU" to "cpu_intel_i3"), state.assembledPcIds)
    assertTrue(state.hasBuiltFirstPc)
    assertEquals(setOf("t_1", "t_2"), state.completedTriageTicketIds)
    // Campos nuevos de P3 con defaults seguros.
    assertTrue(state.completedWorkshopContractIds.isEmpty())
    assertNull(state.activeWorkshopContractId)
    assertTrue(state.savedWorkshopBuilds.isEmpty())
    assertNull(state.bestWorkshopBuild)
  }

  @Test
  fun unknown_active_workshop_contract_id_resets_to_null_on_load() {
    // Simula un contrato que existía en una versión vieja del catálogo y ya no existe.
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    val json = """{"gold":0,"xp":0,"activeWorkshopContractId":"abso_99_ficticio"}"""
    ctx.getSharedPreferences("pc_builder_game_prefs", android.content.Context.MODE_PRIVATE)
      .edit().putString("player_state", json).commit()
    val state = GameStateManager(ctx).loadState()
    assertNull("Contrato activo desconocido debe volver a null", state.activeWorkshopContractId)
  }

  // ============ P2: Diagnóstico paga SOLO la primera resolución ============

  @Test
  fun resolve_triage_ticket_pays_gold_and_xp_only_on_first_resolution() {
    val mgr = manager()
    val first = mgr.resolveTriageTicket(PlayerState(gold = 0, xp = 0), "t_1", rewardGold = 30, rewardXp = 40)
    assertEquals(30, first.gold)
    assertEquals(40, first.xp)
    assertTrue("t_1" in first.completedTriageTicketIds)

    // Repetir el mismo id: NO vuelve a pagar (idempotente).
    val second = mgr.resolveTriageTicket(first, "t_1", rewardGold = 30, rewardXp = 40)
    assertEquals("Repetir no debe sumar oro de nuevo", 30, second.gold)
    assertEquals("Repetir no debe sumar XP de nuevo", 40, second.xp)
    assertEquals(1, second.completedTriageTicketIds.size)
  }

  @Test
  fun vm_double_tap_next_triage_case_does_not_double_pay() {
    val v = vm()
    v.startTriageGame()
    val turn = v.currentTriageTurn.value
    v.selectTriageOption(turn[0].correctIndex)
    v.checkTriageAnswer()
    v.nextTriageCase() // avanza + paga
    val goldAfterFirstAdvance = v.playerState.value.gold

    // Doble-tap: llamar nextTriageCase() de nuevo SIN volver a seleccionar/chequear.
    v.nextTriageCase()
    assertEquals("Doble-tap no puede pagar dos veces", goldAfterFirstAdvance, v.playerState.value.gold)
  }

  // ============ P2: hitos evaluados desde minijuegos, sin duplicar ============

  @Test
  fun triage_resolution_grants_account_level_milestone_exactly_once() {
    // Sembrado a 5xp del nivel 5 (level = xp/100 + 1): resolver un caso de
    // Diagnóstico ya alcanza para cruzar el umbral y debe otorgar ms_level_5.
    manager().addXpAndGold(PlayerState(), addedXp = 395, addedGold = 0)
    val v = vm()
    v.startTriageGame()
    val turn = v.currentTriageTurn.value

    v.selectTriageOption(turn[0].correctIndex)
    v.checkTriageAnswer()
    v.nextTriageCase()
    assertTrue("Debe cruzar nivel 5 tras resolver el caso", v.playerState.value.level >= 5)
    assertTrue("ms_level_5 debe otorgarse desde Diagnóstico, no solo desde lecciones",
      v.playerState.value.claimedMilestones.contains("ms_level_5"))
    val claimedAfterFirst = v.playerState.value.claimedMilestones.size

    // Resolver el siguiente caso del turno: el hito YA reclamado no se duplica.
    v.selectTriageOption(turn[1].correctIndex)
    v.checkTriageAnswer()
    v.nextTriageCase()
    assertEquals("Evaluar hitos de nuevo no debe duplicar uno ya reclamado",
      claimedAfterFirst, v.playerState.value.claimedMilestones.size)
  }

  // ============ ETAPA D: oro del resumen coincide con el oro acreditado ============

  @Test
  fun lesson_summary_gold_matches_real_credited_delta_when_milestone_fires() {
    val v = vm()
    // Primera lección jamás jugada: dispara ms_first_lesson (+30 oro extra) además
    // del oro base de la lección. El resumen debe mostrar el TOTAL acreditado.
    val lesson = GameCurriculum.modules.first()
    val goldBefore = v.playerState.value.gold
    playLessonPerfect(v, lesson)
    val summary = v.lessonSummary.value!!
    val goldAfter = v.playerState.value.gold
    assertEquals("goldEarned debe ser EXACTAMENTE el delta real acreditado",
      goldAfter - goldBefore, summary.goldEarned)
    assertTrue("Este caso debe incluir al menos un hito con oro",
      summary.milestonesUnlocked.isNotEmpty())
  }

  // ============ P4.1: reducción de economía de lección (gold×0.65, xp×0.85) ============

  @Test
  fun lesson_reward_reduced_by_p4_multipliers_stars_and_external_prizes_untouched() {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    val today = sdf.format(java.util.Date())
    val allMilestonesClaimed = com.example.data.MilestoneCatalog.milestones.map { it.id }.toSet()
    // Estado limpio salvo por: sin bonus diario disponible hoy, y todos los hitos
    // ya reclamados (así el gold del resumen es EXCLUSIVAMENTE el de la lección,
    // sin contaminación de hitos/módulo).
    seedState(PlayerState(claimedMilestones = allMilestonesClaimed, lastDailyBonusDate = today))
    val v = vm()
    val lesson = GameCurriculum.modules.filter { it.moduleNumber == 1 }[1] // no es la última: no completa el módulo
    playLessonPerfect(v, lesson)
    val summary = v.lessonSummary.value!!

    // playLessonPerfect responde TODO bien y a tiempo -> también dispara combo
    // (COMBO_THRESHOLD) y desafío (CHALLENGE_QUESTIONS finales) — hay que sumar
    // esos bonos ANTES del multiplicador P4, igual que hace finishLesson.
    val totalQuestions = lesson.questions.size
    val baseCount = if (totalQuestions > GameViewModel.CHALLENGE_QUESTIONS) {
      totalQuestions - GameViewModel.CHALLENGE_QUESTIONS
    } else totalQuestions
    var bonusGold = 0
    var bonusXp = 0
    for (i in 1..totalQuestions) {
      if (i > baseCount) { bonusGold += GameViewModel.CHALLENGE_GOLD_BONUS; bonusXp += GameViewModel.CHALLENGE_XP_BONUS }
      if (i >= GameViewModel.COMBO_THRESHOLD) bonusGold += GameViewModel.COMBO_GOLD_BONUS
    }
    val preMultiplierGold = (lesson.goldReward * RewardRules.goldMultiplier(3)).toInt() + bonusGold
    val preMultiplierXp = lesson.xpReward + bonusXp
    val expectedGold = (preMultiplierGold * RewardRules.LESSON_GOLD_MULTIPLIER).toInt()
    val expectedXp = (preMultiplierXp * RewardRules.LESSON_XP_MULTIPLIER).toInt()
    assertEquals(3, summary.stars) // las estrellas NO se reducen
    assertEquals("Oro de lección reducido al 50%", expectedGold, summary.goldEarned)
    assertEquals("XP de lección reducida al 85%", expectedXp, summary.xpEarned)
    assertTrue("No debe haber premios externos en este caso controlado", summary.milestonesUnlocked.isEmpty())
    assertNull(summary.moduleReward)
  }

  @Test
  fun fail_consolation_xp_is_never_reduced_by_p4_multiplier() {
    seedGold(0)
    val v = vm()
    val lesson = GameCurriculum.modules.first()
    v.startLesson(lesson)
    // Responde todo mal a propósito para fallar la lección (0 estrellas).
    repeat(lesson.questions.size) {
      val q = v.sessionQuestions.value[v.currentQuestionIndex.value]
      val wrongIndex = (q.correctIndex + 1) % q.options.size
      v.selectQuizOption(wrongIndex)
      v.checkQuizAnswer()
      v.nextQuizQuestion()
    }
    val summary = v.lessonSummary.value!!
    assertFalse(summary.passed)
    assertEquals("Consolación por fallo NUNCA se reduce", RewardRules.FAIL_CONSOLATION_XP, summary.xpEarned)
  }

  // ============ TALLER: validación de builds incompletas (sin crash) ============

  @Test
  fun empty_build_is_invalid_and_lists_all_core_missing() {
    val r = CompatibilityEngine.checkBuild(null, null, null, null, null, null, null)
    assertFalse(r.isValid)
    assertEquals(0, r.performanceScore)
    val msg = r.errors.joinToString()
    listOf("CPU", "Motherboard", "RAM", "PSU").forEach {
      assertTrue("Debe reportar $it faltante", msg.contains(it))
    }
    assertTrue("bootLog nunca vacío (la UI lo renderiza)", r.bootLog.isNotEmpty())
  }

  @Test
  fun single_missing_component_reported_without_crash() {
    val cpu = HardwareCatalog.getItem("cpu_intel_i3")
    val mobo = HardwareCatalog.getItem("mobo_h610")
    val ram = HardwareCatalog.getItem("ram_corsair_8")
    // Falta PSU
    val r = CompatibilityEngine.checkBuild(cpu, mobo, ram, null, null, null, null)
    assertFalse(r.isValid)
    assertTrue(r.errors.joinToString().contains("PSU"))
  }

  @Test
  fun repeated_invalid_boot_attempts_are_stable() {
    repeat(5) {
      val r = CompatibilityEngine.checkBuild(null, null, null, null, null, null, null)
      assertFalse(r.isValid)
    }
  }

  @Test
  fun fixing_the_build_after_error_allows_valid_boot() {
    val cpu = HardwareCatalog.getItem("cpu_intel_i3")
    val mobo = HardwareCatalog.getItem("mobo_h610")
    val ram = HardwareCatalog.getItem("ram_corsair_8")
    val psu = HardwareCatalog.getItem("psu_evga_600")
    val storage = HardwareCatalog.getItem("storage_ssd")
    val cooler = HardwareCatalog.getItem("cooler_stock_intel")
    val r = CompatibilityEngine.checkBuild(cpu, mobo, ram, null, storage, psu, cooler)
    assertTrue("Build compatible completo debe encender: ${r.errors}", r.isValid)
    assertTrue(r.performanceScore > 0)
  }

  // ============ MODO DIAGNÓSTICO: secuencia sin loop y fallo sin avance ============

  @Test
  fun failure_does_not_advance_case_and_pays_nothing() {
    val v = vm()
    v.startTriageGame()
    val turn = v.currentTriageTurn.value
    val goldBefore = v.playerState.value.gold
    val wrong = (turn[0].correctIndex + 1) % turn[0].options.size
    v.selectTriageOption(wrong)
    v.checkTriageAnswer()
    v.nextTriageCase() // fallo -> reintento
    assertEquals("Fallar NO avanza el caso", 0, v.currentTriageIndex.value)
    assertEquals("Fallar NO paga recompensa", goldBefore, v.playerState.value.gold)
    assertFalse(v.isTriageSequenceCompleted.value)
    assertFalse("El intento debe reiniciarse para permitir reintento", v.isTriageChecked.value)
  }

  @Test
  fun success_advances_and_pays_reward() {
    val v = vm()
    v.startTriageGame()
    val turn = v.currentTriageTurn.value
    val goldBefore = v.playerState.value.gold
    v.selectTriageOption(turn[0].correctIndex)
    v.checkTriageAnswer()
    v.nextTriageCase()
    assertEquals(1, v.currentTriageIndex.value)
    assertEquals(goldBefore + turn[0].rewardGold, v.playerState.value.gold)
  }

  @Test
  fun completing_last_case_terminates_and_never_loops_to_first() {
    val v = vm()
    v.startTriageGame()
    val turn = v.currentTriageTurn.value
    assertEquals("Un turno tiene TICKETS_PER_TURN casos", TriageCatalog.TICKETS_PER_TURN, turn.size)
    turn.forEachIndexed { i, ticket ->
      v.selectTriageOption(ticket.correctIndex)
      v.checkTriageAnswer()
      v.nextTriageCase()
      if (i < turn.size - 1) {
        assertEquals(i + 1, v.currentTriageIndex.value)
      }
    }
    assertTrue("Último caso resuelto -> secuencia COMPLETADA", v.isTriageSequenceCompleted.value)
    // Pulsaciones extra en estado terminal no reinician ni avanzan nada
    v.nextTriageCase()
    assertTrue(v.isTriageSequenceCompleted.value)
    assertEquals("Jamás vuelve solo al caso 0 en bucle", turn.size - 1, v.currentTriageIndex.value)
  }

  @Test
  fun explicit_restart_resets_sequence_cleanly() {
    val v = vm()
    v.startTriageGame()
    v.currentTriageTurn.value.forEach { t ->
      v.selectTriageOption(t.correctIndex); v.checkTriageAnswer(); v.nextTriageCase()
    }
    assertTrue(v.isTriageSequenceCompleted.value)
    v.startTriageGame() // decisión explícita del jugador
    assertFalse(v.isTriageSequenceCompleted.value)
    assertEquals(0, v.currentTriageIndex.value)
  }

  @Test
  fun retry_after_failure_then_success_advances_correctly() {
    val v = vm()
    v.startTriageGame()
    val t0 = v.currentTriageTurn.value[0]
    // Fallo + reintento
    v.selectTriageOption((t0.correctIndex + 1) % t0.options.size)
    v.checkTriageAnswer()
    v.nextTriageCase()
    assertEquals(0, v.currentTriageIndex.value)
    // Éxito en el reintento
    v.selectTriageOption(t0.correctIndex)
    v.checkTriageAnswer()
    v.nextTriageCase()
    assertEquals("Tras reintentar y acertar, avanza al caso 2", 1, v.currentTriageIndex.value)
  }

  // ============ REWARDS (Prompt B): nivel normal no da hardware ============

  /** Juega y aprueba una lección respondiendo todo correcto. */
  private fun playLessonPerfect(v: GameViewModel, lesson: com.example.data.LessonModule) {
    v.startLesson(lesson)
    repeat(lesson.questions.size) {
      val q = v.sessionQuestions.value[v.currentQuestionIndex.value]
      v.selectQuizOption(q.correctIndex)
      v.checkQuizAnswer()
      v.nextQuizQuestion()
    }
  }

  @Test
  fun normal_level_completion_grants_no_hardware() {
    val v = vm()
    // Segunda lección del módulo 1 (no completa el módulo, no es hito de módulo)
    val lesson = GameCurriculum.modules.filter { it.moduleNumber == 1 }[1]
    val invBefore = v.playerState.value.inventoryItemIds.size
    playLessonPerfect(v, lesson)
    val summary = v.lessonSummary.value
    assertNotNull(summary)
    assertNull("Un nivel normal NO entrega premio de módulo", summary!!.moduleReward)
    // El único hardware permitido vendría de un hito con componente; comprobamos
    // que el inventario no creció por un "drop de nivel" rutinario.
    val invAfter = v.playerState.value.inventoryItemIds.size
    val milestoneItems = summary.milestonesUnlocked.count { it.component != null }
    assertEquals("El stock solo puede crecer por hitos, nunca por drop de nivel",
      invBefore + milestoneItems, invAfter)
  }

  @Test
  fun completing_a_full_module_grants_themed_reward_once() {
    val v = vm()
    val moduleLessons = GameCurriculum.modules.filter { it.moduleNumber == 1 }
    var moduleRewardCount = 0
    moduleLessons.forEach { lesson ->
      playLessonPerfect(v, lesson)
      if (v.lessonSummary.value?.moduleReward != null) moduleRewardCount++
      v.dismissLessonSummary()
    }
    assertEquals("El premio de módulo se entrega exactamente una vez", 1, moduleRewardCount)
    assertTrue("El módulo 1 quedó marcado como reclamado",
      v.playerState.value.claimedModuleRewards.contains(1))
  }

  @Test
  fun replaying_completed_module_does_not_regrant_reward() {
    val v = vm()
    val moduleLessons = GameCurriculum.modules.filter { it.moduleNumber == 1 }
    moduleLessons.forEach { playLessonPerfect(v, it); v.dismissLessonSummary() }
    val invAfterFirst = v.playerState.value.inventoryItemIds.size
    // Rejugar una lección del módulo ya completado
    playLessonPerfect(v, moduleLessons.last())
    assertNull("Rejugar no vuelve a dar premio de módulo", v.lessonSummary.value?.moduleReward)
    // El stock no debe crecer por el módulo (puede crecer por hitos nuevos, pero
    // a esta altura ya se reclamaron los alcanzables del módulo)
    assertEquals(invAfterFirst, v.playerState.value.inventoryItemIds.size)
  }

  @Test
  fun first_lesson_ever_unlocks_first_step_milestone() {
    val v = vm()
    val lesson = GameCurriculum.modules.first()
    playLessonPerfect(v, lesson)
    val summary = v.lessonSummary.value!!
    assertTrue("Primera lección debe otorgar el hito 'primer paso'",
      summary.milestonesUnlocked.any { it.milestone.id == "ms_first_lesson" })
    assertTrue(v.playerState.value.claimedMilestones.contains("ms_first_lesson"))
  }

  // ============ COMPATIBILIDAD DE DATOS: save legacy (v1.1) carga sin crash ============

  @Test
  fun legacy_save_without_new_fields_loads_with_safe_defaults() {
    // JSON tal como lo escribía v1.1: SIN lessonStars, claimedMilestones,
    // claimedModuleRewards, lastDailyBonusDate. Con oro, xp, stock y racha reales.
    val legacyJson = """
      {"gold":78,"xp":250,"completedLessonIds":["lesson_1_cpu_1","lesson_1_cpu_2"],
       "currentStreak":3,"lastPlayDate":"2026-07-07","isHardcoreMode":false,"hp":3,
       "unlockedCategories":[1],"claimsRemaining":0,
       "inventoryItemIds":["cpu_intel_i3","ram_corsair_8"],"assembledPcIds":{}}
    """.trimIndent()
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    ctx.getSharedPreferences("pc_builder_game_prefs", android.content.Context.MODE_PRIVATE)
      .edit().putString("player_state", legacyJson).commit()

    val state = GameStateManager(ctx).loadState()
    // Progreso previo preservado
    assertEquals(4, state.schemaVersion)
    assertEquals(78, state.gold)
    assertEquals(250, state.xp)
    assertEquals(3, state.currentStreak)
    assertEquals(2, state.completedLessonIds.size)
    assertEquals(2, state.inventoryItemIds.size)
    // Campos nuevos con defaults seguros
    assertTrue(state.lessonStars.isEmpty())
    assertTrue(state.claimedMilestones.isEmpty())
    assertTrue(state.claimedModuleRewards.isEmpty())
    assertEquals("", state.lastDailyBonusDate)
    assertFalse("Campo nuevo (Etapa D) no rompe carga de save v1.1", state.hasBuiltFirstPc)
    assertTrue("Campo nuevo (P2) no rompe carga de save v1.1", state.completedTriageTicketIds.isEmpty())
    assertTrue("Campo nuevo (P3) no rompe carga de save v1.1", state.completedWorkshopContractIds.isEmpty())
    assertNull(state.activeWorkshopContractId)
    // El stock legacy sigue resolviendo contra el catálogo (sin crash)
    state.inventoryItemIds.forEach { assertNotNull(HardwareCatalog.getItem(it)) }
  }

  @Test
  fun corrupt_save_falls_back_to_fresh_state_without_crash() {
    val ctx = ApplicationProvider.getApplicationContext<Application>()
    ctx.getSharedPreferences("pc_builder_game_prefs", android.content.Context.MODE_PRIVATE)
      .edit().putString("player_state", "{not valid json").commit()
    val state = GameStateManager(ctx).loadState()
    assertEquals(0, state.gold) // PlayerState() por defecto, sin crash
  }

  // ============ P3: Taller con Propósito — GameStateManager (puro) ============

  @Test
  fun select_workshop_contract_blocked_when_locked() {
    val mgr = manager()
    val contract = WorkshopContractCatalog.findById("abso_05_gaming1080")!! // nivel 10
    val state = PlayerState(xp = 0) // nivel 1
    val result = mgr.selectWorkshopContract(state, contract.id)
    assertNull("Bloqueado no puede activarse ni llamando directo", result.activeWorkshopContractId)
  }

  @Test
  fun select_workshop_contract_succeeds_when_unlocked() {
    val mgr = manager()
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val result = mgr.selectWorkshopContract(PlayerState(), contract.id)
    assertEquals(contract.id, result.activeWorkshopContractId)
  }

  @Test
  fun select_workshop_contract_null_deactivates() {
    val mgr = manager()
    val active = PlayerState(activeWorkshopContractId = "abso_01_office")
    val result = mgr.selectWorkshopContract(active, null)
    assertNull(result.activeWorkshopContractId)
  }

  // ============ P4: deliverWorkshopContract — GameStateManager (transaccional) ============

  private fun componentsFor(contract: WorkshopContract): Map<ComponentType, HardwareItem?> =
    ComponentType.entries.associateWith { type -> contract.referenceBuildIds[type]?.let { HardwareCatalog.getItem(it) } }

  private fun bootFor(components: Map<ComponentType, HardwareItem?>) = CompatibilityEngine.checkBuild(
    cpu = components[ComponentType.CPU], mobo = components[ComponentType.MOTHERBOARD],
    ram = components[ComponentType.RAM], gpu = components[ComponentType.GPU],
    storage = components[ComponentType.STORAGE], psu = components[ComponentType.PSU],
    cooler = components[ComponentType.COOLER]
  )

  @Test
  fun deliver_workshop_contract_consumes_exactly_one_of_each_installed_component_keeps_duplicates() {
    val mgr = manager()
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val components = componentsFor(contract)
    val compatibility = bootFor(components)
    val duplicateCpu = contract.referenceBuildIds[ComponentType.CPU]!!
    val base = readyStateFor(contract.id)
    val state = base.copy(inventoryItemIds = base.inventoryItemIds + duplicateCpu + "gpu_gtx_1650")

    val outcome = mgr.deliverWorkshopContract(state, contract.id, components, compatibility)
    val delivered = outcome as WorkshopDeliveryOutcome.Delivered
    assertTrue("Duplicado de CPU debe sobrevivir (solo se retira 1 unidad)", duplicateCpu in delivered.state.inventoryItemIds)
    assertTrue("Pieza ajena al armado nunca se toca", "gpu_gtx_1650" in delivered.state.inventoryItemIds)
    assertTrue("Armado se vacía tras entregar", delivered.state.assembledPcIds.isEmpty())
    assertNull("Pedido activo se cierra", delivered.state.activeWorkshopContractId)
    // El resto de las piezas instaladas (sin duplicado) se retiraron por completo.
    contract.referenceBuildIds.values.filter { it != duplicateCpu }.forEach {
      assertFalse("$it debe consumirse", it in delivered.state.inventoryItemIds)
    }
  }

  @Test
  fun deliver_workshop_contract_pays_full_reward_on_first_delivery() {
    val mgr = manager()
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val components = componentsFor(contract)
    val outcome = mgr.deliverWorkshopContract(state = readyStateFor(contract.id), contractId = contract.id, components = components, compatibility = bootFor(components))
    val delivered = outcome as WorkshopDeliveryOutcome.Delivered
    assertEquals(contract.reward.gold, delivered.goldAwarded)
    assertEquals(contract.reward.xp, delivered.xpAwarded)
    assertTrue(delivered.wasFirstDelivery)
    assertTrue(contract.id in delivered.state.completedWorkshopContractIds)
  }

  @Test
  fun deliver_workshop_contract_pays_70_percent_floor_on_repeat() {
    val mgr = manager()
    val contract = WorkshopContractCatalog.findById("abso_01_office")!! // reward gold=20 xp=25
    val components = componentsFor(contract)
    val state = readyStateFor(contract.id).let {
      it.copy(completedWorkshopContractIds = it.completedWorkshopContractIds + contract.id)
    }
    val outcome = mgr.deliverWorkshopContract(state, contract.id, components, bootFor(components))
    val delivered = outcome as WorkshopDeliveryOutcome.Delivered
    assertEquals("floor(20*0.7)=14", 14, delivered.goldAwarded)
    assertEquals("floor(25*0.7)=17", 17, delivered.xpAwarded)
    assertFalse(delivered.wasFirstDelivery)
    // Repetición también consume la PC completa.
    assertTrue(delivered.state.assembledPcIds.isEmpty())
  }

  @Test
  fun deliver_workshop_contract_rejected_evaluation_never_mutates_persisted_state() {
    val mgr = manager()
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val components = componentsFor(contract).toMutableMap()
    components[ComponentType.GPU] = HardwareCatalog.getItem("gpu_gtx_1650") // rompe "sin GPU"
    val base = readyStateFor(contract.id)
    val state = base.copy(
      inventoryItemIds = base.inventoryItemIds + "gpu_gtx_1650",
      assembledPcIds = base.assembledPcIds + ("GPU" to "gpu_gtx_1650"),
      gold = 5
    )
    seedState(state)

    val outcome = mgr.deliverWorkshopContract(state, contract.id, components, bootFor(components))
    assertTrue(outcome is WorkshopDeliveryOutcome.Rejected)
    assertEquals("Estado persistido no debe tocarse en un rechazo", state, mgr.loadState())
  }

  @Test
  fun deliver_workshop_contract_inventory_mismatch_rejected_without_mutation() {
    val mgr = manager()
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val components = componentsFor(contract)
    // Armado dice tener las piezas pero el inventario está vacío (estado inconsistente/manipulado).
    val state = readyStateFor(contract.id).copy(inventoryItemIds = emptyList(), gold = 3)
    seedState(state)

    val outcome = mgr.deliverWorkshopContract(state, contract.id, components, bootFor(components))
    assertEquals(WorkshopRejectionReason.INVENTORY_MISMATCH, (outcome as WorkshopDeliveryOutcome.Rejected).reason)
    assertEquals(state, mgr.loadState())
  }

  // ============ P3: 5 slots de builds guardadas ============

  private fun sampleSnapshot(score: Int = 850) = com.example.data.BuildSnapshot(
    componentIds = mapOf("CPU" to "cpu_intel_i3", "RAM" to "ram_corsair_8"),
    score = score, totalValue = 189, powerConsumption = 165, warningsCount = 1
  )

  @Test
  fun save_workshop_build_slot_defaults_empty_name_to_build_n() {
    val mgr = manager()
    val result = mgr.saveWorkshopBuildSlot(PlayerState(), "slot_3", "   ", sampleSnapshot())
    assertEquals("Build 3", result.savedWorkshopBuilds["slot_3"]?.name)
  }

  @Test
  fun save_workshop_build_slot_trims_and_caps_name_at_24_chars() {
    val mgr = manager()
    val longName = "Esta es una build con un nombre carisimo y larguisimo"
    val result = mgr.saveWorkshopBuildSlot(PlayerState(), "slot_1", "  $longName  ", sampleSnapshot())
    val savedName = result.savedWorkshopBuilds["slot_1"]?.name
    assertNotNull(savedName)
    assertTrue("Nombre debe recortarse a 24 caracteres", savedName!!.length <= 24)
    assertFalse("Nombre no debe conservar espacios al borde", savedName.startsWith(" ") || savedName.endsWith(" "))
  }

  @Test
  fun rename_workshop_build_slot_changes_name_keeps_snapshot() {
    val mgr = manager()
    val saved = mgr.saveWorkshopBuildSlot(PlayerState(), "slot_2", "Original", sampleSnapshot(score = 777))
    val renamed = mgr.renameWorkshopBuildSlot(saved, "slot_2", "Nuevo Nombre")
    assertEquals("Nuevo Nombre", renamed.savedWorkshopBuilds["slot_2"]?.name)
    assertEquals(777, renamed.savedWorkshopBuilds["slot_2"]?.snapshot?.score)
  }

  @Test
  fun rename_workshop_build_slot_noop_when_slot_empty() {
    val mgr = manager()
    val result = mgr.renameWorkshopBuildSlot(PlayerState(), "slot_4", "Algo")
    assertTrue(result.savedWorkshopBuilds.isEmpty())
  }

  @Test
  fun delete_workshop_build_slot_removes_only_that_slot() {
    val mgr = manager()
    var state = mgr.saveWorkshopBuildSlot(PlayerState(), "slot_1", "A", sampleSnapshot())
    state = mgr.saveWorkshopBuildSlot(state, "slot_2", "B", sampleSnapshot())
    val afterDelete = mgr.deleteWorkshopBuildSlot(state, "slot_1")
    assertFalse("slot_1" in afterDelete.savedWorkshopBuilds)
    assertTrue("slot_2 no debe afectarse", "slot_2" in afterDelete.savedWorkshopBuilds)
  }

  @Test
  fun five_slots_are_independent() {
    val mgr = manager()
    var state = PlayerState()
    listOf("slot_1", "slot_2", "slot_3", "slot_4", "slot_5").forEachIndexed { i, slot ->
      state = mgr.saveWorkshopBuildSlot(state, slot, "Build de test $i", sampleSnapshot(score = i))
    }
    assertEquals(5, state.savedWorkshopBuilds.size)
    assertEquals(0, state.savedWorkshopBuilds["slot_1"]?.snapshot?.score)
    assertEquals(4, state.savedWorkshopBuilds["slot_5"]?.snapshot?.score)
  }

  @Test
  fun load_workshop_build_slot_rejects_unowned_piece_without_touching_state() {
    val mgr = manager()
    val snapshot = sampleSnapshot().copy(componentIds = mapOf("CPU" to "cpu_intel_i3"))
    // El jugador ya NO tiene la pieza en inventario (se guardó, pero se "perdió").
    val state = PlayerState(inventoryItemIds = emptyList()).let {
      it.copy(savedWorkshopBuilds = mapOf("slot_1" to com.example.data.SavedWorkshopBuild("Test", snapshot)))
    }
    val result = mgr.loadWorkshopBuildSlot(state, "slot_1")
    assertNull("Pieza no poseída: la carga debe rechazarse", result)
  }

  @Test
  fun load_workshop_build_slot_rejects_unknown_catalog_id() {
    val mgr = manager()
    val snapshot = sampleSnapshot().copy(componentIds = mapOf("CPU" to "cpu_ficticio_inexistente"))
    val state = PlayerState(
      inventoryItemIds = listOf("cpu_ficticio_inexistente"),
      savedWorkshopBuilds = mapOf("slot_1" to com.example.data.SavedWorkshopBuild("Test", snapshot))
    )
    assertNull(mgr.loadWorkshopBuildSlot(state, "slot_1"))
  }

  @Test
  fun load_workshop_build_slot_replaces_assembled_pc_ids_atomically_when_valid() {
    val mgr = manager()
    val snapshot = sampleSnapshot().copy(componentIds = mapOf("CPU" to "cpu_intel_i3", "RAM" to "ram_corsair_8"))
    val state = PlayerState(
      inventoryItemIds = listOf("cpu_intel_i3", "ram_corsair_8"),
      assembledPcIds = mapOf("GPU" to "gpu_gtx_1650"), // armado actual distinto, debe reemplazarse
      savedWorkshopBuilds = mapOf("slot_1" to com.example.data.SavedWorkshopBuild("Test", snapshot))
    )
    val result = mgr.loadWorkshopBuildSlot(state, "slot_1")
    assertNotNull(result)
    assertEquals(mapOf("CPU" to "cpu_intel_i3", "RAM" to "ram_corsair_8"), result!!.assembledPcIds)
  }

  @Test
  fun load_workshop_build_slot_returns_null_for_missing_slot() {
    assertNull(manager().loadWorkshopBuildSlot(PlayerState(), "slot_1"))
  }

  // ============ P3: entrega de encargos — nivel ViewModel (integración) ============

  @Test
  fun deliver_active_contract_pays_reward_and_marks_completed() {
    seedState(readyStateFor("abso_01_office"))
    val v = vm()
    val goldBefore = v.playerState.value.gold
    v.deliverActiveWorkshopContract()
    val state = v.playerState.value
    assertTrue("abso_01_office" in state.completedWorkshopContractIds)
    val delivery = v.workshopDeliveryResult.value
    assertNotNull(delivery)
    assertTrue(delivery!!.evaluation.satisfied)
    assertTrue(delivery.awardedNow)
    // Primer encargo entregado -> también dispara ms_first_workshop_contract (+25/+20).
    assertTrue(delivery.milestoneAwards.any { it.milestone.id == "ms_first_workshop_contract" })
    assertEquals(
      "Oro = reward del encargo + reward del hito ms_first_workshop_contract",
      goldBefore + 20 + 25, state.gold
    )
  }

  @Test
  fun deliver_same_contract_twice_in_a_row_does_not_double_pay_because_order_closes() {
    seedState(readyStateFor("abso_01_office"))
    val v = vm()
    v.deliverActiveWorkshopContract()
    val goldAfterFirst = v.playerState.value.gold
    assertNull("El pedido activo se cierra tras entregar", v.playerState.value.activeWorkshopContractId)
    assertTrue("El armado se vacía tras entregar", v.playerState.value.assembledPcIds.isEmpty())

    v.deliverActiveWorkshopContract() // sin pedido activo -> no-op, no puede volver a pagar
    assertEquals("Sin pedido activo no hay forma de pagar dos veces", goldAfterFirst, v.playerState.value.gold)
  }

  @Test
  fun repeat_delivery_requires_reselecting_and_rebuilding_and_pays_70_percent() {
    val contract = WorkshopContractCatalog.findById("abso_01_office")!! // reward gold=20 xp=25
    seedState(readyStateFor(contract.id))
    val v = vm()
    v.deliverActiveWorkshopContract() // primera entrega: consume todo, cierra el pedido
    val goldAfterFirst = v.playerState.value.gold

    // Repetir exige reabastecer inventario, reseleccionar el encargo y rearmar la PC.
    var state = v.playerState.value.copy(
      inventoryItemIds = v.playerState.value.inventoryItemIds + contract.referenceBuildIds.values
    )
    seedState(state)
    val v2 = vm()
    v2.selectWorkshopContract(contract.id)
    contract.referenceBuildIds.forEach { (type, id) -> v2.installComponentToBuild(type, id) }
    v2.deliverActiveWorkshopContract()

    val delivered = v2.workshopDeliveryResult.value
    assertNotNull(delivered)
    assertTrue("Repetición sí paga (70%)", delivered!!.awardedNow)
    assertEquals("floor(20*0.7)=14, sin hito repetido", goldAfterFirst + 14, v2.playerState.value.gold)
    assertNull("Pedido se vuelve a cerrar tras repetir", v2.playerState.value.activeWorkshopContractId)
  }

  @Test
  fun deliver_without_active_contract_does_nothing() {
    seedGold(0)
    val v = vm()
    val goldBefore = v.playerState.value.gold
    v.deliverActiveWorkshopContract()
    assertEquals(goldBefore, v.playerState.value.gold)
    assertNull(v.workshopDeliveryResult.value)
  }

  @Test
  fun deliver_unsatisfied_build_does_not_pay_and_reports_pending_requirements() {
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val ready = readyStateFor(contract.id)
    // Rompemos el requisito "sin GPU" agregando una GPU al armado e inventario.
    val broken = ready.copy(
      inventoryItemIds = ready.inventoryItemIds + "gpu_gtx_1650",
      assembledPcIds = ready.assembledPcIds + ("GPU" to "gpu_gtx_1650")
    )
    seedState(broken)
    val v = vm()
    val goldBefore = v.playerState.value.gold
    v.deliverActiveWorkshopContract()
    assertEquals("No debe pagar si no cumple los requisitos", goldBefore, v.playerState.value.gold)
    assertEquals("Inventario intacto ante rechazo", broken.inventoryItemIds, v.playerState.value.inventoryItemIds)
    assertEquals("Armado intacto ante rechazo", broken.assembledPcIds, v.playerState.value.assembledPcIds)
    assertEquals("Pedido sigue activo ante rechazo", contract.id, v.playerState.value.activeWorkshopContractId)
    assertTrue("abso_01_office" !in v.playerState.value.completedWorkshopContractIds)
    val delivery = v.workshopDeliveryResult.value
    assertNotNull(delivery)
    assertFalse(delivery!!.evaluation.satisfied)
    assertTrue(delivery.evaluation.checks.any { !it.satisfied })
  }

  @Test
  fun deliver_records_new_high_score_and_flags_it() {
    seedState(readyStateFor("abso_01_office"))
    val v = vm()
    v.deliverActiveWorkshopContract()
    assertTrue(v.workshopDeliveryResult.value!!.isNewRecord)
    assertNotNull(v.playerState.value.bestWorkshopBuild)
  }

  @Test
  fun save_and_load_workshop_build_end_to_end_via_viewmodel() {
    seedState(readyStateFor("abso_01_office"))
    val v = vm()
    val saved = v.saveWorkshopBuild("slot_1", "Mi PC de oficina")
    assertTrue(saved)
    assertEquals("Mi PC de oficina", v.playerState.value.savedWorkshopBuilds["slot_1"]?.name)

    // Desmontar todo y cargar el slot: debe volver a la build guardada.
    v.installComponentToBuild(com.example.data.ComponentType.CPU, null)
    assertNull(v.getAssembledHardware(com.example.data.ComponentType.CPU))
    val loaded = v.loadWorkshopBuild("slot_1")
    assertTrue(loaded)
    assertNotNull(v.getAssembledHardware(com.example.data.ComponentType.CPU))
  }

  @Test
  fun save_workshop_build_rejected_when_current_build_invalid() {
    seedGold(0) // estado nuevo, sin armado -> boot inválido
    val v = vm()
    val saved = v.saveWorkshopBuild("slot_1", "Build rota")
    assertFalse(saved)
    assertTrue(v.playerState.value.savedWorkshopBuilds.isEmpty())
  }
}
