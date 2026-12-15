package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Grid4x4
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlayerAvatar
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight
import kotlinx.coroutines.delay

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.MilitaryTech

@Composable
fun ShunyaBrandLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    cornerRadius: Dp = 12.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.linearGradient(
                listOf(WarmGoldLight, SaffronGold, ShunyaTeal)
            )
        ),
        shadowElevation = 6.dp,
        color = Color(0xFF0A1229)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_shunya_logo),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(cornerRadius))
        )
    }
}

@Composable
fun SplashLogoOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val logoScale = remember { Animatable(0.76f) }
    val infiniteTransition = rememberInfiniteTransition(label = "splash_halo")
    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rot"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    LaunchedEffect(visible) {
        if (visible) {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
            )
            delay(850L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(350))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1A2952), Color(0xFF0D152C), MidnightNavy)
                    )
                )
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SaffronGold.copy(alpha = 0.24f * glowPulse),
                                    ShunyaTeal.copy(alpha = 0.12f * glowPulse),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension * 0.5f
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .size(190.dp)
                            .rotate(haloRotation)
                    ) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(
                                    SaffronGold,
                                    Color.Transparent,
                                    ShunyaTeal,
                                    Color.Transparent,
                                    WarmGoldLight,
                                    SaffronGold
                                )
                            ),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(164.dp)
                            .scale(logoScale.value),
                        shape = RoundedCornerShape(38.dp),
                        border = BorderStroke(
                            width = 2.6.dp,
                            brush = Brush.linearGradient(listOf(WarmGoldLight, SaffronGold, ShunyaTeal))
                        ),
                        shadowElevation = 18.dp,
                        color = Color(0xFF0A1229)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_shunya_logo),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.displayLarge,
                    color = WarmGoldLight
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.app_tagline).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = ShunyaTeal
                )
            }
        }
    }
}

@Composable
fun AvatarEmblem(
    avatar: PlayerAvatar,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (avatar) {
        PlayerAvatar.CROWN -> Icons.Rounded.EmojiEvents
        PlayerAvatar.BOLT -> Icons.Rounded.Bolt
        PlayerAvatar.FLAME -> Icons.Rounded.LocalFireDepartment
        PlayerAvatar.STAR -> Icons.Rounded.Star
        PlayerAvatar.DIAMOND -> Icons.Rounded.Diamond
        PlayerAvatar.SHIELD -> Icons.Rounded.Shield
    }

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = avatar.accent.copy(alpha = 0.18f),
        border = BorderStroke(1.5.dp, avatar.accent)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = avatar.title,
                tint = avatar.accent,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

@Composable
fun RulesGuideDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ShunyaBrandLogoBadge(size = 34.dp, cornerRadius = 10.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text("How to Play Shunya Chaukdi")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RuleItem(
                    icon = Icons.Rounded.Autorenew,
                    color = Color(0xFFFF4D9D),
                    title = "Reverse Trap (Misère)",
                    desc = "Avoid completing 3-in-a-row! Whoever finishes a line loses instantly — force your rival into completing one!"
                )
                RuleItem(
                    icon = Icons.Rounded.MilitaryTech,
                    color = SaffronGold,
                    title = "3-Round Knockout Cup",
                    desc = "Open Arena → Cup Bracket to enter Bronze, Gold, or Royal knockouts (Quarterfinal → Semifinal → Grand Final) for up to 2,500 Coins!"
                )
                RuleItem(
                    icon = Icons.Rounded.Layers,
                    color = Color(0xFFFF9F1C),
                    title = "Size Clash (Big Eats Small)",
                    desc = "Pick Small, Medium, or Large tokens! Drop Large pieces right over opponent's smaller pieces to capture their square!"
                )
                RuleItem(
                    icon = Icons.Rounded.Grid4x4,
                    color = Color(0xFF9D4EDD),
                    title = "Ultimate 9×9 Meta-Board",
                    desc = "9 mini-boards in one grand battle! Your move picks which mini-board your opponent must play in next. Win 3 mini-boards in a row!"
                )
                RuleItem(
                    icon = Icons.Rounded.SportsMma,
                    color = Color(0xFFFF5A5F),
                    title = "Boss Arena, Scratch & 8 Puzzles",
                    desc = "Fight 5 Championship Bosses, rub Golden Scratch Cards, and solve 8 Brain Puzzles in Arcade Zone!"
                )
                RuleItem(
                    icon = Icons.Rounded.AllInclusive,
                    color = ShunyaTeal,
                    title = "Infinity Twist & Gravity Drop",
                    desc = "Try Infinity (oldest piece vanishes) or Gravity Drop (tokens drop down columns), plus 3×3, 4×4, and 5×5 boards!"
                )
                RuleItem(
                    icon = Icons.Rounded.Bolt,
                    color = Color(0xFFFFB800),
                    title = "Tactical Power-Ups & Mystery Tiles",
                    desc = "Use Blast Bomb, Shield Lock, or 2× Double Move to turn any match, and claim glowing Mystery Tiles for bonus coins!"
                )
                RuleItem(
                    icon = Icons.Rounded.ColorLens,
                    color = Color(0xFFA6FF4D),
                    title = "1,00,000+ Color & Design Studio",
                    desc = "Touch-drag 1,00,000+ live colors, mix 1,00,000+ designs, apply Royal Curated Combos, and save your Favorite Mixes!"
                )
                RuleItem(
                    icon = Icons.Rounded.Timer,
                    color = Color(0xFF4CC9F0),
                    title = "Fever Multiplier & Royal Trophies",
                    desc = "Build win streaks up to 2.0× Coin Fever and unlock all 7 Royal Trophies on your Career page!"
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It", color = SaffronGold, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun RuleItem(
    icon: ImageVector,
    color: Color,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = color.copy(alpha = 0.16f),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
