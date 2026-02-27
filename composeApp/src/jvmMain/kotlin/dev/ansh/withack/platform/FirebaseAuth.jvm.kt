package dev.ansh.withack.platform

actual class FirebaseAuthHelper {
    actual suspend fun signUpWithEmail(email: String, password: String, name: String): AuthResult =
        AuthResult(false, error = "Firebase Auth not available on desktop")
    actual suspend fun signInWithEmail(email: String, password: String): AuthResult =
        AuthResult(false, error = "Firebase Auth not available on desktop")
    actual fun getCurrentUid(): String? = null
    actual fun signOut() {}
}

actual fun createFirebaseAuthHelper(): FirebaseAuthHelper = FirebaseAuthHelper()
