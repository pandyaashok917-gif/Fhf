package com.example.model

import androidx.compose.ui.graphics.Color

enum class PlayerSymbol {
    X, // Chaukdi
    O  // Shunya
}

enum class GameMode {
    VS_AI,
    TWO_PLAYER
}

enum class RuleVariant(val label: String, val subtitle: String) {
    STANDARD("Classic", "Traditional rules"),
    REVERSE("Reverse", "Avoid 3 in row!"),
    INFINITY("Infinity", "Oldest fades!"),
    GRAVITY("Gravity", "Drop to bottom!"),
    SIZE_CLASH("Size Clash", "Big eats small!"),
    ULTIMATE_9X9("Ultimate 9×9", "9-board battle!")
}

enum class PieceSize(val tier: Int, val shortCode: String, val scaleFactor: Float) {
    SMALL(1, "S", 0.50f),
    MEDIUM(2, "M", 0.75f),
    LARGE(3, "L", 1.00f)
}

data class BoardPiece(
    val symbol: PlayerSymbol,
    val size: PieceSize = PieceSize.LARGE
)

enum class PowerUpType(
    val id: String,
    val title: String,
    val shortLabel: String,
    val description: String,
    val bundlePrice: Int,
    val bundleCount: Int
) {
    BOMB(
        id = "bomb",
        title = "Blast Bomb",
        shortLabel = "Blast",
        description = "Destroy any opponent mark on the board",
        bundlePrice = 180,
        bundleCount = 2
    ),
    SHIELD(
        id = "shield",
        title = "Shield Lock",
        shortLabel = "Lock",
        description = "Lock an empty cell for 2 full rounds",
        bundlePrice = 150,
        bundleCount = 2
    ),
    DOUBLE_TURN(
        id = "double_turn",
        title = "2× Double Move",
        shortLabel = "2× Turn",
        description = "Play two consecutive moves this turn",
        bundlePrice = 220,
        bundleCount = 2
    )
}

enum class ArcadeEmote(val label: String, val emoji: String) {
    NICE("Nice Move!", "🔥"),
    WATCH_OUT("Watch Out!", "⚡"),
    GG("GG!", "👑"),
    OOPS("Whoa!", "😮")
}

enum class SeriesMode(val label: String, val targetWins: Int) {
    SINGLE("1 Match", 1),
    BEST_OF_3("Best of 3", 2)
}

enum class AiDifficulty(val label: String, val bonusCoins: Int) {
    EASY("Easy", 25),
    MEDIUM("Medium", 55),
    MASTER("Master", 120)
}

enum class BoardSize(val grid: Int, val winLength: Int, val label: String, val shortLabel: String) {
    THREE_BY_THREE(3, 3, "3×3 Classic", "3×3"),
    FOUR_BY_FOUR(4, 4, "4×4 Pro", "4×4"),
    FIVE_BY_FIVE(5, 4, "5×5 Grand (4 in row)", "5×5")
}

enum class StakeTier(val amount: Int, val label: String, val winPayout: Int) {
    FREE(0, "Free", 30),
    FIFTY(50, "50", 130),
    HUNDRED(100, "100", 275),
    TWO_FIFTY(250, "250", 700),
    FIVE_HUNDRED(500, "500", 1450),
    THOUSAND(1000, "1,000", 3000),
    TWO_FIVE_HUNDRED(2500, "2,500", 7800)
}

enum class MatchOutcome {
    IN_PROGRESS,
    WIN_X,
    WIN_O,
    DRAW
}

enum class PlayerAvatar(val id: String, val title: String, val accent: Color) {
    CROWN("crown", "Royal Crown", Color(0xFFFFB800)),
    BOLT("bolt", "Cyber Bolt", Color(0xFF00D2B8)),
    FLAME("flame", "Blaze Strike", Color(0xFFFF5A5F)),
    STAR("star", "Star Ace", Color(0xFF9D4EDD)),
    DIAMOND("diamond", "Diamond Pro", Color(0xFF4CC9F0)),
    SHIELD("shield", "Shield Legend", Color(0xFF2ED573));

    companion object {
        fun byId(id: String): PlayerAvatar = entries.firstOrNull { it.id == id } ?: CROWN
    }
}

data class WinResult(
    val winner: PlayerSymbol,
    val winningCells: List<Int>
)

data class UltimateBoardState(
    val cells: List<PlayerSymbol?> = List(81) { null },
    val miniWinners: List<PlayerSymbol?> = List(9) { null },
    val miniDraws: Set<Int> = emptySet(),
    val activeMiniBoard: Int? = null,
    val winningMetaCells: List<Int> = emptyList()
)

data class ArcadeBossSpec(
    val id: String,
    val stage: Int,
    val name: String,
    val title: String,
    val avatar: PlayerAvatar,
    val accent: Color,
    val ruleVariant: RuleVariant,
    val boardSize: BoardSize,
    val difficulty: AiDifficulty,
    val rewardCoins: Int,
    val introLine: String,
    val winTaunt: String,
    val loseQuote: String
)

