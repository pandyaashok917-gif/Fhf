package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ArcadeEmote
import com.example.model.ArcadePuzzles
import com.example.model.BoardThemeSpec
import com.example.model.CustomDesignSpec
import com.example.model.PlayerStats
import com.example.model.PlayerSymbol
import com.example.model.PowerUpType
import com.example.model.TacticalPuzzleSpec
import com.example.model.TokenStyle
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.ChaukdiCoral
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight

@Composable
fun TacticalPowerUpBar(
    stats: PlayerStats,
    activePowerUp: PowerUpType?,
    doubleMoveActive: Boolean,
    enabled: Boolean,
    hasOpponentPieces: Boolean,
    hasEmptyCells: Boolean,
    onSelectPowerUp: (PowerUpType) -> Unit,
    onQuickBuyPowerUp: (PowerUpType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    doubleMoveActive -> "2× Double Move Active — Play Again!"
                    activePowerUp == PowerUpType.BOMB -> "Tap any opponent mark to Blast it!"
                    activePowerUp == PowerUpType.SHIELD -> "Tap an empty cell to Shield-Lock it!"
                    else -> "Tactical Power-Ups"
                },
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    doubleMoveActive -> ArcadeEmerald
                    activePowerUp != null -> SaffronGold
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            if (activePowerUp != null) {
                Text(
                    text = "Tap again to cancel",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChaukdiCoral
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PowerUpType.entries.forEach { type ->
                val count = stats.chargeCount(type)
                val isSelected = activePowerUp == type || (type == PowerUpType.DOUBLE_TURN && doubleMoveActive)
                val accent = when (type) {
                    PowerUpType.BOMB -> ChaukdiCoral
                    PowerUpType.SHIELD -> ShunyaTeal
                    PowerUpType.DOUBLE_TURN -> SaffronGold
                }
                val icon = when (type) {
                    PowerUpType.BOMB -> Icons.Rounded.Whatshot
                    PowerUpType.SHIELD -> Icons.Rounded.Security
                    PowerUpType.DOUBLE_TURN -> Icons.Rounded.Bolt
                }
                val isUsableNow = when (type) {
                    PowerUpType.BOMB -> enabled && hasOpponentPieces && count > 0
                    PowerUpType.SHIELD -> enabled && hasEmptyCells && count > 0
                    PowerUpType.DOUBLE_TURN -> enabled && !doubleMoveActive && count > 0
                }
                val canQuickBuy = count == 0 && stats.coinBalance >= type.bundlePrice

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("powerup_btn_${type.id}")
                        .clickable(enabled = isUsableNow || isSelected || canQuickBuy) {
                            if (count > 0) {
                                onSelectPowerUp(type)
                            } else if (canQuickBuy) {
                                onQuickBuyPowerUp(type)
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSelected -> accent.copy(alpha = 0.24f)
                        count > 0 -> MaterialTheme.colorScheme.surfaceContainerLow
                        else -> MaterialTheme.colorScheme.surfaceContainerLowest
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.6.dp else 1.dp,
                        color = when {
                            isSelected -> accent
                            count > 0 -> accent.copy(alpha = 0.5f)
                            canQuickBuy -> SaffronGold.copy(alpha = 0.5f)
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = type.title,
                            tint = if (count > 0 || isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (count > 0) "${type.shortLabel} ($count)" else "+${type.bundleCount} • ${type.bundlePrice}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (count > 0 || isSelected) MaterialTheme.colorScheme.onSurface else WarmGoldLight,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmoteReactionRow(
    onSendEmote: (ArcadeEmote) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ArcadeEmote.entries) { emote ->
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("emote_${emote.name.lowercase()}")
                    .clickable { onSendEmote(emote) },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = "${emote.emoji} ${emote.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun FloatingEmoteBubble(
    emoteText: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !emoteText.isNullOrBlank(),
        modifier = modifier,
        enter = fadeIn() + scaleIn(spring(dampingRatio = 0.6f)),
        exit = fadeOut()
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF1A2442),
            border = BorderStroke(1.5.dp, SaffronGold),
            shadowElevation = 8.dp
        ) {
            Text(
                text = emoteText.orEmpty(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = WarmGoldLight,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun BrainPuzzleChallengeBanner(
    solvedCount: Int,
    totalCount: Int,
    onOpenPuzzle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("open_brain_puzzle_banner")
            .clickable(onClick = onOpenPuzzle),
        shape = RoundedCornerShape(16.dp),
        color = ShunyaTeal.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, ShunyaTeal.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Psychology,
                    contentDescription = "Brain puzzles",
                    tint = ShunyaTeal,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Brain Tactical Puzzles ($solvedCount/$totalCount)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Find the winning move & earn up to 220 Coins!",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShunyaTeal
                    )
                }
            }
            Text(
                text = "Solve →",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = SaffronGold
            )
        }
    }
}

@Composable
fun BrainPuzzleDialog(
    solvedPuzzleIds: Set<String>,
    initialPuzzleIndex: Int? = null,
    theme: BoardThemeSpec,
    tokenStyle: TokenStyle,
    customDesignSpec: CustomDesignSpec?,
    xColor: Color,
    oColor: Color,
    onPuzzleSolved: (TacticalPuzzleSpec) -> Unit,
    onDismiss: () -> Unit
) {
    val puzzles = ArcadePuzzles.all
    var activeIdx by remember(initialPuzzleIndex) {
        mutableIntStateOf(
            initialPuzzleIndex?.coerceIn(0, puzzles.lastIndex)
                ?: (puzzles.indexOfFirst { it.id !in solvedPuzzleIds }.takeIf { it >= 0 } ?: 0)
        )
    }
    val puzzle = puzzles[activeIdx]
    val isAlreadySolved = puzzle.id in solvedPuzzleIds

    var board by remember(puzzle.id) { mutableStateOf(puzzle.initialBoard) }
    var feedback by remember(puzzle.id) { mutableStateOf<String?>(null) }
    var solvedNow by remember(puzzle.id) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Puzzle ${activeIdx + 1}/${puzzles.size}: ${puzzle.title}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "+${puzzle.rewardCoins} Coins Reward",
                        style = MaterialTheme.typography.labelMedium,
                        color = SaffronGold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close puzzle")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = puzzle.hintText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                ShunyaChaukdiBoard(
                    board = board,
                    boardSize = puzzle.boardSize,
                    winningCells = if (solvedNow) puzzle.winningMoves.take(1) else emptyList(),
                    hintedCellIndex = null,
                    theme = theme,
                    tokenStyle = tokenStyle,
                    customDesignSpec = customDesignSpec,
                    xColor = xColor,
                    oColor = oColor,
                    enabled = !solvedNow,
                    onCellClick = { idx ->
                        if (idx in puzzle.winningMoves) {
                            val next = board.toMutableList()
                            next[idx] = puzzle.playerTurn
                            board = next
                            solvedNow = true
                            feedback = if (isAlreadySolved) {
                                "Correct move! (Already rewarded)"
                            } else {
                                "Brilliant! +${puzzle.rewardCoins} Coins earned!"
                            }
                            onPuzzleSolved(puzzle)
                        } else {
                            feedback = "Not the winning move — try another cell!"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (feedback != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (solvedNow) ArcadeEmerald.copy(alpha = 0.16f) else ChaukdiCoral.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, if (solvedNow) ArcadeEmerald else ChaukdiCoral)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (solvedNow) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ArcadeEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = feedback.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (solvedNow) ArcadeEmerald else ChaukdiCoral
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { activeIdx = (activeIdx + 1) % puzzles.size },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Next Puzzle")
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronGold)
                ) {
                    Text("Done", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    )
}
