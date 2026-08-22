# Baseline — `baseline-p4.1-audited`

Punto de referencia para comparar contra todo lo que venga después. Generado al
inicializar Git en la raíz del repo (primer commit del historial).

## Identidad

- App: Aprende Computación
- Application ID: `com.enzog.aprendecomputacion`
- `versionName = "1.7"`, `versionCode = 6` (sin RC v1.8 cortado)
- Fase: P4.1 (rebalance de economía) implementada y validada

## Resultado de build (2026-08-22, re-verificado antes de este commit)

| Paso | Resultado |
|---|---|
| `testDebugUnitTest` | **171/171 passing**, 0 failures, 0 errors |
| `lintDebug` | **0 errores** |
| `assembleDebug` | OK |

Comando:

```powershell
cd game-android
$env:JAVA_HOME='...\tools\jdk-21'; $env:ANDROID_HOME='...\tools\android-sdk'
..\tools\gradle-9.6.1\bin\gradle.bat testDebugUnitTest lintDebug assembleDebug --console=plain
```

Desglose por suite (10 archivos de test):

| Suite | Tests |
|---|---:|
| AppPreferencesTest | 9 |
| ExampleRobolectricTest | 1 |
| ExampleUnitTest | 6 |
| GreetingScreenshotTest | 1 |
| LessonScoringTest | 22 |
| ProgressionTest | 30 |
| ReleaseReadinessTest | 4 |
| StabilizationTest | 72 |
| TriageCatalogTest | 9 |
| WorkshopContractsTest | 17 |
| **Total** | **171** |

## Hashes SHA-256

- `app-debug.apk` (P4.1, debug): `d4e9111b64a4d690b47acc14b68c7782893190ec3183ccbc2c06e08cf6d9eba1`
- `app-debug-androidTest.apk`: `362746dcf5cc378fece5953a6aa4aca67f770c2455dfede2660df77556c8a90e`

No hay artefacto de **release** vigente en este baseline: los últimos `app-release.apk`/
`app-release.aab` (2026-08-04) fueron firmados con un keystore de validación temporal
que ya se generó y destruyó en esa misma sesión — no representan la firma real, no se
re-generaron para este baseline, y no deben tratarse como candidato de release.

## APK debug disponible

`game-android/app/build/outputs/apk/debug/app-debug.apk` — instalable directo con
`adb install`, hash de arriba.

## Snapshot externo de seguridad (previo a este commit)

`C:\TechGame-Backups\p4.1-audited-20260822-094306\` — copia completa de `game-android/`
(incluye `debug.keystore` y los APK/AAB tal como estaban), copia suelta del APK P4.1,
`debug.keystore` aislado, y copia de toda la documentación (`README.md`,
`PROJECT_STATE.md`, `RELEASE.md`, `SECURITY.md`, `LEGAL.md`, `LICENSE`, `CLAUDE.md` raíz
+ `docs/` + `design/` + `production/`) previa a inicializar Git. Ver
`SNAPSHOT-README.txt` ahí dentro. No hay saves de prueba que respaldar — sin
dispositivo conectado al momento del snapshot, no existe ningún archivo de save
exportado en el repo.

## Alcance del versionado (corregido — auditoría P4.2.1)

La primera pasada de este baseline versionaba `docs/` y `design/` completos, lo que
arrastró de encaje contenido genérico del framework CCGS (referencias de engine
Unity/Unreal/Godot no usadas por el proyecto — ver ADR-001 —, guías de workflow del
framework, registros vacíos nunca poblados con datos reales, ejemplos de sesión). Se
corrigió: **solo queda versionado lo que es autoritativo para Aprende Computación.**

**Entra:**
- `game-android/` (código fuente y config; sin `build/`, `.gradle/`, `.kotlin/`,
  `local.properties`, `debug.keystore`, APK/AAB)
- `docs/architecture/ADR-001-native-kotlin-compose-stack.md` — ÚNICO archivo real bajo
  `docs/`: la decisión arquitectónica real de este proyecto (Android nativo, sin engine)
- `design/gdd/game-concept.md` — GDD histórico real del juego
- `production/` (CHANGELOG.md, SYSTEMS.md, roadmap.md, baseline-*.md — menos
  `session-state/` y `session-logs/`, efímeros por convención propia del proyecto)
- Raíz: `README.md` (reescrito — el original era el README del framework CCGS, no
  del juego), `PROJECT_STATE.md`, `RELEASE.md`, `SECURITY.md` (recortado — la mitad
  original era boilerplate de CCGS), `LEGAL.md`, `LICENSE` (reemplazado — era MIT del
  template, ahora es aviso de derechos reservados con titular real), `.gitignore`
- `CLAUDE.md` (raíz) — **se conserva como AUTORITATIVO y operativo**, no histórico: es
  la config real de este proyecto (stack, ruta de `game-android/`, referencia a
  ADR-001), no marketing genérico del framework.

**No entra (gitignored, queda en disco local pero fuera del historial):**
- `tools/` (JDK/SDK/Gradle — 1.6 GB, redistribuible, no es código fuente)
- `.claude/`, `.github/`, `Claude-Code-Game-Studios/` (incluye su propio `.git` anidado
  — nunca tratado como submódulo, simplemente ignorado), `CCGS Skill Testing
  Framework/`, `CONTRIBUTING.md`, `UPGRADING.md`, `src/` — andamiaje del framework CCGS
- `docs/CLAUDE.md`, `docs/COLLABORATIVE-DESIGN-PRINCIPLE.md`, `docs/WORKFLOW-GUIDE.md`,
  `docs/engine-reference/**` (Unity/Unreal/Godot — el proyecto no usa engine),
  `docs/examples/**` (transcripts de ejemplo del framework), `docs/registry/**`,
  `docs/architecture/tr-registry.yaml` — plantillas/registros del framework CCGS,
  ninguno tenía datos reales de este proyecto (registros con `requirements: []` /
  `last_updated: ""`, nunca poblados)
- `design/CLAUDE.md`, `design/registry/**` — mismo motivo: guía de autoría del
  framework y registro vacío, no contenido del juego
- `**/build/`, `.gradle/`, `.kotlin/`, keystores (`*.jks`/`*.keystore`/`debug.keystore`),
  `local.properties`, `.env`, APK/AAB, secretos

No se conservó ningún fragmento de lo removido "marcado como histórico" dentro del
repo — no había contenido con valor histórico real que preservar (eran plantillas
nunca completadas o docs genéricas del framework, no versiones anteriores de trabajo
propio). Los archivos siguen existiendo en disco (no se borraron), solo salieron del
tracking de Git.

## Cómo usar este baseline

Para comparar un estado futuro contra este punto:

```bash
git diff baseline-p4.1-audited -- game-android/
git log baseline-p4.1-audited..HEAD --stat
```
