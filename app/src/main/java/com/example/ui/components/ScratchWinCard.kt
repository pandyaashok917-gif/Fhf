package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight
import kotlin.random.Random

private enum class ScratchPrizeTier(val label: String, val coins: Int, val powerUp: Boolean, val accent: Color) {
    CROWN_JACKPOT("Royal Crown Trio", 750, true, Color(0xFFFFB800)),
    DIAMOND_TRIO("Diamond Spark Trio", 450, false, Color(0xFF4CC9F0)),
    BOLT_TRIO("Power Bolt Trio", 300, true, Color(0xFF00D2B8)),
    LUCKY_COINS("Lucky Gold Bonus", 180, false, Color(0xFFFF9F1C))
}

@Composable
fun ScratchWinCard(
    isScratchAvailable: Boolean,
    cooldownRemainingMs: Long = 0L,
    onClaimScratch: (coins: Int, bonusPowerUp: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var roundKey by remember { mutableIntStateOf(0) }
    val selectedTier = remember(roundKey) {
        when (Random.nextInt(100)) {
            in 0..14 -> ScratchPrizeTier.CROWN_JACKPOT
            in 15..39 -> ScratchPrizeTier.DIAMOND_TRIO
            in 40..69 -> ScratchPrizeTier.BOLT_TRIO
            else -> ScratchPrizeTier.LUCKY_COINS
        }
    }
    val winSym = when (selectedTier) {
        ScratchPrizeTier.CROWN_JACKPOT -> 0
        ScratchPrizeTier.DIAMOND_TRIO -> 1
        ScratchPrizeTier.BOLT_TRIO -> 2
        ScratchPrizeTier.LUCKY_COINS -> 3
    }
    val cardGrid = remember(roundKey) {
        val list = MutableList(9) {
            listOf(0, 1, 2, 3).random()
        }
        val positions = (0 until 9).shuffled().take(3)
        positions.forEach { list[it] = winSym }
        list.toList()
    }

    val scratchPoints = remember(roundKey) { mutableStateListOf<Offset>() }
    var cardSize by remember { mutableStateOf(IntSize.Zero) }
    var revealedDone by remember(roundKey) { mutableStateOf(false) }

    fun triggerReveal() {
        if (!revealedDone && isScratchAvailable) {
            revealedDone = true
            onClaimScratch(selectedTier.coins, selectedTier.powerUp)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.5.dp, SaffronGold.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Golden Scratch & Win",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmGoldLight
                    )
                    val totalSecs = (cooldownRemainingMs / 1000L).coerceAtLeast(0L)
                    val mins = totalSecs / 60L
                    val secs = totalSecs % 60L
                    val timerText = String.format("%02d:%02d", mins, secs)
                    Text(
                        text = if (isScratchAvailable) {
                            "Rub your finger across the gold foil to reveal prizes!"
                        } else {
                            "Recharging golden foil ($timerText) • Next card unlocks soon"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isScratchAvailable) ArcadeEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (revealedDone || !isScratchAvailable) {
                    val totalSecs = (cooldownRemainingMs / 1000L).coerceAtLeast(0L)
                    val timerBadge = String.format("%02d:%02d", totalSecs / 60L, totalSecs % 60L)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArcadeEmerald.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ArcadeEmerald)
                    ) {
                        Text(
                            text = if (revealedDone) "+${selectedTier.coins} Won" else timerBadge,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ArcadeEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .onSizeChanged { cardSize = it }
            ) {
                // Underlying revealed 3x3 prize grid
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0E162B),
                    border = BorderStroke(1.5.dp, selectedTier.accent.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (r in 0 until 3) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (c in 0 until 3) {
                                    val sym = cardGrid[r * 3 + c]
                                    val isWinningTile = revealedDone && sym == winSym
                                    val (icon, tint) = when (sym) {
                                        0 -> Icons.Rounded.EmojiEvents to SaffronGold
                                        1 -> Icons.Rounded.Diamond to Color(0xFF4CC9F0)
                                        2 -> Icons.Rounded.Bolt to ShunyaTeal
                                        else -> Icons.Rounded.AutoAwesome to Color(0xFFFF9F1C)
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize(),
                                        shape = RoundedCornerShape(10.dp),
                                        color = tint.copy(alpha = if (isWinningTile) 0.30f else 0.14f),
                                        border = BorderStroke(
                                            width = if (isWinningTile) 1.8.dp else 1.dp,
                                            color = tint.copy(alpha = if (isWinningTile) 1f else 0.4f)
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = tint,
                                                modifier = Modifier.size(if (isWinningTile) 27.dp else 24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Scratchable Metallic Gold Foil Layer
                if (!revealedDone && isScratchAvailable) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .pointerInput(roundKey, isScratchAvailable) {
                                detectTapGestures { offset ->
                                    scratchPoints.add(offset)
                                    if (scratchPoints.size >= 18) triggerReveal()
                                }
                            }
                            .pointerInput(roundKey, isScratchAvailable) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    scratchPoints.add(change.position)
                                    if (scratchPoints.size >= 26) triggerReveal()
                                }
                            }
                    ) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFE6A800),
                                    Color(0xFFFFDF73),
                                    Color(0xFFD49200),
                                    Color(0xFFFFD15C)
                                )
                            )
                        )
                        // Subtle foil diagonal stripes
                        val stripeStep = 28.dp.toPx()
                        var sx = -size.height
                        while (sx < size.width + size.height) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.18f),
                                start = Offset(sx, size.height),
                                end = Offset(sx + size.height, 0f),
                                strokeWidth = 6.dp.toPx()
                            )
                            sx += stripeStep
                        }
                        // Erase touched areas with BlendMode.Clear
                        val eraserRadius = 26.dp.toPx()
                        for (pt in scratchPoints) {
                            drawCircle(
                                color = Color.Transparent,
                                radius = eraserRadius,
                                center = pt,
                                blendMode = BlendMode.Clear
                            )
                        }
                    }

                    if (scratchPoints.size < 4) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = "Rub to scratch",
                                tint = Color(0xFF281900),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RUB TO SCRATCH GOLD FOIL",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF281900)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (revealedDone) {
                        "${selectedTier.label}: +${selectedTier.coins} Coins" +
                            if (selectedTier.powerUp) " + 1 Power-Up!" else ""
                    } else {
                        "Win up to 750 Coins + Power-Ups"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (revealedDone) selectedTier.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )

                if (!revealedDone && isScratchAvailable) {
                    OutlinedButton(
                        onClick = { triggerReveal() },
                        modifier = Modifier.testTag("scratch_reveal_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SaffronGold)
                    ) {
                        Text("Quick Reveal", color = WarmGoldLight)
                    }
                } else if (revealedDone && isScratchAvailable) {
                    Button(
                        onClick = { roundKey++ },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronGold)
                    ) {
                        Text("Next Card", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }
}
