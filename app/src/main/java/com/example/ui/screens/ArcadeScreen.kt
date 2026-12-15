package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ArcadeBossSpec
import com.example.model.ArcadeBosses
import com.example.model.ArcadePuzzles
import com.example.model.GameUiState
import com.example.model.TacticalPuzzleSpec
import com.example.ui.components.AvatarEmblem
import com.example.ui.components.BrainPuzzleDialog
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.RainbowSpectrumColors
import com.example.ui.components.ScratchWinCard
import com.example.ui.components.formatCoins
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.ChaukdiCoral
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight

import androidx.compose.material.icons.rounded.MilitaryTech
import com.example.model.TournamentBracketState
import com.example.model.TournamentTier

private enum class ArcadeSection(val label: String) {
    CUP("Cup Bracket"),
    BOSSES("Boss Arena"),
    SCRATCH("Scratch & Win"),
    PUZZLES("Puzzle Vault")
}

@Composable
fun ArcadeScreen(
    state: GameUiState,
    onChallengeBoss: (ArcadeBossSpec) -> Unit,
    onStartTournament: (TournamentTier) -> Unit,
    onResumeTournament: () -> Unit,
    onClaimScratch: (coins: Int, bonusPowerUp: Boolean) -> Unit,
    onPuzzleSolved: (TacticalPuzzleSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableStateOf(ArcadeSection.CUP) }
    var showPuzzleDialog by remember { mutableStateOf(false) }
    var selectedPuzzleIndex by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Arcade Entertainment Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.5.dp, Brush.linearGradient(RainbowSpectrumColors))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Shunya Arcade Zone",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = WarmGoldLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Fight 5 Championship Bosses, Scratch Gold Cards & Solve Pro Puzzles!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SaffronGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, SaffronGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Bosses defeated",
                                tint = SaffronGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "${state.stats.defeatedBossIds.size}/${ArcadeBosses.all.size}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = WarmGoldLight
                            )
                            Text(
                                text = "Bosses",
                                style = MaterialTheme.typography.labelSmall,
                                color = SaffronGold
                            )
                        }
                    }
                }
            }

            // Section Selector Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(ArcadeSection.entries) { sec ->
                    val selected = activeSection == sec
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("arcade_tab_${sec.name.lowercase()}")
                            .clickable { activeSection = sec },
                        shape = RoundedCornerShape(50),
                        color = if (selected) SaffronGold else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, if (selected) SaffronGold else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = sec.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            when (activeSection) {
                ArcadeSection.CUP -> {
                    val activeBracket = state.tournamentBracket
                    if (activeBracket != null) {
                        ActiveBracketProgressCard(
                            bracket = activeBracket,
                            onResume = onResumeTournament
                        )
                    }

                    Text(
                        text = "3-Round Knockout Cups",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    TournamentTier.entries.forEach { tier ->
                        val canAfford = state.stats.coinBalance >= tier.entryFee
                        TournamentTierCard(
                            tier = tier,
                            canAfford = canAfford,
                            onStart = { onStartTournament(tier) }
                        )
                    }
                }

                ArcadeSection.BOSSES -> {
                    Text(
                        text = "Boss Championship Ladder",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    ArcadeBosses.all.forEach { boss ->
                        val defeated = boss.id in state.stats.defeatedBossIds
                        BossCard(
                            boss = boss,
                            isDefeated = defeated,
                            onChallenge = { onChallengeBoss(boss) }
                        )
                    }
                }

                ArcadeSection.SCRATCH -> {
                    ScratchWinCard(
                        isScratchAvailable = state.isScratchAvailable,
                        cooldownRemainingMs = state.scratchCooldownRemainingMs,
                        onClaimScratch = onClaimScratch
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, ShunyaTeal.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ShunyaTeal,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Pro Tip: Head to Coin Shop for Lucky Wheel Spins & 1,00,000+ Live Color/Design Studio!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                ArcadeSection.PUZZLES -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = ShunyaTeal.copy(alpha = 0.12f),
                        border = BorderStroke(1.2.dp, ShunyaTeal.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = ShunyaTeal,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Brain Tactical Vault (${state.stats.solvedPuzzleIds.size}/${ArcadePuzzles.all.size})",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Solve Rookie, Pro & Grandmaster puzzles for big coin jackpots!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = {
                                    selectedPuzzleIndex = null
                                    showPuzzleDialog = true
                                },
                                modifier = Modifier.testTag("arcade_open_puzzles_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold)
                            ) {
                                Text("Play Now", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    ArcadePuzzles.all.forEachIndexed { idx, puzzle ->
                        val solved = puzzle.id in state.stats.solvedPuzzleIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPuzzleIndex = idx
                                    showPuzzleDialog = true
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (solved) ArcadeEmerald else puzzle.tier.accent.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = puzzle.tier.accent.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = puzzle.tier.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = puzzle.tier.accent,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = "#${idx + 1} • ${puzzle.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${puzzle.boardSize.label} • ${puzzle.hintText}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (solved) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Solved",
                                        tint = ArcadeEmerald,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GoldCoinIcon(size = 15.dp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "+${puzzle.rewardCoins}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = WarmGoldLight
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        if (showPuzzleDialog) {
            BrainPuzzleDialog(
                solvedPuzzleIds = state.stats.solvedPuzzleIds,
                initialPuzzleIndex = selectedPuzzleIndex,
                theme = state.activeTheme,
                tokenStyle = state.activeTokenStyle,
                customDesignSpec = state.stats.customDesignSpec,
                xColor = state.effectiveXColor,
                oColor = state.effectiveOColor,
                onPuzzleSolved = onPuzzleSolved,
                onDismiss = { showPuzzleDialog = false }
            )
        }
    }
}

@Composable
private fun BossCard(
    boss: ArcadeBossSpec,
    isDefeated: Boolean,
    onChallenge: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (isDefeated) 1.5.dp else 1.2.dp,
            color = if (isDefeated) ArcadeEmerald.copy(alpha = 0.7f) else boss.accent.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarEmblem(avatar = boss.avatar, size = 50.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Stage ${boss.stage}: ${boss.name}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = WarmGoldLight
                        )
                        if (isDefeated) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Defeated",
                                tint = ArcadeEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "${boss.title} • ${boss.ruleVariant.label} (${boss.boardSize.shortLabel})",
                        style = MaterialTheme.typography.labelMedium,
                        color = boss.accent
                    )
                }

                Button(
                    onClick = onChallenge,
                    modifier = Modifier.testTag("challenge_boss_${boss.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDefeated) MaterialTheme.colorScheme.secondaryContainer else SaffronGold,
                        contentColor = if (isDefeated) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsMma,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(if (isDefeated) "Rematch" else "Fight")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "\"${boss.introLine}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GoldCoinIcon(size = 14.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isDefeated) "+${formatCoins(boss.rewardCoins / 3)}" else "+${formatCoins(boss.rewardCoins)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SaffronGold
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveBracketProgressCard(
    bracket: TournamentBracketState,
    onResume: () -> Unit
) {
    val accent = when {
        bracket.isChampion -> ArcadeEmerald
        bracket.isEliminated -> ChaukdiCoral
        else -> bracket.tier.accent
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, accent)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Active: ${bracket.tier.title}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = WarmGoldLight
                    )
                    Text(
                        text = when {
                            bracket.isChampion -> "Cup Champion! Trophy & +${formatCoins(bracket.tier.rewardCoins)} won!"
                            bracket.isEliminated -> "Knocked out in ${bracket.roundLabel} — enter a new cup below!"
                            else -> "Next Match: ${bracket.roundLabel} vs ${bracket.currentRival.name}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (!bracket.isChampion && !bracket.isEliminated) {
                    Button(
                        onClick = onResume,
                        modifier = Modifier.testTag("resume_cup_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronGold)
                    ) {
                        Text("Play ${bracket.roundLabel}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 3-Stage Bracket Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                bracket.tier.rivals.forEachIndexed { idx, rival ->
                    val cleared = bracket.isChampion || idx < bracket.roundIndex
                    val current = !bracket.isChampion && !bracket.isEliminated && idx == bracket.roundIndex
                    val failed = bracket.isEliminated && idx == bracket.roundIndex
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            cleared -> ArcadeEmerald.copy(alpha = 0.18f)
                            failed -> ChaukdiCoral.copy(alpha = 0.2f)
                            current -> SaffronGold.copy(alpha = 0.2f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                cleared -> ArcadeEmerald
                                failed -> ChaukdiCoral
                                current -> SaffronGold
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = rival.title,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (cleared) ArcadeEmerald else WarmGoldLight
                            )
                            Text(
                                text = rival.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = rival.ruleVariant.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = ShunyaTeal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentTierCard(
    tier: TournamentTier,
    canAfford: Boolean,
    onStart: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.2.dp, tier.accent.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = tier.accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, tier.accent),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MilitaryTech,
                            contentDescription = tier.title,
                            tint = tier.accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tier.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = WarmGoldLight
                    )
                    Text(
                        text = tier.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onStart,
                    enabled = canAfford,
                    modifier = Modifier.testTag("start_cup_${tier.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (tier.entryFee == 0) "Free Cup" else "Fee ${tier.entryFee}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tier.rivals.forEach { rival ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = rival.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = tier.accent
                            )
                            Text(
                                text = rival.ruleVariant.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Champion Prize: ",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GoldCoinIcon(size = 15.dp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "+${formatCoins(tier.rewardCoins)} Coins",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SaffronGold
                )
            }
        }
    }
}
