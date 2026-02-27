package dev.ansh.withack.platform

import com.google.firebase.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import dev.ansh.withack.util.AppLogger
import kotlinx.coroutines.tasks.await

private const val TAG = "FirebaseAuth"

actual class FirebaseAuthHelper {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance().also {
        if (BuildConfig.DEBUG) {
            try {
                it.firebaseAuthSettings.setAppVerificationDisabledForTesting(true)
                AppLogger.i(TAG, "setAppVerificationDisabledForTesting(true) applied for debug")
            } catch (e: Exception) {
                AppLogger.w(TAG, "setAppVerificationDisabledForTesting failed: ${e.message}")
            }
        }
    }

    actual suspend fun signUpWithEmail(email: String, password: String, name: String): AuthResult {
        AppLogger.i(TAG, "signUpWithEmail: email=$email")
        return try {
            val r = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = r.user?.uid ?: return AuthResult(false, error = "No user returned")
            val profile = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            r.user?.updateProfile(profile)?.await()
            AppLogger.i(TAG, "signUpWithEmail SUCCESS uid=$uid")
            AuthResult(success = true, firebaseUID = uid)
        } catch (e: Exception) {
            logAuthException("signUpWithEmail", e)
            AuthResult(success = false, error = e.message ?: "Sign up failed")
        }
    }

    actual suspend fun signInWithEmail(email: String, password: String): AuthResult {
        AppLogger.i(TAG, "signInWithEmail: email=$email")
        return try {
            val r = auth.signInWithEmailAndPassword(email, password).await()
            val uid = r.user?.uid ?: return AuthResult(false, error = "No user returned")
            AppLogger.i(TAG, "signInWithEmail SUCCESS uid=$uid")
            AuthResult(success = true, firebaseUID = uid)
        } catch (e: Exception) {
            logAuthException("signInWithEmail", e)
            AuthResult(success = false, error = e.message ?: "Sign in failed")
        }
    }

    actual fun getCurrentUid(): String? = auth.currentUser?.uid
    actual fun signOut() { auth.signOut() }
}

private fun logAuthException(operation: String, e: Throwable) {
    val msg = e.message ?: "unknown"
    AppLogger.e(TAG, "[$operation] FAILED: $msg", e)
    AppLogger.e(TAG, "[$operation] exceptionClass=${e.javaClass.name}")
    if (e is FirebaseAuthException) {
        AppLogger.e(TAG, "[$operation] firebaseErrorCode=${e.errorCode}")
    }
    var cause = e.cause
    var depth = 0
    while (cause != null && depth < 5) {
        AppLogger.e(TAG, "[$operation] cause[$depth]=${cause.javaClass.name}: ${cause.message}", cause)
        if (cause is FirebaseAuthException) {
            AppLogger.e(TAG, "[$operation] cause[$depth] firebaseErrorCode=${cause.errorCode}")
        }
        cause = cause.cause
        depth++
    }
}

actual fun createFirebaseAuthHelper(): FirebaseAuthHelper = FirebaseAuthHelper()
