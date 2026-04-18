package no.morromatte.app.engine

import no.morromatte.app.model.GameMode
import no.morromatte.app.model.MathTopic
import no.morromatte.app.model.Question
import no.morromatte.app.util.QuestionGenerator
import kotlin.random.Random

/**
 * Pure business logic for the game.
 *
 * No Android dependencies, no coroutines, no state – fully unit-testable.
 * The ViewModel delegates all calculations here.
 */
class GameEngine {

    // ── Score ─────────────────────────────────────────────────────────────────

    data class ScoreResult(
        val pointsEarned: Int,
        val bonusPoints: Int,
        val newConsecutive: Int,
        val multiplier: Int
    )

    /**
     * Calculates score for a single answer.
     *  - Base:             10 pts × streak multiplier (capped at 3×)
     *  - Countdown bonus:  +5 pts if answered in under 3 seconds
     */
    fun calculateScore(
        isCorrect: Boolean,
        currentConsecutive: Int,
        mode: GameMode,
        responseMs: Long
    ): ScoreResult {
        val newConsecutive = if (isCorrect) currentConsecutive + 1 else 0
        val multiplier     = newConsecutive.coerceIn(1, 3)
        val base           = if (isCorrect) 10 * multiplier else 0
        val bonus          = if (isCorrect && mode == GameMode.COUNTDOWN && responseMs < 3_000L) 5 else 0
        return ScoreResult(base, bonus, newConsecutive, multiplier)
    }

    /** Lightning round: remaining seconds × 2 added to final score. */
    fun lightningBonus(remainingSeconds: Int): Int = remainingSeconds * 2

    // ── Result evaluation ─────────────────────────────────────────────────────

    /** Returns 1–3 stars based on accuracy. */
    fun starsForResult(correct: Int, total: Int): Int = when {
        total == 0           -> 0
        correct == total     -> 3
        correct * 3 >= total * 2 -> 2
        correct * 3 >= total     -> 1
        else                 -> 0
    }

    /** True only if the times-table round was completed without a single error. */
    fun isTableMaster(mode: GameMode, correct: Int, total: Int): Boolean =
        mode == GameMode.TIMES_TABLE && total > 0 && correct == total

    // ── Difficulty ────────────────────────────────────────────────────────────

    /**
     * Calculates how much the difficulty level should change after a round.
     *
     * Performance score = accuracy × 0.6 + speed × 0.4
     * Delta range: -1.5 (terrible) … +1.5 (perfect)
     *
     * | accuracy | avg secs | delta  |
     * |----------|----------|--------|
     * | 100 %    | < 3 s    | +1.5   |
     * |  80 %    |   5 s    | +0.5   |
     * |  60 %    |   8 s    | ≈ 0    |
     * |  40 %    |  12 s    | -0.5   |
     * |   0 %    | > 15 s   | -1.5   |
     */
    fun difficultyDelta(accuracy: Float, avgSecondsPerQuestion: Float): Float {
        val speedScore = when {
            avgSecondsPerQuestion < 3f  -> 1.0f
            avgSecondsPerQuestion < 5f  -> 0.8f
            avgSecondsPerQuestion < 8f  -> 0.6f
            avgSecondsPerQuestion < 12f -> 0.4f
            else                        -> 0.2f
        }
        val performance = accuracy * 0.6f + speedScore * 0.4f
        return ((performance - 0.5f) * 3f).coerceIn(-1.5f, 1.5f)
    }

    // ── Question generation ───────────────────────────────────────────────────

    /**
     * Generates the next survival question.
     * Difficulty scales with question number on top of the user's base level:
     * every 5 questions adds 0.5 to the effective level.
     */
    fun survivalQuestion(
        questionNumber: Int,
        baseDifficultyLevel: Float,
        topic: MathTopic,
        rng: Random = Random.Default
    ): Question {
        val scaledLevel = (baseDifficultyLevel + questionNumber / 5f * 0.5f).coerceAtMost(10f)
        return QuestionGenerator.forLevel(scaledLevel, topic, rng)
    }
}
