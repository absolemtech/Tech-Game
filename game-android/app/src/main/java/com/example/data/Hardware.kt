package com.example.data

import kotlin.random.Random

enum class ComponentType {
    CPU,
    MOTHERBOARD,
    RAM,
    GPU,
    STORAGE,
    PSU,
    COOLER
}

enum class ComponentTier {
    COMMON,     // Gray/Blue
    RARE,       // Green
    EPIC,       // Purple
    LEGENDARY   // Gold/Neon Yellow
}

data class HardwareItem(
    val id: String,
    val name: String,
    val type: ComponentType,
    val tier: ComponentTier,
    val price: Int, // Gold cost / market value
    val description: String,
    // Progression metadata (drops & unlocks)
    val unlockLevel: Int = 1,      // min player level for this item to appear as ANY reward (chest/module/progression)
    // Semántica exacta (Etapa D — antes ambigua):
    //   droppable = true  -> elegible para cofre, módulo Y progresión (default).
    //   droppable = false -> NUNCA sale por recompensa de progresión ni de módulo
    //                        (ver HardwareCatalog.eligibleForModuleReward/eligibleForProgressionReward).
    //                        SÍ puede salir por cofre si cumple tier+unlockLevel+pesos
    //                        (ver HardwareCatalog.eligibleForChestReward, siempre true).
    //                        Uso: piezas "trofeo" que solo se consiguen jugando la gacha.
    val droppable: Boolean = true,
    val brand: String = "",        // Intel, AMD, Nvidia, Corsair... (display/filtering)
    // Compatibility attributes
    val socket: String = "",       // LGA1700, AM4, AM5, or empty
    val ramStandard: String = "",  // DDR4, DDR5, or empty
    val ramSlots: Int = 0,         // for Motherboards (e.g. 4)
    val pcieVersion: String = "",  // 3.0, 4.0, or empty
    val tdp: Int = 0,              // Power consumption (for CPU, GPU etc.)
    val psuPower: Int = 0,         // Power output (only for PSU)
    val maxTdpCooling: Int = 0,    // TDP capacity (coolers)
    val formFactor: String = "",   // ATX, Micro-ATX, Mini-ITX
    val vramGb: Int = 0,           // Only for GPU
    val speedGh: Double = 0.0,     // Clock speeds
    val sizeGb: Int = 0            // Disk space / RAM size
)

