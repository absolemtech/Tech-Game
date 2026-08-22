# Changelog — Aprende Computación

## P4.3 (2026-08-22) — Infraestructura de audio/legal/release (NO release-ready)

Sin cambio de versión ni economía. Objetivo: dejar todo lo automatizable listo para
cuando lleguen los 6 audios reales — **no se inventó ni commiteó ningún `.ogg`**.

### Gate de release de audio (nuevo)
- `app/build.gradle.kts`: tarea `validateReleaseAudioAssets`, dependencia de
  `assembleRelease`/`bundleRelease`. Falla si falta o está vacío cualquiera de
  `music_loop.ogg`/`sfx_click.ogg`/`sfx_correct.ogg`/`sfx_error.ogg`/`sfx_chest.ogg`/
  `sfx_levelup.ogg`, o si `LEGAL.md` sigue con `(pending)` en la tabla de audio para
  cualquiera de ellos. `assembleDebug` NO depende de esta tarea (verificado con
  `--dry-run`) — debug sigue tolerante a assets ausentes, por diseño.
- Probado en las 3 rutas: sin audios → falla; con audios pero LEGAL pendiente → falla;
  con ambos completos → pasa. Reversión limpia después de la prueba, sin dejar rastro.

### `SoundManager` — auditado, no recodeado
Ya soporta todo lo necesario: decodificación real (MediaPlayer/SoundPool), loop de
música, volumen independiente música/SFX, pausa/reanudación por lifecycle, audio focus
real (API26+/legacy), silencioso sin crash si falta un asset en debug. Cuando lleguen
los archivos reales, solo hace falta soltarlos en `assets/audio/` y llenar la tabla de
`LEGAL.md` — cero cambios de código.

### `LEGAL.md`
- Tabla de audio se mantiene con los 6 archivos en `(pending)` — refleja la realidad.
- Auditoría de procedencia agregada: launcher icon (arte vectorial original, parte del
  scaffold inicial de Google AI Studio, ver ADR-001), cero fuentes bundleadas (los 3
  `FontChoice` usan las familias genéricas del sistema Android), cero logos/imágenes de
  marca en todo el código (auditado explícitamente, sin hallazgos).
- Sección "Required Before Public Release" ahora apunta a los textos ya redactados.

### `PRIVACY-POLICY.md` (nuevo)
Borrador público listo para publicar. Exactamente 2 placeholders (fecha de publicación,
contacto) — decisión del usuario, no inventados.

### Estado final de P4.3
**Infraestructura implementada, P4.3 NO cerrada / NO release-ready.** Bloqueo real:
faltan los 6 `.ogg` reales + su licencia/fuente/autor/atribución, que solo puede
proveer el usuario. `validateReleaseAudioAssets` seguirá fallando (correctamente)
hasta que lleguen.

### Gate ejecutado
`testDebugUnitTest` 208/208 · `lintDebug` 0 errores · `assembleDebug` OK ·
`validateReleaseAudioAssets` falla como se espera (assets ausentes) · manifest sin
`INTERNET` (solo `VIBRATE`) · `versionCode=6`/`versionName="1.7"` sin cambios.

## P4.2 (2026-08-22) — Estabilización: persistencia, racha, deuda de build, documentación

Cinco sub-fases de estabilización, sin release ni cambio de versión (código sigue en
v1.7). Objetivo: cerrar deuda técnica localizada antes de considerar un RC real.

### P4.2.1 — Auditoría de baseline Git
Primer commit del repo corregido tras revisión: `LICENSE` con titular real (era un
placeholder sin completar), conteo de suites corregido en el doc de baseline, y alcance
de versionado depurado — se sacaron del tracking `docs/engine-reference/**`,
`docs/examples/**`, registros vacíos (`docs/registry`, `design/registry`) y los
`CLAUDE.md` de directorio que eran plantillas del framework CCGS nunca adaptadas al
proyecto real (sin datos, `requirements: []`/`last_updated: ""`). Detalle completo en
`production/baseline-p4.1-audited.md`.

### P4.2.2 — Protección de partidas
Nueva clave `player_state_backup`: cada guardado promueve el primario válido anterior a
backup antes de pisarlo, usando `SharedPreferences.Editor.commit()` (nunca `apply()`) en
una única transacción para primario+backup. Resultado tipado `PlayerStateLoadResult`
(`Fresh`/`Loaded`/`RecoveredFromBackup`/`ResetAfterCorruption`) — si el primario está
corrupto, recupera del backup y lo restaura como nuevo primario sin rotar el backup en
esa misma secuencia; si ambos están corruptos, reinicia limpio. Si un `commit()` falla,
los mutadores devuelven el estado ANTERIOR, nunca un candidato que no llegó a disco.
`loadState()` se mantiene por compatibilidad, delega al nuevo mecanismo.

### P4.2.3 — Racha diaria por día calendario
`updateStreak` comparaba fechas de forma incompleta (bug real: un backup viejo de años
atrás sumaba +1 a la racha en vez de reiniciarla). Reescrito con comparación de días
calendario puros (`yyyy-MM-dd`, algoritmo de Hinnant days-from-civil — sin
`Date`/`Calendar`/timezone/DST). Reglas: mismo día → sin cambios; día siguiente exacto →
+1; cualquier otro caso (atrás o gap > 1 día) → reinicia a 1. `GameViewModel.init` usa la
misma regla pura (sin persistir) en el camino de recuperación/reset de P4.2.2.

