package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.ShunyaChaukdiEngine
import com.example.model.BoardPiece
import com.example.model.BoardThemeSpec
import com.example.model.CustomDesignSpec
import com.example.model.PieceSize
import com.example.model.PlayerSymbol
import com.example.model.PowerUpType
import com.example.model.TokenStyle
import com.example.model.UltimateBoardState
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.ChaukdiCoral
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight

@Composable
fun SizeClashBoardAndTray(
    stacks: List<List<BoardPiece>>,
    winningCells: List<Int>,
    hintedCellIndex: Int?,
    blockedCells: Map<Int, Int>,
    activePowerUp: PowerUpType?,
    currentTurn: PlayerSymbol,
    selectedPieceSize: PieceSize,
    xInventory: Map<PieceSize, Int>,
    oInventory: Map<PieceSize, Int>,
    theme: BoardThemeSpec,
    tokenStyle: TokenStyle,
    customDesignSpec: CustomDesignSpec?,
    xColor: Color,
    oColor: Color,
    enabled: Boolean,
    onSelectPieceSize: (PieceSize) -> Unit,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lineProgress = remember { Animatable(0f) }
    val infiniteTransition = rememberInfiniteTransition(label = "size_clash_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val rainbowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "rainbow"
    )

    LaunchedEffect(winningCells) {
        if (winningCells.size >= 2) {
            lineProgress.snapTo(0f)
            lineProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        } else {
            lineProgress.snapTo(0f)
        }
    }

    val activeInventory = if (currentTurn == PlayerSymbol.X) xInventory else oInventory
    val activeColor = if (currentTurn == PlayerSymbol.X) xColor else oColor

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(28.dp),
            color = theme.boardSurface,
            border = BorderStroke(
                width = if (theme.isRainbow) 2.2.dp else 1.5.dp,
                brush = if (theme.isRainbow) Brush.sweepGradient(RainbowSpectrumColors)
                else Brush.linearGradient(listOf(theme.cellBorder, theme.cellBorder.copy(alpha = 0.55f)))
            ),
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                activeColor.copy(alpha = if (enabled) 0.14f else 0.05f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (row in 0 until 3) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (col in 0 until 3) {
                                val index = row * 3 + col
                                val stack = stacks.getOrNull(index).orEmpty()
                                val topPiece = stack.lastOrNull()
                                val isBlocked = index in blockedCells
                                val isWinningCell = index in winningCells
                                val isHinted = index == hintedCellIndex
                                val oppSymbol = if (currentTurn == PlayerSymbol.X) PlayerSymbol.O else PlayerSymbol.X
                                val canGobble = activePowerUp == null && enabled &&
                                    (activeInventory[selectedPieceSize] ?: 0) > 0 &&
                                    ShunyaChaukdiEngine.canPlaceSizeClash(
                                        stacks = stacks,
                                        index = index,
                                        pieceSize = selectedPieceSize,
                                        symbol = currentTurn,
                                        blockedCells = blockedCells.keys
                                    )
                                val isBombTarget = activePowerUp == PowerUpType.BOMB && topPiece?.symbol == oppSymbol
                                val isShieldTarget = activePowerUp == PowerUpType.SHIELD && topPiece == null && !isBlocked
                                val cellClickable = when (activePowerUp) {
                                    PowerUpType.BOMB -> enabled && isBombTarget
                                    PowerUpType.SHIELD -> enabled && isShieldTarget
                                    else -> canGobble
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .minimumInteractiveComponentSize()
                                        .testTag("size_clash_cell_$index")
                                        .clickable(
                                            enabled = cellClickable,
                                            role = Role.Button,
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = theme.winHighlight),
                                            onClick = { onCellClick(index) }
                                        ),
                                    shape = RoundedCornerShape(20.dp),
                                    color = when {
                                        isWinningCell -> theme.winHighlight.copy(alpha = 0.24f)
                                        isBombTarget -> ChaukdiCoral.copy(alpha = 0.22f * pulse)
                                        isShieldTarget -> ShunyaTeal.copy(alpha = 0.2f * pulse)
                                        isBlocked -> Color(0xFF282218)
                                        isHinted -> SaffronGold.copy(alpha = 0.2f * pulse)
                                        canGobble && topPiece != null -> SaffronGold.copy(alpha = 0.14f)
                                        else -> theme.cellSurface
                                    },
                                    border = BorderStroke(
                                        width = if (isWinningCell || isHinted || (canGobble && topPiece != null)) 2.dp else 1.2.dp,
                                        color = when {
                                            isWinningCell -> theme.winHighlight
                                            isBombTarget -> ChaukdiCoral
                                            isShieldTarget -> ShunyaTeal
                                            isHinted -> SaffronGold.copy(alpha = pulse)
                                            canGobble && topPiece != null -> SaffronGold.copy(alpha = 0.85f)
                                            else -> theme.cellBorder.copy(alpha = 0.65f)
                                        }
                                    )
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        if (customDesignSpec?.enabled == true) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                drawCustomCellPattern(customDesignSpec.cellPattern, theme.cellBorder, rainbowPhase)
                                            }
                                        }
                                        if (isBlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "Locked",
                                                tint = SaffronGold,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        } else if (topPiece != null) {
                                            val tokenPadding = when (topPiece.size) {
                                                PieceSize.SMALL -> 28.dp
                                                PieceSize.MEDIUM -> 18.dp
                                                PieceSize.LARGE -> 9.dp
                                            }
                                            TokenPreviewBox(
                                                symbol = topPiece.symbol,
                                                tokenStyle = tokenStyle,
                                                customDesignSpec = if (customDesignSpec?.enabled == true) customDesignSpec else null,
                                                xColor = xColor,
                                                oColor = oColor,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(tokenPadding)
                                            )
                                            // Size & stack badge in top-right corner
                                            Surface(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(5.dp),
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFF0A1022).copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, if (topPiece.symbol == PlayerSymbol.X) xColor else oColor)
                                            ) {
                                                Text(
                                                    text = if (stack.size > 1) "${topPiece.size.shortCode}•${stack.size}" else topPiece.size.shortCode,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = WarmGoldLight,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        } else if (isHinted) {
                                            Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                                                drawCircle(
                                                    color = SaffronGold.copy(alpha = pulse),
                                                    radius = size.minDimension * 0.34f,
                                                    style = Stroke(3.dp.toPx())
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (winningCells.size >= 2 && lineProgress.value > 0f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val firstIdx = winningCells.first()
                        val lastIdx = winningCells.last()
                        val spacingPx = 12.dp.toPx()
                        val cellW = (size.width - spacingPx * 2) / 3f
                        val cellH = (size.height - spacingPx * 2) / 3f
                        fun center(idx: Int) = Offset(
                            x = (idx % 3) * (cellW + spacingPx) + cellW / 2f,
                            y = (idx / 3) * (cellH + spacingPx) + cellH / 2f
                        )
                        val start = center(firstIdx)
                        val end = center(lastIdx)
                        val curr = Offset(
                            start.x + (end.x - start.x) * lineProgress.value,
                            start.y + (end.y - start.y) * lineProgress.value
                        )
                        drawLine(theme.winHighlight.copy(alpha = 0.35f), start, curr, 18.dp.toPx(), StrokeCap.Round)
                        drawLine(theme.winHighlight, start, curr, 8.dp.toPx(), StrokeCap.Round)
                    }
                }
            }
        }

        // Piece Size Selector Tray
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, activeColor.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pick Piece Size (${if (currentTurn == PlayerSymbol.X) "X" else "O"} • Big eats Small!)",
                        style = MaterialTheme.typography.labelMedium,
                        color = activeColor
                    )
                    Text(
                        text = "Tap smaller mark to gobble!",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGoldLight
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PieceSize.entries.forEach { size ->
                        val count = activeInventory[size] ?: 0
                        val selected = selectedPieceSize == size && count > 0
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("piece_size_${size.shortCode.lowercase()}")
                                .clickable(enabled = enabled && count > 0) { onSelectPieceSize(size) },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                selected -> activeColor.copy(alpha = 0.22f)
                                count > 0 -> MaterialTheme.colorScheme.surfaceContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(
                                width = if (selected) 1.8.dp else 1.dp,
                                color = if (selected) activeColor else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                val iconSize = when (size) {
                                    PieceSize.SMALL -> 14.dp
                                    PieceSize.MEDIUM -> 20.dp
                                    PieceSize.LARGE -> 26.dp
                                }
                                TokenPreviewBox(
                                    symbol = currentTurn,
                                    tokenStyle = tokenStyle,
                                    customDesignSpec = if (customDesignSpec?.enabled == true) customDesignSpec else null,
                                    xColor = xColor,
                                    oColor = oColor,
                                    modifier = Modifier.size(iconSize)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = when (size) {
                                            PieceSize.SMALL -> "Small"
                                            PieceSize.MEDIUM -> "Medium"
                                            PieceSize.LARGE -> "Large"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (count > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    )
                                    Text(
                                        text = "×$count left",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) WarmGoldLight else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UltimateNineByNineBoard(
    ultimateState: UltimateBoardState,
    hintedCellIndex: Int?,
    currentTurn: PlayerSymbol,
    theme: BoardThemeSpec,
    tokenStyle: TokenStyle,
    customDesignSpec: CustomDesignSpec? = null,
    xColor: Color,
    oColor: Color,
    enabled: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ultimate_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ult_pulse"
    )
    val lineProgress = remember { Animatable(0f) }

    LaunchedEffect(ultimateState.winningMetaCells) {
        if (ultimateState.winningMetaCells.size >= 2) {
            lineProgress.snapTo(0f)
            lineProgress.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
        } else {
            lineProgress.snapTo(0f)
        }
    }

    val activeColor = if (currentTurn == PlayerSymbol.X) xColor else oColor

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = activeColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, activeColor.copy(alpha = 0.55f))
        ) {
            val targetText = when {
                ultimateState.winningMetaCells.isNotEmpty() -> "Grand 9×9 Winner Crowned!"
                ultimateState.activeMiniBoard == null -> "Free Choice! Play inside ANY open mini-board"
                else -> "Target: Mini-Board #${ultimateState.activeMiniBoard + 1} (Highlighted)"
            }
            Text(
                text = targetText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = WarmGoldLight,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(24.dp),
            color = theme.boardSurface,
            border = BorderStroke(
                width = if (theme.isRainbow) 2.2.dp else 1.5.dp,
                brush = if (theme.isRainbow) Brush.sweepGradient(RainbowSpectrumColors)
                else Brush.linearGradient(listOf(theme.cellBorder, theme.cellBorder.copy(alpha = 0.5f)))
            ),
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    for (metaRow in 0 until 3) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            for (metaCol in 0 until 3) {
                                val miniIdx = metaRow * 3 + metaCol
                                val miniWinner = ultimateState.miniWinners[miniIdx]
                                val isMiniDraw = miniIdx in ultimateState.miniDraws
                                val isMiniPlayable = enabled && miniWinner == null && !isMiniDraw &&
                                    (ultimateState.activeMiniBoard == null || ultimateState.activeMiniBoard == miniIdx)
                                val isMetaWinCell = miniIdx in ultimateState.winningMetaCells

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isMetaWinCell -> theme.winHighlight.copy(alpha = 0.22f)
                                        miniWinner == PlayerSymbol.X -> xColor.copy(alpha = 0.14f)
                                        miniWinner == PlayerSymbol.O -> oColor.copy(alpha = 0.14f)
                                        isMiniPlayable -> activeColor.copy(alpha = 0.10f)
                                        else -> theme.cellSurface.copy(alpha = 0.5f)
                                    },
                                    border = BorderStroke(
                                        width = if (isMiniPlayable || isMetaWinCell) 2.dp else 1.dp,
                                        color = when {
                                            isMetaWinCell -> theme.winHighlight
                                            isMiniPlayable -> activeColor.copy(alpha = 0.6f + 0.4f * pulse)
                                            miniWinner == PlayerSymbol.X -> xColor.copy(alpha = 0.6f)
                                            miniWinner == PlayerSymbol.O -> oColor.copy(alpha = 0.6f)
                                            else -> theme.cellBorder.copy(alpha = 0.45f)
                                        }
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            for (r in 0 until 3) {
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    for (c in 0 until 3) {
                                                        val localIdx = r * 3 + c
                                                        val globalIdx = miniIdx * 9 + localIdx
                                                        val sym = ultimateState.cells[globalIdx]
                                                        val isHint = globalIdx == hintedCellIndex
                                                        val cellClickable = isMiniPlayable && sym == null

                                                        Surface(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .fillMaxSize()
                                                                .testTag("ult_cell_$globalIdx")
                                                                .semantics {
                                                                    contentDescription = "Mini board ${miniIdx + 1} cell ${localIdx + 1}"
                                                                }
                                                                .clickable(
                                                                    enabled = cellClickable,
                                                                    role = Role.Button,
                                                                    onClick = { onCellClick(globalIdx) }
                                                                ),
                                                            shape = RoundedCornerShape(4.dp),
                                                            color = when {
                                                                isHint -> SaffronGold.copy(alpha = 0.35f * pulse)
                                                                else -> theme.cellSurface
                                                            },
                                                            border = if (isHint) BorderStroke(1.2.dp, SaffronGold) else null
                                                        ) {
                                                            if (sym != null) {
                                                                TokenPreviewBox(
                                                                    symbol = sym,
                                                                    tokenStyle = tokenStyle,
                                                                    customDesignSpec = if (customDesignSpec?.enabled == true) customDesignSpec else null,
                                                                    xColor = xColor,
                                                                    oColor = oColor,
                                                                    modifier = Modifier
                                                                        .fillMaxSize()
                                                                        .padding(3.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (miniWinner != null) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(theme.boardSurface.copy(alpha = 0.72f), RoundedCornerShape(10.dp))
                                                    .padding(14.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                TokenPreviewBox(
                                                    symbol = miniWinner,
                                                    tokenStyle = tokenStyle,
                                                    customDesignSpec = if (customDesignSpec?.enabled == true) customDesignSpec else null,
                                                    xColor = xColor,
                                                    oColor = oColor,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        } else if (isMiniDraw) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "TIE",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (ultimateState.winningMetaCells.size >= 2 && lineProgress.value > 0f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val firstIdx = ultimateState.winningMetaCells.first()
                        val lastIdx = ultimateState.winningMetaCells.last()
                        val spacingPx = 7.dp.toPx()
                        val cellW = (size.width - spacingPx * 2) / 3f
                        val cellH = (size.height - spacingPx * 2) / 3f
                        fun center(idx: Int) = Offset(
                            x = (idx % 3) * (cellW + spacingPx) + cellW / 2f,
                            y = (idx / 3) * (cellH + spacingPx) + cellH / 2f
                        )
                        val start = center(firstIdx)
                        val end = center(lastIdx)
                        val curr = Offset(
                            start.x + (end.x - start.x) * lineProgress.value,
                            start.y + (end.y - start.y) * lineProgress.value
                        )
                        drawLine(theme.winHighlight.copy(alpha = 0.35f), start, curr, 18.dp.toPx(), StrokeCap.Round)
                        drawLine(theme.winHighlight, start, curr, 8.dp.toPx(), StrokeCap.Round)
                    }
                }
            }
        }
    }
}
