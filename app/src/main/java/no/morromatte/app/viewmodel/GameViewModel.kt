package no.morromatte.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import no.morromatte.app.data.DailyChallengeRepository
import no.morromatte.app.data.DifficultyRepository
import no.morromatte.app.data.MistakeRepository
import no.morromatte.app.data.ScoreRepository
import no.morromatte.app.engine.GameEngine
import no.morromatte.app.model.GameMode
import no.morromatte.app.model.MathTopic
import no.morromatte.app.model.Question
import no.morromatte.app.util.QuestionGenerator
import kotlin.random.Random

// ── State ─────────────────────────────────────────────────────────────────────

enum class AnswerFeedback { NONE, CORRECT, WRONG }

data class GameState(
    val mode: GameMode = GameMode.CLASSIC,
    val topic: MathTopic = MathTopic.MIXED,
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val correctAnswers: Int = 0,
    // Streak / multiplier
    val consecutiveCorrect: Int = 0,
    val streakMultiplier: Int = 1,
    // Answer state
    val selectedAnswer: Int? = null,
    val isAnswerRevealed: Boolean = false,
    val isGameOver: Boolean = false,
    val showHint: Boolean = false,
    val answerFeedback: AnswerFeedback = AnswerFeedback.NONE,
    // Lives (Survival / Countdown)
    val lives: Int = 3,
    // Timers
    val totalElapsedSeconds: Int = 0,
    val lightningSecondsLeft: Int = 60,
    val questionTimerProgress: Float = 1f,
    val questionStartMs: Long = 0L,
    // Bonus
    val bonusPoints: Int = 0,
    // Mode-specific
    val selectedTable: Int = 2,
    val isTableMaster: Boolean = false,
    val noMistakesAvailable: Boolean = false,
    val mistakesRemainingCount: Int = 0,
    val survivalDifficulty: Int = 1,
    // Daily
    val dailyAlreadyPlayed: Boolean = false,
    // Adaptive difficulty
    val difficultyLevel: Float = 1.0f,
    val difficultyDelta: Float = 0f,
    val totalResponseMs: Long = 0L,
    // Result summary
    val stars: Int = 0
)

// ── Config ────────────────────────────────────────────────────────────────────