### P4.2.4 — Build y deuda de toolchain
- Plugin Foojay eliminado (`settings.gradle.kts`) — intentaba resolver JDK por red,
  rompía builds offline; el proyecto no usa `jvmToolchain{}`, no hacía falta.
- Gradle Wrapper agregado y pinneado a 9.6.1 (no existía ningún `gradlew`/`gradle/wrapper/`
  antes de esta fase).
- Proyecto Gradle renombrado: `"My Application"` → `"AprendeComputacion"`.
- Version catalog: eliminados los aliases muertos de Firebase, Room, Retrofit, OkHttp,
  Camera, Location y Secrets (verificado antes: cero referencias reales, ni siquiera
  comentadas, salvo 3 líneas comentadas huérfanas que también se limpiaron).
- Corregidos los 6 usos reales de Compose deprecado (`Icons.Filled.ArrowBack`×4,
  `Icons.Filled.AlignHorizontalLeft`, `Divider`) → `Icons.AutoMirrored.Filled.*` /
  `HorizontalDivider`. Compilación sin warnings.
- **`IconDipSize` — causa raíz real, no cosmética**: los 10 `.webp` de los launcher icons
  (`mipmap-{m,h,x,xx,xxx}hdpi/ic_launcher{,_round}.webp`) estaban corruptos por una
  re-codificación UTF-8/Latin-1 accidental en algún punto de su historia (cada byte ≥0x80
  quedó expandido a 2 bytes). Revertido de forma determinística y verificado byte a byte
  (tamaño RIFF, suma exacta de chunks). Dimensiones resultantes: 48/72/96/144/192px por
  densidad — el patrón correcto. Lint: 0 menciones de `IconDipSize`.

### P4.2.5 — Documentación
- `game-android/README.md` reescrito: era el README sin editar del template de AI
  Studio/Gemini (instrucciones de firma debug incorrectas, `.env`/`GEMINI_API_KEY`
  irrelevantes). Ahora documenta identidad real, wrapper 9.6.1, JDK 21 explícito.
- `RELEASE.md`: corregida una referencia stale a "gold×50%" en el checklist manual —
  el valor real desde P4.1 es ×65%.
- `README.md` raíz: jerarquía documental explícita (qué doc es autoritativo sobre qué),
  descripción de `docs/`/`design/` actualizada al alcance real post-P4.2.1.
- Scripts `generate_curriculum*.js`/`update_*.js` (9 archivos) marcados como históricos/
  no autoritativos con un aviso en cada uno — el currículum real vive editado a mano en
  `GameState.kt`.

### Sin cambios
`PlayerState.schemaVersion` (4), `currentStreak`/`lastPlayDate` (nombres intactos), R8,
`allowBackup=false`, `applicationId`, `namespace`, `targetSdk`, economía, y
`MainDashboard`/`GameViewModel`/`GameStateManager` sin dividir en ningún sub-fase.

## P4.1 (2026-08-22) — Rebalance de cofres y claridad de recompensas (NO release — código en v1.7)

Pruebas manuales tras P4 detectaron un desequilibrio: a `CHEST_PRICE=500` y oro de
lección ×0.50, el avance exigía completar casi todo el contenido educativo para juntar
oro suficiente para abrir apenas un puñado de cofres — bloqueando en la práctica el
Taller/Encargos de Abso por falta de componentes. Fix puramente de economía: sin
contenido nuevo, sin sistemas nuevos, sin tocar progresión estructural (niveles, XP
necesario, curva de hitos).

### 💰 Cofres más accesibles
- `RewardRules.CHEST_PRICE`: 500 → **300**. Sigue siendo la única fuente de verdad — UI
  (texto de tienda + botón de compra), ViewModel (validación) y `GameStateManager.openChest`
  (cobro) leen la misma constante, ninguna capa la duplica.
- Rarezas, tiers, pesos (`chestTierWeights`) y `droppable` **sin cambios** — fuera de
  alcance explícito de este fix.

### 🎓 Oro de lección suavizado
- `RewardRules.LESSON_GOLD_MULTIPLIER`: 0.50 → **0.65**. Sigue aplicándose como ÚLTIMO
  paso (después de estrellas, bonus diario, combo y desafío), floor. XP se mantiene en
  0.85 (sin evidencia de que estuviera desbalanceada; los tests de límite lo confirman).
- Sin cambios en hitos, premios de módulo, Diagnóstico Técnico, Unir Conceptos, ni la
  primera recompensa de un encargo de Abso — todos siguen fuera de la reducción.

### 📝 Texto del resumen corregido
- El mensaje "Incluye bonos por combos y desafíos (antes de la reducción)" sugería que el
  número mostrado era anterior al multiplicador de balance — falso, ya estaba aplicado.
  Reemplazado por "Incluye combos y desafíos ya ajustados por balance." Sin cambios en el
  cálculo (ya era correcto); la separación entre recompensa neta de lección y premios
  externos de hitos/módulo se mantiene igual que en P4.

### 🛠️ Taller/Encargos — sin cambios de código, verificado que sigue protegido
- No se regaló ningún componente. Contratos de Abso, consumo de piezas al entregar
  (`deliverWorkshopContract`) y el bloqueo de reutilización de componentes entregados
  siguen exactamente igual que P4 — este fix solo toca cuánto oro entra al sistema, nunca
  cómo sale ni qué se puede volver a usar.

