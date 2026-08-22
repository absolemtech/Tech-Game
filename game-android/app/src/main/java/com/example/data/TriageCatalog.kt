package com.example.data

import kotlin.random.Random

/**
 * Un caso de cliente del minijuego Diagnóstico Técnico. Movido de GameViewModel a
 * capa de dominio (Etapa P2) para poder crecer el catálogo sin inflar el ViewModel.
 */
data class TriageSupportTicket(
    val id: String,               // ID estable persistido en PlayerState.completedTriageTicketIds — NO renombrar
    val customerName: String,
    val title: String,
    val avatarEmoji: String,
    val difficulty: String,       // "Principiante" | "Medio" | "Avanzado"
    val description: String,
    val symptoms: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val rewardGold: Int,
    val rewardXp: Int
)

/**
 * Catálogo de 12 casos (4 Principiante, 4 Medio, 4 Avanzado) + selector de turnos.
 *
 * Contrato de turno (P2):
 *  - Un turno tiene TICKETS_PER_TURN casos, sin ids repetidos.
 *  - Prioriza casos aún no pagados (`PlayerState.completedTriageTicketIds`).
 *  - Si quedan menos pendientes que el tamaño del turno, completa con casos ya
 *    resueltos (el catálogo siempre tiene suficientes: 12 >= TICKETS_PER_TURN).
 *  - Ordena el turno resultante por dificultad ascendente (Principiante→Avanzado).
 *  - `random` es inyectable para tests deterministas.
 */
object TriageCatalog {

    const val TICKETS_PER_TURN = 5

