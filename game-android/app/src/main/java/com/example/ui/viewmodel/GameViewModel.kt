package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import com.example.ui.sound.SoundManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

// === Concept Matcher State Structures ===
data class MatchCard(
    val id: String,
    val text: String,
    val isLeft: Boolean,
    val matchId: String,
    val isMatched: Boolean = false,
    val isSelected: Boolean = false
)

// TriageSupportTicket vive en data/TriageCatalog.kt (Etapa P2 — catálogo de dominio).

/** Resultado de un intento de entrega de encargo, para el diálogo de resultado (P3). */
data class WorkshopDeliveryResult(
    val contract: WorkshopContract,
    val evaluation: WorkshopEvaluation,
    val awardedNow: Boolean,   // true SOLO si esta entrega pagó (primera vez)
    val isNewRecord: Boolean,
    val milestoneAwards: List<MilestoneAward>
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val stateManager = GameStateManager(application.applicationContext)
    private val soundManager = SoundManager.getInstance(application.applicationContext)
    
    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    // === Lesson Navigation States ===
    private val _activeLesson = MutableStateFlow<LessonModule?>(null)
    val activeLesson: StateFlow<LessonModule?> = _activeLesson.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedOption = MutableStateFlow<Int?>(null)
    val selectedOption: StateFlow<Int?> = _selectedOption.asStateFlow()

    private val _isAnswerChecked = MutableStateFlow(false)
    val isAnswerChecked: StateFlow<Boolean> = _isAnswerChecked.asStateFlow()

    private val _isAnswerCorrect = MutableStateFlow<Boolean?>(null)
    val isAnswerCorrect: StateFlow<Boolean?> = _isAnswerCorrect.asStateFlow()
    
    private val _activeLessonScore = MutableStateFlow(0)

    // === Session Quiz States (shuffled options + adaptive challenge) ===
    // Questions with options re-shuffled on every lesson entry, so the correct
    // answer position varies each run (data files may keep any fixed order).
    private val _sessionQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val sessionQuestions: StateFlow<List<QuizQuestion>> = _sessionQuestions.asStateFlow()

    // Combo of consecutive correct answers (resets on error/timeout)
    private val _comboCount = MutableStateFlow(0)
    val comboCount: StateFlow<Int> = _comboCount.asStateFlow()

    // "Desafío de Abso": last CHALLENGE_QUESTIONS of a lesson become timed
    // when the player answered >= 50% of the base questions correctly.
    private val _isChallengePhase = MutableStateFlow(false)
    val isChallengePhase: StateFlow<Boolean> = _isChallengePhase.asStateFlow()

    private val _questionTimeLeft = MutableStateFlow<Int?>(null)
    val questionTimeLeft: StateFlow<Int?> = _questionTimeLeft.asStateFlow()

    // True cuando la pregunta actual se cerró por timeout: la UI NO debe
    // revelar la opción correcta (se aprende en el resumen final).
    private val _wasTimeout = MutableStateFlow(false)
    val wasTimeout: StateFlow<Boolean> = _wasTimeout.asStateFlow()

    // Resumen final del nivel (null = no hay resumen visible)
    private val _lessonSummary = MutableStateFlow<LessonSummary?>(null)
    val lessonSummary: StateFlow<LessonSummary?> = _lessonSummary.asStateFlow()

    private var questionTimerJob: Job? = null
    private var bonusGold = 0
    private var bonusXp = 0
    private val sessionResults = mutableListOf<QuestionResult>()
    private var lessonStartMs = 0L

    companion object {
        const val CHALLENGE_QUESTIONS = 2      // last N questions form the challenge tier
        const val CHALLENGE_SECONDS = 15       // countdown per challenge question
        const val CHALLENGE_GOLD_BONUS = 10    // per challenge question beaten in time
        const val CHALLENGE_XP_BONUS = 15
        const val COMBO_THRESHOLD = 3          // combo size that starts paying bonus gold
        const val COMBO_GOLD_BONUS = 5         // per correct answer while on combo
        // Matcher: recompensa moderada (no debe romper la economía)
        const val MATCHER_BASE_GOLD = 15
        const val MATCHER_BASE_XP = 20
        const val MATCHER_MAX_TIME_BONUS = 8   // tope del bonus por velocidad
    }

    // === Chest Gacha States ===
    private val _recentGachaItem = MutableStateFlow<HardwareItem?>(null)
    val recentGachaItem: StateFlow<HardwareItem?> = _recentGachaItem.asStateFlow()

    private val _showChestAnim = MutableStateFlow(false)
    val showChestAnim: StateFlow<Boolean> = _showChestAnim.asStateFlow()

    // === Venta de duplicados (P4) ===
    private val _sellResult = MutableStateFlow<SellDuplicatesOutcome.Sold?>(null)
    val sellResult: StateFlow<SellDuplicatesOutcome.Sold?> = _sellResult.asStateFlow()

    // === Taller con Propósito — Encargos de Abso (P3) ===
    private val _workshopDeliveryResult = MutableStateFlow<WorkshopDeliveryResult?>(null)
    val workshopDeliveryResult: StateFlow<WorkshopDeliveryResult?> = _workshopDeliveryResult.asStateFlow()

    private val _isDeliveringContract = MutableStateFlow(false)
    val isDeliveringContract: StateFlow<Boolean> = _isDeliveringContract.asStateFlow()

    // === Matcher Mini-game Active States ===
    val leftCards = mutableStateListOf<MatchCard>()
    val rightCards = mutableStateListOf<MatchCard>()
    
    private val _selectedLeftCard = MutableStateFlow<MatchCard?>(null)
    val selectedLeftCard: StateFlow<MatchCard?> = _selectedLeftCard.asStateFlow()

    private val _selectedRightCard = MutableStateFlow<MatchCard?>(null)
    val selectedRightCard: StateFlow<MatchCard?> = _selectedRightCard.asStateFlow()

    private val _matcherCompleted = MutableStateFlow(false)
    val matcherCompleted: StateFlow<Boolean> = _matcherCompleted.asStateFlow()

    // Ronda actual (escala dificultad), tiempo restante y si se agotó el tiempo.
    private val _matcherRound = MutableStateFlow(0)
    val matcherRound: StateFlow<Int> = _matcherRound.asStateFlow()

    private val _matcherTimeLeft = MutableStateFlow(0)
    val matcherTimeLeft: StateFlow<Int> = _matcherTimeLeft.asStateFlow()

    private val _matcherTimedOut = MutableStateFlow(false)
    val matcherTimedOut: StateFlow<Boolean> = _matcherTimedOut.asStateFlow()

    private var matcherTimerJob: Job? = null
    // Anti-repetición dentro de la sesión: ids usados en rondas recientes.
    private val matcherRecentIds = ArrayDeque<String>()
    private val MATCHER_RECENT_MEMORY = 8

    // === Triage Mini-game Active States ===
    private val _currentTriageIndex = MutableStateFlow(0)
    val currentTriageIndex: StateFlow<Int> = _currentTriageIndex.asStateFlow()

    // Turno activo de TriageCatalog.TICKETS_PER_TURN casos (P2). Se arma en
    // startTriageGame() priorizando pendientes; nunca se duplica un id dentro del turno.
    private val _currentTriageTurn = MutableStateFlow<List<TriageSupportTicket>>(emptyList())
    val currentTriageTurn: StateFlow<List<TriageSupportTicket>> = _currentTriageTurn.asStateFlow()

    private val _selectedTriageOption = MutableStateFlow<Int?>(null)
    val selectedTriageOption: StateFlow<Int?> = _selectedTriageOption.asStateFlow()

    private val _isTriageChecked = MutableStateFlow(false)
    val isTriageChecked: StateFlow<Boolean> = _isTriageChecked.asStateFlow()

    private val _isTriageCorrect = MutableStateFlow<Boolean?>(null)
    val isTriageCorrect: StateFlow<Boolean?> = _isTriageCorrect.asStateFlow()

    // Cierre explícito de la secuencia de diagnóstico: true cuando el ÚLTIMO caso
    // fue resuelto con éxito. La secuencia jamás vuelve sola al primer caso.
    private val _isTriageSequenceCompleted = MutableStateFlow(false)
    val isTriageSequenceCompleted: StateFlow<Boolean> = _isTriageSequenceCompleted.asStateFlow()

    // === Workbench Active Build Selection ===
    private val _activeCategorySelection = MutableStateFlow<ComponentType?>(null)
    val activeCategorySelection: StateFlow<ComponentType?> = _activeCategorySelection.asStateFlow()

    // === Mentor Wolf Chat Trigger ===
    private val _mentorAdvice = MutableStateFlow("¡Hola ensamblador! Soy tu mentor Abso, el lobo tecnológico. ¿Listo para forjar tu primera PC virtual?")
    val mentorAdvice: StateFlow<String> = _mentorAdvice.asStateFlow()

    // Aviso no bloqueante de integridad de guardado (P4.2.2). null = nada que
    // avisar. Solo se llena para RecoveredFromBackup/ResetAfterCorruption —
    // Fresh y Loaded son silenciosos, no son un problema para el jugador.
    private val _saveIntegrityNotice = MutableStateFlow<String?>(null)
    val saveIntegrityNotice: StateFlow<String?> = _saveIntegrityNotice.asStateFlow()

    fun dismissSaveIntegrityNotice() {
        _saveIntegrityNotice.value = null
    }

    init {
        // Load initial state (con fallback a backup si el primario está corrupto)
        // y correr el cálculo de racha diaria.
        val loadResult = stateManager.loadPlayerState()
        val loaded = loadResult.state
        _playerState.value = loaded
        _saveIntegrityNotice.value = when (loadResult) {
            is PlayerStateLoadResult.RecoveredFromBackup ->
                "🐺 Tu guardado principal estaba dañado — recuperamos tu progreso desde la última copia válida."
            is PlayerStateLoadResult.ResetAfterCorruption ->
                "⚠️ No pudimos recuperar tu guardado (principal y copia de seguridad dañados) — arrancamos con progreso limpio."
            else -> null
        }

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())
        _playerState.value = when (loadResult) {
            // Justo después de restaurar el backup como primario (o de resetear
            // tras corrupción total), este primer init NO debe disparar otro
            // save: stateManager.updateStreak() promovería ese primario recién
            // escrito a backup, rotando/pisando la copia que el jugador podría
            // necesitar todavía. `computeStreakState` aplica la MISMA regla de
            // calendario (P4.2.3) pero en memoria, sin persistir — el cambio
            // queda arrastrado al próximo save real que dispare cualquier
            // acción de juego normal.
            is PlayerStateLoadResult.RecoveredFromBackup, is PlayerStateLoadResult.ResetAfterCorruption ->
                stateManager.computeStreakState(loaded, todayStr)
            else -> stateManager.updateStreak(loaded, todayStr)
        }
    }

    // === Progress Reset ===
    fun resetProgress() {
        val reseted = stateManager.resetProgress(_playerState.value)
        _playerState.value = reseted
        _mentorAdvice.value = "Regresamos al taller desde cero. ¡Volvamos a construir el imperio tech, técnico!"
    }

    fun playButtonClick() {
        soundManager.playClick()
    }

    // === Lesson Flow Controllers ===
    fun startLesson(lesson: LessonModule) {
        questionTimerJob?.cancel() // evita fugas: un timer viejo jamás debe tocar la nueva sesión
        _activeLesson.value = lesson
        // Shuffle option order per question so the correct answer lands on a
        // random position on EVERY entry to the level.
        _sessionQuestions.value = lesson.questions.map { q ->
            val indexed = q.options.withIndex().shuffled()
            q.copy(
                options = indexed.map { it.value },
                correctIndex = indexed.indexOfFirst { it.index == q.correctIndex }
            )
        }
        _currentQuestionIndex.value = 0
        _activeLessonScore.value = 0
        _selectedOption.value = null
        _isAnswerChecked.value = false
        _isAnswerCorrect.value = null
        _comboCount.value = 0
        _isChallengePhase.value = false
        _questionTimeLeft.value = null
        _wasTimeout.value = false
        _lessonSummary.value = null
        bonusGold = 0
        bonusXp = 0
        sessionResults.clear()
        lessonStartMs = android.os.SystemClock.elapsedRealtime()
        _mentorAdvice.value = "Esta lección se enfoca en ${lesson.title}. Analiza detenidamente cada pregunta."
    }

    private fun baseQuestionCount(total: Int): Int =
        if (total > CHALLENGE_QUESTIONS) total - CHALLENGE_QUESTIONS else total

    fun selectQuizOption(index: Int) {
        if (!_isAnswerChecked.value) {
            soundManager.playClick()
            _selectedOption.value = index
        }
    }

    private fun startQuestionTimer() {
        questionTimerJob?.cancel()
        _questionTimeLeft.value = CHALLENGE_SECONDS
        questionTimerJob = viewModelScope.launch {
            while ((_questionTimeLeft.value ?: 0) > 0 && !_isAnswerChecked.value) {
                delay(1000)
                if (!_isAnswerChecked.value) {
                    _questionTimeLeft.value = (_questionTimeLeft.value ?: 1) - 1
                }
            }
            if (!_isAnswerChecked.value && (_questionTimeLeft.value ?: 0) <= 0) {
                // Timeout = incorrecta automática. NO se revela la respuesta aquí:
                // la correcta y su explicación aparecen en el resumen final del nivel.
                _isAnswerChecked.value = true
                _isAnswerCorrect.value = false
                _wasTimeout.value = true
                _comboCount.value = 0
                soundManager.playError()
                _sessionQuestions.value.getOrNull(_currentQuestionIndex.value)?.let { q ->
                    sessionResults.add(QuestionResult(q, selectedIndex = null, isCorrect = false, timedOut = true))
                }
                _mentorAdvice.value = "⏰ ¡Tiempo agotado! Esa cuenta como incorrecta. La respuesta correcta te espera en el resumen final."
            }
        }
    }

    fun checkQuizAnswer() {
        val questions = _sessionQuestions.value
        val index = _selectedOption.value ?: return
        val currentQuestion = questions.getOrNull(_currentQuestionIndex.value) ?: return
        if (_isAnswerChecked.value) return

        questionTimerJob?.cancel()
        _isAnswerChecked.value = true
        _wasTimeout.value = false
        val correct = index == currentQuestion.correctIndex
        _isAnswerCorrect.value = correct
        sessionResults.add(QuestionResult(currentQuestion, selectedIndex = index, isCorrect = correct, timedOut = false))

        if (correct) {
            _activeLessonScore.value++
            _comboCount.value++
            soundManager.playMatchSuccess()

            var prefix = "¡Correcto! "
            // Challenge answered within time -> bonus rewards
            if (_isChallengePhase.value && (_questionTimeLeft.value ?: 0) > 0) {
                bonusGold += CHALLENGE_GOLD_BONUS
                bonusXp += CHALLENGE_XP_BONUS
                prefix = "⚡ ¡Desafío superado! +$CHALLENGE_GOLD_BONUS oro extra. "
            }
            // Combo bonus
            if (_comboCount.value >= COMBO_THRESHOLD) {
                bonusGold += COMBO_GOLD_BONUS
                prefix = "🔥 ¡COMBO x${_comboCount.value}! +$COMBO_GOLD_BONUS oro. " + prefix
            }
            _mentorAdvice.value = prefix + currentQuestion.explanation
        } else {
            _comboCount.value = 0
            soundManager.playError()
            _mentorAdvice.value = "¡Buen intento! Pero no. Recuerda: " + currentQuestion.explanation
        }
    }

    fun nextQuizQuestion() {
        val lesson = _activeLesson.value ?: return
        val questions = _sessionQuestions.value
        val currentIndex = _currentQuestionIndex.value
        val baseCount = baseQuestionCount(questions.size)

        if (currentIndex + 1 < questions.size) {
            val nextIndex = currentIndex + 1
            _currentQuestionIndex.value = nextIndex
            _selectedOption.value = null
            _isAnswerChecked.value = false
            _isAnswerCorrect.value = null

            // Entering the challenge tier: adaptive difficulty kicks in when the
            // player got >= 50% of the base questions right.
            if (nextIndex == baseCount && questions.size > baseCount) {
                val qualified = _activeLessonScore.value * 2 >= baseCount
                _isChallengePhase.value = true
                if (qualified) {
                    _mentorAdvice.value = "⚡ ¡DESAFÍO DE ABSO! Vas muy bien, así que subimos la apuesta: responde antes de que acabe el tiempo y gana oro extra."
                    startQuestionTimer()
                } else {
                    _questionTimeLeft.value = null
                    _mentorAdvice.value = "Últimas preguntas del nivel. Respira, piensa y termina fuerte. ¡Tú puedes!"
                }
            } else if (_isChallengePhase.value && _questionTimeLeft.value != null) {
                startQuestionTimer()
            } else {
                _mentorAdvice.value = "Siguiente pregunta. ¡Tú puedes!"
            }
        } else {
            finishLesson(lesson, questions)
        }
    }

    /**
     * Cierre de nivel: calcula estrellas (StarScoring), paga recompensas escaladas
     * (RewardRules), resuelve el drop de componente y publica el LessonSummary.
     */
    private fun finishLesson(lesson: LessonModule, questions: List<QuizQuestion>) {
        questionTimerJob?.cancel()
        val score = _activeLessonScore.value
        val timeouts = sessionResults.count { it.timedOut }
        val totalTimeSec = ((android.os.SystemClock.elapsedRealtime() - lessonStartMs) / 1000L).toInt()
        val starResult = StarScoring.calculate(score, questions.size, timeouts, totalTimeSec)
        val passed = starResult.stars >= 1
        val failedQuestions = sessionResults.filter { !it.isCorrect }

        val state = _playerState.value
        val oldLevel = state.level
        val previousBest = state.lessonStars[lesson.id] ?: 0

        var gold = 0
        var xp = 0
        var dailyBonus = false
        var moduleReward: HardwareItem? = null
        var moduleRewardName: String? = null
        var milestoneAwards: List<MilestoneAward> = emptyList()
        // Oro REALMENTE acreditado (lección + módulo + hitos), calculado como delta
        // del PlayerState tras aplicar TODO — nunca antes de los hitos (bug v1.4).
        var totalGoldEarned = 0

        if (passed) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = sdf.format(Date())

            // Economía de NIVEL: solo oro/XP/estrellas. NO se entrega hardware por
            // completar un nivel normal (el hardware llega por módulos y hitos).
            val firstTime = !state.completedLessonIds.contains(lesson.id)
            val baseGold = if (firstTime) lesson.goldReward else lesson.goldReward / RewardRules.REPLAY_FRACTION
            val baseXp = if (firstTime) lesson.xpReward else lesson.xpReward / RewardRules.REPLAY_FRACTION
            gold = (baseGold * RewardRules.goldMultiplier(starResult.stars)).toInt()
            xp = baseXp
            dailyBonus = state.lastDailyBonusDate != todayStr
            if (dailyBonus) gold *= 2
            gold += bonusGold
            xp += bonusXp

            // Reducción de economía P4: SIEMPRE el último paso, sobre el total ya
            // sumado (estrellas + bonus diario + combos + desafío). Floor (toInt).
            gold = (gold * RewardRules.LESSON_GOLD_MULTIPLIER).toInt()
            xp = (xp * RewardRules.LESSON_XP_MULTIPLIER).toInt()

            var updated = stateManager.applyLessonRewards(state, lesson.id, gold, xp, todayStr, starResult.stars)

            // PREMIO DE MÓDULO: si esta lección completó el módulo entero y aún no
            // se reclamó, entrega la mejor pieza temática desbloqueable (idempotente).
            if (ProgressionEngine.isModuleFullyCompleted(updated, lesson.moduleNumber) &&
                !updated.claimedModuleRewards.contains(lesson.moduleNumber)
            ) {
                moduleReward = ProgressionEngine.moduleReward(updated, lesson.moduleNumber)
                moduleRewardName = "Módulo ${lesson.moduleNumber}"
                updated = stateManager.grantModuleReward(updated, lesson.moduleNumber, moduleReward?.id)
            }

            // HITOS: entrega todos los hitos recién alcanzados (idempotente vía claimedMilestones).
            val (withMilestones, awards) = evaluateAndGrantMilestones(updated)
            updated = withMilestones
            milestoneAwards = awards

            totalGoldEarned = updated.gold - state.gold
            _playerState.value = updated
            if (updated.level > oldLevel) soundManager.playLevelUp() else soundManager.playMatchSuccess()
            _mentorAdvice.value = when {
                moduleReward != null -> "🐺 ¡Módulo completado! Reclamaste una pieza especial. Míralo en el resumen."
                starResult.stars == 3 -> "🐺 ¡Impecable! Nivel dominado con 3 estrellas. Sigue así."
                else -> "¡Nivel superado! Mira el resumen para ver qué puedes mejorar."
            }
        } else {
            _playerState.value = stateManager.applyFailConsolation(state, RewardRules.FAIL_CONSOLATION_XP)
            xp = RewardRules.FAIL_CONSOLATION_XP
            soundManager.playError()
            _mentorAdvice.value = "No pasó nada grave: el resumen te muestra exactamente qué repasar. ¡Reintenta!"
        }

        _lessonSummary.value = LessonSummary(
            lessonId = lesson.id,
            lessonTitle = lesson.title,
            passed = passed,
            stars = starResult.stars,
            isNewBestStars = passed && starResult.stars > previousBest,
            correctCount = score,
            totalQuestions = questions.size,
            timeoutCount = timeouts,
            totalTimeSec = totalTimeSec,
            goldEarned = totalGoldEarned,
            xpEarned = xp,
            lessonNetGold = gold,
            lessonNetXp = xp,
            bonusGold = bonusGold,
            dailyBonusApplied = dailyBonus,
            moduleReward = moduleReward,
            moduleRewardName = moduleRewardName,
            milestonesUnlocked = milestoneAwards,
            starReasons = starResult.reasons,
            nextStarHint = starResult.nextStarHint,
            failedQuestions = failedQuestions
        )
        _activeLesson.value = null
        _isChallengePhase.value = false
        _questionTimeLeft.value = null
        _wasTimeout.value = false
    }

    /**
     * Evalúa y concede TODOS los hitos recién alcanzados para `state`, en un único
     * save atómico (grantMilestones ya es idempotente vía claimedMilestones — no
     * duplica si se llama más de una vez con el mismo estado ya reclamado).
     *
     * Fuente única de evaluación de hitos (P2): se llama tras CUALQUIER evento que
     * pueda cruzar un umbral — completar lección/módulo (finishLesson), resolver
     * un diagnóstico (nextTriageCase), ganar una ronda de Unir Conceptos, o
     * encender la primera PC válida (runVirtualPcBoot). La UI (MilestonesScreen)
     * NUNCA debe recalcular esta lógica: consulta ProgressionEngine directamente.
     */
    private fun evaluateAndGrantMilestones(state: PlayerState): Pair<PlayerState, List<MilestoneAward>> {
        val newly = ProgressionEngine.newlyCompletedMilestones(state)
        if (newly.isEmpty()) return state to emptyList()
        val awards = newly.map { MilestoneAward(it, it.reward.componentId?.let { id -> HardwareCatalog.getItem(id) }) }
        val updated = stateManager.grantMilestones(state, awards)
        return updated to awards
    }

    fun dismissLessonSummary() {
        soundManager.playClick()
        _lessonSummary.value = null
    }

    fun retryLessonFromSummary() {
        val lessonId = _lessonSummary.value?.lessonId ?: return
        val lesson = GameCurriculum.modules.firstOrNull { it.id == lessonId } ?: return
        _lessonSummary.value = null
        startLesson(lesson)
    }

    fun quitLesson() {
        questionTimerJob?.cancel()
        _activeLesson.value = null
        _isChallengePhase.value = false
        _questionTimeLeft.value = null
        _wasTimeout.value = false
        sessionResults.clear()
        _mentorAdvice.value = "Volviste al menú principal. No te detengas, mantén tu racha diaria encendida."
    }

    // === Concept Matcher Mini-game Controllers ===
    // Contenido y selección viven en MatcherContent (fuente de verdad única).

    /** Empieza el juego desde la ronda 0 (reinicia la escalada de dificultad). */
    fun startMatcherFresh() {
        _matcherRound.value = 0
        matcherRecentIds.clear()
        setupMatcherGame()
    }

    /** Prepara la ronda actual: elige pares (anti-repeat), baraja y arranca timer. */
    fun setupMatcherGame() {
        matcherTimerJob?.cancel()
        leftCards.clear()
        rightCards.clear()
        _matcherCompleted.value = false
        _matcherTimedOut.value = false
        _selectedLeftCard.value = null
        _selectedRightCard.value = null

        val round = _matcherRound.value
        val selections = MatcherContent.pickRound(round, matcherRecentIds.toSet())

        // Registrar ids usados para anti-repetición (ventana deslizante).
        selections.forEach { pair ->
            matcherRecentIds.addLast(pair.id)
            while (matcherRecentIds.size > MATCHER_RECENT_MEMORY) matcherRecentIds.removeFirst()
        }

        val newLeft = selections.mapIndexed { idx, pair ->
            MatchCard(id = "L_$idx", text = pair.concept, isLeft = true, matchId = "M_$idx")
        }.shuffled()
        val newRight = selections.mapIndexed { idx, pair ->
            MatchCard(id = "R_$idx", text = pair.definition, isLeft = false, matchId = "M_$idx")
        }.shuffled()

        leftCards.addAll(newLeft)
        rightCards.addAll(newRight)

        val diffLabel = when {
            round <= 0 -> "Nivel básico"
            round == 1 -> "Nivel intermedio"
            round == 2 -> "Nivel avanzado"
            else -> "Nivel experto"
        }
        _mentorAdvice.value = "$diffLabel · Ronda ${round + 1}. Une cada concepto con su descripción antes de que acabe el tiempo."
        startMatcherTimer(MatcherContent.secondsForRound(round))
    }

    private fun startMatcherTimer(seconds: Int) {
        matcherTimerJob?.cancel()
        _matcherTimeLeft.value = seconds
        matcherTimerJob = viewModelScope.launch {
            while (_matcherTimeLeft.value > 0 && !_matcherCompleted.value) {
                delay(1000)
                if (!_matcherCompleted.value) _matcherTimeLeft.value -= 1
            }
            if (_matcherTimeLeft.value <= 0 && !_matcherCompleted.value) {
                // Timeout: la ronda termina sin premio; la dificultad no sube.
                _matcherTimedOut.value = true
                soundManager.playError()
                _mentorAdvice.value = "⏰ ¡Se acabó el tiempo! No pasa nada: repasa las descripciones y reintenta la ronda."
            }
        }
    }

    /** Sale del minijuego: cancela el timer para no dejar corutinas vivas. */
    fun stopMatcher() {
        matcherTimerJob?.cancel()
    }

    fun selectMatcherCard(card: MatchCard) {
        if (card.isMatched) return
        if (_matcherTimedOut.value || _matcherCompleted.value) return // ronda cerrada

        if (card.isLeft) {
            // Select left
            leftCards.replaceAll { it.copy(isSelected = (it.id == card.id)) }
            _selectedLeftCard.value = leftCards.find { it.id == card.id }
        } else {
            // Select right
            rightCards.replaceAll { it.copy(isSelected = (it.id == card.id)) }
            _selectedRightCard.value = rightCards.find { it.id == card.id }
        }

        // Check Match
        val leftSel = _selectedLeftCard.value
        val rightSel = _selectedRightCard.value

        if (leftSel != null && rightSel != null) {
            if (leftSel.matchId == rightSel.matchId) {
                // MATCH SUCCESS
                leftCards.replaceAll { if (it.id == leftSel.id) it.copy(isMatched = true, isSelected = false) else it }
                rightCards.replaceAll { if (it.id == rightSel.id) it.copy(isMatched = true, isSelected = false) else it }
                _selectedLeftCard.value = null
                _selectedRightCard.value = null
                
                _mentorAdvice.value = "¡Excelente match! Ese concepto está perfectamente unificado."
                
                // Let's check game completion
                if (leftCards.all { it.isMatched }) {
                    _matcherCompleted.value = true
                    matcherTimerJob?.cancel()
                    // Recompensa MODERADA vía economía existente (no lógica paralela).
                    // Bonus pequeño por tiempo restante para premiar el ritmo, con tope.
                    val oldLevel = _playerState.value.level
                    val timeBonus = (_matcherTimeLeft.value / 5).coerceAtMost(MATCHER_MAX_TIME_BONUS)
                    val gold = MATCHER_BASE_GOLD + timeBonus
                    val xp = MATCHER_BASE_XP
                    var updated = stateManager.addXpAndGold(_playerState.value, addedXp = xp, addedGold = gold)
                    val (withMilestones, awards) = evaluateAndGrantMilestones(updated)
                    updated = withMilestones
                    _playerState.value = updated

                    if (updated.level > oldLevel) soundManager.playLevelUp() else soundManager.playOpenChest()

                    // Escalada de dificultad: la próxima ronda sube (tope en 3).
                    _matcherRound.value = (_matcherRound.value + 1).coerceAtMost(3)
                    val levelUpAnnouncement = if (updated.level > oldLevel) " ¡Subiste al Nivel ${updated.level}!" else ""
                    val milestoneNote = if (awards.isNotEmpty()) " 🏆 ¡Hito desbloqueado: ${awards.first().milestone.title}!" else ""
                    _mentorAdvice.value = "¡Ronda completada! +$xp XP y +$gold oro. La próxima sube de dificultad.$levelUpAnnouncement$milestoneNote"
                } else {
                    soundManager.playMatchSuccess()
                }
            } else {
                // MATCH FAILED - Clear selections with a delay or simple reset
                leftCards.replaceAll { if (it.id == leftSel.id) it.copy(isSelected = false) else it }
                rightCards.replaceAll { if (it.id == rightSel.id) it.copy(isSelected = false) else it }
                _selectedLeftCard.value = null
                _selectedRightCard.value = null
                soundManager.playError()
                _mentorAdvice.value = "¡Inexacto! Intenta con otra definición, asiste tu lógica."
            }
        }
    }

    // === Triage Mini-game: catálogo completo + turno activo (P2) ===
    // Catálogo completo (12 casos) — usado por tests y por el armado de turnos.
    // NO usar directamente para índices de UI: la sesión activa es currentTriageTurn.
    val triageTickets: List<TriageSupportTicket> get() = TriageCatalog.tickets

    /**
     * Arranca un turno nuevo de TriageCatalog.TICKETS_PER_TURN casos (prioriza
     * pendientes, completa con resueltos si hace falta, ordena por dificultad).
     * `random` inyectable para tests deterministas.
     */
    fun startTriageGame(random: Random = Random.Default) {
        _currentTriageTurn.value = TriageCatalog.pickTurn(_playerState.value, random)
        _currentTriageIndex.value = 0
        _isTriageSequenceCompleted.value = false
        resetTriageCaseState()
        _mentorAdvice.value = "Leamos el caso de soporte del cliente. Diagnostiquemos qué pieza está causando la anomalía."
    }

    private fun resetTriageCaseState() {
        _selectedTriageOption.value = null
        _isTriageChecked.value = false
        _isTriageCorrect.value = null
    }

    fun selectTriageOption(index: Int) {
        if (!_isTriageChecked.value) {
            soundManager.playClick()
            _selectedTriageOption.value = index
        }
    }

    fun checkTriageAnswer() {
        val index = _selectedTriageOption.value ?: return
        val currentTicket = _currentTriageTurn.value.getOrNull(_currentTriageIndex.value) ?: return

        _isTriageChecked.value = true
        val correct = index == currentTicket.correctIndex
        _isTriageCorrect.value = correct

        if (correct) {
            soundManager.playMatchSuccess()
            _mentorAdvice.value = "¡Excelente diagnóstico! " + currentTicket.explanation
        } else {
            // Sin explicación en el fallo: hay reintento y revelarla lo haría gratis.
            soundManager.playError()
            _mentorAdvice.value = "Diagnóstico inexacto: el cliente sigue con fallas. Relee los síntomas con calma y reintenta."
        }
    }

    /**
     * Transición de la secuencia de diagnóstico. Reglas explícitas:
     *  - FALLO  -> reintento del MISMO caso: no avanza índice, no paga recompensa.
     *  - ÉXITO  -> paga recompensa SOLO la primera vez que se resuelve ese id
     *              (stateManager.resolveTriageTicket es idempotente — repetir un
     *              caso ya pagado no vuelve a pagar), avanza; si era el último
     *              caso del turno, marca la secuencia como COMPLETADA (estado
     *              terminal, sin loop al inicio).
     * Volver a jugar es siempre una acción explícita del jugador (startTriageGame).
     */
    fun nextTriageCase() {
        if (_isTriageSequenceCompleted.value) return // estado terminal: nada que avanzar
        val turn = _currentTriageTurn.value
        val currentIndex = _currentTriageIndex.value
        val currentTicket = turn.getOrNull(currentIndex) ?: return

        if (_isTriageCorrect.value != true) {
            // Fallo: feedback breve y reintento del mismo caso, sin premio.
            resetTriageCaseState()
            _mentorAdvice.value = "Diagnóstico incorrecto. Relee los síntomas del cliente y vuelve a intentarlo: el caso sigue abierto."
            return
        }

        // Éxito: recompensa del caso resuelto — idempotente, solo paga 1ª resolución.
        val alreadyResolved = currentTicket.id in _playerState.value.completedTriageTicketIds
        val oldLevel = _playerState.value.level
        var updated = stateManager.resolveTriageTicket(
            _playerState.value,
            ticketId = currentTicket.id,
            rewardGold = currentTicket.rewardGold,
            rewardXp = currentTicket.rewardXp
        )
        val (withMilestones, awards) = evaluateAndGrantMilestones(updated)
        updated = withMilestones
        _playerState.value = updated
        if (updated.level > oldLevel) soundManager.playLevelUp() else soundManager.playMatchSuccess()

        val repeatNote = if (alreadyResolved) " (caso ya resuelto antes: sin pago adicional)" else ""
        val milestoneNote = if (awards.isNotEmpty()) " 🏆 ¡Hito desbloqueado: ${awards.first().milestone.title}!" else ""

        if (currentIndex + 1 < turn.size) {
            _currentTriageIndex.value = currentIndex + 1
            resetTriageCaseState()
            _mentorAdvice.value = "Caso resuelto.$repeatNote Vamos con el siguiente cliente: sube la dificultad.$milestoneNote"
        } else {
            // FIN DE SECUENCIA: estado terminal explícito.
            _isTriageSequenceCompleted.value = true
            resetTriageCaseState()
            _mentorAdvice.value = "🐺 ¡Guardia técnica completada! Resolviste los ${turn.size} casos de este turno.$milestoneNote"
        }
    }

    // === Gacha Chest store actions ===
    fun triggerChestOpen() {
        // Guard anti doble-pulsación: si ya hay una apertura en vuelo, ignorar.
        if (_showChestAnim.value) return

        // Validación con la MISMA fuente de verdad que usa la compra real.
        val pState = _playerState.value
        if (pState.claimsRemaining <= 0 && pState.gold < RewardRules.CHEST_PRICE) {
            _mentorAdvice.value = "Necesitas ${RewardRules.CHEST_PRICE} monedas para un cofre. Completa lecciones para juntar oro."
            return
        }

        _showChestAnim.value = true
        _recentGachaItem.value = null

        viewModelScope.launch {
            kotlinx.coroutines.delay(1200) // Beautiful Gacha timing
            val result = stateManager.openChest(_playerState.value)
            if (result != null) {
                _playerState.value = result.first
                _recentGachaItem.value = result.second
                _showChestAnim.value = false
                soundManager.playOpenChest()
                _mentorAdvice.value = "¡Increíble hallazgo de cofre! Obtuviste un ${result.second.name} (${result.second.tier.name}). Ya está en tu stock."
            } else {
                _showChestAnim.value = false
                _mentorAdvice.value = "No alcanzó el oro: el cofre cuesta ${RewardRules.CHEST_PRICE} monedas. No se descontó nada."
            }
        }
    }

    fun dismissGachaDialog() {
        _recentGachaItem.value = null
    }

    /** Cuántas unidades de `itemId` puede vender el jugador (owned - 1, mínimo 0). */
    fun sellableQuantity(itemId: String): Int =
        (_playerState.value.inventoryItemIds.count { it == itemId } - 1).coerceAtLeast(0)

    /** Vende 1 unidad (`sellAll = false`) o todo el excedente (`sellAll = true`) de un duplicado. */
    fun sellDuplicate(itemId: String, sellAll: Boolean) {
        val outcome = stateManager.sellDuplicateComponents(_playerState.value, itemId, sellAll)
        if (outcome is SellDuplicatesOutcome.Sold) {
            _playerState.value = outcome.state
            _sellResult.value = outcome
            soundManager.playClick()
            _mentorAdvice.value = "Vendiste ${outcome.quantitySold} unidad(es) por ${outcome.goldEarned} oro."
        }
    }

    fun dismissSellResult() {
        _sellResult.value = null
    }

    // === Workbench Virtual PC Build actions ===
    fun selectComponentCategory(type: ComponentType?) {
        soundManager.playClick()
        _activeCategorySelection.value = type
    }

    fun installComponentToBuild(type: ComponentType, itemId: String?) {
        val updated = stateManager.saveAssembledComponent(_playerState.value, type, itemId)
        _playerState.value = updated
        soundManager.playMatchSuccess()
        _activeCategorySelection.value = null
        _mentorAdvice.value = "Pieza de hardware ${if (itemId != null) "ensamblada" else "retirada"} de la ranura."
    }

    fun getAssembledHardware(type: ComponentType): HardwareItem? {
        val assembledId = _playerState.value.assembledPcIds[type.name] ?: return null
        return HardwareCatalog.getItem(assembledId)
    }

    fun runVirtualPcBoot(): CompatibilityResult {
        val cpu = getAssembledHardware(ComponentType.CPU)
        val mobo = getAssembledHardware(ComponentType.MOTHERBOARD)
        val ram = getAssembledHardware(ComponentType.RAM)
        val gpu = getAssembledHardware(ComponentType.GPU)
        val storage = getAssembledHardware(ComponentType.STORAGE)
        val psu = getAssembledHardware(ComponentType.PSU)
        val cooler = getAssembledHardware(ComponentType.COOLER)

        val result = CompatibilityEngine.checkBuild(
            cpu = cpu,
            mobo = mobo,
            ram = ram,
            gpu = gpu,
            storage = storage,
            psu = psu,
            cooler = cooler
        )

        if (result.isValid) {
            soundManager.playOpenChest()
            // First time compatible build rewards! Give XP
            val hasEarnedBefore = _playerState.value.hasBuiltFirstPc
            if (!hasEarnedBefore) {
                var updated = stateManager.grantFirstPcBuildBonus(_playerState.value, addedXp = 100, addedGold = 80)
                val (withMilestones, awards) = evaluateAndGrantMilestones(updated)
                updated = withMilestones
                _playerState.value = updated
                val milestoneNote = if (awards.isNotEmpty()) " 🏆 ¡Hito desbloqueado: ${awards.first().milestone.title}!" else ""
                _mentorAdvice.value = "¡LA PC ENCIENDE! Combinación óptima post-validada, ganaste un gran bono técnico de +100 XP y +80 Monedas.$milestoneNote"
            } else {
                _mentorAdvice.value = "¡Excelente la PC todavía arranca perfecto! Tu puntaje es ${result.performanceScore} pts."
            }
        } else {
            val primaryError = result.errors.firstOrNull() ?: "Falla física de POST."
            _mentorAdvice.value = "🔴 Fallo de Arranque: $primaryError Corrige el equilibrio térmico o de zócalos."
        }

        return result
    }

    // === Taller con Propósito — Encargos de Abso (P3) ===

    private fun currentWorkshopComponents(): Map<ComponentType, HardwareItem?> =
        ComponentType.entries.associateWith { getAssembledHardware(it) }

    private fun checkCurrentBuild(components: Map<ComponentType, HardwareItem?>): CompatibilityResult =
        CompatibilityEngine.checkBuild(
            cpu = components[ComponentType.CPU],
            mobo = components[ComponentType.MOTHERBOARD],
            ram = components[ComponentType.RAM],
            gpu = components[ComponentType.GPU],
            storage = components[ComponentType.STORAGE],
            psu = components[ComponentType.PSU],
            cooler = components[ComponentType.COOLER]
        )

    fun selectWorkshopContract(contractId: String?) {
        soundManager.playClick()
        _playerState.value = stateManager.selectWorkshopContract(_playerState.value, contractId)
    }

    /**
     * Chequeo EN VIVO (sin premio, sin tocar estado) del encargo dado contra la
     * build actualmente montada — alimenta el checklist de requisitos "en tiempo
     * real" del Taller mientras el jugador arma, sin necesidad de encender la PC.
     */
    fun evaluateWorkshopContract(contractId: String): WorkshopEvaluation? {
        val contract = WorkshopContractCatalog.findById(contractId) ?: return null
        val components = currentWorkshopComponents()
        return WorkshopContractEngine.evaluate(contract, components, checkCurrentBuild(components))
    }

    fun dismissWorkshopDeliveryResult() {
        _workshopDeliveryResult.value = null
    }

    /**
     * Entrega el encargo ACTIVO. Revalida TODO desde cero (nunca confía en un
     * chequeo previo de la UI): nivel/prerrequisito, build actual completa,
     * requisitos técnicos, e inventario. `stateManager.deliverWorkshopContract`
     * es la única vía: primera entrega paga 100%, repeticiones pagan 70% y
     * consumen la build completa igual — nunca "solo mejora el récord".
     * `_isDeliveringContract` deshabilita el botón de "Entregar" mientras corre.
     */
    fun deliverActiveWorkshopContract() {
        if (_isDeliveringContract.value) return
        val state = _playerState.value
        val contractId = state.activeWorkshopContractId ?: return

        _isDeliveringContract.value = true
        try {
            val components = currentWorkshopComponents()
            val compatibility = checkCurrentBuild(components)
            val outcome = stateManager.deliverWorkshopContract(state, contractId, components, compatibility)

            when (outcome) {
                is WorkshopDeliveryOutcome.Rejected -> {
                    // CONTRACT_NOT_FOUND/CONTRACT_LOCKED no deberían ocurrir en uso normal
                    // (ya se validó al seleccionar el encargo) — sin evaluación no hay
                    // diálogo de resultado que mostrar, solo se aborta en silencio.
                    val contract = WorkshopContractCatalog.findById(contractId) ?: return
                    val evaluation = outcome.evaluation ?: return
                    soundManager.playError()
                    _workshopDeliveryResult.value = WorkshopDeliveryResult(
                        contract = contract, evaluation = evaluation,
                        awardedNow = false, isNewRecord = false, milestoneAwards = emptyList()
                    )
                    _mentorAdvice.value = if (outcome.reason == WorkshopRejectionReason.INVENTORY_MISMATCH) {
                        "El inventario no coincide con el armado — revisá tu stock antes de reintentar."
                    } else {
                        "Todavía no cumple el encargo — revisá los requisitos pendientes."
                    }
                }
                is WorkshopDeliveryOutcome.Delivered -> {
                    val (withMilestones, awards) = evaluateAndGrantMilestones(outcome.state)
                    _playerState.value = withMilestones

                    soundManager.playOpenChest()
                    _workshopDeliveryResult.value = WorkshopDeliveryResult(
                        contract = outcome.contract,
                        evaluation = WorkshopContractEngine.evaluate(outcome.contract, components, compatibility),
                        awardedNow = true, // toda entrega exitosa paga: 100% primera vez, 70% repetición
                        isNewRecord = outcome.isNewRecord,
                        milestoneAwards = awards
                    )
                    val milestoneNote = if (awards.isNotEmpty()) " 🏆 ¡Hito desbloqueado: ${awards.first().milestone.title}!" else ""
                    _mentorAdvice.value = if (outcome.wasFirstDelivery) {
                        "🐺 ¡Encargo entregado! +${outcome.goldAwarded} oro y +${outcome.xpAwarded} XP.$milestoneNote"
                    } else {
                        "🐺 ¡Repetición entregada! +${outcome.goldAwarded} oro y +${outcome.xpAwarded} XP (70% del premio original).$milestoneNote"
                    }
                }
            }
        } finally {
            _isDeliveringContract.value = false
        }
    }

    /** Solo guarda si la build actual arranca sin errores. Devuelve false si no. */
    fun saveWorkshopBuild(slotId: String, name: String): Boolean {
        val state = _playerState.value
        val components = currentWorkshopComponents()
        val compatibility = checkCurrentBuild(components)
        if (!compatibility.isValid) {
            _mentorAdvice.value = "Solo podés guardar builds que enciendan sin errores de POST."
            return false
        }
        val snapshot = BuildSnapshot(
            componentIds = state.assembledPcIds,
            score = compatibility.performanceScore,
            totalValue = WorkshopContractEngine.totalValue(components),
            powerConsumption = compatibility.calculatedPowerNeeded,
            warningsCount = compatibility.warnings.size
        )
        _playerState.value = stateManager.saveWorkshopBuildSlot(state, slotId, name, snapshot)
        soundManager.playClick()
        return true
    }

    fun renameWorkshopBuild(slotId: String, name: String) {
        _playerState.value = stateManager.renameWorkshopBuildSlot(_playerState.value, slotId, name)
    }

    fun deleteWorkshopBuild(slotId: String) {
        soundManager.playClick()
        _playerState.value = stateManager.deleteWorkshopBuildSlot(_playerState.value, slotId)
    }

    /** Devuelve false (sin tocar el taller) si alguna pieza guardada ya no está disponible. */
    fun loadWorkshopBuild(slotId: String): Boolean {
        val loaded = stateManager.loadWorkshopBuildSlot(_playerState.value, slotId)
        if (loaded == null) {
            _mentorAdvice.value = "No se pudo cargar: alguna pieza guardada ya no está en tu stock."
            return false
        }
        _playerState.value = loaded
        soundManager.playClick()
        return true
    }
}
