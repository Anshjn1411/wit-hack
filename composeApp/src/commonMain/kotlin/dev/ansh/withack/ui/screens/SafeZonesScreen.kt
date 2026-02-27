package dev.ansh.withack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.ui.theme.AppGradientTopBar
import dev.ansh.withack.ui.theme.SnowWhite
import dev.ansh.withack.ui.theme.TextSecondary

class SafeZonesScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        Column(modifier = Modifier.fillMaxSize().background(SnowWhite)) {
            AppGradientTopBar(title = "Nearby Safe Zones", onBack = { navigator.pop() })
            // Full-screen web content under the top bar
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                SafeZonesWebContent(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
expect fun SafeZonesWebContent(modifier: Modifier = Modifier)
