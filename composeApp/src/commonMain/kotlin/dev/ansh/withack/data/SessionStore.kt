package dev.ansh.withack.data

interface SessionStore {
    fun getToken(): String?
    fun saveToken(token: String)
    fun getUserId(): String?
    fun saveUser(user: UserDto)
    fun getCurrentUser(): UserDto?
    /** True if the user has a persisted session (token + user) and should stay logged in. */
    fun hasValidSession(): Boolean
    fun clear()
}

expect fun createSessionStore(): SessionStore