### ✅ Tests
1 test nuevo (`ReleaseReadinessTest.chest_price_ui_text_reads_from_single_source_never_hardcoded`,
escanea `MainDashboard.kt` para asegurar que el precio siga interpolando
`RewardRules.CHEST_PRICE` y nunca un número suelto) + 8 tests existentes actualizados a
los nuevos límites (299 falla / 300 compra / 780 deja 480 / 1000 deja 700, a nivel
`GameStateManager` y `GameViewModel`). **171 unit tests totales, 0 fallos.**
`lintDebug` 0 errores, `assembleDebug` OK. Sin dispositivo conectado en esta pasada —
`connectedDebugAndroidTest` no se corrió (última corrida conocida: 1/1 OK en Sony G3223,
ver entrada de P4 abajo, no afectada por este cambio).

### 🚧 Sigue bloqueado (sin cambios respecto a P4)
Upload key definitiva, los 6 `.ogg` reales + licencias, checklist manual completo en
device, Play Console. `versionCode`/`versionName` sin cambios (siguen en 6 / "1.7") — no
se cortó RC, no se generó firma definitiva.

## P4 (2026-08-04) — Economía, Integridad del Taller y gate de RC v1.8 (NO release — código en v1.7)

Corrige dos fallos de P3 (ruta perdía posición, entrega de PC no consumía piezas reales),
cierra la economía de componentes (venta de duplicados) y reduce recompensas de lección
según datos de playtest. `versionName`/`versionCode` SIN CAMBIOS (siguen en "1.7"/6) —
esta fase implementa y valida, no corta el release candidate.

### 🐛 P1 obligatorio: ruta pierde posición al volver de una lección
- **Causa raíz:** `LazyListState` vivía dentro de `LearningRouteTab`, que se desmontaba
  cada vez que `activeLesson`/`lessonSummary` tomaban la pantalla completa — al volver,
  Compose recreaba el estado desde cero (scroll a 0).
- **Corrección:** estado elevado a `MainDashboard` (siempre compuesto) vía
  `rememberSaveable(saver = LazyListState.Saver)` — sobrevive al desmontaje del tab Y a
  recreación de Activity. Claves estables agregadas a encabezados y niveles del
  `LazyColumn` (antes sin `key`, dependía de índice posicional).

### 🐛 P1 obligatorio: entregar una PC no retiraba las piezas del inventario
- **Causa raíz:** `completeWorkshopContract` solo acreditaba oro/XP la primera vez —
  nunca tocaba `inventoryItemIds` ni `assembledPcIds`. Un jugador podía entregar el mismo
  armado infinitas veces sin perder nada.
- **Corrección:** `completeWorkshopContract` ELIMINADO, reemplazado por
  `GameStateManager.deliverWorkshopContract` — operación transaccional única que revalida
  encargo/desbloqueo/requisitos/inventario y, en una sola escritura: retira EXACTAMENTE 1
  unidad de cada pieza instalada (duplicados y piezas ajenas al armado sobreviven), vacía
  el armado, cierra el pedido activo, y paga (100% primera vez, 70% floor en repetición).
  Repetir un encargo ahora exige reabastecer inventario + reseleccionar + rearmar la PC
  completa — ya no hay atajo. Ver ejemplo de aceptación en `production/session-state/active.md`.
  Un rechazo (`WorkshopDeliveryOutcome.Rejected`) nunca muta nada.

### 🎯 Interfaz de contratos: estado visual de repetición
- Nuevo `WorkshopContractStatus.REPEAT_ACTIVE` — un contrato completado que vuelve a
  ser el pedido activo (repetición en curso) se distingue de `ACTIVE` (nunca entregado).
  Un contrato `COMPLETED` muestra "Nuevo pedido" + la recompensa reducida al 70% como
  preview antes de aceptar la repetición.
- Diálogo de confirmación ANTES de entregar: lista exactamente qué piezas se van a
  retirar del inventario.

### 💰 Economía centralizada (`RewardRules`)
- `CHEST_PRICE`: 50 → **500**.
- Recompensa de lección aprobada: oro ×**0.50**, XP ×**0.85** — aplicado como ÚLTIMO
  paso (después de estrellas, bonus diario, combo y desafío), floor. NO afecta: XP de
  consolación por fallo, premios de hitos, premios de módulo, Diagnóstico Técnico, Unir
  Conceptos, ni la primera recompensa de un encargo de Abso.
- Repetición de encargo: paga 70% (floor) de oro/XP — ya cubierto arriba.
- `LessonSummary` distingue ahora `lessonNetGold`/`lessonNetXp` (recompensa PURA de la
  lección, ya reducida) de `goldEarned`/`xpEarned` (delta TOTAL, incluye hitos/módulo sin
  reducir). El resumen en pantalla muestra ambos números por separado.
- Textos de tienda (precio, rarezas disponibles) ya leían `RewardRules.CHEST_PRICE`/
  `chestTierWeights` de forma simbólica — el cambio a 500 se propagó solo, sin tocar UI.

### 🛒 Venta de duplicados (nuevo, `GameStateManager.sellDuplicateComponents`)
- Precio por rareza: COMMON 50 / RARE 100 / EPIC 200 / LEGENDARY 350
  (`RewardRules.sellPrice`).
- SIEMPRE conserva al menos 1 copia — vender la última unidad está prohibido
  estructuralmente. "Vender uno" (1 excedente) o "Vender todos" (todo el excedente),
  cantidad y oro exactos confirmados antes de ejecutar. Operación atómica: revalida
  cantidad/precio y acredita oro en una sola escritura — sin doble acreditación posible.
- Stock ahora agrupa por id con badge de cantidad ("xN") en vez de mostrar una card por
  cada copia individual.