data class GameConfig(
    val mode: GameMode,
    val topic: MathTopic = MathTopic.MIXED,
    val selectedTable: Int = 2
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

class GameViewModel(
    private val scoreRepo: ScoreRepository,
    private val mistakeRepo: MistakeRepository,
    private val dailyRepo: DailyChallengeRepository,
    private val difficultyRepo: DifficultyRepository
) : ViewModel() {

    private val engine = GameEngine()

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var globalTimerJob: Job? = null
    private var questionTimerJob: Job? = null
    private var elapsedJob: Job? = null

    // ── Public entry points ───────────────────────────────────────────────────

    fun startGame(config: GameConfig) {
        cancelAllTimers()
        when (config.mode) {
            GameMode.CLASSIC         -> initClassic(config)
            GameMode.TIMES_TABLE     -> initTimesTable(config)
            GameMode.LIGHTNING       -> initLightning(config)
            GameMode.SURVIVAL        -> initSurvival(config)
            GameMode.COUNTDOWN       -> initCountdown(config)
            GameMode.MISTAKE_TRAINING -> initMistakeTraining()
            GameMode.DAILY           -> initDaily()
            GameMode.DUEL            -> { /* handled by DuelViewModel */ }
            GameMode.CURRICULUM      -> { /* handled by CurriculumViewModel */ }
        }
    }

    fun submitAnswer(answer: Int) {
        val s = _state.value
        if (s.isAnswerRevealed || s.isGameOver) return

        questionTimerJob?.cancel()

        val responseMs = System.currentTimeMillis() - s.questionStartMs
        val question = s.questions[s.currentQuestionIndex]
        val correct = answer == question.correctAnswer

        val result = engine.calculateScore(correct, s.consecutiveCorrect, s.mode, responseMs)

        _state.value = s.copy(
            selectedAnswer    = answer,
            isAnswerRevealed  = true,
            score             = s.score + result.pointsEarned + result.bonusPoints,
            bonusPoints       = s.bonusPoints + result.bonusPoints,
            correctAnswers    = if (correct) s.correctAnswers + 1 else s.correctAnswers,
            consecutiveCorrect = result.newConsecutive,
            streakMultiplier  = result.multiplier,
            lives             = if (!correct && (s.mode == GameMode.SURVIVAL || s.mode == GameMode.COUNTDOWN))
                                    s.lives - 1 else s.lives,
            answerFeedback    = if (correct) AnswerFeedback.CORRECT else AnswerFeedback.WRONG,
            totalResponseMs   = s.totalResponseMs + responseMs
        )

        viewModelScope.launch {
            if (!correct) {
                mistakeRepo.recordMistake(question.id)
            } else if (s.mode == GameMode.MISTAKE_TRAINING) {
                mistakeRepo.recordCorrectInTraining(question.id)
            }
        }

        viewModelScope.launch {
            delay(1100)
            advanceQuestion()
        }
    }

    fun toggleHint() {
        _state.value = _state.value.copy(showHint = !_state.value.showHint)
    }

    // ── Private init helpers ──────────────────────────────────────────────────

    private fun initClassic(config: GameConfig) {
        viewModelScope.launch {
            val level = difficultyRepo.difficultyData.first().level
            val qs = QuestionGenerator.generateManyForLevel(10, level, config.topic)
            _state.value = GameState(
                mode = GameMode.CLASSIC, topic = config.topic, questions = qs,
                difficultyLevel = level, questionStartMs = System.currentTimeMillis()
            )
            startElapsedTimer()
        }
    }

    private fun initTimesTable(config: GameConfig) {
        val qs = QuestionGenerator.forTable(config.selectedTable)
        _state.value = GameState(
            mode = GameMode.TIMES_TABLE, questions = qs,
            selectedTable = config.selectedTable
        )
        startElapsedTimer()
    }

    private fun initLightning(config: GameConfig) {
        viewModelScope.launch {
            val level = difficultyRepo.difficultyData.first().level
            val qs = QuestionGenerator.generateManyForLevel(20, level, config.topic)
            _state.value = GameState(
                mode = GameMode.LIGHTNING, topic = config.topic, questions = qs,
                lightningSecondsLeft = 60, difficultyLevel = level,
                questionStartMs = System.currentTimeMillis()
            )
            startLightningTimer()
            startElapsedTimer()
        }
    }

    private fun initSurvival(config: GameConfig) {
        viewModelScope.launch {
            val level = difficultyRepo.difficultyData.first().level
            val qs = List(5) { engine.survivalQuestion(it, level, config.topic) }
            _state.value = GameState(
                mode = GameMode.SURVIVAL, topic = config.topic, questions = qs,
                lives = 3, difficultyLevel = level,
                questionStartMs = System.currentTimeMillis()
            )
            startElapsedTimer()
        }
    }

    private fun initCountdown(config: GameConfig) {
        viewModelScope.launch {
            val level = difficultyRepo.difficultyData.first().level
            val qs = QuestionGenerator.generateManyForLevel(20, level, config.topic)
            _state.value = GameState(
                mode = GameMode.COUNTDOWN, topic = config.topic, questions = qs,
                lives = 3, questionTimerProgress = 1f,
                difficultyLevel = level,
                questionStartMs = System.currentTimeMillis()
            )
            startElapsedTimer()
            startQuestionTimer()
        }
    }

    private fun initMistakeTraining() {
        viewModelScope.launch {
            val mistakeMap = mistakeRepo.mistakes.first()
            if (mistakeMap.isEmpty()) {
                _state.value = GameState(
                    mode = GameMode.MISTAKE_TRAINING,
                    noMistakesAvailable = true,
                    isGameOver = true
                )
                return@launch
            }
            val qs = mistakeMap.keys
                .mapNotNull { QuestionGenerator.fromId(it) }
                .shuffled()
            _state.value = GameState(
                mode = GameMode.MISTAKE_TRAINING, questions = qs,
                mistakesRemainingCount = qs.size
            )
            startElapsedTimer()
        }
    }

    private fun initDaily() {
        viewModelScope.launch {
            val daily = dailyRepo.dailyData.first()
            val today = dailyRepo.todayString()
            val alreadyPlayed = daily.lastPlayedDate == today && daily.bestScoreToday > 0
            val seed = dailyRepo.todaySeed()
            val qs = QuestionGenerator.forDaily(seed)
            _state.value = GameState(
                mode = GameMode.DAILY, questions = qs,
                dailyAlreadyPlayed = alreadyPlayed
            )
            startElapsedTimer()
        }
    }

    // ── Timer helpers ─────────────────────────────────────────────────────────

    private fun startElapsedTimer() {
        elapsedJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _state.value = _state.value.copy(
                    totalElapsedSeconds = _state.value.totalElapsedSeconds + 1
                )
            }
        }
    }

    private fun startLightningTimer() {
        globalTimerJob = viewModelScope.launch {
            while (!_state.value.isGameOver) {
                delay(1000)
                val left = _state.value.lightningSecondsLeft - 1
                if (left <= 0) { finishGame(); return@launch }
                _state.value = _state.value.copy(lightningSecondsLeft = left)
            }
        }
    }

    private fun startQuestionTimer() {
        questionTimerJob?.cancel()
        questionTimerJob = viewModelScope.launch {
            val totalMs = 10_000L
            val tickMs  = 50L
            var elapsed = 0L
            while (elapsed < totalMs) {
                delay(tickMs)
                elapsed += tickMs
                val progress = 1f - (elapsed.toFloat() / totalMs)
                _state.value = _state.value.copy(questionTimerProgress = progress.coerceAtLeast(0f))
            }
            if (!_state.value.isAnswerRevealed) {
                _state.value = _state.value.copy(
                    isAnswerRevealed  = true,
                    answerFeedback    = AnswerFeedback.WRONG,
                    lives             = _state.value.lives - 1,
                    consecutiveCorrect = 0
                )
                val q = _state.value.questions[_state.value.currentQuestionIndex]
                mistakeRepo.recordMistake(q.id)
                delay(1100)
                advanceQuestion()
            }
        }
    }

    private fun cancelAllTimers() {
        globalTimerJob?.cancel()
        questionTimerJob?.cancel()
        elapsedJob?.cancel()
    }

    // ── Advance / finish ──────────────────────────────────────────────────────

    private fun advanceQuestion() {
        val s = _state.value
        if (s.lives <= 0) { finishGame(); return }

        val nextIndex = s.currentQuestionIndex + 1

        // SURVIVAL: generate more questions lazily via engine
        if (s.mode == GameMode.SURVIVAL && nextIndex >= s.questions.size) {
            val more = List(5) { engine.survivalQuestion(nextIndex + it, s.difficultyLevel, s.topic) }
            _state.value = s.copy(
                questions = s.questions + more,
                survivalDifficulty = (nextIndex / 5 + 1).coerceAtMost(5)
            )
        }

        val updated = _state.value
        if (nextIndex >= updated.questions.size) { finishGame(); return }

        _state.value = updated.copy(
            currentQuestionIndex = nextIndex,
            selectedAnswer       = null,
            isAnswerRevealed     = false,
            answerFeedback       = AnswerFeedback.NONE,
            showHint             = false,
            questionTimerProgress = 1f,
            questionStartMs      = System.currentTimeMillis()
        )

        if (updated.mode == GameMode.COUNTDOWN) startQuestionTimer()
    }

    private fun finishGame() {
        cancelAllTimers()
        val s = _state.value

        val lightningBonus = engine.lightningBonus(s.lightningSecondsLeft)
            .takeIf { s.mode == GameMode.LIGHTNING } ?: 0
        val tableMaster  = engine.isTableMaster(s.mode, s.correctAnswers, s.questions.size)
        val finalScore   = s.score + lightningBonus

        val questionsAnswered = s.currentQuestionIndex + 1
        val accuracy   = if (questionsAnswered > 0) s.correctAnswers.toFloat() / questionsAnswered else 0f
        val avgSeconds = if (questionsAnswered > 0)
            (s.totalResponseMs / questionsAnswered / 1000f).coerceAtMost(30f) else 10f
        val delta = engine.difficultyDelta(accuracy, avgSeconds)
        val stars = engine.starsForResult(s.correctAnswers, s.questions.size)

        _state.value = s.copy(
            isGameOver       = true,
            score            = finalScore,
            bonusPoints      = s.bonusPoints + lightningBonus,
            isTableMaster    = tableMaster,
            selectedAnswer   = null,
            isAnswerRevealed = false,
            answerFeedback   = AnswerFeedback.NONE,
            difficultyDelta  = delta,
            stars            = stars
        )

        viewModelScope.launch {
            if (s.mode !in listOf(GameMode.MISTAKE_TRAINING, GameMode.DAILY, GameMode.DUEL)) {
                difficultyRepo.updateAfterRound(accuracy, avgSeconds)
            }
            when (s.mode) {
                GameMode.CLASSIC     -> scoreRepo.saveClassicResult(finalScore, s.correctAnswers == s.questions.size)
                GameMode.LIGHTNING   -> scoreRepo.saveLightningResult(finalScore)
                GameMode.SURVIVAL    -> scoreRepo.saveSurvivalResult(finalScore)
                GameMode.DAILY       -> dailyRepo.saveResult(finalScore)
                GameMode.TIMES_TABLE -> {
                    scoreRepo.saveGenericResult(finalScore)
                    if (tableMaster && s.selectedTable < 10) scoreRepo.unlockTable(s.selectedTable + 1)
                }
                else -> scoreRepo.saveGenericResult(finalScore)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cancelAllTimers()
    }
}

// ── Factory ───────────────────────────────────────────────────────────────────

class GameViewModelFactory(
    private val scoreRepo: ScoreRepository,
    private val mistakeRepo: MistakeRepository,
    private val dailyRepo: DailyChallengeRepository,
    private val difficultyRepo: DifficultyRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        GameViewModel(scoreRepo, mistakeRepo, dailyRepo, difficultyRepo) as T
}
