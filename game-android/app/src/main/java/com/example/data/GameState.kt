package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlin.random.Random

// === Models for Lessons / Quizzes ===
data class QuizQuestion(
    val id: String,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String, // Advice from mentor
    // Consejo de Abso opcional: microaprendizaje en voz del mentor mostrado en el
    // resumen cuando el jugador falla. Vacío -> se deriva de `explanation`.
    // Permite añadir tips a medida sin duplicar toda la pregunta.
    val absoTip: String = ""
)

data class LessonModule(
    val id: String,
    val title: String,
    val subtitle: String,
    val moduleNumber: Int = 1,
    val questions: List<QuizQuestion>,
    val goldReward: Int = 50,
    val xpReward: Int = 80
)

/**
 * Snapshot inmutable de una build (P3): identidad de piezas + métricas calculadas
 * en el momento del snapshot. El score es HISTÓRICO — al reencender se recalcula
 * con `CompatibilityEngine`, nunca se confía en el valor guardado para gameplay.
 */
data class BuildSnapshot(
    val componentIds: Map<String, String>, // ComponentType.name -> id de catálogo
    val score: Int,
    val totalValue: Int,
    val powerConsumption: Int,
    val warningsCount: Int
)

/** Build guardada en uno de los 5 slots fijos (`slot_1`..`slot_5`). */
data class SavedWorkshopBuild(
    val name: String,
    val snapshot: BuildSnapshot
)

/**
 * Resultado sellado de `GameStateManager.sellDuplicateComponents` (P4). SIEMPRE
 * conserva al menos 1 copia — nunca vende la última unidad de un ítem.
 */
sealed class SellDuplicatesOutcome {
    data class Sold(val state: PlayerState, val itemId: String, val quantitySold: Int, val goldEarned: Int) : SellDuplicatesOutcome()
    object Rejected : SellDuplicatesOutcome()
}

data class PlayerState(
    val schemaVersion: Int = 4,
    val gold: Int = 0,
    val xp: Int = 0,
    val completedLessonIds: Set<String> = emptySet(),
    val currentStreak: Int = 0,
    val lastPlayDate: String = "",
    val lastDailyBonusDate: String = "",
    val lessonStars: Map<String, Int> = emptyMap(),
    val claimedMilestones: Set<String> = emptySet(),   // hitos ya entregados (idempotencia)
    val claimedModuleRewards: Set<Int> = emptySet(),    // módulos cuyo premio ya se dio
    val isHardcoreMode: Boolean = false,
    val hp: Int = 3,
    val unlockedCategories: Set<Int> = setOf(1),
    val claimsRemaining: Int = 0,
    val inventoryItemIds: List<String> = emptyList(),
    val assembledPcIds: Map<String, String> = emptyMap(),
    // Bono de "primera PC virtual encendida". Reemplaza el viejo hack de insertar
    // el id ficticio "build_boot_complete" en completedLessonIds (contaminaba
    // hitos de LESSONS_COMPLETED). Ver GameStateManager.migrateLegacyFirstBuildFlag.
    val hasBuiltFirstPc: Boolean = false,
    // Casos de Diagnóstico Técnico ya PAGADOS (no solo intentados). Primera
    // resolución paga; repetir un caso ya presente acá no vuelve a pagar (P2).
    val completedTriageTicketIds: Set<String> = emptySet(),
    // Taller con Propósito (P3): encargos de Abso + builds guardadas.
    val completedWorkshopContractIds: Set<String> = emptySet(),
    val activeWorkshopContractId: String? = null,
    val savedWorkshopBuilds: Map<String, SavedWorkshopBuild> = emptyMap(), // slot_1..slot_5
    val bestWorkshopBuild: BuildSnapshot? = null
) {
    val level: Int get() = (xp / 100) + 1
    val xpNeeded: Int get() = level * 100
    val streak: Int get() = currentStreak
    
    fun getRank(): String = when(level) {
        in 1..3 -> "Ensamblador Cobre"
        in 4..6 -> "Técnico Plata"
        in 7..10 -> "Ingeniero Oro"
        else -> "Maestro del PC"
    }
}