object HardwareCatalog {
    val items = listOf(
        // === CPUs ===
        // Progresión de gamas: i3/R3 (COMMON) -> i5/R5 (RARE) -> i7/R7 (EPIC) -> R9/X3D (LEGENDARY)
        HardwareItem(
            id = "cpu_amd_r3",
            name = "AMD Ryzen 3 4100",
            type = ComponentType.CPU,
            tier = ComponentTier.COMMON,
            price = 45,
            description = "La puerta de entrada al mundo Ryzen. Cumple en tareas básicas.",
            unlockLevel = 1,
            brand = "AMD",
            socket = "AM4",
            ramStandard = "DDR4",
            tdp = 65,
            speedGh = 3.8
        ),
        HardwareItem(
            id = "cpu_intel_i3",
            name = "Intel Core i3-12100",
            type = ComponentType.CPU,
            tier = ComponentTier.COMMON,
            price = 60,
            description = "CPU de entrada. Ideal para ofimática y gaming muy ligero.",
            unlockLevel = 1,
            brand = "Intel",
            socket = "LGA1700",
            ramStandard = "DDR4/DDR5",
            tdp = 58,
            speedGh = 3.3
        ),
        HardwareItem(
            id = "cpu_intel_i5",
            name = "Intel Core i5-12400F",
            type = ComponentType.CPU,
            tier = ComponentTier.RARE,
            price = 110,
            description = "El caballo de batalla de Intel: 6 núcleos parejos para jugar.",
            unlockLevel = 3,
            brand = "Intel",
            socket = "LGA1700",
            ramStandard = "DDR4/DDR5",
            tdp = 65,
            speedGh = 2.5
        ),
        HardwareItem(
            id = "cpu_amd_r5",
            name = "AMD Ryzen 5 5600X",
            type = ComponentType.CPU,
            tier = ComponentTier.RARE,
            price = 120,
            description = "El rey de la calidad-precio. Excelente rendimiento de juego.",
            unlockLevel = 3,
            brand = "AMD",
            socket = "AM4",
            ramStandard = "DDR4",
            tdp = 65,
            speedGh = 3.7
        ),
        HardwareItem(
            id = "cpu_amd_r7",
            name = "AMD Ryzen 7 5800X",
            type = ComponentType.CPU,
            tier = ComponentTier.EPIC,
            price = 220,
            description = "Ocho núcleos veloces para gaming serio y creación de contenido.",
            unlockLevel = 6,
            brand = "AMD",
            socket = "AM4",
            ramStandard = "DDR4",
            tdp = 105,
            speedGh = 3.8
        ),
        HardwareItem(
            id = "cpu_intel_i7",
            name = "Intel Core i7-13700K",
            type = ComponentType.CPU,
            tier = ComponentTier.EPIC,
            price = 280,
            description = "Fuerza bruta para gaming de alta gama y multitasking.",
            unlockLevel = 6,
            brand = "Intel",
            socket = "LGA1700",
            ramStandard = "DDR4/DDR5",
            tdp = 125,
            speedGh = 3.4
        ),
        HardwareItem(
            id = "cpu_amd_r9",
            name = "AMD Ryzen 9 7950X",
            type = ComponentType.CPU,
            tier = ComponentTier.LEGENDARY,
            price = 450,
            description = "Estación de trabajo absoluta. Lo máximo de la plataforma AM5.",
            unlockLevel = 35, // late-game: alineado con el resto del catálogo LEGENDARY (Etapa D)
            brand = "AMD",
            socket = "AM5",
            ramStandard = "DDR5",
            tdp = 170,
            speedGh = 4.5
        ),
        HardwareItem(
            id = "cpu_amd_r7_x3d",
            name = "AMD Ryzen 7 7800X3D",
            type = ComponentType.CPU,
            tier = ComponentTier.LEGENDARY,
            price = 400,
            description = "El campeón gaming: caché 3D apilada que devora FPS. Reliquia de coleccionista.",
            unlockLevel = 35, // late-game: alineado con el resto del catálogo LEGENDARY (Etapa D)
            droppable = false, // trofeo: nunca por progresión/módulo, solo cofre (ver HardwareItem.droppable)
            brand = "AMD",
            socket = "AM5",
            ramStandard = "DDR5",
            tdp = 120,
            speedGh = 4.2
        ),

        // === MOTHERBOARDS ===
        HardwareItem(
            id = "mobo_h610",
            name = "MSI PRO H610M (DDR4)",
            type = ComponentType.MOTHERBOARD,
            tier = ComponentTier.COMMON,
            price = 50,
            description = "Placa básica para procesadores Intel de 12a/13a gen.",
            unlockLevel = 1,
            socket = "LGA1700",
            ramStandard = "DDR4",
            ramSlots = 2,
            formFactor = "Micro-ATX"
        ),
        HardwareItem(
            id = "mobo_b550",
            name = "Gigabyte B550 AORUS Elite",
            type = ComponentType.MOTHERBOARD,
            tier = ComponentTier.RARE,
            price = 100,
            description = "Excelente placa base sólida para la duradera plataforma AM4.",
            unlockLevel = 5,
            socket = "AM4",
            ramStandard = "DDR4",
            ramSlots = 4,
            formFactor = "ATX"
        ),
        HardwareItem(
            id = "mobo_z790",
            name = "ASUS Prime Z790-A WiFi",
            type = ComponentType.MOTHERBOARD,
            tier = ComponentTier.EPIC,
            price = 220,
            description = "Placa premium con soporte DDR5 para entusiastas de Intel.",
            unlockLevel = 15,
            socket = "LGA1700",
            ramStandard = "DDR5",
            ramSlots = 4,
            formFactor = "ATX"
        ),
        HardwareItem(
            id = "mobo_x670",
            name = "ROG STRIX X670E-F Gaming",
            type = ComponentType.MOTHERBOARD,
            tier = ComponentTier.LEGENDARY,
            price = 380,
            description = "La joya de la corona para AM5 con PCIe 5.0 y overclock Extremo.",
            unlockLevel = 35,
            socket = "AM5",
            ramStandard = "DDR5",
            ramSlots = 4,
            formFactor = "ATX"
        ),

        // === RAM ===
        HardwareItem(
            id = "ram_corsair_8",
            name = "Corsair Vengeance LPX 8GB",
            type = ComponentType.RAM,
            tier = ComponentTier.COMMON,
            price = 25,
            description = "Módulo eficiente para setups básicos. Frecuencia estándar.",
            unlockLevel = 1,
            ramStandard = "DDR4",
            sizeGb = 8
        ),
        HardwareItem(
            id = "ram_fury_16",
            name = "Kingston FURY Beast 16GB",
            type = ComponentType.RAM,
            tier = ComponentTier.RARE,
            price = 50,
            description = "Cantidad idónea para todo gamer moderno en formato DDR4.",
            unlockLevel = 5,
            ramStandard = "DDR4",
            sizeGb = 16
        ),
        HardwareItem(
            id = "ram_trident_32",
            name = "G.Skill Trident Z5 RGB 32GB",
            type = ComponentType.RAM,
            tier = ComponentTier.EPIC,
            price = 130,
            description = "DDR5 ultra-rápida. Iluminación RGB y desempeño extremo.",
            unlockLevel = 15,
            ramStandard = "DDR5",
            sizeGb = 32
        ),

        // === GPUs ===
        HardwareItem(
            id = "gpu_gtx_1650",
            name = "NVIDIA GTX 1650 4GB",
            type = ComponentType.GPU,
            tier = ComponentTier.COMMON,
            price = 80,
            description = "Perfecta para juegos esports y presupuestos muy ajustados.",
            unlockLevel = 1,
            tdp = 75,
            vramGb = 4
        ),
        HardwareItem(
            id = "gpu_rx_6600",
            name = "AMD Radeon RX 6600 XT",
            type = ComponentType.GPU,
            tier = ComponentTier.RARE,
            price = 180,
            description = "La reina indiscutible del juego fluido a 1080p con bajo consumo.",
            unlockLevel = 5,
            tdp = 160,
            vramGb = 8
        ),
        HardwareItem(
            id = "gpu_rtx_4070",
            name = "NVIDIA RTX 4070 Super",
            type = ComponentType.GPU,
            tier = ComponentTier.EPIC,
            price = 350,
            description = "Entrada al RayTracing en 1440p con tecnología DLSS 3.",
            unlockLevel = 15,
            tdp = 220,
            vramGb = 12
        ),
        HardwareItem(
            id = "gpu_rtx_4090",
            name = "NVIDIA RTX 4090 Monster DX",
            type = ComponentType.GPU,
            tier = ComponentTier.LEGENDARY,
            price = 850,
            description = "Poder gráfico absoluto. Consume demasiada energía pero destruye récords.",
            unlockLevel = 35,
            tdp = 450,
            vramGb = 24
        ),

        // === STORAGE ===
        HardwareItem(
            id = "storage_hdd",
            name = "HDD WD Blue 1TB SATA",
            type = ComponentType.STORAGE,
            tier = ComponentTier.COMMON,
            price = 20,
            description = "Espacio masivo pero lento. Útil para almacenar archivos pesados.",
            unlockLevel = 1,
            speedGh = 0.15, // represent read write speed MBs / 1000
            sizeGb = 1000
        ),
        HardwareItem(
            id = "storage_ssd",
            name = "Crucial MX500 SSD 500GB",
            type = ComponentType.STORAGE,
            tier = ComponentTier.RARE,
            price = 40,
            description = "SSD clásico que revive cualquier sistema con velocidades decentes.",
            unlockLevel = 5,
            speedGh = 0.55,
            sizeGb = 500
        ),
        HardwareItem(
            id = "storage_nvme",
            name = "Samsung 990 PRO NVMe 1TB",
            type = ComponentType.STORAGE,
            tier = ComponentTier.EPIC,
            price = 110,
            description = "SSD de cuarta generación hyper veloz directo al puerto M.2.",
            unlockLevel = 15,
            speedGh = 7.0,
            sizeGb = 1000
        ),

        // === PSU ===
        HardwareItem(
            id = "psu_generic",
            name = "Fuente Genérica 450W",
            type = ComponentType.PSU,
            tier = ComponentTier.COMMON,
            price = 22,
            description = "Suficiente para tareas de oficina sin tarjeta de video demandante.",
            unlockLevel = 1,
            psuPower = 450
        ),
        HardwareItem(
            id = "psu_evga_600",
            name = "EVGA 600W 80+ Bronze",
            type = ComponentType.PSU,
            tier = ComponentTier.RARE,
            price = 55,
            description = "Eficiencia estándar comprobada para computadoras gaming medianas.",
            unlockLevel = 5,
            psuPower = 600
        ),
        HardwareItem(
            id = "psu_corsair_850",
            name = "Corsair RM850x Gold (850W)",
            type = ComponentType.PSU,
            tier = ComponentTier.EPIC,
            price = 120,
            description = "Energía silenciosa, completamente modular y garantizada para GPUs premium.",
            unlockLevel = 15,
            psuPower = 850
        ),
        HardwareItem(
            id = "psu_thor_1200",
            name = "ROG Thor 1200W Platinum",
            type = ComponentType.PSU,
            tier = ComponentTier.LEGENDARY,
            price = 300,
            description = "Suministro nuclear con pantalla OLED lateral para setups legendarios.",
            unlockLevel = 35,
            psuPower = 1200
        ),

        // === COOLER ===
        HardwareItem(
            id = "cooler_stock_intel",
            name = "Cooler Stock Intel Laminar",
            type = ComponentType.COOLER,
            tier = ComponentTier.COMMON,
            price = 12,
            description = "Incluido con el i3. Ruidoso bajo carga. Soporta TDP básicos.",
            unlockLevel = 1,
            socket = "LGA1700",
            maxTdpCooling = 65
        ),
        HardwareItem(
            id = "cooler_stock_amd",
            name = "AMD Wraith Stealth",
            type = ComponentType.COOLER,
            tier = ComponentTier.COMMON,
            price = 12,
            description = "Disipador de stock para sockets AM4, correcto para Ryzen 5.",
            unlockLevel = 1,
            socket = "AM4",
            maxTdpCooling = 65
        ),
        HardwareItem(
            id = "cooler_hyper212",
            name = "Cooler Master Hyper 212",
            type = ComponentType.COOLER,
            tier = ComponentTier.RARE,
            price = 35,
            description = "El legendario disipador de aire que enfría casi cualquier CPU.",
            unlockLevel = 5,
            socket = "LGA1700/AM4/AM5",
            maxTdpCooling = 150
        ),
        HardwareItem(
            id = "cooler_aio_360",
            name = "Liquid AIO Corsair H150i (360mm)",
            type = ComponentType.COOLER,
            tier = ComponentTier.EPIC,
            price = 160,
            description = "Refrigeración líquida masiva. Ideal para procesadores overclockeados.",
            unlockLevel = 15,
            socket = "LGA1700/AM4/AM5",
            maxTdpCooling = 320
        )
    )

