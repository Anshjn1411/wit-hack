package dev.ansh.withack

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform