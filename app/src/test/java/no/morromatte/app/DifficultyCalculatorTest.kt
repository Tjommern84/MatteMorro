package no.morromatte.app

import no.morromatte.app.data.DifficultyRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DifficultyCalculatorTest {

    private fun delta(accuracy: Float, secs: Float) =
        DifficultyRepository.calculateDelta(accuracy, secs)

    // ── Boundary values ───────────────────────────────────────────────────────

    @Test
    fun `perfect performance gives max delta`() {
        assertEquals(1.5f, delta(1.0f, 2f), 0.01f)
    }

    @Test
    fun `zero performance gives min delta`() {
        assertEquals(-1.5f, delta(0f, 20f), 0.01f)
    }

    @Test
    fun `delta is clamped to -1_5 to 1_5`() {
        val rng = Random(99)
        repeat(200) {
            val acc  = rng.nextFloat()
            val secs = rng.nextFloat() * 60f
            val d = delta(acc, secs)
            assertTrue("delta $d out of bounds", d >= -1.5f && d <= 1.5f)
        }
    }

    // ── Speed tiers ───────────────────────────────────────────────────────────

    @Test
    fun `fastest speed tier increases score`() {
        val fast = delta(0.8f, 1f)
        val slow = delta(0.8f, 15f)
        assertTrue("fast ($fast) should be > slow ($slow)", fast > slow)
    }

    @Test
    fun `accuracy 60 pct and medium speed is near 0`() {
        // performance ≈ 0.6*0.6 + 0.6*0.4 = 0.6, delta = (0.6-0.5)*3 = 0.3
        val d = delta(0.6f, 6f)
        assertTrue("expected ~0.3, got $d", d in 0.1f..0.5f)
    }

    // ── levelLabel ────────────────────────────────────────────────────────────

    @Test
    fun `level 1 is Nybegynner`() {
        assertTrue(DifficultyRepository.levelLabel(1.0f).contains("Nybegynner"))
    }

    @Test
    fun `level 10 is Mattekonge`() {
        assertTrue(DifficultyRepository.levelLabel(10.0f).contains("Mattekonge"))
    }

    @Test
    fun `level labels cover all tiers`() {
        val labels = listOf(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f, 10f)
            .map { DifficultyRepository.levelLabel(it) }
        assertEquals(10, labels.size)
        // all distinct
        assertEquals(10, labels.toSet().size)
    }
}
