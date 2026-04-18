package no.morromatte.app.model

/**
 * LK20 – Læreplan i matematikk 1.–7. trinn (MAT01-05)
 *
 * Hvert klassetrinn har et sett med kapitler (CurriculumChapter) som
 * tilsvarer konkrete kompetansemål fra læreplanen.
 *
 * Et kapittel er "bestått" når barnet svarer riktig på [requiredCorrect]
 * av [questionsPerSession] oppgaver i én økt.
 * Et trinn er "fullført" (★) når alle kapitler er bestått.
 *
 * Vanskelighetsgrad [difficulty] er en Float (1.0–10.0) som mates
 * direkte inn i QuestionGenerator.forLevel() — slik at oppgavene
 * matematisk sett matcher hva LK20 forventer på hvert trinn.
 */

data class CurriculumChapter(
    val id: String,
    val title: String,
    val competencyGoal: String,       // Eksakt tekst fra LK20
    val topic: MathTopic,
    val difficulty: Float,            // Mates til QuestionGenerator.forLevel()
    val questionsPerSession: Int = 10,
    val requiredCorrect: Int = 8      // 80 % for godkjent
)

data class CurriculumGrade(
    val grade: Int,                   // 1–7
    val displayName: String,
    val emoji: String,
    val chapters: List<CurriculumChapter>
)

/**
 * Hele LK20-pensum for 1.–7. trinn, strukturert som spillkapitler.
 *
 * Kilde: Udir.no – MAT01-05, kompetansemål etter 2., 4. og 7. trinn.
 * Mellomliggende trinn (1, 3, 5, 6) er brutt ned fra de offisielle
 * kompetansemålene til alderspassende delmål.
 */
object CurriculumPlan {

