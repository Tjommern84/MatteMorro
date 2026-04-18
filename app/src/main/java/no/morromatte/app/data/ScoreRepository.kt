package no.morromatte.app.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

private val Context.scoreDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "matte_scores")

private const val TAG = "ScoreRepository"

data class ScoreData(
    val totalScore: Int = 0,
    val bestClassic: Int = 0,
    val lightningHighscore: Int = 0,
    val survivalHighscore: Int = 0,
    val streak: Int = 0,
    val gamesPlayed: Int = 0,
    val unlockedTables: Set<Int> = setOf(2)
)

class ScoreRepository(private val context: Context) {

    private val _userId = MutableStateFlow("default")

    fun setActiveUser(userId: String) { _userId.value = userId }

    private fun kTotal()     = intPreferencesKey("${_userId.value}_total")
    private fun kClassic()   = intPreferencesKey("${_userId.value}_best_classic")
    private fun kLightning() = intPreferencesKey("${_userId.value}_lightning_hs")
    private fun kSurvival()  = intPreferencesKey("${_userId.value}_survival_hs")
    private fun kStreak()    = intPreferencesKey("${_userId.value}_streak")
    private fun kGames()     = intPreferencesKey("${_userId.value}_games")
    private fun kTables()    = stringSetPreferencesKey("${_userId.value}_tables")

    val scoreData: Flow<ScoreData> = _userId.flatMapLatest { uid ->
        context.scoreDataStore.data
            .catch { e ->
                Log.e(TAG, "DataStore read error for user $uid", e)
                emit(androidx.datastore.preferences.core.emptyPreferences())
            }
            .map { p ->
                ScoreData(
                    totalScore         = p[intPreferencesKey("${uid}_total")] ?: 0,
                    bestClassic        = p[intPreferencesKey("${uid}_best_classic")] ?: 0,
                    lightningHighscore = p[intPreferencesKey("${uid}_lightning_hs")] ?: 0,
                    survivalHighscore  = p[intPreferencesKey("${uid}_survival_hs")] ?: 0,
                    streak             = p[intPreferencesKey("${uid}_streak")] ?: 0,
                    gamesPlayed        = p[intPreferencesKey("${uid}_games")] ?: 0,
                    unlockedTables     = (p[stringSetPreferencesKey("${uid}_tables")] ?: setOf("2"))
                        .mapNotNull { it.toIntOrNull() }.toSet()
                )
            }
    }

    suspend fun saveClassicResult(score: Int, allCorrect: Boolean) = runCatching {
        context.scoreDataStore.edit { p ->
            p[kTotal()]   = (p[kTotal()] ?: 0) + score
            p[kClassic()] = maxOf(p[kClassic()] ?: 0, score)
            p[kGames()]   = (p[kGames()] ?: 0) + 1
            p[kStreak()]  = if (allCorrect) (p[kStreak()] ?: 0) + 1 else 0
        }
    }.onFailure { Log.e(TAG, "Failed to save classic result", it) }

    suspend fun saveLightningResult(score: Int) = runCatching {
        context.scoreDataStore.edit { p ->
            p[kTotal()]     = (p[kTotal()] ?: 0) + score
            p[kLightning()] = maxOf(p[kLightning()] ?: 0, score)
            p[kGames()]     = (p[kGames()] ?: 0) + 1
        }
    }.onFailure { Log.e(TAG, "Failed to save lightning result", it) }

    suspend fun saveSurvivalResult(score: Int) = runCatching {
        context.scoreDataStore.edit { p ->
            p[kTotal()]    = (p[kTotal()] ?: 0) + score
            p[kSurvival()] = maxOf(p[kSurvival()] ?: 0, score)
            p[kGames()]    = (p[kGames()] ?: 0) + 1
        }
    }.onFailure { Log.e(TAG, "Failed to save survival result", it) }

    suspend fun saveGenericResult(score: Int) = runCatching {
        context.scoreDataStore.edit { p ->
            p[kTotal()] = (p[kTotal()] ?: 0) + score
            p[kGames()] = (p[kGames()] ?: 0) + 1
        }
    }.onFailure { Log.e(TAG, "Failed to save generic result", it) }

    suspend fun unlockTable(table: Int) = runCatching {
        context.scoreDataStore.edit { p ->
            val current = (p[kTables()] ?: setOf("2")).toMutableSet()
            current.add(table.toString())
            p[kTables()] = current
        }
    }.onFailure { Log.e(TAG, "Failed to unlock table $table", it) }
}