### 🧩 Builds guardadas incompletas
- Un slot cuya build perdió piezas (consumidas por una entrega, por ejemplo) muestra
  "Faltan N componentes" y no puede cargarse ("Incompleta") — sigue visible, nunca se
  borra sola.

### 🧱 Datos
`PlayerState.schemaVersion` **se mantiene en 4** — ninguna sección de P4 agregó campos
persistidos nuevos.

### ✅ Tests y gate de validación
12 tests nuevos/reescritos (170 unit tests totales, 0 fallos): consumo exacto de
componentes con duplicados sobreviviendo, pago 100%/70% con floor, rechazo sin mutación
(incluyendo inventario inconsistente), doble-tap no paga dos veces (el pedido se cierra),
flujo completo de repetición (reabastecer+reseleccionar+rearmar), precio de cofre
499/500/1000/780↔280, venta de duplicados (uno/todos/última copia protegida/no toca
otro stock), reducción de lección replicando exactamente combo+desafío vía las
constantes públicas del ViewModel, consolación por fallo intacta.

**Gate completo corrido en esta fase** (Sony G3223, Android 8.0.0, keystore temporal de
validación generado y destruido en la misma sesión — NO es la firma real):
`testDebugUnitTest` 170/170, `lintDebug` 0 errores, `assembleDebug` OK,
`connectedDebugAndroidTest` 1/1 OK (incluye el fix de una deuda pre-existente no
relacionada: `ExampleInstrumentedTest` seguía comparando contra el paquete legacy
`com.example` desde antes de P1), `assembleRelease`/`bundleRelease` OK con firma v2
verificada (`apksigner verify`). Hashes SHA-256 de los artefactos de validación en
`production/session-state/active.md` y `PROJECT_STATE.md`.

### 🚧 Sigue bloqueado (nada de esto está cerrado)
- Upload key definitiva de Play App Signing — decisión/creación del usuario, fuera del repo.
- Los 6 `.ogg` reales + licencias en `LEGAL.md` (tabla sigue `*(pending)*`).
- Recorrido manual completo del checklist P4 en el Sony (ver `RELEASE.md`).
- Play Console: cuenta, App Signing, testing interno, política de privacidad, Data
  Safety, clasificación etaria, ficha de tienda — nada tocado todavía.
- `versionName`/`versionCode` sin cambios — el RC v1.8 real no se cortó.

## v1.7 (2026-08-02) — Taller con Propósito: Encargos de Abso

P3: el Taller pasa a ser el cierre real del loop (aprender → obtener hardware → practicar
→ armar → validar → **entregar encargos** → mejorar récords). P2 se marca cerrada tras
validación manual del usuario. Venta/fusión de duplicados se difiere explícitamente a P4
para no tocar economía antes de medirla con datos reales.

### 🛠️ Taller: 3 vistas (sin tab inferior nuevo)
- **Armar**: el ensamblador existente + banner de encargo activo con checklist de
  requisitos EN VIVO (sin necesidad de encender) + botón "Entregar a Abso" tras un
  encendido válido que cumple el encargo.
- **Encargos**: catálogo completo con estado (Bloqueado/Disponible/Activo/Completado),
  requisitos, recompensa; tocar uno lo activa (si no está bloqueado).
- **Mis Builds**: 5 slots fijos (guardar/reemplazar/renombrar/cargar/borrar, todo con
  confirmación) + récord personal visible en la cabecera del Taller, en las 3 vistas.

### 🎯 9 encargos de Abso (`data/WorkshopContracts.kt`, nuevo)
- Cadena lineal `abso_01_office` → ... → `abso_09_master`, cada uno requiere completar
  el anterior + nivel de cuenta. IDs estables, no se renombran.
- `WorkshopContractEngine` puro (sin Android): calcula presupuesto (suma de `price` de
  piezas instaladas, no oro gastado), consume el `CompatibilityResult` YA calculado
  (nunca lo recalcula en paralelo), evalúa nivel/prerrequisito/requisitos técnicos y
  devuelve el checklist con mensajes para la UI.
- Cada encargo trae una build de referencia REAL de catálogo, verificada por test contra
  el `CompatibilityEngine` real — no un mock paralelo. Los 9 fueron validados a mano contra
  la fórmula de score/consumo del motor antes de escribir el catálogo.
- **Idempotente:** el premio (solo oro/XP, sin hardware) se paga la primera vez que se
  entrega; repetir un encargo ya completado no vuelve a pagar, solo puede mejorar el
  récord personal. La entrega SIEMPRE revalida todo desde cero (nivel, prerrequisito,
  build actual) — nunca confía en un chequeo previo de la UI.
- Récord personal: solo se reemplaza si el nuevo score supera ESTRICTAMENTE al anterior
  (un empate no cuenta como mejora).

### 💾 Mis Builds — 5 slots (`BuildSnapshot`, `SavedWorkshopBuild`, nuevos)
- Solo se puede guardar una build que arrancó sin errores de POST.
- Nombre 1-24 caracteres (recortado); vacío/blanco cae a "Build 1".."Build 5".
- Cargar un slot revalida que cada pieza siga existiendo en el catálogo Y en el
  inventario actual — una build con piezas fantasma NUNCA se carga (y no toca el taller
  si falla la validación). Reemplaza el armado actual en una única escritura atómica.
- El score guardado es histórico; al reencender la PC siempre se recalcula real.

### 🏆 3 hitos nuevos
`MilestoneCondition.WORKSHOP_CONTRACTS_COMPLETED` + `ms_first_workshop_contract` (1),
`ms_three_workshop_contracts` (3), `ms_all_workshop_contracts` (9). Se evalúan igual que
el resto de hitos del juego (vía `evaluateAndGrantMilestones`), inmediatamente tras la
entrega. No entregan hardware adicional ni tocan cofres/rarezas/recompensas existentes.

