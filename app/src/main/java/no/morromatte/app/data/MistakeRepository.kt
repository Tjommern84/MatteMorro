package no.morromatte.app.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

private val Context.mistakeDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "matte_mistakes")

private const val TAG = "MistakeRepository"

class MistakeRepository(private val context: Context) {

    private val _userId = MutableStateFlow("default")

    fun setActiveUser(userId: String) {
        _userId.value = userId
    }

    private fun mistakeKey() = stringPreferencesKey("${_userId.value}_mistakes")

    val mistakes: Flow<Map<String, Int>> = _userId.flatMapLatest { uid ->
        context.mistakeDataStore.data
            .catch { e ->
                Log.e(TAG, "DataStore read error for user $uid", e)
                emit(emptyPreferences())
            }
            .map { p ->
                deserialize(p[stringPreferencesKey("${uid}_mistakes")] ?: "")
            }
    }

    val mistakeIds: Flow<List<String>> = mistakes.map { it.keys.toList() }

    suspend fun recordMistake(questionId: String) = runCatching {
        context.mistakeDataStore.edit { p ->
            val key = mistakeKey()
            val m = deserialize(p[key] ?: "").toMutableMap()
            if (!m.containsKey(questionId)) m[questionId] = 0
            p[key] = serialize(m)
        }
    }.onFailure { Log.e(TAG, "Failed to record mistake for $questionId", it) }

    suspend fun recordCorrectInTraining(questionId: String): Boolean {
        var removed = false
        runCatching {
            context.mistakeDataStore.edit { p ->
                val key = mistakeKey()
                val m = deserialize(p[key] ?: "").toMutableMap()
                val newCount = (m[questionId] ?: 0) + 1
                if (newCount >= 3) { m.remove(questionId); removed = true }
                else m[questionId] = newCount
                p[key] = serialize(m)
            }
        }.onFailure { Log.e(TAG, "Failed to record correct training for $questionId", it) }
        return removed
    }

    suspend fun resetConsecutive(questionId: String) = runCatching {
        context.mistakeDataStore.edit { p ->
            val key = mistakeKey()
            val m = deserialize(p[key] ?: "").toMutableMap()
            if (m.containsKey(questionId)) { m[questionId] = 0; p[key] = serialize(m) }
        }
    }.onFailure { Log.e(TAG, "Failed to reset consecutive for $questionId", it) }

    suspend fun getMistakeCount(): Int = runCatching {
        context.mistakeDataStore.data.first().let {
            deserialize(it[mistakeKey()] ?: "").size
        }
    }.getOrElse { e ->
        Log.e(TAG, "Failed to get mistake count", e)
        0
    }

    private fun serialize(map: Map<String, Int>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun deserialize(s: String): Map<String, Int> {
        if (s.isBlank()) return emptyMap()
        return s.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
        }.toMap()
    }
}
