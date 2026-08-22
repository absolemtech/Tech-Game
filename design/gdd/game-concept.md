# Game Concept: TechGame (título provisional)

*Created: 2026-07-07*
*Status: Draft*

> Nota P1 (2026-07-30): este documento es histórico. La fuente vigente del producto
> Android es `PROJECT_STATE.md` + `production/SYSTEMS.md`. La app actual ya incluye
> taller, stock, cofres y compatibilidad de PC, por lo que el anti-pilar "NOT un
> simulador de armado" no debe usarse para bloquear el taller existente.

---

## Elevator Pitch

> Es un juego educativo estilo Duolingo donde en vez de aprender inglés aprendes
> hardware y software de PC — recorres mapas temáticos (CPU, GPU, RAM, PSU...)
> superando niveles de preguntas rápidas hasta dominar cómo funciona una computadora.

---

## Core Identity

| Aspect | Detail |
| ---- | ---- |
| **Genre** | Educativo / Quiz con progresión tipo Duolingo |
| **Platform** | Android (principal); iOS posible a futuro |
| **Target Audience** | Ver Player Profile abajo |
| **Player Count** | Single-player |
| **Session Length** | 5-15 min (sesiones cortas, 1-3 niveles por sesión) |
| **Monetization** | Por definir (gratis primero; ads/premium se decidirá después del MVP) |
| **Estimated Scope** | Small-Medium (3-6 meses para MVP + primeros mapas) |
| **Comparable Titles** | Duolingo, Brilliant, Sololearn, Enki |

---

## Core Fantasy

"Entiendo de verdad qué hay dentro de mi PC." El jugador pasa de ver la
computadora como una caja negra a poder explicar cada componente: qué hace,
cómo se conecta con los demás y por qué importa. La fantasía es la de volverse
"la persona que sabe de computadoras" entre sus amigos/familia, avanzando en un
camino visual que muestra su dominio creciente.

---

## Unique Hook

