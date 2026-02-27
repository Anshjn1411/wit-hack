package dev.ansh.withack.platform

expect class FcmHelper {
    suspend fun getToken(): String?
}

expect fun createFcmHelper(): FcmHelper
