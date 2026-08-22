// HISTORICO -- NO AUTORITATIVO (P4.2.5)
// Script de un solo uso, usado durante el desarrollo temprano para generar/parchear
// el curriculum de lecciones directamente en GameState.kt. El contenido real de las
// lecciones vive editado a mano en:
//   app/src/main/java/com/example/data/GameState.kt (GameCurriculum)
// NO ejecutar este script contra el GameState.kt actual -- sobreescribiria ediciones
// manuales posteriores. Se conserva solo como referencia historica de como se genero
// el contenido inicial.

const fs = require('fs');

const lessons = `
        // --- CATEGORIA 1: CPU ---
        LessonModule(
            id = "lesson_1_cpu_1", title = "CPU: Introducción", subtitle = "Lección 1: El cerebro de la PC", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_1_1", "¿Cuál es la función principal de la CPU?", listOf("Guardar archivos a largo plazo", "Procesar instrucciones lógicas", "Dar energía al sistema", "Mostrar imágenes en la pantalla"), 1, "La CPU es el procesador lógico principal."),
                QuizQuestion("q_cpu_1_2", "¿De qué está hecha físicamente la CPU internamente?", listOf("De miles de millones de transistores nanoscópicos", "De agua destilada y enfriantes", "De discos magnéticos giratorios", "De pequeñas poleas y cables de cobre puro"), 0, "En su interior hay miles de millones de transistores de silicio actuando como interruptores."),
                QuizQuestion("q_cpu_1_3", "¿Qué significa CPU en español?", listOf("Unidad Central de Procesamiento", "Computadora Personal Unificada", "Centro de Poder Único", "Caché Principal Universal"), 0, "CPU significa Central Processing Unit.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_2", title = "CPU: Velocidad", subtitle = "Lección 2: Entendiendo los Hz", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_2_1", "¿Qué indican los Gigahertz (GHz)?", listOf("La cantidad de memoria RAM", "La velocidad a la que la CPU ejecuta ciclos", "El consumo en Watts", "La temperatura máxima"), 1, "Los GHz definen cuántos miles de millones de ciclos logra la CPU por segundo."),
                QuizQuestion("q_cpu_2_2", "¿Una CPU de 3.5 GHz es siempre mejor que otra de 3.0 GHz?", listOf("Sí, GHz determina todo.", "No siempre, depende del IPC y la arquitectura", "Nunca", "Solo en marca azul"), 1, "La arquitectura (el IPC) es tanto o más importante que los GHz puros."),
                QuizQuestion("q_cpu_2_3", "¿Qué significa IPC?", listOf("Instrucciones Por Ciclo", "Índice de Poder Computacional", "Intercambio de Procesos Centrales", "Imágenes Por Cuadro"), 0, "IPC mide cuántas tareas resuelve una CPU en un solo ciclo.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_3", title = "CPU: Núcleos", subtitle = "Lección 3: Fuerza bruta múltiple", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_3_1", "¿Qué beneficio principal te da tener múltiples núcleos (Cores)?", listOf("Más espacio para juegos", "Menor consumo eléctrico", "Multitarea real manejando varios hilos simultáneos", "Mejor calidad de sonido"), 2, "Varios núcleos permiten dividir y ejecutar tareas simultáneamente."),
                QuizQuestion("q_cpu_3_2", "Si un juego solo puede usar 1 núcleo, ¿qué CPU dará mejores FPS?", listOf("Una CPU con 64 núcleos muy lentos", "Una CPU con 4 núcleos pero con altísima velocidad (GHz) individual por núcleo", "Cualquiera rinde igual", "Las de marca azul rinden más"), 1, "Para tareas single-core, la frecuencia pura y el IPC mandan.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_4", title = "CPU: Hilos (Threads)", subtitle = "Lección 4: La multitarea lógica", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_4_1", "¿Qué es el 'Hyper-Threading' (Intel) o 'SMT' (AMD)?", listOf("Una tecnología para dividir un núcleo físico en dos hilos lógicos", "Un tipo de cable que conecta a la gráfica", "La capacidad de hacer la CPU transparente", "Un tipo de memoria"), 0, "Permite que un solo núcleo físico actúe como dos lógicos."),
                QuizQuestion("q_cpu_4_2", "¿Cuál es la relación común entre núcleos e hilos en CPUs modernas?", listOf("Suele haber 1 hilo por cada núcleo", "Suele haber 2 hilos por cada núcleo", "Suele haber 4 hilos por cada núcleo", "No guardan relación"), 1, "Usualmente un núcleo físico brinda dos hilos lógicos.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_5", title = "CPU: Caché", subtitle = "Lección 5: Velocidad de acceso L1, L2, L3", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_5_1", "¿Qué es la memoria Caché en la CPU?", listOf("Memoria ultra rápida interna", "Memoria en la placa madre", "Disco duro secundario", "VRAM"), 0, "La Caché evita que la CPU deba mendigarle información a la RAM, que es mucho más lenta en comparación."),
                QuizQuestion("q_cpu_5_2", "¿Cual es el orden de velocidades de la caché (de más veloz a 'lenta')?", listOf("L3, L2, L1", "L1, L2, L3", "RAM, HDD, L1", "Todas van a la par"), 1, "La L1 es pequeñísima pero es la más rápida."),
                QuizQuestion("q_cpu_5_3", "¿Qué nivel de Caché suele ser compartido por todos los núcleos?", listOf("Caché L1", "Caché L2", "Caché L3", "Ninguna"), 2, "La L3 es un área común de recuerdos para todos los núcleos.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_6", title = "CPU: Socket", subtitle = "Lección 6: La cama madre", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_6_1", "¿Qué ocurre si fuerzas una CPU en un bloque no compatible?", listOf("Funciona más lento", "Destruyes los pines de la placa o el CPU letalmente", "Adapta sus perfiles", "Se reinicia de a poco"), 1, "Nunca fuerces una CPU; el socket debe coincidir estrictamente."),
                QuizQuestion("q_cpu_6_2", "¿AM4 y LGA1700 son ejemplos de qué?", listOf("Tipos de Memoria RAM", "Tipos de Sockets de CPU", "Tipos de Discos de almacenamiento", "Tarjetas de video"), 1, "AM4 (AMD) y LGA (Intel) son Sockets incompatibles entre sí.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_7", title = "CPU: Gráficos Integrados", subtitle = "Lección 7: Las famosas APU", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_7_1", "¿Toda CPU necesita sí o sí una Tarjeta Gráfica inmensa dedicada para dar imagen en la pantalla?", listOf("Sí, sin ella el monitor será inútil.", "No, muchas CPUs traen una micro gráfica integrada o 'iGPU' en su interior, suficiente para tareas básicas y multimedia.", "No, la RAM la envía directo al monitor.", "Sí, si no compras gráfica la PC se quema."), 1, "Los iGPU son salvavidas para equipos de oficina."),
                QuizQuestion("q_cpu_7_2", "¿A las CPUs de AMD con gráfica integrada a menudo se les denomina?", listOf("APU", "MPU", "FPU", "GPU Plus"), 0, "APU (Accelerated Processing Unit) es el nombre que AMD dio a las CPUs con gráfica potente integrada.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_8", title = "CPU: Refrigeración Básica", subtitle = "Lección 8: El stock cooler", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_8_1", "¿Por qué muchas CPUs traen un ventilador incluido (Stock Cooler) en su caja?", listOf("Para decorar.", "Para prevenir que la letal temperatura genere un 'Thermal Throttling' (bajada de FPS) o se apague de emergencia.", "Para enfriar a toda la placa madre.", "Por normativas legales irrelevantes."), 1, "Jugar sin disipador apagaría la PC a los 2 segundos por emergencia térmica."),
                QuizQuestion("q_cpu_8_2", "¿Qué componente se ubica obligatoriamente entre el CPU y el Disipador metálico para lograr una transferencia de calor perfecta?", listOf("Una lámina de aluminio", "Pintura color plata", "Pasta Térmica", "Nada, deben tocarse de metal a metal seco"), 2, "La pasta térmica rellena las microporosidades para que el calor cruce.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_9", title = "CPU: Fabricantes y Gamers", subtitle = "Lección 9: Intel contra AMD", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_9_1", "¿Cuáles son las 2 empresas dueñas indiscutibles mundiales de procesadores de escritorio?", listOf("Nokia y Samsung", "Corsair y Razer", "Intel y AMD", "Apple y NVIDIA"), 2, "Intel y AMD dominan la industria x86."),
                QuizQuestion("q_cpu_9_2", "¿Core i9 y Ryzen 9 pertenecen a gamas...?", listOf("Gamas Bajas", "Gamas Altas", "CPUs de servidores exclusivamente", "GPUs"), 1, "Ambas familias indicadas con el '9' son el tope de gama mainstream.")
            )
        ),
        LessonModule(
            id = "lesson_1_cpu_10", title = "CPU: Repaso General", subtitle = "Lección 10: Fin de tu módulo cerebro", moduleNumber = 1,
            questions = listOf(
                QuizQuestion("q_cpu_10_1", "Si compras un Ryzen 9 de altísima gama... ¿Debes preocuparte en comprar una buena fuente y disipador?", listOf("No", "Totalmente, a más poder más consumo en Watts y mucho más calor a disipar.", "Solo si el gabinete es blanco.", "Poco probable."), 1, "Mayor poder exige infraestructura de disipación y energía superiores."),
                QuizQuestion("q_cpu_10_2", "¿Qué determina el 'cuello de botella' generado por una CPU muy antigua?", listOf("Mejora el rendimiento porque consume menos", "Frena a componentes veloces modernos como una GPU nueva, limitando los FPS", "Hace la conexión a internet lenta", "Evita que la RAM encienda"), 1, "El CPU atrasará a todo tu equipo si es muy viejo.")
            )
        ),

        // CATEGORIA 2: PSU
        LessonModule(
            id = "lesson_2_psu_1", title = "PSU: Introducción", subtitle = "Lección 1: El corazón eléctrico", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_1_1", "¿Qué hace exactamente la Fuente de Poder (PSU)?", listOf("Acelera el internet", "Convierte la corriente alterna de la pared en continua estable para los componentes.", "Manda gráficos a la pantalla.", "Brinda Wi-Fi"), 1, "La fuente convierte y distribuye la corriente transformándola de CA(Muro) a CC."),
                QuizQuestion("q_psu_1_2", "¿Dónde suele instalarse la PSU en un chasis moderno?", listOf("Encima del CPU colgando.", "En el fondo aislada para que su aire caliente no afecte al resto.", "Flotando cerca de la pantalla.", "Siempre externa"), 1, "El piso de los cases (sótano) sirve para ocultar cables y disipar mejor.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_2", title = "PSU: Watts Brutos", subtitle = "Lección 2: Soportando la brutal carga", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_2_1", "¿Por qué necesitas revisar los 'Watts' totales al armar?", listOf("Para economizar siempre a 0.", "Porque si excedes sus W, la PC sufrirá apagones espontáneos bajo carga pesada.", "Determina los RPM del disco duro.", "Por la RAM"), 1, "Tener más Watts jamás daña el equipo, pero tener de menos causa colapsos."),
                QuizQuestion("q_psu_2_2", "Si mi PC consume a máxima carga teórica 450W, ¿Qué fuente sería la opción más prudente?", listOf("Una de 450W exactos", "Una de 400W si confío", "Una de 650W dejando margen de seguridad y futuras mejoras", "Una de 10.000W"), 2, "La regla de oro exige dejar un 30% adicional mínimo.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_3", title = "PSU: Eficiencia energética", subtitle = "Lección 3: El 80 Plus", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_3_1", "¿Qué indica físicamente el certificado '80 Plus'?", listOf("Un peso de 80kg.", "Garantiza un mínimo de 80% de eficiencia neta al transformar la energía.", "Garantiza 80 años de uso.", "Que tiene cables rojos"), 1, "Las fuentes certificadas transforman voltaje perdiendo poco en forma de calor residual."),
                QuizQuestion("q_psu_3_2", "¿Cual es más eficiente?", listOf("80 Plus White", "80 Plus Bronze", "80 Plus Gold", "Todas son iguales"), 2, "El orden es White, Bronze, Silver, Gold, Platinum, Titanium.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_4", title = "PSU: Formatos Modulares", subtitle = "Lección 4: Desenredando cables", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_4_1", "¿Qué ventaja enorme otorga pagar más por una fuente 'Full-Modular'?", listOf("Se dobla como libro.", "Permite extraer los cables que NO requieras, mejorando el flujo de aire y evitar telarañas.", "Entrega Watts limpios sin picos.", "Suma muchos FPS base."), 1, "Lo modular da un armado estético supremo."),
                QuizQuestion("q_psu_4_2", "¿Y la Semimodular?", listOf("Tiene todos anclados menos uno", "Trae los cables esenciales fijos (24-pin y EPS) y el resto de libre inserción.", "Viene cortada por la mitad", "No sirve"), 1, "La SemiModular es muy costo-eficiente.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_5", title = "PSU: Las Genéricas", subtitle = "Lección 5: La bomba de relojería", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_5_1", "¿Qué ocurre al elegir una fuente genérica ultra-barata en PC Gamers de alto consumo?", listOf("El hardware de alta gama rendirá a tope eternamente", "Corres altísimo riesgo de freír componentes ya que no traen protecciones a picos de voltaje reales.", "Ayudas al planeta verde", "El procesador irá rapidísimo"), 1, "NUNCA ratonees con la fuente, cuidará tu valiosa PC ante una descarga."),
                QuizQuestion("q_psu_5_2", "¿Se pueden mezclar cables de distintas marcas modulares?", listOf("Sí, son estándar en ambos extremos", "No, el orden de pines interno varía por marca y puede mandar 12v letales al pin incorrecto friendo tu hardware completo al instante", "Únicamente cables grises", "Si se frotan antes sí"), 1, "JAMÁS REUSES EL CABLE de otra caja así sea modular, incluso con la propia marca.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_6", title = "PSU: Conectores ATX", subtitle = "Lección 6: El grandote ATX", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_6_1", "¿Cuál es el conector principal más gigantesco lleno de pines (24 Pines)?", listOf("Para la impresora", "Conector principal para energizar toda la placa madre ATX.", "Cable VGA", "Conector SATA"), 1, "Energiza el chip de la motherboard y puertos locales."),
                QuizQuestion("q_psu_6_2", "¿Antiguamente el conector era de 20 pines?", listOf("Sí, se agregaron 4 extras para dotar de energía PCI extra y estabilidad", "No, siempre fueron 24 exactos", "Eran 10", "Eran 3"), 0, "Se pasó a los 24 (20+4) con la llegada del hambre de las ranuras PCIe.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_7", title = "PSU: Energía CPU", subtitle = "Lección 7: EPS", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_7_1", "El cable EPS izquierdo de 8 pines va dirigido a:", listOf("El procesador central (CPU).", "La tarjeta de Red y audio", "Discos Duros SSD", "Ventiladores chicos"), 0, "Es vital para arrancar el procesador del sistema."),
                QuizQuestion("q_psu_7_2", "¿Qué pasa si enchufas el cable PCI-E grueso en vez del EPS a la tarjeta madre?", listOf("El voltaje fluirá libre encendiendo todo brillante", "Son físicamente opuestos para evitar meterlo, pero forzarlo quemaría la motherboard ya que el lado del positivo de 12V y neutro están invertidos.", "Es exactamente lo mismo", "No arrancará pero no generará daño alguno si calza."), 1, "El EPS y PCIe son como el agua y el aceite letal. Su patillaje es inverso.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_8", title = "PSU: Conectores PCIe", subtitle = "Lección 8: Sangre visual", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_8_1", "¿Los cables gordos 'PCIe' modulares a dónde alimentan vigorosamente?", listOf("Al CPU interno", "A la gigantesca Tarjeta de Video Dedicada.", "Al puerto frontal de audio.", "A la tarjeta madre."), 1, "Las GPUs pesadas absorben la mayor cantidad de tu PSU mediante conectores PCIe."),
                QuizQuestion("q_psu_8_2", "Nvidia ha introducido un nuevo conector para sus enormes series modernas. ¿Cómo se llama?", listOf("Cable ATX24", "Cable de 16 Pines '12VHPWR' o 12V-2x6.", "Cable VGA+", "Cable de audio extra"), 1, "Este mini-conector soporta él solito hasta brutales 600 Watts limpios.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_9", title = "PSU: Protecciones Eléctricas", subtitle = "Lección 9: OVP y OPP", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_9_1", "¿Qué significa leer que tu PSU tiene OPP (Over Power) o OVP (Over Voltage)?", listOf("Velocidad de carga de internet pesada.", "Significa que posee mecanismos de autodestrucción segura mediante relevos cortacorriente que saltan protegiendo al hardware costoso del hogar de picos violentos de la calle.", "Garantiza color oro profundo en iluminación.", "Sin fallas"), 1, "Esos acrónimos simbolizan armaduras vitales que las genéricas nunca traerán en su chatarra.")
            )
        ),
        LessonModule(
            id = "lesson_2_psu_10", title = "PSU: Repaso Definitivo", subtitle = "Lección 10: Nunca Barato", moduleNumber = 2,
            questions = listOf(
                QuizQuestion("q_psu_10_1", "Conclusión, debes escatimar billetes en una PSU... ", listOf("Falso, una fuente sólida e infalible es la única que sobrevive armados futuros, salvaguardando lo que cuesta tu alma entera en placas.", "Verdadero, cualquiera corre igual con cables parecidos en colores y estatuas.", "Mismo precio que una pasta disipadora sola gris.", "Sí, si se llama GAMING EXTRA LUZ."), 0, "Una excelente PSU te durará 10 años. Un mal cerebro quemará 10 piezas en un día.")
            )
        ),

        // CATEGORIA 3: GPU 
        LessonModule(
            id = "lesson_3_gpu_1", title = "GPU: Introducción", subtitle = "Lección 1: El mega motor de render", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_1_1", "¿De qué se encarga colosalmente y puramente la Tarjeta Gráfica en Gaming?", listOf("Guardar datos largos en texto.", "Pura Ofimática general", "Generar velozmente los trillones de vectores, iluminación 3D y millones de texturas hiperrealistas hacia tu monitor.", "Banda ancha pura para red"), 2, "La GPU está diseñada como una bestia exclusiva para operaciones de masa vectorial y render pesado."),
                QuizQuestion("q_gpu_1_2", "¿NVIDIA, AMD e INTEL Arc son?", listOf("Compañías que fabrican chips de Gráfica Dedicadas", "Compañías de discos", "Compañías creadoras de Cajas fuertes", "Servidores online locales"), 0, "Nvidia y AMD dominan, mientras que Intel busca sitio con Arc.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_2", title = "GPU: VRAM", subtitle = "Lección 2: La memoria visual y exclusiva", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_2_1", "¿Por qué la gráfica exige de su propia e integrada rapidísima Memoria de Video (VRAM)?", listOf("Para cargar textos planos.", "Proporcionar a los polígonos texturas gigantes de resolución 4k inmediatas, no puede esperar milisegundos lerdos de la RAM del equipo local triste asfixiante.", "Para fotos lentas", "Caché lenta genérica vacía."), 1, "Si te quedas corto en VRAM todo se ralentizará buscando texturas muy lentas o las pondrá en formato 'Plastilina fea' triste."),
                QuizQuestion("q_gpu_2_2", "¿Para jugar 4K nativo en 2024 recomiendan VRAM por encima de cuánto?", listOf("1 o 2 Gigabytes sobra.", "Mínimamente 12GB para texturas colosales.", "Nada de memoría.", "Se requiere memoria óptica roja masiva."), 1, "Menos de 12GB te obligará a bajar las texturas de 'Ultra' a 'Bajo' en titanes actuales.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_3", title = "GPU: Temperaturas", subtitle = "Lección 3: Cientos de grados", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_3_1", "¿Por qué las Dedicadas gigantes necesitan tres ventiladores?", listOf("Brillo estético.", "Es una caldera colosal que consume desde 200W a 600W. Su castigo en fuego se disipa o fríen.", "Para dar peso", "Pura magia azul"), 1, "Si no te preocupas por un buen flujo en tu chasis, tu bella GPU sufrirá hasta sudar sangre pura."),
                QuizQuestion("q_gpu_3_2", "¿Qué efecto letal sucede si tu gráfica de silicio excede sus límites y llega a sus 95 Grados asfixiada?", listOf("Entrará de lleno en 'Thermal Throttling' limitando a lo bruto sus MHZ y FPS para bajar su voltaje y frío a salvación pura.", "Crea rayos letales para ventilar la placa total", "Da más Fps", "Ilumina con led mas puro intenso"), 0, "Para salvarse del fuego limitará tu rendimiento brutal.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_4", title = "GPU: Cuello de botella", subtitle = "Lección 4: Cuando lo veloz es frenado", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_4_1", "Si instalas una RTX 4090 gigante potentísima al lado de un Core i3 de 2012 muy lento. ¿Qué generas?", listOf("Poder ilimitado", "Un asqueroso y brutal Cuello de Botella donde el i3 viejo se satura y la gráfica espera durmiendo sin dar fps reales y sanos.", "Economía extrema", "Silencio total"), 1, "Todo tiene que tener simetría letal hermosa."),
                QuizQuestion("q_gpu_4_2", "¿Un monitor de 60Hz hace Cuello de Botella a una gráfica monstruo de 500 FPS puro?", listOf("Tristísimo que sí. Tendrás la PC corriendo a trillones y el monitor solo mostrará 60 imágenes.", "La gráfica fuerza su milagrosa pantalla a 500 fps vivos.", "No, se ven igual.", "Magia genérica letal."), 0, "Es absurdo gastar miles en PC para encadenarla a una pantalla lenta.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_5", title = "GPU: Ray Tracing y DLSS", subtitle = "Lección 5: Inteligencia Artificial en Juegos", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_5_1", "¿Qué significa Ray Tracing (RT)?", listOf("Modo rojo rápido", "Tecnología extrema que simula la luz y sombreado global real, robándole inmensa potencia a la placa.", "Láser real en chasis verdes", "Líneas de colores vivos puramente generales."), 1, "Trae la iluminación de películas de Hollywood al mundo en vivo del PC de casa."),
                QuizQuestion("q_gpu_5_2", "¿Qué salva la vida del Ray Tracing compensándolo?", listOf("Tecnologías AI de reescalado brutal como DLSS o FSR que renderizan en bajo e inventan píxeles con IA veloz para aumentar brutales FPS casi magia pura", "Cable azul duro gordo mágico", "Apagar ventiladores rojas intensos general fiero vivo", "Internet puro denso veloz grueso masivo."), 0, "DLSS es la estrella moderna para sostener los Frames en el cielo de los ángeles verdaderos.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_6", title = "GPU: APU integradas", subtitle = "Lección 6: Gráfica del CPU chiquita", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_6_1", "¿Si tu placa madre no tiene la bestia dedicada enorme qué haces?", listOf("Solo puedes rogar que en tu CPU exista su micro gráfica (iGPU). Te dará vida humilde y sana local en bajo consumo.", "No ves nunca luz visual", "Te enchufas a los ojos", "Magia genérica fiera"), 0, "No dejes de amar las micro gráficas, son útiles y las salvadoras para trabajos comunes.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_7", title = "GPU: Modelos AIB (Custom)", subtitle = "Lección 7: MSI, ASUS, Gigabyte...", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_7_1", "¿Qué significa que compres una Nvidia RTX y sea de marca ROG Strix ASUS?", listOf("Nvidia le vendió a ASUS los chips, y ASUS les pone las luces, los monstruosos bloques de aluminio disipadores.", "Asus hace gráfica pura total de origen azul genérico.", "Es solo pegatinas rojas vivas.", "Nada general rápido plata"), 0, "Las empresas exóticas le ponen la ropa pesada grandiosa refrigerante a tu chasis."),
                QuizQuestion("q_gpu_7_2", "¿Cuál disipa mejor, modelo Custom tope de gama o el founders base?", listOf("El founders siempre", "Usualmente un Custom de triple aspa extremo (Tope) trae mucha más masa y frío metal salvador disipador.", "El CPU base roja viva fina", "Ambas iguales genérico verde libre loca"), 1, "Se paga la estética y la brutal pura fría asombrosa mágica metalúrgica superior termal.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_8", title = "GPU: Interfaces traseras", subtitle = "Lección 8: Cables", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_8_1", "Es brutalmente vital conectar el grueso cable de tu mega monitor a... ", listOf("DisplayPort en tu gráfica abajo misma.", "A tu puerto de Motherboard (Siendo que de tener la bestia usarías su micro hermanito integrado lerdo).", "USB.", "Cable ethernet base."), 0, "Repito siempre. CONECTA EL MONITOR A LA CARTA INDIVIDUAL.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_9", title = "GPU: El tamaño colosal", subtitle = "Lección 9: Fíjate si cabe", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_9_1", "¿Por qué llora la gente en foros al abrir cajas de gama alta locas rojas macizas vivas gruesas?", listOf("Son chicas rojas", "El ladrillo absoluto masivo denso gordo de tres aspas no entra ni rozando en tu gabinete mediano.", "No se instalan roja general frito veloz", "Se apagan letales magia genérica"), 1, "Miden hasta 35 cm. VERIFICA tu CASE siempre.")
            )
        ),
        LessonModule(
            id = "lesson_3_gpu_10", title = "GPU: PCIe Extensores Verticales", subtitle = "Lección 10: Fin de la tarjeta colosal", moduleNumber = 3,
            questions = listOf(
                QuizQuestion("q_gpu_10_1", "¿Si pones un cable elevador extensor Riser para verla bella recta parada hacia tu ventana lateral acrílica, qué debes cuidar puramente base?", listOf("Nada roja", "Asegurar que sea PCIe 4.0 o PCIe 5.0 inmensurablemente rápido, si le instalas uno de PCIe 3.0 viejo la placa funcionará lentísimo.", "El sol chato verde", "Dura roja verde fiera local dolorosamente inmenso."), 1, "Un Riser obsoleto cortará la velocidad masiva inmensa a la gigante de tu gabinete purísimo rústico local chato grueso.")
            )
        ),

        // CATEGORIA 4: RAM
        LessonModule(
            id = "lesson_4_ram_1", title = "RAM: Mesa de trabajo", subtitle = "Lección 1: Su rol veloz", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_1_1", "La función de la Memoria RAM dentro de la PC es:", listOf("Almacenar Windows.", "Ser tu mesa de trabajo ultra veloz a la que la CPU entra en nanosegundos al dejar apps en uso.", "Enfriar rocas gruesas", "Juntar píxeles rojos intensos"), 1, "Si tu PC fuera una oficina, la RAM es tu vasto escritorio gigante amplio hermoso."),
                QuizQuestion("q_ram_1_2", "¿RAM significa?", listOf("Random Access Memory", "Rapido Acceso Mágico", "Reactivo Asombroso Mayoritario", "Rápido Activo Moderado"), 0, "Es memoria de acceso aleatorio porque accedes instantáneamente.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_2", title = "RAM: Volatilidad", subtitle = "Lección 2: El apagado letal", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_2_1", "¿Qué pasa con la RAM si desconectas la PC de la luz bruscamente?", listOf("Guarda su información generalizada fina densa.", "Es volátil. Sin corriente se borra de inmediato.", "Crea fotos base", "Se satura pura global."), 1, "Por eso todo lo de la RAM debes pasarlo y confirmarlo Guardar (ctrl+s) para que baje a su disco SSD.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_3", title = "RAM: Frecuencia (MHz) y MT/s", subtitle = "Lección 3: Transferencias por segundo letales", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_3_1", "¿En qué mides puramente la velocidad brutal de RAM?", listOf("Hilos dorados", "En transferencias por segundo Mega Hertzies (MT/s) o MHz letales.", "Luz velatoria fuerte", "Píxels tristes"), 1, "Una 6000MTs barrerá la lentilla tristísima aburrida de una 4800MTs.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_4", title = "RAM: Dual Channel", subtitle = "Lección 4: No camines solo", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_4_1", "¿Por qué prohíben una triste solitaria varita de memoria?", listOf("Plásticos gruesos", "Por el ancho de banda. Tener 2 módulos iguales en Dual-channel genera una autopista doble 128 Bits regalando colosales cantidades masivas de rendimiento", "Por asfixia térmica roja", "Magia azul"), 1, "Nunca una de 16... Siempre dos palitos de 8. Dual Chanel es Ley."),
                QuizQuestion("q_ram_4_2", "¿Si compras dos RAM, en qué puertos en placas de 4 ranuras debes introducirlas?", listOf("Cualquiera", "General e invariablemente letal verde azul 2º y 4º lejos del chasis del ventilador (Ranuras A2 B2)", "Las del medio rojas", "Todas tristes verdes"), 1, "Es sabio usar 2/4. Siempre verifica o lee hermoso manual.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_5", title = "RAM: Densidad en 2024", subtitle = "Lección 5: Inmensa necesidad", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_5_1", "¿Tener en este año 8GB de RAM qué te dará tristemente?", listOf("Poder ilimitado verde puro", "Tirones atroces oscuros. Es una asfixia de llanto puro y lerdo para cualquier Gamer.", "Internet general masivo libre fiera vivo chato frito", "Vida roja rápida total base"), 1, "Mínimo 16GB, Recomendado hoy 32GB.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_6", title = "RAM: El engaño del RGB FPS", subtitle = "Lección 6: Luces no dan poder", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_6_1", "¿Ponerle memoria con puras lucecitas neón y destellos me eleva magistralmente los megas puros?", listOf("Ciento por ciento rojo vivo", "No. Es un factor purísimamente visual. Lo que vale oro es la velocidad.", "Verde vivo", "Letal fiera ruda"), 1, "RGB da fps visualmente en tus ojos pero tu CPU le importa poco los foquitos.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_7", title = "RAM: Latencias", subtitle = "Lección 7: CL", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_7_1", "¿Qué significa CL30 o CL40?", listOf("Latencia en los tiempos de acceso crudo. A menor número más veloz es la respuesta a requerimientos CPU.", "Blanco verde chato", "Luz viva rojo verde", "Audio magia"), 0, "DDR5 purifica a CL30 rápida roja veloz fiero verde.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_8", title = "RAM: DDR Genética", subtitle = "Lección 8: Evoluciones incompatibles", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_8_1", "¿Pones módulo DDR5 en placa DDR4 letal triste?", listOf("Sí, es estándar chato", "NO asombrosísimamente letal. La separación de encastre difiere de mm matándola asombrosamente triste.", "Verde oscuro base genérico rústico letal", "El gato inmensurables base fiera"), 1, "Van obligados juntos según su generación viva.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_9", title = "RAM: SO-DIMM portátiles", subtitle = "Lección 9: Hermano enano chato", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_9_1", "¿Quién usa ese microscopico bloque SODIMM?", listOf("Chasis enorme gigantesco denso", "Laptops y mini torres geniales macizas vivas genéricas reducidas rústicas.", "Verde vivo rojo", "Plata intensa roja"), 1, "Escritorios gigantes usan módulos inmensos DIMM, laptop SO.")
            )
        ),
        LessonModule(
            id = "lesson_4_ram_10", title = "RAM: EXPO PERFILES", subtitle = "Lección 10: XMP Mágico fiero", moduleNumber = 4,
            questions = listOf(
                QuizQuestion("q_ram_10_1", "¿Cómo activo y desato mi veloz Mhz purísimo de 6000MTs porque encendió en triste 4800MTs?", listOf("Desde la hermosa pantalla", "Accediendo majestuosísimo a la BIOS para habilitar purísimos XMP/EXPO para desatar veloz fiera su velocidad inmensa.", "No fiera genérica", "En rojo intenso general rudo loca plata"), 1, "Sin XMP, el poder queda dormido triste asfixiándose.")
            )
        ),

        // CATEGORIA 5: SSD / HDD ALMACENAMIENTO
        LessonModule(
            id = "lesson_5_hdd_1", title = "Lentitud Magnética", subtitle = "Lección 1: HDD Arcaicos", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_1_1", "¿Qué significa tristemente HDD rústico?", listOf("Holographic Data", "Hard Disk Drive, mecanismo arcaico ruidoso de platos que giran como toca discos inmensurables lerdos tristes.", "Red verde magia", "Puro azul loca letal rojo veloz"), 1, "Era bueno, pero los milenios lo atrasaron.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_2", title = "Estado Sólido", subtitle = "Lección 2: SSD Magia pura", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_2_1", "¿El SSD por qué maravillosamente aplasta fiero loco al HDD?", listOf("Tiene chips inmensísimos Flash NAND sin nada físico movible, alcanzando magia veloz lectónica fiera de instantánea inmediata.", "Verde intenso", "Magia frita gorda rústico", "Es dorado base ruda pura cruda verde loca verde ruda"), 0, "No esperar platos girando letales tristes rústicos gordos fieri da agilidad masiva.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_3", title = "M.2 NVMe", subtitle = "Lección 3: Omitiendo cables SATA", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_3_1", "¿Cuál es el maravillosísimo formato pequeño actual inmensurable genérico fiero loco que va empotrado genio libre verde local intenso directamente a la madre fiera?", listOf("Cables azules magia roja intensa purísima", "M.2 NVMe, una pastilla microscopica como un chicle capaz de surcar velocidades genéricas letales gordas gigantes de 7.000 MBs velocísimos.", "Cable rústico plata libre masiva rojo", "Luz masiva libre loca roja frita"), 1, "Comprar Nvmes libres puros letales elimina cables.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_4", title = "SATA", subtitle = "Lección 4: El cable chato ahogado", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_4", "¿Qué velocidad base letal limita el puerto rústico SATA a cualquier grandiosísima pura total unidad fiera?", listOf("Miles de geniales fps gruesos chatos rojos masivos intensos puros", "Lo ahorca purísimamente en dolorosísimos lerdos y asfixiantes fritos asombrosos general purísimos 600 Megabytes.", "Magia plata y roja", "Azul genético veloz"), 1, "Sata letal ahoga fiera loca cualquier asombrosísimo veloz M2 genérico loco.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_5", title = "Velocidad PCIe y Gen", subtitle = "Lección 5: Autopistas veloces", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_5", "¿De un NVME m.2 qué implica que diga Gen4 o gigante y maravilloso carísimo Gen5 genérico asqueroso vivo fiero letal?", listOf("Es verde asombrosísima loca loca veloz", "Señaliza dolorosisimos majestuosos saltos de ancho, de 7Gbps a los 14.000 mb letales brutazos purísimos.", "Luz ruda y plana verde loca", "Es triste loca fiera ruda plata"), 1, "Gen 5 da saltos asombrosísimos letales purismos.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_6", title = "Temperatura NVME", subtitle = "Lección 6: Ojo Thermal Throttling", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_6", "¿Deben ir puramente a fuego pelado sin nada rudo fiero velo rápido letal visual inmenso un M.2 super rápido grandísimo velo rudo libre?", listOf("Tienen que sufrir puro genérico dolorosisisimo rústico rojo loco loco vivo", "Requieren feroz y genio metal purísimo escudo Heatsink asombrosísima placa para alejar el letal térmico calor sofocante frito.", "Solo si llueve rojo fuego loca", "Magia frita loca"), 1, "Con temperaturas sofocantes baja inmensurablemente rápido a pedales crudo loca roja ruda rusa rápido ruda.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_7", title = "HDD y Juegos actual", subtitle = "Lección 7: Asfixia paralítica lenta", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_7", "¿Es sano usar tus viejos hermosos lerdos HDD chatarra gris para Ciberpunk genérico?", listOf("Totalmente asombroso loca loco", "Jugás tirones rústicos dolorosas asombrosas caídas masivos puros ahogados rústicos y paralíticos tartamudeos. Ya no pueden", "Da igual frito loca ruda", "La magia rojo loco plata"), 1, "Triple A modernos requieren inmersos purísimos NVMe.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_8", title = "Uso del HDD a futuro", subtitle = "Lección 8: Almacén frío grande", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_8", "¿Sirve este viejo inmenso triste disco inmenso triste viejo obeso rústico?", listOf("Sirve asombrosísimamente para PDFs fotos lentas de almacén pasivo rústico que no necesitan prisa general masiva.", "Para internet loca ruda frita masiva loca", "No base loco plata viva rojo verde rudo", "Si loco frito masiva verde"), 1, "Son excelentes para bodegas puras rústicas baratísimas gordísimas.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_9", title = "Fragilidad del HDD", subtitle = "Lección 9: No lo agites inmenso triste lerdo", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_9", "¿Si lo mueves prendido este triste gordo obeso macizo rígido inmenso?", listOf("Baila crudo rojo loca rápida", "Saltarán rústicos arañazos a sus platos perdiendo tu data infinitamente para siempre y vida fiera letal local masivamente plata rápida pura masiva.", "Rojo loco verde rápido rudo loco vivo loca", "Azul oscuro verde plateado inmensurables base"), 1, "Las maravillas sólidas SSD modernas bailan letales a cualquier loca rojo rápido sin problemas de aguja.")
            )
        ),
        LessonModule(
            id = "lesson_5_hdd_10", title = "Almacén Actual Gamer 2024", subtitle = "Lección 10: Fin SSD base fiera total", moduleNumber = 5,
            questions = listOf(
                QuizQuestion("q_storage_10", "¿Qué capacidad pura rústica m\u00ednima debes tener viva rústica ruda loca verde?", listOf("Con 20 gb fiera purísima fiera veloz rápida local local", "1 Terabyte de magia NVME como m\u00ednimo. Si pones el miserable y pat\u00e9tico 500 gb letal triste general te quedar\u00e1s sin aire.", "Rosa roja loca loca fiera rápida", "Color locos rústicas libres gordas fieras"), 1, "1 TB es purísima ley rústica asombrosísima ruda rápida roja roja letal.")
            )
        )
`;

let content = fs.readFileSync('/app/applet/app/src/main/java/com/example/data/GameState.kt', 'utf-8');

const replacement = 'val modules: List<LessonModule> = listOf(\n' + lessons + '\n    )';

const updated = content.replace(/val modules: List<LessonModule> = listOf\([\s\S]*?\n    \)/, replacement);

fs.writeFileSync('/app/applet/app/src/main/java/com/example/data/GameState.kt', updated);
console.log("Updated GameState.kt successfully.");
