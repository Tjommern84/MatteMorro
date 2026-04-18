package no.morromatte.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.morromatte.app.data.CurriculumRepository
import no.morromatte.app.data.ScoreRepository
import no.morromatte.app.engine.GameEngine
import no.morromatte.app.model.CurriculumChapter
import no.morromatte.app.model.CurriculumPlan
import no.morromatte.app.model.Question
import no.morromatte.app.util.QuestionGenerator
import no.morromatte.app.util.SoundManager

// ── State ──────────────────────────────────────────────────────────────────────

enum class CurriculumPhase {
    GRADE_MAP,        // Oversikt over alle trinn
    CHAPTER_LIST,     // Kapitteloversikt for valgt trinn
    PLAYING,          // Aktiv økt
    CHAPTER_RESULT    // Resultat etter en økt
}

data class CurriculumSessionState(
    val phase: CurriculumPhase = CurriculumPhase.GRADE_MAP,

    // Navigasjon
    val selectedGrade: Int = 1,
    val activeChapter: CurriculumChapter? = null,

    // Spilløkt
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val correctAnswers: Int = 0,
    val score: Int = 0,
    val selectedAnswer: Int? = null,
    val isAnswerRevealed: Boolean = false,
    val consecutiveCorrect: Int = 0,
    val feedback: AnswerFeedback = AnswerFeedback.NONE,
    val questionStartMs: Long = 0L,

    // Økt-resultat
    val sessionPassed: Boolean = false,
    val newGradeUnlocked: Boolean = false,
    val unlockedGradeNumber: Int = 0
)

// ── ViewModel ──────────────────────────────────────────────────────────────────

class CurriculumViewModel(
    private val curriculumRepo: CurriculumRepository,
    private val scoreRepo: ScoreRepository
) : ViewModel() {

    private val engine = GameEngine()

    private val _state = MutableStateFlow(CurriculumSessionState())
    val state: StateFlow<CurriculumSessionState> = _state.asStateFlow()

    val progress = curriculumRepo.progress

    private var advanceJob: Job? = null

    // ── Navigasjon ────────────────────────────────────────────────────────────

    fun selectGrade(grade: Int) {
        _state.value = _state.value.copy(
            phase = CurriculumPhase.CHAPTER_LIST,
            selectedGrade = grade
        )
    }

    fun backToGradeMap() {
        _state.value = _state.value.copy(phase = CurriculumPhase.GRADE_MAP)
    }

    fun backToChapterList() {
        _state.value = _state.value.copy(
            phase = CurriculumPhase.CHAPTER_LIST,
            activeChapter = null
        )
    }

    // ── Spilløkt ──────────────────────────────────────────────────────────────

    fun startChapter(chapter: CurriculumChapter) {
        val questions = QuestionGenerator.generateManyForLevel(
            count = chapter.questionsPerSession,
            level = chapter.difficulty,
            topic = chapter.topic
        )
        _state.value = _state.value.copy(
            phase           = CurriculumPhase.PLAYING,
            activeChapter   = chapter,
            questions       = questions,
            currentIndex    = 0,
            correctAnswers  = 0,
            score           = 0,
            selectedAnswer  = null,
            isAnswerRevealed = false,
            consecutiveCorrect = 0,
            feedback        = AnswerFeedback.NONE,
            sessionPassed   = false,
            newGradeUnlocked = false,
            questionStartMs = System.currentTimeMillis()
        )
    }

    fun submitAnswer(answer: Int) {
        val s = _state.value
        if (s.isAnswerRevealed || s.phase != CurriculumPhase.PLAYING) return
        val question = s.questions[s.currentIndex]
        val correct  = answer == question.correctAnswer
        val responseMs = System.currentTimeMillis() - s.questionStartMs

        val result = engine.calculateScore(correct, s.consecutiveCorrect, no.morromatte.app.model.GameMode.CLASSIC, responseMs)

        _state.value = s.copy(
            selectedAnswer     = answer,
            isAnswerRevealed   = true,
            correctAnswers     = if (correct) s.correctAnswers + 1 else s.correctAnswers,
            score              = s.score + result.pointsEarned,
            consecutiveCorrect = result.newConsecutive,
            feedback           = if (correct) AnswerFeedback.CORRECT else AnswerFeedback.WRONG
        )

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(1100)
            advance()
        }
    }

    private fun advance() {
        val s = _state.value
        val chapter = s.activeChapter ?: return
        val nextIndex = s.currentIndex + 1

        if (nextIndex >= s.questions.size) {
            finishSession(chapter, s.correctAnswers, s.score)
            return
        }

        _state.value = s.copy(
            currentIndex     = nextIndex,
            selectedAnswer   = null,
            isAnswerRevealed = false,
            feedback         = AnswerFeedback.NONE,
            questionStartMs  = System.currentTimeMillis()
        )
    }

    private fun finishSession(chapter: CurriculumChapter, correct: Int, score: Int) {
        val passed = correct >= chapter.requiredCorrect

        viewModelScope.launch {
            var gradeUnlocked = false
            if (passed) {
                gradeUnlocked = curriculumRepo.recordChapterPassed(chapter.id, score)
                scoreRepo.saveGenericResult(score)
                if (gradeUnlocked) SoundManager.playCelebration()
                else SoundManager.playCorrect()
            } else {
                SoundManager.playWrong()
            }

            val nextGradeNum = CurriculumPlan.grades
                .find { it.chapters.any { ch -> ch.id == chapter.id } }
                ?.let { it.grade + 1 } ?: 0

            _state.value = _state.value.copy(
                phase              = CurriculumPhase.CHAPTER_RESULT,
                sessionPassed      = passed,
                newGradeUnlocked   = gradeUnlocked,
                unlockedGradeNumber = if (gradeUnlocked) nextGradeNum else 0
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        advanceJob?.cancel()
    }
}

// ── Factory ────────────────────────────────────────────────────────────────────

class CurriculumViewModelFactory(
    private val curriculumRepo: CurriculumRepository,
    private val scoreRepo: ScoreRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        CurriculumViewModel(curriculumRepo, scoreRepo) as T
}