Es como Duolingo, **y además** el temario es hardware y software de PC — un
dominio donde no existe una app gamificada de referencia. El conocimiento se
refuerza con **preguntas espejo**: el mismo concepto se pregunta desde ambas
direcciones ("¿Qué hace la CPU? → Ejecuta procesos" / "¿Quién ejecuta los
procesos? → La CPU"), consolidando la memoria sin repetir jamás el mismo par
pregunta-respuesta.

---

## Player Experience Analysis (MDA Framework)

### Target Aesthetics (What the player FEELS)

| Aesthetic | Priority | How We Deliver It |
| ---- | ---- | ---- |
| **Challenge** (mastery) | 1 | Niveles con dificultad creciente, rachas, dominio por mapa |
| **Discovery** (understanding) | 2 | Cada mapa revela cómo funciona un componente por dentro |
| **Submission** (low-stress loop) | 3 | Sesiones cortas, sin castigo severo, ritual diario relajado |
| **Sensation** | 4 | UI colorida y satisfactoria, feedback inmediato en cada respuesta |
| **Expression** | N/A | — |
| **Fantasy** | N/A | — |
| **Narrative** | N/A | — |
| **Fellowship** | N/A (post-MVP: leaderboards/amigos) | — |

### Key Dynamics (Emergent player behaviors)

- El jugador vuelve a diario para mantener su racha y progreso en el mapa
- Repite niveles ya superados para lograr puntuación perfecta (dominio)
- Al ver un concepto preguntado "en espejo", conecta ideas en ambas direcciones
- Comparte su progreso ("ya terminé el mapa de GPU")

### Core Mechanics (Systems we build)

1. **Mapas temáticos** — un mapa por tema (CPU, GPU, RAM, PSU, almacenamiento, placa madre, sistemas operativos, software...), desbloqueados en secuencia
2. **Niveles de preguntas** — mínimo 10 niveles por mapa, 3 preguntas por nivel, dificultad creciente dentro del mapa
3. **Banco de preguntas con deduplicación** — un concepto puede reaparecer con formulaciones distintas, pero nunca se repite el par exacto pregunta-respuesta
4. **Progresión y dominio** — desbloqueo secuencial de niveles y mapas, estrellas/puntuación por nivel, racha diaria

---

## Player Motivation Profile

### Primary Psychological Needs Served

| Need | How This Game Satisfies It | Strength |
| ---- | ---- | ---- |
| **Autonomy** | Elige qué mapa/nivel repasar una vez desbloqueado | Supporting |
| **Competence** | Feedback inmediato, niveles superados, mapas dominados, conocimiento real aplicable | Core |
| **Relatedness** | Post-MVP (rankings, compartir progreso) | Minimal |

### Player Type Appeal (Bartle Taxonomy)

- [x] **Achievers** — completar mapas, estrellas perfectas, rachas
- [x] **Explorers** — entender cómo funciona cada componente del PC
- [ ] **Socializers** — post-MVP
- [ ] **Killers/Competitors** — post-MVP (leaderboards)

### Flow State Design

- **Onboarding curve**: el primer mapa (CPU) empieza con conceptos cotidianos; el nivel 1 es completable sin conocimiento previo gracias a opciones bien diseñadas
- **Difficulty scaling**: dentro de cada mapa, los niveles 1-3 son reconocimiento básico, 4-7 relaciones entre conceptos, 8-10 detalles y casos aplicados
- **Feedback clarity**: respuesta correcta/incorrecta instantánea con explicación breve del porqué
- **Recovery from failure**: fallar una pregunta no expulsa del nivel; se puede reintentar el nivel de inmediato

---

## Core Loop

### Moment-to-Moment (30 seconds)
Leer una pregunta sobre hardware/software, elegir la respuesta entre opciones,
recibir feedback inmediato (correcto/incorrecto + explicación de una línea).

### Short-Term (5-15 minutes)
Completar un nivel (3 preguntas), ver el resultado (estrellas/puntuación),
avanzar por el camino del mapa hacia el siguiente nivel.

### Session-Level (30-120 minutes)
Completar 2-5 niveles, quizás terminar un mapa y desbloquear el siguiente tema.
Punto de parada natural: fin de nivel. Razón de volver: racha diaria + siguiente nivel visible pero bloqueado.

### Long-Term Progression
Completar todos los mapas del árbol de conocimiento (CPU → GPU → RAM → PSU →
almacenamiento → placa madre → periféricos → sistemas operativos → software).
Meta aspiracional: dominar todos los mapas con puntuación perfecta.

### Retention Hooks
- **Curiosity**: el siguiente mapa/tema visible pero bloqueado
- **Investment**: racha diaria y estrellas acumuladas
- **Social**: (post-MVP) comparar progreso con amigos
- **Mastery**: repetir niveles para lograr 3 estrellas / puntuación perfecta

---

## Game Pillars

### Pillar 1: Aprender de verdad, no memorizar
Cada pregunta enseña o refuerza un concepto real de hardware/software; las
preguntas espejo consolidan el conocimiento en ambas direcciones.

*Design test*: si una mecánica hace avanzar al jugador sin que entienda el
concepto (adivinar gratis, respuestas obvias por descarte), se rechaza.

### Pillar 2: Sesiones cortas, fricción cero
Abrir la app y estar respondiendo la primera pregunta debe tomar menos de 10 segundos.

*Design test*: entre "quiero jugar" y "estoy jugando" no puede haber más de 2 toques.

### Pillar 3: Contenido sin repetición literal
Los conocimientos pueden reaparecer, pero el par exacto pregunta-respuesta jamás
se repite dentro de la experiencia del jugador.

*Design test*: si el sistema de selección de preguntas puede mostrar dos veces
el mismo par pregunta-respuesta, es un bug bloqueante.

### Anti-Pillars (What This Game Is NOT)

- **NOT un simulador de armado de PC**: no hay drag-and-drop de componentes ni builds virtuales — es aprendizaje por preguntas
- **NOT una enciclopedia**: no hay artículos largos que leer; todo el aprendizaje ocurre en el loop de preguntas + explicaciones de una línea
- **NOT un juego de castigo**: fallar nunca borra progreso ganado; la frustración expulsa a la audiencia casual

---

## Inspiration and References

| Reference | What We Take From It | What We Do Differently | Why It Matters |
| ---- | ---- | ---- | ---- |
| Duolingo | Mapa de progresión por niveles, rachas, sesiones cortas, feedback instantáneo | Temario técnico de PC; preguntas espejo | Valida que el formato retiene usuarios a diario |
| Sololearn | Enseñanza técnica gamificada en móvil | Enfoque en hardware, no solo código | Valida que hay audiencia para aprendizaje técnico móvil |
| Brilliant | Explicaciones breves tras cada respuesta | Formato quiz puro, más casual | Valida el "aprender haciendo" sobre el "leer teoría" |

**Non-game inspirations**: canales de YouTube de tecnología (explicaciones simples de hardware), flashcards/Anki (repetición espaciada como referencia para futuras mejoras).

---

## Target Player Profile

| Attribute | Detail |
| ---- | ---- |
| **Age range** | 14-35 |
| **Gaming experience** | Casual |
| **Time availability** | Sesiones de 5-15 min en transporte, descansos, antes de dormir |
| **Platform preference** | Android (teléfono personal) |
| **Current games they play** | Duolingo, quiz apps, juegos casuales de puzzle |
| **What they're looking for** | Entender de PCs (para comprar, armar, estudiar o trabajar) sin leer manuales |
| **What would turn them away** | Jerga sin explicar, muros de texto, castigos por fallar, ads invasivos |

---

## Technical Considerations

| Consideration | Assessment |
| ---- | ---- |
| **Recommended Engine** | Unity 6.3 LTS — mejor opción para móvil 2D UI-heavy; C#; ecosistema Android maduro (ya configurado vía /setup-engine) |
| **Key Technical Challenges** | Sistema de selección de preguntas sin repetición; autoría de banco de preguntas escalable (formato de datos); persistencia de progreso |
| **Art Style** | 2D plano/colorido (flat design tipo Duolingo), iconografía de componentes de PC |
| **Art Pipeline Complexity** | Low-Medium (UI + iconos; sin animación compleja en MVP) |
| **Audio Needs** | Minimal (SFX de acierto/error, música ambiental opcional) |
| **Networking** | None en MVP (todo local); post-MVP posible sync en la nube |
| **Content Volume** | MVP: 3 mapas × 10 niveles × 3 preguntas = 90+ pares únicos pregunta-respuesta. Visión completa: 8-10 mapas (~300+ pares) |
| **Procedural Systems** | Ninguno — contenido curado a mano; la selección de preguntas es determinista con reglas de deduplicación |

---

## Risks and Open Questions

### Design Risks
- Las preguntas de opción múltiple pueden volverse monótonas — mitigar variando formatos (verdadero/falso, emparejar, completar) manteniendo la regla de no-repetición
- Dificultad de calibrar preguntas para audiencia sin conocimiento previo sin aburrir a quien ya sabe

### Technical Risks
- Bajo riesgo técnico general — el reto está en el modelo de datos del banco de preguntas (conceptos vs. formulaciones) para hacer cumplir la regla de no-repetición de forma verificable

### Market Risks
- Nicho más pequeño que idiomas; el descubrimiento en Play Store dependerá de ASO y contenido de calidad

### Scope Risks
- La autoría de contenido (90+ pares únicos y correctos para MVP) es el mayor consumo de tiempo — cada pregunta requiere verificación técnica
- Tentación de agregar modos sociales/competitivos antes de validar el loop base

### Open Questions
- ¿Formato de preguntas del MVP: solo opción múltiple, o incluir verdadero/falso y emparejar desde el inicio? → decidir en /design-system
- ¿Orden pedagógico de los mapas? (propuesta inicial: CPU → RAM → Almacenamiento → GPU → PSU → Placa madre → Periféricos → SO → Software) → validar en diseño de contenido
- ¿Sistema de vidas tipo Duolingo o intentos ilimitados? → prototipo/playtest

---

## MVP Definition

**Core hypothesis**: "Un jugador casual completa al menos un mapa entero (10
niveles) y vuelve al día siguiente por decisión propia."

