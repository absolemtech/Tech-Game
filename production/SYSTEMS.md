# SYSTEMS — Aprende Computación (estado real tras Fase A+B+C+D+P1+P2+P3+P4+P4.2)

Referencia de arquitectura de los sistemas del juego. Refleja el comportamiento
**real** del código (versionName "1.7" en disco — el RC v1.8 aún no se cortó), no
intenciones. Actualizado 2026-08-22 (P4.2).

## Persistencia
- **Motor:** Moshi + `KotlinJsonAdapterFactory` (reflexión) sobre SharedPreferences
  (`pc_builder_game_prefs` / clave `player_state`, + `player_state_backup` desde P4.2.2).
  Fuente: `GameStateManager`.
- **Compatibilidad:** los campos nuevos usan defaults de Kotlin; un save de v1.1
  (sin `lessonStars`, `claimedMilestones`, `claimedModuleRewards`, `lastDailyBonusDate`)
  carga sin crash y preserva oro/xp/stock/racha. Verificado por
  `legacy_save_without_new_fields_loads_with_safe_defaults`.
- **Protección de partidas (P4.2.2):** un `player_state` corrupto ya NO cae directo a
  `PlayerState()` limpio — primero intenta `player_state_backup` (última copia válida
  conocida). `GameStateManager.loadPlayerState()` devuelve un `PlayerStateLoadResult`
  tipado (`Fresh`/`Loaded`/`RecoveredFromBackup`/`ResetAfterCorruption`); `loadState()`
  sigue existiendo y delega ahí por compatibilidad. Cada guardado promueve el primario
  válido ANTERIOR a backup antes de pisarlo (nunca promueve JSON inválido), y escribe
  primario+backup en un único `Editor.commit()` (nunca `apply()`) — si el commit falla,
  el mutador devuelve el estado anterior, no el candidato. Ver
  `PersistenceIntegrityTest.kt`.
- **Nunca resetear:** todos los grants son `state.copy(...)` + escritura segura
  (`GameStateManager.persist`/`persistOrNull`, internamente el guardado con backup de
  arriba).
- **Migración v1.4→v1.5:** saves con el id ficticio `"build_boot_complete"` dentro de
  `completedLessonIds` (hack viejo para marcar la primera PC encendida, que contaminaba
  hitos de `LESSONS_COMPLETED`) migran en `loadState` a `PlayerState.hasBuiltFirstPc = true`
  y el id se remueve del set. No vuelve a pagar el bono (ya se cobró la primera vez).
- **`schemaVersion` (P1: 2, P2: 3):** `GameStateManager.migrateLoadedState` centraliza TODAS
  las migraciones y sube el campo al final. Un save v2 sin `completedTriageTicketIds` (campo
  nuevo P2) carga con set vacío por default de Kotlin — no hace falta migración manual para
  campos nuevos con default seguro, solo para renombres/semántica (como `build_boot_complete`).
- **`AppPreferences` vive APARTE:** archivo de SharedPreferences propio
  (`tech_game_app_preferences`, ver sección Ajustes) — nunca comparte schema/versión con
  `PlayerState`. Restablecer ajustes no toca progreso y viceversa.
- **`schemaVersion` (P3: 4):** campos nuevos `completedWorkshopContractIds`,
  `activeWorkshopContractId`, `savedWorkshopBuilds`, `bestWorkshopBuild` — todos con default
  seguro, saves v3 cargan sin migración manual salvo un caso: un `activeWorkshopContractId`
  que ya no existe en `WorkshopContractCatalog` se resetea a `null` en `loadState`
  (`sanitizeWorkshopState`). Los ids en `completedWorkshopContractIds` NUNCA se filtran
  aunque el catálogo cambie — es histórico de progreso real, no una referencia viva.
- **`schemaVersion` sigue en 4 tras P4** — ninguna sección de P4 agregó campos persistidos.
  `WorkshopDeliveryOutcome`/`SellDuplicatesOutcome` (sealed) son resultados de operación
  transitorios, nunca se serializan.

