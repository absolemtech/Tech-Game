package com.example.data

/** Premio de encargo: solo oro/XP — sin hardware (spec P3, no altera economía de cofres). */
data class WorkshopReward(val gold: Int, val xp: Int)

/**
 * Requisitos técnicos de un encargo. Cada campo nulo = ese check se omite. El
 * presupuesto (`maxTotalValue`) es la suma de `HardwareItem.price` de TODAS las
 * piezas instaladas — NO monedas gastadas. `minScore` es obligatorio siempre.
 */
data class WorkshopRequirements(
    val requireNoGpu: Boolean = false,
    val minGpuVramGb: Int? = null,
    val minRamGb: Int? = null,
    val minStorageSizeGb: Int? = null,
    val minStorageSpeedGhz: Double? = null,
    val minPsuPowerW: Int? = null,
    val maxConsumptionW: Int? = null,
    val maxWarnings: Int? = null,
    val minCpuTier: ComponentTier? = null,
    val maxTotalValue: Int? = null,
    val minScore: Int
)

data class WorkshopContract(
    val id: String,               // ID estable persistido — NO renombrar
    val level: Int,
    val title: String,
    val description: String,
    val prerequisiteId: String?,  // encargo anterior en la cadena, null = primero
    val requirements: WorkshopRequirements,
    val reward: WorkshopReward,
    // Build de referencia VERIFICABLE (usada por tests): tipo de componente -> id de catálogo.
    // No todos los tipos son obligatorios (GPU/COOLER pueden faltar según el encargo).
    val referenceBuildIds: Map<ComponentType, String>
)

// REPEAT_ACTIVE = completado antes Y vuelto a seleccionar como pedido activo
// (entrega de repetición en curso). Distinto de ACTIVE (nunca entregado) y de
// COMPLETED (completado pero sin pedido activo ahora mismo).
enum class WorkshopContractStatus { LOCKED, AVAILABLE, ACTIVE, COMPLETED, REPEAT_ACTIVE }

data class RequirementCheck(val label: String, val satisfied: Boolean)

data class WorkshopEvaluation(
    val satisfied: Boolean,
    val checks: List<RequirementCheck>,
    val compatibility: CompatibilityResult
)

enum class WorkshopRejectionReason { CONTRACT_NOT_FOUND, CONTRACT_LOCKED, REQUIREMENTS_NOT_MET, INVENTORY_MISMATCH, PERSISTENCE_FAILED }

/**
 * Resultado sellado de `GameStateManager.deliverWorkshopContract` (P4). Reemplaza
 * la acreditación parcial de `completeWorkshopContract`: la operación entera
 * (revalidación + consumo de piezas + pago + cierre de pedido) es atómica.
 * `Rejected` NUNCA muta estado — la build/inventario/oro quedan intactos.
 */
sealed class WorkshopDeliveryOutcome {
    data class Delivered(
        val state: PlayerState,
        val contract: WorkshopContract,
        val goldAwarded: Int,
        val xpAwarded: Int,
        val wasFirstDelivery: Boolean,
        val consumedComponentIds: Map<ComponentType, String>,
        val snapshot: BuildSnapshot,
        val isNewRecord: Boolean
    ) : WorkshopDeliveryOutcome()

    data class Rejected(
        val reason: WorkshopRejectionReason,
        val evaluation: WorkshopEvaluation?
    ) : WorkshopDeliveryOutcome()
}

/**
 * Fuente única de los 9 encargos de Abso. Cadena lineal: cada encargo requiere
 * haber completado el anterior (`prerequisiteId`) además del nivel de cuenta.
 */
