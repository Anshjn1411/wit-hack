package dev.ansh.withack.util

actual object AppLogger {
    actual fun d(tag: String, message: String) {
        println("[$tag] D: $message")
    }
    actual fun i(tag: String, message: String) {
        println("[$tag] I: $message")
    }
    actual fun w(tag: String, message: String) {
        println("[$tag] W: $message")
    }
    actual fun e(tag: String, message: String, throwable: Throwable?) {
        if (throwable != null) println("[$tag] E: $message - $throwable") else println("[$tag] E: $message")
    }
}
