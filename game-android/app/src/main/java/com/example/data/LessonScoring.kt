package com.example.data

/**
 * Resultado de una pregunta individual dentro de la sesión de nivel.
 * Se acumula en el ViewModel y alimenta el resumen final.
 */
data class QuestionResult(
    val question: QuizQuestion,
    val selectedIndex: Int?,   // null = no respondió (timeout)
    val isCorrect: Boolean,
    val timedOut: Boolean
)

/** Resultado del cálculo de estrellas, con razones explicables al jugador. */
data class StarResult(
    val stars: Int,                 // 0..3
    val reasons: List<String>,      // por qué obtuvo esta puntuación
    val nextStarHint: String?       // qué necesita para la siguiente estrella (null si ya tiene 3)
)

/** Resumen completo de un nivel terminado — alimenta la pantalla de resumen. */
data class LessonSummary(
    val lessonId: String,
    val lessonTitle: String,
    val passed: Boolean,
    val stars: Int,
    val isNewBestStars: Boolean,
    val correctCount: Int,
    val totalQuestions: Int,
    val timeoutCount: Int,
    val totalTimeSec: Int,
    val goldEarned: Int,
    val xpEarned: Int,
    // Recompensa NETA de la lección (estrellas+combos+desafío+bonus diario, YA
    // reducida por RewardRules.LESSON_GOLD/XP_MULTIPLIER). goldEarned/xpEarned
    // arriba son el TOTAL acreditado (lección + hitos + módulo) — la resta entre
    // ambos es "premios externos" (hitos/módulo, que P4 NO reduce).
    val lessonNetGold: Int,
    val lessonNetXp: Int,
    val bonusGold: Int,             // combos + desafíos contrarreloj
    val dailyBonusApplied: Boolean,
    // Recompensas de progresión (ya NO hay drop rutinario por nivel):
    val moduleReward: HardwareItem?,          // premio por completar el módulo (null si no aplica)
    val moduleRewardName: String?,            // nombre del módulo completado
    val milestonesUnlocked: List<MilestoneAward>, // hitos alcanzados con este nivel
    val starReasons: List<String>,
    val nextStarHint: String?,
    val failedQuestions: List<QuestionResult> // incorrectas + timeouts, para consejos de Abso
)

/**
 * Consejos de Abso: convierte un error en microaprendizaje en voz del mentor,
 * NO en una corrección de examen. Reutiliza el tip a medida de la pregunta
 * (absoTip) o, si no existe, deriva uno de su explicación.
 */
object AbsoAdvisor {
    // Prefijos rotativos para dar variedad y tono de mentor técnico.
    private val prefixes = listOf(
        "Consejo de Abso:",
        "Pista de técnico:",
        "Ojo con esto:",
        "Abso te recuerda:"
    )

    /** Máximo de consejos mostrados para no crear una pared de texto. */
    const val MAX_TIPS = 3

    fun tipFor(result: QuestionResult, rotation: Int): String {
        val q = result.question
        val body = q.absoTip.ifBlank { q.explanation }
        val prefix = prefixes[rotation % prefixes.size]
        return "$prefix $body"
    }
}

/**
 * Sistema de estrellas 0-3. Reglas FIJAS y explicables (nunca arbitrarias):
 *
 *   0★  menos de 3 correctas de 5  -> nivel fallado, debe repetir
 *   1★  3 correctas               -> aprobado con lo justo
 *   2★  4 correctas               -> buen rendimiento
 *   3★  5/5 correctas SIN timeouts y en <= FAST_TIME_SEC en total
 *
 * Degradaciones del 3★ (con 5/5): un timeout o exceso de tiempo lo bajan a 2★.
 * Cada regla genera su "razón" en texto para mostrarla al jugador.
 */
object StarScoring {

    const val FAST_TIME_SEC = 100   // 5 preguntas * 20s promedio = ritmo "excelente"