object WorkshopContractCatalog {
    val contracts: List<WorkshopContract> = listOf(
        WorkshopContract(
            id = "abso_01_office",
            level = 1,
            title = "Oficina esencial",
            description = "Una PC simple y funcional para tareas de oficina, sin gráfica dedicada.",
            prerequisiteId = null,
            requirements = WorkshopRequirements(requireNoGpu = true, maxTotalValue = 200, minScore = 800),
            reward = WorkshopReward(gold = 20, xp = 25),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_intel_i3",
                ComponentType.MOTHERBOARD to "mobo_h610",
                ComponentType.RAM to "ram_corsair_8",
                ComponentType.PSU to "psu_generic",
                ComponentType.STORAGE to "storage_hdd",
                ComponentType.COOLER to "cooler_stock_intel"
            )
        ),
        WorkshopContract(
            id = "abso_02_home",
            level = 5,
            title = "PC familiar ágil",
            description = "Un equipo hogareño rápido para el día a día de toda la familia.",
            prerequisiteId = "abso_01_office",
            requirements = WorkshopRequirements(
                minStorageSpeedGhz = 0.5, minRamGb = 8, maxTotalValue = 250, minScore = 1600
            ),
            reward = WorkshopReward(gold = 25, xp = 30),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_intel_i3",
                ComponentType.MOTHERBOARD to "mobo_h610",
                ComponentType.RAM to "ram_corsair_8",
                ComponentType.PSU to "psu_generic",
                ComponentType.STORAGE to "storage_ssd",
                ComponentType.COOLER to "cooler_stock_intel"
            )
        ),
        WorkshopContract(
            id = "abso_03_esports",
            level = 5,
            title = "Arena eSports",
            description = "Una PC competitiva lista para esports a 1080p.",
            prerequisiteId = "abso_02_home",
            requirements = WorkshopRequirements(minGpuVramGb = 4, maxTotalValue = 330, minScore = 2500),
            reward = WorkshopReward(gold = 30, xp = 35),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_intel_i3",
                ComponentType.MOTHERBOARD to "mobo_h610",
                ComponentType.RAM to "ram_corsair_8",
                ComponentType.PSU to "psu_evga_600",
                ComponentType.STORAGE to "storage_ssd",
                ComponentType.COOLER to "cooler_stock_intel",
                ComponentType.GPU to "gpu_gtx_1650"
            )
        ),
        WorkshopContract(
            id = "abso_04_multitask",
            level = 6,
            title = "Estación multitarea",
            description = "Una PC pareja para exprimir múltiples tareas pesadas a la vez.",
            prerequisiteId = "abso_03_esports",
            requirements = WorkshopRequirements(
                minCpuTier = ComponentTier.RARE, minRamGb = 16, minStorageSpeedGhz = 0.5,
                maxTotalValue = 430, minScore = 3200
            ),
            reward = WorkshopReward(gold = 35, xp = 40),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_amd_r5",
                ComponentType.MOTHERBOARD to "mobo_b550",
                ComponentType.RAM to "ram_fury_16",
                ComponentType.PSU to "psu_evga_600",
                ComponentType.STORAGE to "storage_ssd",
                ComponentType.COOLER to "cooler_hyper212"
            )
        ),
        WorkshopContract(
            id = "abso_05_gaming1080",
            level = 10,
            title = "Gaming 1080p",
            description = "Una PC gamer sólida para jugar cómodamente en 1080p.",
            prerequisiteId = "abso_04_multitask",
            requirements = WorkshopRequirements(
                minGpuVramGb = 8, minPsuPowerW = 600, maxTotalValue = 650, minScore = 6500
            ),
            reward = WorkshopReward(gold = 40, xp = 45),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_amd_r5",
                ComponentType.MOTHERBOARD to "mobo_b550",
                ComponentType.RAM to "ram_fury_16",
                ComponentType.PSU to "psu_evga_600",
                ComponentType.STORAGE to "storage_ssd",
                ComponentType.COOLER to "cooler_hyper212",
                ComponentType.GPU to "gpu_rx_6600"
            )
        ),
        WorkshopContract(
            id = "abso_06_efficient",
            level = 15,
            title = "Potencia eficiente",
            description = "Alto rendimiento sin disparar el consumo eléctrico ni las advertencias.",
            prerequisiteId = "abso_05_gaming1080",
            requirements = WorkshopRequirements(
                minStorageSizeGb = 1000, maxConsumptionW = 300, maxWarnings = 0,
                maxTotalValue = 650, minScore = 7500
            ),
            reward = WorkshopReward(gold = 45, xp = 50),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_amd_r5",
                ComponentType.MOTHERBOARD to "mobo_b550",
                ComponentType.RAM to "ram_fury_16",
                ComponentType.PSU to "psu_evga_600",
                ComponentType.STORAGE to "storage_nvme",
                ComponentType.COOLER to "cooler_hyper212",
                ComponentType.GPU to "gpu_rx_6600"
            )
        ),
        WorkshopContract(
            id = "abso_07_creator",
            level = 15,
            title = "Creación profesional",
            description = "Una estación potente para edición y creación de contenido pesado.",
            prerequisiteId = "abso_06_efficient",
            requirements = WorkshopRequirements(
                minCpuTier = ComponentTier.EPIC, minRamGb = 32, minStorageSizeGb = 1000,
                minPsuPowerW = 850, minScore = 20000
            ),
            reward = WorkshopReward(gold = 50, xp = 60),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_amd_r9",
                ComponentType.MOTHERBOARD to "mobo_x670",
                ComponentType.RAM to "ram_trident_32",
                ComponentType.PSU to "psu_corsair_850",
                ComponentType.STORAGE to "storage_nvme",
                ComponentType.COOLER to "cooler_hyper212",
                ComponentType.GPU to "gpu_rtx_4090"
            )
        ),
        WorkshopContract(
            id = "abso_08_optimizer",
            level = 20,
            title = "Optimización extrema",
            description = "Máximo puntaje posible dentro de un presupuesto y consumo controlados.",
            prerequisiteId = "abso_07_creator",
            requirements = WorkshopRequirements(
                minScore = 20000, maxConsumptionW = 410, maxWarnings = 0, maxTotalValue = 1300
            ),
            reward = WorkshopReward(gold = 60, xp = 70),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_intel_i7",
                ComponentType.MOTHERBOARD to "mobo_z790",
                ComponentType.RAM to "ram_trident_32",
                ComponentType.PSU to "psu_evga_600",
                ComponentType.STORAGE to "storage_nvme",
                ComponentType.COOLER to "cooler_hyper212",
                ComponentType.GPU to "gpu_rtx_4070"
            )
        ),
        WorkshopContract(
            id = "abso_09_master",
            level = 35,
            title = "Obra maestra de Abso",
            description = "El build definitivo: sin compromisos, sin advertencias, puntaje máximo.",
            prerequisiteId = "abso_08_optimizer",
            requirements = WorkshopRequirements(
                minRamGb = 32, minGpuVramGb = 24, minStorageSizeGb = 1000, minPsuPowerW = 1200,
                maxWarnings = 0, minScore = 35000
            ),
            reward = WorkshopReward(gold = 80, xp = 100),
            referenceBuildIds = mapOf(
                ComponentType.CPU to "cpu_amd_r7_x3d",
                ComponentType.MOTHERBOARD to "mobo_x670",
                ComponentType.RAM to "ram_trident_32",
                ComponentType.PSU to "psu_thor_1200",
                ComponentType.STORAGE to "storage_nvme",
                ComponentType.COOLER to "cooler_aio_360",
                ComponentType.GPU to "gpu_rtx_4090"
            )
        )
    )

    fun findById(id: String): WorkshopContract? = contracts.find { it.id == id }
}