### 🧱 Datos
`PlayerState.schemaVersion` 3 → 4. Campos nuevos: `completedWorkshopContractIds`,
`activeWorkshopContractId`, `savedWorkshopBuilds`, `bestWorkshopBuild` — todos con default
seguro. Un `activeWorkshopContractId` que ya no existe en el catálogo se resetea a `null`
al cargar (`sanitizeWorkshopState`); los ids completados NUNCA se filtran (histórico real).

### ✅ Tests
44 tests nuevos (158 totales): integridad del catálogo (9 ids únicos, cadena sin ciclos),
las 9 builds de referencia satisfacen su propio contrato usando el `CompatibilityEngine`
real, cada tipo de requisito rechaza correctamente cuando no se cumple, bloqueo por
nivel/prerrequisito, pago único e idempotente (incluye doble-tap a nivel ViewModel),
récord (inicial/mejora/empate/inferior), 5 slots con CRUD+renombrado+normalización de
nombre, rechazo de carga con piezas inexistentes/no poseídas, migración v3→v4 preservando
absolutamente todo (incluidos campos de P2), y los 3 hitos de encargos con idempotencia.

Sin cambios en `CHEST_PRICE`, rarezas/probabilidades, recompensas de lección, ni compra
individual de hardware — fuera de alcance de esta fase (ver roadmap).

## v1.6 (2026-08-01) — Ajustes, Hitos, Diagnóstico ampliado y audio real

P2: retención y accesibilidad. Requirió cierre previo de P1 (recorrido físico aprobado
por el usuario) antes de tocar persistencia.

### ⚙️ Ajustes / Accesibilidad (nuevo)
- Pantalla `Ajustes` (ícono de engranaje en la cabecera): tamaño de texto (Pequeño 0.90 /
  Mediano 1.00 / Grande 1.15), tipografía (Sans/Serif/Mono), vibración, música con volumen
  0-100, efectos con volumen 0-100, y "Restablecer ajustes" (no toca progreso).
- `AppPreferences` persiste en su PROPIO archivo (`tech_game_app_preferences`), totalmente
  separado de `PlayerState`. Enums desconocidos/corruptos caen a default por campo, sin
  resetear el resto.
- Escala y tipografía se aplican desde `MyApplicationTheme` (LocalDensity.fontScale +
  Typography.bodyLarge.fontFamily) — CERO cambios en los `Text()` existentes de la app.
- "Acerca de / Legal" se movió del ícono de cabecera a dentro de Ajustes.

### 🏆 Pantalla de Hitos/Logros (nuevo)
- Ícono de trofeo en la cabecera. Lista todos los `MilestoneCatalog.milestones` con
  progreso real (`ProgressionEngine.progressValue`, nueva fuente única), barra, recompensa
  y estado. Solo lectura — la entrega sigue siendo automática.
- **Hitos ahora se evalúan en tiempo real** desde lección/módulo, diagnóstico resuelto,
  ronda de Unir Conceptos y primera PC encendida (antes: solo al cerrar una lección).
  Cierra deuda documentada desde v1.4.

### 🩺 Diagnóstico Técnico ampliado (3 → 12 casos)
- `data/TriageCatalog.kt` (nuevo, movido fuera de `GameViewModel`): 12 casos — 4
  Principiante, 4 Medio, 4 Avanzado. IDs protegidos `t_1..t_3` intactos; nuevos `t_4..t_12`.
  Temas agregados: almacenamiento, conectividad, ventilación básica, GPU/salida de video,
  BIOS, drivers, XMP/EXPO, disco de arranque UEFI, pasta térmica.
- **Turnos de 5 casos:** prioriza pendientes, completa con resueltos si faltan, nunca repite
  id, ordena por dificultad. Selector con `random` inyectable (tests deterministas).
- **Recompensa solo en la primera resolución:** `PlayerState.completedTriageTicketIds`
  (nuevo) + `GameStateManager.resolveTriageTicket` (idempotente) — repetir un caso o hacer
  doble-tap ya NO puede pagar dos veces.

### 🔊 Audio y vibración reales (antes: `SoundManager` con métodos vacíos)
- `MediaPlayer` (música loop) + `SoundPool` (SFX) + `Vibrator`/`VibrationEffect`. Respeta
  `AppPreferences` (toggles + volúmenes), audio focus real (pausa/duckea ante otra fuente,
  nunca toca el volumen global del device), y lifecycle de `MainActivity`
  (pausa en background, reanuda solo si sigue habilitada, libera en `onDestroy`).
- Nuevo evento `playError` — antes las respuestas incorrectas sonaban igual que un click
  genérico; ahora tienen SFX + vibración de rechazo distintos.
- Assets reales (`assets/audio/*.ogg`) **todavía no provistos** — estructura y contrato
  documentados en `assets/audio/README.md`; un archivo faltante nunca crashea, solo
  queda silencioso hasta que se coloque.
- Agregado `<uses-permission android:name="android.permission.VIBRATE"/>` al manifest
  (faltaba — sin él la vibración no hace nada en device real).

### 🧱 Datos
- `PlayerState.schemaVersion` 2 → 3. Campo nuevo `completedTriageTicketIds` con default
  seguro — saves v2 cargan sin migración especial (solo renombres necesitan migración manual).