    fun getItem(id: String): HardwareItem? = items.firstOrNull { it.id == id }

    // ---- Metadatos derivados para la inspección de Stock (sin inventar specs) ----

    /** Categoría legible en español. */
    fun categoryLabel(type: ComponentType): String = when (type) {
        ComponentType.CPU -> "Procesador"
        ComponentType.MOTHERBOARD -> "Placa madre"
        ComponentType.RAM -> "Memoria RAM"
        ComponentType.GPU -> "Tarjeta gráfica"
        ComponentType.STORAGE -> "Almacenamiento"
        ComponentType.PSU -> "Fuente de poder"
        ComponentType.COOLER -> "Refrigeración"
    }

    /** Rol del componente dentro del sistema (educativo, breve). */
    fun roleLabel(item: HardwareItem): String = when (item.type) {
        ComponentType.CPU -> "Ejecuta las instrucciones: el cerebro del equipo."
        ComponentType.MOTHERBOARD -> "Conecta e intercomunica todas las piezas."
        ComponentType.RAM -> "Memoria de trabajo rápida y temporal."
        ComponentType.GPU -> "Genera los gráficos que ves en pantalla."
        ComponentType.STORAGE -> "Guarda tus archivos de forma permanente."
        ComponentType.PSU -> "Convierte y reparte la energía a los componentes."
        ComponentType.COOLER -> "Mantiene la temperatura de la CPU bajo control."
    }

