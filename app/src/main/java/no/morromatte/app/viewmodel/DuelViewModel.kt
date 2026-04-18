package no.morromatte.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.morromatte.app.model.MathTopic
import no.morromatte.app.model.Question
import no.morromatte.app.util.QuestionGenerator

enum class DuelAnswerFeedback { NONE, P1_CORRECT, P2_CORRECT, BOTH_WRONG }

data class DuelState(
    val questions: List<Question> = emptyList(),
    val currentQuestion: Question? = null,
    val roundIndex: Int = 0,
    val p1Wins: Int = 0,
    val p2Wins: Int = 0,
    val roundFeedback: DuelAnswerFeedback = DuelAnswerFeedback.NONE,
    val p1Answer: Int? = null,
    val p2Answer: Int? = null,
    val isRoundOver: Boolean = false,
    val isGameOver: Boolean = false,
    val winner: Int? = null            // 1 or 2
)

class DuelViewModel : ViewModel() {

    private val _state = MutableStateFlow(DuelState())
    val state: StateFlow<DuelState> = _state.asStateFlow()

    private val winsNeeded = 5

    fun startDuel(topic: MathTopic = MathTopic.MIXED) {
        val qs = QuestionGenerator.generateMany(20, topic)
        _state.value = DuelState(
            questions = qs,
            currentQuestion = qs.firstOrNull()
        )
    }

    fun playerAnswer(player: Int, answer: Int) {
        val s = _state.value
        if (s.isRoundOver || s.isGameOver) return
        val q = s.currentQuestion ?: return

        // Ignore if player already answered
        if (player == 1 && s.p1Answer != null) return
        if (player == 2 && s.p2Answer != null) return

        val correct = answer == q.correctAnswer

        val newP1 = if (player == 1) answer else s.p1Answer
        val newP2 = if (player == 2) answer else s.p2Answer

        // If the answering player is correct → round over immediately
        if (correct) {
            val (newP1Wins, newP2Wins) = if (player == 1)
                s.p1Wins + 1 to s.p2Wins
            else
                s.p1Wins to s.p2Wins + 1

            val feedback = if (player == 1) DuelAnswerFeedback.P1_CORRECT else DuelAnswerFeedback.P2_CORRECT
            val gameWinner = when {
                newP1Wins >= winsNeeded -> 1
                newP2Wins >= winsNeeded -> 2
                else -> null
            }

            _state.value = s.copy(
                p1Answer = newP1, p2Answer = newP2,
                p1Wins = newP1Wins, p2Wins = newP2Wins,
                roundFeedback = feedback,
                isRoundOver = true,
                isGameOver = gameWinner != null,
                winner = gameWinner
            )
            if (gameWinner == null) scheduleNextRound()
        } else {
            // Wrong answer – update state and check if both wrong
            val updatedState = s.copy(p1Answer = newP1, p2Answer = newP2)
            _state.value = updatedState

            if (newP1 != null && newP2 != null) {
                // Both answered wrong → no point, move on
                _state.value = updatedState.copy(
                    roundFeedback = DuelAnswerFeedback.BOTH_WRONG,
                    isRoundOver = true
                )
                scheduleNextRound()
            }
        }
    }

    private fun scheduleNextRound() {
        viewModelScope.launch {
            delay(1500)
            nextRound()
        }
    }

    private fun nextRound() {
        val s = _state.value
        val nextIdx = s.roundIndex + 1
        if (nextIdx >= s.questions.size) {
            // Ran out of questions – whoever leads wins
            val gameWinner = when {
                s.p1Wins > s.p2Wins -> 1
                s.p2Wins > s.p1Wins -> 2
                else -> null
            }
            _state.value = s.copy(isGameOver = true, winner = gameWinner)
            return
        }
        _state.value = s.copy(
            roundIndex = nextIdx,
            currentQuestion = s.questions[nextIdx],
            p1Answer = null,
            p2Answer = null,
            roundFeedback = DuelAnswerFeedback.NONE,
            isRoundOver = false
        )
    }
}

class DuelViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = DuelViewModel() as T
}