### ✅ Tests
24 tests nuevos (114 totales): catálogo de 12 casos + turnos deterministas, AppPreferences
(roundtrip por combinación, clamping de volumen, fallback de enum desconocido sin resetear
el resto, independencia del archivo de progreso), migración schema v2→v3 preservando todo,
pago único de Diagnóstico (manager + doble-tap a nivel ViewModel), hitos vía minijuego sin
duplicar, `ProgressionEngine.progressValue` coherente con `newlyCompletedMilestones`. 6 tests
de Diagnóstico preexistentes corregidos para usar el turno activo en vez de índices fijos
del catálogo completo (el catálogo creció de 3 a 12, los índices absolutos ya no aplican).

Sin cambios en `CHEST_PRICE`, balance de cofres/módulos, ni gameplay del taller — fuera de
alcance de esta fase (ver roadmap).

## v1.5 (2026-07-29) — Gating de rareza en cofres + bugs de progresión

Playtest detectó que un jugador nuevo con 50 monedas podía sacar hardware `EPIC`/`LEGENDARY`
de un cofre. La causa raíz no era solo el cofre: `unlockLevel` solo estaba normalizado en
CPUs (el resto del catálogo caía en el default `1`), y `moduleReward` usaba `maxByOrNull`
sobre un pool mal gateado. Se cerraron ambos, más 3 bugs de datos encontrados en la revisión.

### 🎲 Cofres: sorteo ponderado por nivel (antes: `items.random()` sin filtro)
- **Causa raíz:** `GameStateManager.openChest` elegía uniformemente sobre TODO el catálogo
  — cualquier rareza podía salir en cualquier nivel.
- **Corrección:** `RewardRules.chestTierWeights(level)` (fuente única de verdad) define
  pesos por banda de nivel: 1–10 → 80/20 (COMMON/RARE, sin EPIC/LEGENDARY); 11–30 → suma
  EPIC 8%; 31–50 → suma LEGENDARY 3%; 51+ → LEGENDARY tope 10%. `HardwareCatalog.pickRewardItem`
  sortea el tier, filtra por `unlockLevel <= nivel`, y degrada al tier inferior si el
  sorteado no tiene candidatos (nunca retorna null; `null` de `openChest` sigue significando
  EXCLUSIVAMENTE saldo insuficiente). `random` inyectable para tests deterministas.
- **`unlockLevel` normalizado en todo el catálogo** (antes solo CPUs): `COMMON=1`, `RARE=5`,
  `EPIC=15`, `LEGENDARY=35`. Los dos CPU `LEGENDARY` subieron de `10`/`12` a `35` para quedar
  coherentes con el resto (antes eran inofensivos por el peso 0 en banda temprana, pero violaban
  el invariante "todo LEGENDARY es tardío").
- **Semántica de `droppable` documentada:** ya no ambigua. `false` = nunca por progresión/módulo,
  sí puede salir por cofre si cumple tier+nivel+pesos. Ver `HardwareCatalog.eligibleFor*Reward`.

### 🧩 `moduleReward`: ya no entrega la mejor pieza posible sin filtro real
- **Causa raíz:** usaba `dropPool(...).maxByOrNull { tier }` — como GPU no tenía `unlockLevel`
  propio (default 1), un jugador nivel 1 que completaba el módulo GPU podía recibir la
  RTX 4090 (`LEGENDARY`).
- **Corrección:** ahora usa el mismo `pickRewardItem` que los cofres (sorteo ponderado +
  fallback), temático por categoría de módulo, excluyendo trofeos (`eligibleForModuleReward`).

### 🛠️ Migración de `"build_boot_complete"`
- **Causa raíz:** el primer armado válido insertaba el id ficticio `"build_boot_complete"`
  en `completedLessonIds`, inflando hitos de `LESSONS_COMPLETED` (ej. `ms_five_lessons` podía
  dispararse con 4 lecciones reales + el id falso).
- **Corrección:** nuevo campo `PlayerState.hasBuiltFirstPc` (default `false`, compatible con
  saves viejos). `loadState` migra saves legacy: detecta el id ficticio, marca
  `hasBuiltFirstPc = true`, lo remueve de `completedLessonIds`, y NO vuelve a pagar el bono.

### 💰 Oro del resumen ahora coincide con el oro acreditado
- **Causa raíz:** `LessonSummary.goldEarned` se calculaba ANTES de aplicar hitos — si una
  lección disparaba un hito con oro, el resumen mostraba menos de lo realmente acreditado.
- **Corrección:** el resumen se arma después de aplicar módulo + hitos; `goldEarned` es
  ahora el delta real (`oroDespués - oroAntes`) del `PlayerState`.

### 🏪 Tienda: copy honesto sobre qué rareza puede salir
- Reemplazado el texto genérico ("raras o legendarias") por copy dinámico desde
  `RewardRules.chestTierWeights`/`nextLockedTier`: rarezas disponibles al nivel actual +
  próximo desbloqueo. Nunca sugiere `LEGENDARY` si no está disponible.

### 🧹 Limpieza
- KDoc de `RewardRules` reescrito: describe el sistema real de 3 capas + cofres con gating,
  sin referencias al drop rutinario eliminado en v1.4.
- `matcher_reward_is_moderate` (test huérfano que solo validaba `CHEST_PRICE >= 50`) ahora
  valida las constantes reales del matcher (`MATCHER_BASE_GOLD/XP/MAX_TIME_BONUS`).