object ArcadeBosses {
    val all: List<ArcadeBossSpec> = listOf(
        ArcadeBossSpec(
            id = "boss_raja",
            stage = 1,
            name = "Raja Rookie",
            title = "Gatekeeper of Shunya",
            avatar = PlayerAvatar.SHIELD,
            accent = Color(0xFF2ED573),
            ruleVariant = RuleVariant.STANDARD,
            boardSize = BoardSize.THREE_BY_THREE,
            difficulty = AiDifficulty.EASY,
            rewardCoins = 150,
            introLine = "Show me your basics on 3×3 Classic!",
            winTaunt = "Ha! Even a gatekeeper knows that trick!",
            loseQuote = "Well played! You're ready for tougher arenas."
        ),
        ArcadeBossSpec(
            id = "boss_meera",
            stage = 2,
            name = "Meera Mirage",
            title = "Queen of Infinity",
            avatar = PlayerAvatar.STAR,
            accent = Color(0xFFFF4D9D),
            ruleVariant = RuleVariant.INFINITY,
            boardSize = BoardSize.THREE_BY_THREE,
            difficulty = AiDifficulty.MEDIUM,
            rewardCoins = 300,
            introLine = "Nothing stays forever — watch your oldest piece!",
            winTaunt = "Poof! Your plan vanished before your eyes!",
            loseQuote = "Brilliant timing! You saw through the mirage."
        ),
        ArcadeBossSpec(
            id = "boss_vikram",
            stage = 3,
            name = "Vikram Goliath",
            title = "King of Size Clash",
            avatar = PlayerAvatar.FLAME,
            accent = Color(0xFFFF9F1C),
            ruleVariant = RuleVariant.SIZE_CLASH,
            boardSize = BoardSize.THREE_BY_THREE,
            difficulty = AiDifficulty.MEDIUM,
            rewardCoins = 450,
            introLine = "My Large tokens crush everything in their path!",
            winTaunt = "Crushed! Bigger always rules Size Clash!",
            loseQuote = "Incredible capture! You outsmarted the Goliath."
        ),
        ArcadeBossSpec(
            id = "boss_aria",
            stage = 4,
            name = "Aria Gravity",
            title = "4×4 Titan Strategist",
            avatar = PlayerAvatar.DIAMOND,
            accent = Color(0xFF4CC9F0),
            ruleVariant = RuleVariant.GRAVITY,
            boardSize = BoardSize.FOUR_BY_FOUR,
            difficulty = AiDifficulty.MASTER,
            rewardCoins = 650,
            introLine = "Every drop shapes the tower — think 4 moves ahead!",
            winTaunt = "Gravity pulled victory right into my hands!",
            loseQuote = "Unbelievable precision! The 4×4 tower bows to you."
        ),
        ArcadeBossSpec(
            id = "boss_samrat",
            stage = 5,
            name = "Samrat Shunya",
            title = "9×9 Grandmaster Emperor",
            avatar = PlayerAvatar.CROWN,
            accent = Color(0xFFFFB800),
            ruleVariant = RuleVariant.ULTIMATE_9X9,
            boardSize = BoardSize.THREE_BY_THREE,
            difficulty = AiDifficulty.MASTER,
            rewardCoins = 1200,
            introLine = "9 boards, 81 squares — survive the Ultimate War!",
            winTaunt = "The Empire remains undefeated. Try again!",
            loseQuote = "Long live the new Grandmaster of Shunya Chaukdi!"
        )
    )

    fun byId(id: String?): ArcadeBossSpec? = all.firstOrNull { it.id == id }
}

data class TournamentRival(
    val name: String,
    val title: String,
    val avatar: PlayerAvatar,
    val ruleVariant: RuleVariant,
    val boardSize: BoardSize,
    val difficulty: AiDifficulty
)

enum class TournamentTier(
    val id: String,
    val title: String,
    val subtitle: String,
    val entryFee: Int,
    val rewardCoins: Int,
    val accent: Color,
    val rivals: List<TournamentRival>
) {
    BRONZE(
        id = "bronze",
        title = "Bronze Rookie Cup",
        subtitle = "3 fast rounds • Great for coin farming",
        entryFee = 0,
        rewardCoins = 400,
        accent = Color(0xFFFF9F1C),
        rivals = listOf(
            TournamentRival("Kiran Swift", "Quarterfinal", PlayerAvatar.BOLT, RuleVariant.STANDARD, BoardSize.THREE_BY_THREE, AiDifficulty.EASY),
            TournamentRival("Neha Flip", "Semifinal", PlayerAvatar.STAR, RuleVariant.REVERSE, BoardSize.THREE_BY_THREE, AiDifficulty.MEDIUM),
            TournamentRival("Dev Titan", "Grand Final", PlayerAvatar.SHIELD, RuleVariant.INFINITY, BoardSize.THREE_BY_THREE, AiDifficulty.MEDIUM)
        )
    ),
    GOLD(
        id = "gold",
        title = "Gold Striker Cup",
        subtitle = "Pro mixed rules • High stakes knockout",
        entryFee = 100,
        rewardCoins = 950,
        accent = Color(0xFFFFB800),
        rivals = listOf(
            TournamentRival("Rohan Drop", "Quarterfinal", PlayerAvatar.DIAMOND, RuleVariant.GRAVITY, BoardSize.FOUR_BY_FOUR, AiDifficulty.MEDIUM),
            TournamentRival("Zara Clash", "Semifinal", PlayerAvatar.FLAME, RuleVariant.SIZE_CLASH, BoardSize.THREE_BY_THREE, AiDifficulty.MEDIUM),
            TournamentRival("Arjun Master", "Grand Final", PlayerAvatar.CROWN, RuleVariant.INFINITY, BoardSize.THREE_BY_THREE, AiDifficulty.MASTER)
        )
    ),
    ROYAL(
        id = "royal",
        title = "Samrat Royal Cup",
        subtitle = "Master gauntlet ending in Ultimate 9×9!",
        entryFee = 250,
        rewardCoins = 2500,
        accent = Color(0xFF00D2B8),
        rivals = listOf(
            TournamentRival("Maya Trap", "Quarterfinal", PlayerAvatar.STAR, RuleVariant.REVERSE, BoardSize.THREE_BY_THREE, AiDifficulty.MASTER),
            TournamentRival("Kabir Giant", "Semifinal", PlayerAvatar.FLAME, RuleVariant.SIZE_CLASH, BoardSize.THREE_BY_THREE, AiDifficulty.MASTER),
            TournamentRival("Emperor Shunya", "Grand Final", PlayerAvatar.CROWN, RuleVariant.ULTIMATE_9X9, BoardSize.THREE_BY_THREE, AiDifficulty.MASTER)
        )
    )
}

data class TournamentBracketState(
    val tier: TournamentTier,
    val roundIndex: Int = 0, // 0 = Quarterfinal, 1 = Semifinal, 2 = Grand Final
    val isEliminated: Boolean = false,
    val isChampion: Boolean = false
) {
    val currentRival: TournamentRival
        get() = tier.rivals[roundIndex.coerceIn(0, tier.rivals.lastIndex)]
    val roundLabel: String
        get() = when (roundIndex) {
            0 -> "Quarterfinal"
            1 -> "Semifinal"
            else -> "Grand Final"
        }
}

data class StudioPresetCombo(
    val title: String,
    val colorIndex: Int,
    val designId: Int
)

