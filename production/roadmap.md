# Roadmap — Aprende Computación

*Actualizado: 2026-08-22 (P4.3 — infraestructura de audio/legal/release implementada, NO release-ready: faltan audios/licencias del usuario. P4.2 cerrada, tag `p4.2-stabilized`). Corto y priorizado sobre el estado real.*

## Estado

MVP integrado y estable. Loop completo: aprender → obtener hardware → practicar → armar
→ validar → **entregar encargos de Abso (consume piezas reales, P4) → mejorar récords o
repetir → vender duplicados**. Ajustes/Hitos/Diagnóstico ampliado (P2). Cofres y módulos
gatean rareza por nivel (Etapa D). **208 tests automatizados verdes** (0 fallos).
Persistencia legacy verificada (incluye migración `build_boot_complete` y schema
v2→v3→v4, sin cambios de schema en P4/P4.1). **P1 cerrada** (recorrido físico aprobado).
**P2 cerrada por validación manual del usuario.** **P3 cerrada a nivel código/tests** —
su pendiente de device pass quedó absorbido por los fixes de P4 (ruta + consumo real).
**P4 secciones 1-5 implementadas y con gate completo corrido en device** (Sony G3223) +
keystore temporal de validación. **P4.1 (2026-08-22) rebalanceó `CHEST_PRICE` (500→300) y
oro de lección (×0.50→×0.65)** tras detectar en playtest que el ritmo anterior bloqueaba
el Taller/Encargos por falta de componentes — validado con tests+lint+assembleDebug, sin
device conectado esta vuelta. **P4 secciones 6 (RC real) y 7 (Play Store) siguen sin
empezar** — ver bloqueos reales abajo. **P4.2 (2026-08-22) — 5 sub-fases de
estabilización implementadas**: baseline Git auditado (P4.2.1), guardado con backup +
`commit()` (P4.2.2), racha diaria por día calendario (P4.2.3), deuda de build/toolchain
(Foojay fuera, wrapper 9.6.1, catálogo limpio, Compose sin warnings, `IconDipSize`
resuelto de raíz) (P4.2.4), documentación real sin contradicciones (P4.2.5). Gate final
consolidado corrido (208 tests, lint 0, wrapper offline OK) + tag `p4.2-stabilized`.
**P4.3 (2026-08-22) — infraestructura de audio/legal/release implementada, NO
release-ready**: gate `validateReleaseAudioAssets` (falla release sin los 6 `.ogg` o con
`LEGAL.md` pendiente, debug sigue tolerante), `SoundManager` auditado (ya soporta todo),
`PRIVACY-POLICY.md` nuevo (borrador publicable, 2 placeholders), procedencia de
iconos/fuentes/imágenes auditada en `LEGAL.md` (sin hallazgos). **Bloqueo real: faltan
los 6 audios reales + licencia, solo el usuario puede proveerlos** — sin eso, P4.4 no
puede cortar un RC real.

## Etapa D — Gating de rareza en cofres (2026-07-29) — HECHO
- ✅ Cofres y premio de módulo gateados por nivel (sorteo ponderado, `unlockLevel`
  normalizado en todo el catálogo). Ver CHANGELOG v1.5 / SYSTEMS.md.
- ✅ Migración de `"build_boot_complete"` a `hasBuiltFirstPc`.
- ✅ Oro del resumen coincide con el oro acreditado real.
- ✅ Tienda comunica rarezas disponibles reales (no promesa genérica).

---

## P1 — Play-ready / Estabilidad — CERRADA
1. ✅ **Pruebas manuales en dispositivo físico** — aprobadas por el usuario (2026-07-30).
2. ✅ **`applicationId` propio** (`com.enzog.aprendecomputacion`) + keystore de release externo
   + APK/AAB firmado.
3. ✅ **Dependencias muertas removidas** (Retrofit/OkHttp/Firebase/Room).
4. ✅ **Lint/build release limpios** con R8 activo, backup desactivado, docs Play-ready.

## P2 — Retención, Accesibilidad y Prácticas v1.6 — CERRADA (validación manual del usuario)
1. ✅ **Pantalla de Hitos/Logros** dedicada — progreso real vía `ProgressionEngine.progressValue`.
2. ✅ **Evaluación de hitos en tiempo real** desde lección/módulo/diagnóstico/matcher/primera PC.
3. ✅ **Ajustes/Accesibilidad**: texto (3 tamaños), tipografía (3 familias), vibración,
   música+volumen, efectos+volumen, todo persistente y separado del progreso.
4. ✅ **SoundManager real** (MediaPlayer/SoundPool/Vibrator, lifecycle, audio focus).
   ⚠️ **Sigue pendiente antes de publicar:** proveer los `.ogg` reales en `assets/audio/`
   (loop + 5 SFX, ver README ahí) y registrar su licencia en `LEGAL.md`. Sin esto el audio
   queda silencioso (no bloquea build/tests, sí bloquea la experiencia real). Esta deuda
   sobrevive a P2 y P3 — no se resuelve hasta que el usuario provea los archivos.
5. ✅ **Diagnóstico Técnico 3→12 casos** con turnos de 5, pago solo en primera resolución.
6. **Más hitos de cadena** (completar N módulos, racha de X días) — solo datos en
   MilestoneCatalog, no implementado todavía.

