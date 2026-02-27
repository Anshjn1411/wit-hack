package dev.ansh.withack.data

import dev.ansh.withack.BioShieldApplication
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val PREFS_NAME = "bioshield_prefs"
private const val KEY_TOKEN = "token"
private const val KEY_USER_ID = "user_id"
private const val KEY_USER_JSON = "user_json"

actual fun createSessionStore(): SessionStore = AndroidSessionStore(
    BioShieldApplication.appContext.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
)

class AndroidSessionStore(private val prefs: android.content.SharedPreferences) : SessionStore {
    private val json = Json { ignoreUnknownKeys = true }

    override fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    override fun saveToken(token: String) { prefs.edit().putString(KEY_TOKEN, token).apply() }
    override fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)
    override fun saveUser(user: UserDto) {
        prefs.edit()
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_USER_JSON, json.encodeToString(UserDto.serializer(), user))
            .apply()
    }
    override fun getCurrentUser(): UserDto? {
        val s = prefs.getString(KEY_USER_JSON, null) ?: return null
        return try { json.decodeFromString(UserDto.serializer(), s) } catch (_: Exception) { null }
    }
    override fun hasValidSession(): Boolean =
        getToken()?.isNotBlank() == true && getCurrentUser() != null
    override fun clear() { prefs.edit().clear().apply() }
}