object CuratedStudioCombos {
    val featured: List<StudioPresetCombo> = listOf(
        StudioPresetCombo("Maharaja Gold", 12004, 15284),
        StudioPresetCombo("Royal Peacock", 55880, 48921),
        StudioPresetCombo("Cyber Neon", 74201, 77312),
        StudioPresetCombo("Emperor Prism", 88888, 99124),
        StudioPresetCombo("Crimson Blade", 38519, 31045)
    )
}

data class RoyalTrophySpec(
    val id: String,
    val title: String,
    val requirementText: String,
    val accent: Color,
    val isUnlocked: (PlayerStats) -> Boolean
)

object RoyalTrophies {
    val all: List<RoyalTrophySpec> = listOf(
        RoyalTrophySpec("first_win", "First Victory", "Win 1 match vs AI", Color(0xFF2ED573)) { it.totalWins >= 1 },
        RoyalTrophySpec("reverse_trickster", "Reverse Master", "Win a Reverse Trap match", Color(0xFFFF4D9D)) { it.reverseWinsCount >= 1 },
        RoyalTrophySpec("size_titan", "Size Clash Titan", "Win a Size Clash battle", Color(0xFFFF9F1C)) { it.sizeClashWinsCount >= 1 },
        RoyalTrophySpec("ult_conqueror", "9×9 Conqueror", "Win an Ultimate 9×9 match", Color(0xFF9D4EDD)) { it.ultimateWinsCount >= 1 },
        RoyalTrophySpec("cup_champ", "Cup Champion", "Win a 3-round Knockout Cup", Color(0xFFFFB800)) { it.tournamentsWonCount >= 1 },
        RoyalTrophySpec("boss_slayer", "Boss Slayer", "Defeat 3+ Arcade Bosses", Color(0xFF4CC9F0)) { it.defeatedBossIds.size >= 3 },
        RoyalTrophySpec("studio_artist", "100K Designer", "Save a Favorite Studio Combo", Color(0xFF00D2B8)) { it.savedStudioCombos.isNotEmpty() }
    )
}

data class BoardThemeSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val price: Int,
    val boardSurface: Color,
    val cellSurface: Color,
    val cellBorder: Color,
    val xColor: Color,
    val oColor: Color,
    val winHighlight: Color,
    val isRainbow: Boolean = false,
    val badgeText: String? = null
)

object BoardThemes {
    val ROYAL_INDIGO = BoardThemeSpec(
        id = "royal_indigo",
        title = "Royal Indigo",
        subtitle = "Deep midnight arcade slate",
        price = 0,
        boardSurface = Color(0xFF151E32),
        cellSurface = Color(0xFF1E2B47),
        cellBorder = Color(0xFF31446D),
        xColor = Color(0xFFFF5A5F),
        oColor = Color(0xFF00D2B8),
        winHighlight = Color(0xFFFFB800)
    )

    val CRIMSON_SPARK = BoardThemeSpec(
        id = "crimson_spark",
        title = "Crimson Spark",
        subtitle = "Special 1-Coin starter ruby color",
        price = 1,
        boardSurface = Color(0xFF2B1018),
        cellSurface = Color(0xFF421824),
        cellBorder = Color(0xFFFF4D6D),
        xColor = Color(0xFFFFD166),
        oColor = Color(0xFF4CC9F0),
        winHighlight = Color(0xFFFF9F1C),
        badgeText = "₹1 SPECIAL"
    )

    val EMERALD_VELVET = BoardThemeSpec(
        id = "emerald_velvet",
        title = "Emerald Velvet",
        subtitle = "Lush jade tournament felt",
        price = 200,
        boardSurface = Color(0xFF0E2923),
        cellSurface = Color(0xFF143C33),
        cellBorder = Color(0xFF236657),
        xColor = Color(0xFFFF7A59),
        oColor = Color(0xFF5CE1E6),
        winHighlight = Color(0xFFFFD166)
    )

    val OCEAN_SAPPHIRE = BoardThemeSpec(
        id = "ocean_sapphire",
        title = "Ocean Sapphire",
        subtitle = "Deep-sea cobalt & aqua",
        price = 250,
        boardSurface = Color(0xFF0B2239),
        cellSurface = Color(0xFF133354),
        cellBorder = Color(0xFF2978B5),
        xColor = Color(0xFFFF6B6B),
        oColor = Color(0xFF48CAE4),
        winHighlight = Color(0xFFFFE066)
    )

    val SUNSET_CORAL = BoardThemeSpec(
        id = "sunset_coral",
        title = "Sunset Coral",
        subtitle = "Warm twilight tangerine glow",
        price = 320,
        boardSurface = Color(0xFF2D1627),
        cellSurface = Color(0xFF44213A),
        cellBorder = Color(0xFFFF6B6B),
        xColor = Color(0xFFFFBE0B),
        oColor = Color(0xFF00F5D4),
        winHighlight = Color(0xFFFF9F1C)
    )

    val SAFFRON_PALACE = BoardThemeSpec(
        id = "saffron_palace",
        title = "Saffron Palace",
        subtitle = "Warm royal amber & bronze",
        price = 400,
        boardSurface = Color(0xFF2B1C10),
        cellSurface = Color(0xFF3E2918),
        cellBorder = Color(0xFF6B4729),
        xColor = Color(0xFFFF5964),
        oColor = Color(0xFFFFD166),
        winHighlight = Color(0xFFFFE699)
    )

    val AMETHYST_DUSK = BoardThemeSpec(
        id = "amethyst_dusk",
        title = "Amethyst Dusk",
        subtitle = "Velvet plum & lavender sheen",
        price = 500,
        boardSurface = Color(0xFF211330),
        cellSurface = Color(0xFF321E48),
        cellBorder = Color(0xFF9D4EDD),
        xColor = Color(0xFFFF758F),
        oColor = Color(0xFF72EFDD),
        winHighlight = Color(0xFFFEE440)
    )

    val ARCTIC_FROST = BoardThemeSpec(
        id = "arctic_frost",
        title = "Arctic Frost",
        subtitle = "Crisp glacier ice & mint",
        price = 550,
        boardSurface = Color(0xFF102A33),
        cellSurface = Color(0xFF183F4C),
        cellBorder = Color(0xFF64DFDF),
        xColor = Color(0xFFFF5E7E),
        oColor = Color(0xFF80FFDB),
        winHighlight = Color(0xFFFFFFFF)
    )

