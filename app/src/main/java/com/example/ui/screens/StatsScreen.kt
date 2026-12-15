package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ArcadeMissions
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.MatchHistoryEntry
import com.example.model.MatchOutcome
import com.example.model.MissionSpec
import com.example.model.PlayerAvatar
import com.example.ui.components.AvatarEmblem
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.ShunyaBrandLogoBadge
import com.example.ui.components.formatCoins
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.ChaukdiCoral
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import com.example.model.RoyalTrophies
import com.example.ui.components.RainbowSpectrumColors

@Composable
fun StatsScreen(
    state: GameUiState,
    onUpdateProfile: (String, String) -> Unit,
    onClaimMission: (MissionSpec) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = state.stats
    var showResetDialog by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }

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
            // Player Profile & Rank Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.3.dp, SaffronGold.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarEmblem(avatar = stats.avatar, size = 54.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stats.playerName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SaffronGold.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "Lv.${stats.level}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmGoldLight,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${stats.rankTitle} • ${stats.xp} XP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShunyaTeal
                            )
                        }
                        IconButton(
                            onClick = { showEditProfile = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile",
                                tint = SaffronGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { stats.levelProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = SaffronGold,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Rank Progress",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${stats.xp % 100}/100 XP to Lv.${stats.level + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGoldLight
                        )
                    }
                }
            }

            // 2x2 Career Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "Matches vs AI",
                    value = stats.totalMatches.toString(),
                    icon = Icons.Rounded.SportsEsports,
                    accent = ShunyaTeal,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Win Rate",
                    value = "${stats.winRatePercent}%",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = SaffronGold,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "Best Streak",
                    value = "${stats.bestStreak} Wins",
                    icon = Icons.Rounded.LocalFireDepartment,
                    accent = ChaukdiCoral,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Total Coins Won",
                    value = formatCoins(stats.totalCoinsWon),
                    icon = null,
                    accent = WarmGoldLight,
                    useCoinIcon = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Win / Draw / Loss / Mastery Breakdown Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    BreakdownStat("Wins", stats.totalWins, ArcadeEmerald)
                    BreakdownStat("Bosses", stats.defeatedBossIds.size, Color(0xFFFF4D9D))
                    BreakdownStat("Cups", stats.tournamentsWonCount, SaffronGold)
                    BreakdownStat("Puzzles", stats.solvedPuzzleIds.size, ShunyaTeal)
                }
            }

            // Royal Crest & Trophy Case
            val unlockedTrophyCount = RoyalTrophies.all.count { it.isUnlocked(stats) }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.3.dp, SaffronGold.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ShunyaBrandLogoBadge(size = 44.dp, cornerRadius = 12.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Royal Trophy Case",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WarmGoldLight
                                )
                                Text(
                                    text = "$unlockedTrophyCount/${RoyalTrophies.all.size} Badges • ${stats.tournamentsWonCount} Cups Won",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ShunyaTeal
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.MilitaryTech,
                            contentDescription = "Royal trophies",
                            tint = SaffronGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(RoyalTrophies.all) { trophy ->
                            val earned = trophy.isUnlocked(stats)
                            Surface(
                                modifier = Modifier.width(136.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = if (earned) trophy.accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    width = if (earned) 1.5.dp else 1.dp,
                                    color = if (earned) trophy.accent else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (earned) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                            contentDescription = trophy.title,
                                            tint = if (earned) trophy.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        if (earned) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Unlocked",
                                                tint = ArcadeEmerald,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = trophy.title,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (earned) WarmGoldLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = trophy.requirementText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (earned) trophy.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Coin Missions Section
            Text(
                text = stringResource(R.string.missions_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            ArcadeMissions.all.forEach { mission ->
                val currentProgress = when (mission.id) {
                    "win_3", "win_10" -> stats.totalWins
                    "streak_3" -> stats.bestStreak
                    "boss_2", "boss_5" -> stats.defeatedBossIds.size
                    "puzzles_3" -> stats.solvedPuzzleIds.size
                    "cup_1" -> stats.tournamentsWonCount
                    "xp_500" -> stats.xp
                    else -> 0
                }.coerceAtMost(mission.targetCount)

                val isClaimed = mission.id in stats.claimedMissionIds
                val isCompleted = currentProgress >= mission.targetCount

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (isCompleted && !isClaimed) SaffronGold else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mission.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${mission.description} ($currentProgress/${mission.targetCount})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { currentProgress.toFloat() / mission.targetCount.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (isCompleted) ArcadeEmerald else SaffronGold,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        when {
                            isClaimed -> {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Mission claimed",
                                    tint = ArcadeEmerald,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            isCompleted -> {
                                Button(
                                    onClick = { onClaimMission(mission) },
                                    modifier = Modifier.testTag("claim_mission_${mission.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SaffronGold,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text("+${mission.rewardCoins}")
                                }
                            }
                            else -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GoldCoinIcon(size = 15.dp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+${mission.rewardCoins}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmGoldLight
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Preferences
            Text(
                text = stringResource(R.string.preferences_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (stats.soundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = null,
                                tint = SaffronGold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.sound_effects),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Switch(
                            checked = stats.soundEnabled,
                            onCheckedChange = onToggleSound,
                            modifier = Modifier.testTag("switch_sound")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = ShunyaTeal
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.haptic_feedback),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Switch(
                            checked = stats.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                            modifier = Modifier.testTag("switch_haptics")
                        )
                    }
                }
            }

            // Recent Matches
            Text(
                text = stringResource(R.string.recent_matches),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (stats.recentMatches.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.no_matches_yet),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                stats.recentMatches.forEach { entry ->
                    MatchHistoryRow(entry = entry)
                }
            }

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_stats_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ChaukdiCoral.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = ChaukdiCoral,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.reset_stats),
                    color = ChaukdiCoral,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Brand Footer Badge
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    ShunyaBrandLogoBadge(size = 34.dp, cornerRadius = 10.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmGoldLight
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditProfile) {
        var nameInput by remember { mutableStateOf(stats.playerName) }
        var selectedAvatarId by remember { mutableStateOf(stats.avatarId) }

        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Customize Player Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 18) nameInput = it },
                        label = { Text("Player Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Choose Emblem",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PlayerAvatar.entries.forEach { av ->
                            val isChosen = av.id == selectedAvatarId
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedAvatarId = av.id },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isChosen) av.accent.copy(alpha = 0.22f) else Color.Transparent,
                                border = if (isChosen) BorderStroke(1.5.dp, av.accent) else null
                            ) {
                                AvatarEmblem(
                                    avatar = av,
                                    size = 38.dp,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateProfile(nameInput, selectedAvatarId)
                        showEditProfile = false
                    }
                ) {
                    Text("Save", color = SaffronGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfile = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Career Stats?") },
            text = { Text("Your XP, wins, losses, streaks, and recent match list will be cleared. Your Gold Coins and unlocked themes stay safe.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetStats()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = ChaukdiCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector?,
    accent: Color,
    modifier: Modifier = Modifier,
    useCoinIcon: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (useCoinIcon) {
                    GoldCoinIcon(size = 18.dp)
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BreakdownStat(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MatchHistoryRow(entry: MatchHistoryEntry) {
    val outcomeLabel = when {
        entry.mode == GameMode.TWO_PLAYER && entry.outcome == MatchOutcome.WIN_X -> "2P: Player 1 Won"
        entry.mode == GameMode.TWO_PLAYER && entry.outcome == MatchOutcome.WIN_O -> "2P: Player 2 Won"
        entry.outcome == MatchOutcome.WIN_X -> "Victory vs AI (${entry.difficulty?.label ?: ""})"
        entry.outcome == MatchOutcome.WIN_O -> "Defeat vs AI (${entry.difficulty?.label ?: ""})"
        else -> "Draw (${entry.boardSize.label})"
    }

    val deltaText = if (entry.coinsDelta >= 0) "+${formatCoins(entry.coinsDelta)}" else formatCoins(entry.coinsDelta)
    val deltaColor = if (entry.coinsDelta >= 0) ArcadeEmerald else ChaukdiCoral

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = outcomeLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = entry.boardSize.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                GoldCoinIcon(size = 16.dp)
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = deltaText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = deltaColor
                )
            }
        }
    }
}