### ✅ Tests
17 tests nuevos/reescritos: pesos de cofre por banda (determinista), protección early-game
(estructural, sin estadística frágil), fallback de tier sin candidatos, invariantes de
catálogo (`unlockLevel` de rareza alta, LEGENDARY tardío), `moduleReward` sin gama alta
temprana, migración de save legacy con `"build_boot_complete"`, oro de resumen vs delta real,
y cobertura de `triggerChestOpen` a nivel ViewModel (49/50/78 monedas, persistencia, gating).

Sin cambios en `CHEST_PRICE`, recompensas base de lección, ni nuevos tiers de rareza —
fuera de alcance de esta fase (ver roadmap).

APK: `AprendeComputacion-v1.5.apk` (versionCode 6).

---

## Cierre de fase (2026-07-12) — Revisión cruzada e integración (65 tests verdes)

Fase C: auditoría de integración, regresión y cierre. Sin nuevas features.
- **Auditoría de integración:** verificadas las interacciones entre los 3 prompts.
  Sin doble-entrega de rewards (finishLesson publica el estado una sola vez tras encadenar
  applyLessonRewards→grantModuleReward→grantMilestones, todos idempotentes). Sin referencias
  visibles al nombre viejo del modo. Sin hardcodes de precio. Pool del matcher no se agota
  (25 pares vs 4/ronda con fallback).
- **Compatibilidad de datos verificada con save real de v1.1** (no solo partida nueva):
  2 tests nuevos confirman que un JSON sin los campos nuevos carga con defaults seguros
  preservando oro/xp/stock/racha, y que un JSON corrupto cae a estado limpio sin crash.
- **Documentación:** nuevo `production/SYSTEMS.md` (arquitectura integrada real). CHANGELOG
  y roadmap actualizados. Registrado que "pedido perdido" NO está activo.
- APK final: v1.4 (versionCode 5) — sin cambios de código de producción respecto a v1.4,
  solo se añadieron tests de regresión.

---

## v1.4 (2026-07-12) — Progresión, recompensas y UX educativa (63 tests verdes)

Rediseño de la entrega de hardware + resumen menos escolar + minijuego mejorado + Stock coleccionable.

### 🎁 Nueva arquitectura de recompensas (3 capas separadas)
- **ELIMINADO el drop rutinario por nivel.** Antes: cada nivel soltaba un componente
  (garantizado 1ª vez/récord, por chance en replay = farmeable). Ahora un nivel normal
  solo da **oro + XP + estrellas**. Verificado por test `normal_level_completion_grants_no_hardware`.
- **Hitos** (`data/Progression.kt` → `MilestoneCatalog`/`ProgressionEngine`): estructura
  configurable con ID estable, condición (LESSONS_COMPLETED, TOTAL_STARS, ACCOUNT_LEVEL,
  MODULES_COMPLETED), target y `RewardDescriptor`. Agregar hitos = añadir entradas, sin
  tocar ViewModel. Idempotente vía `PlayerState.claimedMilestones`. 5 hitos iniciales.
- **Premio de módulo completo**: al completar TODAS las lecciones de un módulo se entrega
  la mejor pieza temática desbloqueable (CPU→CPU, GPU→GPU, etc.). Una sola vez, idempotente
  vía `PlayerState.claimedModuleRewards`.
- **Balance de gama**: la selección usa `dropPool()` (única fuente de gating por
  `unlockLevel` + `droppable`). Un jugador nivel 1 nunca recibe gama alta. El 7800X3D
  (droppable=false, nivel 12) jamás cae por progresión. Test `early_game_..._not_high_tier`.

### 🐺 Resumen: Consejos de Abso (no corrección de examen)
- El bloque "Para repasar" (pregunta/correcta/explicación) pasó a **Consejos de Abso**:
  microaprendizaje breve en voz del mentor, prefijos rotativos ("Consejo de Abso:",
  "Pista de técnico:"...). Máx 3 tips + "+N conceptos más" para evitar pared de texto.
- `QuizQuestion.absoTip` (opcional, default ""): permite tips a medida por pregunta sin
  duplicar la pregunta. Si vacío, deriva de `explanation`. `AbsoAdvisor` centraliza el formato.

### 🔗 Unir Conceptos (rediseño del minijuego)
- **Contenido** (`data/MatcherContent.kt`): 25 pares con periféricos (teclado, mouse,
  auriculares, micrófono, webcam, stream deck, pasta térmica, gabinete, monitor, UPS...)
  etiquetados EASY/MEDIUM/HARD. Antes: 8 pares fijos.
- **Timer por ronda** con countdown visible (rojo ≤5s); timeout = ronda perdida sin
  premio, sin subir dificultad, sin crash. Timer propio, NO mezclado con el de preguntas.
- **Escalada de dificultad**: la ronda sube EASY→MEDIUM→HARD (no solo menos tiempo) y baja
  el tiempo (40s→25s). **Anti-repetición** por ventana deslizante de 8 ids.
- **Recompensa moderada** vía economía existente (`addXpAndGold`): 15 oro + 20 XP base +
  bonus por velocidad (tope 8). No es granja.

### 📦 Stock coleccionable
- Tocar un componente abre `ComponentDetailDialog`: nombre, marca, categoría, tier, rol,
  uso recomendado, etapa + nivel de desbloqueo, especificaciones reales y valor.
- Metadatos derivados en `HardwareCatalog` (categoryLabel, roleLabel, recommendedUse,
  stageLabel, compatibilityHint) — sin inventar specs; `compatibilityHint` es null-safe
  para piezas sin datos.

### Persistencia
- Campos nuevos (`claimedMilestones`, `claimedModuleRewards`, `absoTip`) con defaults
  seguros de Moshi. Sin migración destructiva. Progreso, stock, monedas y estrellas intactos.