## Racha diaria (P4.2.3)
- `GameStateManager.computeStreakState` compara `lastPlayDate`/`todayStr` como fechas
  CALENDARIO `yyyy-MM-dd` (algoritmo de Hinnant days-from-civil, aritmética entera pura
  — nunca `Date`/`Calendar`, inmune a timezone/DST). Reglas: mismo día → sin cambios;
  día calendario siguiente exacto → racha +1; cualquier otro caso (reloj atrasado o gap
  > 1 día, `lastPlayDate` vacío/inválido) → racha reinicia a 1. `updateStreak` aplica y
  persiste el resultado; `computeStreakState` es pura (sin persistir) — la usa también
  `GameViewModel.init` en el camino de recuperación/reset de backup (P4.2.2) para no
  rotar el backup recién restaurado en esa misma secuencia de arranque. Ver `StreakTest.kt`.

## Economía y tienda de cofres
- **Fuente de verdad del precio:** `RewardRules.CHEST_PRICE = 300` (P4.1; fue 50 pre-P4,
  500 en P4, bajado a 300 en P4.1 por playtest — 500 exigía completar casi todo el
  contenido para abrir pocos cofres, bloqueando el Taller/Encargos por falta de piezas).
  La UI lo muestra, el ViewModel valida y `GameStateManager.openChest` cobra — todos leen
  la misma constante, ninguna capa la duplica. Test de regresión
  `chest_price_ui_text_reads_from_single_source_never_hardcoded` (`ReleaseReadinessTest`)
  escanea el código fuente y falla si algún número suelto reemplaza la interpolación.
- **Compra:** `openChest` es la única vía. Devuelve `null` si el saldo < precio (sin
  efectos secundarios) o `Pair(estado, ítem)` en éxito (cobra + entrega en un save).
  `null` significa **exclusivamente** saldo insuficiente — nunca "pool vacío".
- **Anti doble-tap:** `triggerChestOpen` ignora si ya hay una apertura en vuelo.
- **`claimsRemaining`:** mecánica dormida (cofre gratis). Contrato cerrado (claim = 0 oro,
  consume un claim) pero **nada del juego otorga claims aún**.

### Gating de rareza por nivel (Etapa D — v1.5)
Antes: `openChest` sorteaba `HardwareCatalog.items.random()` sin filtro — un jugador
nivel 1 con 50 monedas podía sacar `EPIC`/`LEGENDARY`. Corregido con un sorteo
ponderado por banda de nivel:

| Banda de nivel | COMMON | RARE | EPIC | LEGENDARY |
|---|---:|---:|---:|---:|
| 1–10  | 80% | 20% |  -  |  -  |
| 11–30 | 60% | 32% | 8%  |  -  |
| 31–50 | 40% | 40% | 17% | 3%  |
| 51+   | 25% | 35% | 30% | 10% |

- **Fuente única de verdad:** `RewardRules.chestTierWeights(level)` — la UI de tienda
  y `HardwareCatalog.pickRewardItem` leen de acá, la tabla NO se duplica en ningún otro sitio.
  Tiers con peso 0 no aparecen como key: estructuralmente no se pueden sortear.
- **Selección:** `HardwareCatalog.pickRewardItem(level, eligible, preferredType?, random)`
  sortea un tier con esos pesos, filtra candidatos por `tier == sorteado` y
  `unlockLevel <= level` (y por `preferredType` si aplica). Si no hay candidatos,
  degrada al tier inmediato inferior y repite. Nunca retorna null: el fallback final
  es el ítem elegible de menor `unlockLevel` de todo el catálogo.
  `random` es inyectable — los tests usan semillas fijas, no estadística sobre miles de tiradas.
- **`unlockLevel` normalizado en TODO el catálogo** (antes solo CPUs lo tenían explícito;
  el resto caía en el default `1`, lo que permitía GPUs/RAMs/etc. de gama alta desde nivel 1):
  `COMMON=1`, `RARE=5`, `EPIC=15`, `LEGENDARY=35` (base técnica). Los CPU conservan
  `RARE=3`/`EPIC=6` (coherentes: la tabla de pesos ya los gatea igual) pero sus dos ítems
  `LEGENDARY` (`cpu_amd_r9`, `cpu_amd_r7_x3d`) se subieron de `10`/`12` a `35` para quedar
  alineados con el resto del catálogo LEGENDARY (antes eran inofensivos por el peso 0 en
  banda temprana, pero rompían el invariante "todo LEGENDARY es tardío").
- **`openChest` / `moduleReward` comparten `pickRewardItem`** — un solo punto de gating.

