// HISTORICO -- NO AUTORITATIVO (P4.2.5)
// Script de un solo uso, usado durante el desarrollo temprano para generar/parchear
// el curriculum de lecciones directamente en GameState.kt. El contenido real de las
// lecciones vive editado a mano en:
//   app/src/main/java/com/example/data/GameState.kt (GameCurriculum)
// NO ejecutar este script contra el GameState.kt actual -- sobreescribiria ediciones
// manuales posteriores. Se conserva solo como referencia historica de como se genero
// el contenido inicial.

const storageLessons = `
        // --- CATEGORÍA 5: ALMACENAMIENTO (10 Lecciones) ---
        LessonModule(
            id = "lesson_5_hdd_1",
            title = "Almacenamiento: Introducción",
            subtitle = "Lección 1: La biblioteca permanente",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_1",
                    questionText = "A diferencia de la RAM (Mesa de trabajo), los discos de almacenamiento cumplen la función de:",
                    options = listOf(
                        "Destruir datos una vez procesados y leídos.",
                        "Guardar de manera permanente todos tus archivos, juegos y Sistema Operativo para que no se pierdan al cortar la electricidad.",
                        "Mandar la imagen directo a la pantalla vía wifi general pura.",
                        "Enfriar la temperatura a base rotacional general absoluta base natural pura."
                    ),
                    correctIndex = 1,
                    explanation = "Son tu bóveda de datos infinita y segura a prueba de cortes eléctricos."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_2",
            title = "Almacenamiento: Disco Duro (HDD)",
            subtitle = "Lección 2: Platos magnéticos",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_2",
                    questionText = "¿Por qué un clásico 'Disco Duro' (HDD) hace ruido físico al buscar datos y es tan lento en el año actual?",
                    options = listOf(
                        "Porque le agregan parlantes decorativos de sonido base.",
                        "Porque tiene en su interior pesados platos metálicos literales girando a miles de RPM y una aguja mecánica física moviéndose para rallar la info magnética.",
                        "Porque quema energía estallando transistores en polvo.",
                        "Es solo la RAM ajustándose a presión base pura base."
                    ),
                    correctIndex = 1,
                    explanation = "Son pura mecánica. Tienen partes móviles, por ello se limitan físicamente a su velocidad de rotación (5400 o 7200 RPM) y sufren terriblemente por impacto físico puro masivo letal."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_3",
            title = "Almacenamiento: Estado Sólido (SSD)",
            subtitle = "Lección 3: Magia flash e instantánea",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_3",
                    questionText = "¿Qué diferencia milagrosa fundamental general introduce un Disco de Estado Sólido (SSD) sobre los viejos mecánicos (HDD)?",
                    options = listOf(
                        "Carece totalmente de agujas y motor rotativo al usar únicamente chips de memoria flash, logrando un silencio letal absoluto seguro rudo grueso rápido brutal y una velocidad violenta instantánea ultra extrema.",
                        "Tienen una capa de goma para que rebote la información en luz pura densa luminosa mágica.",
                        "Vuelven a la pantalla de 24 pulgadas de luz 8K absoluto veloz pesado masivo.",
                        "Pesan 80 kilos extra de material duro."
                    ),
                    correctIndex = 0,
                    explanation = "Sin motor y sin giro. Directamente es información digital eléctrica sobre silicio con latencias de acceso ínfimas frente a las agujas; Reviviendo PCs súper muertas al instante."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_4",
            title = "Almacenamiento: SSD SATA 2.5",
            subtitle = "Lección 4: El cable clásico",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_4",
                    questionText = "El estándar SATA (y el cable tipo L chiquito) representó históricamente muchísimo para los discos SSD de cajitas 2.5, pero hoy en día... ¿A qué muro de límite físico denso puro total pesado llegó?",
                    options = listOf(
                        "Solo lee juegos en Windows 98 puro duro y general absoluto grueso.",
                        "El cable o 'Bus SATA III' se saturó topando su máxima transferencia teórica física límite alrededor de los míseros lentos pobrísimos tristes y cortos máximos absolutos 550 o 600 MB/s, siendo obsoleto para nuevas bestias.",
                        "A usar mucha más RAM que texturas completas pesadas masivas.",
                        "Perdieron durabilidad hasta caducar general al día base."
                    ),
                    correctIndex = 1,
                    explanation = "Los SSD en formato caja SATA rinden maravilloso y mejoran el equipo, pero nunca rebasarán el embotellamiento del cable SATA (tope máximo de ~550 Megabytes por segundo)."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_5",
            title = "Almacenamiento: M.2 NVMe",
            subtitle = "Lección 5: Rompiendo límites",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_5",
                    questionText = "¿Para esquivar por completo el patético límite estancado atrasado lento triste de los enormes cables SATA, dónde y cómo pasamos a conectar al rey actual de la velocidad general pura, la barrita 'NVMe'?",
                    options = listOf(
                        "Al puerto USB frontal exclusivo y lento puro general duro general intenso.",
                        "Se enchufa por Wifi y su antena lateral externa global.",
                        "Es un formato parecido a un chicle largo que se inserta 'pinchado' directamente sobre la placa madre (Madre base), cabalgando libre en carriles velocísimos PCIe libres sin ningún tipo de cable feo molestando lentísimo.",
                        "Puestos en paralelo al ventilador general total duro."
                    ),
                    correctIndex = 2,
                    explanation = "NVMe usa todo el ancho del canal PCIe que tienen las tarjetas gráficas. Saltando estrepitosamente de los 550MB/s de antaño, a bestiales velocidades increíbles de 3000MB/s hasta llegar a 14000MB/s en plenos Gen5 modernos."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_6",
            title = "Almacenamiento: NVMe vs SATA",
            subtitle = "Lección 6: El choque brutal",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_6",
                    questionText = "¿Si un disco normal SSD SATA carga tu Windows en 12 segundos... Uno hiper violento súper veloz bestia moderna NVMe PCIe Gen 4 lo cargará en:",
                    options = listOf(
                        "En 30 minutos por exceso poder sobre abrumador denso y pesado duro global absoluto pesado total fuerte.",
                        "Probablemente en 8 o 10 segundos. Si bien transfiere archivos pesadísimos muchísimo veloz en edición pura de videos gordos gigantes en render... la carga de sistema base general chiquita no escala tan tan tan exageradamente milagrosa ya.",
                        "En menos de un milisegundo base general masivo rápido volador.",
                        "Nunca."
                    ),
                    correctIndex = 1,
                    explanation = "Ojo; los NVMe brillan bestialmente copiando data densa y pura; pero para el usuario casual de oficina/juegos simples, la diferencia entre SATA SSD y NVMe es agradable veloz, mas no una brujería revolucionaria como lo fué de un HDD mecánico a cualquier SSD sólido base."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_7",
            title = "Almacenamiento: Velocidades PCIe",
            subtitle = "Lección 7: Las autopistas",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_7",
                    questionText = "Hablando de NVMe, ¿Qué representa ser 'Gen 3', 'Gen 4' o 'Gen 5'?",
                    options = listOf(
                        "Versiones visuales puras o la pintura densa externa del papel." ,
                        "Las generaciones del carril. Una Gen 3 ronda los lentos 3500MB/s, Gen 4 lo duplica a veloces monstruosos 7000MB/s, y el joven Gen 5 brutal roza velocidades de locos llegando a 14000MB/s pura data en crudo denso libre libre de carga total extrema al CPU base vivo veloz letal fuerte puro extremo grandísimo.",
                        "Gen 3 es metal, Gen 4 aleación, Gen 5 oro puro sólido puro denso base peso puro mágico general duro.",
                        "Niveles auditivos bajos del parlante."
                    ),
                    correctIndex = 1,
                    explanation = "Cada Generación PCIe PCI nueva duplica literalmente y ferozmente el tope absoluto total ancho masivo de la autopista previa total denso."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_8",
            title = "Almacenamiento: Disipadores NVMe",
            subtitle = "Lección 8: Quemarse de velocidad",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_8",
                    questionText = "¿Teniendo en cuenta las asombrosas y letales densas súper brutas velocidades brutas altas velocidades de transferencia pura constante fuerte extrema de un NVMe moderno Gen 4 o 5. Qué gran problema sufren físicamente en sus pequeños chips negros del cuerpo largo chicle?",
                    options = listOf(
                        "Evaporan toda el agua ambiente causando asfixia de hogar corta media local ligera.",
                        "Ninguno en lo absoluto duro general total lento pausado general mágico.",
                        "Se calientan tantísimo a niveles casi destructores volcánicos densos totales por la extrema rápida violenta transferencia salvaje obligando letal severa pura dura y fatal severamente sí o sí la instalación y uso base forzoso masivo puro duro potente inmenso del infaltable obligatorio enorme radiador disipador metálico 'Heatsink' térmico protector enfriador encimita para no ahogarse derretido de poder general oscuro extremo letal ardiente.",
                        "Cambian color purpura base global denso rápido libre puro puro general base puro veloz total extremo ligero."
                    ),
                    correctIndex = 2,
                    explanation = "Son tan rápidos, que sin un grueso latón refrigerador placa protectora que disperse la brutal radiación calórica térmica base en uso potente y sostenido general, en un minuto bajan y ahorcan su grandísima violenta alta gran dura super velocidad natural veloz rápida gruesa bruta masiva para tristísimamente proteger su silicio y no auto-destruirse incinerado fundido ardiendo fuego puramente a mil grados intensos general."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_9",
            title = "Almacenamiento: Terabytes y Juegos",
            subtitle = "Lección 9: El inmenso y brutal peso total",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_9",
                    questionText = "¿Dada la masificada locura obsenidad general de texturas actuales que exige pesados 100GB, 150GB y bestias monstruos colosales grandísimas de hasta 200GB puro por cada sólo 1 instalable Juego Moderno AAA top potente actual popular normal masivo de época. ¿Al armar por qué un inmenso pequeñísimo diminuto corto triste pobre disco de pobre míseros mínimos de capacidad 250GB te hará llorar tristísimamente al otro día veloz rápido general al llano llanto denso fatal trágico corto bajo general dolor extremo absoluto total natural y puro denso bajo global fatal sin opción libre vida base ordinaria fatal corta general?",
                    options = listOf(
                        "Es un complot masivo mundial denso oscuro absoluto trágico generalizado.",
                        "Porque el sistema Windows se come ya el 20%, y te alcanzan espacio triste mínimo a penas y solo triste libre pobre corto duro general puro exclusivo general exacto apenas para bajar un solo gordo instalador grandísimo pesado grueso de 1 gran único inmenso juego AAA pesado masivo enorme grueso grande enorme colosal general antes de llenar asfixiar matar sofocar colmar topar a topes 100% llenura de todo tu equipo al borde colapsante y dolor rojo base denso del panel general inunda puro colapsante masivo y no poder descargar nada general nada total nada absoluto nunca jamás global lento base.",
                        "Es mucha potencia veloz alta para 1 equipo normal chiquito rápido absoluto.",
                        "Por los bits."
                    ),
                    correctIndex = 1,
                    explanation = "El estándar más ínfimo general decente es 1TB (Mil Gigas). Menos de eso y estarás con el SSD asfixiado rojo sangre siempre triste desinstalando una cosa pesada enorme para poder descargar otra."
                )
            ),
            goldReward = 50,
            xpReward = 80
        ),
        LessonModule(
            id = "lesson_5_hdd_10",
            title = "Almacenamiento: El uso del HDD Hoy",
            subtitle = "Lección 10: ¿Para qué usar lo viejo?",
            moduleNumber = 5,
            questions = listOf(
                QuizQuestion(
                    id = "q_storage_10",
                    questionText = "Si el HDD está considerado arcaico, lentísimo masivamente ruidoso puro feo grandote muerto feo inútil tortuga pesada total inmenso obsoleto. ¿Por qué se siguen produciendo por cientos de miles hoy?",
                    options = listOf(
                        "Cuestan extremadamente 0 plata por Giga. Son la opción maestra superior gigante densa enorme barata pura de excelente coste para el guardado 'FRÍO': Acumular fotos, películas, Word, PDFs pesados, series y todo lo que NO requiere magia rápida; obteniendo discos locos brutales baratos duros de súper grandísimos totales 8 Terabytes masivos gigantes brutos colosales hermosísimos por el precio triste de un pequeño veloz M.2 de mísero 1TB.",
                        "Magia general oscura y oculta conspiración rusa veloz puro general dura global fina.",
                        "Los ocupan para golpear mesas duras pesadas o aguantar peso chasis general.",
                        "Reducir consumos de agua general libre base normal."
                    ),
                    correctIndex = 0,
                    explanation = "Son perfectos como 'bóveda barata', para todo uso que no es instalar Windows, ni instalar juegos rápidos. Las fotos nunca requieren magia de velocidad Gen5."
                )
            ),
            goldReward = 50,
            xpReward = 80
        )
`;

const fs = require("fs");
let content = fs.readFileSync("app/src/main/java/com/example/data/GameState.kt", "utf-8");

const oldIds = ["lesson_4_hdd", "lesson_7_ssd", "lesson_9_nvme"];

for(let id of oldIds) {
    const r = new RegExp('[\\s]*LessonModule\\([\\s\\S]*?id = "' + id + '"[\\s\\S]*?xpReward = 80\\n        \\),', 'g');
    content = content.replace(r, "");
}

// Ensure proper spacing and insertion point
content = content.replace(/(?=\s*LessonModule\(\s*id = "lesson_5_mobo")/, "\n" + storageLessons + ",\n");

fs.writeFileSync("app/src/main/java/com/example/data/GameState.kt", content);
console.log("Storage modules replaced successfully.");
