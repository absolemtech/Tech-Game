# Security Policy — Aprende Computación

Repositorio privado, un solo mantenedor. Este documento describe la postura de
seguridad real de la app, no un proceso de disclosure público.

## Superficie actual

Tech Game / Aprende Computación es una app Android educativa, solo local:

- `applicationId`: `com.enzog.aprendecomputacion`
- Progreso solo local: SharedPreferences JSON (`pc_builder_game_prefs/player_state`)
- Sin backend, cuentas, analítica, ads, billing, WebView, ni permisos de red declarados
- Firma de release solo vía variables de entorno externas:
  `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
- Backup de Android desactivado para la app (evita copiar a la nube progreso local editable)

## Reglas

- Nunca commitear keystores de upload, contraseñas, secretos `.env`, ni archivos de
  firma de release.
- No reactivar Firebase, Retrofit, OkHttp, Room, ubicación, cámara, billing, ads, ni
  analítica sin documentar antes el flujo de datos y el impacto en privacidad.
- Tratar el progreso local como editable por el usuario — no atarle valor de dinero
  real a oro, stock ni recompensas sin rediseño de backend/integridad.
- Mantener R8/minificación activo en builds de release.

## Versiones soportadas

Solo el estado actual del código en este repo. No hay ramas de soporte ni releases
públicos.

## Reportar un problema

Repo privado — reportar directamente al titular del proyecto, no hay proceso público
de disclosure.
