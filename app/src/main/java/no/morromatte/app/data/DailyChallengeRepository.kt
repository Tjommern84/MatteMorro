package no.morromatte.app.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dailyDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "matte_daily")

private const val TAG = "DailyChallengeRepository"

data class DailyData(
    val lastPlayedDate: String = "",
    val bestScoreToday: Int = 0,
    val dayStreak: Int = 0,
    val lastStreakDate: String = ""
)

class DailyChallengeRepository(private val context: Context) {

    private val _userId = MutableStateFlow("default")

    fun setActiveUser(userId: String) {
        _userId.value = userId
    }

    private fun kLastDate()   = stringPreferencesKey("${_userId.value}_last_date")
    private fun kBestToday()  = intPreferencesKey("${_userId.value}_best_today")
    private fun kStreak()     = intPreferencesKey("${_userId.value}_day_streak")
    private fun kLastStreak() = stringPreferencesKey("${_userId.value}_last_streak")

    val dailyData: Flow<DailyData> = _userId.flatMapLatest { uid ->
        context.dailyDataStore.data
            .catch { e ->
                Log.e(TAG, "DataStore read error for user $uid", e)
                emit(emptyPreferences())
            }
            .map { p ->
                DailyData(
                    lastPlayedDate = p[stringPreferencesKey("${uid}_last_date")] ?: "",
                    bestScoreToday = p[intPreferencesKey("${uid}_best_today")] ?: 0,
                    dayStreak      = p[intPreferencesKey("${uid}_day_streak")] ?: 0,
                    lastStreakDate  = p[stringPreferencesKey("${uid}_last_streak")] ?: ""
                )
            }
    }

    fun todaySeed(): Long {
        val d = LocalDate.now()
        return d.year * 10000L + d.monthValue * 100L + d.dayOfMonth
    }

    fun todayString(): String = LocalDate.now().toString()

    suspend fun saveResult(score: Int) = runCatching {
        val today = todayString()
        val yesterday = LocalDate.now().minusDays(1).toString()
        context.dailyDataStore.edit { p ->
            val lastDate   = p[kLastDate()] ?: ""
            val lastStreak = p[kLastStreak()] ?: ""
            if (lastDate == today) {
                p[kBestToday()] = maxOf(p[kBestToday()] ?: 0, score)
            } else {
                p[kBestToday()] = score
                p[kLastDate()]  = today
                p[kStreak()]    = if (lastStreak == yesterday) (p[kStreak()] ?: 0) + 1 else 1
                p[kLastStreak()] = today
            }
        }
    }.onFailure { Log.e(TAG, "Failed to save daily result", it) }
}
