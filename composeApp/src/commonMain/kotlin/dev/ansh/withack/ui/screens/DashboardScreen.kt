package dev.ansh.withack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.data.BioShieldApi
import dev.ansh.withack.data.EmergencyMemberDto
import dev.ansh.withack.data.createHttpClient
import dev.ansh.withack.data.createSessionStore
import dev.ansh.withack.BioShieldConfig
import dev.ansh.withack.platform.createFirebaseAuthHelper
import dev.ansh.withack.ui.theme.AnimatedCard
import dev.ansh.withack.ui.theme.AppGradientTopBar
import dev.ansh.withack.ui.theme.CoralRed
import dev.ansh.withack.ui.theme.EmergencyGradient
import dev.ansh.withack.ui.theme.EmergencyRed
import dev.ansh.withack.ui.theme.PastelAmber
import dev.ansh.withack.ui.theme.PastelBlue
import dev.ansh.withack.ui.theme.PastelGreen
import dev.ansh.withack.ui.theme.PastelLavender
import dev.ansh.withack.ui.theme.PastelRose
import dev.ansh.withack.ui.theme.PastelActionCard
import dev.ansh.withack.ui.theme.PulsingGlow
import dev.ansh.withack.ui.theme.PureWhite
import dev.ansh.withack.ui.theme.SectionHeader
import dev.ansh.withack.ui.theme.SnowWhite
import dev.ansh.withack.ui.theme.SoftRose
import dev.ansh.withack.ui.theme.TextPrimary
import dev.ansh.withack.ui.theme.TextSecondary

object DashboardScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val store = remember { createSessionStore() }
        var user by remember { mutableStateOf(store.getCurrentUser()) }
        var members by remember { mutableStateOf<List<EmergencyMemberDto>>(emptyList()) }
        var loading by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            if (!store.hasValidSession()) {
                navigator.replace(LoginScreen())
                return@LaunchedEffect
            }
            val token = store.getToken() ?: return@LaunchedEffect
            val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
            api.getMembers(token).onSuccess { members = it.members }
            loading = false
        }

        Column(modifier = Modifier.fillMaxSize().background(SnowWhite)) {
            // ── Top Bar ──
            AppGradientTopBar(
                title = "BioShield",
                actions = {
                    IconButton(onClick = {
                        createFirebaseAuthHelper().signOut()
                        store.clear()
                        navigator.replace(LoginScreen())
                    }) {
                        Text("Logout", style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.9f))
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // ── Greeting ──
                user?.let {
                    Text(
                        "Hi, ${it.name} 👋",
                        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 4.dp),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        "Stay safe. We're here for you.",
                        modifier = Modifier.padding(start = 20.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // ── SOS Button — hero centerpiece ──
                Spacer(Modifier.height(28.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle pulsing glow behind — not alarming
                    PulsingGlow(color = EmergencyRed.copy(alpha = 0.10f), baseSize = 180.dp)

                    // The SOS button
                    androidx.compose.material3.Button(
                        onClick = { navigator.push(SosConfirmScreen()) },
                        modifier = Modifier
                            .size(140.dp)
                            .shadow(16.dp, CircleShape, ambientColor = EmergencyRed.copy(alpha = 0.3f), spotColor = EmergencyRed.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                        contentPadding = PaddingValues(0.dp),
                        shape = CircleShape
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(EmergencyGradient, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("SOS", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                        }
                    }
                }
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Tap in emergency",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // ── Action Cards Grid — pastel, friendly ──
                Spacer(Modifier.height(28.dp))
                SectionHeader("Quick Actions")
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PastelActionCard(
                        emoji = "📍", label = "Safe Zones",
                        bgColor = PastelBlue,
                        modifier = Modifier.weight(1f).clickable { navigator.push(SafeZonesScreen()) },
                        onClick = { navigator.push(SafeZonesScreen()) },
                        delayMs = 0
                    )
                    PastelActionCard(
                        emoji = "🚔", label = "Police & Help",
                        bgColor = PastelRose,
                        modifier = Modifier.weight(1f).clickable { navigator.push(EmergencyContactsScreen()) },
                        onClick = { navigator.push(EmergencyContactsScreen()) },
                        delayMs = 80
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PastelActionCard(
                        emoji = "🚨", label = "Alert History",
                        bgColor = PastelAmber,
                        modifier = Modifier.weight(1f).clickable { navigator.push(AlertHistoryScreen()) },
                        onClick = { navigator.push(AlertHistoryScreen()) },
                        delayMs = 160
                    )
                    PastelActionCard(
                        emoji = "🤝", label = "Volunteers",
                        bgColor = PastelGreen,
                        modifier = Modifier.weight(1f).clickable { navigator.push(VolunteersScreen()) },
                        onClick = { navigator.push(VolunteersScreen()) },
                        delayMs = 240
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PastelActionCard(
                        emoji = "❤️", label = "Health Check",
                        bgColor = PastelLavender,
                        modifier = Modifier.weight(1f).clickable { navigator.push(HealthCheckScreen()) },
                        onClick = { navigator.push(HealthCheckScreen()) },
                        delayMs = 320
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }

                // ── Emergency Contacts ──
                Spacer(Modifier.height(28.dp))
                SectionHeader("My Emergency Contacts")
                Spacer(Modifier.height(8.dp))

                if (members.isEmpty() && !loading) {
                    Text(
                        "No contacts added yet. Tap + to add someone you trust.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                members.forEachIndexed { idx, m ->
                    AnimatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        delayMs = (idx * 60).toLong()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SoftRose, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👤", style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(m.phone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(80.dp))
            }

            // ── FAB ──
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                FloatingActionButton(
                    onClick = { navigator.push(AddEmergencyMemberScreen()) },
                    containerColor = EmergencyRed,
                    contentColor = PureWhite,
                    shape = CircleShape,
                    modifier = Modifier.shadow(6.dp, CircleShape)
                ) {
                    Text("+", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                }
            }
        }
    }
}
