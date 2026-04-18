package no.morromatte.app

import no.morromatte.app.model.MathTopic
import no.morromatte.app.util.QuestionGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuestionGeneratorTest {

    // ── forLevel ──────────────────────────────────────────────────────────────

    @Test
    fun `forLevel returns question with correct answer in options`() {
        repeat(50) {
            val q = QuestionGenerator.forLevel(3.0f, MathTopic.MIXED, Random(it.toLong()))
            assertTrue("Correct answer not in options: ${q.correctAnswer} / ${q.options}",
                q.options.contains(q.correctAnswer))
        }
    }

    @Test
    fun `forLevel always returns 4 options`() {
        repeat(20) {
            val q = QuestionGenerator.forLevel(5.0f, MathTopic.ADDITION, Random(it.toLong()))
            assertEquals(4, q.options.size)
        }
    }

    @Test
    fun `forLevel options are unique`() {
        repeat(20) {
            val q = QuestionGenerator.forLevel(2.0f, MathTopic.SUBTRACTION, Random(it.toLong()))
            assertEquals(q.options.size, q.options.toSet().size)
        }
    }

    // ── forTable ──────────────────────────────────────────────────────────────

    @Test
    fun `forTable returns 12 questions`() {
        val qs = QuestionGenerator.forTable(5)
        assertEquals(12, qs.size)
    }

    @Test
    fun `forTable questions have correct answers`() {
        val table = 7
        val qs = QuestionGenerator.forTable(table)
        qs.forEach { q ->
            assertTrue("${q.id} not a multiple of $table", q.correctAnswer % table == 0)
        }
    }

    @Test
    fun `forTable options always contain correct answer`() {
        QuestionGenerator.forTable(3).forEach { q ->
            assertTrue(q.options.contains(q.correctAnswer))
        }
    }

    // ── fromId ────────────────────────────────────────────────────────────────

    @Test
    fun `fromId parses ADD question`() {
        val q = QuestionGenerator.fromId("ADD_5_3")
        assertNotNull(q)
        assertEquals(8, q!!.correctAnswer)
        assertEquals("ADD_5_3", q.id)
    }

    @Test
    fun `fromId parses SUB question`() {
        val q = QuestionGenerator.fromId("SUB_10_4")
        assertNotNull(q)
        assertEquals(6, q!!.correctAnswer)
    }

    @Test
    fun `fromId parses MUL question`() {
        val q = QuestionGenerator.fromId("MUL_6_7")
        assertNotNull(q)
        assertEquals(42, q!!.correctAnswer)
    }

    @Test
    fun `fromId returns null for unknown prefix`() {
        assertNull(QuestionGenerator.fromId("DIV_10_2"))
    }

    @Test
    fun `fromId returns null for malformed id`() {
        assertNull(QuestionGenerator.fromId("ADD_5"))
        assertNull(QuestionGenerator.fromId(""))
        assertNull(QuestionGenerator.fromId("ADD_x_y"))
    }

    // ── levelToParams ─────────────────────────────────────────────────────────

    @Test
    fun `low levels exclude multiplication`() {
        val params = QuestionGenerator.levelToParams(1.0f)
        assertTrue(!params.includeMul)
    }

    @Test
    fun `high levels include multiplication`() {
        val params = QuestionGenerator.levelToParams(8.0f)
        assertTrue(params.includeMul)
    }

    // ── generateManyForLevel ──────────────────────────────────────────────────

    @Test
    fun `generateManyForLevel returns correct count`() {
        val qs = QuestionGenerator.generateManyForLevel(15, 4.0f, MathTopic.MIXED)
        assertEquals(15, qs.size)
    }

    // ── forDaily ─────────────────────────────────────────────────────────────

    @Test
    fun `forDaily is deterministic for same seed`() {
        val seed = 20240101L
        val q1 = QuestionGenerator.forDaily(seed)
        val q2 = QuestionGenerator.forDaily(seed)
        assertEquals(q1.map { it.id }, q2.map { it.id })
    }

    @Test
    fun `forDaily returns 10 questions by default`() {
        assertEquals(10, QuestionGenerator.forDaily(12345L).size)
    }
}