### Semántica de `droppable` (antes ambigua)
- `droppable = true` (default): elegible para cofre, módulo Y progresión.
- `droppable = false`: NUNCA sale por recompensa de módulo ni de progresión
  (`HardwareCatalog.eligibleForModuleReward/eligibleForProgressionReward` lo excluyen).
  SÍ puede salir por cofre si cumple tier+nivel+pesos (`eligibleForChestReward` ignora
  el flag). Uso: piezas trofeo tipo `cpu_amd_r7_x3d`, que solo se consiguen jugando la gacha.

## Progresión y recompensas (3 capas separadas)
| Capa | Cuándo | Qué entrega | Idempotencia |
|------|--------|-------------|--------------|
| **Nivel normal** | completar cualquier lección | oro + XP + estrellas. **NUNCA hardware.** | — |
| **Hito** | condición de `MilestoneCatalog` cumplida | oro/XP/componente del `RewardDescriptor` | `PlayerState.claimedMilestones` |
| **Módulo completo** | todas las lecciones de un módulo hechas | mejor pieza temática desbloqueable | `PlayerState.claimedModuleRewards` |

- **Reducción de economía P4/P4.1 (SOLO capa "Nivel normal"):** `RewardRules.LESSON_GOLD_MULTIPLIER`
  (P4: 0.50 → **P4.1: 0.65**, suavizado por playtest) y `RewardRules.LESSON_XP_MULTIPLIER`
  (0.85, sin cambios — sin evidencia de que también estuviera desbalanceada) se aplican en
  `GameViewModel.finishLesson` como ÚLTIMO paso — después de multiplicador de estrellas,
  bonus diario, combo y desafío, floor vía `.toInt()`. NO tocan: XP de consolación por fallo
  (`FAIL_CONSOLATION_XP`), premios de hitos, premios de módulo, Diagnóstico Técnico, Unir
  Conceptos, ni la primera recompensa de un encargo de Abso (todos viven fuera de las
  variables `gold`/`xp` reducidas).
  `LessonSummary` expone `lessonNetGold`/`lessonNetXp` (recompensa PURA de la lección, ya
  reducida) separado de `goldEarned`/`xpEarned` (delta TOTAL acreditado, incluye hitos/módulo
  sin reducir) — el resumen en UI muestra ambos por separado. El texto de combo/desafío
  (P4.1) dice "Incluye combos y desafíos ya ajustados por balance." — el texto viejo
  ("...antes de la reducción") sugería erróneamente que el número mostrado era pre-multiplicador.

- **Hitos:** `data/Progression.kt`. Condiciones: `LESSONS_COMPLETED`, `TOTAL_STARS`,
  `ACCOUNT_LEVEL`, `MODULES_COMPLETED`. Agregar = añadir entrada en `MilestoneCatalog`.
  Premios curados por id fijo (`RewardDescriptor.componentId`) — NO pasan por el sorteo
  ponderado de cofres/módulos.
- **Evaluación en tiempo real (P2 — cierra deuda de v1.4):** `GameViewModel.evaluateAndGrantMilestones`
  es la ÚNICA puerta de entrega, llamada tras CUALQUIER evento que pueda cruzar un umbral:
  lección/módulo (`finishLesson`), diagnóstico resuelto (`nextTriageCase`), ronda de Unir
  Conceptos ganada, y primera PC encendida (`runVirtualPcBoot`). Idempotente vía
  `claimedMilestones` — llamarla de más nunca duplica un hito ya reclamado.
- **`ProgressionEngine.progressValue(state, condition)` (P2):** valor numérico actual para
  cualquier condición de hito, SIN mirar `target`. Fuente única para `MilestonesScreen` — la
  UI nunca debe recalcular estas reglas por su cuenta.
- **Módulo (corregido en Etapa D):** `ProgressionEngine.moduleReward` ya NO usa
  `maxByOrNull { tier }` sobre `dropPool` (eso entregaba siempre la mejor pieza posible del
  pool, y como el pool no filtraba bien por `unlockLevel`, podía dar `LEGENDARY` a nivel 1
  — ej. GPU RTX 4090 con `unlockLevel` default 1). Ahora usa el mismo
  `HardwareCatalog.pickRewardItem` que los cofres: sorteo ponderado por nivel, temático
  (categoría del módulo vía `RewardRules.preferredDropType`, 1=CPU/2=PSU/3=GPU/4=RAM/5=STORAGE),
  con `eligibleForModuleReward` (excluye trofeos `droppable=false`) y fallback descendente.
