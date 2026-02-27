package dev.ansh.withack

import androidx.compose.runtime.Composable
import cafe.adriel.voyager.core.screen.Screen
import dev.ansh.withack.ui.screens.SplashScreen

@Composable
fun App(initialScreen: Screen = SplashScreen()) {
    BioShieldApp(initialScreen)
}