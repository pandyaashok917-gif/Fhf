package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BoardThemeSpec
import com.example.model.BoardThemes
import com.example.model.CustomColorConfig
import com.example.model.CustomDesignSpec
import com.example.model.GameUiState
import com.example.model.PlayerSymbol
import com.example.model.PowerUpType
import com.example.model.TokenColorPalette
import com.example.model.TokenColorPalettes
import com.example.model.TokenStyle
import com.example.ui.components.ColorStudioCard
import com.example.ui.components.DesignStudioCard
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.LuckySpinWheelCard
import com.example.ui.components.RainbowSpectrumColors
import com.example.ui.components.TokenPreviewBox
import com.example.ui.components.formatCoins
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.ChaukdiCoral
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.IconButton
import com.example.model.ColorStudioEngine
import com.example.model.CuratedStudioCombos
import com.example.model.DesignStudioEngine
import com.example.model.StudioPresetCombo

private enum class ShopCategory(val label: String) {
    ALL("All"),
    STUDIO("100K Studio"),
    BOARDS("Board Colors"),
    DESIGNS("Chaukdi & Shunya"),
    PALETTES("Token Colors"),
    POWERUPS("Power-Ups")
}

@Composable
fun ShopScreen(
    state: GameUiState,
    onClaimDailyBonus: () -> Unit,
    onClaimFreeRefill: () -> Unit,
    onSpinComplete: (Int) -> Unit,
    onThemeAction: (BoardThemeSpec) -> Unit,
    onTokenAction: (TokenStyle) -> Unit,
    onPaletteAction: (TokenColorPalette) -> Unit,
    onApplyCustomColor: (CustomColorConfig) -> Unit,
    onApplyCustomDesign: (CustomDesignSpec) -> Unit,
    onApplyStudioCombo: (StudioPresetCombo) -> Unit,
    onSaveStudioCombo: () -> Unit,
    onRemoveStudioCombo: (StudioPresetCombo) -> Unit,
    onBuyPowerUp: (PowerUpType) -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = state.stats
    val activeTheme = state.activeTheme
    var selectedCategory by remember { mutableStateOf(ShopCategory.ALL) }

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
            // Hero Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, SaffronGold.copy(alpha = 0.5f)),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = stringResource(R.string.shop_hero_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.2f),
                                        Color(0xFF0D1322).copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GoldCoinIcon(size = 24.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${formatCoins(stats.coinBalance)} Coins",
                                style = MaterialTheme.typography.headlineMedium,
                                color = WarmGoldLight
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.shop_hero_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Lucky Spin Wheel
            LuckySpinWheelCard(
                isSpinAvailable = state.isSpinAvailable,
                lastSpinReward = state.lastSpinReward,
                onSpinComplete = onSpinComplete
            )

            // Daily Gold Chest
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SaffronGold.copy(alpha = 0.16f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = SaffronGold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.daily_bonus_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (state.isDailyBonusAvailable) {
                                    stringResource(R.string.daily_bonus_ready)
                                } else {
                                    stringResource(R.string.daily_bonus_claimed)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (state.isDailyBonusAvailable) {
                                    ArcadeEmerald
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    Button(
                        onClick = onClaimDailyBonus,
                        enabled = state.isDailyBonusAvailable,
                        modifier = Modifier.testTag("shop_daily_claim_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronGold,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(if (state.isDailyBonusAvailable) "Claim +500" else "Claimed")
                    }
                }
            }

            if (stats.coinBalance < 50) {
                OutlinedButton(
                    onClick = onClaimFreeRefill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("shop_free_refill_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, ArcadeEmerald)
                ) {
                    GoldCoinIcon(size = 18.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.claim_free_coins),
                        color = ArcadeEmerald,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Category Filter Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(ShopCategory.entries) { category ->
                    val selected = selectedCategory == category
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("shop_tab_${category.name.lowercase()}")
                            .clickable { selectedCategory = category },
                        shape = RoundedCornerShape(50),
                        color = if (selected) SaffronGold else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (selected) SaffronGold else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // 100,000+ Color Studio, Curated Royal Mixes & 100,000+ Design Studio
            if (selectedCategory == ShopCategory.ALL || selectedCategory == ShopCategory.STUDIO) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.2.dp, Brush.linearGradient(listOf(SaffronGold, ShunyaTeal)))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Royal Curated & Saved Mixes",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = WarmGoldLight
                                )
                                Text(
                                    text = "1-tap apply Color + Design combos or save your active mix",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = onSaveStudioCombo,
                                modifier = Modifier.testTag("save_studio_combo_btn"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SaffronGold),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdd,
                                    contentDescription = "Save Mix",
                                    tint = SaffronGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Save Mix", color = WarmGoldLight, style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(CuratedStudioCombos.featured) { combo ->
                                val cfg = ColorStudioEngine.configForIndex(combo.colorIndex)
                                val dSpec = DesignStudioEngine.designForId(combo.designId, enabled = true)
                                val isComboActive = stats.customColorConfig.enabled &&
                                    stats.customColorConfig.colorIndex == combo.colorIndex &&
                                    stats.customDesignSpec.enabled &&
                                    stats.customDesignSpec.designId == combo.designId

                                Surface(
                                    modifier = Modifier
                                        .width(156.dp)
                                        .clickable { onApplyStudioCombo(combo) }
                                        .testTag("curated_combo_${combo.colorIndex}_${combo.designId}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = cfg.boardSurfaceColor,
                                    border = BorderStroke(
                                        width = if (isComboActive) 2.dp else 1.2.dp,
                                        color = if (isComboActive) ArcadeEmerald else cfg.cellBorderColor
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TokenPreviewBox(
                                                    symbol = PlayerSymbol.X,
                                                    tokenStyle = TokenStyle.CLASSIC,
                                                    customDesignSpec = dSpec,
                                                    xColor = cfg.xTokenColor,
                                                    oColor = cfg.oTokenColor,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                TokenPreviewBox(
                                                    symbol = PlayerSymbol.O,
                                                    tokenStyle = TokenStyle.CLASSIC,
                                                    customDesignSpec = dSpec,
                                                    xColor = cfg.xTokenColor,
                                                    oColor = cfg.oTokenColor,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            if (isComboActive) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Active",
                                                    tint = ArcadeEmerald,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = combo.title,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = WarmGoldLight,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "C#${combo.colorIndex} • D#${combo.designId}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ShunyaTeal
                                        )
                                    }
                                }
                            }
                        }

                        if (stats.savedStudioCombos.isNotEmpty()) {
                            Text(
                                text = "Your Favorite Mixes (${stats.savedStudioCombos.size}/4)",
                                style = MaterialTheme.typography.labelLarge,
                                color = ShunyaTeal
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(stats.savedStudioCombos) { saved ->
                                    val cfg = ColorStudioEngine.configForIndex(saved.colorIndex)
                                    Surface(
                                        modifier = Modifier
                                            .clickable { onApplyStudioCombo(saved) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = cfg.cellSurfaceColor,
                                        border = BorderStroke(1.dp, cfg.cellBorderColor)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(cfg.xTokenColor)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(cfg.oTokenColor)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = saved.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = WarmGoldLight
                                            )
                                            IconButton(
                                                onClick = { onRemoveStudioCombo(saved) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Delete mix",
                                                    tint = ChaukdiCoral,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ColorStudioCard(
                    currentConfig = stats.customColorConfig,
                    onApplyConfig = onApplyCustomColor
                )

                DesignStudioCard(
                    currentSpec = stats.customDesignSpec,
                    xColor = state.effectiveXColor,
                    oColor = state.effectiveOColor,
                    boardSurface = activeTheme.boardSurface,
                    cellSurface = activeTheme.cellSurface,
                    cellBorder = activeTheme.cellBorder,
                    onApplySpec = onApplyCustomDesign
                )
            }

            // Tactical Power-Up Armory
            if (selectedCategory == ShopCategory.ALL || selectedCategory == ShopCategory.POWERUPS) {
                Text(
                    text = "Tactical Power-Ups",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                PowerUpType.entries.forEach { type ->
                    val owned = stats.chargeCount(type)
                    val canAfford = stats.coinBalance >= type.bundlePrice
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

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(imageVector = icon, contentDescription = null, tint = accent)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${type.title} (Owned: $owned)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${type.description} • +${type.bundleCount} charges",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onBuyPowerUp(type) },
                                enabled = canAfford,
                                modifier = Modifier.testTag("buy_powerup_${type.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SaffronGold,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                GoldCoinIcon(size = 14.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(formatCoins(type.bundlePrice), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Section 1: Board Colors & Themes (13 colors including ₹1 Special & 100,000 Real Rainbow Color)
            if (selectedCategory == ShopCategory.ALL || selectedCategory == ShopCategory.BOARDS) {
                Text(
                    text = "${stringResource(R.string.board_themes_title)} (${BoardThemes.all.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                BoardThemes.all.forEach { themeSpec ->
                    val isUnlocked = themeSpec.id in stats.unlockedThemeIds
                    val isSelected = !stats.customColorConfig.enabled && themeSpec.id == stats.selectedThemeId
                    val canAfford = stats.coinBalance >= themeSpec.price

                    val cardBorder = when {
                        isSelected -> BorderStroke(2.dp, SaffronGold)
                        themeSpec.isRainbow -> BorderStroke(
                            1.6.dp,
                            Brush.linearGradient(RainbowSpectrumColors)
                        )
                        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = cardBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = themeSpec.boardSurface,
                                border = if (themeSpec.isRainbow) {
                                    BorderStroke(2.dp, Brush.sweepGradient(RainbowSpectrumColors))
                                } else {
                                    BorderStroke(1.5.dp, themeSpec.cellBorder)
                                }
                            ) {
                                if (themeSpec.isRainbow) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.linearGradient(RainbowSpectrumColors)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "Rainbow preview",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(themeSpec.xColor)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(themeSpec.oColor)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = themeSpec.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (themeSpec.isRainbow) WarmGoldLight else MaterialTheme.colorScheme.onSurface
                                    )
                                    themeSpec.badgeText?.let { badge ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (themeSpec.isRainbow) {
                                                Color(0xFFFF2E63).copy(alpha = 0.25f)
                                            } else {
                                                ArcadeEmerald.copy(alpha = 0.2f)
                                            }
                                        ) {
                                            Text(
                                                text = badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (themeSpec.isRainbow) Color(0xFFFF8FAB) else ArcadeEmerald,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = themeSpec.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            ShopActionButton(
                                isSelected = isSelected,
                                isUnlocked = isUnlocked,
                                price = themeSpec.price,
                                canAfford = canAfford,
                                testTag = "theme_btn_${themeSpec.id}",
                                onClick = { onThemeAction(themeSpec) }
                            )
                        }
                    }
                }
            }

            // Section 2: Chaukdi & Shunya Designs (9 designs including 100,000 Rambo Design)
            if (selectedCategory == ShopCategory.ALL || selectedCategory == ShopCategory.DESIGNS) {
                Text(
                    text = "${stringResource(R.string.token_styles_title)} (${TokenStyle.entries.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                TokenStyle.entries.forEach { token ->
                    val isUnlocked = token.id in stats.unlockedTokenIds
                    val isSelected = !stats.customDesignSpec.enabled && token.id == stats.selectedTokenId
                    val canAfford = stats.coinBalance >= token.price

                    val cardBorder = when {
                        isSelected -> BorderStroke(2.dp, SaffronGold)
                        token.isRambo -> BorderStroke(
                            1.6.dp,
                            Brush.linearGradient(RainbowSpectrumColors)
                        )
                        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = cardBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = activeTheme.cellSurface,
                                border = BorderStroke(1.dp, activeTheme.cellBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TokenPreviewBox(
                                        symbol = PlayerSymbol.X,
                                        tokenStyle = token,
                                        xColor = state.effectiveXColor,
                                        oColor = state.effectiveOColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    TokenPreviewBox(
                                        symbol = PlayerSymbol.O,
                                        tokenStyle = token,
                                        xColor = state.effectiveXColor,
                                        oColor = state.effectiveOColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = token.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (token.isRambo) WarmGoldLight else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (token.isRambo) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF7B2CBF).copy(alpha = 0.35f)
                                        ) {
                                            Text(
                                                text = "RAMBO",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFE0AAFF),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = token.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            ShopActionButton(
                                isSelected = isSelected,
                                isUnlocked = isUnlocked,
                                price = token.price,
                                canAfford = canAfford,
                                testTag = "token_btn_${token.id}",
                                onClick = { onTokenAction(token) }
                            )
                        }
                    }
                }
            }

            // Section 3: Token Color Combos (8 vibrant X & O color palettes)
            if (selectedCategory == ShopCategory.ALL || selectedCategory == ShopCategory.PALETTES) {
                Text(
                    text = "${stringResource(R.string.token_palettes_title)} (${TokenColorPalettes.all.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                TokenColorPalettes.all.forEach { palette ->
                    val isUnlocked = palette.id in stats.unlockedPaletteIds
                    val isSelected = !stats.customColorConfig.enabled && palette.id == stats.selectedPaletteId
                    val canAfford = stats.coinBalance >= palette.price

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            if (isSelected) 1.8.dp else 1.dp,
                            if (isSelected) ShunyaTeal else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (palette.id == TokenColorPalettes.THEME_DEFAULT.id) {
                                                activeTheme.xColor
                                            } else {
                                                palette.xColor
                                            }
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (palette.id == TokenColorPalettes.THEME_DEFAULT.id) {
                                                activeTheme.oColor
                                            } else {
                                                palette.oColor
                                            }
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = palette.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (palette.price == 1) {
                                        "Special 1-Coin X & O color combo"
                                    } else {
                                        "Custom Chaukdi (X) & Shunya (O) colors"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            ShopActionButton(
                                isSelected = isSelected,
                                isUnlocked = isUnlocked,
                                price = palette.price,
                                canAfford = canAfford,
                                testTag = "palette_btn_${palette.id}",
                                onClick = { onPaletteAction(palette) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ShopActionButton(
    isSelected: Boolean,
    isUnlocked: Boolean,
    price: Int,
    canAfford: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    when {
        isSelected -> {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ArcadeEmerald.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, ArcadeEmerald),
                modifier = Modifier.testTag(testTag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Equipped",
                        tint = ArcadeEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Equipped",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArcadeEmerald
                    )
                }
            }
        }

        isUnlocked -> {
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text("Equip", style = MaterialTheme.typography.labelLarge)
            }
        }

        else -> {
            Button(
                onClick = onClick,
                enabled = canAfford,
                modifier = Modifier.testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SaffronGold,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (!canAfford) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                } else {
                    GoldCoinIcon(size = 15.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                }
                Text(
                    text = formatCoins(price),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
