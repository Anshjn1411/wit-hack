package dev.ansh.withack.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.BioShieldConfig
import dev.ansh.withack.data.ApiException
import dev.ansh.withack.data.BioShieldApi
import dev.ansh.withack.data.VolunteerDto
import dev.ansh.withack.data.createHttpClient
import dev.ansh.withack.data.createSessionStore
import dev.ansh.withack.platform.createFcmHelper
import dev.ansh.withack.platform.createLocationHelper
import dev.ansh.withack.platform.platformDialNumber
import dev.ansh.withack.platform.startVolunteerLiveService
import dev.ansh.withack.ui.theme.AnimatedCard
import dev.ansh.withack.ui.theme.AppGradientTopBar
import dev.ansh.withack.ui.theme.CoralRed
import dev.ansh.withack.ui.theme.EmergencyRed
import dev.ansh.withack.ui.theme.PrimaryButton
import dev.ansh.withack.ui.theme.PureWhite
import dev.ansh.withack.ui.theme.SectionHeader
import dev.ansh.withack.ui.theme.SnowWhite
import dev.ansh.withack.ui.theme.SoftRose
import dev.ansh.withack.ui.theme.TextPrimary
import dev.ansh.withack.ui.theme.TextSecondary
import dev.ansh.withack.util.AppLogger

class VolunteersScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var volunteers by remember { mutableStateOf<List<VolunteerDto>>(emptyList()) }
        var loading by remember { mutableStateOf(true) }
        var error by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            val token = createSessionStore().getToken()
            if (token == null) { error = "Not logged in"; loading = false; return@LaunchedEffect }
            val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
            val loc = createLocationHelper().getCurrentLocation()
            api.getNearbyVolunteers(token, loc?.lat, loc?.lng)
                .onSuccess { volunteers = it.volunteers }
                .onFailure { error = it.message }
            loading = false
        }

        Column(modifier = Modifier.fillMaxSize().background(SnowWhite)) {
            AppGradientTopBar(title = "Trusted Volunteers", onBack = { navigator.pop() })

            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                // Register button
                PrimaryButton(
                    onClick = {
                        val token = createSessionStore().getToken() ?: return@PrimaryButton
                        scope.launch {
                            val fcmToken = createFcmHelper().getToken()
                            AppLogger.i("VolunteersScreen", "Registering as volunteer - FCM token: ${if (fcmToken != null) "present (${fcmToken.take(20)}...)" else "NULL"}")
                            BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
                                .registerAsVolunteer(token = token, fcmToken = fcmToken)
                                .onSuccess {
                                    AppLogger.i("VolunteersScreen", "Volunteer registration successful")
                                    // Start persistent "on duty" notification (Android)
                                    startVolunteerLiveService()
                                    val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
                                    val loc = createLocationHelper().getCurrentLocation()
                                    api.getNearbyVolunteers(token, loc?.lat, loc?.lng)
                                        .onSuccess { volunteers = it.volunteers }
                                }
                                .onFailure { e ->
                                    AppLogger.e("VolunteersScreen", "Volunteer registration failed: ${e.message}", e)
                                    error = e.message ?: "Failed to register as volunteer"
                                }
                        }
                    },
                    text = "🤝  I want to help others"
                )

                Spacer(Modifier.height(20.dp))

                if (loading) {
                    Column(
                        Modifier.fillMaxWidth().height(200.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = CoralRed)
                    }
                } else error?.let { msg ->
                    Text(msg, color = MaterialTheme.colorScheme.error)
                } ?: run {
                    if (volunteers.isEmpty()) {
                        Text(
                            "No nearby volunteers right now. Be the first to help!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else {
                        SectionHeader("Nearby Volunteers")
                        Spacer(Modifier.height(8.dp))

                        volunteers.forEachIndexed { idx, v ->
                            AnimatedCard(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                delayMs = (idx * 50).toLong()
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(40.dp).background(SoftRose, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("🤝", style = MaterialTheme.typography.titleMedium)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(v.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(v.phone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        v.distanceKm?.let {
                                            Text("${it} km away", style = MaterialTheme.typography.labelSmall, color = CoralRed)
                                        }
                                    }
                                    IconButton(onClick = { platformDialNumber(v.phone) }) {
                                        Box(
                                            modifier = Modifier.size(40.dp).background(EmergencyRed, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("📞", style = MaterialTheme.typography.titleMedium)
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
}