    /** Etapa estimada según nivel de desbloqueo y rareza. */
    fun stageLabel(item: HardwareItem): String = when {
        item.unlockLevel >= 12 || item.tier == ComponentTier.LEGENDARY -> "Gama alta / endgame"
        item.unlockLevel >= 6 || item.tier == ComponentTier.EPIC -> "Gama media-alta"
        item.unlockLevel >= 3 || item.tier == ComponentTier.RARE -> "Gama media"
        else -> "Gama de entrada"
    }

    /** Uso recomendado, derivado de tier + categoría. */
    fun recommendedUse(item: HardwareItem): String = when (item.tier) {
        ComponentTier.COMMON -> "Ideal para ofimática y tareas básicas."
        ComponentTier.RARE -> "Buen equilibrio para gaming 1080p y uso diario."
        ComponentTier.EPIC -> "Rendimiento alto para gaming exigente y creación."
        ComponentTier.LEGENDARY -> "Tope de gama para 4K, workstation y entusiastas."
    }

    /** Pista de compatibilidad cuando el catálogo aporta datos reales del ítem. */
    fun compatibilityHint(item: HardwareItem): String? {
        val parts = mutableListOf<String>()
        if (item.socket.isNotEmpty()) parts += "Socket ${item.socket}"
        if (item.ramStandard.isNotEmpty()) parts += "Memoria ${item.ramStandard}"
        if (item.ramSlots > 0) parts += "${item.ramSlots} ranuras RAM"
        if (item.psuPower > 0) parts += "${item.psuPower}W de potencia"
        if (item.tdp > 0) parts += "Consume ${item.tdp}W"
        if (item.vramGb > 0) parts += "${item.vramGb}GB VRAM"
        if (item.maxTdpCooling > 0) parts += "Enfría hasta ${item.maxTdpCooling}W"
        if (item.sizeGb > 0) parts += if (item.type == ComponentType.RAM) "${item.sizeGb}GB" else "${item.sizeGb}GB de espacio"
        return if (parts.isEmpty()) null else parts.joinToString(" · ")
    }

