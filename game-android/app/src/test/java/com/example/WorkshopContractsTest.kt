package com.example

import com.example.data.CompatibilityEngine
import com.example.data.ComponentTier
import com.example.data.ComponentType
import com.example.data.HardwareCatalog
import com.example.data.HardwareItem
import com.example.data.PlayerState
import com.example.data.WorkshopContract
import com.example.data.WorkshopContractCatalog
import com.example.data.WorkshopContractEngine
import com.example.data.WorkshopContractStatus
import org.junit.Assert.*
import org.junit.Test

/**
 * P3: catálogo de 9 encargos de Abso + motor puro de evaluación. Cada encargo
 * trae una build de referencia REAL (ids de catálogo) — este test la arma con
 * el catálogo real y verifica que efectivamente cumple su propio contrato,
 * usando el mismo CompatibilityEngine que usa el juego (no un mock paralelo).
 */
class WorkshopContractsTest {

  private fun resolveComponents(contract: WorkshopContract): Map<ComponentType, HardwareItem?> =
    ComponentType.entries.associateWith { type ->
      contract.referenceBuildIds[type]?.let { id ->
        HardwareCatalog.getItem(id).also { assertNotNull("${contract.id}: id inexistente $id", it) }
      }
    }

  private fun checkBuild(components: Map<ComponentType, HardwareItem?>) = CompatibilityEngine.checkBuild(
    cpu = components[ComponentType.CPU], mobo = components[ComponentType.MOTHERBOARD],
    ram = components[ComponentType.RAM], gpu = components[ComponentType.GPU],
    storage = components[ComponentType.STORAGE], psu = components[ComponentType.PSU],
    cooler = components[ComponentType.COOLER]
  )

  // ============ Catálogo: integridad ============

  @Test
  fun catalog_has_9_unique_ids() {
    assertEquals(9, WorkshopContractCatalog.contracts.size)
    val ids = WorkshopContractCatalog.contracts.map { it.id }
    assertEquals(ids.size, ids.toSet().size)
  }

  @Test
  fun prerequisite_chain_has_no_cycles_and_is_linear() {
    val byId = WorkshopContractCatalog.contracts.associateBy { it.id }
    // Cada prerrequisito debe existir en el catálogo.
    WorkshopContractCatalog.contracts.forEach { c ->
      c.prerequisiteId?.let { assertTrue("${c.id}: prerrequisito inexistente $it", it in byId) }
    }
    // Recorrer la cadena desde cada contrato nunca debe visitar un id dos veces (sin ciclos).
    WorkshopContractCatalog.contracts.forEach { start ->
      val visited = mutableSetOf<String>()
      var current: String? = start.id
      while (current != null) {
        assertTrue("Ciclo detectado en la cadena de prerrequisitos desde ${start.id}", visited.add(current))
        current = byId[current]?.prerequisiteId
      }
    }
    // Exactamente un contrato sin prerrequisito (el primero de la cadena).
    assertEquals(1, WorkshopContractCatalog.contracts.count { it.prerequisiteId == null })
  }

  @Test
  fun ids_are_the_expected_stable_names() {
    val expected = listOf(
      "abso_01_office", "abso_02_home", "abso_03_esports", "abso_04_multitask",
      "abso_05_gaming1080", "abso_06_efficient", "abso_07_creator", "abso_08_optimizer",
      "abso_09_master"
    )
    assertEquals(expected, WorkshopContractCatalog.contracts.map { it.id })
  }

  // ============ Cada encargo tiene una build de referencia REAL que lo cumple ============

  @Test
  fun every_contract_has_a_verified_reference_build() {
    WorkshopContractCatalog.contracts.forEach { contract ->
      val components = resolveComponents(contract)
      val compatibility = checkBuild(components)
      val evaluation = WorkshopContractEngine.evaluate(contract, components, compatibility)
      assertTrue(
        "${contract.id} NO satisface su propia build de referencia. " +
          "Checks: ${evaluation.checks.filter { !it.satisfied }}. Errores POST: ${compatibility.errors}",
        evaluation.satisfied
      )
    }
  }

  @Test
  fun reference_builds_boot_validly() {
    WorkshopContractCatalog.contracts.forEach { contract ->
      val result = checkBuild(resolveComponents(contract))
      assertTrue("${contract.id}: build de referencia no arranca: ${result.errors}", result.isValid)
    }
  }

  // ============ Requisitos individuales (evaluate) ============

  @Test
  fun budget_requirement_rejects_over_budget_build() {
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val components = resolveComponents(contract).toMutableMap()
    // Reemplazar el PSU barato por uno carísimo para violar el presupuesto ≤200.
    components[ComponentType.PSU] = HardwareCatalog.getItem("psu_thor_1200")
    val compatibility = checkBuild(components)
    val evaluation = WorkshopContractEngine.evaluate(contract, components, compatibility)
    assertFalse(evaluation.satisfied)
    assertTrue(evaluation.checks.any { it.label.contains("Presupuesto") && !it.satisfied })
  }