/**
 * Lógica pura del Taller con Propósito (P3). Sin dependencias Android, sin
 * efectos secundarios: SOLO lee `PlayerState`/`HardwareItem`/`CompatibilityResult`
 * y devuelve datos. Conceder premios y mutar estado vive en `GameStateManager`.
 */
object WorkshopContractEngine {

    /** Suma de `price` de todas las piezas instaladas (no oro gastado). */
    fun totalValue(components: Map<ComponentType, HardwareItem?>): Int =
        components.values.filterNotNull().sumOf { it.price }

    /** Nivel de cuenta + prerrequisito cumplido (cadena lineal). */
    fun isUnlocked(contract: WorkshopContract, state: PlayerState): Boolean {
        if (state.level < contract.level) return false
        val prerequisite = contract.prerequisiteId ?: return true
        return prerequisite in state.completedWorkshopContractIds
    }

    fun status(contract: WorkshopContract, state: PlayerState): WorkshopContractStatus = when {
        contract.id == state.activeWorkshopContractId && contract.id in state.completedWorkshopContractIds ->
            WorkshopContractStatus.REPEAT_ACTIVE
        contract.id in state.completedWorkshopContractIds -> WorkshopContractStatus.COMPLETED
        !isUnlocked(contract, state) -> WorkshopContractStatus.LOCKED
        contract.id == state.activeWorkshopContractId -> WorkshopContractStatus.ACTIVE
        else -> WorkshopContractStatus.AVAILABLE
    }