    /**
     * Pool de recompensas: componentes que pueden caer al completar niveles.
     * Filtra por nivel del jugador y tier máximo permitido (según estrellas).
     * Prefiere la categoría temática del mapa jugado; si no hay candidatos, abre el pool.
     * NOTA: simple filtro por tope de tier, sin pesos. El gating real de cofres/módulos
     * (Etapa D) vive en [pickRewardItem]; esta función queda como utilidad de bajo nivel.
     */
    fun dropPool(playerLevel: Int, maxTier: ComponentTier, preferredType: ComponentType? = null): List<HardwareItem> {
        val base = items.filter { it.droppable && it.unlockLevel <= playerLevel && it.tier.ordinal <= maxTier.ordinal }
        if (preferredType != null) {
            val themed = base.filter { it.type == preferredType }
            if (themed.isNotEmpty()) return themed
        }
        return base
    }

    // ---- Elegibilidad por canal de recompensa (semántica de `droppable`, Etapa D) ----

    /** Cofres: todo el catálogo es candidato (gating es solo tier+unlockLevel+pesos). */
    fun eligibleForChestReward(item: HardwareItem): Boolean = true

    /** Premio de módulo: excluye piezas trofeo (`droppable = false`). */
    fun eligibleForModuleReward(item: HardwareItem): Boolean = item.droppable