- **Balance de gama:** un jugador nivel 1 nunca recibe EPIC/LEGENDARY, ni por cofre ni por
  módulo. El 7800X3D (`droppable=false`, `unlockLevel=35`) jamás cae por progresión ni módulo
  (solo cofre, cuando el sorteo llegue a LEGENDARY en nivel 31+).
- **Rareza vs potencia:** `ComponentTier` es a la vez banda de rareza y potencia
  aproximada; el gate real es `unlockLevel` + los pesos de `chestTierWeights`. No se
  rediseñó el catálogo — solo se cerró el gating que faltaba.

## Estrellas y resumen (`data/LessonScoring.kt`)
- **StarScoring:** 0★ <3 correctas · 1★ =3 · 2★ =4 · 3★ =5/5 sin timeouts y ≤100s.
  Degradaciones explicadas en texto + hint de siguiente estrella.
- **Timeout:** cuenta como incorrecta, NO revela la respuesta (flag `wasTimeout`). La
  correcta se ve en el resumen.
- **Consejos de Abso:** el resumen muestra microaprendizaje en voz del mentor
  (`AbsoAdvisor`, prefijos rotativos), máx 3 + "+N más". `QuizQuestion.absoTip` opcional;
  si vacío deriva de `explanation`.

## Minijuego "Unir Conceptos" (`data/MatcherContent.kt`)
- 25 pares con periféricos, etiquetados EASY/MEDIUM/HARD.
- **Timer por ronda propio** (40→25s según ronda; ≠ timer de preguntas). Timeout =
  ronda perdida sin premio ni subir dificultad, sin crash.
- **Escalada:** dificultad sube EASY→HARD por ronda. **Anti-repetición** ventana de 8 ids.
- **Reward moderado:** 15 oro + 20 XP + bonus velocidad (tope 8), vía `addXpAndGold`.

## Modo "Diagnóstico Técnico" (antes "Triage")
- **Nombre visible:** "Diagnóstico Técnico" / "Soporte Técnico".
- **Catálogo (P2 — 3→12 casos):** `data/TriageCatalog.kt` (movido fuera de `GameViewModel`).
  12 casos: 4 Principiante, 4 Medio, 4 Avanzado. IDs protegidos `t_1..t_3` (preexistentes)
  + `t_4..t_12` (nuevos, consecutivos y estables — NO renombrar ninguno).
- **Turnos:** `TriageCatalog.pickTurn(state, random)` arma `TICKETS_PER_TURN = 5` casos por
  sesión: prioriza pendientes (`PlayerState.completedTriageTicketIds`), completa con
  resueltos si faltan, nunca repite id dentro del turno, ordena por dificultad ascendente.
  `random` inyectable — tests deterministas con semilla fija, no estadística sobre tiradas.
  `GameViewModel.currentTriageTurn` (StateFlow) es la sesión activa; `triageTickets` (getter)
  sigue existiendo pero apunta al catálogo COMPLETO, no a la sesión — no usar para índices de UI.
- **Recompensa: SOLO primera resolución paga (P2).** `GameStateManager.resolveTriageTicket`
  es idempotente vía `completedTriageTicketIds`: repetir un caso ya pagado, o un doble-tap
  sobre "siguiente caso", nunca vuelve a sumar oro/XP.
- **Máquina de estados:** fallo → reintenta el mismo caso (sin avance, sin premio, sin
  revelar respuesta) · éxito → paga (si corresponde) y avanza · último caso del turno →
  terminal `isTriageSequenceCompleted` (pantalla de cierre). Repetir es acción explícita del
  jugador (`startTriageGame` arma un turno nuevo). **Sin loop accidental al primer caso.**

## Taller y validación de PC (`data/CompatibilityEngine.kt`)
- `checkBuild` es null-safe: guard clause temprano que lista TODOS los componentes core
  faltantes (CPU/Mobo/RAM/PSU) sin ejecutar lógica de encendido posterior.
