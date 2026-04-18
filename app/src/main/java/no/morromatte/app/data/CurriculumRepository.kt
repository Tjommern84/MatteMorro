package no.morromatte.app.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import no.morromatte.app.model.CurriculumPlan

private val Context.curriculumDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "matte_curriculum")

private const val TAG = "CurriculumRepository"

/**
 * Lagrer fremdrift per bruker for hvert LK20-kapittel.
 *
 * Nøkkelformat:
 *   "{userId}_passed"         → Set<String>  (beståtte kapittel-ID-er)
 *   "{userId}_grade_unlocked" → Int           (høyeste opplåste trinn, 1-basert)
 *   "{userId}_{chapterId}_bestScore" → Int    (beste poengsum i et kapittel)
 */
data class CurriculumProgress(
    val passedChapterIds: Set<String> = emptySet(),
    val highestUnlockedGrade: Int = 1,
    val bestScores: Map<String, Int> = emptyMap()
)

class CurriculumRepository(private val context: Context) {

    private val _userId = MutableStateFlow("default")

    fun setActiveUser(userId: String) { _userId.value = userId }

    private fun kPassed()   = stringSetPreferencesKey("${_userId.value}_passed")
    private fun kUnlocked() = intPreferencesKey("${_userId.value}_grade_unlocked")
    private fun kScore(chapterId: String) =
        intPreferencesKey("${_userId.value}_${chapterId}_best")

    val progress: Flow<CurriculumProgress> = _userId.flatMapLatest { uid ->
        context.curriculumDataStore.data
            .catch { e ->
                Log.e(TAG, "DataStore read error for user $uid", e)
                emit(emptyPreferences())
            }
            .map { p ->
                val passed = p[stringSetPreferencesKey("${uid}_passed")] ?: emptySet()
                val unlocked = p[intPreferencesKey("${uid}_grade_unlocked")] ?: 1
                // Bygg best-scores map for alle kjente kapitler
                val scores = CurriculumPlan.grades
                    .flatMap { it.chapters }
                    .mapNotNull { ch ->
                        val score = p[intPreferencesKey("${uid}_${ch.id}_best")]
                        if (score != null) ch.id to score else null
                    }.toMap()
                CurriculumProgress(passed, unlocked, scores)
            }
    }

    /**
     * Registrerer en bestått kapittel-økt.
     * Låser automatisk opp neste trinn når alle kapitler i inneværende trinn er bestått.
     *
     * @return true hvis et nytt trinn ble låst opp
     */
    suspend fun recordChapterPassed(chapterId: String, score: Int): Boolean {
        var gradeUnlocked = false
        runCatching {
            context.curriculumDataStore.edit { p ->
                // Oppdater beståtte kapitler
                val passed = (p[kPassed()] ?: emptySet()).toMutableSet()
                passed.add(chapterId)
                p[kPassed()] = passed

                // Oppdater beste poengsum
                val currentBest = p[kScore(chapterId)] ?: 0
                if (score > currentBest) p[kScore(chapterId)] = score

                // Sjekk om hele trinnet er fullført
                val currentUnlocked = p[kUnlocked()] ?: 1
                val currentGrade = CurriculumPlan.grades
                    .find { grade -> grade.chapters.any { it.id == chapterId } }

                if (currentGrade != null) {
                    val allInGradePassed = currentGrade.chapters.all { it.id in passed }
                    if (allInGradePassed && currentGrade.grade >= currentUnlocked) {
                        val nextGrade = currentGrade.grade + 1
                        if (nextGrade <= CurriculumPlan.grades.size) {
                            p[kUnlocked()] = nextGrade
                            gradeUnlocked = true
                        }
                    }
                }
            }
        }.onFailure { Log.e(TAG, "Failed to record chapter passed: $chapterId", it) }
        return gradeUnlocked
    }

    /** Henter beste poengsum for et bestemt kapittel. */
    suspend fun getBestScore(chapterId: String): Int = runCatching {
        context.curriculumDataStore.data.first()[kScore(chapterId)] ?: 0
    }.getOrElse { e ->
        Log.e(TAG, "Failed to get best score for $chapterId", e)
        0
    }

    /** Sjekker om et bestemt kapittel er bestått. */
    suspend fun isChapterPassed(chapterId: String): Boolean = runCatching {
        val passed = context.curriculumDataStore.data.first()[kPassed()] ?: emptySet()
        chapterId in passed
    }.getOrElse { false }

    /**
     * Låser opp alle trinn opp til og med [grade] for aktiv bruker.
     * Kalles én gang når en ny profil opprettes med kjent klassetrinn,
     * eller når en eksisterende bruker logger inn for første gang med et satt trinn.
     *
     * Påvirker kun [highestUnlockedGrade] — beståtte kapitler endres ikke.
     * Er idempotent: kaller man den flere ganger med samme trinn skjer ingenting nytt.
     */
    suspend fun initForGrade(grade: Int) = runCatching {
        context.curriculumDataStore.edit { p ->
            val current = p[kUnlocked()] ?: 1
            if (grade > current) p[kUnlocked()] = grade
        }
    }.onFailure { Log.e(TAG, "Failed to init curriculum for grade $grade", it) }
}