    /** Recompensa de progresión genérica (hitos usan ids curados, no este filtro). */
    fun eligibleForProgressionReward(item: HardwareItem): Boolean = item.droppable

    /**
     * Sorteo ponderado por rareza — fuente única de gating para cofres y premios de
     * módulo (Etapa D). Pasos:
     *  1. Sortea un tier usando [RewardRules.chestTierWeights] para `level`.
     *  2. Filtra candidatos de ese tier por elegibilidad + `unlockLevel <= level`
     *     (y por `preferredType` si se pidió una categoría temática).
     *  3. Si no hay candidatos, degrada al tier inmediato inferior y repite.
     *  4. Si ningún tier tiene candidatos temáticos, abre a cualquier tipo (solo si
     *     `preferredType != null`); si aun así no hay nada, cae al ítem elegible de
     *     menor `unlockLevel` de todo el catálogo. NUNCA retorna null.
     *
     * `random` es inyectable para tests deterministas (semilla fija o mocks).
     */
    fun pickRewardItem(
        level: Int,
        eligible: (HardwareItem) -> Boolean,
        preferredType: ComponentType? = null,
        random: Random = Random.Default
    ): HardwareItem {
        val safeLevel = level.coerceAtLeast(1)
        val weights = RewardRules.chestTierWeights(safeLevel)

        fun candidatesFor(tier: ComponentTier): List<HardwareItem> = items.filter {
            eligible(it) && it.unlockLevel <= safeLevel && it.tier == tier &&
                (preferredType == null || it.type == preferredType)
        }

        var tier: ComponentTier? = drawWeightedTier(weights, random)
        while (tier != null) {
            val candidates = candidatesFor(tier)
            if (candidates.isNotEmpty()) return candidates[random.nextInt(candidates.size)]
            tier = if (tier.ordinal > 0) ComponentTier.entries[tier.ordinal - 1] else null
        }

        // Fallback: nada elegible en ningún tier sorteable. Mantiene tema si se pidió.
        val unlockedThemed = items.filter {
            eligible(it) && it.unlockLevel <= safeLevel && (preferredType == null || it.type == preferredType)
        }
        unlockedThemed.minByOrNull { it.tier.ordinal }?.let { return it }

        // Sin candidatos temáticos desbloqueados: abre el pool completo (nunca null).
        val unlockedAny = items.filter { eligible(it) && it.unlockLevel <= safeLevel }
        unlockedAny.minByOrNull { it.tier.ordinal }?.let { return it }

        return items.filter(eligible).minByOrNull { it.unlockLevel } ?: items.first()
    }

    private fun drawWeightedTier(weights: Map<ComponentTier, Int>, random: Random): ComponentTier {
        val total = weights.values.sum()
        var roll = random.nextInt(total)
        for (tier in ComponentTier.entries) {
            val w = weights[tier] ?: continue
            if (roll < w) return tier
            roll -= w
        }
        return weights.keys.minByOrNull { it.ordinal } ?: ComponentTier.COMMON
    }
}
