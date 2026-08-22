package com.example.data

import kotlin.random.Random

/**
 * Descriptor de recompensa reutilizable (hitos y módulos).
 * componentId opcional: si está, se entrega esa pieza concreta del catálogo.
 */
data class RewardDescriptor(
    val gold: Int = 0,
    val xp: Int = 0,
    val componentId: String? = null
)

/** Tipos de condición de hito. Extensible sin duplicar lógica de entrega. */
enum class MilestoneCondition {
    LESSONS_COMPLETED,   // target = nº de lecciones completadas
    TOTAL_STARS,         // target = suma de estrellas (mejor récord por lección)
    ACCOUNT_LEVEL,       // target = nivel de cuenta alcanzado
    MODULES_COMPLETED,   // target = nº de módulos 100% completados
    WORKSHOP_CONTRACTS_COMPLETED // target = nº de encargos de Abso completados (P3)
}

data class Milestone(
    val id: String,               // ID estable persistido — NO renombrar
    val title: String,
    val description: String,
    val condition: MilestoneCondition,
    val target: Int,
    val reward: RewardDescriptor
)

/** Resultado de conceder un hito, para feedback en UI. */
data class MilestoneAward(
    val milestone: Milestone,
    val component: HardwareItem?  // resuelto desde reward.componentId (si aplica)
)

/**
 * Fuente de verdad de los hitos. Configurable: agregar hitos nuevos es añadir
 * entradas aquí, sin tocar el ViewModel ni las pantallas.
 *
 * Los premios de hardware apuntan a piezas COMMON/RARE de gama inicial — la
 * progresión temprana NUNCA entrega gama alta (eso llega por módulos avanzados
 * y niveles de cuenta altos).
 */
object MilestoneCatalog {
    val milestones = listOf(
        Milestone(
            id = "ms_first_lesson",
            title = "Primer paso",
            description = "Completa tu primera lección.",
            condition = MilestoneCondition.LESSONS_COMPLETED,
            target = 1,
            reward = RewardDescriptor(gold = 30, xp = 20)
        ),
        Milestone(
            id = "ms_five_lessons",
            title = "Aprendiz constante",
            description = "Completa 5 lecciones.",
            condition = MilestoneCondition.LESSONS_COMPLETED,
            target = 5,
            reward = RewardDescriptor(gold = 60, componentId = "ram_corsair_8")
        ),
        Milestone(
            id = "ms_ten_stars",
            title = "Coleccionista de estrellas",
            description = "Acumula 10 estrellas.",
            condition = MilestoneCondition.TOTAL_STARS,
            target = 10,
            reward = RewardDescriptor(gold = 80, componentId = "storage_ssd")
        ),
        Milestone(
            id = "ms_level_5",
            title = "Técnico en ascenso",
            description = "Alcanza el nivel 5 de cuenta.",
            condition = MilestoneCondition.ACCOUNT_LEVEL,
            target = 5,
            reward = RewardDescriptor(gold = 100, xp = 50)
        ),
        Milestone(
            id = "ms_two_modules",
            title = "Ensamblador versátil",
            description = "Completa 2 módulos temáticos.",
            condition = MilestoneCondition.MODULES_COMPLETED,
            target = 2,
            reward = RewardDescriptor(gold = 120, componentId = "cooler_hyper212")
        ),
        // === P3: Encargos de Abso ===
        Milestone(
            id = "ms_first_workshop_contract",
            title = "Primer encargo entregado",
            description = "Entrega tu primer encargo de Abso en el Taller.",
            condition = MilestoneCondition.WORKSHOP_CONTRACTS_COMPLETED,
            target = 1,
            reward = RewardDescriptor(gold = 25, xp = 20)
        ),
        Milestone(
            id = "ms_three_workshop_contracts",
            title = "Ensamblador de confianza",
            description = "Entrega 3 encargos de Abso.",
            condition = MilestoneCondition.WORKSHOP_CONTRACTS_COMPLETED,
            target = 3,
            reward = RewardDescriptor(gold = 50, xp = 40)
        ),
        Milestone(
            id = "ms_all_workshop_contracts",
            title = "Maestro del Taller",
            description = "Entrega los 9 encargos de Abso.",
            condition = MilestoneCondition.WORKSHOP_CONTRACTS_COMPLETED,
            target = 9,
            reward = RewardDescriptor(gold = 100, xp = 80)
        )
    )
}

object ProgressionEngine {

    /** Suma de estrellas (mejor récord por lección). */
    fun totalStars(state: PlayerState): Int = state.lessonStars.values.sum()

    /** Nº de módulos cuyo TODO su set de lecciones está completado. */
    fun modulesCompleted(state: PlayerState): Int =
        GameCurriculum.modules
            .groupBy { it.moduleNumber }
            .count { (_, lessons) -> lessons.all { state.completedLessonIds.contains(it.id) } }

    /**
     * Valor actual de progreso para una condición de hito, sin importar target.
     * Fuente única para la pantalla de Hitos (P2): la UI NUNCA debe recalcular
     * estas reglas por su cuenta, solo llamar acá y comparar contra `target`.
     */
    fun progressValue(state: PlayerState, condition: MilestoneCondition): Int = when (condition) {
        MilestoneCondition.LESSONS_COMPLETED -> state.completedLessonIds.size
        MilestoneCondition.TOTAL_STARS       -> totalStars(state)
        MilestoneCondition.ACCOUNT_LEVEL     -> state.level
        MilestoneCondition.MODULES_COMPLETED -> modulesCompleted(state)
        MilestoneCondition.WORKSHOP_CONTRACTS_COMPLETED -> state.completedWorkshopContractIds.size
    }

    private fun conditionMet(m: Milestone, state: PlayerState): Boolean =
        progressValue(state, m.condition) >= m.target

    /**
     * Hitos recién completados y aún no reclamados. Idempotente: filtra por
     * claimedMilestones, así reiniciar la app o reabrir pantallas nunca duplica.
     */
    fun newlyCompletedMilestones(state: PlayerState): List<Milestone> =
        MilestoneCatalog.milestones.filter { it.id !in state.claimedMilestones && conditionMet(it, state) }

    /**
     * ¿El módulo dado quedó 100% completado con esta lección? (para premio de módulo)
     */
    fun isModuleFullyCompleted(state: PlayerState, moduleNumber: Int): Boolean {
        val lessons = GameCurriculum.modules.filter { it.moduleNumber == moduleNumber }
        return lessons.isNotEmpty() && lessons.all { state.completedLessonIds.contains(it.id) }
    }

    /**
     * Premio temático por completar un módulo: usa el MISMO sorteo ponderado por
     * rareza que los cofres (RewardRules.chestTierWeights + unlockLevel), pero
     * restringido a la categoría del módulo y a piezas elegibles para módulo
     * (excluye trofeos con droppable = false). Nunca entrega gama alta antes de
     * lo que el nivel del jugador permite — mismo gating, sin política especial.
     */
    fun moduleReward(state: PlayerState, moduleNumber: Int, random: Random = Random.Default): HardwareItem? {
        val type = RewardRules.preferredDropType(moduleNumber) ?: return null
        return HardwareCatalog.pickRewardItem(
            level = state.level,
            eligible = HardwareCatalog::eligibleForModuleReward,
            preferredType = type,
            random = random
        )
    }
}
