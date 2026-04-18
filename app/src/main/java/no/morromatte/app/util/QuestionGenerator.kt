package no.morromatte.app.util

import no.morromatte.app.model.MathTopic
import no.morromatte.app.model.Question
import kotlin.random.Random

object QuestionGenerator {

    // ── Nivåbasert generering (1.0–10.0) ─────────────────────────────────────

    /**
     * Genererer ett spørsmål basert på flytende nivå (1.0–10.0).
     * Nivå bestemmer tallområde og om ganging inkluderes.
     */
    fun forLevel(
        level: Float,
        topic: MathTopic = MathTopic.MIXED,
        rng: Random = Random.Default
    ): Question {
        val params = levelToParams(level)
        val effectiveTopic = when {
            topic != MathTopic.MIXED -> topic
            !params.includeMul -> if (rng.nextBoolean()) MathTopic.ADDITION else MathTopic.SUBTRACTION
            level < 4f -> when (rng.nextInt(3)) { 0, 1 -> if (rng.nextBoolean()) MathTopic.ADDITION else MathTopic.SUBTRACTION; else -> MathTopic.MULTIPLICATION }
            else -> when (rng.nextInt(3)) { 0 -> MathTopic.ADDITION; 1 -> MathTopic.SUBTRACTION; else -> MathTopic.MULTIPLICATION }
        }
        return when (effectiveTopic) {
            MathTopic.ADDITION       -> additionLvl(params, rng)
            MathTopic.SUBTRACTION    -> subtractionLvl(params, rng)
            MathTopic.MULTIPLICATION -> multiplicationLvl(params, rng)
            MathTopic.MIXED          -> additionLvl(params, rng)
        }
    }

    fun generateManyForLevel(
        count: Int,
        level: Float,
        topic: MathTopic = MathTopic.MIXED,
        rng: Random = Random.Default
    ): List<Question> = List(count) { forLevel(level, topic, rng) }

    data class LevelParams(val addSubMax: Int, val mulMaxFactor: Int, val includeMul: Boolean)

    fun levelToParams(level: Float): LevelParams = when {
        level < 2f  -> LevelParams(addSubMax = 10,  mulMaxFactor = 0,  includeMul = false)
        level < 3f  -> LevelParams(addSubMax = 15,  mulMaxFactor = 0,  includeMul = false)
        level < 4f  -> LevelParams(addSubMax = 20,  mulMaxFactor = 5,  includeMul = true)
        level < 6f  -> LevelParams(addSubMax = 20,  mulMaxFactor = 7,  includeMul = true)
        level < 8f  -> LevelParams(addSubMax = 20,  mulMaxFactor = 10, includeMul = true)
        else        -> LevelParams(addSubMax = 20,  mulMaxFactor = 10, includeMul = true)
    }

    private fun additionLvl(p: LevelParams, rng: Random): Question {
        val a = rng.nextInt(p.addSubMax) + 1
        val b = rng.nextInt(p.addSubMax - a + 1) + 1
        val ans = a + b
        return Question("ADD_${a}_$b", "$a + $b = ?", ans,
            makeOptions(ans, 0, p.addSubMax * 2, rng),
            "Tell frem: $a + $b = $ans")
    }

    private fun subtractionLvl(p: LevelParams, rng: Random): Question {
        val b = rng.nextInt(p.addSubMax / 2) + 1
        val a = rng.nextInt(p.addSubMax - b) + b + 1
        val ans = a - b
        return Question("SUB_${a}_$b", "$a − $b = ?", ans,
            makeOptions(ans, 0, p.addSubMax, rng),
            "Tell bakover: $a − $b = $ans")
    }

    private fun multiplicationLvl(p: LevelParams, rng: Random): Question {
        val a = rng.nextInt(p.mulMaxFactor) + 1
        val b = rng.nextInt(p.mulMaxFactor) + 1
        val ans = a * b
        return Question("MUL_${a}_$b", "$a × $b = ?", ans,
            makeOptions(ans, 1, p.mulMaxFactor * p.mulMaxFactor + 1, rng),
            "$a grupper med $b = $ans")
    }

    // ── Eksisterende metoder (bakoverkompatibilitet) ───────────────────────────

    fun generate(
        topic: MathTopic,
        difficulty: Int = 1,
        rng: Random = Random.Default
    ): Question = when (topic) {
        MathTopic.ADDITION -> addition(difficulty, rng)
        MathTopic.SUBTRACTION -> subtraction(difficulty, rng)
        MathTopic.MULTIPLICATION -> multiplication(difficulty, rng)
        MathTopic.MIXED -> when (rng.nextInt(3)) {
            0 -> addition(difficulty, rng)
            1 -> subtraction(difficulty, rng)
            else -> multiplication(difficulty, rng)
        }
    }

