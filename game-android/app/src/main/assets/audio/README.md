# Audio assets — Aprende Computación (P2 v1.6)

`SoundManager` busca estos archivos en `assets/audio/` en tiempo de ejecución (NO
`res/raw`). Si un archivo falta, el evento correspondiente queda silencioso —
no crashea la app. Colocá acá los .ogg reales y listo, sin tocar código.

## Requeridos

| Archivo | Uso | Especificación |
|---|---|---|
| `music_loop.ogg` | Música de fondo, loop continuo | 90–120s, electrónica techno chill, instrumental, sin voces, licencia demostrable para distribución comercial |
| `sfx_click.ogg` | Click / tecla / navegación | Corto (<300ms), discreto |
| `sfx_correct.ogg` | Acierto / instalación correcta | Corto, confirmación positiva |
| `sfx_error.ogg` | Error / respuesta incorrecta | Corto, tono de rechazo (no agresivo) |
| `sfx_chest.ogg` | Apertura de cofre | Ligeramente más largo, "reveal" |
| `sfx_levelup.ogg` | Subida de nivel | Destacado, celebratorio |

## Licencia

Registrar procedencia y licencia de CADA archivo en `LEGAL.md` antes de publicar.
No incorporar música o muestras sin licencia demostrable para uso comercial.