### Deuda / limitaciones reales
- Los hitos se evalúan al terminar un nivel (no en tiempo real desde el minijuego). Si un
  hito de XP/nivel se cumpliera SOLO por el matcher, se otorgará al terminar la próxima
  lección. Aceptable en MVP; documentado.
- No hay pantalla dedicada de "logros/hitos" (se ven al desbloquearse en el resumen). Futuro.

---

## v1.3 (2026-07-12) — Estabilización crítica del MVP

Fase de reparación (auditoría + fixes), sin agregar profundidad nueva. 40/40 tests verdes.

### 🐛 Bugs críticos corregidos

**1. Crash al encender PC incompleta**
- **Causa raíz:** el `Dialog` de logs de POST leía `postLogs!!` (force-unwrap) dentro
  de su subcomposición. Al cerrar el diálogo, `postLogs` pasaba a `null` y una
  recomposición residual del contenido del `Dialog` desreferenciaba el nulo → NPE → crash.
  El motor de compatibilidad (`CompatibilityEngine`) ya era null-safe: el fallo era 100% de UI.
- **Fix:** snapshot inmutable (`val bootLogsSnapshot = postLogs`) capturado ANTES del
  `Dialog`; el contenido usa el snapshot y `bootOk`, nunca el estado mutable. El guard
  clause del encendido ya existía en el motor (retorno temprano con lista de faltantes);
  se verificó que cubre múltiples componentes ausentes sin ejecutar lógica posterior.
- **Archivos:** `ui/screens/MainDashboard.kt` (bloque POST BOOT CONSOLE).

**2. Precio de cofre inconsistente (mostraba 50, cobraba/validaba 150)**
- **Causa raíz:** tres números distintos en tres capas. La UI mostraba "50", pero
  `GameStateManager.openChest` validaba y descontaba `150`, y el ViewModel validaba
  `50` por separado. Un jugador con 78 monedas: UI decía "podés", el manager decía "no".
- **Fix:** fuente de verdad única `RewardRules.CHEST_PRICE = 50`. La UI, el ViewModel
  (validación + guard anti doble-tap) y el manager (descuento) leen esa constante.
  Compra atómica: cobra y entrega en un solo `saveState`; nunca cobra sin entregar ni
  entrega dos veces. Contrato de invariantes documentado en el KDoc de `openChest`.
- **Archivos:** `data/LessonScoring.kt` (constante), `data/GameState.kt` (openChest),
  `ui/viewmodel/GameViewModel.kt` (triggerChestOpen), `ui/screens/MainDashboard.kt` (textos).

**3 y 4. Modo Diagnóstico: bucle infinito + avance al fallar**
- **Causa raíz:** `nextTriageCase` pagaba/avanzaba y, tras el último caso, hacía
  `_currentTriageIndex.value = 0` — reiniciando la secuencia en bucle. Además avanzaba
  el índice hubiera acertado o no (la recompensa sí era condicional, el avance no).
- **Fix:** máquina de estados explícita. Fallo → reintento del mismo caso (sin avance,
  sin premio, sin revelar la respuesta). Éxito → paga y avanza. Último caso resuelto →
  `_isTriageSequenceCompleted = true` (estado terminal, pantalla de cierre). Repetir es
  acción explícita del jugador (`startTriageGame`), nunca automática.
- **Rename:** "Triage de Clientes & Soporte" → **"Diagnóstico Técnico"** (nombre visible;
  IDs internos y de persistencia intactos). Cabecera muestra "Caso N de M • dificultad".
- **Archivos:** `ui/viewmodel/GameViewModel.kt`, `ui/screens/MainDashboard.kt`.

### 📋 Contratos establecidos (respetar en fases futuras)

- **Precio de cofre:** SIEMPRE `RewardRules.CHEST_PRICE`. Prohibido hardcodear "50" en cualquier capa.
- **Compra de cofre:** `openChest` es la única vía; devuelve `null` si el saldo no alcanza
  (sin efectos), o `Pair(estado, ítem)` en éxito. No cobra sin entregar.
- **Modo Diagnóstico:** `nextTriageCase` no avanza en fallo. Estado terminal =
  `isTriageSequenceCompleted`. No renombrar los IDs de `triageTickets`.
- **Diálogos Compose sobre estado nullable:** capturar snapshot local antes del `Dialog`,
  nunca force-unwrap dentro de la subcomposición.

### 🔕 Mecánica dormida documentada
- `claimsRemaining` (cofres gratis): el contrato está cerrado en `openChest` (un claim
  gratis descuenta 0 oro y consume un claim), pero HOY nada del juego otorga claims.
  Queda listo para una fase futura de recompensas/eventos sin deuda técnica.

### Persistencia
- Sin cambios de esquema. Ningún reset. Progreso, stock, monedas y estrellas intactos.

---

## v1.2 (2026-07-07) — Loop de producto
Estrellas 0-3, resumen final educativo, timeout sin revelar respuesta, drops de
componentes al inventario por rendimiento, catálogo de hardware extendido con progresión.

## v1.1 (2026-07-07) — Feedback de contenido
5 preguntas/nivel (250 total), opciones barajadas en runtime, Desafío de Abso
(contrarreloj adaptativo ≥50%), combos, bonus diario. Fix: recompensas que se
anunciaban pero no se pagaban.

## v1.0 (2026-07-07) — MVP jugable
Trivia con 5 mapas, progresión, taller, minijuegos, mentor lobo Abso. Rebranding
negro + azul eléctrico. Migración de stack a Kotlin + Compose (ADR-001).
