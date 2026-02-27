package dev.ansh.withack.platform

data class AuthResult(val success: Boolean, val firebaseUID: String? = null, val error: String? = null)

expect class FirebaseAuthHelper {
    suspend fun signUpWithEmail(email: String, password: String, name: String): AuthResult
    suspend fun signInWithEmail(email: String, password: String): AuthResult
    fun getCurrentUid(): String?
    fun signOut()
}

expect fun createFirebaseAuthHelper(): FirebaseAuthHelper