object GameCurriculum {
    val modules: List<LessonModule> = listOf(

        // --- CATEGORIA 1: CPU ---

        LessonModule(
            id = "lesson_1_cpu_1", title = "CPU: El cerebro", subtitle = "Lección 1: Qué es y qué hace", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_1_1", "¿Cuál es la tarea principal de la CPU en tu computadora?", listOf("Ejecutar las instrucciones de los programas", "Guardar tus fotos y videos", "Enviar la imagen al monitor", "Repartir energía a las piezas"), 0, "La CPU procesa las órdenes de cada programa. Guardar, mostrar imagen y dar energía son trabajos de otros componentes."),
                QuizQuestion("q_cpu_1_2", "Cuando abres un juego o una app, ¿qué componente procesa sus órdenes?", listOf("El monitor", "El procesador (CPU)", "El disco de almacenamiento", "El gabinete"), 1, "Toda app es una lista de instrucciones, y quien las lee y ejecuta una por una es la CPU."),
                QuizQuestion("q_cpu_1_3", "Si la PC fuera un cuerpo humano, la CPU sería...", listOf("El corazón", "Los pulmones", "El cerebro", "El esqueleto"), 2, "Piensa, decide y coordina: por eso todos la llaman el cerebro de la computadora."),
                QuizQuestion("q_cpu_1_4", "¿Qué significan las siglas CPU?", listOf("Central Processing Unit", "Central Power Unit", "Computer Program Utility", "Core Processing Universal"), 0, "Unidad Central de Procesamiento: el nombre técnico del cerebro de la PC."),
                QuizQuestion("q_cpu_1_5", "¿Por qué se ganó la CPU el apodo de 'cerebro' de la PC?", listOf("Porque guarda los recuerdos del usuario", "Porque controla la temperatura de todo el equipo", "Porque reparte la electricidad entre las piezas", "Porque coordina y procesa todas las órdenes del sistema"), 3, "Procesa la lógica de todo lo que pasa. Guardar recuerdos es del disco, y la energía es de la fuente.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_2", title = "CPU: Su hogar", subtitle = "Lección 2: El socket", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_2_1", "¿En qué componente se instala físicamente la CPU?", listOf("En la fuente de alimentación", "En la placa madre", "En el disco SSD", "En el monitor"), 1, "La placa madre tiene un lugar reservado especialmente para el procesador."),
                QuizQuestion("q_cpu_2_2", "¿Cómo se llama ese lugar de la placa madre donde encaja el procesador?", listOf("Ranura de memoria", "Puerto de video", "Zócalo o socket", "Bahía de discos"), 2, "El socket es el asiento exacto del procesador: lo sujeta y lo conecta con todo el sistema."),
                QuizQuestion("q_cpu_2_3", "¿Qué pieza es la que va montada dentro del socket de la placa madre?", listOf("El procesador", "La memoria RAM", "La tarjeta de video", "La fuente de poder"), 0, "Cada pieza tiene su lugar: la RAM va en sus ranuras, la GPU en su puerto... y el socket es exclusivo de la CPU."),
                QuizQuestion("q_cpu_2_4", "¿Qué pasa si enciendes una PC sin CPU instalada?", listOf("Arranca, pero funciona más lento", "La tarjeta gráfica toma el control", "Enciende solo en modo seguro", "No arranca: no hay quien procese las órdenes"), 3, "Sin procesador nadie puede leer las instrucciones de arranque: los ventiladores pueden girar, pero el sistema queda inerte."),
                QuizQuestion("q_cpu_2_5", "¿Por qué un procesador nuevo puede no encajar en una placa madre vieja?", listOf("Porque cada generación de CPU usa un socket distinto", "Porque los nuevos pesan más y doblan la placa", "Porque usan otro enchufe de pared", "Porque necesitan gabinetes más grandes"), 0, "El socket cambia entre generaciones: antes de comprar, verifica que CPU y placa hablen el mismo idioma.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_3", title = "CPU: Cómo piensa", subtitle = "Lección 3: Velocidad y ciclos", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_3_1", "¿Cómo trabaja una CPU en pocas palabras?", listOf("Adivina lo que el usuario quiere hacer", "Sigue instrucciones paso a paso a muchísima velocidad", "Copia todo lo que encuentra en internet", "Elige tareas al azar según su temperatura"), 1, "No es magia: es una máquina de seguir órdenes en fila, pero millones de veces por segundo."),
                QuizQuestion("q_cpu_3_2", "¿Qué indican los GHz (gigahertz) de un procesador?", listOf("Cuánta memoria puede guardar", "Cuánto calor genera por hora", "A qué velocidad ejecuta sus ciclos de trabajo", "Cuántos programas puede instalar"), 2, "3.5 GHz significa 3.500 millones de ciclos por segundo. Es la velocidad del cerebro, no su memoria."),
                QuizQuestion("q_cpu_3_3", "Entre dos CPUs iguales, la de más GHz logra...", listOf("Más operaciones por segundo", "Más espacio para tus archivos", "Mejor señal de Wi-Fi", "Menos consumo de energía"), 0, "A igualdad de todo lo demás, más GHz = más trabajo por segundo. Por eso la frecuencia importa tanto en juegos."),
                QuizQuestion("q_cpu_3_4", "¿Cómo se llama el proceso que la CPU repite miles de millones de veces: leer, decodificar y ejecutar?", listOf("Bucle de arranque", "Secuencia de memoria", "Frecuencia de muestreo", "Ciclo de instrucción"), 3, "El ciclo de instrucción es la rutina eterna del procesador: buscar la orden, entenderla, ejecutarla y guardar el resultado."),
                QuizQuestion("q_cpu_3_5", "¿Qué parte de la CPU actúa como 'director de orquesta' interpretando las órdenes?", listOf("La Unidad de Control", "El ventilador del disipador", "La memoria del sistema", "El puerto de video"), 0, "La UC traduce cada instrucción y coordina qué parte del chip debe actuar en cada momento.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_4", title = "CPU: Núcleos", subtitle = "Lección 4: Trabajo en equipo", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_4_1", "¿Qué es un núcleo (core) dentro de la CPU?", listOf("Una memoria extra de respaldo", "Un sensor que mide la temperatura", "Un mini procesador capaz de trabajar por su cuenta", "El tornillo central que la sujeta"), 2, "Cada núcleo es como un trabajador independiente. Una CPU de 8 núcleos tiene 8 trabajadores dentro del mismo chip."),
                QuizQuestion("q_cpu_4_2", "¿Qué gana tu PC al tener varios núcleos?", listOf("Puede atender varias tareas al mismo tiempo", "Guarda más juegos instalados", "Mejora la calidad de la imagen", "Necesita menos memoria RAM"), 0, "Más trabajadores = más tareas en paralelo. Uno atiende el navegador, otro la música, otro la descarga..."),
                QuizQuestion("q_cpu_4_3", "Escuchas música mientras navegas y descargas un juego, todo a la vez. ¿Quién lo hace posible?", listOf("El cable de internet", "Los núcleos de la CPU repartiéndose el trabajo", "El brillo del monitor", "Los parlantes del equipo"), 1, "La multitarea real existe gracias a que cada núcleo puede encargarse de una tarea distinta al mismo tiempo."),
                QuizQuestion("q_cpu_4_4", "¿Qué sección interna de la CPU resuelve los cálculos matemáticos y comparaciones lógicas?", listOf("La memoria caché", "El zócalo de la placa", "El bus de datos", "La Unidad Aritmético-Lógica (ALU)"), 3, "La ALU es la calculadora de alta velocidad del procesador: suma, compara y decide millones de veces por segundo."),
                QuizQuestion("q_cpu_4_5", "¿Qué son los registros dentro de una CPU?", listOf("Memorias mínimas ultrarrápidas que guardan los datos que se procesan en el instante", "Listas de los programas instalados en el sistema", "Sensores que registran la humedad interna", "Anotaciones del fabricante grabadas en el chip"), 0, "Son el espacio de trabajo inmediato del núcleo: diminutos, pero los más veloces de toda la computadora.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_5", title = "CPU: Hilos y caché", subtitle = "Lección 5: Sus trucos de velocidad", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_5_1", "En una CPU, un 'hilo' (thread) es básicamente...", listOf("Un cable fino que conecta los núcleos", "Una fila de tareas que un núcleo puede atender", "El alambre de cobre del ventilador", "Una grieta microscópica del chip"), 1, "Cada hilo es una cola de trabajo. Un núcleo moderno suele manejar dos hilos para no quedarse nunca de brazos cruzados."),
                QuizQuestion("q_cpu_5_2", "¿Para qué le sirve a la CPU su memoria caché?", listOf("Para guardar tus archivos cuando se llena el disco", "Para enfriar los núcleos en el verano", "Para tener a mano los datos que usa a cada rato", "Para conectarse a internet más rápido"), 2, "La caché guarda lo que la CPU usa seguido, así no pierde tiempo yendo hasta la RAM a buscarlo."),
                QuizQuestion("q_cpu_5_3", "La caché es a la CPU lo que ______ es a una persona.", listOf("el bolsillo donde lleva lo que usa seguido", "el armario del fondo de la casa", "la valija para viajes largos", "el depósito de un supermercado"), 0, "Las llaves van en el bolsillo, no en el depósito: lo frecuente se guarda cerca. Esa es toda la filosofía de la caché."),
                QuizQuestion("q_cpu_5_4", "¿Qué logra un núcleo físico gracias a tecnologías como Hyper-Threading o SMT?", listOf("Duplicar sus GHz de fábrica", "Atender dos hilos de trabajo alternándolos sin pausa", "Enfriarse usando el hilo sobrante", "Convertirse en dos núcleos físicos reales"), 1, "Un solo núcleo aprovecha sus tiempos muertos para avanzar con una segunda cola de tareas: no es magia, es organización."),
                QuizQuestion("q_cpu_5_5", "De los niveles de caché L1, L2 y L3, ¿cuál es el más rápido aunque el más pequeño?", listOf("La L2, por estar en el medio", "La L3, por ser la más grande", "La L1, por vivir dentro de cada núcleo", "Los tres niveles son idénticos"), 2, "La L1 está pegada al núcleo y corre a su misma velocidad. Cuanto más cerca del cerebro, más veloz el acceso.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_6", title = "CPU: Por dentro", subtitle = "Lección 6: Qué esconde el chip", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_6_1", "¿Qué hay dentro de una CPU moderna?", listOf("Pequeños engranajes de precisión", "Miles de millones de transistores diminutos", "Un líquido conductor sellado", "Imanes de alta potencia"), 1, "Los transistores son interruptores microscópicos que se prenden y apagan: con miles de millones de ellos, la CPU calcula todo."),
                QuizQuestion("q_cpu_6_2", "La tapa metálica plateada que ves al tener una CPU en la mano sirve para...", listOf("Hacer contacto eléctrico con el cooler", "Decorar el producto para la venta", "Proteger el chip y repartir su calor", "Bloquear señales de radio externas"), 2, "Debajo de esa tapa vive el frágil chip real. Ella lo protege de golpes y le pasa el calor al disipador."),
                QuizQuestion("q_cpu_6_3", "¿Qué componente conecta a la CPU con la memoria, los discos y todo lo demás?", listOf("La placa madre", "El cable de corriente", "El lector de tarjetas", "La antena Wi-Fi"), 0, "La placa madre es la ciudad con todas sus calles; la CPU, la RAM y los discos son los edificios conectados por ellas."),
                QuizQuestion("q_cpu_6_4", "¿Qué es el 'Die' de un procesador?", listOf("La caja de cartón donde viene sellado", "El manual técnico del fabricante", "El seguro plástico del zócalo", "La pastilla de silicio con los circuitos reales"), 3, "El Die es el corazón desnudo del chip: un cuadradito de silicio donde viven los núcleos y la caché."),
                QuizQuestion("q_cpu_6_5", "¿De qué material están hechos los chips de las CPUs?", listOf("Silicio", "Cobre puro", "Vidrio templado", "Aluminio anodizado"), 0, "El silicio es un semiconductor: puede dejar pasar o bloquear la electricidad, y eso lo hace perfecto para fabricar transistores.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_7", title = "CPU: Temperatura", subtitle = "Lección 7: Mantener la calma", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_7_1", "¿Por qué se calienta la CPU cuando la usas?", listOf("Por el roce con el aire del gabinete", "Porque le llega el calor del monitor", "Por la luz del sol sobre la torre", "Porque trabaja con electricidad millones de veces por segundo"), 3, "Cada operación consume energía, y parte de esa energía se convierte en calor. Más trabajo = más temperatura."),
                QuizQuestion("q_cpu_7_2", "¿Qué necesita toda CPU para no sobrecalentarse?", listOf("Un sistema de refrigeración (cooler)", "Una memoria RAM más grande", "Un protector de pantalla activo", "Un regulador de brillo"), 0, "Ventilador con disipador o refrigeración líquida: sin uno de ellos, el procesador no sobrevive ni al escritorio de Windows."),
                QuizQuestion("q_cpu_7_3", "Si la CPU se calienta demasiado, ¿cómo se protege a sí misma?", listOf("Enciende un ventilador de emergencia interno", "Baja su velocidad hasta enfriarse", "Transfiere su trabajo a la tarjeta gráfica", "Libera el calor por los puertos USB"), 1, "Prefiere ir lenta antes que quemarse: reduce sus GHz automáticamente hasta volver a temperatura segura."),
                QuizQuestion("q_cpu_7_4", "¿Cómo se llama técnicamente esa bajada de velocidad por exceso de calor?", listOf("Turbo Boost", "Overclocking", "Thermal Throttling", "Modo suspensión"), 2, "Throttling = estrangulamiento térmico. Si tu PC va rápido al encender y lenta a los minutos, sospecha de él."),
                QuizQuestion("q_cpu_7_5", "¿Qué función cumple la pasta térmica entre la CPU y su disipador?", listOf("Pegar el disipador para que no se caiga", "Aislar la electricidad entre ambos metales", "Amortiguar las vibraciones del ventilador", "Rellenar los microespacios de aire para que el calor fluya mejor"), 3, "El aire es pésimo conductor del calor. La pasta expulsa el aire atrapado entre las dos superficies y crea un puente térmico.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_8", title = "CPU: Montaje", subtitle = "Lección 8: Manos a la obra", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_8_1", "Al instalar una CPU en su socket, ¿en qué debes fijarte antes de apoyarla?", listOf("En que el ventilador esté girando", "En la marca de orientación (triángulo/flecha) de una esquina", "En que la placa esté conectada a internet", "En el color del PCB de la placa"), 1, "CPU y socket traen una marquita en una esquina: se alinean entre sí. Jamás fuerces la pieza — si no baja sola, está mal orientada."),
                QuizQuestion("q_cpu_8_2", "¿Cuánta fuerza hay que hacer para asentar la CPU en su socket?", listOf("Ninguna: cae en su lugar por su propio peso", "Presionar fuerte con el pulgar en el centro", "Golpecitos suaves con el destornillador", "Apretarla con el disipador de una vez"), 0, "Bien orientada, la CPU se asienta solita. La presión la aplica después la palanca de retención, no tu dedo."),
                QuizQuestion("q_cpu_8_3", "En un videojuego, ¿de qué se encarga la CPU mientras la gráfica dibuja la imagen?", listOf("De guardar las capturas de pantalla", "De regular el brillo del monitor", "De la lógica: físicas, colisiones y la IA de los enemigos", "De enfriar a la tarjeta gráfica"), 2, "La GPU pinta lo que ves; la CPU decide lo que pasa: dónde está cada enemigo, si la bala impactó, qué hace el mundo."),
                QuizQuestion("q_cpu_8_4", "¿Qué caracteriza a un socket de tipo LGA como los de Intel?", listOf("La CPU va soldada de fábrica a la placa", "Se conecta mediante un cable plano flexible", "La CPU tiene pines largos que se doblan fácil", "Los pines están en el socket y la CPU solo tiene contactos planos"), 3, "En LGA los delicados pines viven en la placa. Por eso al armar se cuida tanto el socket abierto: un pin doblado es tragedia."),
                QuizQuestion("q_cpu_8_5", "¿Por qué los contactos inferiores de una CPU llevan un baño de oro?", listOf("Porque el oro no se oxida y conduce excelente", "Para subir el precio de reventa del chip", "Para que brille en las fotos del producto", "Por tradición de los fabricantes antiguos"), 0, "No es lujo, es ingeniería: el oro garantiza señal limpia por años porque la corrosión no lo toca.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_9", title = "CPU: Las modernas", subtitle = "Lección 9: Intel, AMD y la IA", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_9_1", "¿Cuáles son las dos marcas que dominan los procesadores de PC?", listOf("Nvidia y Bose", "Samsung y LG", "Intel y AMD", "HP y Lenovo"), 2, "Intel (Core) y AMD (Ryzen) llevan décadas compitiendo. Nvidia manda en gráficas; HP y Lenovo arman computadoras completas."),
                QuizQuestion("q_cpu_9_2", "Para saber si una CPU es compatible con tu placa madre, debes comparar...", listOf("El color de ambas cajas", "El socket de ambos componentes", "El peso de cada pieza", "El año de compra de la placa"), 1, "Mismo socket (y BIOS compatible) = matrimonio posible. Distinto socket = ni lo intentes, no encaja físicamente."),
                QuizQuestion("q_cpu_9_3", "Además de los núcleos clásicos, los procesadores más nuevos integran...", listOf("Chips ayudantes para tareas de inteligencia artificial", "Pequeños discos duros de respaldo", "Antenas de televisión digital", "Bombas de refrigeración líquida internas"), 0, "La era de la IA llegó al silicio: los chips modernos traen unidades dedicadas para asistentes, cámaras y efectos inteligentes."),
                QuizQuestion("q_cpu_9_4", "¿Qué es la NPU que traen los procesadores modernos?", listOf("Una memoria de emergencia para cortes de luz", "El sensor que mide el voltaje del socket", "Un coprocesador especializado en acelerar tareas de IA", "La antena de conexión con la nube"), 2, "La Unidad de Procesamiento Neuronal hace los cálculos de IA local (visión, voz, asistentes) sin agotar a los núcleos principales."),
                QuizQuestion("q_cpu_9_5", "En CPUs híbridas con núcleos de rendimiento (P-Cores) y eficiencia (E-Cores), ¿qué hacen los E-Cores?", listOf("Renderizan los gráficos de los juegos pesados", "Atienden las tareas livianas y de fondo gastando poca energía", "Reemplazan a la RAM cuando se llena", "Aceleran el arranque del disco duro"), 1, "Los E-Cores se ocupan de lo liviano (actualizaciones, música, segundo plano) y dejan a los P-Cores libres para el juego.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_10", title = "CPU: Elegir la tuya", subtitle = "Lección 10: Leyendo especificaciones", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_10_1", "Al comparar dos procesadores para comprar, ¿qué números miras primero?", listOf("El peso y el tamaño de la caja", "Los núcleos y la velocidad en GHz", "La cantidad de tornillos incluidos", "El largo del cable de corriente"), 1, "Núcleos (cuántos trabajadores) y GHz (a qué velocidad trabajan): esa dupla define el carácter de una CPU."),
                QuizQuestion("q_cpu_10_2", "¿Dónde puedes ver qué procesador tiene tu PC con Windows?", listOf("En el Administrador de Tareas o en Configuración > Sistema", "Impreso en el frente del gabinete", "En la etiqueta del cable de poder", "En la caja del monitor"), 0, "Ctrl+Shift+Esc → pestaña Rendimiento: ahí está tu CPU con su modelo, velocidad y uso en vivo."),
                QuizQuestion("q_cpu_10_3", "¿Para qué le sirve a una CPU traer gráficos integrados (iGPU)?", listOf("Para acelerar el disco duro", "Para proteger el equipo de virus", "Para dar imagen al monitor sin tarjeta gráfica dedicada", "Para cargar el celular más rápido"), 2, "Con iGPU puedes usar la PC sin comprar gráfica aparte: ideal para oficina, estudio y multimedia."),
                QuizQuestion("q_cpu_10_4", "¿Qué indica el TDP en la especificación de un procesador?", listOf("Su velocidad máxima en modo turbo", "Los años de garantía del fabricante", "La cantidad de transistores del chip", "Cuánto calor genera y debe disipar su refrigeración"), 3, "TDP alto = necesitas mejor cooler. Es el dato clave para no quedarte corto de refrigeración al armar."),
                QuizQuestion("q_cpu_10_5", "¿Por qué los procesadores con caché 3D (X3D) rinden tan bien en juegos?", listOf("Apilan caché extra encima del chip y evitan esperas de la RAM", "Convierten los juegos 2D en realidad virtual", "Duplican los GHz al detectar un juego", "Traen una mini GPU gamer integrada"), 0, "Con montañas de caché apilada, los datos del juego viven al lado del núcleo: menos viajes a la RAM, más FPS estables.")
            )
        ),

        
        // CATEGORIA 2: PSU
        LessonModule(
            id = "lesson_2_psu_1", title = "PSU: Introducción", subtitle = "Lección 1: El corazón eléctrico", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_1_1", "¿Cuál es el trabajo de la fuente de poder (PSU)?", listOf("Generar electricidad propia con una batería interna", "Convertir la corriente del enchufe en la energía que usan los componentes", "Almacenar energía para los cortes de luz", "Acelerar el arranque del sistema operativo"), 1, "La PSU transforma la corriente de la pared en los voltajes bajos y estables que las piezas necesitan. No genera ni almacena energía."),
                QuizQuestion("q_psu_1_2", "¿Qué componente recibe la corriente del tomacorriente y alimenta a toda la PC?", listOf("La placa madre directamente", "El botón de encendido", "La fuente de poder", "La batería del reloj interno"), 2, "Todo watt que consume el sistema entra primero por la fuente. Ella es la puerta de la energía."),
                QuizQuestion("q_psu_1_3", "¿Dónde va montada la fuente en un gabinete moderno?", listOf("Abajo, en su propio compartimento", "Arriba, junto a la lectora de discos", "Pegada al vidrio lateral", "En el frente, detrás de los USB"), 0, "El 'sótano' del gabinete la aísla térmicamente y esconde sus cables. En cases antiguos iba arriba."),
                QuizQuestion("q_psu_1_4", "La corriente de la pared es alterna (CA). ¿Qué tipo usan los componentes de la PC?", listOf("La misma alterna de la pared", "Corriente estática acumulada", "Corriente trifásica industrial", "Continua (CC), en voltajes bajos como 12V"), 3, "Los chips viven de corriente continua suave (12V, 5V, 3.3V). Convertir CA en CC es exactamente el oficio de la fuente."),
                QuizQuestion("q_psu_1_5", "¿Por qué la fuente tiene su propio ventilador?", listOf("Convertir energía genera calor que debe expulsar", "Para empujar aire fresco hacia la tarjeta gráfica", "Para avisar con su ruido que está encendida", "Para mantener los cables estirados"), 0, "Ninguna conversión es perfecta: la energía perdida se vuelve calor dentro de la fuente, y su ventilador lo saca del gabinete.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_2", title = "PSU: Watts Brutos", subtitle = "Lección 2: Soportando la brutal carga", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_2_1", "¿En qué unidad se mide la potencia que entrega una fuente?", listOf("En Voltios (V)", "En Watts (W)", "En Amperios (A)", "En Grados (°C)"), 1, "Voltios y amperios describen la corriente; el Watt mide la potencia total: es EL número grande de la etiqueta."),
                QuizQuestion("q_psu_2_2", "¿Por qué importan los watts totales al armar una PC?", listOf("Definen cuántas luces puede tener el gabinete", "Solo influyen en la factura de electricidad", "Si tus piezas piden más de lo que la fuente da, habrá apagones", "Determinan el tamaño máximo del monitor"), 2, "Cada pieza suma consumo. Si el total supera lo que la fuente entrega, se apaga en el peor momento: en plena carga."),
                QuizQuestion("q_psu_2_3", "Tu PC consume 450W a máxima carga. ¿Qué fuente conviene comprar?", listOf("Una de 450W exactos", "Una de 300W para ahorrar", "Cualquiera, la potencia no influye", "Una de 650W, con margen de seguridad"), 3, "Un 30% extra de margen mantiene a la fuente relajada, silenciosa y lista para futuras mejoras."),
                QuizQuestion("q_psu_2_4", "¿Qué pasa si tu fuente entrega MENOS watts de los que pide el equipo bajo carga?", listOf("La PC va más lenta pero estable", "Apagones o reinicios repentinos en plena tarea exigente", "Los juegos bajan su resolución solos", "El ventilador compensa la diferencia"), 1, "Al pasarse del límite, la protección corta la energía de golpe: partida perdida y susto incluido."),
                QuizQuestion("q_psu_2_5", "¿Comprar una fuente MÁS potente de lo necesario daña el equipo?", listOf("No: la fuente solo entrega lo que las piezas le piden", "Sí: el exceso quema los componentes pequeños", "Sí: obliga a los juegos a usar más recursos", "Solo daña si la PC es de oficina"), 0, "Una fuente de 850W en una PC que pide 400W trabaja descansada. Watts de sobra = margen, no peligro.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_3", title = "PSU: Eficiencia energética", subtitle = "Lección 3: El 80 Plus", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_3_1", "¿Qué te garantiza el sello '80 Plus' en una fuente?", listOf("Que entrega 80 watts adicionales de regalo", "Que su ventilador nunca supera el 80% de giro", "Que soporta hasta 80 componentes conectados", "Que aprovecha al menos el 80% de la energía que toma"), 3, "Eficiencia certificada: de cada 100W que salen del enchufe, al menos 80 llegan útiles a tus componentes."),
                QuizQuestion("q_psu_3_2", "¿Cuál de estas certificaciones indica mayor eficiencia?", listOf("80 Plus White", "80 Plus Gold", "80 Plus Bronze", "Las tres son idénticas"), 1, "El orden completo: White, Bronze, Silver, Gold, Platinum, Titanium. Gold es el punto dulce calidad/precio."),
                QuizQuestion("q_psu_3_3", "La energía que la fuente pierde al convertir la corriente, ¿en qué se transforma?", listOf("Se disipa como calor", "Se guarda en un capacitor de reserva", "Vuelve a la red eléctrica", "Se convierte en frío por compensación"), 0, "Toda la ineficiencia termina en calor dentro de la fuente. Más eficiencia = menos calor = ventilador más silencioso."),
                QuizQuestion("q_psu_3_4", "Además de gastar menos electricidad, una fuente eficiente...", listOf("suma cuadros por segundo en los juegos", "genera menos calor y trabaja más silenciosa", "recarga la batería de la placa madre", "elimina la necesidad de ventiladores en el case"), 1, "Menos energía desperdiciada = menos calor que expulsar = ventilador girando suave. Tu oído lo agradece."),
                QuizQuestion("q_psu_3_5", "¿Cuál es el orden correcto de certificaciones, de menor a mayor eficiencia?", listOf("Bronze, White, Gold, Silver, Titanium, Platinum", "White, Bronze, Silver, Gold, Platinum, Titanium", "Silver, Bronze, Gold, White, Platinum, Titanium", "White, Silver, Bronze, Platinum, Gold, Titanium"), 1, "Como las medallas olímpicas pero con extras: White abre la lista y Titanium la corona.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_4", title = "PSU: Formatos Modulares", subtitle = "Lección 4: Desenredando cables", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_4_1", "¿Qué distingue a una fuente 'full-modular'?", listOf("Sus cables se venden por separado", "Se puede desarmar para limpiarla por dentro", "Todos sus cables se conectan y quitan según necesites", "Funciona en cualquier país sin adaptador"), 2, "Enchufas solo los cables que tu armado usa. Los demás se quedan en la caja, no dentro del gabinete."),
                QuizQuestion("q_psu_4_2", "¿Y qué caracteriza a una fuente semi-modular?", listOf("Trae fijos los cables esenciales y el resto desmontable", "Tiene la mitad de los watts de una modular", "Solo funciona con placas pequeñas", "Sus cables son de la mitad del largo"), 0, "El 24 pines y el EPS —que siempre vas a usar— vienen fijos; los demás se agregan a demanda. Gran relación precio/orden."),
                QuizQuestion("q_psu_4_3", "¿Cómo se llama la fuente que trae TODOS los cables soldados de fábrica?", listOf("Fuente pasiva", "Fuente no modular", "Fuente compacta", "Fuente digital"), 1, "En la no modular nada se desconecta: los cables que no uses quedarán enrollados estorbando el flujo de aire."),
                QuizQuestion("q_psu_4_4", "¿Qué ventaja práctica dan los cables desmontables?", listOf("La fuente consume menos electricidad", "Los cables sirven de repuesto para otros equipos", "El gabinete pesa menos al moverlo", "Menos cables estorbando: mejor flujo de aire y armado prolijo"), 3, "Cada cable que no está es aire que circula mejor y un rincón menos donde se junta polvo."),
                QuizQuestion("q_psu_4_5", "¿Puedo usar los cables modulares que me sobraron de OTRA fuente?", listOf("Sí, son un estándar universal", "Sí, si los dos extremos encajan", "No: el orden interno de pines cambia entre marcas y puede quemar todo", "Solo si ambas fuentes son del mismo color"), 2, "Que el conector encaje no significa que los voltajes coincidan. Cable ajeno = ruleta rusa para tu hardware.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_5", title = "PSU: Las Genéricas", subtitle = "Lección 5: La bomba de relojería", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_5_1", "¿Por qué es riesgoso usar una fuente genérica ultra barata en una PC potente?", listOf("Hace más ruido que las de marca", "Suele carecer de protecciones reales contra fallas eléctricas", "Consume el doble de electricidad", "Sus cables son demasiado cortos"), 1, "Sin protecciones, un pico de tensión pasa de largo... directo a tus componentes caros."),
                QuizQuestion("q_psu_5_2", "¿Qué suelen exagerar las fuentes genéricas en su etiqueta?", listOf("Su peso en gramos", "La cantidad de conectores", "Sus watts reales sostenidos", "El diámetro del ventilador"), 2, "Una genérica '600W' muchas veces entrega 350W reales antes de rendirse. Las marcas serias certifican potencia continua."),
                QuizQuestion("q_psu_5_3", "¿En qué componente NUNCA conviene recortar presupuesto de más?", listOf("En el mousepad del escritorio", "En las tiras LED del gabinete", "En los stickers decorativos", "En la fuente de poder"), 3, "Es el guardián de todo lo demás. Ahorrar ahí es ahorrar en los cimientos de la casa."),
                QuizQuestion("q_psu_5_4", "Si una fuente de mala calidad muere con un pico de tensión, ¿qué arriesgas?", listOf("Solo perder la fuente y nada más", "Que la PC quede lenta unos días", "Que se lleve consigo placa, GPU y discos", "Que se borre el sistema operativo"), 2, "Una muerte 'sucia' puede descargar voltaje sobre todo lo conectado. Por eso existen (y valen) las protecciones."),
                QuizQuestion("q_psu_5_5", "¿Qué pista delata a una fuente de calidad dudosa?", listOf("Promete muchísimos watts a precio regalado y sin certificación", "Pesa bastante al levantarla", "Trae los cables con fundas negras", "Incluye tornillos de montaje"), 0, "800W a precio de hamburguesa y sin sello 80 Plus = etiqueta de fantasía. El peso y las fundas, en cambio, suelen ser buena señal.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_6", title = "PSU: Conectores ATX", subtitle = "Lección 6: El grandote ATX", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_6_1", "¿Cuál es el conector más grande y lleno de pines que sale de la fuente?", listOf("El conector SATA de datos", "El ATX de 24 pines", "El conector del ventilador", "El cable del botón de encendido"), 1, "Es imposible confundirlo: una fila doble de 24 pines, el más ancho de todos los cables de la fuente."),
                QuizQuestion("q_psu_6_2", "¿Qué componente recibe directamente ese conector de 24 pines?", listOf("El procesador", "El disco SSD", "La placa madre", "La tarjeta gráfica"), 2, "El 24 pines alimenta a la motherboard, que reparte esa energía a chipset, RAM, ventiladores y puertos."),
                QuizQuestion("q_psu_6_3", "¿Qué pasa si olvidas conectar el 24 pines al armar?", listOf("La PC enciende pero sin video", "Solo funcionan los USB frontales", "Arranca usando la batería de la placa", "La PC no da señales de vida en absoluto"), 3, "Sin su alimentación principal, la placa está clínicamente muerta: ni luces, ni ventiladores, ni beeps."),
                QuizQuestion("q_psu_6_4", "¿Es cierto que este conector antes era de 20 pines?", listOf("Sí: se sumaron 4 pines para alimentar PCIe con más estabilidad", "No: nació de 24 pines y nunca cambió", "Sí: y antes de eso era de 50 pines", "No: los de 20 pines eran para impresoras"), 0, "Por eso muchos cables vienen partidos en 20+4: herencia de aquella transición."),
                QuizQuestion("q_psu_6_5", "¿Para qué tiene una traba lateral el conector de 24 pines?", listOf("Es un precinto de garantía del fabricante", "Para colgar el cable durante el armado", "Para que no se afloje y siempre entre bien orientado", "Para medir el voltaje con el dedo"), 2, "El clip asegura contacto firme contra vibraciones y hace imposible enchufarlo al revés.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_7", title = "PSU: Energía CPU", subtitle = "Lección 7: EPS", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_7_1", "¿A qué componente alimenta el cable EPS de la fuente?", listOf("A los ventiladores del gabinete", "Al procesador (CPU)", "A los discos de almacenamiento", "A la tarjeta de sonido"), 1, "El EPS lleva la corriente dedicada del procesador. Sin él conectado, la placa enciende luces pero jamás arranca."),
                QuizQuestion("q_psu_7_2", "¿Cuántos pines tiene el conector EPS moderno?", listOf("24 pines en fila doble", "2 pines planos", "8 pines (a veces divisible en 4+4)", "16 pines tipo GPU"), 2, "El 4+4 existe para placas antiguas que usaban solo 4. CPUs muy tragonas piden hasta dos EPS completos."),
                QuizQuestion("q_psu_7_3", "¿En qué zona de la placa madre se enchufa el EPS?", listOf("Arriba a la izquierda, cerca del socket de la CPU", "Abajo, junto a los conectores del gabinete", "En el medio, entre las ranuras RAM", "Atrás, junto a los puertos USB"), 0, "Lógico: el conector vive al lado de quien alimenta. Búscalo arriba, pegado al zócalo del procesador."),
                QuizQuestion("q_psu_7_4", "EPS y PCIe se parecen físicamente. ¿Qué pasa si fuerzas el equivocado en la placa?", listOf("Funciona igual: llevan el mismo voltaje", "No enciende, pero no pasa nada grave", "La fuente lo detecta y se autoapaga", "Puedes quemar la placa: su polaridad interna está invertida"), 3, "Sus muescas son opuestas a propósito para impedirlo. Si algo no entra suave, DETENTE: es el conector equivocado."),
                QuizQuestion("q_psu_7_5", "Las placas madre para CPUs muy potentes suelen traer...", listOf("dos conectores EPS para repartir la corriente", "un puerto USB-C de alimentación extra", "una batería de respaldo para el socket", "alimentación inalámbrica por inducción"), 0, "Un i9 o Ryzen 9 exprimido consume muchísimo: el segundo EPS reparte esa carga entre más cables y pines.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_8", title = "PSU: Conectores PCIe", subtitle = "Lección 8: Sangre visual", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_8_1", "¿Qué componente alimentan los cables PCIe de la fuente?", listOf("Al procesador central", "A la placa madre", "A la tarjeta gráfica dedicada", "A los puertos traseros de audio"), 2, "Las gráficas potentes piden más corriente de la que la ranura les puede dar: los cables PCIe traen el resto."),
                QuizQuestion("q_psu_8_2", "¿Qué componente consume normalmente MÁS watts en una PC gamer?", listOf("La memoria RAM", "La tarjeta gráfica dedicada", "El disco NVMe", "La placa de Wi-Fi"), 1, "La GPU es la reina del consumo: puede tragar sola 2 o 3 veces más que el procesador."),
                QuizQuestion("q_psu_8_3", "Tu gráfica pide dos conectores de 8 pines. ¿Qué haces?", listOf("Conectar ambos, sin excepción", "Conectar uno; el otro es de repuesto", "Usar un adaptador desde el cable de audio", "Conectarla solo si el juego lo pide"), 0, "Si la tarjeta trae dos enchufes es porque necesita la corriente de ambos. Con uno solo no arrancará o fallará bajo carga."),
                QuizQuestion("q_psu_8_4", "¿Cómo se llama el conector nuevo que usan las gráficas Nvidia más modernas?", listOf("El ATX de nueva generación", "El EPS doble reforzado", "El SATA Express de video", "El de 16 pines '12VHPWR' (12V-2x6)"), 3, "Un solo conector compacto capaz de entregar hasta 600W. Vino a reemplazar el trío de cables de 8 pines."),
                QuizQuestion("q_psu_8_5", "¿Por qué evitar adaptadores dudosos para alimentar una gráfica tragona?", listOf("Reducen la resolución de la imagen", "Apagan la iluminación de la tarjeta", "Un contacto pobre se recalienta y puede derretir el conector", "Hacen que el sistema no detecte la GPU"), 2, "Cientos de watts por un contacto flojo = calor. Usa los cables nativos de tu fuente siempre que puedas.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_9", title = "PSU: Protecciones Eléctricas", subtitle = "Lección 9: OVP y OPP", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_9_1", "¿Qué son las siglas OVP, OPP y SCP que anuncian las buenas fuentes?", listOf("Modos de ahorro de energía nocturnos", "Protecciones automáticas contra fallas eléctricas", "Certificaciones de eficiencia europeas", "Modelos de conectores modulares"), 1, "Son la armadura de la fuente: cada sigla vigila un peligro distinto y corta la energía antes del desastre."),
                QuizQuestion("q_psu_9_2", "¿Qué protección salta cuando le piden a la fuente MÁS watts de los que soporta?", listOf("SCP, la de cortocircuitos", "OVP, la de voltaje", "OPP (Over Power Protection)", "La certificación 80 Plus"), 2, "El OPP apaga la fuente de forma segura antes de que la sobrecarga derrita algo. Mejor un apagón que un incendio."),
                QuizQuestion("q_psu_9_3", "¿Contra qué te blinda la protección SCP?", listOf("Contra la estática del alfombrado", "Contra el desgaste del ventilador", "Contra subidas de la factura de luz", "Contra cortocircuitos"), 3, "Short Circuit Protection: si un cable pelado toca donde no debe, la fuente corta la energía en milisegundos."),
                QuizQuestion("q_psu_9_4", "Ante un pico de voltaje peligroso desde la calle, una buena fuente...", listOf("se apaga sola para salvar a los componentes", "acelera sus ventiladores y aguanta", "desvía el exceso hacia la tarjeta gráfica", "almacena el exceso para usarlo después"), 0, "Prefiere sacrificarse o cortar antes que dejar pasar el golpe. Las genéricas simplemente lo dejan pasar."),
                QuizQuestion("q_psu_9_5", "¿Cuál es la diferencia entre que 'salte' una protección y que la fuente 'muera'?", listOf("Ninguna: ambas significan comprar fuente nueva", "La protección apaga de forma segura y reversible; morir puede arrastrar componentes", "La protección solo funciona con Windows activado", "Morir es más barato de reparar"), 1, "Protección que salta = reinicio y a investigar la causa. Fuente muerta sin protecciones = posible funeral múltiple.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_10", title = "PSU: Repaso Definitivo", subtitle = "Lección 10: Nunca Barato", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_10_1", "'En la fuente de poder conviene gastar lo menos posible.' ¿Verdadero o falso?", listOf("Verdadero: todas entregan la misma corriente", "Verdadero: lo importante es la tarjeta gráfica", "Falso: una fuente sólida protege toda tu inversión por años", "Depende del color del gabinete"), 2, "Una excelente PSU te acompaña 10 años y varios upgrades. Una mala puede quemar todo en un día."),
                QuizQuestion("q_psu_10_2", "Si un solo componente puede arrastrar a TODOS los demás al fallar, ¿cuál es?", listOf("El ventilador trasero del case", "La fuente de poder", "El lector de tarjetas SD", "El cable del monitor"), 1, "Sus cables tocan cada rincón del sistema. Si muere mal, puede llevarse placa, GPU y discos con ella."),
                QuizQuestion("q_psu_10_3", "Al elegir fuente, ¿qué pesa más que el nombre 'GAMER' y las luces?", listOf("Que combine con el escritorio", "Que incluya stickers de regalo", "Que sea la más barata de la lista", "Certificación, protecciones y marca con reputación"), 3, "80 Plus real + OVP/OPP/SCP + reseñas confiables: los tres pilares de una compra inteligente."),
                QuizQuestion("q_psu_10_4", "¿Cuántos años puede acompañarte una fuente de buena calidad?", listOf("Fácilmente 8-10 años y varios armados", "Uno o dos como máximo", "Se cambia junto con cada juego nuevo", "Seis meses, como cualquier fuente"), 0, "Es de las pocas piezas que sobrevive generaciones de PC. Por eso es inversión y no gasto."),
                QuizQuestion("q_psu_10_5", "Compraste una gráfica nueva mucho más potente. ¿Qué revisas de tu fuente actual?", listOf("Que el largo del cable de pared alcance", "La fecha de compra en el ticket", "Que tenga watts suficientes y los conectores que la nueva tarjeta exige", "El color de su ventilador"), 2, "Upgrade de GPU = repasar watts totales y conectores PCIe/12VHPWR disponibles. Si no alcanzan, la fuente también se jubila.")
            )
        ),

        // CATEGORIA 3: GPU 
        LessonModule(
            id = "lesson_3_gpu_1", title = "GPU: Introducción", subtitle = "Lección 1: El mega motor de render", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_1_1", "¿Cuál es el trabajo de la tarjeta gráfica (GPU) en los juegos?", listOf("Guardar las partidas en su memoria", "Dibujar los gráficos que ves en el monitor", "Conectar el equipo a internet", "Repartir energía a los ventiladores"), 1, "La GPU genera cada imagen del juego: personajes, luces, texturas. Es el motor visual de la PC."),
                QuizQuestion("q_gpu_1_2", "¿Qué componente calcula y dibuja cada cuadro (frame) que aparece en pantalla?", listOf("El disco de almacenamiento", "La fuente de poder", "La tarjeta gráfica", "El teclado"), 2, "Cada imagen que ves fue calculada píxel por píxel por tu GPU, decenas de veces por segundo."),
                QuizQuestion("q_gpu_1_3", "NVIDIA, AMD e Intel Arc son...", listOf("los fabricantes de los chips gráficos", "marcas de discos duros veloces", "programas para editar video", "modelos de gabinetes gamer"), 0, "Nvidia (GeForce) y AMD (Radeon) dominan el mercado; Intel pelea su lugar con Arc."),
                QuizQuestion("q_gpu_1_4", "¿Por qué los juegos los dibuja la GPU y no la CPU?", listOf("Porque la CPU no tiene permitido tocar el monitor", "Porque la GPU está más cerca del cable de video", "Porque la CPU se reserva para el antivirus", "Porque tiene miles de núcleos pequeños ideales para calcular millones de píxeles a la vez"), 3, "La CPU tiene pocos núcleos potentes; la GPU tiene miles de núcleos simples: perfecta para pintar millones de píxeles en paralelo."),
                QuizQuestion("q_gpu_1_5", "En el mundo gráfico, 'renderizar' significa...", listOf("descargar texturas desde internet", "generar la imagen final a partir de los datos de la escena", "limpiar la memoria de video usada", "subir el brillo del monitor al máximo"), 1, "Renderizar es cocinar la imagen: tomar geometría, luces y texturas, y convertirlas en el cuadro que ves.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_2", title = "GPU: VRAM", subtitle = "Lección 2: La memoria visual y exclusiva", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_2_1", "¿Cómo se llama la memoria propia que trae soldada la tarjeta gráfica?", listOf("Caché de disco", "RAM del sistema", "VRAM", "Memoria BIOS"), 2, "VRAM = Video RAM. Vive al lado del chip gráfico para servirle datos a velocidad extrema."),
                QuizQuestion("q_gpu_2_2", "¿Para qué usa la gráfica su VRAM?", listOf("Para guardar las texturas e imágenes del juego que está dibujando", "Para almacenar el sistema operativo completo", "Para respaldar tus documentos importantes", "Para grabar video de las partidas"), 0, "Texturas, modelos y el cuadro en construcción viven en la VRAM mientras juegas. Al cerrar el juego, se libera."),
                QuizQuestion("q_gpu_2_3", "¿Qué notas en el juego cuando la VRAM se queda corta?", listOf("El volumen del audio baja solo", "Texturas borrosas que tardan en cargar y tirones molestos", "El mouse se mueve más lento", "La pantalla se pone más brillante"), 1, "Sin espacio para las texturas, la GPU las trae desde memorias más lentas: aparece el 'popping' y los bajones."),
                QuizQuestion("q_gpu_2_4", "Para jugar en 4K con texturas al máximo, ¿cuánta VRAM se recomienda hoy?", listOf("2 GB alcanzan de sobra", "4 GB es el estándar 4K", "No se necesita VRAM para 4K", "12 GB o más"), 3, "El 4K multiplica el tamaño de todo lo que hay que guardar. Con menos de 12GB tocará bajar texturas en los juegos grandes."),
                QuizQuestion("q_gpu_2_5", "¿Se puede ampliar la VRAM de una tarjeta gráfica?", listOf("Sí, agregando módulos como en la RAM", "Sí, mediante una actualización de drivers", "No: viene soldada; se cambia junto con la tarjeta entera", "Sí, conectando un pendrive rápido"), 2, "A diferencia de la RAM del sistema, la VRAM es fija de fábrica. Elegir bien la cantidad al comprar es clave.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_3", title = "GPU: Temperaturas", subtitle = "Lección 3: Cientos de grados", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_3_1", "¿Por qué las gráficas potentes traen dos o tres ventiladores?", listOf("Para verse más imponentes en la vitrina", "Para hacer contrapeso dentro del gabinete", "Porque consumen mucha energía y generan mucho calor", "Para ventilar también al procesador"), 2, "Una GPU de gama alta puede consumir 300W o más. Todo ese consumo se convierte en calor que hay que expulsar."),
                QuizQuestion("q_gpu_3_2", "Además de sus propios ventiladores, ¿qué ayuda a mantener fresca a la GPU?", listOf("Bajarle el brillo al monitor", "Un buen flujo de aire en el gabinete, con entrada y salida", "Jugar con la ventana del cuarto abierta", "Quitarle la carcasa plástica"), 1, "La gráfica respira el aire del case: si adentro hay un horno sin circulación, ni sus tres aspas la salvan."),
                QuizQuestion("q_gpu_3_3", "¿Qué síntomas delatan a una gráfica que está pasando calor?", listOf("Ventiladores a fondo y bajones de rendimiento en pleno juego", "La imagen se ve en blanco y negro", "El mouse deja de responder", "Los parlantes suenan distorsionados"), 0, "Ruido de turbina + FPS que se desploman a los minutos de jugar = la GPU está pidiendo aire a gritos."),
                QuizQuestion("q_gpu_3_4", "¿Qué hace la gráfica al llegar a su temperatura límite (~95°C)?", listOf("Apaga el monitor para descansar la imagen", "Transfiere su trabajo al procesador", "Entra en 'Thermal Throttling': baja su velocidad para enfriarse", "Aumenta la velocidad para terminar antes"), 2, "Igual que la CPU: prefiere perder FPS antes que quemarse. Si tus juegos empiezan bien y decaen, sospecha del calor."),
                QuizQuestion("q_gpu_3_5", "¿Limpiar el polvo de la gráfica mejora sus temperaturas?", listOf("No: el polvo no afecta a los componentes", "Sí: el polvo actúa como un abrigo que atrapa el calor", "Solo si es polvo de más de un año", "No: limpiarle el polvo anula la garantía siempre"), 1, "Una capa de polvo sobre el disipador es una frazada térmica. Limpieza cada pocos meses = grados menos gratis.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_4", title = "GPU: Cuello de botella", subtitle = "Lección 4: Cuando lo veloz es frenado", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_4_1", "En pocas palabras, ¿qué es un 'cuello de botella' en una PC?", listOf("Un cable mal enchufado que corta la señal", "Un componente lento que frena al resto del sistema", "Un virus que consume la memoria", "El espacio angosto de los gabinetes chicos"), 1, "Como en una autopista: da igual tener seis carriles si al final todos pasan por un peaje de una sola cabina."),
                QuizQuestion("q_gpu_4_2", "¿Qué pasa si combinas una gráfica tope de gama con un procesador muy viejo y lento?", listOf("La gráfica acelera al procesador para compensar", "Rinden al máximo los dos por separado", "La gráfica pasa el tiempo esperando: pagaste FPS que nunca verás", "El procesador se actualiza solo por software"), 2, "El procesador viejo no alcanza a prepararle trabajo: la bestia gráfica duerme mientras el abuelo se satura."),
                QuizQuestion("q_gpu_4_3", "Para evitar cuellos de botella al armar tu PC, conviene...", listOf("elegir CPU y GPU de nivel parecido", "comprar siempre la gráfica más cara", "poner el doble de RAM de lo normal", "usar el gabinete más grande posible"), 0, "El equilibrio manda: una pareja pareja (valga la redundancia) rinde más que una estrella con un compañero flojo."),
                QuizQuestion("q_gpu_4_4", "Tu gráfica genera 500 FPS pero el monitor es de 60Hz. ¿Qué ves?", listOf("Los 500 FPS completos, el monitor se adapta", "Solo 60 imágenes por segundo: el monitor es el límite", "La imagen partida en cuatro", "500 FPS pero en blanco y negro"), 1, "El monitor solo puede mostrar lo que su tasa de refresco permite. PC potente + pantalla lenta = potencia desperdiciada."),
                QuizQuestion("q_gpu_4_5", "¿Cómo detectas cuál componente es tu cuello de botella mientras juegas?", listOf("Mirando cuál está al 100% de uso mientras el otro descansa", "Por el color de las luces del gabinete", "Contando los ventiladores encendidos", "Midiendo la temperatura del escritorio"), 0, "El monitor de rendimiento lo delata: si la CPU está al 100% y la GPU al 50%, ya sabes quién frena la fiesta.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_5", title = "GPU: Ray Tracing y DLSS", subtitle = "Lección 5: Inteligencia Artificial en Juegos", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_5_1", "¿Qué es el Ray Tracing en los juegos modernos?", listOf("Un modo competitivo de disparos", "Una técnica que simula luces, sombras y reflejos realistas", "Un cable especial para monitores curvos", "Un programa para medir los FPS"), 1, "Simula cómo rebota la luz de verdad: reflejos y sombras de cine, pero calculados en vivo en tu PC."),
                QuizQuestion("q_gpu_5_2", "¿Para qué sirven tecnologías como DLSS y FSR?", listOf("Para grabar las partidas en 4K", "Para bajar la temperatura de la gráfica", "Para ganar FPS renderizando a menor resolución y reconstruyendo la imagen con IA", "Para conectar dos gráficas a la vez"), 2, "La gráfica dibuja en pequeño y la IA agranda la imagen casi sin pérdida: FPS gratis para el ojo común."),
                QuizQuestion("q_gpu_5_3", "¿Cómo se llama la alternativa de AMD al DLSS de Nvidia?", listOf("CrossFire X", "TurboBoost", "RGB Sync", "FSR (FidelityFX Super Resolution)"), 3, "FSR es el reescalador de AMD, y tiene la gracia de funcionar en casi cualquier gráfica, no solo en las suyas."),
                QuizQuestion("q_gpu_5_4", "¿Cuál es el costo de activar Ray Tracing en un juego?", listOf("Baja bastante los FPS: simular luz real es carísimo de calcular", "Ocupa el doble de espacio en el disco", "Obliga a comprar un monitor especial", "Aumenta el volumen de los ventiladores del case"), 0, "Cada rayo de luz simulado son millones de cálculos extra. Por eso RT y DLSS suelen activarse juntos."),
                QuizQuestion("q_gpu_5_5", "¿En qué tarjetas funciona DLSS?", listOf("En cualquier gráfica de cualquier marca", "Solo en las Nvidia RTX, que traen núcleos de IA dedicados", "Solo en gráficas integradas", "En cualquier PC con Windows actualizado"), 1, "DLSS usa los Tensor Cores exclusivos de las RTX. La respuesta abierta a todos es el FSR de AMD.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_6", title = "GPU: APU integradas", subtitle = "Lección 6: Gráfica del CPU chiquita", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_6_1", "Si tu PC no tiene tarjeta gráfica dedicada, ¿cómo puede dar imagen?", listOf("Con la gráfica integrada (iGPU) que traen muchos procesadores", "Conectando el monitor directo a la fuente", "Instalando un programa emulador de video", "No hay forma de que muestre imagen"), 0, "Muchos procesadores traen un mini chip gráfico interno: humilde, pero suficiente para el día a día."),
                QuizQuestion("q_gpu_6_2", "¿Qué significa la sigla iGPU?", listOf("Internet Graphics Power Unit", "Gráficos integrados dentro del procesador", "GPU de importación directa", "Interfaz General de Procesamiento Universal"), 1, "La 'i' es de integrated: un chip gráfico que convive con los núcleos de la CPU en el mismo silicio."),
                QuizQuestion("q_gpu_6_3", "¿Para qué tareas alcanza de sobra una gráfica integrada moderna?", listOf("Renderizado 3D profesional de películas", "Juegos AAA en calidad Ultra 4K", "Ofimática, videos y juegos ligeros tipo eSports", "Simulaciones científicas de gran escala"), 2, "Word, YouTube, LoL o Valorant en bajo: la iGPU cumple. Cyberpunk en Ultra: ahí necesitas la dedicada."),
                QuizQuestion("q_gpu_6_4", "¿De dónde saca su memoria de video una gráfica integrada?", listOf("Trae 8GB de VRAM propios ocultos", "Usa el almacenamiento del disco duro", "La descarga de internet al arrancar", "Toma prestada una parte de la RAM del sistema"), 3, "La iGPU no tiene VRAM propia: le pide un pedazo a tu RAM. Otra razón para no quedarse corto de memoria."),
                QuizQuestion("q_gpu_6_5", "¿Cuándo se vuelve necesaria una gráfica dedicada?", listOf("Para juegos exigentes, edición de video y trabajo 3D", "Para navegar por internet con muchas pestañas", "Para escuchar música en alta calidad", "Para usar dos monitores en ofimática"), 0, "El salto a dedicada se paga cuando la carga visual es seria. Para lo demás, la integrada moderna sobra.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_7", title = "GPU: Modelos AIB (Custom)", subtitle = "Lección 7: MSI, ASUS, Gigabyte...", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_7_1", "Tu tarjeta dice ASUS, MSI o Gigabyte en la caja. ¿Quién diseñó el chip gráfico que lleva dentro?", listOf("La tienda donde la compraste", "Cada marca fabrica su propio chip", "Nvidia, AMD o Intel según el modelo", "El fabricante del gabinete"), 2, "Nvidia/AMD/Intel crean el cerebro; las marcas ensambladoras le ponen cuerpo, refrigeración y luces."),
                QuizQuestion("q_gpu_7_2", "¿Qué aportan entonces marcas como ASUS, MSI o Gigabyte a la tarjeta?", listOf("El sistema de refrigeración, el diseño y las luces", "El chip gráfico principal y la VRAM", "Los drivers y el sistema operativo", "El monitor que la acompaña"), 0, "Compran el chip y construyen la tarjeta alrededor: disipadores, ventiladores, PCB y estética propia."),
                QuizQuestion("q_gpu_7_3", "Dos tarjetas con el MISMO chip pero de marcas distintas...", listOf("rinden totalmente diferente entre sí", "rinden casi igual; cambian el frío, el ruido y la estética", "son incompatibles entre sí en la misma placa", "usan drivers de empresas distintas"), 1, "El motor es el mismo: las diferencias reales están en temperatura, silencio y terminación."),
                QuizQuestion("q_gpu_7_4", "Entre un modelo custom tope de gama y el modelo base de referencia, ¿cuál refrigera mejor?", listOf("El de referencia, por ser el original", "Ambos exactamente igual", "Ninguno: la refrigeración depende del monitor", "El custom tope de gama, por su disipador más masivo"), 3, "Pagas metal y aspas extra: los customs grandes mantienen el chip más fresco y silencioso."),
                QuizQuestion("q_gpu_7_5", "¿Qué significa que una tarjeta venga con 'OC de fábrica'?", listOf("Que viene con velocidades algo subidas de serie por el fabricante", "Que se le puede cambiar el chip gráfico", "Que incluye un juego de regalo", "Que es de color naranja característico"), 0, "Overclock de fábrica: el ensamblador la entrega corriendo un poco más rápido de lo estándar, ya probado y con garantía.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_8", title = "GPU: Interfaces traseras", subtitle = "Lección 8: Cables", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_8_1", "Si tienes tarjeta gráfica dedicada, ¿dónde conectas el cable del monitor?", listOf("Al puerto de video de la placa madre", "A cualquier puerto USB libre", "A los puertos de la propia tarjeta gráfica", "Al puerto de red del router"), 2, "El error clásico del novato: la bestia instalada y el cable en la placa. SIEMPRE a la tarjeta."),
                QuizQuestion("q_gpu_8_2", "¿Qué pasa con tus FPS si conectas el monitor a la placa madre teniendo dedicada?", listOf("Suben porque la placa es más directa", "Se desploman: usarás la integrada mientras la dedicada duerme", "No cambia nada, es el mismo camino", "La imagen se ve espejada"), 1, "El puerto de la placa sale de la iGPU. Tu gráfica de cientos de dólares queda de adorno."),
                QuizQuestion("q_gpu_8_3", "¿Qué dos puertos de video dominan en las gráficas actuales?", listOf("VGA y DVI", "USB-A y PS/2", "RCA y S-Video", "DisplayPort y HDMI"), 3, "DisplayPort manda en monitores gamer; HDMI reina en TVs. VGA y DVI ya son piezas de museo."),
                QuizQuestion("q_gpu_8_4", "Para un monitor gamer de 144Hz o más, ¿qué conexión conviene usar?", listOf("DisplayPort (o HDMI 2.1 en su defecto)", "VGA con adaptador dorado", "Cualquier HDMI antiguo alcanza", "El puerto de audio óptico"), 0, "Las tasas altas piden ancho de banda: DisplayPort es el estándar gamer; el HDMI viejo puede limitarte a 60Hz."),
                QuizQuestion("q_gpu_8_5", "¿Qué papel juegan hoy los puertos VGA y DVI?", listOf("Son el estándar actual de los monitores nuevos", "Son exclusivos de las gráficas tope de gama", "Están obsoletos: solo se usan con adaptadores para pantallas viejas", "Sirven únicamente para proyectores 4K"), 2, "Fueron reyes en su época; hoy las gráficas modernas ni los incluyen. Adaptador mediante, sobreviven en oficinas.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_9", title = "GPU: El tamaño colosal", subtitle = "Lección 9: Fíjate si cabe", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_9_1", "¿Cuál es el drama típico al comprar una gráfica de gama alta sin medir antes?", listOf("Que pese demasiado para el escritorio", "Que no entre en el gabinete: son enormes", "Que el color no combine con el setup", "Que traiga pocos puertos de video"), 1, "Las tope de gama miden hasta 35 cm de largo. Muchos gabinetes medianos simplemente no las alojan."),
                QuizQuestion("q_gpu_9_2", "Antes de comprar una gráfica grande, ¿qué dato de tu gabinete verificas?", listOf("Cuántos puertos USB tiene al frente", "El precio original del case", "El largo máximo de GPU que soporta (clearance)", "La cantidad de bahías para discos"), 2, "Los fabricantes publican el 'max GPU length'. Compara ese número con el largo de la tarjeta ANTES de pagar."),
                QuizQuestion("q_gpu_9_3", "Además del largo, ¿qué otra medida de las GPUs modernas complica el espacio?", listOf("Su grosor: ocupan 3 y hasta 4 ranuras de expansión", "El diámetro de sus tornillos", "El ancho de la caja en que vienen", "El largo de su cable HDMI"), 0, "Una tarjeta de 4 slots puede tapar otros puertos PCIe y chocar con los cables de la fuente."),
                QuizQuestion("q_gpu_9_4", "Una gráfica muy pesada instalada en horizontal, con el tiempo puede necesitar...", listOf("un soporte anti-doblez (anti-sag) para no vencer la ranura", "una capa extra de pasta térmica en el borde", "menos ventiladores para bajar el peso", "un cable de video más corto"), 0, "El 'GPU sag' es real: kilo y medio colgando de una ranura plástica. El soporte cuesta poco y evita sustos."),
                QuizQuestion("q_gpu_9_5", "Además del espacio físico, ¿qué otra cosa revisas antes de sumar una gráfica potente?", listOf("Que el gabinete tenga vidrio templado", "Que el mouse soporte más DPI", "Que el monitor sea de la misma marca", "Que tu fuente tenga watts y conectores suficientes"), 3, "GPU nueva = triple chequeo: espacio en el case, watts de la fuente y conectores PCIe disponibles.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_10", title = "GPU: PCIe Extensores Verticales", subtitle = "Lección 10: Fin de la tarjeta colosal", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_10_1", "¿En qué ranura de la placa madre se instala la tarjeta gráfica?", listOf("En una ranura de memoria RAM libre", "En la PCIe x16 superior, la más cercana al procesador", "En el zócalo de la CPU", "En el conector de 24 pines"), 1, "La x16 de arriba va cableada directo a la CPU con todos sus carriles: es el trono reservado para la reina."),
                QuizQuestion("q_gpu_10_2", "Al insertar la gráfica en su ranura, ¿cómo sabes que quedó bien puesta?", listOf("Se enciende una luz en el monitor", "El ventilador gira una vuelta completa", "Se escucha el 'click' de la traba de la ranura", "La placa madre emite tres pitidos"), 2, "Ese click es la traba de retención asegurándose. Sin él, la tarjeta puede hacer falso contacto."),
                QuizQuestion("q_gpu_10_3", "¿Para qué sirve un cable riser?", listOf("Para montar la GPU en vertical extendiendo la ranura PCIe", "Para conectar dos monitores a la vez", "Para llevar corriente extra a la tarjeta", "Para elevar el gabinete y que respire"), 0, "El riser 'muda' la ranura PCIe de lugar y deja la tarjeta parada, luciéndose contra el vidrio lateral."),
                QuizQuestion("q_gpu_10_4", "Si usas un riser, ¿qué especificación debe coincidir con tu tarjeta?", listOf("El color del cable trenzado", "La marca del gabinete", "El largo exacto en centímetros", "La generación PCIe (3.0, 4.0 o 5.0)"), 3, "Un riser de generación vieja estrangula a una tarjeta moderna: puede causar errores o correr a media velocidad."),
                QuizQuestion("q_gpu_10_5", "¿Qué riesgo tiene el montaje vertical si el vidrio queda muy cerca de la tarjeta?", listOf("Puede ahogar sus ventiladores y subir la temperatura", "El vidrio distorsiona la imagen del monitor", "La tarjeta pierde velocidad PCIe por la luz", "Los puertos de video quedan magnetizados"), 0, "Verse bonita no debe costar grados: sin espacio para respirar contra el vidrio, la térmica sufre.")
            )
        ),

        // CATEGORIA 4: RAM
        LessonModule(
            id = "lesson_4_ram_1", title = "RAM: Mesa de trabajo", subtitle = "Lección 1: Su rol veloz", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_1_1", "¿Cuál es la función de la memoria RAM en tu PC?", listOf("Guardar Windows y tus archivos para siempre", "Ser la mesa de trabajo veloz donde viven los programas abiertos", "Generar la imagen que ves en el monitor", "Almacenar la energía de la fuente"), 1, "Si tu PC fuera una oficina, la RAM es el escritorio: lo que estás usando AHORA se apoya ahí."),
                QuizQuestion("q_ram_1_2", "¿Qué significa la sigla RAM?", listOf("Rapid Application Module", "Read And Modify", "Random Access Memory", "Remote Access Mode"), 2, "Memoria de acceso aleatorio: puede leer cualquier dato al instante, sin importar dónde esté guardado."),
                QuizQuestion("q_ram_1_3", "Abres el navegador con 30 pestañas. ¿Dónde viven esos datos mientras los usas?", listOf("En el procesador", "En el cable de internet", "En la tarjeta de video", "En la memoria RAM"), 3, "Todo programa abierto vive en la RAM. Por eso el devorador de pestañas se come tus gigas de memoria."),
                QuizQuestion("q_ram_1_4", "¿Cuál es la diferencia clave entre la RAM y el almacenamiento (disco)?", listOf("La RAM es temporal y veloz; el disco es permanente y más lento", "La RAM guarda fotos y el disco solo programas", "El disco es más rápido pero más caro", "No hay diferencia: son lo mismo con otro nombre"), 0, "Dos memorias, dos oficios: la RAM para el trabajo del momento, el disco para conservarlo todo."),
                QuizQuestion("q_ram_1_5", "Cuando cierras un programa, ¿qué pasa con el espacio que ocupaba en RAM?", listOf("Queda bloqueado hasta reiniciar", "Se libera y queda disponible para otros programas", "Se transfiere al disco para siempre", "Se convierte en memoria de video"), 1, "La RAM se recicla constantemente: cerrar lo que no usas es liberar escritorio para lo que sí.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_2", title = "RAM: Volatilidad", subtitle = "Lección 2: El apagado letal", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_2_1", "¿Qué pasa con el contenido de la RAM si se corta la luz de golpe?", listOf("Se guarda automáticamente en el disco", "Queda pausado hasta que vuelva la corriente", "Se borra por completo al instante", "Se respalda en la batería de la placa"), 2, "La RAM es volátil: sin electricidad, olvida todo. Lo no guardado se pierde para siempre."),
                QuizQuestion("q_ram_2_2", "¿Por qué conviene apretar Guardar (Ctrl+S) seguido mientras trabajas?", listOf("Para que el documento ocupe menos espacio", "Porque lo no guardado vive solo en la RAM y un corte lo borra", "Para que el archivo se suba a internet", "Para liberar memoria del procesador"), 1, "Guardar baja tus cambios de la RAM volátil al disco permanente. Corte de luz sin guardar = lágrimas."),
                QuizQuestion("q_ram_2_3", "¿Qué componente SÍ conserva tus datos con la PC apagada?", listOf("La memoria RAM", "La memoria caché", "Los registros de la CPU", "El almacenamiento (SSD o HDD)"), 3, "El almacenamiento es memoria persistente: ahí duermen tus archivos sin necesitar electricidad."),
                QuizQuestion("q_ram_2_4", "¿Por qué a la RAM se la llama memoria 'volátil'?", listOf("Porque necesita corriente constante para retener los datos", "Porque es muy liviana físicamente", "Porque se calienta y evapora", "Porque cambia de velocidad sola"), 0, "Sus celdas retienen los unos y ceros solo mientras haya electricidad. Sin corriente, se evaporan... de ahí el nombre."),
                QuizQuestion("q_ram_2_5", "¿Qué diferencia hay entre 'suspender' y 'apagar' la PC?", listOf("Suspender apaga el monitor y nada más", "Son exactamente lo mismo", "Suspender mantiene la RAM con energía para retomar al instante", "Apagar guarda la RAM en la nube"), 2, "En suspensión, la RAM sigue alimentada con tus programas vivos: por eso despierta en segundos justo donde quedaste.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_3", title = "RAM: Frecuencia (MHz) y MT/s", subtitle = "Lección 3: Transferencias por segundo letales", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_3_1", "¿En qué unidad se mide la velocidad de una memoria RAM?", listOf("En pulgadas por módulo", "En watts por hora", "En gigabytes de capacidad", "En MT/s (o MHz)"), 3, "Ojo: los GB miden cuánto entra; los MT/s miden qué tan rápido se mueve. Son dos cosas distintas."),
                QuizQuestion("q_ram_3_2", "Entre una RAM de 4800 MT/s y una de 6000 MT/s del mismo tipo, ¿cuál mueve más datos?", listOf("La de 6000 MT/s", "La de 4800 MT/s", "Las dos exactamente igual", "Depende de la marca del gabinete"), 0, "Más MT/s = más transferencias por segundo. En CPUs modernas la diferencia se siente en los FPS."),
                QuizQuestion("q_ram_3_3", "¿Qué significa la sigla MT/s en la etiqueta de una memoria?", listOf("Máxima Temperatura soportada", "MegaTransferencias por segundo", "Modo Turbo silencioso", "Módulos Totales por sistema"), 1, "Cuenta cuántos millones de transferencias de datos hace el módulo por segundo: la medida honesta de su velocidad."),
                QuizQuestion("q_ram_3_4", "¿Qué significa el DDR de DDR4 o DDR5?", listOf("Doble Diseño Reforzado", "Double Data Rate: transfiere datos dos veces por ciclo de reloj", "Disco De Respaldo integrado", "Duración De Rendimiento certificada"), 1, "La memoria aprovecha la subida Y la bajada de cada pulso del reloj: dos entregas por ciclo en vez de una."),
                QuizQuestion("q_ram_3_5", "¿En qué procesadores se nota especialmente una RAM veloz?", listOf("En los AMD Ryzen y en las gráficas integradas", "Solo en procesadores de servidores", "En ninguno: la velocidad RAM nunca se nota", "Solo en laptops económicas"), 0, "La arquitectura de Ryzen escala con la memoria, y las iGPU usan la RAM como VRAM: ambos agradecen cada MT/s extra.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_4", title = "RAM: Dual Channel", subtitle = "Lección 4: No camines solo", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_4_1", "¿Por qué conviene usar DOS módulos de RAM en vez de uno solo grande?", listOf("Dos módulos activan el Dual Channel: el doble de ancho de banda", "Uno solo se sobrecalienta enseguida", "Los módulos únicos son de peor calidad", "La placa madre exige pares para encender"), 0, "Mejor 2 de 8GB que 1 de 16GB: en pareja, la memoria trabaja por autopista doble."),
                QuizQuestion("q_ram_4_2", "En una placa con 4 ranuras, ¿dónde van tus dos módulos de RAM?", listOf("En las dos primeras pegadas al procesador", "Siempre en las dos del medio", "En las que indica el manual (usualmente la 2ª y la 4ª)", "En cualquiera, la posición no importa"), 2, "Las ranuras trabajan en parejas específicas (A2/B2 en la mayoría). El manual de tu placa tiene la respuesta exacta."),
                QuizQuestion("q_ram_4_3", "Para que el Dual Channel funcione feliz, ¿cómo conviene que sean los módulos?", listOf("De marcas distintas para equilibrar", "Idénticos en capacidad y velocidad (mismo kit)", "Uno nuevo y uno usado", "De capacidades bien diferentes"), 1, "Los kits vienen probados en pareja de fábrica. Mezclar módulos random puede funcionar... o dar pantallazos azules."),
                QuizQuestion("q_ram_4_4", "¿A quién golpea más duro andar en Single Channel?", listOf("A los discos de almacenamiento", "Al ventilador del procesador", "A los puertos USB delanteros", "A las gráficas integradas, que usan la RAM como memoria de video"), 3, "La iGPU vive de la RAM: con un solo canal, sus FPS pueden caer 30% o más. Dual Channel es su oxígeno."),
                QuizQuestion("q_ram_4_5", "¿Qué configuración suele ser más estable y fácil de correr a alta velocidad?", listOf("Dos módulos en vez de cuatro", "Cuatro módulos siempre, sin excepción", "Un módulo gigante único", "Seis módulos de distintas marcas"), 0, "Cuatro módulos cargan más al controlador de memoria y a veces obligan a bajar velocidad. Dos es el punto dulce.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_5", title = "RAM: Densidad en 2024", subtitle = "Lección 5: Inmensa necesidad", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_5_1", "¿Cómo se comporta hoy una PC gamer con solo 8GB de RAM?", listOf("Sobra memoria para todo", "Rinde igual que con 32GB", "Sufre tirones y cargas lentas en juegos actuales", "Solo afecta al editar video profesional"), 2, "Los juegos modernos + Windows + el navegador devoran 8GB enseguida. Es el nuevo mínimo doloroso."),
                QuizQuestion("q_ram_5_2", "¿Cuánta RAM se considera el punto dulce para una PC gamer hoy?", listOf("8 GB", "32 GB", "4 GB", "128 GB"), 1, "16GB es el piso digno; 32GB da aire para jugar con Discord, el navegador y streaming abiertos sin sudar."),
                QuizQuestion("q_ram_5_3", "¿Qué hace Windows cuando llenas TODA la RAM disponible?", listOf("Cierra tus programas sin avisar", "Se apaga para proteger la memoria", "Borra archivos temporales del disco", "Usa el disco como memoria virtual y todo se vuelve lento"), 3, "El 'paging' al disco es la agonía: hasta el mejor SSD es mucho más lento que la RAM, y lo notas en cada clic."),
                QuizQuestion("q_ram_5_4", "¿Dónde ves cuánta RAM está usando tu PC en este momento?", listOf("En el Administrador de Tareas, pestaña Rendimiento", "En la caja de la memoria", "En la configuración del monitor", "En la página del fabricante"), 0, "Ctrl+Shift+Esc → Rendimiento → Memoria: uso en vivo, velocidad y cuántas ranuras ocupas."),
                QuizQuestion("q_ram_5_5", "Si ya tienes RAM de sobra, ¿agregar todavía más te da FPS extra?", listOf("Sí: cada GB suma FPS siempre", "No: la RAM sobrante queda sin uso; solo ayuda si te faltaba", "Sí, pero solo en juegos viejos", "Solo si es de la misma marca que la placa"), 1, "La RAM es como una mesa: agrandarla ayuda si estaba llena. Una mesa vacía más grande no te hace trabajar más rápido.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_6", title = "RAM: El engaño del RGB FPS", subtitle = "Lección 6: Luces no dan poder", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_6_1", "¿La RAM con luces RGB rinde más que la que no las tiene?", listOf("Sí: el RGB indica gama alta siempre", "No: las luces son pura estética, no rendimiento", "Sí: ilumina los datos para leerlos antes", "Solo si las luces son del color del gabinete"), 1, "A tu CPU le dan igual los foquitos. El RGB alegra la vista, no los FPS."),
                QuizQuestion("q_ram_6_2", "Si el RGB no da rendimiento, ¿qué especificaciones de la RAM SÍ importan?", listOf("El material del disipador decorativo", "El país de fabricación", "Su frecuencia (MT/s) y su latencia (CL)", "La tipografía del logo"), 2, "Velocidad y latencia son las que trabajan. Las luces solo decoran la fiesta."),
                QuizQuestion("q_ram_6_3", "Mismo precio: kit RGB de 5200 MT/s vs kit sobrio de 6000 MT/s. ¿Cuál elige el comprador sabio?", listOf("El RGB, porque también ilumina", "El de la caja más grande", "Cualquiera, son idénticos", "El sobrio de 6000 MT/s"), 3, "Rendimiento real > espectáculo de luces. Aunque nadie te juzga si sueñas con ambos."),
                QuizQuestion("q_ram_6_4", "Al comprar RAM, ¿en qué orden conviene decidir?", listOf("Primero capacidad suficiente, luego velocidad y latencia", "Primero el color, luego el precio", "Primero la marca del gabinete, luego los GB", "Da igual el orden: toda RAM es intercambiable"), 0, "Regla del sabio: que alcance (GB), que corra (MT/s), que responda (CL). En ese orden."),
                QuizQuestion("q_ram_6_5", "¿Para qué sirve el disipador metálico (heatspreader) de muchas memorias?", listOf("Es solo un adorno sin ninguna función", "Ayuda a repartir el calor, útil sobre todo en overclock", "Protege contra robos de módulos", "Duplica la capacidad efectiva"), 1, "Aporta algo de alivio térmico (y estética). En memorias exigidas con XMP alto, se agradece.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_7", title = "RAM: Latencias", subtitle = "Lección 7: CL", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_7_1", "En la etiqueta de una RAM, ¿a qué se refiere el 'CL30' o 'CL40'?", listOf("A su capacidad en gigabytes", "Al modelo del disipador", "A su latencia: cuánto tarda en responder", "Al consumo eléctrico del módulo"), 2, "CL es el tiempo de reacción de la memoria. Junto a la frecuencia, define su rendimiento real."),
                QuizQuestion("q_ram_7_2", "A la misma frecuencia, entre una RAM CL30 y una CL40, ¿cuál responde antes?", listOf("La CL40", "Empatan siempre", "Depende del gabinete", "La CL30"), 3, "Menor CL = menos ciclos de espera. Como el tiempo de reacción de un arquero: cuanto menor, mejor."),
                QuizQuestion("q_ram_7_3", "¿Qué mide exactamente el número CL (CAS Latency)?", listOf("La cantidad de chips por módulo", "Los ciclos de reloj que tarda la RAM en responder un pedido", "Los grados que soporta sin fallar", "Los años de garantía del kit"), 1, "Cuenta cuántos 'tics' de reloj espera la CPU entre pedir un dato y recibirlo."),
                QuizQuestion("q_ram_7_4", "¿Cuál es el combo ideal al elegir memoria?", listOf("Frecuencia alta con latencia (CL) baja", "Frecuencia baja con latencia alta", "Mucha latencia y muchas luces", "Frecuencia y latencia idénticas en número"), 0, "Que corra rápido Y responda rápido: 6000 CL30 es el clásico punto dulce del DDR5."),
                QuizQuestion("q_ram_7_5", "Dos kits de 6000 MT/s: uno CL30 y otro CL40 al mismo precio. ¿Cuál conviene?", listOf("El CL40, número más alto es mejor", "Cualquiera: a igual frecuencia son iguales", "El CL30: misma velocidad, mejor respuesta", "Ninguno: 6000 es demasiado"), 2, "A igual frecuencia gana el CL menor. Es rendimiento gratis si el precio empata.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_8", title = "RAM: DDR Genética", subtitle = "Lección 8: Evoluciones incompatibles", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_8_1", "¿Puedes instalar un módulo DDR5 en una placa madre DDR4?", listOf("Sí: son totalmente compatibles", "Sí, pero corre a la mitad de velocidad", "No: cada placa acepta solo su generación de RAM", "Solo con un adaptador especial"), 2, "Generaciones distintas no se mezclan: placa DDR4 con RAM DDR4, placa DDR5 con RAM DDR5. Sin excepciones."),
                QuizQuestion("q_ram_8_2", "¿Qué generación de RAM usan las plataformas nuevas como AMD AM5?", listOf("DDR3", "DDR5", "DDR2", "SDRAM clásica"), 1, "AM5 es exclusivo DDR5; Intel hizo la transición desde su 12ª generación. DDR4 va camino al retiro con honores."),
                QuizQuestion("q_ram_8_3", "¿Qué detalle físico impide meter una DDR5 en ranura DDR4 aunque empujes con fe?", listOf("Un chip de seguridad que la bloquea", "El grosor diferente del módulo", "El color distinto del conector", "La muesca (notch) está en una posición distinta a propósito"), 3, "Esa muesquita corrida es el guardián anti-desastres: hace mecánicamente imposible mezclar generaciones."),
                QuizQuestion("q_ram_8_4", "¿Qué mejoras trae DDR5 sobre DDR4?", listOf("Mayor velocidad y más capacidad por módulo", "Solo un color de PCB más moderno", "Compatibilidad con placas más viejas", "Menor precio garantizado por ley"), 0, "DDR5 arranca donde DDR4 se agota: más MT/s, módulos más densos y mejor manejo de energía."),
                QuizQuestion("q_ram_8_5", "Con DDR5 en el mercado, ¿qué pasa con DDR4?", listOf("Dejó de funcionar por actualización", "Sigue vigente en plataformas anteriores; ambas conviven", "Es ilegal venderla desde 2024", "Se convierte en DDR5 con un firmware"), 1, "Millones de PCs DDR4 siguen activas y su RAM se sigue vendiendo. La transición entre generaciones toma años.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_9", title = "RAM: SO-DIMM portátiles", subtitle = "Lección 9: Hermano enano chato", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_9_1", "¿Qué equipos usan el formato compacto de RAM llamado SO-DIMM?", listOf("Las PC de escritorio de torre grande", "Los servidores de datacenter", "Las laptops y mini PCs", "Los teléfonos celulares"), 2, "SO = Small Outline: la versión recortada pensada para caber en equipos portátiles y compactos."),
                QuizQuestion("q_ram_9_2", "¿Cómo se llama el formato de RAM grande de las PC de escritorio?", listOf("MicroDIMM", "DIMM", "MiniRAM", "FlashDIMM"), 1, "DIMM es el módulo largo de escritorio; el SO-DIMM es su hermanito compacto de laptop."),
                QuizQuestion("q_ram_9_3", "¿Puedo ponerle a mi PC de escritorio la RAM que le sobró a mi laptop?", listOf("Sí: la RAM es universal", "Sí, si es de la misma marca", "Solo si ambas son DDR5", "No: tamaño y ranura son físicamente distintos"), 3, "DIMM y SO-DIMM no son intercambiables: cada uno tiene su ranura con medidas propias."),
                QuizQuestion("q_ram_9_4", "Antes de comprar RAM para ampliar una laptop, ¿qué debes averiguar?", listOf("El tipo (DDR4/DDR5), la velocidad y el máximo que soporta", "Solo el color que combine con la tapa", "El peso exacto del módulo", "La cantidad de teclas del teclado"), 0, "Manual o web del fabricante: tipo, velocidad soportada y tope de GB. Cinco minutos que evitan una devolución."),
                QuizQuestion("q_ram_9_5", "¿Qué sorpresa traen muchas laptops modernas ultradelgadas respecto a la RAM?", listOf("Viene soldada a la placa: no se puede ampliar", "Usan RAM de teléfono celular", "No traen RAM: usan solo el disco", "La RAM va en un cajón externo"), 0, "En muchas ultrabooks la memoria está soldada. Si planeas ampliar a futuro, revísalo ANTES de comprarla.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_10", title = "RAM: EXPO PERFILES", subtitle = "Lección 10: XMP Mágico fiero", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_10_1", "Compraste RAM de 6000 MT/s pero corre a 4800. ¿Qué le falta?", listOf("Actualizar Windows a la última versión", "Un módulo adicional de la misma marca", "Activar su perfil XMP/EXPO", "Más pasta térmica en el módulo"), 2, "Las memorias arrancan a velocidad estándar por seguridad. El perfil XMP/EXPO desbloquea la velocidad que pagaste."),
                QuizQuestion("q_ram_10_2", "¿Dónde se activa el perfil XMP o EXPO?", listOf("En el Panel de Control de Windows", "En la BIOS/UEFI de la placa madre", "En la app del fabricante de RAM", "En el menú del monitor"), 1, "Se entra a la BIOS (tecla Supr o F2 al encender), se activa el perfil y la memoria despierta a su velocidad real."),
                QuizQuestion("q_ram_10_3", "XMP es el perfil de Intel... ¿y EXPO de quién es?", listOf("De Nvidia", "De Samsung", "De Microsoft", "De AMD"), 3, "EXPO es la versión de AMD para sus plataformas AM5 con DDR5. Misma idea, otra firma."),
                QuizQuestion("q_ram_10_4", "Sin XMP/EXPO activado, ¿a qué velocidad corre tu memoria?", listOf("A la estándar básica de su generación (ej. 4800 en DDR5)", "A la máxima de la etiqueta", "A la mitad exacta de la etiqueta", "No funciona en absoluto"), 0, "El estándar JEDEC es el modo seguro de arranque. La velocidad 'gamer' de la caja espera tu visita a la BIOS."),
                QuizQuestion("q_ram_10_5", "¿Es riesgoso activar el XMP/EXPO de tu memoria?", listOf("Sí: anula la garantía de la placa", "Sí: puede quemar la memoria en semanas", "No: es un perfil probado y validado por el fabricante", "Solo es seguro en invierno"), 2, "Es la configuración para la que fue vendida tu RAM: perfiles probados de fábrica. Actívalo sin culpa.")
            )
        ),

        // CATEGORIA 5: SSD / HDD ALMACENAMIENTO
        LessonModule(
            id = "lesson_5_hdd_1", title = "Lentitud Magnética", subtitle = "Lección 1: HDD Arcaicos", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_1_1", "¿Qué es un HDD (Hard Disk Drive)?", listOf("Una memoria que pierde datos al apagar", "Un disco mecánico con platos giratorios que guarda tus datos", "Un chip de video para monitores duros", "Un tipo de procesador antiguo"), 1, "El clásico disco duro: tecnología mecánica veterana que guarda información en platos magnéticos."),
                QuizQuestion("q_storage_1_2", "¿Qué piezas móviles tiene un disco duro mecánico por dentro?", listOf("Ventiladores diminutos de refrigeración", "Engranajes y una correa de goma", "Platos giratorios y un brazo con cabezal lector", "Ninguna: es todo chips soldados"), 2, "Es literalmente un tocadiscos de datos: platos girando a miles de vueltas y una aguja lectora flotando a nanómetros."),
                QuizQuestion("q_storage_1_3", "¿En qué unidad se mide la velocidad de giro de los platos de un HDD?", listOf("Megapíxeles por pulgada", "Watts por hora", "GHz de rotación", "RPM (revoluciones por minuto)"), 3, "Los comunes giran a 5400 o 7200 RPM. Más vueltas = datos servidos un poco más rápido... para lo que es un HDD."),
                QuizQuestion("q_storage_1_4", "¿Por qué un HDD hace ruiditos y vibraciones al trabajar?", listOf("Sus platos giran y su brazo lector se mueve constantemente", "Su ventilador interno está siempre activo", "Emite alertas sonoras de estado", "El imán choca contra la carcasa"), 0, "Ese 'crrr-crrr' es mecánica pura en acción: el brazo saltando de pista en pista sobre los platos."),
                QuizQuestion("q_storage_1_5", "Entre un HDD de 5400 RPM y uno de 7200 RPM, ¿cuál responde más rápido?", listOf("El de 5400, por ser más estable", "El de 7200: más vueltas, menos espera", "Ambos exactamente igual", "Depende del color de la carcasa"), 1, "A más revoluciones, antes pasa el dato bajo el cabezal. El de 7200 es el 'deportivo' de los mecánicos.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_2", title = "Estado Sólido", subtitle = "Lección 2: SSD Magia pura", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_2_1", "¿Por qué un SSD es mucho más rápido que un HDD?", listOf("Porque gira sus platos al doble de velocidad", "Porque usa chips sin partes móviles: acceso casi instantáneo", "Porque comprime los datos para leerlos antes", "Porque se conecta con dos cables a la vez"), 1, "Sin esperar a que gire un plato ni se mueva un brazo: el dato está en un chip, disponible YA."),
                QuizQuestion("q_storage_2_2", "¿Qué significa la sigla SSD?", listOf("Super Speed Disk", "Sistema Secundario de Datos", "Solid State Drive (unidad de estado sólido)", "Salida Segura Digital"), 2, "'Estado sólido' = sin partes móviles: puro chip, cero mecánica, cero ruido."),
                QuizQuestion("q_storage_2_3", "¿En qué tipo de chips guarda la información un SSD?", listOf("Platos magnéticos en miniatura", "Memoria Flash NAND", "Celdas de cristal líquido", "Módulos de RAM adaptados"), 1, "La NAND retiene datos sin electricidad, a diferencia de la RAM. Es la familia de tu pendrive, pero vitaminada."),
                QuizQuestion("q_storage_2_4", "¿Por qué un SSD es totalmente silencioso?", listOf("Porque trae aislante acústico interno", "Porque su ventilador es de levitación magnética", "Porque suena solo en frecuencias inaudibles", "Porque no tiene nada que gire ni se mueva"), 3, "Cero mecánica = cero ruido. Si tu PC 'craquea' al cargar cosas, ese es el HDD, jamás el SSD."),
                QuizQuestion("q_storage_2_5", "Además de velocidad y silencio, ¿qué ventaja energética tiene el SSD?", listOf("Consume menos y genera menos calor que un HDD", "Genera su propia electricidad al leer", "Recarga la batería de la laptop", "Consume solo cuando está lleno"), 0, "Sin motores que alimentar, gasta menos energía: minutos extra de batería en cualquier laptop.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_3", title = "M.2 NVMe", subtitle = "Lección 3: Omitiendo cables SATA", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_3_1", "¿Qué es un SSD M.2 NVMe?", listOf("Un disco externo con cable USB-C", "Una memoria RAM de almacenamiento", "Un SSD compacto que se conecta directo a la placa madre, sin cables", "Un adaptador para discos antiguos"), 2, "La barrita mágica del almacenamiento moderno: diminuta, sin cables y capaz de superar los 7.000 MB/s."),
                QuizQuestion("q_storage_3_2", "¿A qué ranura de la placa madre se atornilla un SSD M.2?", listOf("A una ranura de memoria RAM", "A la ranura M.2 horizontal, directo sobre la placa", "Al socket del procesador", "A un puerto SATA con adaptador"), 1, "Se inserta en diagonal en su ranura, se baja y se fija con un mini tornillo. Cero cables, máxima elegancia."),
                QuizQuestion("q_storage_3_3", "¿Sobre qué carriles viaja la información de un SSD NVMe?", listOf("Por el cable de alimentación", "Por los puertos USB internos", "Por el chip de red de la placa", "Sobre carriles PCI Express, los mismos que usa la gráfica"), 3, "NVMe habla el idioma PCIe directo con la CPU: por eso deja en ridículo al viejo protocolo SATA."),
                QuizQuestion("q_storage_3_4", "¿Qué velocidad puede alcanzar un NVMe moderno frente a un SSD SATA?", listOf("7.000 MB/s o más, contra unos 550 del SATA: más de 10 veces", "El doble exacto: 1.100 MB/s", "Son iguales, solo cambia el tamaño", "300 MB/s, algo menos que el SATA"), 0, "La autopista PCIe multiplica por diez lo que el viejo peaje SATA permitía. Copias gigantes en segundos."),
                QuizQuestion("q_storage_3_5", "¿Qué forma física tiene un SSD M.2?", listOf("Una caja metálica de 3.5 pulgadas", "Una barrita plana del tamaño de un chicle largo", "Un cubo compacto con ventilador", "Una tarjeta grande tipo gráfica"), 1, "2280 = 22mm de ancho por 80 de largo. Cabe en una laptop finita y guarda terabytes.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_4", title = "SATA", subtitle = "Lección 4: El cable chato ahogado", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_4", "¿A qué velocidad máxima limita el puerto SATA a cualquier unidad conectada?", listOf("A unos 100 MB/s", "A 7.000 MB/s como el NVMe", "A unos 600 MB/s", "No tiene límite de velocidad"), 2, "SATA III topea en ~600 MB/s. Cualquier SSD moderno podría dar más, pero el puerto lo ahorca ahí."),
                QuizQuestion("q_storage_4_2", "¿Cuántos cables necesita una unidad SATA para funcionar?", listOf("Solo el de datos, la energía va por el mismo", "Dos: el de datos a la placa y el de alimentación desde la fuente", "Tres: datos, energía y tierra", "Ninguno: se apoya sobre contactos"), 1, "El finito de datos va a la motherboard; el de energía viene de la fuente. Sin cualquiera de los dos, es un pisapapeles."),
                QuizQuestion("q_storage_4_3", "¿Qué unidades siguen usando el puerto SATA hoy en día?", listOf("Los SSD M.2 más modernos", "Las memorias RAM externas", "Las tarjetas gráficas compactas", "Los HDD mecánicos y los SSD de 2.5 pulgadas"), 3, "SATA sigue vivo para almacenamiento masivo económico. Para el sistema operativo, mejor un NVMe."),
                QuizQuestion("q_storage_4_4", "¿Dónde se enchufa el cable de datos SATA?", listOf("En los puertos SATA en forma de 'L' de la placa madre", "En el puerto de video de la gráfica", "Directo a la fuente de poder", "En el panel frontal del gabinete"), 0, "Esos puertitos con forma de L en el borde de la placa son la parada de los discos SATA. La forma impide conectarlo al revés."),
                QuizQuestion("q_storage_4_5", "Aunque el puerto lo limite, ¿un SSD SATA sigue superando al HDD?", listOf("Sí: multiplica varias veces su velocidad y sin ruido", "No: quedan iguales por el puerto", "Solo en discos menores a 1TB", "Solo si el HDD es de 5400 RPM"), 0, "600 MB/s constantes vs ~150 con esperas mecánicas: el salto de HDD a SSD SATA sigue siendo enorme.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_5", title = "Velocidad PCIe y Gen", subtitle = "Lección 5: Autopistas veloces", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_5", "En un SSD NVMe, ¿qué indica que sea 'Gen4' o 'Gen5'?", listOf("Su año exacto de fabricación", "La generación PCIe que usa: cada una duplica la velocidad", "La cantidad de chips que trae", "El número de reescrituras que soporta"), 1, "Gen3 ~3.500, Gen4 ~7.000, Gen5 ~14.000 MB/s: cada generación dobla la autopista."),
                QuizQuestion("q_storage_5_2", "¿Funciona un SSD Gen4 en una ranura M.2 Gen3 más vieja?", listOf("No: la ranura lo rechaza físicamente", "Sí, y corre a su velocidad completa", "Sí, pero limitado a la velocidad de la ranura Gen3", "Solo funciona para lectura, no escritura"), 2, "PCIe es retrocompatible: todo funciona, pero siempre a la velocidad del más lento de la pareja."),
                QuizQuestion("q_storage_5_3", "¿Qué componentes determinan la generación PCIe de tus ranuras M.2?", listOf("La placa madre y el procesador", "El gabinete y sus ventiladores", "El sistema operativo instalado", "La fuente de alimentación"), 0, "De nada sirve un Gen5 carísimo si tu plataforma solo habla Gen3: revisa las especificaciones antes de comprar."),
                QuizQuestion("q_storage_5_4", "En el uso diario (abrir apps, jugar), ¿cuánto se nota un Gen5 frente a un Gen4?", listOf("El doble de rapidez en cada clic", "Poco: la diferencia aparece en transferencias masivas", "Los juegos duplican sus FPS", "Windows arranca 10 veces más rápido"), 1, "Para abrir el navegador o cargar partidas, apenas hay diferencia. El Gen5 brilla moviendo archivos gigantes."),
                QuizQuestion("q_storage_5_5", "¿Dónde averiguas qué generación PCIe soportan las ranuras M.2 de tu placa?", listOf("En el manual o la página de especificaciones de la placa", "Mirando el color de la ranura", "Por el peso de la placa madre", "Contando los tornillos incluidos"), 0, "El manual detalla cada ranura (a veces una es Gen4 y otra Gen3). Dos minutos de lectura que valen dinero.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_6", title = "Temperatura NVME", subtitle = "Lección 6: Ojo Thermal Throttling", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_6", "¿Los SSD NVMe veloces necesitan algún tipo de refrigeración?", listOf("No: los chips nunca se calientan", "Solo en países tropicales", "Sí: bajo carga intensa conviene un disipador que les quite el calor", "Sí: requieren refrigeración líquida dedicada"), 2, "Un NVMe Gen4/Gen5 exigido calienta en serio. Con un simple escudo metálico se mantiene a raya."),
                QuizQuestion("q_storage_6_2", "¿Qué le sucede a un NVMe cuando se sobrecalienta en plena transferencia gigante?", listOf("Se apaga y pierde los datos copiados", "Entra en thermal throttling: baja su velocidad para enfriarse", "Acelera para terminar antes de quemarse", "Traslada los datos al HDD automáticamente"), 1, "Igual que CPU y GPU, el SSD se autolimita para no quemarse. La copia que volaba de pronto gatea."),
                QuizQuestion("q_storage_6_3", "¿Qué accesorio mantiene fresquito a un M.2 exigido?", listOf("Una capa de pasta térmica sobre los chips al aire", "Un ventilador externo apuntando al gabinete", "Una bolsa de gel refrigerante", "Un disipador o heatsink para M.2"), 3, "Una plancha de aluminio con almohadilla térmica: simple, barata y efectiva."),
                QuizQuestion("q_storage_6_4", "¿Qué traen muchas placas madre modernas para el tema térmico de los M.2?", listOf("Disipadores M.2 integrados de fábrica", "Mini ventiladores por cada ranura", "Sensores que apagan el SSD a los 40°C", "Ranuras refrigeradas por agua"), 0, "Esas placas metálicas planas sobre las ranuras M.2 no son decoración: son los escudos térmicos incluidos."),
                QuizQuestion("q_storage_6_5", "¿Qué síntoma delata a un NVMe pasado de calor?", listOf("La pantalla parpadea en azul", "El gabinete vibra más de lo normal", "Copias que empiezan volando y terminan gateando", "Windows cambia el fondo de pantalla"), 2, "Arranca a 7.000 MB/s y a los 30 segundos anda a 1.000: throttling térmico de manual.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_7", title = "HDD y Juegos actual", subtitle = "Lección 7: Asfixia paralítica lenta", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_7", "¿Qué pasa si instalas un juego moderno exigente en un HDD?", listOf("Corre igual que en SSD pero ocupa más", "Tirones, texturas que tardan y cargas eternas", "Los gráficos bajan a blanco y negro", "El juego se niega a instalarse siempre"), 1, "Los AAA modernos asumen velocidades de SSD. En un HDD, el mundo carga más lento de lo que tú te mueves."),
                QuizQuestion("q_storage_7_2", "¿Por qué los juegos AAA modernos exigen SSD en sus requisitos?", listOf("Por acuerdo comercial con los fabricantes", "Para reducir el tamaño de la descarga", "Cargan escenarios y texturas en streaming continuo, y el HDD no llega a tiempo", "Porque el HDD corrompe las partidas guardadas"), 2, "Los mundos abiertos cargan el mapa mientras te mueves: el disco debe responder YA o verás popping y tirones."),
                QuizQuestion("q_storage_7_3", "¿Qué mejora nota primero alguien que migra Windows de HDD a SSD?", listOf("Mejor señal de Wi-Fi en toda la casa", "Colores más vivos en el monitor", "Los ventiladores dejan de girar", "Arranque y apertura de programas casi instantáneos"), 3, "Es EL upgrade con mayor impacto perceptible: de esperar minutos a esperar segundos. La PC 'renace'."),
                QuizQuestion("q_storage_7_4", "Cuando un juego dice 'SSD obligatorio' en sus requisitos, significa que...", listOf("fue diseñado asumiendo velocidades que el HDD no puede dar", "solo se puede comprar en formato digital", "no funciona en laptops", "pide un SSD de una marca específica"), 0, "No es capricho: el motor del juego pide datos a un ritmo que la mecánica del HDD físicamente no alcanza."),
                QuizQuestion("q_storage_7_5", "¿Cuánto mejoran los tiempos de carga al pasar un juego de HDD a NVMe?", listOf("Nada: cargar depende solo de la RAM", "Mejoran solo un 5%", "De minutos a segundos en muchos casos", "Empeoran por la compresión"), 2, "Pantallas de carga que duraban un café pasan a durar un suspiro. La diferencia se siente en la primera partida.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_8", title = "Uso del HDD a futuro", subtitle = "Lección 8: Almacén frío grande", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_8", "¿Sigue teniendo sentido usar un HDD en una PC moderna?", listOf("No: es tecnología muerta sin usos", "Solo como pisapapeles decorativo", "Sí: como almacén barato de archivos que no necesitan velocidad", "Solo en computadoras de museo"), 2, "Fotos, películas, backups: datos que no corren apuro y agradecen los terabytes baratos del veterano."),
                QuizQuestion("q_storage_8_2", "¿Cuál sigue siendo la gran ventaja del HDD frente al SSD?", listOf("Su velocidad de respuesta superior", "Su bajísimo precio por terabyte", "Su silencio absoluto al trabajar", "Su resistencia a los golpes"), 1, "Para guardar 8TB de películas y backups, el HDD sigue siendo el rey del costo por giga."),
                QuizQuestion("q_storage_8_3", "¿Qué tipo de archivos conviene mandar al HDD de almacén?", listOf("El sistema operativo y sus programas", "Los juegos que juegas a diario", "El archivo de paginación de Windows", "Backups, fotos, videos y archivos que abres poco"), 3, "Lo que no necesita velocidad va a la bodega barata. Lo que usas a diario, al SSD veloz. Cada cosa en su reino."),
                QuizQuestion("q_storage_8_4", "Para un servidor casero de respaldos o multimedia (NAS), ¿qué unidades se usan?", listOf("HDDs de gran capacidad, por su costo por terabyte", "Solo NVMe Gen5 de máxima gama", "Pendrives conectados en serie", "Tarjetas SD profesionales"), 0, "Cuando necesitas decenas de terabytes encendidos día y noche, la economía del HDD sigue imbatible."),
                QuizQuestion("q_storage_8_5", "¿Dónde conviene guardar una copia de tus archivos importantes?", listOf("Solo en el escritorio de la PC", "En más de un lugar: disco externo y/o nube además de tu PC", "En la papelera, que nadie revisa", "En la RAM, que es más rápida"), 1, "Regla de oro del respaldo: un solo lugar es ningún lugar. Disco externo + nube = dormir tranquilo.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_9", title = "Fragilidad del HDD", subtitle = "Lección 9: No lo agites inmenso triste lerdo", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_9", "¿Qué riesgo corres al mover bruscamente un HDD mientras está encendido?", listOf("Que pierda su conexión Wi-Fi", "Que sus platos se rayen y pierdas los datos para siempre", "Que se desconfigure la BIOS", "Ninguno: están blindados contra todo"), 1, "El cabezal flota a nanómetros del plato girando: un golpe y hace 'crash' literal contra tus datos."),
                QuizQuestion("q_storage_9_2", "¿Por qué un SSD sobrevive golpes que matarían a un HDD?", listOf("Porque viene envuelto en goma espuma", "Porque pesa más y absorbe el impacto", "Porque no tiene ninguna parte móvil que se pueda desalinear o rayar", "Porque su carcasa es de titanio"), 2, "Sin platos ni agujas, no hay nada que chocar por dentro. Por eso toda laptop moderna lleva SSD."),
                QuizQuestion("q_storage_9_3", "¿Cómo se llama la pieza que lee los platos del HDD flotando a nanómetros?", listOf("El puntero magnético", "La bobina central", "El eje lector", "El cabezal de lectura/escritura"), 3, "Flota tan cerca del plato que una mota de polvo es una montaña. Ingeniería fina... y frágil."),
                QuizQuestion("q_storage_9_4", "Una laptop con HDD se cayó y ahora hace 'click-click' sin arrancar. ¿Qué pasó?", listOf("El cabezal se dañó: los datos están en serio riesgo", "Se soltó el cable del teclado", "La batería quedó desalineada", "El sistema pide una actualización"), 0, "El temido 'click de la muerte': el cabezal golpeando sin poder leer. Se apaga y se consulta a un profesional de datos."),
                QuizQuestion("q_storage_9_5", "¿Por qué las laptops modernas traen SSD y no HDD?", listOf("Porque el HDD ya no se fabrica", "Por resistencia a golpes, silencio, batería y velocidad", "Porque el SSD es más barato por terabyte", "Por el color de sus chips"), 1, "Un equipo que viaja en mochila necesita almacenamiento sin piezas frágiles. El SSD gana en todo... menos en precio por TB.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_10", title = "Almacén Actual Gamer 2024", subtitle = "Lección 10: Fin SSD base fiera total", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_10", "¿Qué capacidad mínima de SSD conviene hoy en una PC gamer nueva?", listOf("120 GB alcanzan de sobra", "250 GB es el estándar actual", "1 TB: los juegos modernos devoran espacio", "Con 64 GB de pendrive se resuelve"), 2, "Entre Windows (~60GB) y juegos de 100-150GB cada uno, un disco de 500GB se asfixia en meses."),
                QuizQuestion("q_storage_10_2", "¿Cuál es la combinación de almacenamiento ideal en costo/beneficio para una PC gamer?", listOf("Solo HDDs de máxima capacidad", "Un NVMe rápido para sistema y juegos + un HDD grande de almacén", "Muchos pendrives USB conectados", "Un único SSD chico sin respaldo"), 1, "El dúo dinámico: velocidad NVMe donde importa, y terabytes baratos HDD para la bodega."),
                QuizQuestion("q_storage_10_3", "Al armar una PC nueva, ¿dónde instalas el sistema operativo?", listOf("En el HDD más grande disponible", "En una tarjeta SD de alta velocidad", "En cualquier unidad, da igual", "En el SSD NVMe más rápido que tengas"), 3, "Windows vive mejor en el trono veloz: cada arranque, actualización y apertura de apps lo agradece."),
                QuizQuestion("q_storage_10_4", "Un solo juego AAA moderno puede ocupar 150 GB. ¿Qué implica al planificar tu compra?", listOf("Que 500 GB se llenan con solo 2 o 3 juegos grandes", "Que hay que comprar menos juegos", "Que conviene bajarlos comprimidos", "Nada: los juegos se guardan en la nube"), 0, "Haz la cuenta antes de comprar: capacidad chica hoy = borrar juegos entre semana para instalar otro."),
                QuizQuestion("q_storage_10_5", "Tu SSD se está llenando. ¿Qué mueves primero al HDD?", listOf("El sistema operativo completo", "Los juegos que estás jugando esta semana", "Los archivos que poco usas: videos viejos, backups, descargas", "El archivo de arranque de Windows"), 2, "Regla del bibliotecario: lo consultado a diario en el estante cercano (SSD); los archivos históricos, al depósito (HDD).")
            )
        )

    )
}

/**
 * Resultado tipado de cargar el progreso (P4.2.2 — protección de partidas).
 * Todos los estados exponen el `PlayerState` resultante — la UI puede leerlo
 * siempre igual; el tipo concreto es solo para decidir si mostrar un aviso.
 */
sealed class PlayerStateLoadResult(val state: PlayerState) {
    /** No existía ningún save primario (primera vez que se abre la app). */
    class Fresh(state: PlayerState) : PlayerStateLoadResult(state)
    /** Primario válido, cargado normalmente (con sus migraciones si aplicaban). */
    class Loaded(state: PlayerState) : PlayerStateLoadResult(state)
    /** Primario corrupto; se recuperó desde `player_state_backup`. */
    class RecoveredFromBackup(state: PlayerState) : PlayerStateLoadResult(state)
    /** Primario Y backup corruptos/ausentes; se reinició a un estado limpio. */
    class ResetAfterCorruption(state: PlayerState) : PlayerStateLoadResult(state)
}

// === Player State (SharedPreferences setup) ===
class GameStateManager(private val context: Context) {
    private val PREFS_NAME = "pc_builder_game_prefs"
    private val KEY_PLAYER_STATE = "player_state"
    private val KEY_PLAYER_STATE_BACKUP = "player_state_backup"
    private val LEGACY_BUILD_FLAG_ID = "build_boot_complete"
    private val CURRENT_SCHEMA_VERSION = 4
    private val WORKSHOP_SLOT_IDS = listOf("slot_1", "slot_2", "slot_3", "slot_4", "slot_5")
    private val DATE_PATTERN = Regex("""^(\d{4})-(\d{2})-(\d{2})$""")

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val playerStateAdapter = moshi.adapter(PlayerState::class.java)

    private fun parsePlayerStateOrNull(json: String?): PlayerState? {
        if (json.isNullOrBlank()) return null
        return try {
            playerStateAdapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Carga con fallback a backup (P4.2.2). Único mecanismo real de carga —
     * `loadState()` delega acá por compatibilidad hacia atrás.
     *
     * primario válido            -> Loaded (con migraciones normales)
     * primario ausente           -> Fresh (nunca hubo save; no es corrupción)
     * primario corrupto + backup válido   -> RecoveredFromBackup, y el backup
     *   se restaura como nuevo primario (escritura directa, SIN tocar backup)
     * primario corrupto + backup inválido -> ResetAfterCorruption, estado
     *   limpio persistido como primario (SIN tocar backup)
     */
    fun loadPlayerState(): PlayerStateLoadResult {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val primaryJson = prefs.getString(KEY_PLAYER_STATE, null)

        val primaryState = parsePlayerStateOrNull(primaryJson)
        if (primaryState != null) {
            return PlayerStateLoadResult.Loaded(migrateLoadedState(primaryState))
        }

        // Primario ausente O corrupto: en ambos casos hay que revisar el backup
        // ANTES de decidir nada — "ausente" no es lo mismo que "nunca hubo
        // progreso" si el backup sí tiene una copia válida.
        if (primaryJson.isNullOrBlank()) {
            Log.w("StateManager", "player_state ausente, verificando backup antes de asumir instalación nueva")
        } else {
            Log.e("StateManager", "player_state primario corrupto, intentando recuperar de backup")
        }
        val backupJson = prefs.getString(KEY_PLAYER_STATE_BACKUP, null)
        val backupState = parsePlayerStateOrNull(backupJson)
        if (backupState != null) {
            val migrated = migrateLoadedState(backupState)
            writePrimaryOnly(migrated) // restaura el backup como nuevo primario, backup intacto
            return PlayerStateLoadResult.RecoveredFromBackup(migrated)
        }

        // Ni primario ni backup tienen NADA (ni siquiera la clave existe): esto
        // es una instalación nueva, no una corrupción.
        if (primaryJson.isNullOrBlank() && backupJson.isNullOrBlank()) {
            return PlayerStateLoadResult.Fresh(PlayerState())
        }

        Log.e("StateManager", "player_state backup tambien corrupto o ausente — reiniciando estado")
        val reset = PlayerState()
        writePrimaryOnly(reset) // backup intacto: no hay nada válido que promover
        return PlayerStateLoadResult.ResetAfterCorruption(reset)
    }

    /** Compatibilidad hacia atrás: delega a [loadPlayerState] y descarta el tipo del resultado. */
    fun loadState(): PlayerState = loadPlayerState().state

    /**
     * Escribe SOLO la clave primaria, sin tocar el backup. Usado exclusivamente
     * por la recuperación/reset de [loadPlayerState] — ahí el backup nunca debe
     * rotar (ya sea porque es la fuente de la recuperación, o porque ambos
     * quedaron corruptos y no hay nada válido que promover).
     */
    private fun writePrimaryOnly(state: PlayerState) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = playerStateAdapter.toJson(state)
        val success = prefs.edit().putString(KEY_PLAYER_STATE, json).commit()
        if (!success) {
            Log.e("StateManager", "Fallo al persistir el estado recuperado/reiniciado")
        }
    }

    /**
     * Centraliza migraciones no destructivas. Nunca renombrar IDs persistidos ni
     * reutilizar completedLessonIds para flags: agregar campos explícitos.
     */
    private fun migrateLoadedState(state: PlayerState): PlayerState {
        var migrated = migrateLegacyFirstBuildFlag(state)
        migrated = sanitizeWorkshopState(migrated)
        if (migrated.schemaVersion < CURRENT_SCHEMA_VERSION) {
            migrated = migrated.copy(schemaVersion = CURRENT_SCHEMA_VERSION)
        }
        return if (migrated != state) persist(state, migrated) else migrated
    }

    /**
     * v4 (P3): un `activeWorkshopContractId` que ya no existe en el catálogo
     * (contrato removido/renombrado en una versión futura hipotética) vuelve a
     * null. IDs en `completedWorkshopContractIds` NO se filtran — se conservan
     * tal cual, aunque el catálogo cambie (histórico de progreso real).
     */
    private fun sanitizeWorkshopState(state: PlayerState): PlayerState {
        val activeId = state.activeWorkshopContractId ?: return state
        return if (WorkshopContractCatalog.findById(activeId) == null) {
            state.copy(activeWorkshopContractId = null)
        } else {
            state
        }
    }

    /**
     * v1.4 y anteriores marcaban la primera PC virtual encendida insertando el id
     * ficticio "build_boot_complete" en completedLessonIds — eso inflaba hitos de
     * MilestoneCondition.LESSONS_COMPLETED con una "lección" que nunca existió.
     * Migra ese estado a `hasBuiltFirstPc` y limpia el id, sin tocar el resto del
     * progreso ni volver a pagar el bono (ya se cobró cuando se ganó la primera vez).
     */
    private fun migrateLegacyFirstBuildFlag(state: PlayerState): PlayerState {
        if (LEGACY_BUILD_FLAG_ID !in state.completedLessonIds) return state
        return state.copy(
            completedLessonIds = state.completedLessonIds - LEGACY_BUILD_FLAG_ID,
            hasBuiltFirstPc = true
        )
    }

    /**
     * Seam SOLO para tests: fuerza que el próximo/los próximos `commit()` de
     * [tryPersist] fallen, sin tocar ningún call site de producción. Android/
     * Robolectric no ofrecen forma de simular una falla real de I/O en
     * `SharedPreferences.Editor.commit()` (el shadow de Robolectric siempre
     * devuelve `true`), así que esto es lo mínimo necesario para probar el
     * contrato "si falla, no avanzar" sin ampliar la superficie pública real.
     */
    internal var forceCommitFailureForTests: Boolean = false

    /**
     * Guardado seguro (P4.2.2). Antes de pisar el primario, el primario ACTUAL
     * (si es JSON válido) pasa a ser el nuevo backup — nunca se promueve JSON
     * inválido/inexistente a backup. Primario y backup se escriben en el MISMO
     * `Editor.commit()` (síncrono, no `apply()`): o se persisten juntos, o el
     * intento falla junto y ninguno de los dos queda con basura a medio escribir.
     *
     * Devuelve `true`/`false` según si el commit tuvo éxito — [persist] y
     * [persistOrNull] son los puntos de entrada reales que usan los mutadores;
     * ambos honran el contrato "si falla, no avanzar" cada uno a su manera.
     */
    private fun tryPersist(candidate: PlayerState): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val candidateJson = playerStateAdapter.toJson(candidate)
        val currentPrimaryJson = prefs.getString(KEY_PLAYER_STATE, null)
        val currentPrimaryValid = parsePlayerStateOrNull(currentPrimaryJson) != null

        val editor = prefs.edit().putString(KEY_PLAYER_STATE, candidateJson)
        if (currentPrimaryValid) {
            editor.putString(KEY_PLAYER_STATE_BACKUP, currentPrimaryJson)
        }
        val success = if (forceCommitFailureForTests) false else editor.commit()
        if (!success) {
            Log.e("StateManager", "Fallo al commitear player_state (primario+backup)")
        }
        return success
    }

    /**
     * Transición `previous -> candidate -> resultado persistido`. Si el commit
     * falla, retorna `previous`: el estado EFECTIVO del juego nunca avanza a
     * un candidato que no llegó a disco. Usado por los mutadores que devuelven
     * `PlayerState` directamente.
     */
    private fun persist(previous: PlayerState, candidate: PlayerState): PlayerState =
        if (tryPersist(candidate)) candidate else previous

    /**
     * Igual que [persist], pero para mutadores que devuelven un resultado
     * propio (`Pair`, resultado sellado) en vez de `PlayerState` — cada uno
     * mapea el `null` de fallo a su propio "no se pudo" (ej. `Rejected`).
     */
    private fun persistOrNull(previous: PlayerState, candidate: PlayerState): PlayerState? =
        if (tryPersist(candidate)) candidate else null
    
    /**
     * Racha diaria (P4.2.3) — persiste el resultado de [computeStreakState].
     */
    fun updateStreak(state: PlayerState, todayStr: String): PlayerState {
        val newState = computeStreakState(state, todayStr)
        return if (newState == state) state else persist(state, newState)
    }

    /**
     * Cálculo PURO de la racha diaria — sin efectos secundarios, no persiste.
     * Existe como función separada para que `GameViewModel.init` pueda aplicar
     * la MISMA regla en memoria sin disparar un save (ver P4.2.2: justo tras
     * `RecoveredFromBackup`/`ResetAfterCorruption` no se debe rotar el backup
     * recién restaurado).
     *
     * Compara `lastPlayDate`/`todayStr` como fechas CALENDARIO `yyyy-MM-dd`
     * (día completo, sin horas ni timezone/DST) vía [epochDayOrNull] — nunca
     * como timestamps ni con `Date`/`Calendar` (evita el bug clásico de
     * "medianoche + DST" corriendo la racha un día).
     *
     * Reglas:
     *  - `lastPlayDate` vacío/inválido -> racha = 1 (primer inicio o dato corrupto)
     *  - `todayStr` inválido -> racha = 1 (no hay fecha real con la que comparar)
     *  - mismo día calendario -> sin cambios (mismo `state`)
     *  - día calendario siguiente exacto -> racha + 1
     *  - cualquier otro caso (reloj atrasado, o gap > 1 día) -> racha = 1
     */
    fun computeStreakState(state: PlayerState, todayStr: String): PlayerState {
        val lastEpochDay = epochDayOrNull(state.lastPlayDate)
        if (lastEpochDay == null) {
            return if (state.lastPlayDate == todayStr) state
                   else state.copy(currentStreak = 1, lastPlayDate = todayStr)
        }
        val todayEpochDay = epochDayOrNull(todayStr)
            ?: return state.copy(currentStreak = 1, lastPlayDate = todayStr)

        return when (todayEpochDay - lastEpochDay) {
            0L -> state
            1L -> state.copy(currentStreak = state.currentStreak + 1, lastPlayDate = todayStr)
            else -> state.copy(currentStreak = 1, lastPlayDate = todayStr) // atrás o gap > 1 día
        }
    }

    /**
     * Parsea una fecha `yyyy-MM-dd` estricta a un número de día ordinal
     * (días desde una época fija, algoritmo de Howard Hinnant — proleptic
     * Gregorian, aritmética entera pura). `null` si el formato o el
     * calendario (mes/día fuera de rango, día inexistente en ese mes) son
     * inválidos. Deliberadamente NO usa `SimpleDateFormat`/`Calendar`/`Date`
     * para esto: son sensibles a timezone/DST del dispositivo, justo lo que
     * este cálculo tiene que evitar.
     */
    private fun epochDayOrNull(dateStr: String): Long? {
        val match = DATE_PATTERN.matchEntire(dateStr) ?: return null
        val (yStr, mStr, dStr) = match.destructured
        val year = yStr.toInt()
        val month = mStr.toInt()
        val day = dStr.toInt()
        if (month !in 1..12) return null
        if (day !in 1..daysInMonth(year, month)) return null
        return daysFromCivil(year, month, day)
    }

    private fun isLeapYear(year: Int): Boolean = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

    private fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    /** days_from_civil (Howard Hinnant) — https://howardhinnant.github.io/date_algorithms.html */
    private fun daysFromCivil(y: Int, m: Int, d: Int): Long {
        val yAdj = if (m <= 2) y - 1 else y
        val era = (if (yAdj >= 0) yAdj else yAdj - 399) / 400
        val yoe = yAdj - era * 400
        val doy = (153 * (if (m > 2) m - 3 else m + 9) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era.toLong() * 146097L + doe.toLong() - 719468L
    }

    fun resetProgress(previous: PlayerState): PlayerState {
        val s = PlayerState()
        return persist(previous, s)
    }

    fun completeLesson(state: PlayerState, lessonId: String): PlayerState {
        val s = state.copy(completedLessonIds = state.completedLessonIds + lessonId)
        return persist(state, s)
    }

    /**
     * Applies the full outcome of a passed lesson in one atomic save:
     * completion mark + gold/XP + best-stars record + component drop + daily-bonus stamp.
     * Migration-safe: older saves without lessonStars get the Moshi default (empty map).
     */
    fun applyLessonRewards(
        state: PlayerState,
        lessonId: String,
        gold: Int,
        xp: Int,
        todayStr: String,
        stars: Int
    ): PlayerState {
        val bestStars = maxOf(stars, state.lessonStars[lessonId] ?: 0)
        val s = state.copy(
            completedLessonIds = state.completedLessonIds + lessonId,
            gold = state.gold + gold,
            xp = state.xp + xp,
            lastDailyBonusDate = todayStr,
            lessonStars = state.lessonStars + (lessonId to bestStars)
        )
        return persist(state, s)
    }

    /** XP de consolación al fallar un nivel (sin completar, sin oro, sin drop). */
    fun applyFailConsolation(state: PlayerState, xp: Int): PlayerState {
        val s = state.copy(xp = state.xp + xp)
        return persist(state, s)
    }

    /**
     * Concede el premio de módulo completo de forma idempotente: marca el módulo
     * en claimedModuleRewards y añade la pieza al stock en un único save.
     * Si el módulo ya fue reclamado, devuelve el estado sin cambios.
     */
    /**
     * Resuelve un caso de Diagnóstico Técnico de forma idempotente: paga oro/XP
     * SOLO la primera vez (marca el id en completedTriageTicketIds). Repetirlo no
     * vuelve a pagar — un doble click no puede duplicar recompensa porque esta
     * función es la única puerta de pago y chequea el set antes de sumar nada.
     */
    fun resolveTriageTicket(state: PlayerState, ticketId: String, rewardGold: Int, rewardXp: Int): PlayerState {
        if (ticketId in state.completedTriageTicketIds) return state
        val s = state.copy(
            completedTriageTicketIds = state.completedTriageTicketIds + ticketId,
            gold = state.gold + rewardGold,
            xp = state.xp + rewardXp
        )
        return persist(state, s)
    }

    fun grantModuleReward(state: PlayerState, moduleNumber: Int, componentId: String?): PlayerState {
        if (state.claimedModuleRewards.contains(moduleNumber)) return state
        val s = state.copy(
            claimedModuleRewards = state.claimedModuleRewards + moduleNumber,
            inventoryItemIds = if (componentId != null) state.inventoryItemIds + componentId else state.inventoryItemIds
        )
        return persist(state, s)
    }

    /**
     * Concede un lote de hitos de forma idempotente: cada hito se marca en
     * claimedMilestones y aplica su reward (oro/xp/componente). Los ya reclamados
     * se ignoran. Todo en un único save atómico.
     */
    fun grantMilestones(state: PlayerState, awards: List<MilestoneAward>): PlayerState {
        var gold = 0
        var xp = 0
        val newIds = mutableListOf<String>()
        val newClaimed = state.claimedMilestones.toMutableSet()
        val newInventory = state.inventoryItemIds.toMutableList()
        awards.forEach { award ->
            if (newClaimed.add(award.milestone.id)) {
                gold += award.milestone.reward.gold
                xp += award.milestone.reward.xp
                award.milestone.reward.componentId?.let { newInventory.add(it) }
            }
        }
        if (gold == 0 && xp == 0 && newClaimed.size == state.claimedMilestones.size) return state
        val s = state.copy(
            gold = state.gold + gold,
            xp = state.xp + xp,
            claimedMilestones = newClaimed,
            inventoryItemIds = newInventory
        )
        return persist(state, s)
    }

    fun addXpAndGold(state: PlayerState, addedXp: Int, addedGold: Int): PlayerState {
        val s = state.copy(xp = state.xp + addedXp, gold = state.gold + addedGold)
        return persist(state, s)
    }

    /**
     * Bono único de "primera PC virtual encendida". Idempotente vía hasBuiltFirstPc
     * (reemplaza el viejo hack de completedLessonIds). Si ya se reclamó, no-op.
     */
    fun grantFirstPcBuildBonus(state: PlayerState, addedXp: Int, addedGold: Int): PlayerState {
        if (state.hasBuiltFirstPc) return state
        val s = state.copy(hasBuiltFirstPc = true, xp = state.xp + addedXp, gold = state.gold + addedGold)
        return persist(state, s)
    }
    
    /**
     * Compra de cofre. Precio único: RewardRules.CHEST_PRICE (misma fuente que
     * muestra la UI y valida el ViewModel). Invariantes:
     *  - saldo >= precio -> éxito, saldo final = inicial - precio, 1 ítem al stock
     *  - saldo <  precio -> null, saldo intacto, inventario intacto
     *  - claimsRemaining > 0 -> el cofre es gratis y consume un claim
     *    (mecánica dormida: hoy nada otorga claims, pero el contrato queda cerrado)
     * La compra y la entrega ocurren en un único save atómico: no puede cobrarse
     * sin entregar ni entregarse dos veces por la misma llamada.
     *
     * Qué pieza sale: HardwareCatalog.pickRewardItem con gating por nivel del
     * jugador (RewardRules.chestTierWeights) — nunca uniforme sobre todo el
     * catálogo. `random` es inyectable para tests deterministas.
     */
    fun openChest(state: PlayerState, random: Random = Random.Default): Pair<PlayerState, HardwareItem>? {
        val hasFreeClaim = state.claimsRemaining > 0
        val price = if (hasFreeClaim) 0 else RewardRules.CHEST_PRICE
        if (state.gold < price) return null
        val item = HardwareCatalog.pickRewardItem(
            level = state.level,
            eligible = HardwareCatalog::eligibleForChestReward,
            random = random
        )
        val s = state.copy(
            gold = state.gold - price,
            claimsRemaining = if (hasFreeClaim) state.claimsRemaining - 1 else state.claimsRemaining,
            inventoryItemIds = state.inventoryItemIds + item.id
        )
        val persisted = persistOrNull(state, s) ?: return null
        return Pair(persisted, item)
    }

    /**
     * Venta de duplicados (P4). SIEMPRE conserva 1 copia — si `sellAll=false`
     * vende exactamente 1 unidad excedente; si `sellAll=true` vende TODO el
     * excedente de una vez. Revalida cantidad/precio y acredita oro en una
     * única escritura atómica (nunca doble acreditación, nunca vende la última
     * copia ni deja saldo negativo — solo suma oro).
     */
    fun sellDuplicateComponents(state: PlayerState, itemId: String, sellAll: Boolean): SellDuplicatesOutcome {
        val item = HardwareCatalog.getItem(itemId) ?: return SellDuplicatesOutcome.Rejected
        val owned = state.inventoryItemIds.count { it == itemId }
        if (owned <= 1) return SellDuplicatesOutcome.Rejected // nunca vender la última copia
        val sellableQuantity = owned - 1
        val quantity = if (sellAll) sellableQuantity else 1
        val unitPrice = RewardRules.sellPrice(item.tier)
        val goldEarned = unitPrice * quantity

        val remaining = state.inventoryItemIds.toMutableList()
        repeat(quantity) { remaining.remove(itemId) }
        val s = state.copy(gold = state.gold + goldEarned, inventoryItemIds = remaining)
        val persisted = persistOrNull(state, s) ?: return SellDuplicatesOutcome.Rejected
        return SellDuplicatesOutcome.Sold(persisted, itemId, quantity, goldEarned)
    }

    fun saveAssembledComponent(state: PlayerState, type: ComponentType, itemId: String?): PlayerState {
       val newMap = state.assembledPcIds.toMutableMap()
       if (itemId == null) {
           newMap.remove(type.name)
       } else {
           newMap[type.name] = itemId
       }
       val s = state.copy(assembledPcIds = newMap)
       return persist(state, s)
    }

    // ============ Taller con Propósito — Encargos de Abso (P3) ============

    /**
     * Selecciona el encargo activo. `null` desactiva. Un contrato bloqueado
     * (nivel/prerrequisito no cumplidos) o inexistente NUNCA puede activarse,
     * ni siquiera llamando esta función directamente — se revalida acá adentro,
     * no solo en la UI.
     */
    fun selectWorkshopContract(state: PlayerState, contractId: String?): PlayerState {
        if (contractId == null) {
            if (state.activeWorkshopContractId == null) return state
            val s = state.copy(activeWorkshopContractId = null)
            return persist(state, s)
        }
        val contract = WorkshopContractCatalog.findById(contractId) ?: return state
        if (!WorkshopContractEngine.isUnlocked(contract, state)) return state
        if (state.activeWorkshopContractId == contractId) return state
        val s = state.copy(activeWorkshopContractId = contractId)
        return persist(state, s)
    }

    /**
     * Operación transaccional única de entrega (P4). Revalida TODO desde cero
     * (encargo existe, desbloqueado, build cumple, inventario tiene stock real
     * de cada pieza instalada) y, si todo pasa, en una sola escritura:
     *  - paga 100% la primera vez, 70% (floor) las repeticiones;
     *  - retira exactamente 1 unidad de CADA pieza instalada (duplicados y
     *    piezas no usadas en el armado quedan intactos);
     *  - vacía `assembledPcIds` y cierra el pedido activo;
     *  - guarda el snapshot como récord SOLO si supera estrictamente al actual.
     * Ante cualquier rechazo NO toca oro/xp/inventario/progreso/armado.
     */
    fun deliverWorkshopContract(
        state: PlayerState,
        contractId: String,
        components: Map<ComponentType, HardwareItem?>,
        compatibility: CompatibilityResult
    ): WorkshopDeliveryOutcome {
        val contract = WorkshopContractCatalog.findById(contractId)
            ?: return WorkshopDeliveryOutcome.Rejected(WorkshopRejectionReason.CONTRACT_NOT_FOUND, null)
        if (!WorkshopContractEngine.isUnlocked(contract, state)) {
            return WorkshopDeliveryOutcome.Rejected(WorkshopRejectionReason.CONTRACT_LOCKED, null)
        }

        val evaluation = WorkshopContractEngine.evaluate(contract, components, compatibility)
        if (!evaluation.satisfied) {
            return WorkshopDeliveryOutcome.Rejected(WorkshopRejectionReason.REQUIREMENTS_NOT_MET, evaluation)
        }

        // Defensa: el armado dice tener estas piezas, pero confirmamos que el
        // inventario realmente las tiene en stock (nunca confiar ciegamente en assembledPcIds).
        val installedIds = components.values.filterNotNull().map { it.id }
        val stockCounts = state.inventoryItemIds.groupingBy { it }.eachCount()
        val neededCounts = installedIds.groupingBy { it }.eachCount()
        val hasStockForAll = neededCounts.all { (id, needed) -> (stockCounts[id] ?: 0) >= needed }
        if (!hasStockForAll) {
            return WorkshopDeliveryOutcome.Rejected(WorkshopRejectionReason.INVENTORY_MISMATCH, evaluation)
        }

        val remainingInventory = state.inventoryItemIds.toMutableList()
        installedIds.forEach { id -> remainingInventory.remove(id) } // quita solo 1 ocurrencia por pieza

        val wasFirstDelivery = contractId !in state.completedWorkshopContractIds
        val multiplier = if (wasFirstDelivery) 1.0 else RewardRules.REPEAT_CONTRACT_REWARD_MULTIPLIER
        val goldAwarded = (contract.reward.gold * multiplier).toInt()
        val xpAwarded = (contract.reward.xp * multiplier).toInt()

        val snapshot = BuildSnapshot(
            componentIds = state.assembledPcIds,
            score = compatibility.performanceScore,
            totalValue = WorkshopContractEngine.totalValue(components),
            powerConsumption = compatibility.calculatedPowerNeeded,
            warningsCount = compatibility.warnings.size
        )
        val recordScoreBefore = state.bestWorkshopBuild?.score ?: -1
        val isNewRecord = snapshot.score > recordScoreBefore

        val s = state.copy(
            gold = state.gold + goldAwarded,
            xp = state.xp + xpAwarded,
            inventoryItemIds = remainingInventory,
            assembledPcIds = emptyMap(),
            activeWorkshopContractId = null,
            completedWorkshopContractIds = if (wasFirstDelivery) {
                state.completedWorkshopContractIds + contractId
            } else {
                state.completedWorkshopContractIds
            },
            bestWorkshopBuild = if (isNewRecord) snapshot else state.bestWorkshopBuild
        )
        val persisted = persistOrNull(state, s)
            ?: return WorkshopDeliveryOutcome.Rejected(WorkshopRejectionReason.PERSISTENCE_FAILED, evaluation)

        return WorkshopDeliveryOutcome.Delivered(
            state = persisted,
            contract = contract,
            goldAwarded = goldAwarded,
            xpAwarded = xpAwarded,
            wasFirstDelivery = wasFirstDelivery,
            consumedComponentIds = components.mapNotNull { (type, item) -> item?.let { type to it.id } }.toMap(),
            snapshot = snapshot,
            isNewRecord = isNewRecord
        )
    }

    /** Normaliza nombre de slot: recorta a 24, vacío/blanco cae a "Build N". */
    private fun normalizedSlotName(rawName: String, slotId: String): String {
        val slotIndex = (WORKSHOP_SLOT_IDS.indexOf(slotId) + 1).coerceAtLeast(1)
        val trimmed = rawName.trim().take(24)
        return trimmed.ifEmpty { "Build $slotIndex" }
    }

    /** Guarda/reemplaza el snapshot de un slot fijo (`slot_1`..`slot_5`). */
    fun saveWorkshopBuildSlot(state: PlayerState, slotId: String, rawName: String, snapshot: BuildSnapshot): PlayerState {
        if (slotId !in WORKSHOP_SLOT_IDS) return state
        val name = normalizedSlotName(rawName, slotId)
        val s = state.copy(
            savedWorkshopBuilds = state.savedWorkshopBuilds + (slotId to SavedWorkshopBuild(name, snapshot))
        )
        return persist(state, s)
    }

    /** Renombra un slot existente sin tocar su snapshot. */
    fun renameWorkshopBuildSlot(state: PlayerState, slotId: String, rawName: String): PlayerState {
        val existing = state.savedWorkshopBuilds[slotId] ?: return state
        val name = normalizedSlotName(rawName, slotId)
        val s = state.copy(savedWorkshopBuilds = state.savedWorkshopBuilds + (slotId to existing.copy(name = name)))
        return persist(state, s)
    }

    fun deleteWorkshopBuildSlot(state: PlayerState, slotId: String): PlayerState {
        if (slotId !in state.savedWorkshopBuilds) return state
        val s = state.copy(savedWorkshopBuilds = state.savedWorkshopBuilds - slotId)
        return persist(state, s)
    }

    /**
     * Carga un slot guardado reemplazando `assembledPcIds` en una única escritura.
     * Devuelve `null` (SIN tocar el estado) si el slot no existe o si alguna
     * pieza guardada ya no existe en el catálogo o ya no está en el inventario
     * del jugador — nunca carga una build con piezas fantasma.
     */
    fun loadWorkshopBuildSlot(state: PlayerState, slotId: String): PlayerState? {
        val saved = state.savedWorkshopBuilds[slotId] ?: return null
        val piecesStillOwned = saved.snapshot.componentIds.values.all { id ->
            HardwareCatalog.getItem(id) != null && id in state.inventoryItemIds
        }
        if (!piecesStillOwned) return null
        val s = state.copy(assembledPcIds = saved.snapshot.componentIds)
        return persistOrNull(state, s)
    }
}
