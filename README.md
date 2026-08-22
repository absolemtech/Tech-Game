# Aprende Computación

Juego educativo para Android sobre hardware de PC — lecciones tipo trivia,
progresión con oro/XP/hitos, un taller donde armás y validás PCs, y encargos
de un mentor lobo (Abso) que ponen a prueba lo que aprendiste.

Repositorio privado. Ver [LICENSE](LICENSE) — todos los derechos reservados,
no es software de código abierto.

## Estado actual

- Versión en código: `versionName = "1.7"`, `versionCode = 6` (RC v1.8 aún no cortado)
- Application ID: `com.enzog.aprendecomputacion`
- Fase actual: P4.1 (rebalance de economía) implementada y validada
- Detalle completo: [PROJECT_STATE.md](PROJECT_STATE.md)

## Stack

- Android nativo — Kotlin 2.2, Jetpack Compose, Material 3 (ver
  [docs/architecture/ADR-001-native-kotlin-compose-stack.md](docs/architecture/ADR-001-native-kotlin-compose-stack.md))
- Gradle 9.6.1, JDK 21, Android SDK 36.1 — toolchain portable en `tools/`
  (no versionado, ver `RELEASE.md` para cómo obtenerlo)
- Persistencia: Moshi JSON en SharedPreferences
- Tests: JUnit 4 + Robolectric + Roborazzi (screenshot)

## Build

Desde `game-android/`:

```powershell
$env:JAVA_HOME='C:\path\to\tools\jdk-21'
$env:ANDROID_HOME='C:\path\to\tools\android-sdk'
.\..\tools\gradle-9.6.1\bin\gradle.bat testDebugUnitTest --console=plain
.\..\tools\gradle-9.6.1\bin\gradle.bat lintDebug --console=plain
.\..\tools\gradle-9.6.1\bin\gradle.bat assembleDebug --console=plain
```

Ver [RELEASE.md](RELEASE.md) para builds de release (firma, requisitos, checklist).

## Estructura

```text
game-android/    Proyecto Android real (código fuente del juego)
docs/            Documentación técnica (ADRs, referencias de engine, ejemplos)
design/          Documento de diseño del juego (GDD) y registro de entidades
production/      Estado de producción: CHANGELOG, SYSTEMS, roadmap
```

`.claude/`, `Claude-Code-Game-Studios/`, `CCGS Skill Testing Framework/`, `src/`
y `tools/` son andamiaje de desarrollo/framework — no forman parte del
producto y no están versionados (ver `.gitignore`).

## Documentación

- [PROJECT_STATE.md](PROJECT_STATE.md) — estado real del proyecto, qué está hecho y qué falta
- [production/SYSTEMS.md](production/SYSTEMS.md) — arquitectura de sistemas del juego
- [production/CHANGELOG.md](production/CHANGELOG.md) — historial de versiones
- [production/roadmap.md](production/roadmap.md) — plan priorizado
- [RELEASE.md](RELEASE.md) — proceso de release, identidad de la app, checklists
- [SECURITY.md](SECURITY.md) — postura de seguridad
- [LEGAL.md](LEGAL.md) — cumplimiento legal, licencias de assets, marcas
