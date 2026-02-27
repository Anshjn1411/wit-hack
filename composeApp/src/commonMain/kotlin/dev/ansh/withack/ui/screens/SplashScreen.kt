package dev.ansh.withack.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.data.createSessionStore
import dev.ansh.withack.ui.theme.CoralRed
import dev.ansh.withack.ui.theme.PulsingGlow
import dev.ansh.withack.ui.theme.PureWhite
import dev.ansh.withack.ui.theme.RoseCoralGradient
import dev.ansh.withack.ui.theme.TextPrimary
import dev.ansh.withack.ui.theme.TextSecondary
import kotlinx.coroutines.delay

class SplashScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var done by remember { mutableStateOf(false) }
        var animateIn by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            animateIn = true
            delay(1200)
            val store = createSessionStore()
            done = true
            if (store.hasValidSession()) {
                navigator.replace(DashboardScreen)
            } else {
                navigator.replace(LoginScreen())
            }
        }

        val titleScale by animateFloatAsState(
            targetValue = if (animateIn) 1f else 0.5f,
            animationSpec = tween(700)
        )
        val titleAlpha by animateFloatAsState(
            targetValue = if (animateIn) 1f else 0f,
            animationSpec = tween(700)
        )
        val subtitleAlpha by animateFloatAsState(
            targetValue = if (animateIn) 1f else 0f,
            animationSpec = tween(500, delayMillis = 350)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoseCoralGradient),
            contentAlignment = Alignment.Center
        ) {
            // Subtle pulsing glow behind logo
            PulsingGlow(color = CoralRed.copy(alpha = 0.12f), baseSize = 140.dp)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "🛡️",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier
                        .scale(titleScale)
                        .alpha(titleAlpha)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "BioShield",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    modifier = Modifier
                        .scale(titleScale)
                        .alpha(titleAlpha)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Your safety, always",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    modifier = Modifier.alpha(subtitleAlpha)
                )
                Spacer(Modifier.height(32.dp))
                if (!done) {
                    CircularProgressIndicator(
                        color = CoralRed,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
