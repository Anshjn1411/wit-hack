package dev.ansh.withack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.data.BioShieldApi
import dev.ansh.withack.data.createHttpClient
import dev.ansh.withack.data.createSessionStore
import dev.ansh.withack.BioShieldConfig
import dev.ansh.withack.platform.createLocationHelper
import dev.ansh.withack.ui.theme.CardWhite
import dev.ansh.withack.ui.theme.ConfirmGreen
import dev.ansh.withack.ui.theme.CoralRed
import dev.ansh.withack.ui.theme.EmergencyRed
import dev.ansh.withack.ui.theme.PrimaryButton
import dev.ansh.withack.ui.theme.PulsingGlow
import dev.ansh.withack.ui.theme.PureWhite
import dev.ansh.withack.ui.theme.RoseCoralGradient
import dev.ansh.withack.ui.theme.SnowWhite
import dev.ansh.withack.ui.theme.TextPrimary
import dev.ansh.withack.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SosConfirmScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var status by remember { mutableStateOf<SosStatus>(SosStatus.Confirm) }
        var message by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoseCoralGradient)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val s = status) {
                is SosStatus.Confirm -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Warning pulse — not alarming, just present
                        Box(contentAlignment = Alignment.Center) {
                            PulsingGlow(color = EmergencyRed.copy(alpha = 0.15f), baseSize = 120.dp)
                            Text("⚠️", fontSize = 52.sp)
                        }
                        Spacer(Modifier.height(28.dp))
                        Text(
                            "Trigger Emergency Alert?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Your trusted contacts will receive your live location immediately. Help is on the way.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(32.dp))
                        Button(
                            onClick = {
                                status = SosStatus.Countdown(5)
                                scope.launch {
                                    var remaining = 5
                                    while (remaining > 0) {
                                        delay(1000)
                                        val current = status
                                        if (current !is SosStatus.Countdown) return@launch
                                        remaining -= 1
                                        if (remaining > 0) {
                                            status = SosStatus.Countdown(remaining)
                                        }
                                    }
                                    status = SosStatus.Sending
                                    val store = createSessionStore()
                                    val token = store.getToken()
                                    if (token == null) {
                                        status = SosStatus.Done
                                        message = "Not logged in"
                                        return@launch
                                    }
                                    val loc = createLocationHelper().getCurrentLocation()
                                    if (loc == null) {
                                        status = SosStatus.Done
                                        message = "Could not get location. Enable location and try again."
                                        return@launch
                                    }
                                    val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
                                    val result = api.triggerSos(token, loc.lat, loc.lng)
                                    result.fold(
                                        onSuccess = { resp ->
                                            status = SosStatus.Done
                                            message = "Alert sent to ${resp.notificationsSent} contact(s)."
                                        },
                                        onFailure = {
                                            status = SosStatus.Done
                                            message = it.message ?: "Failed to send alert"
                                        }
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .shadow(6.dp, RoundedCornerShape(14.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("🚨  Send SOS", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { navigator.pop() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Cancel", color = TextPrimary)
                        }
                    }
                }
                is SosStatus.Countdown -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            PulsingGlow(color = EmergencyRed.copy(alpha = 0.20f), baseSize = 140.dp)
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .background(EmergencyRed, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${s.secondsLeft}",
                                    fontSize = 44.sp,
                                    color = PureWhite,
                                    style = MaterialTheme.typography.headlineLarge
                                )
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        Text(
                            "Sending SOS in ${s.secondsLeft}s…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "You can still cancel",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { status = SosStatus.Confirm },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CardWhite),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Cancel SOS", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                is SosStatus.Sending -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = EmergencyRed,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(20.dp))
                        Text("Sending alert…", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text("Help is already on the way.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                is SosStatus.Done -> {
                    val isSuccess = message.contains("sent", ignoreCase = true)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(CardWhite)
                            .padding(32.dp)
                    ) {
                        Text(
                            if (isSuccess) "✅" else "ℹ️",
                            fontSize = 48.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            if (isSuccess) "You're not alone" else "Notice",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(28.dp))
                        PrimaryButton(
                            onClick = { navigator.pop() },
                            text = "OK"
                        )
                    }
                }
            }
        }
    }
}

private sealed class SosStatus {
    data object Confirm : SosStatus()
    data class Countdown(val secondsLeft: Int) : SosStatus()
    data object Sending : SosStatus()
    data object Done : SosStatus()
}
