package dev.ansh.withack.platform

import android.content.Intent
import android.net.Uri
import dev.ansh.withack.BioShieldApplication

actual fun platformOpenUrl(url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        BioShieldApplication.appContext.startActivity(intent)
    }
}