  @Test
  fun no_gpu_requirement_rejects_build_with_gpu() {
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val components = resolveComponents(contract).toMutableMap()
    components[ComponentType.GPU] = HardwareCatalog.getItem("gpu_gtx_1650")
    val compatibility = checkBuild(components)
    val evaluation = WorkshopContractEngine.evaluate(contract, components, compatibility)
    assertFalse(evaluation.satisfied)
    assertTrue(evaluation.checks.any { it.label.contains("Sin tarjeta") && !it.satisfied })
  }

  @Test
  fun score_requirement_rejects_low_tier_build() {
    val contract = WorkshopContractCatalog.findById("abso_05_gaming1080")!!
    val components = resolveComponents(contract).toMutableMap()
    components[ComponentType.GPU] = HardwareCatalog.getItem("gpu_gtx_1650") // baja el score y la VRAM
    val compatibility = checkBuild(components)
    val evaluation = WorkshopContractEngine.evaluate(contract, components, compatibility)
    assertFalse(evaluation.satisfied)
  }

  @Test
  fun ram_gpu_storage_psu_tier_checks_reject_when_insufficient() {
    val contract = WorkshopContractCatalog.findById("abso_04_multitask")!! // CPU RARE+, RAM>=16
    val components = resolveComponents(contract).toMutableMap()
    components[ComponentType.CPU] = HardwareCatalog.getItem("cpu_amd_r3") // COMMON, no cumple RARE+
    val compatibility = checkBuild(components)
    val evaluation = WorkshopContractEngine.evaluate(contract, components, compatibility)
    assertFalse(evaluation.satisfied)
    assertTrue(evaluation.checks.any { it.label.contains("CPU") && !it.satisfied })
  }

  @Test
  fun consumption_and_warnings_requirements_reject_when_exceeded() {
    val contract = WorkshopContractCatalog.findById("abso_06_efficient")!! // consumo<=300, 0 warnings
    val components = resolveComponents(contract).toMutableMap()
    components[ComponentType.COOLER] = null // sin cooler -> warning garantizado
    val compatibility = checkBuild(components)
    val evaluation = WorkshopContractEngine.evaluate(contract, components, compatibility)
    assertFalse(evaluation.satisfied)
    assertTrue(evaluation.checks.any { it.label.contains("advertencias") && !it.satisfied })
  }

  @Test
  fun invalid_boot_fails_regardless_of_other_requirements() {
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val components = resolveComponents(contract).toMutableMap()
    components[ComponentType.MOTHERBOARD] = HardwareCatalog.getItem("mobo_x670") // socket AM5, rompe el POST
    val compatibility = checkBuild(components)
    val evaluation = WorkshopContractEngine.evaluate(contract, components, compatibility)
    assertFalse("POST inválido nunca puede satisfacer un encargo", evaluation.satisfied)
    assertFalse(compatibility.isValid)
    assertFalse(evaluation.checks.first().satisfied) // "Arranque válido" es siempre el primer check
  }

  // ============ Bloqueo por nivel y prerrequisito ============

  @Test
  fun contract_locked_below_required_level() {
    val contract = WorkshopContractCatalog.findById("abso_05_gaming1080")!! // level 10
    val state = PlayerState(xp = 0) // nivel 1
    assertFalse(WorkshopContractEngine.isUnlocked(contract, state))
    assertEquals(WorkshopContractStatus.LOCKED, WorkshopContractEngine.status(contract, state))
  }

  @Test
  fun contract_locked_without_prerequisite_even_at_high_level() {
    val contract = WorkshopContractCatalog.findById("abso_03_esports")!! // requiere abso_02_home
    val state = PlayerState(xp = 5000) // nivel altísimo, pero sin prerrequisito completado
    assertFalse(WorkshopContractEngine.isUnlocked(contract, state))
  }

  @Test
  fun contract_unlocked_when_level_and_prerequisite_met() {
    val contract = WorkshopContractCatalog.findById("abso_03_esports")!!
    val state = PlayerState(xp = 500, completedWorkshopContractIds = setOf("abso_01_office", "abso_02_home"))
    assertTrue(WorkshopContractEngine.isUnlocked(contract, state))
    assertEquals(WorkshopContractStatus.AVAILABLE, WorkshopContractEngine.status(contract, state))
  }

  @Test
  fun first_contract_has_no_prerequisite() {
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    assertNull(contract.prerequisiteId)
    assertTrue(WorkshopContractEngine.isUnlocked(contract, PlayerState()))
  }

  @Test
  fun status_reflects_completed_and_active() {
    val contract = WorkshopContractCatalog.findById("abso_01_office")!!
    val completed = PlayerState(completedWorkshopContractIds = setOf(contract.id))
    assertEquals(WorkshopContractStatus.COMPLETED, WorkshopContractEngine.status(contract, completed))

    val active = PlayerState(activeWorkshopContractId = contract.id)
    assertEquals(WorkshopContractStatus.ACTIVE, WorkshopContractEngine.status(contract, active))
  }

  // ============ totalValue ============

  @Test
  fun total_value_sums_price_of_installed_pieces_only() {
    val components = mapOf<ComponentType, HardwareItem?>(
      ComponentType.CPU to HardwareCatalog.getItem("cpu_intel_i3"), // 60
      ComponentType.RAM to HardwareCatalog.getItem("ram_corsair_8"), // 25
      ComponentType.GPU to null
    )
    assertEquals(85, WorkshopContractEngine.totalValue(components))
  }
}
