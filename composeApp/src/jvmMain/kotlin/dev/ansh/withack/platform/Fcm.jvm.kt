package dev.ansh.withack.platform

actual class FcmHelper {
    actual suspend fun getToken(): String? = null
}

actual fun createFcmHelper(): FcmHelper = FcmHelper()