    val grades: List<CurriculumGrade> = listOf(

        // ── 1. TRINN ────────────────────────────────────────────────────────
        CurriculumGrade(
            grade = 1, displayName = "1. trinn", emoji = "🌱",
            chapters = listOf(
                CurriculumChapter(
                    id = "1_tell10",
                    title = "Telle til 10",
                    competencyGoal = "Telle til 20, dele opp og bygge mengder opp til 10 " +
                            "(LK20: etter 2. trinn – tallforståelse)",
                    topic = MathTopic.ADDITION,
                    difficulty = 1.0f,
                    questionsPerSession = 8, requiredCorrect = 6
                ),
                CurriculumChapter(
                    id = "1_add10",
                    title = "Addisjon til 10",
                    competencyGoal = "Utforske og bruke regnestrategier for addisjon " +
                            "(LK20: etter 2. trinn)",
                    topic = MathTopic.ADDITION,
                    difficulty = 1.2f
                ),
                CurriculumChapter(
                    id = "1_sub10",
                    title = "Subtraksjon til 10",
                    competencyGoal = "Utforske og bruke regnestrategier for subtraksjon " +
                            "(LK20: etter 2. trinn)",
                    topic = MathTopic.SUBTRACTION,
                    difficulty = 1.2f
                )
            )
        ),

        // ── 2. TRINN ────────────────────────────────────────────────────────
        CurriculumGrade(
            grade = 2, displayName = "2. trinn", emoji = "🌿",
            chapters = listOf(
                CurriculumChapter(
                    id = "2_tell100",
                    title = "Telle og tallforståelse til 100",
                    competencyGoal = "Telle til 100 og bruke tallinja til beregning " +
                            "(LK20: etter 2. trinn – tallforståelse)",
                    topic = MathTopic.ADDITION,
                    difficulty = 1.5f
                ),
                CurriculumChapter(
                    id = "2_add20",
                    title = "Addisjon til 20",
                    competencyGoal = "Bruke regnestrategier for addisjon og subtraksjon " +
                            "inntil 20 (LK20: etter 2. trinn)",
                    topic = MathTopic.ADDITION,
                    difficulty = 1.8f
                ),
                CurriculumChapter(
                    id = "2_sub20",
                    title = "Subtraksjon til 20",
                    competencyGoal = "Bruke regnestrategier for subtraksjon inntil 20 " +
                            "(LK20: etter 2. trinn)",
                    topic = MathTopic.SUBTRACTION,
                    difficulty = 1.8f
                ),
                CurriculumChapter(
                    id = "2_mul2",
                    title = "2-gangen",
                    competencyGoal = "Utforske multiplikasjon gjennom dobling og gjentatt addisjon " +
                            "(LK20: etter 2. trinn – grunnleggende multiplikasjon)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 2.0f
                )
            )
        ),

        // ── 3. TRINN ────────────────────────────────────────────────────────
        CurriculumGrade(
            grade = 3, displayName = "3. trinn", emoji = "🌳",
            chapters = listOf(
                CurriculumChapter(
                    id = "3_add100",
                    title = "Addisjon og subtraksjon til 100",
                    competencyGoal = "Bruke regnestrategier og hoderegning for addisjon og " +
                            "subtraksjon (LK20: etter 4. trinn)",
                    topic = MathTopic.ADDITION,
                    difficulty = 2.5f
                ),
                CurriculumChapter(
                    id = "3_sub100",
                    title = "Subtraksjon til 100",
                    competencyGoal = "Bruke hoderegning og skriftlige strategier for subtraksjon " +
                            "(LK20: etter 4. trinn)",
                    topic = MathTopic.SUBTRACTION,
                    difficulty = 2.5f
                ),
                CurriculumChapter(
                    id = "3_mul3",
                    title = "3-gangen",
                    competencyGoal = "Utforske og bruke gangetabellene " +
                            "(LK20: etter 4. trinn – multiplikasjon og divisjon)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 2.8f
                ),
                CurriculumChapter(
                    id = "3_mul4",
                    title = "4-gangen",
                    competencyGoal = "Bruke gangetabellene for 2, 3 og 4 " +
                            "(LK20: etter 4. trinn)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 3.0f
                )
            )
        ),

        // ── 4. TRINN ────────────────────────────────────────────────────────
        CurriculumGrade(
            grade = 4, displayName = "4. trinn", emoji = "🌲",
            chapters = listOf(
                CurriculumChapter(
                    id = "4_add1000",
                    title = "Addisjon og subtraksjon til 1000",
                    competencyGoal = "Utforske og bruke regnestrategier og hoderegning for " +
                            "store tall (LK20: etter 4. trinn)",
                    topic = MathTopic.ADDITION,
                    difficulty = 3.5f
                ),
                CurriculumChapter(
                    id = "4_mul5",
                    title = "5-gangen",
                    competencyGoal = "Bruke gangetabellene for 5 " +
                            "(LK20: etter 4. trinn – multiplikasjon)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 3.5f
                ),
                CurriculumChapter(
                    id = "4_mul6",
                    title = "6-gangen",
                    competencyGoal = "Bruke gangetabellene for 6 " +
                            "(LK20: etter 4. trinn)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 4.0f
                ),
                CurriculumChapter(
                    id = "4_mixed",
                    title = "Blandet regning",
                    competencyGoal = "Løse sammensatte oppgaver med addisjon, subtraksjon og " +
                            "multiplikasjon (LK20: etter 4. trinn – problemløsning)",
                    topic = MathTopic.MIXED,
                    difficulty = 4.0f
                )
            )
        ),

        // ── 5. TRINN ────────────────────────────────────────────────────────
        CurriculumGrade(
            grade = 5, displayName = "5. trinn", emoji = "🎋",
            chapters = listOf(
                CurriculumChapter(
                    id = "5_mul7",
                    title = "7-gangen",
                    competencyGoal = "Velge og bruke egne strategier for multiplikasjon " +
                            "(LK20: etter 7. trinn)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 4.5f
                ),
                CurriculumChapter(
                    id = "5_mul8",
                    title = "8-gangen",
                    competencyGoal = "Velge og bruke egne strategier for multiplikasjon " +
                            "(LK20: etter 7. trinn)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 5.0f
                ),
                CurriculumChapter(
                    id = "5_mul9",
                    title = "9-gangen",
                    competencyGoal = "Velge og bruke egne strategier for multiplikasjon " +
                            "(LK20: etter 7. trinn)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 5.0f
                ),
                CurriculumChapter(
                    id = "5_mixed_adv",
                    title = "Sammensatt regning",
                    competencyGoal = "Løse sammensatte problemer med de fire regneartene " +
                            "(LK20: etter 7. trinn – problemløsning)",
                    topic = MathTopic.MIXED,
                    difficulty = 5.5f
                )
            )
        ),

        // ── 6. TRINN ────────────────────────────────────────────────────────
        CurriculumGrade(
            grade = 6, displayName = "6. trinn", emoji = "🏔️",
            chapters = listOf(
                CurriculumChapter(
                    id = "6_mul_all",
                    title = "Alle gangetabeller",
                    competencyGoal = "Beherske gangetabellene og bruke dem i beregninger " +
                            "(LK20: etter 7. trinn)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 6.0f
                ),
                CurriculumChapter(
                    id = "6_add_large",
                    title = "Store tall – addisjon",
                    competencyGoal = "Utforske og bruke hoderegning og skriftlige strategier " +
                            "for store tall (LK20: etter 7. trinn)",
                    topic = MathTopic.ADDITION,
                    difficulty = 6.0f
                ),
                CurriculumChapter(
                    id = "6_sub_large",
                    title = "Store tall – subtraksjon",
                    competencyGoal = "Bruke hoderegning og skriftlige strategier for " +
                            "subtraksjon av store tall (LK20: etter 7. trinn)",
                    topic = MathTopic.SUBTRACTION,
                    difficulty = 6.0f
                ),
                CurriculumChapter(
                    id = "6_mixed_master",
                    title = "Mestre alle regnearter",
                    competencyGoal = "Velge hensiktsmessige regnestrategier og løse varierte " +
                            "oppgaver (LK20: etter 7. trinn – problemløsning)",
                    topic = MathTopic.MIXED,
                    difficulty = 6.5f
                )
            )
        ),

        // ── 7. TRINN ────────────────────────────────────────────────────────
        CurriculumGrade(
            grade = 7, displayName = "7. trinn", emoji = "🏆",
            chapters = listOf(
                CurriculumChapter(
                    id = "7_speed_add",
                    title = "Lynrask addisjon",
                    competencyGoal = "Bruke hoderegning og effektive regnestrategier " +
                            "(LK20: etter 7. trinn – tall og algebra)",
                    topic = MathTopic.ADDITION,
                    difficulty = 7.5f
                ),
                CurriculumChapter(
                    id = "7_speed_sub",
                    title = "Lynrask subtraksjon",
                    competencyGoal = "Bruke hoderegning og effektive regnestrategier " +
                            "(LK20: etter 7. trinn)",
                    topic = MathTopic.SUBTRACTION,
                    difficulty = 7.5f
                ),
                CurriculumChapter(
                    id = "7_speed_mul",
                    title = "Lynrask multiplikasjon",
                    competencyGoal = "Beherske multiplikasjon og bruke den i praktiske situasjoner " +
                            "(LK20: etter 7. trinn)",
                    topic = MathTopic.MULTIPLICATION,
                    difficulty = 8.0f
                ),
                CurriculumChapter(
                    id = "7_grandmaster",
                    title = "Mattegrandmester",
                    competencyGoal = "Løse varierte og sammensatte matematikkoppgaver med " +
                            "sikkerhet (LK20: etter 7. trinn – alle kompetanseområder)",
                    topic = MathTopic.MIXED,
                    difficulty = 8.5f
                )
            )
        )
    )

    /** Slår opp et kapittel på tvers av alle trinn via ID. */
    fun findChapter(chapterId: String): CurriculumChapter? =
        grades.flatMap { it.chapters }.find { it.id == chapterId }
}
