package dev.ansh.withack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.BioShieldConfig
import dev.ansh.withack.data.AlertDto
import dev.ansh.withack.data.BioShieldApi
import dev.ansh.withack.data.createHttpClient
import dev.ansh.withack.data.createSessionStore
import dev.ansh.withack.platform.platformOpenUrl
import dev.ansh.withack.ui.theme.AnimatedCard
import dev.ansh.withack.ui.theme.AppGradientTopBar
import dev.ansh.withack.ui.theme.ConfirmGreen
import dev.ansh.withack.ui.theme.CoralRed
import dev.ansh.withack.ui.theme.EmergencyRed
import dev.ansh.withack.ui.theme.PureWhite
import dev.ansh.withack.ui.theme.SnowWhite
import dev.ansh.withack.ui.theme.TextPrimary
import dev.ansh.withack.ui.theme.TextSecondary
import kotlinx.coroutines.launch

class AlertHistoryScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        var alerts by remember { mutableStateOf<List<AlertDto>>(emptyList()) }
        var loading by remember { mutableStateOf(true) }
        var error by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(Unit) {
            val store = createSessionStore()
            val token = store.getToken()
            if (token == null) {
                error = "Not logged in"
                loading = false
                return@LaunchedEffect
            }
            val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
            api.getAlerts(token)
                .onSuccess { alerts = it.alerts }
                .onFailure { error = it.message }
            loading = false
        }

        Column(modifier = Modifier.fillMaxSize().background(SnowWhite)) {
            AppGradientTopBar(title = "Alert History", onBack = { navigator.pop() })

            if (loading) {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = CoralRed)
                }
            } else error?.let { msg ->
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Text(msg, color = MaterialTheme.colorScheme.error)
                }
            } ?: run {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
                ) {
                    if (alerts.isEmpty()) {
                        Text(
                            "No alerts yet. Your SOS history will appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else {
                        val latestTriggered = alerts.firstOrNull { it.status == "triggered" }
                        if (latestTriggered != null) {
                            AnimatedCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                                Column(Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(8.dp).background(EmergencyRed, CircleShape))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Active alert detected", style = MaterialTheme.typography.titleSmall, color = EmergencyRed)
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                loading = true
                                                val store = createSessionStore()
                                                val token = store.getToken()
                                                if (token == null) { error = "Not logged in"; loading = false; return@launch }
                                                val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
                                                api.resolveAlert(token, latestTriggered.id)
                                                    .onSuccess { api.getAlerts(token).onSuccess { alerts = it.alerts }.onFailure { error = it.message } }
                                                    .onFailure { error = it.message ?: "Failed to mark alert as resolved" }
                                                loading = false
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().height(44.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ConfirmGreen),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("✅  I'm safe — mark as resolved", color = PureWhite)
                                    }
                                }
                            }
                        }

                        // Timeline-style alert list
                        alerts.forEachIndexed { idx, a ->
                            val isTriggered = a.status == "triggered"
                            val statusColor = if (isTriggered) EmergencyRed else ConfirmGreen
                            val statusEmoji = if (isTriggered) "🚨" else "✅"

                            AnimatedCard(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                delayMs = (idx * 50).toLong()
                            ) {
                                Row(Modifier.padding(14.dp)) {
                                    Box(
                                        modifier = Modifier.width(3.dp).height(48.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(statusColor)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "$statusEmoji ${a.status.replaceFirstChar { it.uppercase() }}",
                                            style = MaterialTheme.typography.titleSmall, color = TextPrimary
                                        )
                                        Text(
                                            a.timestamp.take(19).replace('T', ' '),
                                            style = MaterialTheme.typography.bodySmall, color = TextSecondary
                                        )
                                        val url = "https://www.google.com/maps?q=${a.location.lat},${a.location.lng}"
                                        Text(
                                            "📍 Open in Maps",
                                            style = MaterialTheme.typography.labelSmall, color = CoralRed,
                                            modifier = Modifier.padding(top = 4.dp).clickable { platformOpenUrl(url) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