- **Crash corregido:** el `Dialog` de logs de POST capturaba `postLogs` en un snapshot
  inmutable antes de renderizar (antes hacía `postLogs!!` en la subcomposición → NPE al cerrar).
- `CompatibilityResult` expone `isValid`, `errors`, `warnings`, `calculatedPowerNeeded`
  (consumo) y `performanceScore` — estos 3 últimos son la fuente numérica que usa el
  Taller con Propósito (P3) para evaluar encargos. Nunca se recalculan en paralelo.

## Taller con Propósito — Encargos de Abso (P3, `data/WorkshopContracts.kt`)
El Taller ahora tiene 3 vistas dentro del mismo tab (sin tab inferior nuevo): **Armar**
(ensamblador existente + encargo activo), **Encargos** (catálogo de 9), **Mis Builds**
(5 slots + récord personal).

- **`WorkshopContractCatalog`**: 9 encargos (`abso_01_office`..`abso_09_master`), cadena
  lineal de prerrequisitos (cada uno requiere el anterior + nivel de cuenta). IDs
  estables — NO renombrar. Cada contrato trae una `referenceBuildIds` (ids de catálogo)
  VERIFICADA por test contra el `CompatibilityEngine` real, no un mock paralelo.
- **`WorkshopContractEngine`**: puro, sin Android. `totalValue` (suma de `price` de piezas
  instaladas, NO oro gastado), `isUnlocked` (nivel + prerrequisito), `status` (LOCKED/
  AVAILABLE/ACTIVE/COMPLETED), `evaluate` (compara una build + su `CompatibilityResult` YA
  calculado contra los requisitos del contrato — nunca recalcula compatibilidad). El primer
  check SIEMPRE es "Arranque válido (POST)"; un build inválido nunca puede satisfacer nada.
- **Flujo:** seleccionar encargo (`GameViewModel.selectWorkshopContract`, revalidado también
  en `GameStateManager` — un contrato bloqueado no puede activarse ni llamando directo) →
  el Taller muestra un checklist EN VIVO (`evaluateWorkshopContract`, sin necesidad de
  encender) → el jugador enciende la PC → si el resultado cumple, aparece "Entregar a
  Abso" → un diálogo de confirmación lista las piezas que se van a retirar (P4) →
  `deliverActiveWorkshopContract` llama a `GameStateManager.deliverWorkshopContract`,
  que REVALIDA todo desde cero (encargo existe, desbloqueado, build cumple, inventario
  tiene stock real de cada pieza instalada) antes de pagar.
- **Entrega transaccional (P4 — reemplaza `completeWorkshopContract`):**
  `GameStateManager.deliverWorkshopContract` devuelve un resultado sellado
  `WorkshopDeliveryOutcome` (`Delivered`/`Rejected` con `WorkshopRejectionReason`
  CONTRACT_NOT_FOUND/CONTRACT_LOCKED/REQUIREMENTS_NOT_MET/INVENTORY_MISMATCH). Una entrega
  exitosa, primera vez O repetida, en una única escritura atómica:
  - paga 100% del oro/XP la primera vez, 70% floor (`RewardRules.REPEAT_CONTRACT_REWARD_MULTIPLIER`)
    en repeticiones;
  - retira EXACTAMENTE 1 unidad de CADA pieza instalada del inventario (duplicados y piezas
    no usadas en el armado sobreviven intactos);
  - vacía `assembledPcIds` y cierra `activeWorkshopContractId` (SIEMPRE, primera vez o
    repetición — el jugador debe reseleccionar y rearmar para repetir);
  - guarda el snapshot como récord solo si supera estrictamente el score anterior.
  Un `Rejected` NUNCA muta nada (ni oro, ni inventario, ni armado, ni progreso).
  `registerWorkshopRecord` (función standalone de P3) fue ELIMINADA — su lógica vive
  inline dentro de `deliverWorkshopContract`.
- **`WorkshopContractStatus.REPEAT_ACTIVE`** (P4, nuevo): un contrato ya completado que
  vuelve a ser el pedido activo (repetición en curso) — distinto de `ACTIVE` (nunca
  entregado) y `COMPLETED` (completado, sin pedido activo ahora). La UI muestra
  "Repitiendo…"; un contrato `COMPLETED` (sin repetir) muestra "Nuevo pedido" + la
  recompensa reducida al 70% como preview.
