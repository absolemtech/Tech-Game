package com.example.data

enum class MatchDifficulty { EASY, MEDIUM, HARD }

/**
 * Par concepto-definición del minijuego "Unir Conceptos".
 * La dificultad escala por: obviedad de la pista (EASY directa, HARD específica),
 * cercanía entre conceptos y especificidad técnica.
 */
data class MatchPair(
    val id: String,
    val concept: String,
    val definition: String,
    val difficulty: MatchDifficulty
)

/**
 * Banco de pares del matcher. Fuente de verdad única y ampliable.
 * EASY: componentes y periféricos cotidianos con pistas directas.
 * MEDIUM: periféricos y accesorios con descripciones menos obvias.
 * HARD: términos específicos y funciones secundarias.
 */
object MatcherContent {

    val pairs = listOf(
        // ---- EASY: núcleo y periféricos cotidianos, pista directa ----
        MatchPair("cpu", "CPU 🧠", "El cerebro: ejecuta las instrucciones de los programas.", MatchDifficulty.EASY),
        MatchPair("gpu", "GPU 🎮", "Dibuja los gráficos que ves en el monitor.", MatchDifficulty.EASY),
        MatchPair("ram", "RAM ⚡", "Memoria rápida y temporal de lo que usas ahora.", MatchDifficulty.EASY),
        MatchPair("psu", "Fuente (PSU) 🔌", "Convierte la corriente del enchufe para tus piezas.", MatchDifficulty.EASY),
        MatchPair("keyboard", "Teclado ⌨️", "Sirve para escribir y dar comandos.", MatchDifficulty.EASY),
        MatchPair("mouse", "Mouse 🖱️", "Mueve el puntero y hace clic en pantalla.", MatchDifficulty.EASY),
        MatchPair("monitor", "Monitor 🖥️", "La pantalla donde ves todo.", MatchDifficulty.EASY),
        MatchPair("headset", "Auriculares 🎧", "Te dejan escuchar el audio en privado.", MatchDifficulty.EASY),
        MatchPair("case", "Gabinete 🗄️", "La caja que aloja y protege los componentes.", MatchDifficulty.EASY),
        MatchPair("storage", "Almacenamiento 💾", "Guarda tus archivos aunque apagues la PC.", MatchDifficulty.EASY),

        // ---- MEDIUM: periféricos y accesorios, descripción menos obvia ----
        MatchPair("mic", "Micrófono 🎙️", "Capta tu voz para llamadas y grabaciones.", MatchDifficulty.MEDIUM),
        MatchPair("webcam", "Webcam 📷", "Envía tu imagen en videollamadas y streams.", MatchDifficulty.MEDIUM),
        MatchPair("thermalpaste", "Pasta térmica 🧴", "Mejora el paso de calor entre CPU y disipador.", MatchDifficulty.MEDIUM),
        MatchPair("cooler", "Disipador ❄️", "Mantiene fresca la CPU para que no se frene.", MatchDifficulty.MEDIUM),
        MatchPair("motherboard", "Placa madre 🗺️", "Conecta e intercomunica todas las piezas.", MatchDifficulty.MEDIUM),
        MatchPair("ssd", "SSD 🚀", "Almacenamiento sin partes móviles, muy veloz.", MatchDifficulty.MEDIUM),
        MatchPair("streamdeck", "Stream Deck 🎛️", "Botonera para lanzar acciones al transmitir.", MatchDifficulty.MEDIUM),
        MatchPair("ups", "UPS 🔋", "Batería que evita apagones bruscos por cortes.", MatchDifficulty.MEDIUM),

        // ---- HARD: términos específicos y funciones secundarias ----
        MatchPair("vram", "VRAM 📊", "Memoria dedicada donde la GPU guarda texturas.", MatchDifficulty.HARD),
        MatchPair("socket", "Socket 🎯", "Zócalo exacto donde encaja el procesador.", MatchDifficulty.HARD),
        MatchPair("nvme", "M.2 NVMe 🔩", "SSD que va directo a la placa por carriles PCIe.", MatchDifficulty.HARD),
        MatchPair("vrm", "VRM ⚙️", "Regula el voltaje que llega limpio a la CPU.", MatchDifficulty.HARD),
        MatchPair("refresh", "Tasa de refresco 🔄", "Cuántas imágenes por segundo muestra el monitor.", MatchDifficulty.HARD),
        MatchPair("dpi", "DPI 🎯", "Sensibilidad de movimiento del mouse.", MatchDifficulty.HARD),
        MatchPair("tdp", "TDP 🌡️", "Calor en watts que debe disipar la refrigeración.", MatchDifficulty.HARD)
    )

    const val PAIRS_PER_ROUND = 4

    /**
     * Mezcla de dificultad según la ronda de la sesión (0-indexed): las primeras
     * rondas son fáciles y van sumando dificultad. No dependemos solo del tiempo.
     */
    fun difficultiesForRound(round: Int): List<MatchDifficulty> = when {
        round <= 0 -> List(PAIRS_PER_ROUND) { MatchDifficulty.EASY }
        round == 1 -> listOf(MatchDifficulty.EASY, MatchDifficulty.EASY, MatchDifficulty.MEDIUM, MatchDifficulty.MEDIUM)
        round == 2 -> listOf(MatchDifficulty.EASY, MatchDifficulty.MEDIUM, MatchDifficulty.MEDIUM, MatchDifficulty.HARD)
        else -> listOf(MatchDifficulty.MEDIUM, MatchDifficulty.MEDIUM, MatchDifficulty.HARD, MatchDifficulty.HARD)
    }

    /** Segundos por ronda: menos tiempo a mayor ronda (presión creciente). */
    fun secondsForRound(round: Int): Int = when {
        round <= 0 -> 40
        round == 1 -> 35
        round == 2 -> 30
        else -> 25
    }

    /**
     * Selecciona PAIRS_PER_ROUND pares según la dificultad de la ronda, evitando
     * los recientemente usados (anti-repetición). Si un cupo de dificultad se
     * agota tras excluir recientes, cae a otras dificultades antes que repetir.
     */
    fun pickRound(round: Int, recentlyUsedIds: Set<String>): List<MatchPair> {
        val wanted = difficultiesForRound(round)
        val chosen = mutableListOf<MatchPair>()
        val used = recentlyUsedIds.toMutableSet()

        fun takeOne(diffOrder: List<MatchDifficulty>): MatchPair? {
            for (d in diffOrder) {
                val candidate = pairs.filter { it.difficulty == d && it.id !in used && it !in chosen }
                if (candidate.isNotEmpty()) return candidate.random()
            }
            // Todo reciente: permitir repetir pero nunca el mismo par ya elegido en esta ronda
            return pairs.filter { it !in chosen }.randomOrNull()
        }

        wanted.forEach { d ->
            // Orden de preferencia: dificultad pedida, luego adyacentes
            val order = when (d) {
                MatchDifficulty.EASY -> listOf(MatchDifficulty.EASY, MatchDifficulty.MEDIUM, MatchDifficulty.HARD)
                MatchDifficulty.MEDIUM -> listOf(MatchDifficulty.MEDIUM, MatchDifficulty.EASY, MatchDifficulty.HARD)
                MatchDifficulty.HARD -> listOf(MatchDifficulty.HARD, MatchDifficulty.MEDIUM, MatchDifficulty.EASY)
            }
            takeOne(order)?.let { chosen.add(it); used.add(it.id) }
        }
        return chosen
    }
}
