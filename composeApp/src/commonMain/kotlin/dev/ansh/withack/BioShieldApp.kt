package dev.ansh.withack

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.CurrentScreen
import cafe.adriel.voyager.navigator.Navigator
import dev.ansh.withack.ui.screens.SplashScreen
import dev.ansh.withack.ui.theme.BioShieldTheme

@Composable
fun BioShieldApp(initialScreen: Screen = SplashScreen()) {
    BioShieldTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Navigator(initialScreen) {
                CurrentScreen()
            }
        }
    }
}