- **Récord personal:** solo se reemplaza `bestWorkshopBuild` si el nuevo score supera
  ESTRICTAMENTE al actual (empate no cuenta). Visible en la cabecera del Taller en las 3
  vistas, exista o no guardado en un slot.
- **Mis Builds — 5 slots fijos** (`slot_1`..`slot_5`, `BuildSnapshot` + `SavedWorkshopBuild`):
  - Solo se puede guardar una build que arrancó sin errores de POST.
  - Nombre: 1-24 caracteres, se recorta con `trim().take(24)`; vacío/blanco cae a "Build N".
  - Cargar un slot revalida que CADA pieza siga existiendo en el catálogo Y en el
    inventario actual del jugador (`loadWorkshopBuildSlot` devuelve `null` sin tocar el
    estado si no) — nunca carga una build con piezas fantasma. Reemplaza `assembledPcIds`
    en una única escritura atómica.
  - El score guardado es HISTÓRICO — al reencender la PC se recalcula con
    `CompatibilityEngine`, nunca se confía en el valor persistido para gameplay.
- **Hitos (P3):** `MilestoneCondition.WORKSHOP_CONTRACTS_COMPLETED`, 3 hitos nuevos
  (1/3/9 encargos completados). Se evalúan igual que el resto — vía
  `GameViewModel.evaluateAndGrantMilestones`, llamado dentro de `deliverActiveWorkshopContract`.
- **Builds guardadas incompletas (P4):** `WorkshopBuildsView` calcula, por slot, cuántos
  componentes del snapshot ya no existen en el catálogo o ya no están en el inventario
  actual; si hay al menos 1, el slot muestra badge "Faltan N componentes" y el botón
  "Cargar" se deshabilita ("Incompleta") — la build sigue visible, nunca se borra sola.
- **Fuera de alcance (aún, documentado):** compra individual de hardware, encargos
  aleatorios o con fecha, fusión de duplicados (solo venta, no fusión — ver abajo).

## Venta de duplicados (P4, nuevo — `GameStateManager.sellDuplicateComponents`)
- Precio por rareza: `RewardRules.sellPrice(tier)` = COMMON 50 / RARE 100 / EPIC 200 /
  LEGENDARY 350. Única fuente — nunca duplicar la tabla en UI.
- Resultado sellado `SellDuplicatesOutcome.Sold/Rejected`. SIEMPRE conserva ≥1 copia del
  ítem — vender la última unidad está estructuralmente prohibido (se rechaza antes de
  tocar nada). `sellAll=false` vende 1 unidad excedente; `sellAll=true` vende TODO el
  excedente de una vez. Revalida cantidad/precio y acredita oro en una única escritura
  atómica — no hay doble acreditación posible.
- UI: Stock (`InventoryStoreTab`) agrupa por id con badge "xN"; `ComponentDetailDialog`
  agrega "Vender uno"/"Vender todos" con un `AlertDialog` de confirmación que muestra
  cantidad y oro exactos ANTES de ejecutar la venta.
- Entregar una PC (workshop) SÍ puede consumir la última copia de una pieza — es una
  decisión explícita del jugador y usa un camino distinto (`deliverWorkshopContract`,
  no `sellDuplicateComponents`). No confundir ambos flujos.

## Ruta de aprendizaje — persistencia de posición (P4)
- `LazyListState` de `LearningRouteTab` elevado a `MainDashboard` vía
  `rememberSaveable(saver = LazyListState.Saver)` — antes vivía dentro del propio tab y
  se perdía cada vez que `activeLesson`/`lessonSummary` lo desmontaban (volver de una
  lección/resumen tiraba al usuario al principio de la ruta). Ahora sobrevive a eso Y a
  recreación de Activity. Claves estables agregadas en el `LazyColumn`
  (`item(key = "module_header_$modNum")`, `itemsIndexed(lessons, key = { _, l -> l.id })`).
  No hay avance automático de nivel ni salto forzado — el usuario vuelve exactamente
  donde estaba.

## Stock
- Grid por categoría; tocar una pieza abre `ComponentDetailDialog` con rol, uso
  recomendado, etapa + nivel de desbloqueo, especificaciones reales y valor.
- Metadatos derivados en `HardwareCatalog` (labels + `compatibilityHint` null-safe).

