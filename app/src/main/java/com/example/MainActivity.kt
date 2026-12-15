package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.CoinWalletPill
import com.example.ui.components.RulesGuideDialog
import com.example.ui.components.ShunyaBrandLogoBadge
import com.example.ui.components.SplashLogoOverlay
import com.example.ui.screens.ArcadeScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaChaukdiTheme
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight
import com.example.viewmodel.ShunyaChaukdiViewModel

const val ROUTE_PLAY = "play"
const val ROUTE_ARENA = "arena"
const val ROUTE_SHOP = "shop"
const val ROUTE_STATS = "stats"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(
        route = ROUTE_PLAY,
        labelRes = R.string.nav_play,
        selectedIcon = Icons.Rounded.SportsEsports,
        unselectedIcon = Icons.Outlined.SportsEsports
    ),
    NavDestination(
        route = ROUTE_ARENA,
        labelRes = R.string.nav_arena,
        selectedIcon = Icons.Rounded.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents
    ),
    NavDestination(
        route = ROUTE_SHOP,
        labelRes = R.string.nav_shop,
        selectedIcon = Icons.Rounded.Storefront,
        unselectedIcon = Icons.Outlined.Storefront
    ),
    NavDestination(
        route = ROUTE_STATS,
        labelRes = R.string.nav_stats,
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShunyaChaukdiTheme(darkTheme = true) {
                ShunyaChaukdiApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShunyaChaukdiApp(
    viewModel: ShunyaChaukdiViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_PLAY
    var showSplash by remember { mutableStateOf(true) }
    var showRulesDialog by remember { mutableStateOf(false) }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightNavy)
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ShunyaTeal.copy(alpha = 0.09f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.15f, size.height * 0.12f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                SaffronGold.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.8f),
                            radius = size.maxDimension * 0.5f
                        )
                    )
                }
        ) {
            val useNavRail = maxWidth >= 680.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        navDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_rail_${dest.route}"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SaffronGold,
                                    selectedTextColor = SaffronGold,
                                    indicatorColor = SaffronGold.copy(alpha = 0.16f)
                                )
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ShunyaBrandLogoBadge(size = 38.dp, cornerRadius = 11.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.app_name),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = "Lv.${state.stats.level} ${state.stats.rankTitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmGoldLight
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showRulesDialog = true },
                                    modifier = Modifier.testTag("topbar_rules_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                        contentDescription = "How to play",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.toggleSound(!state.stats.soundEnabled) },
                                    modifier = Modifier.testTag("topbar_sound_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (state.stats.soundEnabled) {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeOff
                                        },
                                        contentDescription = if (state.stats.soundEnabled) {
                                            "Mute sound"
                                        } else {
                                            "Enable sound"
                                        },
                                        tint = if (state.stats.soundEnabled) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                CoinWalletPill(
                                    balance = state.stats.coinBalance,
                                    onClick = { navigateToTab(ROUTE_SHOP) }
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                tonalElevation = 8.dp
                            ) {
                                navDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val label = stringResource(dest.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("nav_bar_${dest.route}"),
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SaffronGold,
                                            selectedTextColor = SaffronGold,
                                            indicatorColor = SaffronGold.copy(alpha = 0.16f),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_PLAY,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(ROUTE_PLAY) {
                            PlayScreen(
                                state = state,
                                onCellClick = viewModel::onCellTapped,
                                onSelectPieceSize = viewModel::selectPieceSize,
                                onNewRound = viewModel::startNewRound,
                                onHintClick = viewModel::requestHint,
                                onUndoClick = viewModel::undoLastMove,
                                onSelectMode = viewModel::selectGameMode,
                                onSelectRuleVariant = viewModel::selectRuleVariant,
                                onSelectSeriesMode = viewModel::selectSeriesMode,
                                onToggleBlitz = viewModel::toggleBlitzMode,
                                onSelectDifficulty = viewModel::selectDifficulty,
                                onSelectBoardSize = viewModel::selectBoardSize,
                                onSelectStake = viewModel::selectStake,
                                onClaimFreeRefill = viewModel::claimFreeRefill,
                                onClaimDailyBonus = viewModel::claimDailyBonus,
                                onPowerUpClick = viewModel::onPowerUpSelected,
                                onQuickBuyPowerUp = viewModel::onBuyPowerUpBundle,
                                onExitBossBattle = viewModel::exitBossBattle,
                                onPlayNextTournamentRound = viewModel::playCurrentTournamentRound,
                                onExitTournament = viewModel::exitTournamentMatch
                            )
                        }
                        composable(ROUTE_ARENA) {
                            ArcadeScreen(
                                state = state,
                                onChallengeBoss = { boss ->
                                    viewModel.startBossBattle(boss)
                                    navigateToTab(ROUTE_PLAY)
                                },
                                onStartTournament = { tier ->
                                    viewModel.startTournament(tier)
                                    navigateToTab(ROUTE_PLAY)
                                },
                                onResumeTournament = {
                                    viewModel.playCurrentTournamentRound()
                                    navigateToTab(ROUTE_PLAY)
                                },
                                onClaimScratch = viewModel::claimScratchReward,
                                onPuzzleSolved = viewModel::onPuzzleSolved
                            )
                        }
                        composable(ROUTE_SHOP) {
                            ShopScreen(
                                state = state,
                                onClaimDailyBonus = viewModel::claimDailyBonus,
                                onClaimFreeRefill = viewModel::claimFreeRefill,
                                onSpinComplete = viewModel::spinLuckyWheel,
                                onThemeAction = viewModel::onThemeAction,
                                onTokenAction = viewModel::onTokenAction,
                                onPaletteAction = viewModel::onPaletteAction,
                                onApplyCustomColor = viewModel::onApplyCustomColor,
                                onApplyCustomDesign = viewModel::onApplyCustomDesign,
                                onApplyStudioCombo = viewModel::onApplyStudioCombo,
                                onSaveStudioCombo = viewModel::onSaveCurrentStudioCombo,
                                onRemoveStudioCombo = viewModel::onRemoveStudioCombo,
                                onBuyPowerUp = viewModel::onBuyPowerUpBundle
                            )
                        }
                        composable(ROUTE_STATS) {
                            StatsScreen(
                                state = state,
                                onUpdateProfile = viewModel::updateProfile,
                                onClaimMission = viewModel::claimMission,
                                onToggleSound = viewModel::toggleSound,
                                onToggleHaptics = viewModel::toggleHaptics,
                                onResetStats = viewModel::resetCareerStats
                            )
                        }
                    }
                }
            }
        }

        SplashLogoOverlay(
            visible = showSplash,
            onDismiss = { showSplash = false }
        )

        if (showRulesDialog) {
            RulesGuideDialog(onDismiss = { showRulesDialog = false })
        }
    }
}