**Required for MVP**:
1. 1 mapa completo (CPU) con 10 niveles × 3 preguntas, banco de pares únicos
2. Loop de nivel: pregunta → respuesta → feedback con explicación → resultado del nivel
3. Progresión persistente: desbloqueo secuencial de niveles, estrellas, racha diaria

**Explicitly NOT in MVP** (defer to later):
- Monetización (ads/premium)
- Social/leaderboards/cuentas en la nube
- Repetición espaciada inteligente (algoritmo tipo Anki)
- Localización a otros idiomas (el contenido nace en español)

### Scope Tiers (if budget/time shrinks)

| Tier | Content | Features | Timeline |
| ---- | ---- | ---- | ---- |
| **MVP** | 1 mapa (CPU), 30 preguntas | Loop de quiz + progresión local | 4-6 semanas |
| **Vertical Slice** | 3 mapas (CPU, RAM, GPU) | + rachas, estrellas, pulido de UI | 8-10 semanas |
| **Alpha** | 6 mapas | + variedad de formatos de pregunta, sonido | 14-18 semanas |
| **Full Vision** | 8-10 mapas | + repaso inteligente, social, monetización | 6+ meses |

---

## Next Steps

- [ ] Get concept approval from creative-director
- [x] Fill in CLAUDE.md technology stack based on engine choice (`/setup-engine` — Unity 6.3 LTS configurado)
- [ ] Create game pillars document (`/design-review` to validate)
- [ ] **Prototype core idea** (`/prototype quiz-loop`) — validar el loop de preguntas antes de escribir GDDs
- [ ] If prototype PROCEEDS: Decompose concept into systems (`/map-systems`)
- [ ] Design each system (`/design-system [system-name]`) — sistemas candidatos: question-bank, level-progression, map-progression, streak-scoring
- [ ] Build vertical slice in Pre-Production (`/vertical-slice`)
- [ ] Validate core loop with playtest (`/playtest-report`)
- [ ] Plan first milestone (`/sprint-plan new`)
