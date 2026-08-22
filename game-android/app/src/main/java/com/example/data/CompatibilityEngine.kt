package com.example.data

data class CompatibilityResult(
    val isValid: Boolean,
    val errors: List<String>,
    val warnings: List<String>,
    val calculatedPowerNeeded: Int,
    val performanceScore: Int,
    val bootLog: List<String>
)

object CompatibilityEngine {

    fun checkBuild(
        cpu: HardwareItem?,
        mobo: HardwareItem?,
        ram: HardwareItem?,
        gpu: HardwareItem?,
        storage: HardwareItem?,
        psu: HardwareItem?,
        cooler: HardwareItem?
    ): CompatibilityResult {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val bootLog = mutableListOf<String>()

        bootLog.add("⚡ Iniciando proceso de POST (Power-On Self-Test)...")

        // 1. Missing Core Components Check
        val missingCores = mutableListOf<String>()
        if (cpu == null) missingCores.add("Procesador (CPU)")
        if (mobo == null) missingCores.add("Placa Madre (Motherboard)")
        if (ram == null) missingCores.add("Memoria RAM")
        if (psu == null) missingCores.add("Fuente de Poder (PSU)")
        
        if (missingCores.isNotEmpty()) {
            bootLog.add("❌ post FAILED: Faltan componentes esenciales: ${missingCores.joinToString(", ")}.")
            return CompatibilityResult(
                isValid = false,
                errors = listOf("Componentes incompletos: ${missingCores.joinToString(", ")}"),
                warnings = listOf("Completa los componentes obligatorios para encender la PC."),
                calculatedPowerNeeded = 0,
                performanceScore = 0,
                bootLog = bootLog
            )
        }

        // We know CPU, Mobo, RAM, PSU are non-null here
        bootLog.add("✔ Componentes esenciales detectados.")
        bootLog.add("🔍 Analizando arquitectura de la Placa Madre (${mobo!!.name})...")

        // 2. CPU vs Motherboard Socket Compatibility
        val cpuSocket = cpu!!.socket
        val moboSocket = mobo.socket
        if (cpuSocket.isNotEmpty() && moboSocket.isNotEmpty() && cpuSocket != moboSocket) {
            errors.add("Incompatibilidad física: El socket del procesador ($cpuSocket) no encaja en el socket de la placa base ($moboSocket).")
            bootLog.add("❌ post FAILED: ¡Error crítico de zócalo! Los pines del procesador no corresponden.")
        } else {
            bootLog.add("✔ Procesador y Placa Madre acoplados correctamente en socket $moboSocket.")
        }

        // 3. Motherboard vs RAM Standard Compatibility
        val moboRamStandard = mobo.ramStandard // "DDR4" or "DDR5"
        val ramStandard = ram!!.ramStandard // "DDR4" or "DDR5"
        if (moboRamStandard.isNotEmpty() && ramStandard.isNotEmpty() && moboRamStandard != ramStandard) {
            errors.add("Incompatibilidad física: Memoria RAM ($ramStandard) incompatible con la velocidad/ranura soportada por la Placa Madre ($moboRamStandard).")
            bootLog.add("❌ post FAILED: Ranura de RAM incompatible. Las muescas físicas no coinciden.")
        } else {
            bootLog.add("✔ Memoria RAM ($ramStandard) instalada y detectada en el Canal A.")
        }

        // 4. CPU socket vs Cooler Bracket Compatibility
        if (cooler != null) {
            val coolerSockets = cooler.socket.split("/")
            if (cpuSocket.isNotEmpty() && !coolerSockets.contains(cpuSocket)) {
                errors.add("Incompatibilidad de montaje: El disipador (${cooler.name}) no incluye soporte/brackets para el socket $cpuSocket.")
                bootLog.add("❌ post FAILED: Imposible instalar el disipador. No hay tornillos o pletinas compatibles.")
            } else {
                // Cooler TDP capacity
                val cpuTdp = cpu.tdp
                val coolingCapacity = cooler.maxTdpCooling
                if (coolingCapacity > 0 && cpuTdp > coolingCapacity) {
                    warnings.add("Poco enfriamiento: El disipador (${cooler.name}, ${coolingCapacity}W max) es insuficiente para el calor de la CPU (${cpuTdp}W). ¡Thermal Throttling asegurado!")
                    bootLog.add("⚠️ Disipador térmico superado. La CPU funcionará a temperaturas críticas.")
                } else {
                    bootLog.add("✔ Solución térmica verificada: Enfriador montado.")
                }
            }
        } else {
            warnings.add("Falta refrigeración: No has instalado un disipador de CPU. La PC se apagará automáticamente por sobrecalentamiento extremo en 5 segundos.")
            bootLog.add("⚠️ ADVERTENCIA: Ejecutando sin disipador. Sensores térmicos en 99°C.")
        }

        // 5. Power supply budget calculation
        val cpuTdp = cpu.tdp
        val gpuTdp = gpu?.tdp ?: 0
        val ramTdp = 7
        val storageTdp = storage?.tdp ?: 5
        val coolerTdp = if (cooler?.type == ComponentType.COOLER && cooler.id.contains("aio")) 25 else 5
        val motherboardTdp = 45

        val totalTdpNeeded = cpuTdp + gpuTdp + ramTdp + storageTdp + coolerTdp + motherboardTdp
        val psuMaxPower = psu!!.psuPower

        // Add 50W of safety overhead
        val recommendedMinPower = totalTdpNeeded + 50

        bootLog.add("🔋 Suministro de Energía:")
        bootLog.add("   - Consumo estimado de componentes: ${totalTdpNeeded}W.")
        bootLog.add("   - Fuente seleccionada: ${psu.name} (${psuMaxPower}W).")

        if (recommendedMinPower > psuMaxPower) {
            errors.add("Energía insuficiente: La fuente de poder de ${psuMaxPower}W se queda corta para alimentar este sistema (Requiere min. ${recommendedMinPower}W).")
            bootLog.add("❌ post FAILED: ¡Fallo de encendido! Apagón preventivo por sobrecorriente.")
        } else {
            bootLog.add("✔ Estabilidad eléctrica confirmada. Margen de sobra en línea de 12V.")
        }

        // 6. Hard Disk Boot Device Check
        if (storage == null) {
            errors.add("No hay unidad de almacenamiento: Careces de disco (SSD/HDD) para instalar el Sistema Operativo.")
            bootLog.add("❌ bios ERROR: No bootable device found. Inserte un disco con OS.")
        } else {
            bootLog.add("✔ Dispositivo de arranque inicializado: ${storage.name}.")
        }

        // 7. Bottleneck and optimization warnings
        // Bottleneck CPU vs GPU
        if (gpu != null) {
            val cpuTierValue = cpu.tier.ordinal
            val gpuTierValue = gpu.tier.ordinal
            if (gpuTierValue >= cpuTierValue + 2) {
                warnings.add("Cuello de Botella CPU (Bottleneck): El procesador (${cpu.name}) es demasiado básico para extraer el potencial de la tarjeta gráfica (${gpu.name}).")
                bootLog.add("⚠️ cuello de botella: Tarjeta de video trabajando a media potencia por lentitud del procesador.")
            } else if (cpuTierValue >= gpuTierValue + 2) {
                warnings.add("Cuello de Botella GPU (Bottleneck): Tu potente procesador (${cpu.name}) está emparejado con una GPU muy básica (${gpu.name}).")
                bootLog.add("⚠️ cuello de botella: El rendimiento gráfico limita la potencia total de tu CPU.")
            }
        } else {
            warnings.add("Falta tarjeta de video: Dependiendo únicamente de gráficos integrados de la CPU. No apto para juegos pesados.")
            bootLog.add("⚠️ Sin gráficos dedicados. Modo de video básico activado.")
        }

        // Standard score calculation
        val isDoubleDdr5 = (ramStandard == "DDR5" && moboRamStandard == "DDR5")
        val ramMultipliers = if (isDoubleDdr5) 1.3 else 1.0
        val cpuBasePower = when (cpu.tier) {
            ComponentTier.COMMON -> 1500
            ComponentTier.RARE -> 3000
            ComponentTier.EPIC -> 6000
            ComponentTier.LEGENDARY -> 10000
        }
        val gpuBasePower = when (gpu?.tier) {
            null -> 200
            ComponentTier.COMMON -> 1000
            ComponentTier.RARE -> 3500
            ComponentTier.EPIC -> 7000
            ComponentTier.LEGENDARY -> 13000
        }
        val storageMultiplier = if (storage?.id?.contains("nvme") == true) 1.2 else if (storage?.id?.contains("ssd") == true) 1.0 else 0.5
        val rawScore = ((cpuBasePower + gpuBasePower) * ramMultipliers * storageMultiplier).toInt()

        val finalScore = if (errors.isEmpty()) rawScore else 0

        if (errors.isEmpty()) {
            bootLog.add("✅ POST COMPLETADO CON ÉXITO.")
            bootLog.add("💻 Cargando sector de arranque del OS...")
            bootLog.add("🌐 BIOS detectó hardware correctamente.")
            bootLog.add("🔥 Windows/Linux arrancando en estado estable.")
            bootLog.add("🎯 PC Puntaje de Rendimiento: $finalScore pts.")
        } else {
            bootLog.add("🔴 BOOT ABORTADO DEBIDO A ERRORES.")
        }

        return CompatibilityResult(
            isValid = errors.isEmpty(),
            errors = errors,
            warnings = warnings,
            calculatedPowerNeeded = totalTdpNeeded,
            performanceScore = finalScore,
            bootLog = bootLog
        )
    }
}