## Pantalla de Hitos/Logros (P2 — `ui/screens/MilestonesScreen.kt`)
- Ícono de trofeo en `StatsHeaderBar` (no es una 5ª pestaña inferior; reemplaza al ícono de
  Info, que se movió dentro de Ajustes).
- Solo lectura: muestra título, descripción, progreso numérico + barra (vía
  `ProgressionEngine.progressValue`), recompensa, y estado (`En progreso`/`Completado`).
  **Sin botón de reclamar** — la entrega sigue siendo 100% automática.
- Orden: pendientes más próximos a completarse primero (`target - progress` ascendente),
  completados al final.

## Ajustes / Accesibilidad (P2 — `data/AppPreferences.kt`, `ui/screens/SettingsScreen.kt`)
- **`AppPreferences`:** `textScale` (SMALL 0.90/MEDIUM 1.00/LARGE 1.15), `fontChoice`
  (SANS/SERIF/MONO), `hapticsEnabled`, `musicEnabled`+`musicVolume` (0-100, default 35),
  `soundEffectsEnabled`+`soundEffectsVolume` (0-100, default 70).
- **Persistencia independiente:** archivo `tech_game_app_preferences` (`AppPreferencesManager`),
  NUNCA en el mismo archivo que `PlayerState`. "Restablecer ajustes" no toca oro/XP/stock/hitos.
- **Enums desconocidos no rompen nada:** internamente los enums viajan como `String` en el
  DTO de persistencia; un valor futuro/corrupto cae a su default SIN resetear el resto de
  los campos (cada uno se resuelve por separado en `load()`).
- **Aplicación vía tema, no por Text() individual:**
  - `textScale` multiplica `LocalDensity.fontScale` en `MyApplicationTheme` — Compose escala
    TODO `.sp` de la app automáticamente (mismo mecanismo que la accesibilidad del sistema).
  - `fontChoice` pisa `Typography.bodyLarge.fontFamily`; `Scaffold`/`Surface` exponen
    `typography.bodyLarge` como `LocalTextStyle` por defecto, así que cualquier `Text()` sin
    `fontFamily` propio hereda la familia elegida.
  - Ningún `Text()` existente se tocó para lograr esto.

## Audio y vibración (P2 — `ui/sound/SoundManager.kt`)
- **Única puerta de entrada:** `SoundManager` (singleton). `MediaPlayer` para música en loop,
  `SoundPool` para SFX cortos, `Vibrator`/`VibrationEffect` (SDK24-safe) para hápticos.
- **Assets en `assets/audio/` (NO `res/raw`):** un archivo ausente lanza `IOException`
  capturada — el evento queda silencioso, NUNCA crashea. Ver `assets/audio/README.md` para
  la lista exacta de archivos esperados. **Los .ogg reales todavía NO están provistos** —
  P2 dejó la estructura lista; production los agrega sin tocar código.
- **Lifecycle (`MainActivity`):** `onPause`→`soundManager.onAppBackground()` (pausa música),
  `onResume`→`onAppForeground()` (reanuda SOLO si `musicEnabled`), `onDestroy`→`release()`
  (libera MediaPlayer/SoundPool — nunca antes).
  - En SoundManager: `applyPreferences` es la única forma de cambiar toggles/volúmenes.
  - Audio focus real: pausa/duckea ante otra fuente de audio, no pisa el volumen global del
    dispositivo bajo ninguna circunstancia.
- **Vibración:** requiere `<uses-permission android:name="android.permission.VIBRATE"/>`
  en el manifest (agregado en P2 — sin esto, `Vibrator.vibrate()` no hace nada en device real,
  sin crash). Pulsos cortos por evento (click/confirm/reject/highlight); nunca por
  recomposición ni temporizadores.
- **Eventos cubiertos:** click, acierto (`playMatchSuccess`), error (`playError`, nuevo en
  P2 — antes las respuestas incorrectas sonaban igual que un click genérico), cofre, subida
  de nivel.

## Mecánicas NO activas (documentado para evitar confusión)
- **"Pedido perdido" / entrega fallida:** NO existe. No hay probabilidad oculta de cobrar
  y no entregar. Idea futura, no funcionalidad actual.
- **Cofres gratis (`claimsRemaining`):** contrato listo, sin fuente que otorgue claims.