    val tickets = listOf(
        // === IDs protegidos — NO renombrar (t_1..t_3 existían antes de P2) ===
        TriageSupportTicket(
            id = "t_1",
            customerName = "Enzo Gamer",
            title = "Mi PC se apaga sola",
            avatarEmoji = "🧑‍💻",
            difficulty = "Principiante",
            description = "Acabo de armar mi PC nueva con un Intel i7 de gama alta. Al iniciar juegos exigentes, a los 3 minutos se congela por completo y se apaga de golpe. Si toco el cooler de stock, casi quema.",
            symptoms = "Fuerte calor que emana del chasis, apagones repentinos bajo estrés severo (pero encendido inicial exitoso).",
            options = listOf(
                "La memoria RAM DDR4 está invertida.",
                "Enfriamiento de stock insuficiente para el elevado TDP térmico del i7.",
                "El disco duro SSD SATA no tiene formato técnico.",
                "Gabinete de tamaño ATX inadecuado físicamente."
            ),
            correctIndex = 1,
            explanation = "¡Preciso! Los procesadores premium (i7/i9) toleran TDP altos y requieren un cooler avanzado (AIO o torre masiva). El de stock se satura rápido (Thermal Overload), activando la desconexión protectora térmica.",
            rewardGold = 30,
            rewardXp = 40
        ),
        TriageSupportTicket(
            id = "t_2",
            customerName = "María Oficina",
            title = "Pantalla negra y beeps",
            avatarEmoji = "👩‍💼",
            difficulty = "Medio",
            description = "Tengo una PC de trabajo que ha estado guardada en un depósito húmedo por un año. Hoy al intentar encenderla, los ventiladores aceleran a fondo, no da señal al monitor y la placa suena 'Beep, Beep, Beep' (3 pitidos largos recurrentes).",
            symptoms = "Sin salida HDMI, ventiladores ruidosos, tres beeps intermitentes reiterados.",
            options = listOf(
                "Falta instalar la última actualización de Windows.",
                "La CPU está mal conectada al cable EPS de 12V.",
                "Memoria RAM mal asentada o contactos con polvo acumulado.",
                "No hay conexión activa a internet contratado."
            ),
            correctIndex = 2,
            explanation = "¡Exactamente! Tres beeps largos suelen indicar error de detección de memoria RAM (DRAM POST Failure) en placas con BIOS AMI/Award — el código exacto varía según el fabricante de la placa, así que siempre conviene confirmar en su manual. Sacar las RAM, pasarles un borrador escolar blando en los contactos dorados y reinstalar suele revivirlas.",
            rewardGold = 40,
            rewardXp = 50
        ),
        TriageSupportTicket(
            id = "t_3",
            customerName = "Seba Ultra",
            title = "Apagones con la RTX 4090",
            avatarEmoji = "🥷",
            difficulty = "Avanzado",
            description = "Compré la bestia RTX 4090 y un procesador Ryzen 9. Sostengo todo con mi antigua fuente de poder de 450W que usaba con mi procesador antiguo de oficina. Al cargar el Benchmark, la PC se apaga al instante.",
            symptoms = "Fallo eléctrico instantáneo al solicitar el inicio de una alta carga gráfica en juegos pesados.",
            options = listOf(
                "Faltan drivers específicos de Nvidia Geforce.",
                "La tarjeta madre es incompatible con el bus PCIe 4.0.",
                "El cable HDMI está al revés.",
                "Sobrecarga de potencia eléctrica. La fuente de 450W entra en bypass protector por exceder su vataje."
            ),
            correctIndex = 3,
            explanation = "¡Magnífico diagnóstico! Una GPU como la RTX 4090 exige hasta 450W pico por sí sola. Al combinar el procesador Ryzen 9 (170W), la fuente de 450W corta el flujo por OPP (Over Power Protection) de inmediato.",
            rewardGold = 50,
            rewardXp = 60
        ),

        // === Nuevos (P2) — IDs consecutivos estables t_4..t_12 ===
        TriageSupportTicket(
            id = "t_4",
            customerName = "Cami Estudiante",
            title = "Mi disco 'desapareció'",
            avatarEmoji = "🎧",
            difficulty = "Principiante",
            description = "Instalé un SSD nuevo además de mi disco viejo. Windows arranca perfecto, pero el SSD nuevo no aparece en 'Este equipo' para guardar mis archivos.",
            symptoms = "El SSD se ve en el BIOS y enciende (LED activo), pero no aparece como unidad dentro de Windows.",
            options = listOf(
                "El disco necesita inicializarse y crear una partición en el Administrador de discos.",
                "El SSD está dañado de fábrica.",
                "Windows solo soporta un disco a la vez.",
                "Hace falta reinstalar el sistema operativo completo."
            ),
            correctIndex = 0,
            explanation = "¡Correcto! Un disco nuevo sin formatear no aparece en el explorador hasta inicializarlo y crear un volumen desde 'Administración de discos'. El BIOS lo detecta porque eso es solo hardware; Windows necesita la partición lógica.",
            rewardGold = 25,
            rewardXp = 35
        ),
        TriageSupportTicket(
            id = "t_5",
            customerName = "Don Ricardo",
            title = "Internet fantasma",
            avatarEmoji = "👴",
            difficulty = "Principiante",
            description = "Mi PC de escritorio dice 'Conectado' al WiFi pero ninguna página carga. El celular con el mismo WiFi funciona sin problema.",
            symptoms = "Ícono de red sin advertencias, 'conectado, sin internet' intermitente, otros dispositivos navegan normal.",
            options = listOf(
                "El router está roto y hay que comprar uno nuevo.",
                "Reiniciar el adaptador de red o renovar la IP suele resolverlo (config local, no del router).",
                "Hay que cambiar la placa madre completa.",
                "El proveedor de internet cortó el servicio para toda la casa."
            ),
            correctIndex = 1,
            explanation = "¡Bien! Si otros dispositivos navegan normal, el problema es local a esa PC: deshabilitar/habilitar el adaptador o renovar la IP (ipconfig /renew) resuelve la mayoría de los 'conectado sin internet'.",
            rewardGold = 25,
            rewardXp = 35
        ),
        TriageSupportTicket(
            id = "t_6",
            customerName = "Fede Retro",
            title = "La PC suena a avión",
            avatarEmoji = "🛩️",
            difficulty = "Principiante",
            description = "Mi PC de 4 años nunca se limpió. Ahora los ventiladores suenan a avión despegando incluso navegando por internet, y a veces se calienta mucho al tacto.",
            symptoms = "Ruido de ventiladores excesivo con carga liviana, temperaturas altas incluso en reposo, gabinete lleno de pelusa visible.",
            options = listOf(
                "Limpiar el polvo acumulado de disipadores y ventiladores.",
                "Comprar una tarjeta gráfica nueva.",
                "El procesador está roto y no arranca más carga.",
                "Formatear Windows soluciona el ruido de los ventiladores."
            ),
            correctIndex = 0,
            explanation = "¡Exacto! El polvo acumulado actúa como manta térmica: los disipadores no logran transferir el calor y los ventiladores compensan girando al máximo. Limpieza periódica con aire comprimido evita este círculo vicioso.",
            rewardGold = 25,
            rewardXp = 35
        ),
        TriageSupportTicket(
            id = "t_7",
            customerName = "Lucía Streamer",
            title = "Sin imagen con la GPU nueva",
            avatarEmoji = "🎥",
            difficulty = "Medio",
            description = "Instalé mi primera tarjeta gráfica dedicada. La PC enciende, los ventiladores giran, pero el monitor sigue diciendo 'Sin señal'. Conecté el cable HDMI donde siempre lo conectaba.",
            symptoms = "Sistema enciende con normalidad, sin señal de video, cable conectado al mismo puerto de siempre.",
            options = listOf(
                "El cable HDMI se rompió justo ese día.",
                "El monitor dejó de funcionar por coincidencia.",
                "El cable sigue en el puerto de video integrado de la placa madre, no en la GPU nueva.",
                "Hay que reinstalar Windows para que reconozca la GPU."
            ),
            correctIndex = 2,
            explanation = "¡Justo eso! Al instalar una GPU dedicada, el puerto de video ahora está en la tarjeta gráfica, no en la placa madre. El cable debe moverse al puerto de la GPU o la señal integrada queda desactivada/sin usar.",
            rewardGold = 40,
            rewardXp = 50
        ),
        TriageSupportTicket(
            id = "t_8",
            customerName = "Naty Modder",
            title = "No arranca tras actualizar la BIOS",
            avatarEmoji = "🛠️",
            difficulty = "Medio",
            description = "Actualicé la BIOS de mi placa madre para soportar una CPU nueva. Ahora la PC enciende luces y ventiladores pero no muestra nada en pantalla ni emite sonidos.",
            symptoms = "Encendido eléctrico normal, sin POST, sin video, sin beeps (varía según placa si trae altavoz).",
            options = listOf(
                "Reiniciar la BIOS a valores de fábrica (jumper CLR_CMOS o retirar la pila) tras una actualización fallida.",
                "El gabinete es incompatible con la placa madre.",
                "El disco de arranque se formateó solo.",
                "Hay que comprar una fuente de poder nueva."
            ),
            correctIndex = 0,
            explanation = "¡Correcto! Una actualización de BIOS interrumpida o mal aplicada puede dejar configuraciones inválidas. El reset a valores de fábrica (jumper CLR_CMOS, o retirar la pila unos minutos) suele recuperar el POST. El procedimiento exacto varía por fabricante de placa: siempre conviene revisar el manual.",
            rewardGold = 40,
            rewardXp = 50
        ),
        TriageSupportTicket(
            id = "t_9",
            customerName = "Gonza Diseñador",
            title = "La pantalla parpadea con artefactos",
            avatarEmoji = "🎨",
            difficulty = "Medio",
            description = "Después de una actualización de Windows, mi pantalla empezó a parpadear con líneas de colores raras (artefactos) al abrir programas de diseño 3D.",
            symptoms = "Parpadeo intermitente, líneas/bloques de color distorsionados, ocurre solo con carga gráfica moderada-alta.",
            options = listOf(
                "El monitor está roto de fábrica.",
                "Reinstalar/actualizar el controlador (driver) de la tarjeta gráfica.",
                "Hay que cambiar el cable de corriente de la PC.",
                "El teclado está causando interferencia."
            ),
            correctIndex = 1,
            explanation = "¡Exacto! Windows a veces reemplaza el driver de GPU por uno genérico durante una actualización grande. Reinstalar el driver oficial del fabricante (Nvidia/AMD/Intel) suele eliminar los artefactos visuales.",
            rewardGold = 40,
            rewardXp = 50
        ),
        TriageSupportTicket(
            id = "t_10",
            customerName = "Bruno Overclocker",
            title = "Pantallazos azules aleatorios",
            avatarEmoji = "⚡",
            difficulty = "Avanzado",
            description = "Activé el perfil XMP de mi RAM para llegar a la velocidad anunciada en la caja. Desde entonces tengo pantallazos azules (BSOD) aleatorios, más seguido en cargas exigentes.",
            symptoms = "BSOD intermitentes tras activar XMP/EXPO, mayor frecuencia bajo carga, estable si se desactiva el perfil.",
            options = listOf(
                "La fuente de poder es insuficiente para la RAM.",
                "El perfil XMP/EXPO exige más voltaje/timings de los que esa combinación CPU+placa soporta estable: hay que ajustar manualmente o bajar un escalón.",
                "El disco de almacenamiento está fallando.",
                "El antivirus está bloqueando la RAM."
            ),
            correctIndex = 1,
            explanation = "¡Diagnóstico avanzado correcto! XMP/EXPO son perfiles 'de fábrica' del fabricante de RAM, pero no todas las combinaciones de CPU/placa los sostienen estables al 100%. Bajar la frecuencia un escalón o ajustar voltaje/timings manualmente suele estabilizar el sistema.",
            rewardGold = 50,
            rewardXp = 60
        ),
        TriageSupportTicket(
            id = "t_11",
            customerName = "Vale Sysadmin",
            title = "El NVMe no aparece para arrancar",
            avatarEmoji = "💽",
            difficulty = "Avanzado",
            description = "Instalé Windows en un SSD NVMe nuevo, pero al reiniciar la PC no aparece como opción de arranque en el menú de boot — solo veo el disco viejo.",
            symptoms = "El NVMe se detecta en el BIOS/información del sistema, pero no figura en la lista de dispositivos de arranque (boot order).",
            options = listOf(
                "El NVMe está físicamente dañado.",
                "Hay que comprar una placa madre nueva.",
                "Windows se instaló en modo Legacy/CSM mientras el NVMe requiere UEFI (o viceversa): hay que igualar el modo de arranque.",
                "El cable SATA está flojo."
            ),
            correctIndex = 2,
            explanation = "¡Exacto, nivel avanzado! Un NVMe bootea vía UEFI/GPT. Si la BIOS está en modo Legacy/CSM (o el disco se instaló apuntando al modo equivocado), el firmware no lo lista como arrancable aunque lo detecte como hardware. Igualar el modo de arranque en la BIOS resuelve el conflicto.",
            rewardGold = 50,
            rewardXp = 60
        ),
        TriageSupportTicket(
            id = "t_12",
            customerName = "Tomi Veterano",
            title = "La CPU se ahoga con los años",
            avatarEmoji = "🌡️",
            difficulty = "Avanzado",
            description = "Mi PC de 5 años empezó a bajar de rendimiento a los pocos minutos de juego. Las temperaturas de la CPU suben muy rápido aunque el cooler gira a máxima velocidad y está limpio de polvo.",
            symptoms = "Throttling térmico temprano pese a limpieza reciente, temperaturas altas con carga sostenida, cooler funcionando a pleno sin bajar temperatura.",
            options = listOf(
                "El procesador llegó al final de su vida útil y hay que reemplazarlo.",
                "La pasta térmica entre la CPU y el disipador se secó con los años y perdió su capacidad conductora: hay que reaplicarla.",
                "El gabinete es demasiado pequeño para esa CPU.",
                "El voltaje de la fuente está mal calibrado."
            ),
            correctIndex = 1,
            explanation = "¡Diagnóstico de veterano! La pasta térmica se seca y agrieta con los años (más con ciclos de calor), dejando de transferir el calor entre CPU y disipador aunque el ventilador funcione perfecto. Reaplicarla cada 2-4 años suele devolver temperaturas normales sin gastar en hardware nuevo.",
            rewardGold = 50,
            rewardXp = 60
        )
    )

    private fun difficultyRank(ticket: TriageSupportTicket): Int = when (ticket.difficulty) {
        "Principiante" -> 0
        "Medio" -> 1
        "Avanzado" -> 2
        else -> 3
    }

    fun pickTurn(state: PlayerState, random: Random = Random.Default): List<TriageSupportTicket> {
        val pending = tickets.filter { it.id !in state.completedTriageTicketIds }
        val selected = if (pending.size >= TICKETS_PER_TURN) {
            pending.shuffled(random).take(TICKETS_PER_TURN)
        } else {
            val resolved = tickets.filter { it.id in state.completedTriageTicketIds }
            val fillNeeded = TICKETS_PER_TURN - pending.size
            pending + resolved.shuffled(random).take(fillNeeded)
        }
        return selected.sortedBy { difficultyRank(it) }
    }
}
