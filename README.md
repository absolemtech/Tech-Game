# Aprende Computación

Juego educativo para Android sobre hardware de PC — lecciones tipo trivia,
progresión con oro/XP/hitos, un taller donde armás y validás PCs, y encargos
de un mentor lobo (Abso) que ponen a prueba lo que aprendiste.

Repositorio privado. Ver [LICENSE](LICENSE) — todos los derechos reservados,
no es software de código abierto.

## Estado actual

- Versión en código: `versionName = "1.7"`, `versionCode = 6` (RC v1.8 aún no cortado)
- Application ID: `com.enzog.aprendecomputacion`
- Fase actual: P4.3 (audio/legal/release-quality) — infraestructura implementada
  (gate de release, `PRIVACY-POLICY.md`, procedencia de assets auditada), **NO
  release-ready**: bloqueada hasta que se provean los 6 `.ogg` reales + su licencia.
  P4.2 (estabilización) cerrada, tag `p4.2-stabilized`.
- Detalle completo: [PROJECT_STATE.md](PROJECT_STATE.md)

## Stack

- Android nativo — Kotlin 2.2, Jetpack Compose, Material 3 (ver
  [docs/architecture/ADR-001-native-kotlin-compose-stack.md](docs/architecture/ADR-001-native-kotlin-compose-stack.md))
- Gradle 9.6.1 (via Gradle Wrapper, `game-android/gradlew`), JDK 21, Android SDK 36.1
  — SDK/JDK viven en `tools/` (no versionado, ver `RELEASE.md` para cómo obtenerlo)
- Persistencia: Moshi JSON en SharedPreferences
- Tests: JUnit 4 + Robolectric + Roborazzi (screenshot)

## Build

Desde `game-android/`, con el Gradle Wrapper (recomendado — funciona offline una vez
descargado Gradle 9.6.1 una primera vez):

```powershell
$env:JAVA_HOME='C:\path\to\tools\jdk-21'
$env:ANDROID_HOME='C:\path\to\tools\android-sdk'
.\gradlew.bat testDebugUnitTest --console=plain
.\gradlew.bat lintDebug --console=plain
.\gradlew.bat assembleDebug --console=plain
```

`JAVA_HOME` debe ser JDK 21 explícito — con Java 17 Robolectric + SDK 36 fallan antes
de correr los tests. Ver [game-android/README.md](game-android/README.md) para detalle,
y [RELEASE.md](RELEASE.md) para builds de release (firma, requisitos, checklist).

## Estructura

```text
game-android/    Proyecto Android real (código fuente del juego)
docs/            Solo docs/architecture/ADR-001 (decisión real de stack) — el resto
                 del template CCGS (engine-reference, examples, registries vacíos)
                 no está versionado, ver production/baseline-p4.1-audited.md
design/          GDD histórico (design/gdd/game-concept.md)
production/      Estado de producción: CHANGELOG, SYSTEMS, roadmap
```

`.claude/`, `Claude-Code-Game-Studios/`, `CCGS Skill Testing Framework/`, `src/`
y `tools/` son andamiaje de desarrollo/framework — no forman parte del
producto y no están versionados (ver `.gitignore`).

## Documentación — jerarquía y autoridad

De más a menos autoritativo para "qué es verdad ahora mismo":

1. **[PROJECT_STATE.md](PROJECT_STATE.md)** — estado real del proyecto: qué está hecho,
   qué falta, bloqueos reales. Si algo contradice a otro doc, PROJECT_STATE gana.
2. **[production/SYSTEMS.md](production/SYSTEMS.md)** — arquitectura real de los
   sistemas del juego (cómo funciona el código HOY, no cómo se diseñó originalmente).
3. **[RELEASE.md](RELEASE.md)** — identidad de la app, proceso de build/firma,
   checklists de validación manual.
4. **[SECURITY.md](SECURITY.md)** / **[LEGAL.md](LEGAL.md)** — postura de seguridad y
   cumplimiento legal reales (sin backend/cuentas/ads/billing).
   [`PRIVACY-POLICY.md`](PRIVACY-POLICY.md) — texto base listo para publicar (P4.3),
   con 2 placeholders (fecha, contacto) que son decisión del usuario.
5. **[production/CHANGELOG.md](production/CHANGELOG.md)** — historial de versiones,
   más detallado pero puede quedar un paso atrás del estado real entre fases.
6. **[production/roadmap.md](production/roadmap.md)** — plan priorizado, siempre el
   menos autoritativo sobre "qué pasó" (es sobre "qué falta").
7. **[design/gdd/game-concept.md](design/gdd/game-concept.md)** — GDD histórico:
   documenta la intención de diseño original, NO necesariamente el balance actual
   (eso vive en `RewardRules`, código real, y se refleja en SYSTEMS.md/CHANGELOG.md).
8. **[production/baseline-p4.1-audited.md](production/baseline-p4.1-audited.md)** —
   snapshot congelado del baseline de Git, útil para comparar, no para "estado actual".

Los scripts `generate_curriculum*.js`/`update_*.js` en `game-android/` son históricos
y NO autoritativos — el currículum real vive editado a mano en `GameState.kt`
(cada script tiene su propio aviso al respecto).
