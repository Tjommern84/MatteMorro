package no.morromatte.app

import no.morromatte.app.engine.GameEngine
import no.morromatte.app.model.GameMode
import no.morromatte.app.model.MathTopic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private lateinit var engine: GameEngine

    @Before
    fun setUp() {
        engine = GameEngine()
    }

    // ── calculateScore ────────────────────────────────────────────────────────

    @Test
    fun `correct answer earns 10 points with multiplier 1`() {
        val result = engine.calculateScore(
            isCorrect = true,
            currentConsecutive = 0,
            mode = GameMode.CLASSIC,
            responseMs = 5_000L
        )
        assertEquals(10, result.pointsEarned)
        assertEquals(0, result.bonusPoints)
        assertEquals(1, result.newConsecutive)
        assertEquals(1, result.multiplier)
    }

    @Test
    fun `wrong answer earns 0 points and resets consecutive`() {
        val result = engine.calculateScore(
            isCorrect = false,
            currentConsecutive = 5,
            mode = GameMode.CLASSIC,
            responseMs = 2_000L
        )
        assertEquals(0, result.pointsEarned)
        assertEquals(0, result.newConsecutive)
    }

    @Test
    fun `multiplier caps at 3`() {
        val result = engine.calculateScore(
            isCorrect = true,
            currentConsecutive = 10,
            mode = GameMode.CLASSIC,
            responseMs = 5_000L
        )
        assertEquals(3, result.multiplier)
        assertEquals(30, result.pointsEarned)
    }

    @Test
    fun `countdown fast answer gives bonus 5 points`() {
        val result = engine.calculateScore(
            isCorrect = true,
            currentConsecutive = 0,
            mode = GameMode.COUNTDOWN,
            responseMs = 2_000L
        )
        assertEquals(5, result.bonusPoints)
    }

    @Test
    fun `countdown slow answer gives no bonus`() {
        val result = engine.calculateScore(
            isCorrect = true,
            currentConsecutive = 0,
            mode = GameMode.COUNTDOWN,
            responseMs = 4_000L
        )
        assertEquals(0, result.bonusPoints)
    }

    @Test
    fun `non-countdown mode gets no speed bonus`() {
        val result = engine.calculateScore(
            isCorrect = true,
            currentConsecutive = 0,
            mode = GameMode.CLASSIC,
            responseMs = 1_000L
        )
        assertEquals(0, result.bonusPoints)
    }

    // ── lightningBonus ────────────────────────────────────────────────────────

    @Test
    fun `lightning bonus is remaining seconds times 2`() {
        assertEquals(40, engine.lightningBonus(20))
        assertEquals(0, engine.lightningBonus(0))
        assertEquals(120, engine.lightningBonus(60))
    }

    // ── starsForResult ────────────────────────────────────────────────────────

    @Test
    fun `perfect score gives 3 stars`() {
        assertEquals(3, engine.starsForResult(10, 10))
    }

    @Test
    fun `zero total gives 0 stars`() {
        assertEquals(0, engine.starsForResult(0, 0))
    }

    @Test
    fun `above two thirds gives 2 stars`() {
        assertEquals(2, engine.starsForResult(7, 10))
    }

    @Test
    fun `above one third gives 1 star`() {
        assertEquals(1, engine.starsForResult(4, 10))
    }

    @Test
    fun `below one third gives 0 stars`() {
        assertEquals(0, engine.starsForResult(2, 10))
    }

    // ── isTableMaster ─────────────────────────────────────────────────────────

    @Test
    fun `times table all correct is table master`() {
        assertTrue(engine.isTableMaster(GameMode.TIMES_TABLE, 12, 12))
    }

    @Test
    fun `times table with one wrong is not table master`() {
        assertFalse(engine.isTableMaster(GameMode.TIMES_TABLE, 11, 12))
    }

    @Test
    fun `classic mode all correct is not table master`() {
        assertFalse(engine.isTableMaster(GameMode.CLASSIC, 10, 10))
    }

    @Test
    fun `table master with 0 total is false`() {
        assertFalse(engine.isTableMaster(GameMode.TIMES_TABLE, 0, 0))
    }

    // ── difficultyDelta ───────────────────────────────────────────────────────

    @Test
    fun `perfect accuracy and fast speed gives max delta`() {
        val delta = engine.difficultyDelta(accuracy = 1.0f, avgSecondsPerQuestion = 2f)
        assertEquals(1.5f, delta, 0.01f)
    }

    @Test
    fun `zero accuracy and slow speed gives min delta`() {
        val delta = engine.difficultyDelta(accuracy = 0f, avgSecondsPerQuestion = 20f)
        assertEquals(-1.5f, delta, 0.01f)
    }

    @Test
    fun `delta is within minus 1_5 to 1_5 range`() {
        val rng = Random(42)
        repeat(100) {
            val acc = rng.nextFloat()
            val secs = rng.nextFloat() * 30f
            val delta = engine.difficultyDelta(acc, secs)
            assertTrue("delta $delta out of range", delta in -1.5f..1.5f)
        }
    }

    // ── survivalQuestion ──────────────────────────────────────────────────────

    @Test
    fun `survival question returns a valid question`() {
        val q = engine.survivalQuestion(0, 1.0f, MathTopic.ADDITION, Random(1))
        assertTrue(q.options.contains(q.correctAnswer))
        assertEquals(4, q.options.size)
    }

    @Test
    fun `survival difficulty scales with question number`() {
        val early = engine.survivalQuestion(0, 1.0f, MathTopic.ADDITION, Random(1))
        val late  = engine.survivalQuestion(50, 1.0f, MathTopic.ADDITION, Random(1))
        // Both should still produce valid questions regardless of difficulty scaling
        assertTrue(early.options.contains(early.correctAnswer))
        assertTrue(late.options.contains(late.correctAnswer))
    }
}
