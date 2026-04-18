package no.morromatte.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import no.morromatte.app.model.UserProfile

private val Context.userDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "matte_users")

class UserRepository(private val context: Context) {

    private val KEY_USERS  = stringPreferencesKey("users")
    private val KEY_ACTIVE = stringPreferencesKey("active_user_id")

    val users: Flow<List<UserProfile>> = context.userDataStore.data.map { p ->
        deserializeUsers(p[KEY_USERS] ?: "")
    }

    val activeUserId: Flow<String?> = context.userDataStore.data.map { p ->
        p[KEY_ACTIVE]
    }

    suspend fun addUser(name: String, emoji: String, grade: Int): UserProfile {
        val profile = UserProfile(
            id    = "user_${System.currentTimeMillis()}",
            name  = name.trim(),
            emoji = emoji,
            grade = grade
        )
        context.userDataStore.edit { p ->
            val current = deserializeUsers(p[KEY_USERS] ?: "").toMutableList()
            current.add(profile)
            p[KEY_USERS] = serializeUsers(current)
        }
        return profile
    }

    suspend fun deleteUser(userId: String) {
        context.userDataStore.edit { p ->
            val current = deserializeUsers(p[KEY_USERS] ?: "").toMutableList()
            current.removeAll { it.id == userId }
            p[KEY_USERS] = serializeUsers(current)
            if (p[KEY_ACTIVE] == userId) p.remove(KEY_ACTIVE)
        }
    }

    suspend fun setActiveUser(userId: String) {
        context.userDataStore.edit { p ->
            p[KEY_ACTIVE] = userId
        }
    }

    // ── Serialisering: "id§name§emoji§grade" ─────────────────────────────────
    // Bakoverkompatibel: eldre poster med 3 felt får grade = 1

    private fun serializeUsers(list: List<UserProfile>): String =
        list.joinToString("|") { "${it.id}§${it.name}§${it.emoji}§${it.grade}" }

    private fun deserializeUsers(s: String): List<UserProfile> {
        if (s.isBlank()) return emptyList()
        return s.split("|").mapNotNull { entry ->
            val parts = entry.split("§")
            when (parts.size) {
                4    -> UserProfile(parts[0], parts[1], parts[2], parts[3].toIntOrNull() ?: 1)
                3    -> UserProfile(parts[0], parts[1], parts[2], grade = 1)
                else -> null
            }
        }
    }
}
