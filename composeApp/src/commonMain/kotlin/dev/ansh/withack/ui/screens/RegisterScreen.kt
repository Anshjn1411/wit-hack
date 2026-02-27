package dev.ansh.withack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.ansh.withack.data.BioShieldApi
import dev.ansh.withack.data.RegisterRequest
import dev.ansh.withack.data.createHttpClient
import dev.ansh.withack.data.createSessionStore
import dev.ansh.withack.BioShieldConfig
import dev.ansh.withack.platform.createFirebaseAuthHelper
import dev.ansh.withack.ui.theme.CardWhite
import dev.ansh.withack.ui.theme.CoralRed
import dev.ansh.withack.ui.theme.PrimaryButton
import dev.ansh.withack.ui.theme.PureWhite
import dev.ansh.withack.ui.theme.RoseCoralGradient
import dev.ansh.withack.ui.theme.StyledTextField
import dev.ansh.withack.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var loading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CardWhite)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Warm gradient header ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(RoseCoralGradient),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛡️", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Join BioShield",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Help is always one tap away",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                }
            }

            // ── Form Card ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardWhite)
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StyledTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = "Full name"
                )
                Spacer(Modifier.height(12.dp))
                StyledTextField(
                    value = email,
                    onValueChange = { email = it; error = null },
                    label = "Email",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                Spacer(Modifier.height(12.dp))
                StyledTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    label = "Phone number",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Spacer(Modifier.height(12.dp))
                StyledTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = "Password (min 6)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = PasswordVisualTransformation()
                )
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton(
                    onClick = {
                        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.length < 6) {
                            error = "Fill all fields; password at least 6 characters"
                            return@PrimaryButton
                        }
                        loading = true
                        error = null
                        scope.launch {
                            val auth = createFirebaseAuthHelper()
                            val result = withContext(Dispatchers.Default) {
                                auth.signUpWithEmail(email, password, name)
                            }
                            if (!result.success) {
                                loading = false
                                error = result.error ?: "Sign up failed"
                                return@launch
                            }
                            val uid = result.firebaseUID ?: run {
                                loading = false
                                error = "Sign up failed"
                                return@launch
                            }
                            val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
                            val regResult = api.register(RegisterRequest(name = name, email = email, phone = phone, firebaseUID = uid))
                            regResult.fold(
                                onSuccess = { resp ->
                                    createSessionStore().apply {
                                        saveToken(resp.token)
                                        saveUser(resp.user)
                                    }
                                    loading = false
                                    navigator.replace(DashboardScreen)
                                },
                                onFailure = {
                                    loading = false
                                    error = it.message ?: "Registration failed"
                                }
                            )
                        }
                    },
                    text = "Register",
                    loading = loading,
                    enabled = !loading
                )
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { navigator.pop() }) {
                    Text("Back to sign in", color = CoralRed)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
