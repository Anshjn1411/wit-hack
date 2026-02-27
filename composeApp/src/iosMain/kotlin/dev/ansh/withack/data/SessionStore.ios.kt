package dev.ansh.withack.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

actual fun createSessionStore(): SessionStore = IosSessionStore()

class IosSessionStore : SessionStore {
    private var token: String? = null
    private var user: UserDto? = null

    override fun getToken(): String? = token
    override fun saveToken(t: String) { token = t }
    override fun getUserId(): String? = user?.id
    override fun saveUser(u: UserDto) { user = u }
    override fun getCurrentUser(): UserDto? = user
    override fun hasValidSession(): Boolean = token?.isNotBlank() == true && user != null
    override fun clear() { token = null; user = null }
}
