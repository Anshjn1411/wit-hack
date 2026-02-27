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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.BioShieldConfig
import dev.ansh.withack.data.BioShieldApi
import dev.ansh.withack.data.EmergencyContactDto
import dev.ansh.withack.data.createHttpClient
import dev.ansh.withack.platform.platformDialNumber
import dev.ansh.withack.ui.theme.AnimatedCard
import dev.ansh.withack.ui.theme.AppGradientTopBar
import dev.ansh.withack.ui.theme.CoralRed
import dev.ansh.withack.ui.theme.EmergencyRed
import dev.ansh.withack.ui.theme.PureWhite
import dev.ansh.withack.ui.theme.SnowWhite
import dev.ansh.withack.ui.theme.SoftRose
import dev.ansh.withack.ui.theme.TextPrimary
import dev.ansh.withack.ui.theme.TextSecondary

class EmergencyContactsScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var contacts by remember { mutableStateOf<List<EmergencyContactDto>>(emptyList()) }
        var loading by remember { mutableStateOf(true) }
        var error by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(Unit) {
            BioShieldApi(BioShieldConfig.baseUrl, createHttpClient()).getEmergencyContacts()
                .onSuccess { contacts = it.contacts }
                .onFailure { error = it.message }
            loading = false
        }

        Column(modifier = Modifier.fillMaxSize().background(SnowWhite)) {
            AppGradientTopBar(title = "Police & Emergency", onBack = { navigator.pop() })

            if (loading) {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = CoralRed)
                }
            } else error?.let { msg ->
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Text(msg, color = MaterialTheme.colorScheme.error)
                }
            } ?: run {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                    Text(
                        "Tap the phone icon to call for help",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
                    )
                    contacts.forEachIndexed { idx, c ->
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
                                    Text("🚔", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    if (c.description.isNotBlank()) Text(c.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text("${c.countryCode} ${c.number}", style = MaterialTheme.typography.bodyMedium, color = CoralRed)
                                }
                                IconButton(onClick = { platformDialNumber(c.countryCode + c.number) }) {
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
