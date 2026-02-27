package dev.ansh.withack.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.rememberCoroutineScope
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
import dev.ansh.withack.data.AddMemberRequest
import dev.ansh.withack.data.BioShieldApi
import dev.ansh.withack.data.createHttpClient
import dev.ansh.withack.data.createSessionStore
import dev.ansh.withack.BioShieldConfig
import dev.ansh.withack.platform.createFcmHelper
import dev.ansh.withack.ui.theme.AppGradientTopBar
import dev.ansh.withack.ui.theme.CardWhite
import dev.ansh.withack.ui.theme.PrimaryButton
import dev.ansh.withack.ui.theme.SnowWhite
import dev.ansh.withack.ui.theme.StyledTextField
import dev.ansh.withack.ui.theme.TextSecondary
import kotlinx.coroutines.launch

class AddEmergencyMemberScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var loading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()

        Column(modifier = Modifier.fillMaxSize().background(SnowWhite)) {
            AppGradientTopBar(
                title = "Add Trusted Contact",
                onBack = { navigator.pop() }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardWhite)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "👤  Add someone you trust",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "They will be notified during emergencies",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(20.dp))

                    StyledTextField(
                        value = name,
                        onValueChange = { name = it; error = null },
                        label = "Name"
                    )
                    Spacer(Modifier.height(14.dp))
                    StyledTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = "Email",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    Spacer(Modifier.height(14.dp))
                    StyledTextField(
                        value = phone,
                        onValueChange = { phone = it; error = null },
                        label = "Phone",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(Modifier.height(24.dp))
                    PrimaryButton(
                        onClick = {
                            if (name.isBlank() || email.isBlank() || phone.isBlank()) {
                                error = "Fill all fields"
                                return@PrimaryButton
                            }
                            loading = true
                            error = null
                            scope.launch {
                                val token = createSessionStore().getToken() ?: run {
                                    loading = false
                                    error = "Not logged in"
                                    return@launch
                                }
                                val fcmToken = createFcmHelper().getToken()
                                val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
                                val result = api.addMember(token, AddMemberRequest(name = name, email = email, phone = phone, fcmToken = fcmToken))
                                result.fold(
                                    onSuccess = {
                                        loading = false
                                        navigator.pop()
                                    },
                                    onFailure = {
                                        loading = false
                                        error = it.message ?: "Failed to add"
                                    }
                                )
                            }
                        },
                        text = "Add Contact",
                        loading = loading,
                        enabled = !loading
                    )
                }
            }
        }
    }
}
