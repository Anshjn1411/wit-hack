package dev.ansh.withack.platform

import android.content.Intent
import android.net.Uri
import dev.ansh.withack.BioShieldApplication

actual fun platformDialNumber(phone: String) {
    val intent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:${phone.filter { it.isDigit() || it == '+' }}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    BioShieldApplication.appContext.startActivity(intent)
}
