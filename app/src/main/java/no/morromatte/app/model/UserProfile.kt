package no.morromatte.app.model

data class UserProfile(
    val id: String,
    val name: String,
    val emoji: String,
    val grade: Int = 1    // Klassetrinn 1–7, brukes til å låse opp pensum-trinn
)
