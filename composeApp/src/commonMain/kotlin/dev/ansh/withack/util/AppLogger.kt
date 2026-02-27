package dev.ansh.withack.util

/**
 * Platform logger. On Android logs to Logcat with tag [tag].
 */
expect object AppLogger {
    fun d(tag: String, message: String)
    fun i(tag: String, message: String)
    fun w(tag: String, message: String)
    fun e(tag: String, message: String, throwable: Throwable? = null)
}
