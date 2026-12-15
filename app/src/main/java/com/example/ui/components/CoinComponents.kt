package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmGoldLight
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GoldCoinIcon(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(WarmGoldLight, SaffronGold, Color(0xFFD48800)),
                start = Offset(0f, 0f),
                end = Offset(this.size.width, this.size.height)
            ),
            radius = radius,
            center = center
        )

        drawCircle(
            color = Color(0xFFFFF3C4),
            radius = radius * 0.74f,
            center = center,
            style = Stroke(width = radius * 0.14f)
        )

        val innerR = radius * 0.28f
        drawCircle(
            color = Color(0xFF9C5E00),
            radius = innerR,
            center = center
        )
        drawCircle(
            color = WarmGoldLight,
            radius = innerR * 0.5f,
            center = Offset(center.x - innerR * 0.2f, center.y - innerR * 0.2f)
        )
    }
}

@Composable
fun CoinWalletPill(
    balance: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedBalance by animateIntAsState(
        targetValue = balance,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "coin_balance_anim"
    )

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("coin_wallet_pill")
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.2.dp, SaffronGold.copy(alpha = 0.65f)),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            GoldCoinIcon(size = 20.dp)
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = formatCoins(animatedBalance),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = WarmGoldLight
            )
        }
    }
}

fun formatCoins(value: Int): String {
    return when {
        value >= 1000 -> String.format("%,d", value)
        else -> value.toString()
    }
}

@Composable
fun CoinCelebrationToast(
    message: String?,
    triggerTick: Int,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(triggerTick, message) {
        if (triggerTick > 0 && !message.isNullOrBlank()) {
            visible = true
            delay(2100L)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible && !message.isNullOrBlank(),
        modifier = modifier,
        enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.65f)) + slideInVertically { -it / 2 },
        exit = fadeOut(tween(220)) + slideOutVertically { -it / 2 }
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = SaffronGold,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val xFrac: Float,
    val speed: Float,
    val angleOffset: Float,
    val sizeDp: Float,
    val color: Color,
    val drift: Float
)

@Composable
fun WinConfettiOverlay(
    triggerTick: Int,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    var active by remember { mutableStateOf(false) }

    val particles = remember(triggerTick) {
        val palette = listOf(
            Color(0xFFFFB800),
            Color(0xFFFF5A5F),
            Color(0xFF00D2B8),
            Color(0xFF4CC9F0),
            Color(0xFFA6FF4D),
            Color(0xFFFF4D9D)
        )
        val rng = Random(triggerTick * 37 + 13)
        List(44) {
            ConfettiParticle(
                xFrac = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.7f,
                angleOffset = rng.nextFloat() * 360f,
                sizeDp = 6f + rng.nextFloat() * 6f,
                color = palette[it % palette.size],
                drift = (rng.nextFloat() - 0.5f) * 90f
            )
        }
    }

    LaunchedEffect(triggerTick) {
        if (triggerTick > 0) {
            active = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1800, easing = LinearEasing)
            )
            active = false
        }
    }

    if (active) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = if (t > 0.75f) ((1f - t) / 0.25f).coerceIn(0f, 1f) else 1f
            particles.forEach { p ->
                val x = p.xFrac * size.width + sin(t * 6f + p.angleOffset) * 18f + p.drift * t
                val y = -20f + t * size.height * 1.05f * p.speed
                val rot = p.angleOffset + t * 420f
                val s = p.sizeDp.dp.toPx()
                rotate(degrees = rot, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - s / 2f, y - s / 2f),
                        size = Size(s, s * 0.6f)
                    )
                }
            }
        }
    }
}
