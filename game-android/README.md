# Aprende Computación — proyecto Android

Ver documentación completa del producto en la raíz del repo: [../README.md](../README.md),
[../PROJECT_STATE.md](../PROJECT_STATE.md), [../RELEASE.md](../RELEASE.md).

## Identidad

- Application ID: `com.enzog.aprendecomputacion`
- Namespace: `com.example`
- `versionName = "1.7"`, `versionCode = 6` — sin cambios hasta cortar el RC v1.8
- `minSdk = 24`, `targetSdk = 36`

## Requisitos

- JDK 21
- Android SDK 36.1 (build-tools/platform)
- Gradle 9.6.1 — vía el wrapper (`./gradlew`), pinneado en `gradle/wrapper/gradle-wrapper.properties`

No hace falta Android Studio para buildear/testear — todo corre por línea de comandos.
Sin plugin Foojay: el proyecto no descarga JDKs por red, usa el `JAVA_HOME` que le pases.

## Build

Desde este directorio (`game-android/`), con el wrapper:

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
$env:ANDROID_HOME = 'C:\path\to\android-sdk'
.\gradlew.bat testDebugUnitTest --console=plain
.\gradlew.bat lintDebug --console=plain
.\gradlew.bat assembleDebug --console=plain
```

Una vez que el wrapper ya descargó/cacheó Gradle 9.6.1 una vez, los mismos comandos
corren `--offline` sin red.

El debug build usa `debug.keystore` (incluido, NUNCA es la firma de release — ver
`../SECURITY.md`). Los builds de release (`assembleRelease`/`bundleRelease`) exigen
`KEYSTORE_PATH`/`STORE_PASSWORD`/`KEY_ALIAS`/`KEY_PASSWORD` como variables de entorno
externas — ver `../RELEASE.md` para el proceso completo.

## Tests

JUnit 4 + Robolectric + Roborazzi (screenshot). Ver `app/src/test/`.
