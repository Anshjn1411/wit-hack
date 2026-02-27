package dev.ansh.withack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.platform.triggerHealthAlertFlow
import dev.ansh.withack.ui.theme.AppGradientTopBar
import dev.ansh.withack.ui.theme.CardWhite
import dev.ansh.withack.ui.theme.CoralRed
import dev.ansh.withack.ui.theme.ConfirmGreen
import dev.ansh.withack.ui.theme.PrimaryButton
import dev.ansh.withack.ui.theme.SnowWhite
import dev.ansh.withack.ui.theme.StyledTextField
import dev.ansh.withack.ui.theme.TextSecondary

class HealthCheckScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var heartRateText by remember { mutableStateOf("") }
        var sysText by remember { mutableStateOf("") }
        var diaText by remember { mutableStateOf("") }
        var statusText by remember { mutableStateOf<String?>(null) }
        var warningText by remember { mutableStateOf<String?>(null) }
        var loading by remember { mutableStateOf(false) }

        Column(modifier = Modifier.fillMaxSize().background(SnowWhite)) {
            AppGradientTopBar(title = "Health Check", onBack = { navigator.pop() })

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                // Calm, medical-grade card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardWhite)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("❤️  How are you feeling?", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Enter your readings below. We'll check if everything looks normal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(20.dp))

                    StyledTextField(
                        value = heartRateText,
                        onValueChange = { heartRateText = it.filter { ch -> ch.isDigit() } },
                        label = "Heart rate (bpm)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(Modifier.height(12.dp))
                    StyledTextField(
                        value = sysText,
                        onValueChange = { sysText = it.filter { ch -> ch.isDigit() } },
                        label = "Systolic BP (optional)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(Modifier.height(12.dp))
                    StyledTextField(
                        value = diaText,
                        onValueChange = { diaText = it.filter { ch -> ch.isDigit() } },
                        label = "Diastolic BP (optional)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    statusText?.let {
                        Spacer(Modifier.height(16.dp))
                        Text(it, color = ConfirmGreen, style = MaterialTheme.typography.bodyMedium)
                    }
                    warningText?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = CoralRed, style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(Modifier.height(24.dp))
                    PrimaryButton(
                        onClick = {
                            val hr = heartRateText.toIntOrNull()
                            val sys = sysText.toIntOrNull()
                            val dia = diaText.toIntOrNull()
                            if (hr == null) {
                                warningText = "Please enter your heart rate."
                                return@PrimaryButton
                            }
                            warningText = null

                            val isHrNormal = hr in 50..110
                            val isBpNormal = if (sys != null && dia != null) {
                                sys in 90..140 && dia in 60..90
                            } else true

                            if (isHrNormal && isBpNormal) {
                                statusText = "Looking good! Your readings are within the normal range. 💚"
                                return@PrimaryButton
                            }

                            statusText = "We noticed something unusual. A gentle check-in notification has been sent."
                            warningText = "If you don't tap \"I'm OK\" within 10 seconds, we'll alert your contacts — just to be safe."
                            loading = true
                            triggerHealthAlertFlow(hr, sys, dia)
                            loading = false
                        },
                        text = "Check Health",
                        loading = loading,
                        enabled = !loading
                    )
                }
            }
        }
    }
}
