package dev.ansh.withack.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// ──────────────────────────────────────────────────────────────
//  Gradient helpers  (Rose → Coral → Red)
// ──────────────────────────────────────────────────────────────

val RoseCoralGradient: Brush
    @Composable get() = Brush.linearGradient(
        colors = listOf(SoftRose, WarmRose, LightCoral),
        start  = Offset(0f, 0f),
        end    = Offset(0f, 700f)
    )

val EmergencyGradient: Brush
    @Composable get() = Brush.radialGradient(
        colors = listOf(CoralRed, EmergencyRed, DeepRed),
        radius = 300f
    )

val SoftRedGradient: Brush
    @Composable get() = Brush.horizontalGradient(
        colors = listOf(CoralRed, EmergencyRed)
    )

val TopBarGradient: Brush
    @Composable get() = Brush.horizontalGradient(
        colors = listOf(EmergencyRed, CoralRed)
    )

// ──────────────────────────────────────────────────────────────
//  Gradient Top App Bar — warm, trust-driving
// ──────────────────────────────────────────────────────────────

@Composable
fun AppGradientTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarGradient)
            .statusBarsPadding()
            .padding(horizontal = 4.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Text("←", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                modifier = Modifier.weight(1f)
            )
            actions()
        }
    }
}

// ──────────────────────────────────────────────────────────────
//  Subtle pulsing glow  (single gentle ring — not alarming)
// ──────────────────────────────────────────────────────────────

@Composable
fun PulsingGlow(
    color: Color = EmergencyRed.copy(alpha = 0.18f),
    baseSize: Dp = 160.dp
) {
    val inf = rememberInfiniteTransition()
    val scale by inf.animateFloat(
        initialValue = 1f,
        targetValue  = 1.35f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val alpha by inf.animateFloat(
        initialValue = 0.35f,
        targetValue  = 0.08f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    Box(
        modifier = Modifier
            .size(baseSize)
            .scale(scale)
            .alpha(alpha)
            .background(color, CircleShape)
    )
}

// ──────────────────────────────────────────────────────────────
//  AnimatedCard (slide-in + fade — gentle entry, not flashy)
// ──────────────────────────────────────────────────────────────

@Composable
fun AnimatedCard(
    modifier: Modifier = Modifier,
    delayMs: Long = 0,
    containerColor: Color = CardWhite,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMs)
        visible = true
    }
    val alpha by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = tween(350)
    )
    val offsetY by animateFloatAsState(
        targetValue   = if (visible) 0f else 20f,
        animationSpec = tween(350)
    )

    Card(
        modifier = modifier
            .alpha(alpha)
            .padding(top = offsetY.dp),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        content()
    }
}

// ──────────────────────────────────────────────────────────────
//  Primary Action Button (Emergency Red gradient, large)
// ──────────────────────────────────────────────────────────────

@Composable
fun PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    text: String
) {
    val bg = if (enabled) SoftRedGradient else Brush.horizontalGradient(
        listOf(Color(0xFFBDBDBD), Color(0xFFBDBDBD))
    )
    Button(
        onClick  = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        enabled  = enabled,
        shape    = RoundedCornerShape(14.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bg, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(22.dp),
                    color       = PureWhite,
                    strokeWidth = 2.dp
                )
            } else {
                Text(text, color = PureWhite, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────
//  Styled TextField  (soft, non-intimidating)
// ──────────────────────────────────────────────────────────────

@Composable
fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value                = value,
        onValueChange        = onValueChange,
        label                = { Text(label, color = TextSecondary) },
        singleLine           = singleLine,
        modifier             = modifier.fillMaxWidth(),
        keyboardOptions      = keyboardOptions,
        visualTransformation = visualTransformation,
        shape                = RoundedCornerShape(12.dp),
        colors               = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = EmergencyRed,
            unfocusedBorderColor = DividerGray,
            cursorColor          = EmergencyRed,
            focusedLabelColor    = EmergencyRed
        )
    )
}

// ──────────────────────────────────────────────────────────────
//  Section Header (clean left accent bar)
// ──────────────────────────────────────────────────────────────

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(18.dp)
                .background(EmergencyRed, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
    }
}

// ──────────────────────────────────────────────────────────────
//  Pastel Action Card  (for dashboard grid)
// ──────────────────────────────────────────────────────────────

@Composable
fun PastelActionCard(
    emoji: String,
    label: String,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    delayMs: Long = 0
) {
    AnimatedCard(
        modifier  = modifier,
        delayMs   = delayMs,
        containerColor = bgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
        }
    }
}
