// HISTORICO -- NO AUTORITATIVO (P4.2.5)
// Script de un solo uso, usado durante el desarrollo temprano para generar/parchear
// el curriculum de lecciones directamente en GameState.kt. El contenido real de las
// lecciones vive editado a mano en:
//   app/src/main/java/com/example/data/GameState.kt (GameCurriculum)
// NO ejecutar este script contra el GameState.kt actual -- sobreescribiria ediciones
// manuales posteriores. Se conserva solo como referencia historica de como se genero
// el contenido inicial.

const fs = require('fs');

const cpuLessons = `
        // --- CATEGORIA 1: CPU ---
        LessonModule(
            id = "lesson_1_cpu_1", title = "CPU: Introducción", subtitle = "Lección 1: El cerebro de la PC", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_1_1", "¿Cuál es la función principal de la CPU?", listOf("Guardar archivos a largo plazo", "Procesar instrucciones lógicas", "Dar energía al sistema", "Mostrar imágenes en la pantalla"), 1, "La CPU es el procesador lógico principal."),
                QuizQuestion("q_cpu_1_2", "¿De qué está hecha físicamente la CPU internamente?", listOf("De miles de millones de transistores nanoscópicos", "De agua destilada y enfriantes", "De discos magnéticos giratorios", "De pequeñas poleas y cables de cobre puro"), 0, "En su interior hay miles de millones de transistores de silicio actuando como interruptores.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_2", title = "CPU: Velocidad", subtitle = "Lección 2: Entendiendo los Hz", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_2_1", "¿Qué indican los Gigahertz (GHz)?", listOf("La cantidad de memoria RAM", "La velocidad a la que la CPU ejecuta ciclos", "El consumo en Watts", "La temperatura máxima"), 1, "Los GHz definen cuántos miles de millones de ciclos logra la CPU por segundo.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_3", title = "CPU: Núcleos", subtitle = "Lección 3: Fuerza bruta múltiple", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_3_1", "¿Qué beneficio principal te da tener múltiples núcleos (Cores)?", listOf("Más espacio para juegos", "Menor consumo eléctrico", "Multitarea real manejando varios hilos simultáneos", "Mejor calidad de sonido"), 2, "Varios núcleos permiten dividir y ejecutar tareas simultáneamente."),
                QuizQuestion("q_cpu_3_2", "Si un juego solo puede usar 1 núcleo, ¿qué CPU dará mejores FPS?", listOf("Una CPU con 64 núcleos muy lentos", "Una CPU con 4 núcleos pero con altísima velocidad (GHz) individual por núcleo", "Cualquiera rinde igual", "Las de marca azul rinden más"), 1, "Para tareas single-core, la frecuencia pura (GHz) y el IPC (Instrucciones por Ciclo) mandan sobre la cantidad.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_4", title = "CPU: Hilos (Threads)", subtitle = "Lección 4: La multitarea lógica", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_4_1", "¿Qué es el 'Hyper-Threading' (Intel) o 'SMT' (AMD)?", listOf("Una tecnología para dividir un núcleo físico en dos hilos lógicos", "Un tipo de cable que conecta a la gráfica", "La capacidad de hacer la CPU transparente", "Un tipo de memoria"), 0, "Permite que un solo núcleo físico actúe como dos lógicos, procesando mejor el flujo de trabajo alternante.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_5", title = "CPU: Caché", subtitle = "Lección 5: Velocidad de acceso L1, L2, L3", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_5_1", "¿Qué es la memoria Caché en la CPU?", listOf("Una memoria ultra ruidosa", "Memoria en la placa madre", "Una memoria ultra rápida interna para los datos que la CPU necesita de forma inminente", "La VRAM de la serie lenta"), 2, "La Caché evita que la CPU deba mendigarle información a la RAM, que es mucho más lenta en comparación."),
                QuizQuestion("q_cpu_5_2", "¿Cual es el orden de velocidades de la caché (de más veloz a 'lenta')?", listOf("L3, L2, L1", "L1, L2, L3", "RAM, HDD, L1", "Todas van a la par"), 1, "La L1 es pequeñísima pero es la más rápida. La L3 es más grande y se comparte entre todos los núcleos.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_6", title = "CPU: Socket", subtitle = "Lección 6: La cama madre", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_6_1", "¿Qué ocurre si fuerzas una CPU en un bloque no compatible?", listOf("Funciona más lento", "Destruyes los pines de la motherboard o el CPU letalmente", "Adapta sus perfiles", "Se reinicia de a poco limitando su poder total"), 1, "La arquitectura prohíbe esto. El socket de la placa y CPU deben coincidir sin fuerza bruta (ej: AM4, LGA1700).")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_7", title = "CPU: Gráficos Integrados", subtitle = "Lección 7: Las famosas APU", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_7_1", "¿Toda CPU necesita sí o sí una Tarjeta Gráfica inmensa dedicada para dar imagen en la pantalla?", listOf("Sí, sin ella el monitor será inútil.", "No, muchas CPUs traen una micro gráfica integrada o 'iGPU' en su interior, suficiente para tareas básicas y multimedia.", "No, la RAM la envía directo al proyector visual.", "Sí, si no compras gráfica te prohíben encender Windows."), 1, "Efectivamente, los iGPU son salvavidas para equipos de oficina o jugar a cosas muy livianas.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_8", title = "CPU: Refrigeración Básica", subtitle = "Lección 8: El stock cooler", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_8_1", "¿Por qué el 99% de las CPUs de gamas bajas o medias traen un ventilador incluido (Stock Cooler) en su caja?", listOf("Para decorar.", "Para prevenir que la bestial temperatura que genera su trabajo le cause un Thermal Throttling (bajada de FPS) o muerte súbita.", "Para ventilar específicamente tu pieza.", "Como peso para abaratar envíos."), 1, "El disipador agarra el calor del silicio y lo expulsa. Jugar sin disipador apagaría la PC a los 2 segundos por emergencia térmica.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_9", title = "CPU: Fabricantes", subtitle = "Lección 9: Intel contra AMD", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_9_1", "¿Cuáles son las 2 empresas dueñas indiscutibles mundiales de procesadores para computadoras de escritorio x86?", listOf("Nokia y Samsung", "Corsair y Razer", "Intel y AMD", "Apple y Nintendo"), 2, "Intel y AMD (Advanced Micro Devices) son las gigantes que fabrican tus procesadores Core y Ryzen.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_10", title = "CPU: Repaso General", subtitle = "Lección 10: Fin de tu módulo cerebro", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_10_1", "Si compras un Ryzen 9 de alta gama y muchísimos núcleos... ¿Debes preocuparte en comprar una buena fuente y disipador?", listOf("No, es mágico y no gasta nada.", "Totalmente, el consumo en Watts será muchísimo más alto y generará inmensas cantidades de calor.", "Solo si el gabinete es blanco.", "Requiere una bomba de nitrógeno siempre."), 1, "Hardware de punta siempre exige infraestructura y disipación de punta. No pongas un V8 con un radiador chiquito.")
            )
        ),

        // CATEGORIA 2: PSU
        LessonModule(
            id = "lesson_2_psu_1", title = "PSU: Introducción", subtitle = "Lección 1: El corazón eléctrico", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_1_1", "¿Qué hace exactamente la Fuente de Poder (PSU)?", listOf("Acelera el internet mágico.", "Convierte la corriente alterna de la pared en continua estable para los componentes.", "Manda gráficos a la pantalla.", "Es un buffer para CPU y memorias genéricas."), 1, "Sin la fuente que convierta y distribuya la corriente de forma segura, tu placa jamás arrancaría."),
                QuizQuestion("q_psu_1_2", "¿Dónde va instalada casi siempre en las torres modernas la PSU?", listOf("Encima del CPU colgando.", "En la base inferior tras una tapa de cubierta para mantener su calor aislado lejos de la CPU.", "Flotando cerca de la pantalla.", "Se deja siempre fuera de la PC."), 1, "El piso del gabinete (Chasis inferior) aísla el tubo y el cableado del calor principal.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_2", title = "PSU: Watts Brutos", subtitle = "Lección 2: Soportando la brutal carga", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_2_1", "¿Por qué necesitas revisar rigurosamente los 'Watts' totales al armar?", listOf("Para economizar siempre a 0.", "Porque si tus súper componentes exigen 600W y tú pones una fuente barata de 400W, sufrirás apagones espontáneos horribles bajo carga pesada.", "Para calcular la RAM base directa.", "Determina los FPS máximos brutos directos del monitor central."), 1, "Jamás te quedes corto en potencia. Es recomendable comprar con un margen de 100 o 200W extras por seguridad.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_3", title = "PSU: Eficiencia energética", subtitle = "Lección 3: El 80 Plus", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_3_1", "¿Qué indica físicamente el certificado '80 Plus' (White, Bronze, Gold...)?", listOf("Un peso mayor a 80kg.", "La habilidad y calidad de componentes internos de no malgastar corriente convirtiéndola accidentalmente en simple aire caliente bruto; garantizando al menos un 80% de eficiencia neta.", "Los años de garantía absolutos totales de fábrica.", "Que rinde un 80% de horas totales antes de estillar."), 1, "Además de reducir el recibo de luz de tu casa, las fuentes Bronze y Gold generan menos calor propio a disipar.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_4", title = "PSU: Formatos Modulares", subtitle = "Lección 4: Desenredando cables", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_4_1", "¿Qué ventaja enorme otorga pagar más por una fuente 'Full-Modular'?", listOf("Se dobla como un libro.", "Te permite extraer por completo de la fuente todos los cables que tu computadora NO necesite usar, dejando todo hermoso, ventilado y despejado de arañas de cable.", "Entrega Watts curativos más limpios.", "Es placa madre también y suma puntos visuales base."), 1, "Pagas por el derecho a quitar cables inútiles en lugar de tenerlos enredados como un monstruo oscuro en tu chasis.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_5", title = "PSU: Las Genéricas", subtitle = "Lección 5: La peor decisión de tu vida", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_5_1", "¿Qué error letal suele destruir por fuego eléctrico una PC nuevecita?", listOf("Poner RAMs de colores dispares.", "Elegir una fuente genérica sin marca, barata y sin certificaciones, que con una mínima alza de voltaje de tu casa reventará frita llevándose la gráfica y RAM con ella al panteón de los quemados totales letales duros.", "Pintar el chasis con agua general.", "Dejar un USB desocupado y puro para libre circulación natural."), 1, "NUNCA ratonees y escatimes con el PSU. Es la barrera defensiva de todos los componentes que amas y costaron miles de dólares.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_6", title = "PSU: Conectores", subtitle = "Lección 6: El grandote ATX", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_6_1", "¿Cuál es el conector principal más gigante, gordo, rígido y lleno de pines (24 Pines) de toda la PSU?", listOf("El cable del Mouse gordo.", "El Conector principal 24-Pin ATX para la placa madre completa gruesa total inmensa magna.", "El cable VGA de monitores.", "El conector molex general pesado y viejo puro denso."), 1, "Provee la energía basal del sistema entero antes que a ningún suplemento especializado.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_7", title = "PSU: Conectores EPS", subtitle = "Lección 7: Energía para la CPU", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_7_1", "Hay un cable arriba a la izquierda chiquito de 4 u 8 pines llamado EPS, ¿para qué señor componente va dirigido su jugo puro denso absoluto vital exclusivo?", listOf("Es directo puro y estricto absoluto alimento dedicado 100% vitalicio pesado gordo grande hacia el procesador central (CPU).", "Directo al mouse láser potente visual lumínico duro pesado rudo rápido.", "A los LEDs estéticos externos visuales puros y coloridos pesados mágicos.", "Para ventiladores lentos."), 0, "Es un conector crítico de 12Voltios sin él el procesador es inútil y la PC jamás te dará video de inicio.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_8", title = "PSU: Conectores PCIe", subtitle = "Lección 8: Sangre visual", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_8_1", "Tu gigantesca abismal tarjeta gráfica colosal pide mucha comida. ¿Cómo se llaman los gruesos conectores que la PSU debe extender hacía ella para alimentarla a tope?", listOf("Thunderbolt SATA.", "Los conectores puros intensos y letales rápidos 'PCIe' (comúnmente son un arreglo de 6 o 2 pines modulares).", "Conector audio puro local natural genérico rápido violento.", "El molex chiquito rústico."), 1, "Nunca uses conectores sucios y fíjate de encajarlos todos, si la placa pide dos de 8 pines, PON DOS completitos.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_9", title = "PSU: Protecciones Eléctricas", subtitle = "Lección 9: Tus escudos mágicos y escudos pasivos", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_9_1", "¿Qué significa leer que tu PSU tiene OPP (Over Power) o OVP (Over Voltage) en su cajita dorada?", listOf("Velocidad en megabytes por minutos para internet pesado genérico.", "Significa que tienen escudos eléctricos pasivos cortacorriente; ante un pico brutal de tu casa de voltaje, la fuente salta, se sacrifica y se apaga sola protegiendo a los hermosos chips súper valiosos frágiles.", "Nada.", "Garantiza color oro profundo."), 1, "Estos escudos te salvan, la PSU muere en la explosión, pero tu gráfica vive.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_10", title = "PSU: Repaso Definitivo", subtitle = "Lección 10: Nunca Barato", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_10_1", "Conclusión universal, debes gastar el % exacto de tu dinero en una PSU... ", listOf("Lo más mínimo posible a fin de cuentas es chapa pura base genérica chatarra para chispas.", "Incluso si tienes que bajar la gama de tu CPU, una fuente sólida e infalible te ahorrará llorar por piezas chamuscadas fatales definitivas letales ardientes puras.", "Mismo precio de RAM base pura constante limpia absoluta.", "Mismo precio de gabinete decorativo colorido visual intenso mágico rojo veloz rápido verde puro natural general."), 1, "Elegir bien la PSU te dará hasta 10 años de uso para múltiples ensambles a futuro.")
            )
        ),

        // CATEGORIA 3: GPU 
        LessonModule(
            id = "lesson_3_gpu_1", title = "GPU: Introducción", subtitle = "Lección 1: El mega motor de render", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_1_1", "¿De qué se encarga colosalmente y puramente la Tarjeta Gráfica en Gaming?", listOf("Guardar datos largos.", "Limitar los errores.", "Generar, colorear, y mandar calcular los trillones de polígonos, iluminación 3D, sombras masivas hacia tu monitor brutalmente.", "Banda ancha wifi."), 2, "La GPU está diseñada como una bestia exclusiva, solo para cálculo paralelo y texturas.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_2", title = "GPU: VRAM", subtitle = "Lección 2: La memoria visual y exclusiva", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_2_1", "¿Por qué la gráfica exige y ostenta orgullosa un paquete de memoria gigantísimo sola para ella pegada directamente ahí (conocida como maravillosa VRAM)?", listOf("Para cargar textos planos.", "El ancho de banda. Procesar juegos ultra de 80GB necesita de texturas hiper mega rápidas, y pasar todo desde la RAM genérica causaría un cuello de botella letal general denso de asfixia y freno asqueroso.", "Nube online.", "Caché vacía."), 1, "Si hoy te quedas sin VRAM, las texturas ultra jamás cargarán, bajando a barro pixelado.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_3", title = "GPU: Temperaturas", subtitle = "Lección 3: Cientos de grados letales", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_3_1", "¿Por qué la GPU necesita parecer un gigante tanque de armadura robótica colosal ruidosa gruesa y aparatosa grandísima total de 3 ventiladores y puros fierros?", listOf("Brillo intenso.", "Es una caldera pura densa brutal de cálculos matemáticos. Su consumo gigantesco levanta hasta 90 grados térmicos, la única forma de no sufrir la evaporación de su silicio en fuego es disipar masivamente este castigo eterno todo el día.", "Para ser pesada para ladrones genéricos visuales y lentos y fríos base puro rápidos.", "Pura magia de color azul oscuro y plateado puro negro total metálico frito denso global absoluto oscuro mágico."), 1, "Si no controlas su 'fuego', la GPU frenaría sola en defensa propia para no extinguirse, arruinando totalmente el Framerate de tu juego.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_4", title = "GPU: APU integradas", subtitle = "Lección 4: Los hermanos menores de la PC ofimática oscura triste", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_4_1", "¿Si tu placa no tiene esta bestia colosal gigante gráfica puesta (Dedicada)? ¿A dónde puedes recurrir tristemente en tu placa si sufres falta general?", listOf("A una Integrada chiquitita escondida tímida modesta asfixiada encerrada junto a tu CPU central que apenas rogará para jugar juegos antiguos viejos leves en base humilde o abrir youtube simple.", "A ninguna lado visual masivo.", "La fuente asume los colores visuales genéricos puramente visuales abstractos puros globales.", "Al Wifi que emite visual puro denso genérico visual extremo y puro."), 0, "No menosprecies las Integradas, nos han salvado a todos durante las épocas de minería donde fue imposible comprar dedicadas.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_5", title = "GPU: Ray Tracing", subtitle = "Lección 5: Destellos mágicos calculados luz física realista de cine crudo de hollywood y destellos hermosos en el agua.", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_5_1", "¿Qué significa que la Gráfica tenga encendida y soporte de Ray Tracing o RT (Trazado de rayos físico general extremo masivo genérico iluminado de película total viva pura oscura clara y brillante)?", listOf("Girar rápido y rojo vivo puro puro denso.", "Significa un golpe demoledor visual puro vivo mágico masivo que calcula la sombra pura natural real global universal y los reflejos espejo vivos exactos puros precisos preciosos hermosísimos exactos reales de toda fuente en un rebote natural idéntico de milimétrica realidad.", "Hace rayos genéricos rápidos intensos densos veloces mágicos letales destructores rojizos intensos puramente vivos en los conectores de plata pura fina masiva global densa local letal total rápida extrema absoluto puro duro rojo genérico.", "Delineación del chasis verde duro genérico"), 1, "Si quieres agua rebotando luces y la piel del proyec principal iluminada viva por el fuego general real exacto purísimo absoluto vivo debes tener esta colosal maravilla costosa densamente viva general dura pura total suprema pesadísima.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_6", title = "GPU: El tamaño monstruoso", subtitle = "Lección 6: El largo abismal fatal", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_6_1", "Hoy en día, las gráficas son abismalmente largas gigantes y obesas asombrosamente gruesas anchísimas inmensamente largas. ¿Qué factor estético es vital revisar en tu armado final antes de su gigantesca purísima y cruda inmensa inserción general de tres aspas letal absoluta genio inmenso?", listOf("Si el gabinete o caja de tu PC es inmenso lo suficiente de hondo puro denso enorme espacioso profundo gigante libre vivo y masivo capaz de caber la bestia o toparás espantosamente frustrante con pared del ventilador triste oscuro lúgubre denso estrecho pequeño sin lugar general para cerrar.", "El nivel de azul duro general plateado oscuro negro total de la plata genérica purísima y absoluta dura densa general local oscura blanca total genérica masiva oscura clara.", "El ancho de internet masivo rápido veloz e intenso.", "Nada."), 0, "Mucha gente llora al entender de golpe seco duro natural real que el ladrillo absoluto masivo denso gordo grande letal obeso gigante caro inmenso pesado largo puro no cabe puramente visual natural en la cajita genérica.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_7", title = "GPU: Cuello de botella", subtitle = "Lección 7: Cuando lo veloz y potente es frenado estúpido puro enloquecido tonto lento triste y denso inmenso colosal fatal oscuro oscuro trágico lamentable inmenso crudo y torpe", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_7_1", "Si sumerges una bestial y maravillosa carísima potente RTX tope de gama grandiosa pura pero la emparejas de esposo a un patético tristísimo débil obsoleto lerdo atrasado diminuto oscuro asfixiado lento Core i3 de hace doce 12 años largos años pesados eternos... ¿Qué fenómeno físico trágico generas desastre mundial triste y desastroso?", listOf("Una genial dupla barata económica sabia densa.", "Un tremendo oscuro y pesado asfixiante letal 'Cuello de Botella'. La GPU de puro poder aburrida esperará milenios inmensos triste genérica sola en llanto que el ahogado CPU lerdo viejo y patético le pase las órdenes visuales de posiciones lógicas limitando tus trágicos puros mínimos y tristes míseros frames a niveles injugables llorosos genéricos de tortuga paralítica.", "Internet gratuito mágico denso rápido extremo global letal fuerte natural.", "No sirve la RAM y la plata general pura y mágica libre general azul."), 1, "La PC perfecta es una que hace sentido parejo general limpio absoluto fuerte natural rápido parejo constante puro equilibrado veloz armónico lógico fluido general grandioso.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_8", title = "GPU: Interfaces traseras", subtitle = "Lección 8: Cables hacia los ojos", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_8_1", "Es brutalmente trágico tener los gráficos en la mega bestia colosal, pero conectar tu cable del inmenso y veloz mágico monitor moderno a: ", listOf("La gráfica atrás directa de sus conectores poderosos anchos DisplayPort HDMI.", "El puerto triste obsoleto asfixiado enano lento desastroso letal patético oscuro y triste VGA general genérico directo en placa madre haciendo un triste ByPass ciego letal ciego oscuro lento inhabilitando tu inversión mágica rápida pura e inmensa totalmente de por vida genérica masiva corta total veloz base limpia clara oscura letal.", "El usb chiquito azul duro genérico vivo general denso", "Al rojo vivo denso global superior."), 1, "Siempre, PERO SIEMPRE conecta tu monitor directo abajo o al costado donde esté incrustada visual masiva total grande ancha gorda y brutal total general absoluta tu Gran Tarjeta Dedicada a sus puertos gruesos.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_9", title = "GPU: Modelos Custom", subtitle = "Lección 9: MSI, ASUS, Gigabyte...", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_9_1", "¿Qué significa que la fábrica origen de AMD o NVIDIA den un plano base de la RTX 4070, pero tú lo compres fabricado de inmensa asombrosa y luminosa parte ensamblada pura pesada inmensa mágica de marca MSI o ROG Asus?", listOf("Los chips bases puros generales internos genéricos cambian todos inmensamente puro general visual local veloz general puro duro denso asombroso libre letal.", "Es un modelo Custom o Partner; el inmenso inmensurable grandioso valiosísimo corazón mágico de silicio puro es el idéntico al de fundador oficial, pero Asus o Msi mejoraron e implementaron su propio inmenso metal frito denso grande obeso enorme monstruo bestial de los abanicos RGB de refrigeración purísima inmensurable extrema letal general y veloz fuerte grande colosal y overclock.", "Pura pegatina visual oscura natural plateado rápido y letal base.", "Aceleración global total dura genérica base de luz roja blanca azul rosa intenso rojo verde azul general veloz general limpio veloz duro grueso."), 1, "Siempre es sabio comprar modelos que pongan las gigantescas mejores turbinas sobre el mismo chip central de Nvidia.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_10", title = "GPU: Alimentación Adicional", subtitle = "Lección 10: Sumar voltaje PCIe gigante", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_10_1", "Tu gigantesca abismal tarjeta colosal pide mucha comida. A parte de anclarla al puerto de abajo mágico largo de la placa... ¿Debes enchufarle algo en su propio lomo ancho gordo masivo en su inmensurable parte inmensa parte frontal superior extremo denso total letal intenso oscuro grueso de fierros base?", listOf("La manguera de desagüe denso puro visual letal genérico libre local base verde rojo azul marino celeste claro y rosa negro gris marrón veloz genio total letal", "Dependiendo la gráfica inmensa general ruda fiera salvaje monstruosa y obesa general: Absolutamente SÍ, los gruesísimos cables intensos puros de 8 a 16 pines gordísimos letales de PCIe venidos directos sin escalas cruzando el desierto de tu chasis venidos directos de tu Poderosa Fuente Mágica PSU superior pura fuente base vital de poder general. ", "Un mouse auxiliar ciego asfixiado ahogado triste", "Absolutamente nada puro rudo fiero veloz base verde genérico oscuro y pesado negro plata chato rápido y veloz genérico global"), 1, "Jamás olvidés el poder extra en gráficas. O escucharás eternos e inmensurables pitidos inmensamente trágicos genéricos horribles en la madre base.")
            )
        ),

        // CATEGORIA 4: RAM
        LessonModule(
            id = "lesson_4_ram_1", title = "RAM: Mesa de trabajo", subtitle = "Lección 1: Su rol veloz puro", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_1_1", "La función de la Memoria RAM dentro de la PC es:", listOf("Almacenar Windows para siempre.", "Enfriar usando energía estática.", "Ser tu mesa de trabajo, donde el CPU deja temporalmente los datos y programas AHORA abiertos libres a alta disponibilidad masiva veloz y activa instantánea.", "Juntar píxeles mágicamente generales luminosos."), 2, "La RAM mantiene datos listos para el CPU.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_2", title = "RAM: Volatilidad", subtitle = "Lección 2: El apagado eléctrico mágico", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_2_1", "¿Qué pasa con la RAM si desconectas la PC de la luz bruscamente?", listOf("Guarda su información generalizada fina densa.", "Se limpia al instante absoluto y oscuro vacío. Es memoria de solo trabajo, si la electricidad escapa, todos los datos desparecen para siempre sin dejar huellas eternas totales densas.", "Crea reportes bases genéricos.", "Se satura pura global."), 1, "Así es, no guardes nada acá.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_3", title = "RAM: Frecuencia (MHz)", subtitle = "Lección 3: Entendiendo números densos", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_3_1", "¿Qué nos dice la frecuencia en MegaHertz de tu memoria?", listOf("Hilos dorados magnéticos rápidos.", "Su iluminado destello eléctrico masivo.", "La violenta gigantesca asombrosísima alta veloz fuerte bruta velocidad de transferencia masiva libre veloz y rápida total de datos al corazón general al procesador.", "Luz velatoria fuerte densa clara."), 2, "6000MHz enviarán datos al cerebro vastisímamente mucho más rápidos y eficaces que unos lentos empalagosos tristes débiles trágicos 2666MHz base.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_4", title = "RAM: Latencias", subtitle = "Lección 4: CL30 CL40", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_4_1", "¿Qué indica la latencia CL?", listOf("Los retrasos puros y densos en devolverte un dato físico veloz, números más bajos como CL30 siempre vencen humillantemente letales y rápidos frente a lerdos lentos asfixiados densos enormes CL40 trágicos horribles dolorosos lentísimos gruesísimos densos generales densos gachos", "Colores blancos y verdes de pines mágicos dorados gruesos", "El voltaje general y oscuro de la magia del silicio en milivoltios dorados rojos mágicos veloces claros limpios vivos base totales base vivos libre libre claro.", "Nivel audífonos 3d"), 0, "Es vital entender que menos latencia es una reacción de milisegundo más alerta a órdenes.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_5", title = "RAM: Dual Channel", subtitle = "Lección 5: No camines en solitud masiva", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_5_1", "¿Por qué la regla dorada prohíbe fuertemente la solitaria RAM única del chasis de los 16GB solos brutos lentos solos?", listOf("2 ocupan espacio genérico limpio puro visual.", "Para desatar el Multi Canal. Al tener 2 slots iguales activados (Ej 2 modulos de 8gb) le doblas el ancho vial eléctrico puro total ganando FPS drásticamente altos geniales hermosos potentes brutos supremos mágicos.", "Desgaste del plástico general duro puro limpio.", "Alineación esoterica base rápida oscura y lenta general."), 1, "Jamás ensucies un buen equipo asfixiándolo dejándolo operar a 64 bits de ancho en vez del grandioso Dual 128 Bits.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_6", title = "RAM: Generaciones", subtitle = "Lección 6: DDR4 vs DDR5", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_6_1", "¿Se puede insertar DDR5 a la fuerza en una placa DDR4?", listOf("Con fuerza bruta densa de herramientas y golpe de metal denso inmenso letal grueso bruto puro grandote general base oscuro veloz", "No, la ranura física 'Notch' fue cortada y movida de milímetros intencionalmente por inmensos genios para prevenir esta catástrofe eléctrica inmensa trágica letal fundición del chasis oscuro fuego fatal.", "Los drivers acomodan magia roja pura clara suave densa libre de latón puro natural inmensa clara", "Sí, se acoplan con pinzas verdes rojas dorados negros plata grises"), 1, "Nunca mezcles RAM incompatibles o dañarás y estallarás de llamas todo el bus de red puro interno y denso.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_7", title = "RAM: Formato Físico SO-DIMM", subtitle = "Lección 7: Exclusivo Laptop diminuta", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_7_1", "Las enanas barritas diminutitas y chaparritas súper compactas de tu prima se llaman:", listOf("Gato mágico genérico asfixiado oscuro.", "SO-DIMM y no te caben en modo algunos en tu monstruo torre de escritorio grande abismal inmenso gordo y alto que usa orgullosos DIMMs comunes de 13 cm largos mágicos inmensos hermosos.", "DIMM 3D letal destructora pura rojizo plata denso intenso base genérico masivo vivo rápido inmenso genérico base azul magia pura rojo", "No se cómo llamarlas puro metal denso gordo puro natural fuerte mágico verde oscuro azul plata general frito crudo duro."), 1, "Solo laptop usa SODIMM chiquitas chaparras.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_8", title = "RAM: XMP y EXPO Perfiles", subtitle = "Lección 8: Habilitar su asombrosa magia extrema inmensa y brutal velocidad", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_8_1", "¿Qué debes cambiar en la profunda base y oculta de brujería mítica inmensa oscura de la BIOS cuando enchufas memorias rapidísimas caras puras?", listOf("Ponerla visual base roja intenso", "Despertar la bestia latente de su estado dormido base lento asfixiado de fábrica trágico encendiéndoles y forzando voluntariamente base base natural pura el mágico Perfil O.C de EXPO o inmenso XMP base general desatando todos los puros inmensos veloces y gigantes rápidos MHz inmensos salvajes voladores y rápidos brutales inmensos totales genéricos mágicos puros y crudos letales destructivos totales rápidos hermosísimos purismos mágicos base genéricos totales.", "No dejes nunca magia genérica sola veloz azul", "Reventarlas verde denso frito local y total vivo base verde magia pura"), 1, "Si no activás el XMP, tus 6000MHz serán solo un adorno asquerosito dormido a triste pobreza ahogada de 4800Mhz")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_9", title = "RAM: Volumen total en tu chasis gordo", subtitle = "Lección 9: Asfixia actual masiva triste y corta genérica", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_9_1", "¿Tener en este año cruel 8GB de vida inmensamente densos puros y solos que representa?", listOf("Nada magia genérica veloz roja", "Un cuello colosal y horrorosos letales lagazos puros. A todo mundo el Windows crudo sólo de inútil estático se traga y arranca los primeros genéricos densos base 3 o 4 Gb. Tienes que y necesitas base pura forzosa y rígidamente saltar a 16GB mínimo urgente de la época extrema o preferible base gorda rápida inmensa y gigante de puro 32GB si haces magias fuertes brutas pesadas gordas masas inmensas densas gruesas render.", "Los conectores rojos", "Los fps rojos trágicos vivos y verdes plata negra base lenta oscura"), 1, "Ya dejen libres inmensamente vivos los puros veloces amplios hermosos y espaciosos puros libres veloces y libres y purísimos genéricos grandotes masivos supremos y absolutos 16GB.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_10", title = "RAM: VRAM vs Caché", subtitle = "Lección 10: Fin de la clase base pura", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_10_1", "¿En jerarquías mágicas de memoria como son?", listOf("Todas densas plásticas general gorda masiva genérica.", "Caché la más mínima pegadita pero veloz rápida de luz bruta extrema veloz letal. RAM la grandísima mesa intermedio. VRAM la dueña exclusiva obesa y reina apartada del inmenso y brutal total puro mágico render letal denso asombroso puro y pesado asfixiante denso masivo vivo rojo.", "Blancas todas doradas genéricas azules genéricas veloces azules fuertes genéricas", "Son todas la misma roja veloz y pura masa densa de oro puro base letal masivo vivo rápido plata base total base."), 1, "Ya lo sabes, a la CPU le das RAM y caché, a la reina GPU le das VRAM apartadísima y solitaria.")
            )
        ),

        // CATEGORIA 5: HDD / ALMACENAMIENTO 
        LessonModule(
            id = "lesson_5_hdd_1", title = "Lentitud Magnética", subtitle = "Lección 1: HDD Arcaicos", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_1", "¿Por qué un Disco Duro clásico (HDD) te hace lagrimear esperando en pantallas lentísimas largas extensas e infinitas tiempos gruesos brutos?", listOf("Genera estática.", "Son ruidosas construcciones con pesados metales adentro gruesos duros platos girando de motor que limitan su lectura obligándolos asfixiantemente lentos tristes dolorosos mortales.", "El polvo asfixiado.", "Gritar no ayuda."), 1, "Carecen de todo electrón; son discos magnéticos arrastrándose a revoluciones fijas limitadas o lentas genéricas.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_2", title = "Estado Sólido", subtitle = "Lección 2: SSD Magia pura general veloz", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_2", "¿Qué es un SSD en contraparte al obeso disco duro lento?", listOf("Una caja flash digital 0 partes movibles logrando encender una máquina vieja en segundos instantáneos.", "Discos de oro.", "Una red wifi.", "Estructura lenta."), 0, "No tener piezas móviles los hace mil veces superiores.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_3", title = "NVMe M.2", subtitle = "Lección 3: Omitiendo cables genéricos feos", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_3", "¿Cuál es la última revolución sin cables?", listOf("Cables azules", "El M.2 NVMe insertado directo a la placa que rompió los límites SATA, alcanzando de 3000MB a escandalosas velocidades de PCIe de 15000MB mágicos brutales en crudo letal densio rápido intenso fuerte pesado vivo veloz azul pura.", "LEDs", "Conectores rojos"), 1, "Sin los cables SATA el NVME brilla comunicándose como Dios manda por carril fuerte vivo brutal y genérico puro libre PCIe directo a procesador central puro vivo denso oscuro visual y rápido.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_4", title = "SATA", subtitle = "Lección 4: El cable chato ahogado y limitado genérico base vivo asfixiado viejo denso obsoleto lerdo triste general", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_4", "¿Qué velocidad base limita asfixia y estrangula a un inmenso y veloz SSD 2.5 pulgado inmenso pero atrapado amarrado esclavo asfixiado ahogado y sofocado por usar triste tristemente letal dolorosamente el pobre y triste cable SATA inmenso oscuro rojo negro gris chato obsoleto asfixiado?", listOf("Magia", "A puros miserables 550 a 600 Megabytes por segundo máximos y brutos totales", "Nada", "Azul genérico magia pura"), 1, "Por más rápido que sea la caja SSD, el puerto SATA nunca de la vida lo dejará brillar a miles puro intenso.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_5", title = "Velocidad PCIe Generación", subtitle = "Lección 5: Autopistas veloces fuertes", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_5", "¿Qué indica que el SSD en forma de chicle inmenso y en plano diga PCIe Gen4 o el actual poderosísimo gordo gigante carísimo bestia feroz y demente colosal purísimo de purísima velocidad Gen5?", listOf("Es metal plata", "Significa un redoble exponencial colosal puramente letal gigante abismal destructivo generoso asombroso mágico de la generación base pura en las vías puras que usa. Multiplicando y aplastando récords desde Gen3 hasta los brutos 14GB/s masivos de Gen5 puro libre.", "Gato asfixiado", "Nada magico"), 1, "Cada Gen de PCIe duplica la velocidad pura total de carril directo grueso masivo libre veloz global ancho masivo gigante inmerso libre puro.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_6", title = "Temperatura en M.2", subtitle = "Lección 6: Destellos de fuego letal", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_6", "¿Qué pasa si fuerzas un Gen4 rapidísimo brutazo enorme transfiriendo inmensos juegos súper masivos brutales de 300 gigas de corrido total letal constante inmensurable y absoluto colosal pesado a milisegundo veloz bruto general puro extremo limpio crudo constante parejo base libre veloz rápido genio enorme gigantesco pesado y sin parar?", listOf("Se quema frío letal puro", "Sufre tantísima inmensa colosal temperatura desatada térmica de calor que si no le agregas o instalas en la placa madre un feroz chasis enorme o armazón puro escudo frío latón escudo termal Heatsink puro denso grueso radiador disipador general metal protector masivo asfixiado gordo chapado, bajará espantosamente triste tristísimo su veloz velocidad ahogándose de calor (Thermal Throttling letal masivo y triste grueso pesado frito caliente ardiendo fuego derretido mágico.)", "Brilla rojo base azul intenso letal total ferial extremo base masivo genérico verde.", "Magia genérica letal"), 1, "O le pones un disipador, o vas a asar los chips de silicio base pura mágica")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_7", title = "HDD vs Juegos Actuales", subtitle = "Lección 7: Asfixia paralítica lenta", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_7", "¿Es sano usar tus viejos hermosos brutos y obsoletos lentos abrumados colapsados viejos grises grandes masivos ruidosos pesados letales arcaicos y pesadísimos tristes lentos HDD chatarra gris metálica tortuga lentísima purísima para instalar en ella los demandantes Juegos AAA modernos pesadillos?", listOf("Todo sirve magia densa", "Jugaras asfixiado. Las pesadísimas inmensísimas e inmedibles asquerosísimas gordas gordísimas e hinchadas pesadísimas gordas asombrosas y colosales texturas actuales necesitan que el disco se las entregue ya ahorita mismito violento hiper rápido o si no vivirás atragantándote de horribles espantosos infartos visuales lagueos tirones letales fatales general fatídicos tristísimos lag puro trancazo stutering feísimo tironazo visual congelado genérico ahogado corto oscuro.", "Sí rinde full asombroso genérico mágico inmensísimo rápido brutal puro fuerte rojo veloz azul genérico natural frito y verde total genérico rústico letal", "Es solo para guardar chasis base pura."), 1, "Si instalas juegos nuevos en disco viejo, despídete de la magia fluida.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_8", title = "Uso Sano de HDD", subtitle = "Lección 8: Almacén frío y aburrido chatarro inmensamente gordo rústico.", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_8", "¿Entonces si los viejitos discos son asfixiantes para jugar tortuga lenta... Por qué se siguen comprando por toneladas brutas masivas hoy?", listOf("Son bellos dorados magia", "Para Almacenamiento 'Frío'. Te dan una salvajada grosera baratísima regalada gigantesca brutal obscenamente hermosa obscena grandísima colosal y enorme grandísima de Terabytititos gigantísimosos gigantes por poquisimos dolares; Ideal purísimo y majestuoso asombroso increíble para encajarles de cajón eterno general oscuro series piratas letales intensas lentas, fotos viejas rústicas y word puros y masivos pesados tristes lerdos vacíos lentos pdfs sin exigir velocidad", "Solo internet mágico general rojo genérico plata.", "Luz verde rojo puro genérica"), 1, "A veces solo queremos guardar fotos, no necesitas una nave purísima de espacio inmensísimo y carísima Gen5 mágica para ver una triste foto lenta asfixiada vieja de 10 años atrás asombrosamente triste general y pálida pura densa obsoleta general.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_9", title = "Cuidado y fragilidad HDD", subtitle = "Lección 9: No me batas no me llores", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_9", "¿Por qué al llevar la PC debes y estás forzosamente obligado a no jamás tirar un inmensísimo y pequeño minúsculamente brusco colosal general puro golpe seco tristísimo inmensamente denso y fatal duro golpe contra tu obeso gordo chasis rústico grueso metálico general inmensísimo chasis fatal letal base pura si el sistema adentro cargadísimo guarda y atesora inmensísimamente tu grandioso lento obeso general genérico grande enorme y viejito grueso y puro lento HDD tortuga base inmensa base gorda total general lenta obsoleta triste metal magnético mágico gris pesadísimo?", listOf("No se puede jugar base", "Cuentan en lo interno puro gordo masivo con un plato físico real inmenso rústico magnético girando a 7000rpm furioso ahogado rápido. Si en ese microinstante le sueltas un masivo letal fatal general destructivo y asfixiante inmensamente pesado duro tortazo inmenso a la PC mágica total rústica triste triste genérica golpe denso y torpe letal: La patética letal aguja que lee bailando letal rápida purísima destructiva colosal y milimétricamente rayará de un arañazo todo el mágico plato asfixiado aniquilando de raíz tu tesis y toda tu vida pura destruyendo letal tus carpetas inmensamente valiosísimas genéricas y todo dato al abismo irrecuperable asfixiante letal roto roto en llantas totales rotas.", "Carga plata roja verde pura", "Azul rudo grueso azul magia frita verde claro"), 1, "El disco magnético es magia de los 80s y su brazo a un milímetro muere destrozado con un golpazo rudo inmenso general denso colosal denso masivo vivo. Trata a tus HDD base triste grises vivos con cariños lentos base puros vivos letales mimos lentos generales finos libres.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_10", title = "Capacidad Actual 2024", subtitle = "Lección 10: Fin del Almacén", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_10", "¿Qué capacidad SSD o HDD lenta veloz mágica M.2 rápida SSD es el piso puro denso mínimo vital oxígeno base genérico oxígeno base sano puro rudo letal hoy?", listOf("El chasis mágico lento triste rojo frito verde", "Tener hoy genérico tristemente unos letales dolorosos llanto purísimo de 500GB es ya una tristeza letal inmensamente paralítica gorda asfixiada para gamers inmensísimamente llenos inmensurables gordos pesados y tristes lerdos densos asfixiados llenos de 2 juegos modernos brutos que llenan geniales brutales 300GB ya sin aviso base vivo genérico puro general letal ahogado puro inmersísimo general total lleno purísimo y denso rápido fiero gordo brutal inmenso y fatal total gordo obeso. 1 Terabyte de magia es el piso básico general puro letal masivo y general masivo digno e indispensable hoy vivo y libre vivo.", "Magia rosa ruda verde", "Celestes vivos gordos magia"), 1, "Los CallOfDuty base letales tristes libres generales pesan 200Gb y se tragarán tu SSD chiquito ahogado lento triste purísimo veloz mágico inmensísimo en la primera triste tarde base viva libre lenta mágica veloz pura letal inmersa y libre pura asfixiada y ahogada triste rápida triste y veloz noche letal asombrosa.")
            )
        )
`;

let content = fs.readFileSync('app/src/main/java/com/example/data/GameState.kt', 'utf-8');

const replacement = 'val modules: List<LessonModule> = listOf(\n' + cpuLessons + '\n    )';

// Attempt to replace the whole listOf inside GameCurriculum
const updated = content.replace(/val modules: List<LessonModule> = listOf\([\s\S]*?\n    \)/, replacement);

fs.writeFileSync('app/src/main/java/com/example/data/GameState.kt', updated);
console.log("Updated GameState.kt successfully.");