## P3 — Taller con Propósito / Encargos de Abso v1.7 — CERRADA (código/tests)
1. ✅ **9 encargos de Abso** (`abso_01_office`..`abso_09_master`), cadena lineal de
   prerrequisitos + nivel. `WorkshopContractEngine` puro reutiliza `CompatibilityEngine`
   sin recalcular nada en paralelo.
2. ✅ **Récord personal** (`bestWorkshopBuild`, solo mejora estricta) + **5 slots de builds
   guardadas** (`slot_1`..`slot_5`, nombre 1-24 chars, revalida ownership al cargar).
3. ✅ **3 hitos nuevos** de encargos completados (1/3/9), evaluados en tiempo real igual
   que el resto.
4. ✅ **Venta/fusión de componentes duplicados** — implementada en P4 (venta; fusión sigue
   sin implementar, no pedida por el prompt de P4).
5. Su pendiente de "prueba manual en dispositivo" quedó absorbido por el checklist manual
   de P4 (ver `RELEASE.md` sección "P4 Manual Device Checklist") — P3 ya no bloquea nada
   por separado.

## P4 — Economía, Integridad del Taller y Release Candidate v1.8 — SECCIONES 1-5 HECHAS, 6-7 NO EMPEZADAS
1. ✅ **Fix P1 obligatorio — ruta pierde posición**: `LazyListState` elevado y guardado
   (`rememberSaveable`), sobrevive a lección/resumen y a recreación de Activity.
2. ✅ **Fix P1 obligatorio — entrega de PC no consumía piezas**:
   `GameStateManager.deliverWorkshopContract` (transaccional, reemplaza
   `completeWorkshopContract`) retira exactamente 1 unidad de cada pieza instalada,
   conserva duplicados/piezas ajenas, revalida todo, nunca muta en rechazo.
3. ✅ **Contratos — repetición real**: paga 70% floor, consume la PC completa, exige
   reseleccionar+rearmar, estado visual `REPEAT_ACTIVE`, confirmación antes de entregar.
4. ✅ **Economía centralizada, rebalanceada en P4.1**: `CHEST_PRICE` 300 (era 500), lección
   oro×0.65 (era ×0.50)/xp×0.85 (último paso, no toca hitos/módulo/consolación/
   Diagnóstico/Unir Conceptos/primera recompensa de encargo), venta de duplicados por
   rareza (siempre conserva 1 copia).
5. ✅ **Gate completo corrido (P4) + gate de rebalance (P4.1)**: 171/171 unit tests, lint 0
   errores, `assembleDebug` OK. `connectedDebugAndroidTest`/`assembleRelease`/`bundleRelease`
   verificados en el gate de P4 (Sony G3223 + keystore temporal, destruido) — no repetidos
   en P4.1 por no haber device conectado ni cambio de firma/versión.
6. ❌ **RC v1.8 real** — NO empezada: falta decidir/crear la upload key definitiva de Play
   App Signing (paso del usuario, fuera del repo), cortar `versionCode=7`/`versionName="1.8"`
   recién ahí, y generar los artefactos firmados definitivos.
7. ❌ **Play Store** — NO empezada: cuenta, App Signing, testing interno, política de
   privacidad, Data Safety, clasificación etaria, ficha de tienda.
8. ❌ **Audio real** — sigue bloqueado por el usuario: faltan los 6 `.ogg` + licencias en
   `LEGAL.md`.
9. ❌ **Recorrido manual completo del checklist P4** en el Sony — no se hizo todavía (ver
   `RELEASE.md`).
10. **Balance de fuentes/sumideros con datos de playtest real** — primera iteración hecha
    en P4.1 (rebalance de `CHEST_PRICE`/oro de lección por feedback manual). Sigue
    pendiente medir con datos de playtest más amplios si 300/×0.65 es el punto justo o
    necesita otro ajuste.
11. **Techo de economía vs valor del catálogo** (encargos `abso_07`/`abso_09` sin cap de
    presupuesto) — deuda no auditada, requiere playtest.
12. **Posible incoherencia `level` vs `xpNeeded`** — deuda no confirmada como bug, sin auditar.
13. **Pantalla de probabilidad/transparencia avanzada del cofre** (porcentajes exactos,
    histórico de qué salió) — mejora de confianza, no bloqueante.

## P5 — Contenido
1. ✅ **Más casos de Diagnóstico Técnico**: 3→12 (P2). Sigue escalando igual de fácil para más.
2. **Ampliar pool de Unir Conceptos** con dificultad avanzada (redes, refrigeración líquida, BIOS).
3. **Consejos de Abso a medida** (`absoTip`) para las preguntas más falladas según playtest.
4. **Módulos 6-7** (Motherboard, SO/Software) — mismo patrón 10×5.

---

## Orden de implementación recomendado
P1-P3 cerradas, P4 secciones 1-5 implementadas y validadas por gate automático+device.
Siguiente, en cualquier orden según decida el usuario: (a) upload key real → cortar RC
v1.8, (b) recibir los 6 `.ogg` + licencias, (c) recorrido manual completo del checklist
P4 en el Sony. Las tres son independientes entre sí. Play Store (P4.7) es el último paso,
depende de que las tres anteriores estén cerradas. P5 es relleno continuo de bajo riesgo,
sin empezar.

## Explícitamente fuera de scope ahora
Backend/nube, multijugador, crafting, "pedido perdido" (no activo — ver SYSTEMS.md),
monetización agresiva. No tocar hasta validar retención con usuarios reales.