    fun calculate(correct: Int, total: Int, timeouts: Int, totalTimeSec: Int): StarResult {
        val errors = total - correct
        val reasons = mutableListOf<String>()
        var hint: String? = null

        val stars: Int = when {
            correct < 3 -> {
                reasons += "Acertaste $correct/$total: necesitas al menos 3 para aprobar."
                hint = "Repasa las explicaciones del final y reintenta: con 3 correctas apruebas."
                0
            }
            correct == 3 -> {
                reasons += "Aprobaste con lo justo ($correct/$total)."
                if (timeouts > 0) reasons += plural(timeouts, "timeout") + " redujeron tu margen."
                hint = "Consigue 4 correctas para la 2ª estrella."
                1
            }
            correct == 4 -> {
                reasons += "Buen rendimiento: $correct/$total correctas."
                if (timeouts > 0) reasons += "Tuviste " + plural(timeouts, "timeout") + "."
                hint = "Responde las 5 sin errores para pelear la 3ª estrella."
                2
            }
            else -> { // 5/5 — candidata a 3★, se degrada con timeouts o lentitud
                when {
                    timeouts > 0 -> {
                        reasons += "¡$correct/$total perfectas! Pero " + plural(timeouts, "timeout") + " te costaron la estrella máxima."
                        hint = "Responde todas dentro del tiempo para las 3 estrellas."
                        2
                    }
                    totalTimeSec > FAST_TIME_SEC -> {
                        reasons += "¡$correct/$total perfectas! Te faltó velocidad para conseguir 3 (${totalTimeSec}s > ${FAST_TIME_SEC}s)."
                        hint = "Termina el nivel en menos de ${FAST_TIME_SEC}s para las 3 estrellas."
                        2
                    }
                    else -> {
                        reasons += "Perfecto: $correct/$total sin errores, sin timeouts y a gran ritmo (${totalTimeSec}s)."
                        3
                    }
                }
            }
        }

        if (errors > 0 && correct >= 3) {
            reasons += plural(errors, "error", "errores") + " te " + (if (errors == 1) "restó" else "restaron") + " puntuación."
        }

        return StarResult(stars = stars, reasons = reasons, nextStarHint = hint)
    }

    private fun plural(n: Int, singular: String, pluralForm: String = singular + "s") =
        if (n == 1) "1 $singular" else "$n $pluralForm"
}

/**
 * Reglas de recompensa del juego. Tres fuentes de hardware, cada una con su gating:
 *
 *   - Nivel normal (lección aprobada): SOLO oro/XP/estrellas. Nunca entrega hardware
 *     (ver GameViewModel.finishLesson).
 *   - Cofres (compra con `CHEST_PRICE`, fuente única de precio en todo el proyecto):
 *     sorteo ponderado por rareza según [chestTierWeights] + `HardwareItem.unlockLevel`,
 *     con fallback descendente de tier. Ver HardwareCatalog.pickRewardItem/openChest.
 *     Las rarezas bajas (COMMON, y desde nivel 1 también RARE) nunca desaparecen.
 *   - Hitos (MilestoneCatalog): premios curados por id fijo, no pasan por el sorteo.
 *   - Premio de módulo: mismo sorteo ponderado que cofres, pero temático (categoría
 *     del módulo) y excluye piezas trofeo (`droppable = false`). Ver ProgressionEngine.moduleReward.
 *
 * Nota histórica: versiones anteriores (< v1.5) tenían un drop rutinario por nivel
 * y un cofre con `items.random()` sin gating — ambos eliminados/corregidos.
 */
object RewardRules {
    const val FAIL_CONSOLATION_XP = 10
    const val REPLAY_FRACTION = 4          // replays pagan 1/4 del premio base

    /** Encargos de Abso repetidos (ya completados antes) pagan este % de oro/XP, floor. */
    const val REPEAT_CONTRACT_REWARD_MULTIPLIER = 0.70

    /**
     * PRECIO DEL COFRE — FUENTE DE VERDAD ÚNICA.
     * La UI lo muestra, el ViewModel valida con él y GameStateManager lo descuenta.
     * Contrato: nunca hardcodear este número en otra capa.
     * P4.1 (2026-08): 500 → 300. El ritmo a 500 exigía completar casi todo el
     * contenido para abrir pocos cofres, bloqueando el Taller/Encargos por falta
     * de componentes (detectado en pruebas manuales).
     */
    const val CHEST_PRICE = 300

