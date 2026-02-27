package dev.ansh.withack.platform

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

actual class FcmHelper {
    actual suspend fun getToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (_: Exception) {
            null
        }
    }
}

actual fun createFcmHelper(): FcmHelper = FcmHelper()