    val CYBER_VIOLET = BoardThemeSpec(
        id = "cyber_violet",
        title = "Cyber Violet",
        subtitle = "Electric synthwave arena",
        price = 650,
        boardSurface = Color(0xFF1E1338),
        cellSurface = Color(0xFF2C1D52),
        cellBorder = Color(0xFF533994),
        xColor = Color(0xFFFF4D9D),
        oColor = Color(0xFF38F2FF),
        winHighlight = Color(0xFFA6FF4D)
    )

    val NEON_LIME_ARENA = BoardThemeSpec(
        id = "neon_lime_arena",
        title = "Neon Lime",
        subtitle = "High-voltage cyber turf",
        price = 750,
        boardSurface = Color(0xFF112413),
        cellSurface = Color(0xFF1B3A1E),
        cellBorder = Color(0xFF80ED99),
        xColor = Color(0xFFFF595E),
        oColor = Color(0xFF38F2FF),
        winHighlight = Color(0xFFC7F9CC)
    )

    val SAKURA_BLOSSOM = BoardThemeSpec(
        id = "sakura_blossom",
        title = "Sakura Blossom",
        subtitle = "Spring rose & sky petals",
        price = 900,
        boardSurface = Color(0xFF2E1726),
        cellSurface = Color(0xFF47233B),
        cellBorder = Color(0xFFFF8FAB),
        xColor = Color(0xFFFFB3C6),
        oColor = Color(0xFF90E0EF),
        winHighlight = Color(0xFFFFE5EC)
    )

    val OBSIDIAN_GOLD = BoardThemeSpec(
        id = "obsidian_gold",
        title = "Obsidian Gold",
        subtitle = "Matte black & 24K gold trim",
        price = 1500,
        boardSurface = Color(0xFF121216),
        cellSurface = Color(0xFF1D1E24),
        cellBorder = Color(0xFFFFB800),
        xColor = Color(0xFFFFD166),
        oColor = Color(0xFFF8FAFC),
        winHighlight = Color(0xFFFFE082)
    )

    val REAL_RAINBOW = BoardThemeSpec(
        id = "real_rainbow",
        title = "Real Rainbow Color",
        subtitle = "Live animated 7-color prismatic board!",
        price = 100000,
        boardSurface = Color(0xFF16132B),
        cellSurface = Color(0xFF221C42),
        cellBorder = Color(0xFFFF59D6),
        xColor = Color(0xFFFF4D6D),
        oColor = Color(0xFF00F5D4),
        winHighlight = Color(0xFFFFE600),
        isRainbow = true,
        badgeText = "LEGENDARY"
    )

    val all: List<BoardThemeSpec> = listOf(
        ROYAL_INDIGO,
        CRIMSON_SPARK,
        EMERALD_VELVET,
        OCEAN_SAPPHIRE,
        SUNSET_CORAL,
        SAFFRON_PALACE,
        AMETHYST_DUSK,
        ARCTIC_FROST,
        CYBER_VIOLET,
        NEON_LIME_ARENA,
        SAKURA_BLOSSOM,
        OBSIDIAN_GOLD,
        REAL_RAINBOW
    )

    fun byId(id: String): BoardThemeSpec = all.firstOrNull { it.id == id } ?: ROYAL_INDIGO
}