    /**
     * Multiplicadores de economía P4 (lección aprobada). Se aplican AL FINAL,
     * después de estrellas, bonus diario, combos y desafío — nunca antes.
     * NO afectan: XP de consolación por fallo, premios de hitos/módulo,
     * Diagnóstico, Unir Conceptos, ni la primera recompensa de encargos.
     * P4.1 (2026-08): oro 0.50 → 0.65 (suavizado, mismo motivo que CHEST_PRICE).
     * XP se mantiene en 0.85 — sin evidencia de que también estuviera desbalanceada.
     */
    const val LESSON_GOLD_MULTIPLIER = 0.65
    const val LESSON_XP_MULTIPLIER = 0.85

    /** Precio de venta de duplicados, por rareza. Fuente única — no duplicar en UI. */
    fun sellPrice(tier: ComponentTier): Int = when (tier) {
        ComponentTier.COMMON -> 50
        ComponentTier.RARE -> 100
        ComponentTier.EPIC -> 200
        ComponentTier.LEGENDARY -> 350
    }

    fun goldMultiplier(stars: Int): Double = when (stars) {
        3 -> 1.5
        2 -> 1.25
        else -> 1.0
    }

    /** Mapa temático -> categoría de componente preferida para el premio de módulo. */
    fun preferredDropType(moduleNumber: Int): ComponentType? = when (moduleNumber) {
        1 -> ComponentType.CPU
        2 -> ComponentType.PSU
        3 -> ComponentType.GPU
        4 -> ComponentType.RAM
        5 -> ComponentType.STORAGE
        else -> null
    }

    /** Nivel en que cada tier deja de tener peso 0 y empieza a poder salir. */
    private val TIER_UNLOCK_BAND_START = mapOf(
        ComponentTier.EPIC to 11,
        ComponentTier.LEGENDARY to 31
    )

    /**
     * Pesos de rareza para el sorteo de cofres/módulos, por banda de nivel del
     * jugador. FUENTE ÚNICA DE VERDAD: ni la UI ni la lógica de selección deben
     * duplicar esta tabla. Contrato:
     *  - nivel < 1 se trata como nivel 1;
     *  - la suma de los pesos siempre da 100;
     *  - los tiers con peso 0 NO aparecen como key (así el llamador nunca los sortea).
     *
     * Banda        COMMON RARE EPIC LEGENDARY
     * 1–10           80    20    -      -
     * 11–30          60    32    8      -
     * 31–50          40    40    17     3
     * 51+            25    35    30     10
     */
    fun chestTierWeights(level: Int): Map<ComponentTier, Int> {
        val lvl = level.coerceAtLeast(1)
        return when {
            lvl <= 10 -> mapOf(ComponentTier.COMMON to 80, ComponentTier.RARE to 20)
            lvl <= 30 -> mapOf(ComponentTier.COMMON to 60, ComponentTier.RARE to 32, ComponentTier.EPIC to 8)
            lvl <= 50 -> mapOf(
                ComponentTier.COMMON to 40, ComponentTier.RARE to 40,
                ComponentTier.EPIC to 17, ComponentTier.LEGENDARY to 3
            )
            else -> mapOf(
                ComponentTier.COMMON to 25, ComponentTier.RARE to 35,
                ComponentTier.EPIC to 30, ComponentTier.LEGENDARY to 10
            )
        }
    }

    /**
     * Próximo tier aún no disponible para `level` y el nivel en que se desbloquea.
     * Null si en `level` ya están disponibles todas las rarezas. Usado por la UI de
     * tienda para comunicar el gating real sin duplicar la tabla de pesos.
     */
    fun nextLockedTier(level: Int): Pair<ComponentTier, Int>? {
        val available = chestTierWeights(level).keys
        return TIER_UNLOCK_BAND_START.entries
            .filter { it.key !in available }
            .minByOrNull { it.value }
            ?.toPair()
    }
}
