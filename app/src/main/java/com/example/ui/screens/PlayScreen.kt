package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Grid4x4
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AiDifficulty
import com.example.model.BoardSize
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.MatchOutcome
import com.example.model.PieceSize
import com.example.model.PlayerSymbol
import com.example.model.PowerUpType
import com.example.model.RuleVariant
import com.example.model.SeriesMode
import com.example.model.StakeTier
import com.example.ui.components.AvatarEmblem
import com.example.ui.components.CoinCelebrationToast
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.ShunyaChaukdiBoard
import com.example.ui.components.SizeClashBoardAndTray
import com.example.ui.components.TacticalPowerUpBar
import com.example.ui.components.UltimateNineByNineBoard
import com.example.ui.components.WinConfettiOverlay
import com.example.ui.components.formatCoins
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.ChaukdiCoral
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight

import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.MilitaryTech

@Composable
fun PlayScreen(
    state: GameUiState,
    onCellClick: (Int) -> Unit,
    onSelectPieceSize: (PieceSize) -> Unit,
    onNewRound: () -> Unit,
    onHintClick: () -> Unit,
    onUndoClick: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectRuleVariant: (RuleVariant) -> Unit,
    onSelectSeriesMode: (SeriesMode) -> Unit,
    onToggleBlitz: () -> Unit,
    onSelectDifficulty: (AiDifficulty) -> Unit,
    onSelectBoardSize: (BoardSize) -> Unit,
    onSelectStake: (StakeTier) -> Unit,
    onClaimFreeRefill: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onPowerUpClick: (PowerUpType) -> Unit,
    onQuickBuyPowerUp: (PowerUpType) -> Unit,
    onExitBossBattle: () -> Unit,
    onPlayNextTournamentRound: () -> Unit,
    onExitTournament: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val theme = state.activeTheme
    val xColor = state.effectiveXColor
    val oColor = state.effectiveOColor
    var showSetupPanel by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val activeBoss = state.activeBoss
            val activeBracket = if (state.isTournamentMatchActive) state.tournamentBracket else null
            if (activeBoss != null) {
                // Boss Championship VS Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = activeBoss.accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, activeBoss.accent)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarEmblem(avatar = activeBoss.avatar, size = 44.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "BOSS: ${activeBoss.name}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WarmGoldLight
                                )
                                Text(
                                    text = "+${formatCoins(activeBoss.rewardCoins)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SaffronGold
                                )
                            }
                            Text(
                                text = state.bossBannerQuote ?: activeBoss.introLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onExitBossBattle,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Exit Boss", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            } else if (activeBracket != null) {
                val rival = activeBracket.currentRival
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = activeBracket.tier.accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, activeBracket.tier.accent)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarEmblem(avatar = rival.avatar, size = 44.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.MilitaryTech,
                                    contentDescription = null,
                                    tint = SaffronGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${activeBracket.tier.title} • ${activeBracket.roundLabel}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = WarmGoldLight
                                )
                            }
                            Text(
                                text = "vs ${rival.name} • ${rival.ruleVariant.label} (${rival.boardSize.shortLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        OutlinedButton(
                            onClick = onExitTournament,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Exit Cup", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            } else {
                // Compact Top Bar: vs Computer / 2 Players / Match Setup toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModeChip(
                        label = stringResource(R.string.mode_vs_ai),
                        icon = Icons.Rounded.Computer,
                        selected = state.gameMode == GameMode.VS_AI,
                        onClick = { onSelectMode(GameMode.VS_AI) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_vs_ai")
                    )
                    ModeChip(
                        label = stringResource(R.string.mode_two_player),
                        icon = Icons.Rounded.Group,
                        selected = state.gameMode == GameMode.TWO_PLAYER,
                        onClick = { onSelectMode(GameMode.TWO_PLAYER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_two_player")
                    )
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_match_setup")
                            .clickable { showSetupPanel = !showSetupPanel },
                        shape = RoundedCornerShape(16.dp),
                        color = if (showSetupPanel) SaffronGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (showSetupPanel) 1.5.dp else 1.dp,
                            color = if (showSetupPanel) SaffronGold else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Match Setup",
                                tint = if (showSetupPanel) SaffronGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${state.boardSize.shortLabel}•${if (state.gameMode == GameMode.VS_AI) state.aiDifficulty.label else "2P"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (showSetupPanel) WarmGoldLight else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Expandable Clean Match Setup Drawer (Board Size, Difficulty, Best of 3, Blitz, Stakes)
                AnimatedVisibility(visible = showSetupPanel) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Board Size (3x3, 4x4, 5x5)
                            if (state.ruleVariant != RuleVariant.SIZE_CLASH && state.ruleVariant != RuleVariant.ULTIMATE_9X9) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BoardSize.entries.forEach { size ->
                                        val selected = state.boardSize == size
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("board_size_${size.grid}x${size.grid}")
                                                .clickable { onSelectBoardSize(size) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, if (selected) ShunyaTeal else MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(size.shortLabel, style = MaterialTheme.typography.labelLarge)
                                                Text(
                                                    text = when (size) {
                                                        BoardSize.THREE_BY_THREE -> "Classic"
                                                        BoardSize.FOUR_BY_FOUR -> "+30"
                                                        BoardSize.FIVE_BY_FIVE -> "+75"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) ShunyaTeal else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // AI Difficulty + Cup + Blitz
                            if (state.gameMode == GameMode.VS_AI) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AiDifficulty.entries.forEach { difficulty ->
                                        val selected = state.aiDifficulty == difficulty
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("difficulty_${difficulty.name.lowercase()}")
                                                .clickable { onSelectDifficulty(difficulty) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, if (selected) SaffronGold else MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(difficulty.label, style = MaterialTheme.typography.labelLarge)
                                                Text(
                                                    "+${difficulty.bonusCoins}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) SaffronGold else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isBo3 = state.seriesMode == SeriesMode.BEST_OF_3
                                ArcadeRuleChip(
                                    label = if (isBo3) "Best of 3 Cup" else "Single Match",
                                    icon = Icons.Rounded.EmojiEvents,
                                    selected = isBo3,
                                    accent = SaffronGold,
                                    onClick = { onSelectSeriesMode(if (isBo3) SeriesMode.SINGLE else SeriesMode.BEST_OF_3) },
                                    testTag = "series_bo3_toggle",
                                    modifier = Modifier.weight(1f)
                                )
                                ArcadeRuleChip(
                                    label = if (state.isBlitzEnabled) "Blitz 10s ON" else "Blitz 10s",
                                    icon = Icons.Rounded.Timer,
                                    selected = state.isBlitzEnabled,
                                    accent = ChaukdiCoral,
                                    onClick = onToggleBlitz,
                                    testTag = "blitz_timer_toggle",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (state.gameMode == GameMode.VS_AI) {
                                val stakeEditable = state.moveCount == 0 || state.isMatchFinished
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (state.stats.coinBalance < 50) {
                                        item {
                                            Surface(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("free_refill_chip")
                                                    .clickable { onClaimFreeRefill() },
                                                shape = RoundedCornerShape(12.dp),
                                                color = ArcadeEmerald.copy(alpha = 0.18f),
                                                border = BorderStroke(1.2.dp, ArcadeEmerald)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    GoldCoinIcon(size = 15.dp)
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text(stringResource(R.string.claim_free_coins), style = MaterialTheme.typography.labelMedium, color = ArcadeEmerald)
                                                }
                                            }
                                        }
                                    }
                                    items(StakeTier.entries) { tier ->
                                        val isSelected = state.selectedStake == tier
                                        val canAfford = tier.amount <= state.stats.coinBalance
                                        Surface(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("stake_tier_${tier.amount}")
                                                .clickable(enabled = stakeEditable && canAfford) { onSelectStake(tier) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) SaffronGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, if (isSelected) SaffronGold else MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                GoldCoinIcon(size = 14.dp)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (tier == StakeTier.FREE) "Free" else "${tier.label}→${formatCoins(tier.winPayout)}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isSelected) WarmGoldLight else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Clean 5-Variant Game Mode Strip
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val itemsList = listOf(
                        Triple(RuleVariant.STANDARD, Icons.Rounded.GridView, ShunyaTeal),
                        Triple(RuleVariant.REVERSE, Icons.Rounded.Autorenew, Color(0xFFFF4D9D)),
                        Triple(RuleVariant.SIZE_CLASH, Icons.Rounded.Layers, SaffronGold),
                        Triple(RuleVariant.ULTIMATE_9X9, Icons.Rounded.Grid4x4, Color(0xFF9D4EDD)),
                        Triple(RuleVariant.INFINITY, Icons.Rounded.AllInclusive, Color(0xFFFF8FAB)),
                        Triple(RuleVariant.GRAVITY, Icons.Rounded.ArrowDownward, Color(0xFF4CC9F0))
                    )
                    items(itemsList) { (variant, icon, accent) ->
                        val selected = state.ruleVariant == variant
                        ArcadeRuleChip(
                            label = variant.label,
                            icon = icon,
                            selected = selected,
                            accent = accent,
                            onClick = { onSelectRuleVariant(variant) },
                            testTag = "rule_${variant.name.lowercase()}"
                        )
                    }
                }
            }

            // Active Fever Multiplier / Cup Status Pill
            if (state.feverMultiplier > 1f && state.gameMode == GameMode.VS_AI && state.activeBossId == null && !state.isTournamentMatchActive) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SaffronGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SaffronGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${state.stats.currentStreak}-Win Streak • ${state.feverMultiplier}× Coin Fever Active!",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = WarmGoldLight
                        )
                    }
                }
            }

            if (state.seriesMode == SeriesMode.BEST_OF_3 && state.activeBossId == null && !state.isTournamentMatchActive) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SaffronGold.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cup Round ${state.cupRound}", style = MaterialTheme.typography.labelLarge, color = WarmGoldLight)
                        }
                        Text(
                            text = if (state.cupChampion != null) {
                                "Champion: ${if (state.cupChampion == PlayerSymbol.X) "X" else "O"}!"
                            } else {
                                "X ${state.cupXWins} - ${state.cupOWins} O"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = SaffronGold
                        )
                    }
                }
            }

            // Scoreboard Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScoreCard(
                    title = if (state.gameMode == GameMode.VS_AI) "${state.stats.playerName} (X)" else stringResource(R.string.player_p1),
                    score = state.sessionXScore,
                    accent = xColor,
                    isActiveTurn = !state.isMatchFinished && state.currentTurn == PlayerSymbol.X,
                    modifier = Modifier.weight(1f)
                )
                ScoreCard(
                    title = stringResource(R.string.draws_label),
                    score = state.sessionDraws,
                    accent = MaterialTheme.colorScheme.onSurfaceVariant,
                    isActiveTurn = false,
                    modifier = Modifier.weight(0.7f)
                )
                ScoreCard(
                    title = when {
                        state.activeBoss != null -> "${state.activeBoss!!.name} (O)"
                        state.isTournamentMatchActive && state.tournamentBracket != null -> "${state.tournamentBracket!!.currentRival.name} (O)"
                        state.gameMode == GameMode.VS_AI -> stringResource(R.string.player_ai)
                        else -> stringResource(R.string.player_p2)
                    },
                    score = state.sessionOScore,
                    accent = oColor,
                    isActiveTurn = !state.isMatchFinished && state.currentTurn == PlayerSymbol.O,
                    modifier = Modifier.weight(1f)
                )
            }

            StatusBanner(state = state, xColor = xColor, oColor = oColor)

            if (state.isBlitzEnabled && !state.isMatchFinished) {
                val secs = (state.blitzRemainingMs / 1000f)
                val urgent = state.blitzRemainingMs <= 3000L
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (state.isAiThinking) "Blitz Paused (AI)" else "Blitz Turn Clock",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (urgent) ChaukdiCoral else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format("%.1fs", secs),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (urgent) ChaukdiCoral else SaffronGold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (state.blitzRemainingMs / 10_000f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (urgent) ChaukdiCoral else SaffronGold,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                }
            }

            // Dynamic Flagship Game Board Area
            val boardEnabled = !state.isMatchFinished && !state.isAiThinking
            when (state.ruleVariant) {
                RuleVariant.SIZE_CLASH -> {
                    SizeClashBoardAndTray(
                        stacks = state.sizeClashStacks,
                        winningCells = state.winningCells,
                        hintedCellIndex = state.hintedCellIndex,
                        blockedCells = state.blockedCells,
                        activePowerUp = state.activePowerUp,
                        currentTurn = state.currentTurn,
                        selectedPieceSize = state.selectedPieceSize,
                        xInventory = state.xPieceInventory,
                        oInventory = state.oPieceInventory,
                        theme = theme,
                        tokenStyle = state.activeTokenStyle,
                        customDesignSpec = state.stats.customDesignSpec,
                        xColor = xColor,
                        oColor = oColor,
                        enabled = boardEnabled,
                        onSelectPieceSize = onSelectPieceSize,
                        onCellClick = { idx ->
                            if (state.stats.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCellClick(idx)
                        }
                    )
                }

                RuleVariant.ULTIMATE_9X9 -> {
                    UltimateNineByNineBoard(
                        ultimateState = state.ultimateState,
                        hintedCellIndex = state.hintedCellIndex,
                        currentTurn = state.currentTurn,
                        theme = theme,
                        tokenStyle = state.activeTokenStyle,
                        customDesignSpec = state.stats.customDesignSpec,
                        xColor = xColor,
                        oColor = oColor,
                        enabled = boardEnabled,
                        onCellClick = { globalIdx ->
                            if (state.stats.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCellClick(globalIdx)
                        }
                    )
                }

                else -> {
                    ShunyaChaukdiBoard(
                        board = state.board,
                        boardSize = state.boardSize,
                        winningCells = state.winningCells,
                        hintedCellIndex = state.hintedCellIndex,
                        vanishingCellIndex = state.nextVanishingCell,
                        blockedCells = state.blockedCells,
                        mysteryCells = state.mysteryCells,
                        activePowerUp = state.activePowerUp,
                        currentTurn = state.currentTurn,
                        theme = theme,
                        tokenStyle = state.activeTokenStyle,
                        customDesignSpec = state.stats.customDesignSpec,
                        xColor = xColor,
                        oColor = oColor,
                        enabled = boardEnabled,
                        onCellClick = { idx ->
                            if (state.stats.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCellClick(idx)
                        },
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .testTag("game_board")
                    )
                }
            }

            // Power-Ups Dock (for non-9x9 boards)
            if (state.ruleVariant != RuleVariant.ULTIMATE_9X9) {
                val oppSymbol = if (state.currentTurn == PlayerSymbol.X) PlayerSymbol.O else PlayerSymbol.X
                val humanActiveTurn = !state.isMatchFinished && !state.isAiThinking &&
                    !(state.gameMode == GameMode.VS_AI && state.currentTurn == PlayerSymbol.O)
                val hasOppPieces = if (state.ruleVariant == RuleVariant.SIZE_CLASH) {
                    state.sizeClashStacks.any { it.lastOrNull()?.symbol == oppSymbol }
                } else {
                    state.board.any { it == oppSymbol }
                }
                val hasEmpty = if (state.ruleVariant == RuleVariant.SIZE_CLASH) {
                    state.sizeClashStacks.indices.any { state.sizeClashStacks[it].isEmpty() && it !in state.blockedCells }
                } else {
                    state.board.indices.any { state.board[it] == null && it !in state.blockedCells }
                }
                TacticalPowerUpBar(
                    stats = state.stats,
                    activePowerUp = state.activePowerUp,
                    doubleMoveActive = state.doubleMoveActive,
                    enabled = humanActiveTurn,
                    hasOpponentPieces = hasOppPieces,
                    hasEmptyCells = hasEmpty,
                    onSelectPowerUp = onPowerUpClick,
                    onQuickBuyPowerUp = onQuickBuyPowerUp
                )
            }

            // Action Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.isMatchFinished) {
                    val cupBracket = if (state.isTournamentMatchActive) state.tournamentBracket else null
                    val (btnText, btnAction) = when {
                        cupBracket != null && !cupBracket.isEliminated && !cupBracket.isChampion -> {
                            val label = if (state.outcome == MatchOutcome.DRAW) {
                                "Replay ${cupBracket.roundLabel}"
                            } else {
                                "Next: ${cupBracket.roundLabel} →"
                            }
                            label to onPlayNextTournamentRound
                        }
                        cupBracket != null -> "Exit Cup Arena" to onExitTournament
                        state.seriesMode == SeriesMode.BEST_OF_3 && state.cupChampion == null && state.activeBossId == null ->
                            stringResource(R.string.next_cup_round) to onNewRound
                        state.seriesMode == SeriesMode.BEST_OF_3 && state.cupChampion != null && state.activeBossId == null ->
                            stringResource(R.string.new_cup_series) to onNewRound
                        else -> stringResource(R.string.play_again) to onNewRound
                    }
                    Button(
                        onClick = btnAction,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("play_again_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronGold,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(btnText, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                } else {
                    OutlinedButton(
                        onClick = onUndoClick,
                        enabled = state.canUndo,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("undo_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(stringResource(R.string.undo_action), style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onHintClick,
                        enabled = !state.isAiThinking && !state.isMatchFinished,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hint_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = "Hint", tint = SaffronGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(stringResource(R.string.hint_action), style = MaterialTheme.typography.labelLarge, color = WarmGoldLight)
                    }

                    OutlinedButton(
                        onClick = onNewRound,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("reset_board_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.new_round), modifier = Modifier.size(18.dp))
                    }
                }

                if (state.isDailyBonusAvailable) {
                    Button(
                        onClick = onClaimDailyBonus,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("daily_bonus_quick_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = "Daily bonus", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+500", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        WinConfettiOverlay(triggerTick = state.winConfettiTick)

        CoinCelebrationToast(
            message = state.celebrationMessage,
            triggerTick = state.celebrationTick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
        )
    }
}

@Composable
private fun ArcadeRuleChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) SaffronGold else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) SaffronGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ScoreCard(
    title: String,
    score: Int,
    accent: Color,
    isActiveTurn: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isActiveTurn) accent else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(220),
        label = "score_border"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (isActiveTurn) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (isActiveTurn) 1.8.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (isActiveTurn) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StatusBanner(state: GameUiState, xColor: Color, oColor: Color) {
    val variantHint = when {
        state.nextVanishingCell != null -> " • Oldest piece fading!"
        state.ruleVariant == RuleVariant.SIZE_CLASH && !state.isMatchFinished -> " • Big eats small!"
        state.ruleVariant == RuleVariant.REVERSE && !state.isMatchFinished -> " • Avoid 3-in-a-row!"
        else -> ""
    }
    val (headline, accent, isWin) = when (state.outcome) {
        MatchOutcome.IN_PROGRESS -> {
            when {
                state.isAiThinking -> Triple(stringResource(R.string.ai_thinking), oColor, false)
                state.gameMode == GameMode.VS_AI -> Triple("${stringResource(R.string.your_turn)}$variantHint", xColor, false)
                state.currentTurn == PlayerSymbol.X -> Triple("${stringResource(R.string.p1_turn)}$variantHint", xColor, false)
                else -> Triple("${stringResource(R.string.p2_turn)}$variantHint", oColor, false)
            }
        }
        MatchOutcome.WIN_X -> {
            val title = if (state.gameMode == GameMode.VS_AI) stringResource(R.string.result_you_win) else stringResource(R.string.result_p1_win)
            Triple("$title  •  +${formatCoins(state.lastCoinDelta)} Coins", SaffronGold, true)
        }
        MatchOutcome.WIN_O -> {
            val title = if (state.gameMode == GameMode.VS_AI) {
                state.activeBoss?.let { "${it.name} Won" }
                    ?: (if (state.isTournamentMatchActive) state.tournamentBracket?.let { "${it.currentRival.name} Won" } else null)
                    ?: stringResource(R.string.result_ai_win)
            } else {
                "${stringResource(R.string.result_p2_win)}  •  +${formatCoins(state.lastCoinDelta)} Coins"
            }
            Triple(title, oColor, state.gameMode == GameMode.TWO_PLAYER)
        }
        MatchOutcome.DRAW -> {
            Triple("${stringResource(R.string.result_draw)}  •  +${formatCoins(state.lastCoinDelta)} Coins", WarmGoldLight, false)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_status_banner"),
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = if (isWin) 0.2f else 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        AnimatedContent(
            targetState = headline,
            label = "status_headline"
        ) { text ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isWin) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                } else if (state.isAiThinking) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isWin) WarmGoldLight else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
