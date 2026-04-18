package no.morromatte.app.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

private val Context.diffDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "matte_difficulty")

private const val TAG = "DifficultyRepository"

data class DifficultyData(
    val level: Float = 1.0f,          // 1.0 – 10.0
    val roundsCompleted: Int = 0,
    val lastDelta: Float = 0f         // sist endring (for ResultScreen)
)

class DifficultyRepository(private val context: Context) {

    private val _userId = MutableStateFlow("default")

    fun setActiveUser(userId: String) {
        _userId.value = userId
    }

    private fun kLevel()  = floatPreferencesKey("${_userId.value}_level")
    private fun kRounds() = intPreferencesKey("${_userId.value}_rounds")
    private fun kDelta()  = floatPreferencesKey("${_userId.value}_last_delta")

    val difficultyData: Flow<DifficultyData> = _userId.flatMapLatest { uid ->
        context.diffDataStore.data
            .catch { e ->
                Log.e(TAG, "DataStore read error for user $uid", e)
                emit(emptyPreferences())
            }
            .map { p ->
                DifficultyData(
                    level           = p[floatPreferencesKey("${uid}_level")] ?: 1.0f,
                    roundsCompleted = p[intPreferencesKey("${uid}_rounds")] ?: 0,
                    lastDelta       = p[floatPreferencesKey("${uid}_last_delta")] ?: 0f
                )
            }
    }

    suspend fun updateAfterRound(accuracy: Float, avgSecondsPerQuestion: Float) = runCatching {
        val delta = calculateDelta(accuracy, avgSecondsPerQuestion)
        context.diffDataStore.edit { p ->
            val current  = p[kLevel()] ?: 1.0f
            p[kLevel()]  = (current + delta).coerceIn(1.0f, 10.0f)
            p[kRounds()] = (p[kRounds()] ?: 0) + 1
            p[kDelta()]  = delta
        }
    }.onFailure { Log.e(TAG, "Failed to update difficulty after round", it) }

    suspend fun decreaseLevel(by: Float = 1.5f) = runCatching {
        context.diffDataStore.edit { p ->
            val current = p[kLevel()] ?: 1.0f
            p[kLevel()] = (current - by).coerceAtLeast(1.0f)
            p[kDelta()] = -by
        }
    }.onFailure { Log.e(TAG, "Failed to decrease difficulty level", it) }

    suspend fun increaseLevel(by: Float = 1.5f) = runCatching {
        context.diffDataStore.edit { p ->
            val current = p[kLevel()] ?: 1.0f
            p[kLevel()] = (current + by).coerceAtMost(10.0f)
            p[kDelta()] = by
        }
    }.onFailure { Log.e(TAG, "Failed to increase difficulty level", it) }

    // ── Beregning ─────────────────────────────────────────────────────────────

    companion object {
        fun calculateDelta(accuracy: Float, avgSecondsPerQuestion: Float): Float {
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

        fun levelLabel(level: Float): String = when {
            level < 2f  -> "Nybegynner ⭐"
            level < 3f  -> "Lærling ⭐⭐"
            level < 4f  -> "Øvende ⭐⭐⭐"
            level < 5f  -> "Dyktig 🌟"
            level < 6f  -> "Flink 🌟🌟"
            level < 7f  -> "Ekspert 🏆"
            level < 8f  -> "Mester 🏆🏆"
            level < 9f  -> "Legende 🔥"
            level < 10f -> "Superstjerne 🔥🔥"
            else        -> "Mattekonge! 👑"
        }

        fun levelColor(level: Float): androidx.compose.ui.graphics.Color = when {
            level < 3f  -> androidx.compose.ui.graphics.Color(0xFF66BB6A)
            level < 5f  -> androidx.compose.ui.graphics.Color(0xFFFFD600)
            level < 7f  -> androidx.compose.ui.graphics.Color(0xFFFF7043)
            else        -> androidx.compose.ui.graphics.Color(0xFFEF5350)
        }
    }
}
