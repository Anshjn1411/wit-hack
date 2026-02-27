package dev.ansh.withack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.ansh.withack.ui.screens.SosConfirmScreen
import dev.ansh.withack.ui.screens.SplashScreen

class MainActivity : ComponentActivity() {

    companion object {
        const val ACTION_SOS_FROM_WIDGET = "dev.ansh.withack.action.SOS_FROM_WIDGET"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val startScreen =
            if (intent?.action == ACTION_SOS_FROM_WIDGET) SosConfirmScreen()
            else SplashScreen()

        setContent {
            App(initialScreen = startScreen)
        }
    }
}