    fun generateMany(
        count: Int,
        topic: MathTopic,
        difficulty: Int = 1,
        rng: Random = Random.Default
    ): List<Question> = List(count) { generate(topic, difficulty, rng) }

    /** Generates all 12 multiplication questions for a chosen table (1–12). */
    fun forTable(table: Int): List<Question> =
        (1..12).map { m ->
            val answer = table * m
            Question(
                id = "MUL_${table}_$m",
                questionText = "$table × $m = ?",
                correctAnswer = answer,
                options = makeOptions(answer, 1, 144),
                hint = "Legg sammen $table grupper med $m. $table × $m = $answer",
                difficulty = (table / 3 + 1).coerceAtMost(5)
            )
        }.shuffled()

    /** Generates questions for the daily challenge with a fixed seed. */
    fun forDaily(seed: Long, count: Int = 10): List<Question> {
        val rng = Random(seed)
        return List(count) { generate(MathTopic.MIXED, difficulty = 2, rng = rng) }
    }

    /** Generates a survival question, difficulty scales with questionNumber. */
    fun forSurvival(questionNumber: Int, rng: Random = Random.Default): Question {
        val diff = (questionNumber / 5 + 1).coerceAtMost(5)
        val topic = when {
            diff <= 2 -> if (rng.nextBoolean()) MathTopic.ADDITION else MathTopic.SUBTRACTION
            else -> MathTopic.MIXED
        }
        return generate(topic, diff, rng)
    }

    /** Re-creates a Question from its encoded ID (for mistake training). */
    fun fromId(id: String): Question? {
        val parts = id.split("_")
        if (parts.size < 3) return null
        return try {
            val a = parts[1].toInt()
            val b = parts[2].toInt()
            when (parts[0]) {
                "ADD" -> {
                    val ans = a + b
                    Question(id, "$a + $b = ?", ans, makeOptions(ans, 0, 40),
                        "Tell frem: $a + $b = $ans")
                }
                "SUB" -> {
                    val ans = a - b
                    Question(id, "$a − $b = ?", ans, makeOptions(ans, 0, 20),
                        "Tell bakover: $a − $b = $ans")
                }
                "MUL" -> {
                    val ans = a * b
                    Question(id, "$a × $b = ?", ans, makeOptions(ans, 1, 144),
                        "$a grupper med $b = $ans")
                }
                else -> null
            }
        } catch (e: NumberFormatException) { null }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private fun addition(diff: Int, rng: Random): Question {
        val max = if (diff <= 2) 10 else 20
        val a = rng.nextInt(max) + 1
        val b = rng.nextInt(max - a + 1) + 1
        val ans = a + b
        return Question("ADD_${a}_$b", "$a + $b = ?", ans, makeOptions(ans, 0, 40, rng),
            "Tell frem fra $a og legg til $b. $a + $b = $ans", diff)
    }

    private fun subtraction(diff: Int, rng: Random): Question {
        val max = if (diff <= 2) 10 else 20
        val b = rng.nextInt(max / 2) + 1
        val a = rng.nextInt(max - b) + b + 1
        val ans = a - b
        return Question("SUB_${a}_$b", "$a − $b = ?", ans, makeOptions(ans, 0, 20, rng),
            "Tell bakover fra $a og trekk fra $b. $a − $b = $ans", diff)
    }

    private fun multiplication(diff: Int, rng: Random): Question {
        val maxF = when (diff) { 1, 2 -> 5; 3 -> 7; else -> 10 }
        val a = rng.nextInt(maxF) + 1
        val b = rng.nextInt(maxF) + 1
        val ans = a * b
        return Question("MUL_${a}_$b", "$a × $b = ?", ans, makeOptions(ans, 1, 100, rng),
            "$a grupper med $b: $a × $b = $ans", diff)
    }

    fun makeOptions(
        correct: Int,
        min: Int,
        max: Int,
        rng: Random = Random.Default
    ): List<Int> {
        val set = mutableSetOf(correct)
        val deltas = intArrayOf(1, -1, 2, -2, 3, -3, 5, -5, 4, -4, 10, -10)
        var i = 0
        while (set.size < 4) {
            val cand = (correct + deltas[i % deltas.size]).coerceIn(min, max)
            if (cand != correct) set.add(cand)
            i++
            if (i > 40) set.add(rng.nextInt(max - min + 1) + min)
        }
        return set.toList().shuffled(rng)
    }
}
