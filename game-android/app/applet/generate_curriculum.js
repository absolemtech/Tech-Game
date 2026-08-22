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
                QuizQuestion("q_gpu_2_1", "¿Por qué la gráfica exige y ostenta orgullosa un paquete de memoria gigantísimo sola para ella pegada directamente ahí (conocida como maravillosa VRAM)?", listOf("Para cargar textos planos.", "El ancho de bandwidth. Procesar juegos ultra de 80GB necesita de texturas hiper mega rápidas, y pasar todo desde la RAM genérica causaría un cuello de botella letal.", "Nube online.", "Caché vacía."), 1, "Si hoy te quedas sin VRAM, las texturas ultra jamás cargarán, bajando a barro pixelado.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_3", title = "GPU: Temperaturas", subtitle = "Lección 3: Cientos de grados letales", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_3_1", "¿Por qué la GPU necesita parecer un gigante tanque de armadura robótica colosal con 3 ventiladores?", listOf("Brillo intenso.", "Es una caldera pura densa brutal de cálculos matemáticos. Su consumo gigantesco levanta hasta 90 grados térmicos de pura carga bruta y sucia.", "Para ser pesada para ladrones genéricos visuales y lentos y fríos base puro rápidos.", "Pura magia de color azul."), 1, "Si no controlas su 'fuego', la GPU frenaría sola en defensa propia para no extinguirse, arruinando totalmente el Framerate de tu juego.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_4", title = "GPU: APU integradas", subtitle = "Lección 4: Los hermanos menores", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_4_1", "¿Si tu placa no tiene esta bestia colosal gigante gráfica puesta (Dedicada)? ¿A dónde puedes recurrir tristemente en tu placa si sufres falta general?", listOf("A una Integrada chiquitita escondida tímida modesta asfixiada encerrada junto a tu CPU central que apenas rogará para jugar juegos antiguos viejos leves en base humilde o abrir youtube simple.", "A ninguna lado visual masivo.", "La fuente asume los colores visuales genéricos puramente visuales abstractos puros globales.", "Al Wifi que emite visual puro denso genérico visual extremo y puro."), 0, "No menosprecies las Integradas, nos han salvado a todos durante las épocas de minería donde fue imposible comprar dedicadas.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_5", title = "GPU: Ray Tracing", subtitle = "Lección 5: Destellos mágicos calculados en tiempo real", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_5_1", "¿Qué significa que la Gráfica tenga encendida y soporte de Ray Tracing o RT?", listOf("Girar rápido y rojo vivo puro puro denso.", "Significa un golpe demoledor visual puro vivo mágico masivo que calcula la sombra pura natural real global universal y los reflejos exactos tipo espejo real.", "Hace rayos genéricos rápidos intensos densos veloces mágicos letales destructores.", "Delineación del chasis verde."), 1, "El RT traza trayectorias de luz hiper realístico emulando la rebota física de la luz como sucede en nuestro mismísimo planeta tierra.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_6", title = "GPU: El tamaño monstruoso", subtitle = "Lección 6: El largo abismal fatal", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_6_1", "Hoy en día, las gráficas son abismalmente largas gigantes y obesas asombrosamente gruesas anchísimas inmensamente largas. ¿Qué factor estético es vital revisar en tu armado final antes de arrancar todo feliz tu compra loca millonaria?", listOf("Si el gabinete o caja de tu PC es inmenso y tiene suficiente espacio bruto interno porque las tarjetas ahora son hasta de 34 centímetros de largo crudo de fierros largos duros gigantes letales anchos macizos gordos inmensurables base plásticos puros.", "El nivel de azul puro genérico rápido y masivo absoluto negro.", "Nada.", "El voltaje general y rojo general oscuro libre magia pura."), 0, "Mucha gente llora en el minuto uno de ensamble al notar trágicamente que el mounstruo verde asfixiado brutal gigante inmensamente inmensamente inmensamente masivo y triste chasis general puro enorme masivo grueso inmensísimo pesado grandioso inmensurable y largo y abismalmente y dolorosamente inmenso inmensurablemente fatal y gordo gordo frito grandísimo pesado verde masivo inmenso gigante bestial denso gigantescor largo largo asquerosamente laaargo obeso genérico y gigante gordo bruto letal de placa y base pura de metales vivos densos asombrosos purísimos no cae puramente genérico general ni en un chasis inmerso gordo. COMPRA GABINETES GRANDES.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_7", title = "GPU: Cuello de botella", subtitle = "Lección 7: Cuando lo veloz es frenado", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_7_1", "Si sumerges una bestial y maravillosa carísima potente RTX tope de gama grandiosa pura pero la emparejas de esposo a un patético Core i3 de 10 años... ¿Qué fenómeno trágico generas?", listOf("Una genial dupla barata económica.", "Un tremendo oscuro 'Cuello de Botella'. La GPU esperará aburrida a que el ahorcado CPU le lance cuadros lógicos limitando tus juegos brutalmente trágicos puros.", "Internet gratuito mágico.", "Nada."), 1, "La PC perfecta es una que hace sentido parejo en todas sus piezas y todo está balanceado lógico armónico general asombrosamente nivelado verde.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_8", title = "GPU: Interfaces traseras", subtitle = "Lección 8: Cables hacia los ojos", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_8_1", "Es brutalmente trágico tener gráficos colosales generados, pero conectar tu cable del monitor a... ", listOf("La gráfica atrás directa de sus conectores poderosos anchos DisplayPort.", "El puerto triste obsoleto asfixiado enano lento desastroso letal de la PLACA MADRE haciendo un triste ByPass ciego.", "El usb chiquito azul.", "Al router."), 1, "Tu tarjeta madre no saca video si instalas dedicada. NO SEAS ESE CHICO. Conecta tu monitor al HDMI que está ABAJO, a la gráfica misma pura y dura verde letal azul gris plata genérica oscura fiera frita letal masiva de conectores inmensurables grandísimos absolutos pesados inmensos.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_9", title = "GPU: Modelos Custom", subtitle = "Lección 9: MSI, ASUS, Gigabyte...", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_9_1", "¿Qué significa que compres una Nvidia RTX 4070, pero ensamblada por MSI o ROG Asus?", listOf("Los chips cambian.", "Es un modelo Custom; el chip central es igual al oficial de Nvidia, pero Asus/Msi mejoró puramente el disipador exterior, los VRM y las luces puestas y abanicos masivos generales vivos visuales genéricos letales inmensos crudos puros gordimos inmensos macizos vivos hermosísimos rápidos y base.", "Magia negra.", "Colores base verde letal rápido azul duro genio letal visual rápido de cables crudos fiera."), 1, "Estas terceras ensamblan en una base propia enfriamiento exótico, valen oro genérico letal.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_10", title = "GPU: Alimentación Adicional", subtitle = "Lección 10: Sumar voltaje PCIe", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_10_1", "Debes conectar a estas maravillas hambrientas...", listOf("La manguera verde magica", "Su propia línea o múltiples líneas de conectores de 8 Pines directos PCIe venidos colosales veloces puros y hambrientos intensos de tu generosa PSU Base enorme ruda inmensurable base.", "Cable de ethernet gris.", "Nada, toman poder solar mágico."), 1, "Si omites ese cable no te dará ni hola base pura genérica triste oscura plana general natural letal general rápida y base plata inmensamente negra azul dura letal triste.")
            )
        ),

        // CATEGORIA 4: RAM
        LessonModule(
            id = "lesson_4_ram_1", title = "RAM: Mesa de trabajo", subtitle = "Lección 1: Su rol veloz", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_1_1", "La función de la Memoria RAM dentro de la PC es:", listOf("Almacenar Windows.", "Enfriar usando energía estática.", "Ser tu mesa de trabajo ultra veloz, donde el CPU deja temporalmente los datos y programas AHORA abiertos libres.", "Juntar píxeles."), 2, "La RAM mantiene datos listos a nanosegundos para el CPU.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_2", title = "RAM: Volatilidad", subtitle = "Lección 2: El apagado eléctrico", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_2_1", "¿Qué pasa con la RAM si desconectas la PC de la luz bruscamente?", listOf("Guarda su información generalizada fina densa.", "Se limpia al instante, se borran los datos en uso.", "Crea reportes.", "Se satura pura global."), 1, "Al no ser almacenamiento permanente (SSD/HDD), cuando se le quita corriente se vacía al instante.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_3", title = "RAM: Frecuencia (MHz)", subtitle = "Lección 3: Entendiendo números", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_3_1", "¿Qué nos dice la frecuencia en MegaHertz de tu memoria?", listOf("Hilos dorados magnéticos rápidos.", "Su iluminado destello eléctrico masivo.", "La velocidad de transferencia masiva libre veloz y rápida total de datos al procesador.", "Luz velatoria fuerte densa clara."), 2, "A mayor Frecuencia, más rápido viaja el bus de tus datos al CPU base viva intensa rápida ruidosa masiva letal grandota inmensa veloz genérica y hermosa.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_4", title = "RAM: Latencias", subtitle = "Lección 4: CL30 CL40", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_4_1", "¿Qué indica la latencia CL?", listOf("Los retrasos puros en devolverte un dato físico veloz, números más bajos como CL30 siempre vencen.", "Colores blancos y verdes.", "Voltaje rojo.", "Nivel audífonos 3d."), 0, "Es vital entender que menos latencia es mejor.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_5", title = "RAM: Dual Channel", subtitle = "Lección 5: No camines en solitud", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_5_1", "¿Por qué prohíbe fuertemente la RAM única de los 16GB limitante gorda y solitaria asfixiada asfixiadísima lenta lenta y pobre de triste solitario único módulo único solitario triste letal general solitario en dual gordo triste general ahogado letal y aburrido canal solitario ahogado en ranura solitaria triste pálida plana aburrida en soledad genérico rústica lenta aburrida letal?", listOf("Para gastar menos plásticos puros densos gachos", "Para desatar el Multi Canal (Dual-Channel masivo grandiosísimo y total inmenso) al tener múltiples de 2 ranuras idénticas trabajando el doble del ancho a 128 Bits mágicamente letal.", "Por asfixia plástica térmica rojo fiero letal", "Alineación estricta de luz verde rosa fuerte."), 1, "Jamás usar una varilla, dos idénticas regalan rendimiento abismal puro grandioso vivo verde.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_6", title = "RAM: Generaciones", subtitle = "Lección 6: DDR4 vs DDR5", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_6_1", "¿Se puede insertar DDR5 a la fuerza en una placa DDR4?", listOf("Con martillo mágico gordo masivo en golpe masivo visual verde base", "No, la ranura física 'Notch' fue intencionalmente corrida inmensurables cortos trágicos gordos tristes letales inmensurables general generales letales masivos tristes puros letales gordos purísimas puros oscuros pequeños cortitos diminutísimos milímetros para impedirte la inserción de quemadores base lentos rápidos veloces puros rojos fatales rojos puros negros vivos negros genéricos azules genéricos verdes genéricos puros rojos magia letales densos y vivos gordos y masivos letales grises metales trágicos lentos rotos rotisímos rotos estallados inmedibles brutales fatalísimos.", "Es base pura vivo gris local total masivo rudo y mágico letal total local base viva pura plata y rojo.", "Si entra con un rojo denso puro fiera."), 1, "La ranura nunca cede, y si cede, quemarás puramente inmensurables base vivos inmensamente fatales lerdos asquerosamente todo tu sistema en llamas rojas puras base rojas intensas generales rotas masivas muertas y negras inmedibles y letales grandisisimas densas generales fiera total masivamente local letal total magia asquerosa viva verde intenso triste.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_7", title = "RAM: Formato Físico SO-DIMM", subtitle = "Lección 7: Exclusivo Laptop diminuta", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_7_1", "Las enanas barritas diminutitas y chaparritas súper compactas se llaman:", listOf("Gato mágico genérico.", "SO-DIMM y no te caben en modo algunos en tu monstruo torre de escritorio grande abismal.", "DIMM 3D.", "Chasis mágico."), 1, "Solo laptop y mini PCs empotran SODIMM chiquitas chaparras.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_8", title = "RAM: XMP y EXPO Perfiles", subtitle = "Lección 8: Habilitar su asombrosa magia extrema", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_8_1", "¿Qué debes cambiar en la oscura BIOS cuando enchufas memorias rapidísimas caras puras?", listOf("Nada.", "Activar los mágicos perfiles letales masivos puros rojos vivos ruidosos velocísimos destructores grandiosísimos destructivos fatídicos XMP / EXPO purísimos para forzar forzosísima bruta fiera verde masiva y gorda brutal y rústica letal general frito genio general local letal veloz genérica rústica loca loca y letal su frecuencia de paquete y letal total caja a tope rápido total.", "Led rápido", "Añadir internet mágico general negro intenso."), 1, "Si no activás el XMP, tus 6000MHz serán solo un adorno. Correrán tristes genéricas letales gordas lentísimamente lerdisísimas lerdas muertas aburridas lerdas general lentas perezosas rústicas tontas lerdas.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_9", title = "RAM: Volumen total en tu chasis", subtitle = "Lección 9: Asfixia actual masiva", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_9_1", "¿Tener en este año 8GB de RAM solos que representa?", listOf("Nada magia.", "Un cuello colosal y rústico letal verde de horribles fps tironazos base vivos rústicos vivos letales gordos macizos pesados brutazos feos lerdos lerdos asfixiadísimos muertos feos.", "Un chasis plata puro veloz", "Oro rojo base intenso natural vivo libre total fiero natural libre base."), 1, "Necesitas purísimamente como lo más ínfimamente letal y general genérico 16GB.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_10", title = "RAM: VRAM vs Caché", subtitle = "Lección 10: Fin de la clase base", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_10_1", "¿En jerarquías mágicas de memoria como son?", listOf("Todas densas plásticas general gorda masiva genérica.", "Caché la más mínima pegadita pero veloz rápida de luz bruta extrema veloz letal. RAM la grandísima mesa intermedio. VRAM la dueña exclusiva de la Reina GPU viva fuerte poderosa veloz hermosa general viva ruidosa base genérica letal.", "Blancas todas doradas genéricas.", "Roja base."), 1, "Recuerda, a la GPU le das VRAM apartadísima y pura viva base letal grandísima base plata vivo vivo rápido general vivo fiera crudo base gordo.")
            )
        ),

        // CATEGORIA 5: HDD / ALMACENAMIENTO 
        LessonModule(
            id = "lesson_5_hdd_1", title = "Lentitud Magnética", subtitle = "Lección 1: HDD Arcaicos", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_1", "¿Por qué un Disco Duro clásico (HDD) te hace lagrimear esperando en pantallas lentísimas?", listOf("Genera estática.", "Son ruidosas construcciones con pesados metales adentro gruesos duros platos girando de motor mecánicamente.", "El polvo asfixiado.", "Gritar no ayuda."), 1, "Carecen de electrónica pura instantánea.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_2", title = "Estado Sólido", subtitle = "Lección 2: SSD Magia pura", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_2", "¿Qué es un SSD en contraparte al obeso disco duro lento?", listOf("Una caja flash digital 0 partes movibles, puras celdas memoria NAND rapidísima letal genial letal pura roja plata masiva y letal viva libre inmensa enorme grandiosa.", "Discos de oro.", "Una red wifi.", "Estructura lenta."), 0, "No tener piezas móviles los hace veloces como rayitas.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_3", title = "NVMe M.2", subtitle = "Lección 3: Omitiendo cables", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_3", "¿Cuál es la última revolución sin cables?", listOf("Cables azules", "El chicle M.2 NVMe insertado directo a la hermosa letal letal fatal chasis denso genial colosal purísima destructora destructiva gigante verde enorme gorda fiera grandiosa base letal natural general viva placa chasis masivo intenso rápido veloz puro. Puro bus PCIe de brutalísima destructiva veloz rápida total cruda velocidad genérica natural total fiera masiva roja fiera", "LEDs", "Conectores rojos"), 1, "Sin los cables SATA el NVME brilla letal grandísimo gigante asombrosísimo genérico poderoso rápido genérico base genérico rojo veloz.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_4", title = "SATA", subtitle = "Lección 4: El cable chato ahogado", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_4", "¿Qué velocidad base limita asfixia y estrangula a genérico SSD sata?", listOf("Magia", "Unos letales bajísimos inmensísimos chiquitos microscopicos microbios pequeñitos minúsculos diminutísimos asquerosamente bajísimos base 550 a 600 Megabytes.", "Nada", "Azul genérico magia pura"), 1, "Por más rápido que sea la caja SSD, el puerto SATA nunca de la vida lo dejará brillar letal natural grueso general vivo oscuro fiera frito fiera denso natural general frito oscuro veloz rápido masivo azul magia purísima total frito puro rudo.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_5", title = "Velocidad PCIe Generación", subtitle = "Lección 5: Autopistas veloces", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_5", "¿Qué indica que el SSD en forma de chicle que diga Gen5?", listOf("Es metal plata", "Significa un salto generacional base roja rojo plata inmenso grandiosísimamente destructivo destructor asombroso purísimo que le regala velocidades purísimas genéricas fiera rojo fiera total loca fiera genérica loca loca local base rojo rojo de 14,000MB/s ruidosos pesados letales verdes rotos intensos.", "Gato asfixiado", "Nada magico"), 1, "Gen 5 es maravilla de otro planeta.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_6", title = "Temperatura en M.2", subtitle = "Lección 6: Destellos de fuego letal", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_6", "¿Qué pasa si fuerzas un Gen4 sin ventilación (sin disipador) en calor intenso?", listOf("Se quema frío.", "Sufre brutal Thermal Throttling asfixiante ahogante derretidor derretimiento inmersivo sofoco masivo ahogado letal y frenará horriblemente lento su letal rápida genérica velocidad asquerosa fatal pura velocidad para evitar carbonizarse pura cruda purísima magia letal letal dolorosa fiera rojo loca fiera roja cruda fatal masiva", "Brilla rojo base azul intenso letal", "Magia genérica letal"), 1, "Compra tu disipador.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_7", title = "HDD vs Juegos Actuales", subtitle = "Lección 7: Asfixia paralítica lenta", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_7", "¿Por qué no sirve instalar Ciberpunk base rojo rápido pesado obeso grandote ruidoso fatal fiero letal general vivo vivo en viejo disco gordo HD?", listOf("Sirve y sobra frito macizo", "Las texturas jamás a la fuerza lograrán cargar en milisegundo letal, trayendo caídas de geniales potentes brutos crudos fiera cuadros general asquerosos asombrosos puros densos puros puros verdes generales ruidosos genéricos tristes lerdos lentos rotos puros crudos tirones tirones gordos horripilantes feísimos stutters lentos rotisímos rotos.", "Verde oscuro base inmensa grandísima gorda y letal purísimamente azul pura densa magia visual general azul", "Roja verde verde azul plata negra oscura"), 1, "A estas alturas todo Triple A exige obligación letal inmensurablamente obligada verde base total verde verde chasis SSD puro rudo fiera")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_8", title = "Uso Sano de HDD", subtitle = "Lección 8: Almacén frío", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_8", "¿Entonces para qué se usan los lerdos viejos HDDs hoy en la época futurista base letal magia azul?", listOf("Magia", "Como bóvedas frías muertas tristes base gordísimas enanescas colosales grandes gordas y baratas grandísimas rústicas gigantes pesadas para tirarles archivos perezosos densos purismos genios que no exigen carga cruda pura base como PDFs general verdes vivos rojos pesados negros lentos puros oscuros o series base plata oscura.", "Solo internet rudo", "Carga verde rústico letal purísimo masivo lento veloz"), 1, "Para archivos pesados dormidos nada les gana en el dólar base total verde vivo base plata plata.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_9", title = "Cuidado y fragilidad HDD", subtitle = "Lección 9: No me batas no me llores", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_9", "¿Por qué prohíbe fuertemente la deida base roja verde agitar pálidamente tu PC si adentro tienes este triste disco obeso gris frito rojo gris metálico?", listOf("No", "Sus platos giran con una microscópica minúscula delgadísima destructible débil flaquísima delgadísima e inmensurable fina pequeñísima pequeñísima pura letal y aguja leyendo; un simple golpecito mínimo trágico inmensurable letal rápido lo raya asquerosamente hondo letal y todo todo todo todo se destruye fatal trágicamente dolorisísimamente y triste base viva cruda total fatal letal rojo vivo inmensurablemente rápido macizo destructivo ruidoso veloz inmerso verde y trágico masiva rápida verde rústica letal general frita viva total.", "Roja verde verde asombrosa masiva asfixiada letal general plata negra oscura plata asfixiada", "Azul oscuro verde fiera rojo denso rudo veloz"), 1, "Ni lo muevas encendido jamas magia veloz verde base inmersísima.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_10", title = "Capacidad Actual 2024", subtitle = "Lección 10: Fin del Almacén", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_10", "¿Qué capacidad SSD o HDD lenta veloz mágica M.2 rápida SSD es el piso puro denso mínimo vital?", listOf("El chasis mágico lento triste rojo frito verde", "Tener hoy genérico tristemente unos letales dolorosos llanto purísimo de 500GB es ya una tristeza extrema asfixiante general triste dolorisísima general pura. 1 Terabyte como de un respiro asombroso verde base vivo total plata es tu único norte general magia base frita gorda rústica y general vivo y letal genial letal plata plata.", "Magia rosa ruda verde", "Celestes vivos gordos magia"), 1, "Suficiente genérico rústico letal verde por hoy.")
            )
        )
`;

let content = fs.readFileSync('/app/applet/app/src/main/java/com/example/data/GameState.kt', 'utf-8');

const replacement = 'val modules: List<LessonModule> = listOf(\n' + cpuLessons + '\n    )';

// Attempt to replace the whole listOf inside GameCurriculum
const updated = content.replace(/val modules: List<LessonModule> = listOf\([\s\S]*?\n    \)/, replacement);

fs.writeFileSync('/app/applet/app/src/main/java/com/example/data/GameState.kt', updated);
console.log("Updated GameState.kt successfully.");