    /**
     * Evalúa `components` contra `contract`, usando el `compatibility` YA
     * calculado por `CompatibilityEngine.checkBuild` (nunca se recalcula acá).
     * Errores de POST siempre aparecen primero como el check "Arranque válido".
     */
    fun evaluate(
        contract: WorkshopContract,
        components: Map<ComponentType, HardwareItem?>,
        compatibility: CompatibilityResult
    ): WorkshopEvaluation {
        val req = contract.requirements
        val checks = mutableListOf<RequirementCheck>()
        checks += RequirementCheck("Arranque válido (POST)", compatibility.isValid)

        if (req.requireNoGpu) {
            checks += RequirementCheck("Sin tarjeta gráfica dedicada", components[ComponentType.GPU] == null)
        }
        req.minGpuVramGb?.let { min ->
            checks += RequirementCheck("GPU con ≥${min}GB VRAM", (components[ComponentType.GPU]?.vramGb ?: 0) >= min)
        }
        req.minRamGb?.let { min ->
            checks += RequirementCheck("RAM ≥${min}GB", (components[ComponentType.RAM]?.sizeGb ?: 0) >= min)
        }
        req.minStorageSizeGb?.let { min ->
            checks += RequirementCheck("Almacenamiento ≥${min}GB", (components[ComponentType.STORAGE]?.sizeGb ?: 0) >= min)
        }
        req.minStorageSpeedGhz?.let { min ->
            checks += RequirementCheck(
                "Almacenamiento ≥${min}GB/s",
                (components[ComponentType.STORAGE]?.speedGh ?: 0.0) >= min
            )
        }
        req.minPsuPowerW?.let { min ->
            checks += RequirementCheck("Fuente ≥${min}W", (components[ComponentType.PSU]?.psuPower ?: 0) >= min)
        }
        req.minCpuTier?.let { min ->
            checks += RequirementCheck(
                "CPU ${min.name}+",
                (components[ComponentType.CPU]?.tier?.ordinal ?: -1) >= min.ordinal
            )
        }
        req.maxConsumptionW?.let { max ->
            checks += RequirementCheck("Consumo ≤${max}W", compatibility.calculatedPowerNeeded <= max)
        }
        req.maxWarnings?.let { max ->
            checks += RequirementCheck("Máximo $max advertencias", compatibility.warnings.size <= max)
        }
        req.maxTotalValue?.let { max ->
            checks += RequirementCheck("Presupuesto ≤$max", totalValue(components) <= max)
        }
        checks += RequirementCheck("Puntaje ≥${req.minScore}", compatibility.performanceScore >= req.minScore)

        val satisfied = compatibility.isValid && checks.all { it.satisfied }
        return WorkshopEvaluation(satisfied, checks, compatibility)
    }
}
