package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.BoardSize
import com.example.model.BoardThemeSpec
import com.example.model.CustomDesignSpec
import com.example.model.PlayerSymbol
import com.example.model.PowerUpType
import com.example.model.TokenStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val RainbowSpectrumColors = listOf(
    Color(0xFFFF3B5C),
    Color(0xFFFF9F1C),
    Color(0xFFFFE600),
    Color(0xFF2ED573),
    Color(0xFF00D2FF),
    Color(0xFF7B2CBF),
    Color(0xFFFF4D9D),
    Color(0xFFFF3B5C)
)

fun rainbowColorAt(phase: Float): Color {
    val hue = ((phase % 1f) + 1f) % 1f * 360f
    return Color.hsv(hue, 0.88f, 1f)
}

@Composable
fun ShunyaChaukdiBoard(
    board: List<PlayerSymbol?>,
    boardSize: BoardSize,
    winningCells: List<Int>,
    hintedCellIndex: Int?,
    vanishingCellIndex: Int? = null,
    blockedCells: Map<Int, Int> = emptyMap(),
    mysteryCells: Set<Int> = emptySet(),
    activePowerUp: PowerUpType? = null,
    currentTurn: PlayerSymbol = PlayerSymbol.X,
    theme: BoardThemeSpec,
    tokenStyle: TokenStyle,
    customDesignSpec: CustomDesignSpec? = null,
    xColor: Color,
    oColor: Color,
    enabled: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val grid = boardSize.grid
    val lineProgress = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "rainbow_board_anim")
    val rainbowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbow_phase"
    )

    val hintPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_pulse"
    )

    LaunchedEffect(winningCells) {
        if (winningCells.size >= 2) {
            lineProgress.snapTo(0f)
            lineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        } else {
            lineProgress.snapTo(0f)
        }
    }

    val useStudioDesign = customDesignSpec?.enabled == true
    val isRainbowFrame = theme.isRainbow || (useStudioDesign && customDesignSpec?.finish?.name == "RAINBOW_FLOW")

    val boardBorderBrush = if (isRainbowFrame) {
        Brush.sweepGradient(
            listOf(
                rainbowColorAt(rainbowPhase),
                rainbowColorAt(rainbowPhase + 0.2f),
                rainbowColorAt(rainbowPhase + 0.4f),
                rainbowColorAt(rainbowPhase + 0.6f),
                rainbowColorAt(rainbowPhase + 0.8f),
                rainbowColorAt(rainbowPhase)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(theme.cellBorder.copy(alpha = 0.85f), theme.cellBorder.copy(alpha = 0.55f))
        )
    }

    val activeTurnGlow = if (currentTurn == PlayerSymbol.X) xColor else oColor
    val boardBgBrush = if (theme.isRainbow) {
        Brush.radialGradient(
            colors = listOf(
                rainbowColorAt(rainbowPhase).copy(alpha = 0.22f),
                rainbowColorAt(rainbowPhase + 0.35f).copy(alpha = 0.08f)
            )
        )
    } else {
        Brush.radialGradient(
            colors = listOf(
                activeTurnGlow.copy(alpha = if (enabled) 0.14f else 0.05f),
                Color.Transparent
            )
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        shape = RoundedCornerShape(28.dp),
        color = theme.boardSurface,
        border = BorderStroke(if (isRainbowFrame) 2.5.dp else 1.5.dp, boardBorderBrush),
        shadowElevation = 10.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(boardBgBrush)
                .padding(if (grid == 5) 10.dp else 14.dp)
        ) {
            val spacing = when (grid) {
                3 -> 12.dp
                4 -> 8.dp
                else -> 6.dp
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                for (row in 0 until grid) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        for (col in 0 until grid) {
                            val index = row * grid + col
                            val symbol = board.getOrNull(index)
                            val isWinningCell = index in winningCells
                            val isHinted = index == hintedCellIndex && symbol == null
                            val isVanishingNext = index == vanishingCellIndex && symbol != null
                            val isBlocked = index in blockedCells
                            val isMystery = index in mysteryCells && symbol == null && !isBlocked
                            val oppSymbol = if (currentTurn == PlayerSymbol.X) PlayerSymbol.O else PlayerSymbol.X
                            val isBombTarget = activePowerUp == PowerUpType.BOMB && symbol == oppSymbol
                            val isShieldTarget = activePowerUp == PowerUpType.SHIELD && symbol == null && !isBlocked
                            val cellClickable = when (activePowerUp) {
                                PowerUpType.BOMB -> enabled && isBombTarget
                                PowerUpType.SHIELD -> enabled && isShieldTarget
                                else -> enabled && symbol == null && !isBlocked
                            }

                            BoardCell(
                                index = index,
                                symbol = symbol,
                                isWinningCell = isWinningCell,
                                isHinted = isHinted,
                                isVanishingNext = isVanishingNext,
                                isBlocked = isBlocked,
                                isMystery = isMystery,
                                isPowerUpTarget = isBombTarget || isShieldTarget,
                                activePowerUp = activePowerUp,
                                hintPulse = hintPulse,
                                rainbowPhase = rainbowPhase,
                                theme = theme,
                                tokenStyle = tokenStyle,
                                customDesignSpec = customDesignSpec,
                                xColor = xColor,
                                oColor = oColor,
                                grid = grid,
                                enabled = cellClickable,
                                onClick = { onCellClick(index) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                        }
                    }
                }
            }

            if (winningCells.size >= 2 && lineProgress.value > 0f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val firstIdx = winningCells.first()
                    val lastIdx = winningCells.last()

                    val spacingPx = when (grid) {
                        3 -> 12.dp.toPx()
                        4 -> 8.dp.toPx()
                        else -> 6.dp.toPx()
                    }
                    val cellW = (size.width - spacingPx * (grid - 1)) / grid
                    val cellH = (size.height - spacingPx * (grid - 1)) / grid

                    fun cellCenter(idx: Int): Offset {
                        val r = idx / grid
                        val c = idx % grid
                        return Offset(
                            x = c * (cellW + spacingPx) + cellW / 2f,
                            y = r * (cellH + spacingPx) + cellH / 2f
                        )
                    }

                    val start = cellCenter(firstIdx)
                    val end = cellCenter(lastIdx)
                    val currentEnd = Offset(
                        x = start.x + (end.x - start.x) * lineProgress.value,
                        y = start.y + (end.y - start.y) * lineProgress.value
                    )

                    val winColor = if (theme.isRainbow) {
                        rainbowColorAt(rainbowPhase + 0.3f)
                    } else {
                        theme.winHighlight
                    }

                    drawLine(
                        color = winColor.copy(alpha = 0.35f),
                        start = start,
                        end = currentEnd,
                        strokeWidth = 18.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    if (theme.isRainbow) {
                        drawLine(
                            brush = Brush.linearGradient(RainbowSpectrumColors),
                            start = start,
                            end = currentEnd,
                            strokeWidth = 8.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    } else {
                        drawLine(
                            color = winColor,
                            start = start,
                            end = currentEnd,
                            strokeWidth = 8.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    index: Int,
    symbol: PlayerSymbol?,
    isWinningCell: Boolean,
    isHinted: Boolean,
    isVanishingNext: Boolean,
    isBlocked: Boolean,
    isMystery: Boolean,
    isPowerUpTarget: Boolean,
    activePowerUp: PowerUpType?,
    hintPulse: Float,
    rainbowPhase: Float,
    theme: BoardThemeSpec,
    tokenStyle: TokenStyle,
    customDesignSpec: CustomDesignSpec?,
    xColor: Color,
    oColor: Color,
    grid: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawProgress = remember { Animatable(0f) }
    LaunchedEffect(symbol) {
        if (symbol != null) {
            drawProgress.snapTo(0f)
            drawProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        } else {
            drawProgress.snapTo(0f)
        }
    }

    val cellScale by animateFloatAsState(
        targetValue = if (isWinningCell) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cell_scale_$index"
    )

    val dynamicCellBorder = if (theme.isRainbow) {
        rainbowColorAt(rainbowPhase + (index % grid) * 0.14f + (index / grid) * 0.12f)
    } else {
        theme.cellBorder
    }

    val bgColor by animateColorAsState(
        targetValue = when {
            isWinningCell -> theme.winHighlight.copy(alpha = 0.24f)
            isPowerUpTarget -> if (activePowerUp == PowerUpType.BOMB) {
                Color(0xFFFF3B5C).copy(alpha = 0.22f * hintPulse)
            } else {
                Color(0xFF00D2B8).copy(alpha = 0.18f * hintPulse)
            }
            isBlocked -> Color(0xFF282218)
            isHinted -> Color(0xFFFFB800).copy(alpha = 0.16f * hintPulse)
            isVanishingNext -> Color(0xFFFF6B6B).copy(alpha = 0.12f * hintPulse)
            isMystery -> Color(0xFFFFB800).copy(alpha = 0.12f)
            theme.isRainbow -> dynamicCellBorder.copy(alpha = 0.14f)
            else -> theme.cellSurface
        },
        animationSpec = tween(180),
        label = "cell_bg_$index"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isWinningCell -> theme.winHighlight
            isPowerUpTarget -> if (activePowerUp == PowerUpType.BOMB) {
                Color(0xFFFF3B5C).copy(alpha = hintPulse)
            } else {
                Color(0xFF00D2B8).copy(alpha = hintPulse)
            }
            isBlocked -> Color(0xFFFFB800).copy(alpha = 0.75f)
            isHinted -> Color(0xFFFFB800).copy(alpha = hintPulse)
            isVanishingNext -> Color(0xFFFF8FAB).copy(alpha = 0.4f + 0.4f * hintPulse)
            isMystery -> Color(0xFFFFD166).copy(alpha = 0.55f + 0.35f * hintPulse)
            theme.isRainbow -> dynamicCellBorder.copy(alpha = 0.78f)
            else -> theme.cellBorder.copy(alpha = 0.65f)
        },
        animationSpec = tween(180),
        label = "cell_border_$index"
    )

    val cornerRadius = if (customDesignSpec?.enabled == true) {
        val base = when (grid) {
            3 -> 64f
            4 -> 46f
            else -> 36f
        }
        (base * customDesignSpec.frameShape.cornerRatio).dp
    } else {
        when (grid) {
            3 -> 20.dp
            4 -> 14.dp
            else -> 11.dp
        }
    }
    val cellPadding = when (grid) {
        3 -> 18.dp
        4 -> 12.dp
        else -> 9.dp
    }

    val cellLabel = when {
        isBlocked -> "Shield locked cell ${index + 1}"
        symbol == PlayerSymbol.X -> "Cell ${index + 1}, X"
        symbol == PlayerSymbol.O -> "Cell ${index + 1}, O"
        isMystery -> "Mystery bonus cell ${index + 1}"
        isHinted -> "Hinted empty cell ${index + 1}"
        else -> "Empty cell ${index + 1}"
    }

    Surface(
        modifier = modifier
            .scale(cellScale)
            .minimumInteractiveComponentSize()
            .testTag("board_cell_$index")
            .semantics { contentDescription = cellLabel }
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = theme.winHighlight),
                onClick = onClick
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = bgColor,
        border = BorderStroke(
            width = when {
                isWinningCell || isHinted || isPowerUpTarget -> 2.2.dp
                theme.isRainbow -> 1.5.dp
                else -> 1.2.dp
            },
            color = borderColor
        ),
        tonalElevation = if (symbol != null) 4.dp else 1.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (customDesignSpec?.enabled == true) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCustomCellPattern(
                        pattern = customDesignSpec.cellPattern,
                        accent = theme.cellBorder,
                        phase = rainbowPhase
                    )
                }
            }

            if (isBlocked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = Color(0xFFFFB800),
                    modifier = Modifier.size(if (grid >= 4) 22.dp else 28.dp)
                )
            } else if (isMystery && symbol == null) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Bonus cell",
                    tint = Color(0xFFFFD166).copy(alpha = 0.55f + 0.45f * hintPulse),
                    modifier = Modifier.size(if (grid >= 4) 18.dp else 24.dp)
                )
            }

            if (isHinted && symbol == null && !isBlocked) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(cellPadding)
                ) {
                    drawCircle(
                        color = Color(0xFFFFB800).copy(alpha = hintPulse),
                        radius = size.minDimension * 0.34f,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }
            if (symbol != null) {
                val effectiveX = if (isVanishingNext) xColor.copy(alpha = 0.42f) else xColor
                val effectiveO = if (isVanishingNext) oColor.copy(alpha = 0.42f) else oColor
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(cellPadding)
                ) {
                    if (customDesignSpec?.enabled == true) {
                        drawCustomDesignToken(
                            symbol = symbol,
                            spec = customDesignSpec,
                            xColor = effectiveX,
                            oColor = effectiveO,
                            progress = drawProgress.value,
                            rainbowPhase = rainbowPhase
                        )
                    } else {
                        drawTokenSymbol(
                            symbol = symbol,
                            tokenStyle = tokenStyle,
                            xColor = effectiveX,
                            oColor = effectiveO,
                            progress = drawProgress.value,
                            rainbowPhase = rainbowPhase
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TokenPreviewBox(
    symbol: PlayerSymbol,
    tokenStyle: TokenStyle,
    xColor: Color,
    oColor: Color,
    modifier: Modifier = Modifier,
    customDesignSpec: CustomDesignSpec? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "preview_rainbow")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "preview_phase"
    )

    Canvas(modifier = modifier.size(34.dp)) {
        if (customDesignSpec != null) {
            drawCustomDesignToken(
                symbol = symbol,
                spec = customDesignSpec,
                xColor = xColor,
                oColor = oColor,
                progress = 1f,
                rainbowPhase = phase
            )
        } else {
            drawTokenSymbol(
                symbol = symbol,
                tokenStyle = tokenStyle,
                xColor = xColor,
                oColor = oColor,
                progress = 1f,
                rainbowPhase = phase
            )
        }
    }
}

private fun DrawScope.drawTokenSymbol(
    symbol: PlayerSymbol,
    tokenStyle: TokenStyle,
    xColor: Color,
    oColor: Color,
    progress: Float,
    rainbowPhase: Float = 0f
) {
    val w = size.width
    val h = size.height
    val baseStroke = size.minDimension * 0.18f

    val effectiveXColor = if (tokenStyle == TokenStyle.GOLD_CROWN) Color(0xFFFFC107) else xColor
    val effectiveOColor = if (tokenStyle == TokenStyle.GOLD_CROWN) Color(0xFFE2E8F0) else oColor

    val ramboBrush = Brush.linearGradient(
        colors = listOf(
            rainbowColorAt(rainbowPhase),
            rainbowColorAt(rainbowPhase + 0.25f),
            rainbowColorAt(rainbowPhase + 0.55f),
            rainbowColorAt(rainbowPhase + 0.8f)
        ),
        start = Offset(0f, 0f),
        end = Offset(w, h)
    )

    when (symbol) {
        PlayerSymbol.X -> {
            val leg1Progress = (progress * 2f).coerceIn(0f, 1f)
            val leg2Progress = ((progress - 0.5f) * 2f).coerceIn(0f, 1f)

            fun drawXPass(color: Color, strokeWidth: Float, cap: StrokeCap = StrokeCap.Round) {
                if (leg1Progress > 0f) {
                    drawLine(
                        color = color,
                        start = Offset(0f, 0f),
                        end = Offset(w * leg1Progress, h * leg1Progress),
                        strokeWidth = strokeWidth,
                        cap = cap
                    )
                }
                if (leg2Progress > 0f) {
                    drawLine(
                        color = color,
                        start = Offset(w, 0f),
                        end = Offset(w - w * leg2Progress, h * leg2Progress),
                        strokeWidth = strokeWidth,
                        cap = cap
                    )
                }
            }

            fun drawXBrush(brush: Brush, strokeWidth: Float, cap: StrokeCap = StrokeCap.Round) {
                if (leg1Progress > 0f) {
                    drawLine(
                        brush = brush,
                        start = Offset(0f, 0f),
                        end = Offset(w * leg1Progress, h * leg1Progress),
                        strokeWidth = strokeWidth,
                        cap = cap
                    )
                }
                if (leg2Progress > 0f) {
                    drawLine(
                        brush = brush,
                        start = Offset(w, 0f),
                        end = Offset(w - w * leg2Progress, h * leg2Progress),
                        strokeWidth = strokeWidth,
                        cap = cap
                    )
                }
            }

            when (tokenStyle) {
                TokenStyle.CLASSIC -> drawXPass(effectiveXColor, baseStroke)
                TokenStyle.NEON_GLOW -> {
                    drawXPass(effectiveXColor.copy(alpha = 0.28f), baseStroke * 1.9f)
                    drawXPass(effectiveXColor, baseStroke * 0.95f)
                    drawXPass(Color.White.copy(alpha = 0.85f), baseStroke * 0.34f)
                }
                TokenStyle.ROYAL_GEM -> {
                    drawXPass(effectiveXColor, baseStroke * 1.05f)
                    drawXPass(Color.White.copy(alpha = 0.4f), baseStroke * 0.35f)
                    if (progress > 0.8f) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.8f),
                            radius = baseStroke * 0.34f,
                            center = Offset(w / 2f, h / 2f)
                        )
                    }
                }
                TokenStyle.GOLD_CROWN -> {
                    drawXPass(Color(0xFFB37700), baseStroke * 1.15f)
                    drawXPass(effectiveXColor, baseStroke * 0.85f)
                    drawXPass(Color(0xFFFFF3C4).copy(alpha = 0.72f), baseStroke * 0.28f)
                }
                TokenStyle.FIRE_AND_ICE -> {
                    val flameBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFF2E63), Color(0xFFFF7A00), Color(0xFFFFE600))
                    )
                    drawXPass(Color(0xFFFF5400).copy(alpha = 0.3f), baseStroke * 1.8f)
                    drawXBrush(flameBrush, baseStroke * 1.05f)
                    drawXPass(Color(0xFFFFF3B0), baseStroke * 0.3f)
                }
                TokenStyle.PIXEL_ARCADE -> {
                    drawXPass(effectiveXColor, baseStroke * 1.05f, cap = StrokeCap.Square)
                    drawXPass(Color.White.copy(alpha = 0.3f), baseStroke * 0.32f, cap = StrokeCap.Square)
                }
                TokenStyle.STARLIGHT_CREST -> {
                    drawXPass(effectiveXColor, baseStroke * 0.95f)
                    drawXPass(Color.White.copy(alpha = 0.65f), baseStroke * 0.26f)
                    if (progress > 0.8f) {
                        val c = Offset(w / 2f, h / 2f)
                        val r = baseStroke * 0.7f
                        drawLine(Color.White, Offset(c.x - r, c.y), Offset(c.x + r, c.y), baseStroke * 0.22f, StrokeCap.Round)
                        drawLine(Color.White, Offset(c.x, c.y - r), Offset(c.x, c.y + r), baseStroke * 0.22f, StrokeCap.Round)
                    }
                }
                TokenStyle.COSMIC_DUAL -> {
                    drawXPass(effectiveXColor, baseStroke * 1.25f)
                    drawXPass(Color(0xFF0D1322), baseStroke * 0.55f)
                    drawXPass(Color.White.copy(alpha = 0.85f), baseStroke * 0.2f)
                }
                TokenStyle.RAMBO_DESIGN -> {
                    // Animated Rainbow tactical outer glow, sharp beveled core & central diamond crest
                    drawXBrush(ramboBrush, baseStroke * 2.0f, cap = StrokeCap.Butt)
                    drawXPass(Color(0xFF0B1020), baseStroke * 1.15f, cap = StrokeCap.Butt)
                    drawXBrush(ramboBrush, baseStroke * 0.82f, cap = StrokeCap.Round)
                    drawXPass(Color.White.copy(alpha = 0.9f), baseStroke * 0.25f, cap = StrokeCap.Round)
                    if (progress > 0.75f) {
                        val c = Offset(w / 2f, h / 2f)
                        val d = baseStroke * 0.65f
                        val diamond = Path().apply {
                            moveTo(c.x, c.y - d)
                            lineTo(c.x + d, c.y)
                            lineTo(c.x, c.y + d)
                            lineTo(c.x - d, c.y)
                            close()
                        }
                        drawPath(diamond, brush = ramboBrush)
                        drawCircle(Color.White, radius = d * 0.35f, center = c)
                    }
                }
            }
        }

        PlayerSymbol.O -> {
            val sweep = 360f * progress
            val inset = baseStroke / 2f
            val arcSize = Size(w - baseStroke, h - baseStroke)
            val topLeft = Offset(inset, inset)

            when (tokenStyle) {
                TokenStyle.CLASSIC -> {
                    drawArc(
                        color = effectiveOColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke, cap = StrokeCap.Round)
                    )
                }
                TokenStyle.NEON_GLOW -> {
                    drawArc(
                        color = effectiveOColor.copy(alpha = 0.28f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 1.9f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = effectiveOColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.95f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.85f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.34f, cap = StrokeCap.Round)
                    )
                }
                TokenStyle.ROYAL_GEM -> {
                    drawArc(
                        color = effectiveOColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 1.05f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.42f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.35f, cap = StrokeCap.Round)
                    )
                }
                TokenStyle.GOLD_CROWN -> {
                    drawArc(
                        color = Color(0xFF64748B),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 1.15f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = effectiveOColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.85f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.7f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.25f, cap = StrokeCap.Round)
                    )
                }
                TokenStyle.FIRE_AND_ICE -> {
                    val iceBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFF00F5D4), Color(0xFF4CC9F0), Color(0xFFE0FBFC))
                    )
                    drawArc(
                        color = Color(0xFF4CC9F0).copy(alpha = 0.28f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 1.8f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = iceBrush,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 1.05f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.3f, cap = StrokeCap.Round)
                    )
                }
                TokenStyle.PIXEL_ARCADE -> {
                    drawRect(
                        color = effectiveOColor,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke)
                    )
                    drawRect(
                        color = Color.White.copy(alpha = 0.35f),
                        topLeft = Offset(inset + baseStroke * 0.25f, inset + baseStroke * 0.25f),
                        size = Size(arcSize.width - baseStroke * 0.5f, arcSize.height - baseStroke * 0.5f),
                        style = Stroke(width = baseStroke * 0.24f)
                    )
                }
                TokenStyle.STARLIGHT_CREST -> {
                    drawArc(
                        color = effectiveOColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.95f, cap = StrokeCap.Round)
                    )
                    if (progress > 0.7f) {
                        val r = arcSize.width / 2f
                        val c = Offset(w / 2f, h / 2f)
                        for (k in 0..3) {
                            val ang = (k * 90.0) * PI / 180.0
                            val sx = c.x + (r * cos(ang)).toFloat()
                            val sy = c.y + (r * sin(ang)).toFloat()
                            drawCircle(Color.White, radius = baseStroke * 0.28f, center = Offset(sx, sy))
                        }
                    }
                }
                TokenStyle.COSMIC_DUAL -> {
                    drawArc(
                        color = effectiveOColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 1.25f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF0D1322),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.55f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.85f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.2f, cap = StrokeCap.Round)
                    )
                }
                TokenStyle.RAMBO_DESIGN -> {
                    // Animated Rainbow armored ring + segmented inner ring & four tactical diamond pips
                    drawArc(
                        brush = ramboBrush,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 1.95f, cap = StrokeCap.Butt)
                    )
                    drawArc(
                        color = Color(0xFF0B1020),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 1.1f, cap = StrokeCap.Butt)
                    )
                    drawArc(
                        brush = ramboBrush,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.78f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.9f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke * 0.22f, cap = StrokeCap.Round)
                    )
                    if (progress > 0.75f) {
                        val r = arcSize.width / 2f
                        val c = Offset(w / 2f, h / 2f)
                        for (k in 0..3) {
                            val ang = (k * 90.0 + 45.0) * PI / 180.0
                            val sx = c.x + (r * cos(ang)).toFloat()
                            val sy = c.y + (r * sin(ang)).toFloat()
                            drawCircle(Color.White, radius = baseStroke * 0.26f, center = Offset(sx, sy))
                        }
                    }
                }
            }
        }
    }
}
