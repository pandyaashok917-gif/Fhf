package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmGoldLight
import kotlinx.coroutines.launch
import kotlin.random.Random

private val wheelSegments = listOf(
    100 to Color(0xFF3A86FF),
    250 to Color(0xFF00D2B8),
    500 to Color(0xFFFFB800),
    150 to Color(0xFFFF5A5F),
    1000 to Color(0xFF9D4EDD),
    200 to Color(0xFF2ED573),
    2500 to Color(0xFFFF2E63),
    350 to Color(0xFFFF9F1C)
)

@Composable
fun LuckySpinWheelCard(
    isSpinAvailable: Boolean,
    lastSpinReward: Int?,
    onSpinComplete: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.2.dp, SaffronGold.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(94.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sweep = 360f / wheelSegments.size
                    val radius = size.minDimension / 2f
                    val topLeft = Offset(0f, 0f)
                    val arcSize = Size(size.width, size.height)

                    rotate(degrees = rotation.value, pivot = center) {
                        wheelSegments.forEachIndexed { index, (_, color) ->
                            drawArc(
                                color = color,
                                startAngle = index * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = topLeft,
                                size = arcSize
                            )
                            drawArc(
                                color = Color(0xFF0D1322),
                                startAngle = index * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }

                    // Center hub
                    drawCircle(
                        color = Color(0xFF0D1322),
                        radius = radius * 0.24f,
                        center = center
                    )
                    drawCircle(
                        color = SaffronGold,
                        radius = radius * 0.16f,
                        center = center
                    )

                    // Top pointer triangle
                    val pointer = Path().apply {
                        moveTo(center.x, 12.dp.toPx())
                        lineTo(center.x - 8.dp.toPx(), -2.dp.toPx())
                        lineTo(center.x + 8.dp.toPx(), -2.dp.toPx())
                        close()
                    }
                    drawPath(path = pointer, color = Color.White)
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lucky Coin Spin",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmGoldLight
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = when {
                        isSpinning -> "Spinning for Gold Coins…"
                        isSpinAvailable -> "Win 100 to 2,500 Coins!"
                        lastSpinReward != null -> "Last win: +$lastSpinReward • Recharges in 30m"
                        else -> "Recharging • Play matches to earn more!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSpinAvailable) ArcadeEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (!isSpinAvailable || isSpinning) return@Button
                        isSpinning = true
                        scope.launch {
                            val chosenIndex = Random.nextInt(wheelSegments.size)
                            val sweep = 360f / wheelSegments.size
                            val targetMidAngle = chosenIndex * sweep + sweep / 2f
                            val desiredMod = (360f - targetMidAngle) % 360f
                            val currentMod = ((rotation.value % 360f) + 360f) % 360f
                            val delta = ((desiredMod - currentMod) + 360f) % 360f
                            val totalSpin = rotation.value + 1440f + delta

                            rotation.animateTo(
                                targetValue = totalSpin,
                                animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing)
                            )
                            val reward = wheelSegments[chosenIndex].first
                            onSpinComplete(reward)
                            isSpinning = false
                        }
                    },
                    enabled = isSpinAvailable && !isSpinning,
                    modifier = Modifier.testTag("lucky_spin_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSpinAvailable) "Spin Now" else "Cooldown",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