enum class TokenStyle(
    val id: String,
    val title: String,
    val subtitle: String,
    val price: Int,
    val isRambo: Boolean = false
) {
    CLASSIC("classic", "Classic Bold", "Clean rounded arcade strokes", 0),
    NEON_GLOW("neon_glow", "Neon Glow", "Luminous double-halo outline", 250),
    ROYAL_GEM("royal_gem", "Royal Gem", "Faceted diamond & ring accents", 450),
    GOLD_CROWN("gold_crown", "Gold & Silver", "Metallic championship tokens", 700),
    FIRE_AND_ICE("fire_ice", "Fire & Ice", "Blazing twin-spark X & frost ring O", 950),
    PIXEL_ARCADE("pixel_arcade", "Pixel Arcade", "Crisp 8-bit retro square geometry", 1200),
    STARLIGHT_CREST("starlight_crest", "Starlight Crest", "Orbiting diamond sparkles", 1500),
    COSMIC_DUAL("cosmic_dual", "Cosmic Dual", "Parallel twin-line precision art", 2000),
    RAMBO_DESIGN("rambo_design", "Rambo Design", "Ultimate animated rainbow blade & armored crest!", 100000, isRambo = true);

    companion object {
        fun byId(id: String): TokenStyle = entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

data class TokenColorPalette(
    val id: String,
    val title: String,
    val xColor: Color,
    val oColor: Color,
    val price: Int
)

object TokenColorPalettes {
    val THEME_DEFAULT = TokenColorPalette("theme_default", "Theme Match", Color(0xFFFF5A5F), Color(0xFF00D2B8), 0)
    val RUBY_ICE = TokenColorPalette("ruby_ice", "Ruby & Ice", Color(0xFFFF2E63), Color(0xFF08D9D6), 1)
    val MANGO_LIME = TokenColorPalette("mango_lime", "Mango & Lime", Color(0xFFFF9F1C), Color(0xFF80ED99), 150)
    val MAGENTA_SKY = TokenColorPalette("magenta_sky", "Magenta & Sky", Color(0xFFF72585), Color(0xFF4CC9F0), 250)
    val GOLD_PEARL = TokenColorPalette("gold_pearl", "Gold & Pearl", Color(0xFFFFD166), Color(0xFFE2E8F0), 400)
    val VIOLET_MINT = TokenColorPalette("violet_mint", "Violet & Mint", Color(0xFFB5179E), Color(0xFF56CFE1), 500)
    val FLAME_COBALT = TokenColorPalette("flame_cobalt", "Flame & Cobalt", Color(0xFFFF5400), Color(0xFF3A86FF), 650)
    val ROSE_EMERALD = TokenColorPalette("rose_emerald", "Rose & Emerald", Color(0xFFFF758F), Color(0xFF2EC4B6), 800)

    val all: List<TokenColorPalette> = listOf(
        THEME_DEFAULT,
        RUBY_ICE,
        MANGO_LIME,
        MAGENTA_SKY,
        GOLD_PEARL,
        VIOLET_MINT,
        FLAME_COBALT,
        ROSE_EMERALD
    )

    fun byId(id: String): TokenColorPalette = all.firstOrNull { it.id == id } ?: THEME_DEFAULT
}

data class CustomColorConfig(
    val enabled: Boolean = false,
    val colorIndex: Int = 1,
    val accentHue: Float = 185f,
    val accentSat: Float = 0.85f,
    val accentVal: Float = 0.96f,
    val xHue: Float = 352f,
    val oHue: Float = 172f
) {
    val accentColor: Color
        get() = Color.hsv(((accentHue % 360f) + 360f) % 360f, accentSat.coerceIn(0.15f, 1f), accentVal.coerceIn(0.2f, 1f))

    val boardSurfaceColor: Color
        get() = Color.hsv(((accentHue % 360f) + 360f) % 360f, (accentSat * 0.62f).coerceIn(0.2f, 0.85f), 0.17f)

    val cellSurfaceColor: Color
        get() = Color.hsv(((accentHue % 360f) + 360f) % 360f, (accentSat * 0.56f).coerceIn(0.18f, 0.82f), 0.26f)

    val cellBorderColor: Color
        get() = accentColor

    val xTokenColor: Color
        get() = Color.hsv(((xHue % 360f) + 360f) % 360f, 0.88f, 1f)

    val oTokenColor: Color
        get() = Color.hsv(((oHue % 360f) + 360f) % 360f, 0.88f, 1f)

    fun toBoardThemeSpec(): BoardThemeSpec = BoardThemeSpec(
        id = "studio_color_$colorIndex",
        title = "Studio Color #${colorIndex}",
        subtitle = "Custom 100K Spectrum Mix",
        price = 0,
        boardSurface = boardSurfaceColor,
        cellSurface = cellSurfaceColor,
        cellBorder = cellBorderColor,
        xColor = xTokenColor,
        oColor = oTokenColor,
        winHighlight = Color.hsv(((accentHue + 45f) % 360f), 0.9f, 1f)
    )
}

object ColorStudioEngine {
    const val TOTAL_COLORS = 100_000

    fun configForIndex(rawIndex: Int): CustomColorConfig {
        val index = rawIndex.coerceIn(1, TOTAL_COLORS)
        val zeroBased = index - 1
        val hueBucket = zeroBased % 500
        val satBucket = (zeroBased / 500) % 10
        val valBucket = (zeroBased / 5000) % 20

        val hue = ((hueBucket * 137.508f + valBucket * 11f) % 360f)
        val sat = 0.42f + (satBucket / 9f) * 0.58f
        val value = 0.58f + (valBucket / 19f) * 0.42f
        val xHue = (hue + 145f + (satBucket * 13f)) % 360f
        val oHue = (hue + 235f + (valBucket * 9f)) % 360f

        return CustomColorConfig(
            enabled = true,
            colorIndex = index,
            accentHue = hue,
            accentSat = sat,
            accentVal = value,
            xHue = xHue,
            oHue = oHue
        )
    }

    fun indexFromTouch(normX: Float, normY: Float): Int {
        val xBucket = (normX.coerceIn(0f, 0.9999f) * 500f).toInt()
        val ySteps = (normY.coerceIn(0f, 0.9999f) * 200f).toInt()
        val satBucket = ySteps % 10
        val valBucket = (ySteps / 10).coerceIn(0, 19)
        return (valBucket * 5000 + satBucket * 500 + xBucket + 1).coerceIn(1, TOTAL_COLORS)
    }

    fun colorSwatchForIndex(rawIndex: Int): Color = configForIndex(rawIndex).accentColor
}

enum class StudioTokenShape(val title: String) {
    CLASSIC("Classic Arc"),
    NEON_HALO("Neon Halo"),
    BLADE("Tactical Blade"),
    PIXEL("8-Bit Pixel"),
    DUAL_RAIL("Dual Rail"),
    CALLIGRAPHY("Brush Stroke"),
    CRYSTAL("Crystal Facet"),
    CIRCUIT("Cyber Circuit"),
    TRIPLE_RIB("Triple Rib"),
    STAR_CUT("Star Cut")
}

enum class StudioOrnament(val title: String) {
    NONE("Pure Minimal"),
    CENTER_GEM("Center Gem"),
    FOUR_SPARK("4-Point Spark"),
    ORBIT_DOTS("Orbit Pearls"),
    CORNER_PIPS("Corner Pips"),
    MINI_CROWN("Royal Crown"),
    RETICLE("Target Reticle"),
    DIAMOND_CREST("Diamond Crest"),
    HALO_RING("Inner Ring"),
    AURORA_STAR("Aurora Star")
}

enum class StudioCellPattern(val title: String) {
    SOLID_GLASS("Matte Glass"),
    DIAGONAL_STRIPES("Diagonal Silk"),
    CYBER_GRID("Cyber Grid"),
    RADIAL_GLOW("Radial Aura"),
    CONCENTRIC("Ripple Rings"),
    CORNER_BRACKETS("Tech Brackets"),
    DOT_MATRIX("Dot Matrix"),
    DIAMOND_TILE("Diamond Mesh"),
    AURORA_WAVE("Aurora Horizon"),
    ROYAL_CHECK("Royal Diamond")
}

enum class StudioFrameShape(val title: String, val cornerRatio: Float) {
    SOFT_PILL("Soft Pill", 0.28f),
    SLEEK("Sleek Arc", 0.20f),
    CHAMFER("Arcade Trim", 0.12f),
    SHARP("Retro Square", 0.04f),
    CIRCLE_TOUCH("Orbital Cut", 0.36f)
}

enum class StudioFinish(val title: String) {
    SATIN("Satin Gloss"),
    METALLIC("24K Metallic"),
    NEON("Laser Neon"),
    FROSTED("Glacier Frost"),
    EMBER("Solar Ember"),
    HOLOGRAPHIC("Holographic"),
    ROYAL_INK("Deep Ink Core"),
    ELECTRIC("High Voltage"),
    PRISM("Prism Gradient"),
    RAINBOW_FLOW("Rainbow Flow")
}

data class CustomDesignSpec(
    val enabled: Boolean = false,
    val designId: Int = 1,
    val tokenShape: StudioTokenShape = StudioTokenShape.NEON_HALO,
    val ornament: StudioOrnament = StudioOrnament.CENTER_GEM,
    val cellPattern: StudioCellPattern = StudioCellPattern.RADIAL_GLOW,
    val frameShape: StudioFrameShape = StudioFrameShape.SLEEK,
    val finish: StudioFinish = StudioFinish.PRISM,
    val animatedAura: Boolean = true
) {
    val summaryLabel: String
        get() = "${tokenShape.title} • ${ornament.title} • ${cellPattern.title}"
}

object DesignStudioEngine {
    const val TOTAL_DESIGNS = 100_000

    fun designForId(rawId: Int, enabled: Boolean = true): CustomDesignSpec {
        val id = rawId.coerceIn(1, TOTAL_DESIGNS)
        val n = id - 1
        val shapes = StudioTokenShape.entries
        val ornaments = StudioOrnament.entries
        val patterns = StudioCellPattern.entries
        val frames = StudioFrameShape.entries
        val finishes = StudioFinish.entries

        val mixed = ((n.toLong() * 27_961L) % TOTAL_DESIGNS).toInt()
        val shapeIdx = mixed % 10
        val ornamentIdx = (mixed / 10) % 10
        val patternIdx = (mixed / 100) % 10
        val frameIdx = (mixed / 1_000) % 5
        val finishIdx = (mixed / 5_000) % 10
        val aura = ((mixed / 50_000) % 2) == 1

        return CustomDesignSpec(
            enabled = enabled,
            designId = id,
            tokenShape = shapes[shapeIdx],
            ornament = ornaments[ornamentIdx],
            cellPattern = patterns[patternIdx],
            frameShape = frames[frameIdx],
            finish = finishes[finishIdx],
            animatedAura = aura
        )
    }

    fun idForSpec(spec: CustomDesignSpec): Int {
        val shapeIdx = spec.tokenShape.ordinal
        val ornamentIdx = spec.ornament.ordinal
        val patternIdx = spec.cellPattern.ordinal
        val frameIdx = spec.frameShape.ordinal
        val finishIdx = spec.finish.ordinal
        val auraBit = if (spec.animatedAura) 1 else 0
        val mixed = shapeIdx +
            ornamentIdx * 10 +
            patternIdx * 100 +
            frameIdx * 1_000 +
            finishIdx * 5_000 +
            auraBit * 50_000
        val n = ((mixed.toLong() * 57_641L) % TOTAL_DESIGNS).toInt()
        return n + 1
    }
}

enum class PuzzleTier(val label: String, val accent: Color) {
    ROOKIE("Rookie", Color(0xFF2ED573)),
    PRO("Pro", Color(0xFF4CC9F0)),
    MASTER("Grandmaster", Color(0xFFFFB800))
}

data class TacticalPuzzleSpec(
    val id: String,
    val title: String,
    val tier: PuzzleTier,
    val hintText: String,
    val boardSize: BoardSize,
    val initialBoard: List<PlayerSymbol?>,
    val playerTurn: PlayerSymbol,
    val winningMoves: Set<Int>,
    val rewardCoins: Int
)

object ArcadePuzzles {
    val all: List<TacticalPuzzleSpec> = listOf(
        TacticalPuzzleSpec(
            id = "pzl_1",
            title = "Diagonal Strike",
            tier = PuzzleTier.ROOKIE,
            hintText = "Find the instant 3-in-a-row win for X!",
            boardSize = BoardSize.THREE_BY_THREE,
            initialBoard = listOf(
                PlayerSymbol.X, PlayerSymbol.O, null,
                PlayerSymbol.O, PlayerSymbol.X, null,
                null, null, null
            ),
            playerTurn = PlayerSymbol.X,
            winningMoves = setOf(8),
            rewardCoins = 120
        ),
        TacticalPuzzleSpec(
            id = "pzl_2",
            title = "Center Trap",
            tier = PuzzleTier.ROOKIE,
            hintText = "Claim the center to complete X's hidden line!",
            boardSize = BoardSize.THREE_BY_THREE,
            initialBoard = listOf(
                null, PlayerSymbol.O, PlayerSymbol.X,
                PlayerSymbol.O, null, null,
                PlayerSymbol.X, null, PlayerSymbol.O
            ),
            playerTurn = PlayerSymbol.X,
            winningMoves = setOf(4),
            rewardCoins = 140
        ),
        TacticalPuzzleSpec(
            id = "pzl_6",
            title = "Right Flank Finish",
            tier = PuzzleTier.ROOKIE,
            hintText = "Drop O into the missing right-column slot!",
            boardSize = BoardSize.THREE_BY_THREE,
            initialBoard = listOf(
                PlayerSymbol.X, null, PlayerSymbol.O,
                PlayerSymbol.X, PlayerSymbol.X, null,
                null, PlayerSymbol.O, PlayerSymbol.O
            ),
            playerTurn = PlayerSymbol.O,
            winningMoves = setOf(5),
            rewardCoins = 150
        ),
        TacticalPuzzleSpec(
            id = "pzl_3",
            title = "4×4 Top Sweep",
            tier = PuzzleTier.PRO,
            hintText = "Align 4 X marks along the top row!",
            boardSize = BoardSize.FOUR_BY_FOUR,
            initialBoard = listOf(
                PlayerSymbol.X, PlayerSymbol.X, null, PlayerSymbol.X,
                PlayerSymbol.O, PlayerSymbol.O, null, null,
                null, PlayerSymbol.O, null, null,
                null, null, null, null
            ),
            playerTurn = PlayerSymbol.X,
            winningMoves = setOf(2),
            rewardCoins = 180
        ),
        TacticalPuzzleSpec(
            id = "pzl_5",
            title = "Royal Anti-Diagonal",
            tier = PuzzleTier.PRO,
            hintText = "Spot the 4-in-a-row diagonal on 4×4!",
            boardSize = BoardSize.FOUR_BY_FOUR,
            initialBoard = listOf(
                PlayerSymbol.O, null, null, PlayerSymbol.X,
                null, PlayerSymbol.O, PlayerSymbol.X, null,
                null, null, PlayerSymbol.O, null,
                PlayerSymbol.X, null, null, null
            ),
            playerTurn = PlayerSymbol.X,
            winningMoves = setOf(9),
            rewardCoins = 200
        ),
        TacticalPuzzleSpec(
            id = "pzl_7",
            title = "4×4 Twin Threat",
            tier = PuzzleTier.PRO,
            hintText = "Seal the 3rd row horizontally with O!",
            boardSize = BoardSize.FOUR_BY_FOUR,
            initialBoard = listOf(
                PlayerSymbol.X, null, PlayerSymbol.X, null,
                null, PlayerSymbol.X, null, null,
                PlayerSymbol.O, null, PlayerSymbol.O, PlayerSymbol.O,
                null, null, null, PlayerSymbol.X
            ),
            playerTurn = PlayerSymbol.O,
            winningMoves = setOf(9),
            rewardCoins = 220
        ),
        TacticalPuzzleSpec(
            id = "pzl_4",
            title = "Grand Column Sweep",
            tier = PuzzleTier.MASTER,
            hintText = "Complete 4-in-a-row on the 5×5 Grand grid!",
            boardSize = BoardSize.FIVE_BY_FIVE,
            initialBoard = listOf(
                null, null, PlayerSymbol.O, null, null,
                null, PlayerSymbol.X, PlayerSymbol.O, null, null,
                null, PlayerSymbol.X, PlayerSymbol.O, null, null,
                null, PlayerSymbol.X, null, null, null,
                null, null, null, null, null
            ),
            playerTurn = PlayerSymbol.X,
            winningMoves = setOf(1, 21),
            rewardCoins = 260
        ),
        TacticalPuzzleSpec(
            id = "pzl_8",
            title = "Emperor Diagonal",
            tier = PuzzleTier.MASTER,
            hintText = "Link 4 X tokens diagonally through the heart of 5×5!",
            boardSize = BoardSize.FIVE_BY_FIVE,
            initialBoard = listOf(
                PlayerSymbol.X, null, PlayerSymbol.O, null, null,
                null, PlayerSymbol.X, null, PlayerSymbol.O, null,
                null, null, null, null, null,
                null, PlayerSymbol.O, null, PlayerSymbol.X, null,
                null, null, null, null, null
            ),
            playerTurn = PlayerSymbol.X,
            winningMoves = setOf(12),
            rewardCoins = 320
        )
    )
}

data class MissionSpec(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val rewardCoins: Int
)

object ArcadeMissions {
    val all = listOf(
        MissionSpec("win_3", "Hat-Trick Hero", "Win 3 matches against Computer", 3, 250),
        MissionSpec("win_10", "Arcade Champion", "Win 10 matches against Computer", 10, 750),
        MissionSpec("streak_3", "Unstoppable Streak", "Reach a 3-win streak vs AI", 3, 400),
        MissionSpec("boss_2", "Boss Challenger", "Defeat 2 Arcade Bosses", 2, 600),
        MissionSpec("boss_5", "Supreme Emperor", "Defeat all 5 Arcade Bosses", 5, 1500),
        MissionSpec("puzzles_3", "Tactical Mind", "Solve 3 Brain Puzzles", 3, 500),
        MissionSpec("cup_1", "Cup Champion", "Win a 3-round Knockout Cup", 1, 500),
        MissionSpec("xp_500", "Grand Strategist", "Earn 500 Career XP", 500, 1000)
    )
}

data class MatchHistoryEntry(
    val id: Long,
    val mode: GameMode,
    val difficulty: AiDifficulty?,
    val boardSize: BoardSize,
    val outcome: MatchOutcome,
    val coinsDelta: Int,
    val timestampMillis: Long
)

data class PlayerStats(
    val playerName: String = "Champion",
    val avatarId: String = PlayerAvatar.CROWN.id,
    val xp: Int = 0,
    val coinBalance: Int = 500,
    val totalWins: Int = 0,
    val totalLosses: Int = 0,
    val totalDraws: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCoinsWon: Int = 0,
    val unlockedThemeIds: Set<String> = setOf(BoardThemes.ROYAL_INDIGO.id),
    val selectedThemeId: String = BoardThemes.ROYAL_INDIGO.id,
    val unlockedTokenIds: Set<String> = setOf(TokenStyle.CLASSIC.id),
    val selectedTokenId: String = TokenStyle.CLASSIC.id,
    val unlockedPaletteIds: Set<String> = setOf(TokenColorPalettes.THEME_DEFAULT.id),
    val selectedPaletteId: String = TokenColorPalettes.THEME_DEFAULT.id,
    val customColorConfig: CustomColorConfig = CustomColorConfig(),
    val customDesignSpec: CustomDesignSpec = CustomDesignSpec(),
    val bombCharges: Int = 2,
    val shieldCharges: Int = 2,
    val doubleTurnCharges: Int = 2,
    val solvedPuzzleIds: Set<String> = emptySet(),
    val defeatedBossIds: Set<String> = emptySet(),
    val tournamentsWonCount: Int = 0,
    val reverseWinsCount: Int = 0,
    val sizeClashWinsCount: Int = 0,
    val ultimateWinsCount: Int = 0,
    val savedStudioCombos: List<StudioPresetCombo> = emptyList(),
    val powerUpsUsedCount: Int = 0,
    val claimedMissionIds: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val lastDailyClaimDay: Long = -1L,
    val lastSpinEpochMillis: Long = 0L,
    val lastScratchEpochMillis: Long = 0L,
    val recentMatches: List<MatchHistoryEntry> = emptyList()
) {
    val totalMatches: Int get() = totalWins + totalLosses + totalDraws
    val winRatePercent: Int
        get() = if (totalMatches == 0) 0 else ((totalWins * 100f) / totalMatches).toInt()

    val level: Int get() = (xp / 100) + 1
    val levelProgress: Float get() = (xp % 100) / 100f
    val rankTitle: String
        get() = when {
            level >= 15 -> "Royal Legend"
            level >= 10 -> "Grandmaster"
            level >= 6 -> "Gold Strategist"
            level >= 3 -> "Tactician"
            else -> "Challenger"
        }
    val avatar: PlayerAvatar get() = PlayerAvatar.byId(avatarId)

    fun chargeCount(type: PowerUpType): Int = when (type) {
        PowerUpType.BOMB -> bombCharges
        PowerUpType.SHIELD -> shieldCharges
        PowerUpType.DOUBLE_TURN -> doubleTurnCharges
    }
}

data class MoveSnapshot(
    val board: List<PlayerSymbol?>,
    val currentTurn: PlayerSymbol,
    val xQueue: List<Int>,
    val oQueue: List<Int>,
    val blockedCells: Map<Int, Int> = emptyMap(),
    val sizeClashStacks: List<List<BoardPiece>> = List(9) { emptyList() },
    val xPieceInventory: Map<PieceSize, Int> = defaultSizeClashInventory(),
    val oPieceInventory: Map<PieceSize, Int> = defaultSizeClashInventory(),
    val ultimateState: UltimateBoardState = UltimateBoardState()
)

fun defaultSizeClashInventory(): Map<PieceSize, Int> = mapOf(
    PieceSize.SMALL to 3,
    PieceSize.MEDIUM to 3,
    PieceSize.LARGE to 2
)

data class GameUiState(
    val boardSize: BoardSize = BoardSize.THREE_BY_THREE,
    val ruleVariant: RuleVariant = RuleVariant.STANDARD,
    val seriesMode: SeriesMode = SeriesMode.SINGLE,
    val isBlitzEnabled: Boolean = false,
    val blitzRemainingMs: Long = 10_000L,
    val board: List<PlayerSymbol?> = List(9) { null },
    val blockedCells: Map<Int, Int> = emptyMap(),
    val mysteryCells: Set<Int> = emptySet(),
    val activePowerUp: PowerUpType? = null,
    val doubleMoveActive: Boolean = false,
    // Size Clash (Gobblet) state
    val sizeClashStacks: List<List<BoardPiece>> = List(9) { emptyList() },
    val selectedPieceSize: PieceSize = PieceSize.MEDIUM,
    val xPieceInventory: Map<PieceSize, Int> = defaultSizeClashInventory(),
    val oPieceInventory: Map<PieceSize, Int> = defaultSizeClashInventory(),
    // Ultimate 9x9 state
    val ultimateState: UltimateBoardState = UltimateBoardState(),
    // Boss Championship Battle state
    val activeBossId: String? = null,
    val bossBannerQuote: String? = null,
    // Knockout Cup Bracket state
    val tournamentBracket: TournamentBracketState? = null,
    val isTournamentMatchActive: Boolean = false,
    // Standard/Infinity queues
    val xMoveQueue: List<Int> = emptyList(),
    val oMoveQueue: List<Int> = emptyList(),
    val moveHistory: List<MoveSnapshot> = emptyList(),
    val hintedCellIndex: Int? = null,
    val gameMode: GameMode = GameMode.VS_AI,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val selectedStake: StakeTier = StakeTier.FIFTY,
    val stakeCommitted: Boolean = false,
    val currentTurn: PlayerSymbol = PlayerSymbol.X,
    val startingPlayer: PlayerSymbol = PlayerSymbol.X,
    val outcome: MatchOutcome = MatchOutcome.IN_PROGRESS,
    val winningCells: List<Int> = emptyList(),
    val isAiThinking: Boolean = false,
    val sessionXScore: Int = 0,
    val sessionOScore: Int = 0,
    val sessionDraws: Int = 0,
    val cupXWins: Int = 0,
    val cupOWins: Int = 0,
    val cupRound: Int = 1,
    val cupChampion: PlayerSymbol? = null,
    val feverMultiplier: Float = 1f,
    val lastCoinDelta: Int = 0,
    val activeEmote: Pair<String, Long>? = null,
    val celebrationMessage: String? = null,
    val celebrationTick: Int = 0,
    val winConfettiTick: Int = 0,
    val stats: PlayerStats = PlayerStats(),
    val isDailyBonusAvailable: Boolean = true,
    val isSpinAvailable: Boolean = true,
    val isScratchAvailable: Boolean = true,
    val scratchCooldownRemainingMs: Long = 0L,
    val lastSpinReward: Int? = null
) {
    val activeTheme: BoardThemeSpec
        get() = if (stats.customColorConfig.enabled) {
            stats.customColorConfig.toBoardThemeSpec()
        } else {
            BoardThemes.byId(stats.selectedThemeId)
        }

    val activeTokenStyle: TokenStyle get() = TokenStyle.byId(stats.selectedTokenId)
    val activePalette: TokenColorPalette get() = TokenColorPalettes.byId(stats.selectedPaletteId)
    val activeBoss: ArcadeBossSpec? get() = ArcadeBosses.byId(activeBossId)

    val effectiveXColor: Color
        get() = when {
            stats.customColorConfig.enabled -> stats.customColorConfig.xTokenColor
            stats.selectedPaletteId == TokenColorPalettes.THEME_DEFAULT.id -> activeTheme.xColor
            else -> activePalette.xColor
        }

    val effectiveOColor: Color
        get() = when {
            stats.customColorConfig.enabled -> stats.customColorConfig.oTokenColor
            stats.selectedPaletteId == TokenColorPalettes.THEME_DEFAULT.id -> activeTheme.oColor
            else -> activePalette.oColor
        }

    val maxPiecesPerPlayer: Int get() = if (boardSize == BoardSize.THREE_BY_THREE) 3 else 4
    val nextVanishingCell: Int?
        get() {
            if (ruleVariant != RuleVariant.INFINITY || isMatchFinished) return null
            val queue = if (currentTurn == PlayerSymbol.X) xMoveQueue else oMoveQueue
            return if (queue.size >= maxPiecesPerPlayer) queue.firstOrNull() else null
        }

    val isMatchFinished: Boolean get() = outcome != MatchOutcome.IN_PROGRESS
    val moveCount: Int
        get() = when (ruleVariant) {
            RuleVariant.ULTIMATE_9X9 -> ultimateState.cells.count { it != null }
            RuleVariant.SIZE_CLASH -> sizeClashStacks.sumOf { it.size }
            else -> board.count { it != null }
        }

    val canUndo: Boolean
        get() = moveHistory.isNotEmpty() && !isMatchFinished && !isAiThinking && !isBlitzEnabled && !doubleMoveActive
}
