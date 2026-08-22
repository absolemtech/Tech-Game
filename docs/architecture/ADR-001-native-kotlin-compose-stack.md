# ADR-001: Stack nativo Kotlin + Jetpack Compose (reemplaza a Unity)

**Status**: Accepted
**Date**: 2026-07-07
**Manifest Version**: n/a (pre-manifest)

## Context

El 2026-07-07 (madrugada) se configuró Unity 6.3 LTS como motor vía `/setup-engine`,
antes de conocer que el usuario ya tenía una implementación funcional del juego.
Horas después, el usuario entregó `aprende-computación.zip`: un proyecto Android
nativo completo generado en Google AI Studio (Kotlin 2.2.10, Jetpack Compose,
AGP 9.1.1) con 51 lecciones en 5 categorías (CPU, PSU, GPU, RAM, SSD), mentor
lobo "Abso", minijuegos, taller de ensamblado e inventario/tienda — y pidió
continuar hacia un APK jugable con deadline de ~1 hora.

Unity no está instalado en la máquina (instalación + proyecto nuevo + build
Android habría tomado varias horas y descartado ~250 KB de código funcional).

## Decision

Adoptar **Kotlin + Jetpack Compose (Android nativo)** como stack definitivo del
proyecto, compilado con Gradle 9.6.1 + JDK 21 + Android SDK 36.1 (toolchain
portable en `tools/`). El proyecto vive en `game-android/`.

## Consequences

**Positivas**
- APK jugable el mismo día reutilizando todo el trabajo previo del usuario
- Stack más liviano que Unity para un juego 100% UI (mejor arranque, APK menor)
- Compose es idiomático para pantallas tipo Duolingo; sin overhead de engine
- Test unitarios con JUnit/Robolectric ya configurados en el proyecto

**Negativas / deudas**
- `CLAUDE.md` y `.claude/docs/technical-preferences.md` describen Unity — deben
  actualizarse (naming C#→Kotlin, especialistas unity-*→lead-programmer/ui-programmer)
- Los docs de `docs/engine-reference/unity/` quedan obsoletos para este proyecto
- Dependencias muertas en `build.gradle.kts` (Retrofit, OkHttp, Moshi, Room,
  Firebase BOM declaradas pero sin uso en código) — engordan el APK; limpiar
- `applicationId` heredado de AI Studio (`com.aistudio.pctec.gmrqzs`) — decidir
  ID propio antes de publicar en Play Store (no se puede cambiar después)

## ADR Dependencies

Ninguna (primer ADR).

## Engine Compatibility

n/a — sin engine; Android nativo minSdk 24, targetSdk 36.

## GDD Requirements Addressed

- `design/gdd/game-concept.md`: mapas temáticos (5 categorías), ≥10 niveles por
  mapa (10+ lecciones por categoría), 3 preguntas por nivel (cumplido en
  GameCurriculum), progresión con desbloqueo, racha diaria, personaje lobo.
