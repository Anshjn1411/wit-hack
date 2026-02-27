package dev.ansh.withack.platform

import java.awt.Desktop
import java.net.URI

actual fun platformOpenUrl(url: String) {
    runCatching {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(URI(url))
        }
    }
}

