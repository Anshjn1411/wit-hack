package dev.ansh.withack.ui.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.ansh.withack.platform.platformOpenUrl

@Composable
actual fun SafeZonesWebContent(modifier: Modifier) {
    Button(
        onClick = { platformOpenUrl("https://cureconnect-maps-client.vercel.app/") },
        modifier = modifier
    ) {
        Text("Open safety map in browser")
    }
}

