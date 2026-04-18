package no.morromatte.app.model

/**
 * id encodes the question parameters for mistake tracking.
 * Format: "ADD_5_7", "SUB_12_4", "MUL_7_8"
 */
data class Question(
    val id: String,
    val questionText: String,
    val correctAnswer: Int,
    val options: List<Int>,
    val hint: String,
    val difficulty: Int = 1   // 1–5, used for survival difficulty progression
)
