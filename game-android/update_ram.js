// HISTORICO -- NO AUTORITATIVO (P4.2.5)
// Script de un solo uso, usado durante el desarrollo temprano para generar/parchear
// el curriculum de lecciones directamente en GameState.kt. El contenido real de las
// lecciones vive editado a mano en:
//   app/src/main/java/com/example/data/GameState.kt (GameCurriculum)
// NO ejecutar este script contra el GameState.kt actual -- sobreescribiria ediciones
// manuales posteriores. Se conserva solo como referencia historica de como se genero
// el contenido inicial.

const ramLessons = `
        // --- CATEGORÍA 4: RAM (10 Lecciones) ---
        LessonModule(
            id = "lesson_4_ram_1",
            title = "RAM: Introducción",
            subtitle = "Lección 1: La mesa de trabajo",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_1",
                    questionText = "La función principal de la Memoria RAM dentro de la PC es:",
                    options = listOf(
                        "Almacenar tus fotos, música y Windows para siempre, incluso apagada.",
                        "Enfriar al CPU usando la energía estática que guarda temporalmente.",
                        "Actuar como la mesa de trabajo súper rápida, donde la CPU coloca temporalmente todos los datos de los programas que tienes AHORA MISM0 abiertos.",
                        "Proyectar gráficos hiper realistas."
                    ),
                    correctIndex = 2,
                    explanation = "La RAM mantiene datos listos para el CPU. Sin RAM, el procesador tendría que buscar todo en tu lento disco duro y funcionarías a pedales."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_2",
            title = "RAM: Volatilidad",
            subtitle = "Lección 2: Si lo apagas, lo pierdes",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_2",
                    questionText = "¿Qué pasa fisiológicamente con todo el contenido interno almacenado en los módulos de tu memoria RAM al desconectar la PC de la luz eléctrica?",
                    options = listOf(
                        "Se resguarda automáticamente en una pequeña batería de reloj interna de la placa.",
                        "Se elimina 100% al instante. La RAM es MEmoria Volátil y obligatoriamente requiere electricidad constante para mantener vivos los 0s y 1s.",
                        "Se corrompe parcialmente pero logras salvar los textos en caché de Chrome.",
                        "Sufren hiper-condensación magnética global."
                    ),
                    correctIndex = 1,
                    explanation = "La memoria RAM no guarda nada tras el apagado; al encender tu equipo empieza completamente limpia y se vuelve a llenar con tu Sistema Operativo."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_3",
            title = "RAM: Frecuencia (MHz)",
            subtitle = "Lección 3: La velocidad de latidos",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_3",
                    questionText = "¿Si compras un espectacular módulo RAM etiquetado como súper veloz a 6000MHz, qué está indicando ese gran número frente a una baja de 3200MHz?",
                    options = listOf(
                        "Los hilos metálicos amarillos interiores que tiene pegados el disco.",
                        "La cantidad de luz brillante que irradia pura por milisegundo al ojo humano frontal general absoluto denso.",
                        "Su altísima Frecuencia. Indica cuántos millones de ciclos de lectura/escritura por segundo realiza. A mayor número, más violentamente rápido es el transporte de datos al CPU.",
                        "La medida de volumen puro físico estático absoluto base actual normal grueso de latón de la caja completa general total de aluminio duro."
                    ),
                    correctIndex = 2,
                    explanation = "A más Hertz (MHz - MT/s), más rápido fluye la información. Pero recuerda que también depende enormemente de las latencias asociadas."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_4",
            title = "RAM: Latencia (CL)",
            subtitle = "Lección 4: El tiempo del reloj maestro",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_4",
                    questionText = "¿En las características de una memoria RAM, qué te dice una misteriosa sigla como 'CL30' o 'CL40' (CAS Latency)?",
                    options = listOf(
                        "El número de ventiladores compatibles puros base a lo superior duro absoluto.",
                        "Es la latencia de respuesta; Representa cuántos ciclos de reloj se tarda internamente la memoria desde que se le pide un dato hasta que realmente lo comienza a entregar. (Y aquí, números MENORES = Mejores/Más rápido).",
                        "Los chips lógicos por milímetro cuadrado superior global densos densitos masivos generales normales duros de placa fuerte densa ancha gorda grande grande suprema de tamaño duro grande pura fuerte total extremo absoluta potente alta mayor superior.",
                        "El nivel de daño masivo total."
                    ),
                    correctIndex = 1,
                    explanation = "En las frecuencias (MHz), más alto es rápido. ¡Pero en la Latencia (CL), los números más peques dictan rapidez de reacción! CL30 es vastamente más alerta y veloz que un CL40 perezoso."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_5",
            title = "RAM: Dual Channel",
            subtitle = "Lección 5: Nunca camines solo",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_5",
                    questionText = "¿Teniendo la misma capacidad de 16GB, por qué el mundo implora furiosamente instándote de rodillas jamás usar un (1) sólo módulo 'palo' de RAM solitario único de 16GB frente a elegir armarlo mejor con dos (2) barritas gemelas exactas idénticas perfectas puras de 8GB cada una?",
                    options = listOf(
                        "Doble RAM da doble cantidad de colores y luce genial total.",
                        "Por el Dual Channel: al poner dos memorias en ranuras específicas, literalmente duplicas al hiper doble el 'ancho de banda vial de comunicación' de los datos hacia la CPU, evitando tirones en juegos.",
                        "Se desgasta y rompe más lento base global densa fina base.",
                        "Es simplemente tradición ancestral."
                    ),
                    correctIndex = 1,
                    explanation = "El Dual Channel es ley de vida tecnológica; con dos módulos dividiendo la carga simétrica activas 128 Bits de ancho vial. Usar Single Channel colgará muchísimo el rendimiento neto en tus software pesados y FPS totales netos al no dar la talla y flujo base denso actual."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_6",
            title = "RAM: Generaciones DDR",
            subtitle = "Lección 6: Evolución electrónica",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_6",
                    questionText = "¿Es matemáticamente o físicamente viable usar un poco de fuerza de herrero para embutir RAM de la generación nueva y veloz DDR5 en un equipo que solo usaba tarjetas placas madres exclusivas diseño base puro viejo general base normal DDR4?",
                    options = listOf(
                        "Si el martillo es de goma no pasa nada.",
                        "No, es la estupidez más mortal del ensamblador: las generaciones DDR (3, 4, 5) varían el notch (la muesca física) y el voltaje de pines para hacerlas físicamente y puramente electrónicamente enchufables imposibles incompatibles de usar, reventarías ambas cosas a pedazos letales eléctricos.",
                        "Instalando los drivers genéricos universales primero de CD a la Placa dura sí va densa base normal global rápida veloz lenta y regular pura normal mayor base lenta.",
                        "El sistema de la BIOS la recorta en ancho mágico grueso."
                    ),
                    correctIndex = 1,
                    explanation = "Jamás. Jamás fuerces componentes DDR, las guías no cazan a propósito para prevenir tu seguro y trágico incendio eléctrico inminente."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_7",
            title = "RAM: Factores de Forma",
            subtitle = "Lección 7: DIMM vs SO-DIMM",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_7",
                    questionText = "¿Si compras un paquete excelente veloz mágico masivo de memoria RAM catalogado fuertemente grueso rotulado denso grande puro rotulado general total llamado 'SO-DIMM', a qué tipo de equipo base de máquina grande pesada se lo estas intentando inútilmente emparejar mal?",
                    options = listOf(
                        "Equipos Portátiles Laptops o mini-PCs. El SO-DIMM son las miniaturizadas chiquitas. Las PCs normales de escritorio usan las largas y altas formato DIMM absoluto normales densas.",
                        "Una nave aeroespacial profunda absoluta.",
                        "Tarjetas gráficas para expandir su VRAM soldándolas calientes con Estaño denso grueso pesado rápido fuerte mayor intenso global duro total puro general alto.",
                        "Discos duros HDD"
                    ),
                    correctIndex = 0,
                    explanation = "Regla enorme: 'DIMM' son los tradicionales palos de memoria PC torre de escritorio, mientras 'SO-DIMM' son plaquitas diminutas de laptops, no son intercambiables de ranura."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_8",
            title = "RAM: Perfiles Automáticos",
            subtitle = "Lección 8: Despertando los mega hz puros",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_8",
                    questionText = "El inmenso error número 1 al instalar memorias rápidas es no adentrarse a la configuración BIOS/UEFI de la placa en el inicio ¿Para activar qué gran salvadora tecnología oculta básica absoluta global mundial famosísima general base?",
                    options = listOf(
                        "El botón de Turbo extremo letal destructivo rojo del frente absoluto normal total base puro grueso superior total mágico de magia pura denso oscuro absoluto genio.",
                        "Activar el perfil automatizado rápido 'XMP' (Intel) o 'EXPO' (AMD). Al activarlo, destrabas que las memorias puedan saltar de sus lentos frenados protegidos 4800MHz base inicial automático, al pleno hiper veloz violento hermoso y deseado 6000MHz por el que verdaderamente desembolsaste plata fina cara dura potente fuerte.",
                        "Desactivar puertos USB delanteros para lograr puro voltaje interno pesado global de carga lenta regular fina extrema absoluta general brutal pesado general global pura.",
                        "La aceleración de mouse RGB masivo total denso global pura luz fina absoluto intenso."
                    ),
                    correctIndex = 1,
                    explanation = "Todo entusiasta sabe que pagas por el XMP/EXPO, enciéndelo o estarás perdiendo inmenso rendimiento gratuito."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_9",
            title = "RAM: Necesidad de volumen (Capacidad)",
            subtitle = "Lección 9: ¿Cuánto necesitas para vivir?",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_9",
                    questionText = "En el ecosistema complejo actual gaming de este año para juegos fortísimos pesados masivos enormes carísimos grandísimos, ¿Por qué 8GB se considera algo 'completamente obsoleto asfixiante pobre ofimatico ofimático'?",
                    options = listOf(
                        "Con 8 GB te sobran 7GB siempre.",
                        "El mero sistema puro operativo Windows grueso general ya en su fondo traga y come como base base de 3 a 5GB libres él solo libre. Un juego demandante exigirá usar brutales 10 a 16GB; Dejarte asfixiado en 8 causará tirones constantes al agotar todo el recurso obligando a pagar en tiempos tu vida valiosa esperando pura traba lagueo base denso trabado global colapso. Pégate a los famosos 16 o ya 32GB mínimo recomendado vida actual general fluida suave bella libre.",
                        "El sistema de internet general gasta 6 GB al iniciarlo nomás abriendo Google Chrome y rompe hardware masivo letal fatal general absoluto destructores.",
                        "Depende netamente cuanta memoria virtual sumas."
                    ),
                    correctIndex = 1,
                    explanation = "8GB es para navegar ligeramente; el estándar sólido general actual para tareas serias y gaming sin tropiezos colapsos letales absolutos es un base intocable firme de 16GB mínimos absolutos."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_4_ram_10",
            title = "RAM: Tecnologías Extra",
            subtitle = "Lección 10: VRAM, Caché L3 y RAM. Diferencias",
            moduleNumber = 4,
            questions = listOf(
                QuizQuestion(
                    id = "q_ram_10",
                    questionText = "¿Cuál es la clara distinción a groso nivel pura jerarquía entre memoria caché L3 (dentro del chip de tu CPU grandote), RAM (Sistema del chasis) y VRAM (Hija y devota de la gráfica externa gruesa pesada global)?",
                    options = listOf(
                        "Las 3 valen lo mismo y son físicamente la misma materia sin diferencias a fin de cuentas. Todo memoria se usa igual para cualquier trabajo al rato corto ligero total rápido base general veloz natural normal general puro ordinarios y habitual.",
                        "Caché L3 es pequeñísima pero es la más astronómica y brutalmente rápida al estar ya pegada al lado del corazón del procesador central interno base. RAM es inmensa gigante con velocidad buena media central para los apps generales software general tuyo. Y VRAM está apartadísima soldada lejos en la grafica, solo le interesan texturas del 3D.",
                        "Todo se reemplaza al día final y absoluto base global general grande pesado fuerte duro extremo bruto potente inmenso general profundo largo puro.",
                        "El color y marca son la respuesta fundamental rápida global veloz y general pura base normal densa."
                    ),
                    correctIndex = 1,
                    explanation = "La jerarquía es: Caché (Mínima y Pegada a la CPU), RAM (Gigante), VRAM (Aparte y reina visual)."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
`;

const fs = require("fs");
let content = fs.readFileSync("app/src/main/java/com/example/data/GameState.kt", "utf-8");

// Remove the old lesson_6_ram block and replace it
const ramRegex = /[\s]*\/\/ --- MÓDULO 6: RAM ---[\s]*LessonModule\([\s\S]*?id = "lesson_6_ram"[\s\S]*?xpReward = 80\n        \),/;

if (content.match(ramRegex)) {
    content = content.replace(ramRegex, ramLessons);
    fs.writeFileSync("app/src/main/java/com/example/data/GameState.kt", content);
    console.log("RAM Updated and inserted!");
} else {
    console.log("Could not find the RAM lesson to replace. Ensure regex matches.");
}
