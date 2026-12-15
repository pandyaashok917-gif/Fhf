package com.example

import com.example.engine.ShunyaChaukdiEngine
import com.example.model.AiDifficulty
import com.example.model.ArcadeBosses
import com.example.model.ArcadePuzzles
import com.example.model.BoardPiece
import com.example.model.BoardSize
import com.example.model.BoardThemes
import com.example.model.ColorStudioEngine
import com.example.model.DesignStudioEngine
import com.example.model.CuratedStudioCombos
import com.example.model.PieceSize
import com.example.model.PlayerStats
import com.example.model.PlayerSymbol
import com.example.model.RoyalTrophies
import com.example.model.RuleVariant
import com.example.model.StudioPresetCombo
import com.example.model.TokenStyle
import com.example.model.TournamentBracketState
import com.example.model.TournamentTier
import com.example.model.UltimateBoardState
import com.example.model.defaultSizeClashInventory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `detects 3x3 diagonal win`() {
        val board = listOf(
            PlayerSymbol.X, PlayerSymbol.O, null,
            null, PlayerSymbol.X, PlayerSymbol.O,
            null, null, PlayerSymbol.X
        )
        val result = ShunyaChaukdiEngine.checkWinner(board, BoardSize.THREE_BY_THREE)
        assertNotNull(result)
        assertEquals(PlayerSymbol.X, result?.winner)
        assertEquals(listOf(0, 4, 8), result?.winningCells)
    }

    @Test
    fun `detects 4x4 row win`() {
        val board = listOf(
            null, null, null, null,
            PlayerSymbol.O, PlayerSymbol.O, PlayerSymbol.O, PlayerSymbol.O,
            PlayerSymbol.X, null, PlayerSymbol.X, null,
            null, null, null, null
        )
        val result = ShunyaChaukdiEngine.checkWinner(board, BoardSize.FOUR_BY_FOUR)
        assertNotNull(result)
        assertEquals(PlayerSymbol.O, result?.winner)
        assertEquals(listOf(4, 5, 6, 7), result?.winningCells)
    }

    @Test
    fun `detects 5x5 four-in-a-row diagonal win`() {
        val board = MutableList<PlayerSymbol?>(25) { null }
        board[1] = PlayerSymbol.X
        board[7] = PlayerSymbol.X
        board[13] = PlayerSymbol.X
        board[19] = PlayerSymbol.X
        val result = ShunyaChaukdiEngine.checkWinner(board, BoardSize.FIVE_BY_FIVE)
        assertNotNull(result)
        assertEquals(PlayerSymbol.X, result?.winner)
        assertEquals(listOf(1, 7, 13, 19), result?.winningCells)
    }

    @Test
    fun `returns null when no winner on 3x3`() {
        val board = listOf(
            PlayerSymbol.X, PlayerSymbol.O, PlayerSymbol.X,
            PlayerSymbol.X, PlayerSymbol.O, PlayerSymbol.O,
            PlayerSymbol.O, PlayerSymbol.X, PlayerSymbol.X
        )
        assertNull(ShunyaChaukdiEngine.checkWinner(board, BoardSize.THREE_BY_THREE))
    }

    @Test
    fun `master AI blocks immediate human winning move`() {
        val board = listOf(
            PlayerSymbol.X, PlayerSymbol.X, null,
            null, PlayerSymbol.O, null,
            null, null, null
        )
        val move = ShunyaChaukdiEngine.computeAiMove(
            board = board,
            boardSize = BoardSize.THREE_BY_THREE,
            aiSymbol = PlayerSymbol.O,
            difficulty = AiDifficulty.MASTER
        )
        assertEquals(2, move)
    }

    @Test
    fun `master AI takes immediate winning move over blocking`() {
        val board = listOf(
            PlayerSymbol.X, PlayerSymbol.X, null,
            PlayerSymbol.O, PlayerSymbol.O, null,
            PlayerSymbol.X, null, null
        )
        val move = ShunyaChaukdiEngine.computeAiMove(
            board = board,
            boardSize = BoardSize.THREE_BY_THREE,
            aiSymbol = PlayerSymbol.O,
            difficulty = AiDifficulty.MASTER
        )
        assertEquals(5, move)
    }

    @Test
    fun `infinity AI finds valid move accounting for vanishing piece`() {
        val board = listOf(
            PlayerSymbol.O, PlayerSymbol.X, PlayerSymbol.O,
            PlayerSymbol.X, PlayerSymbol.O, PlayerSymbol.X,
            null, null, null
        )
        val move = ShunyaChaukdiEngine.computeInfinityAiMove(
            board = board,
            boardSize = BoardSize.THREE_BY_THREE,
            aiSymbol = PlayerSymbol.O,
            aiQueue = listOf(0, 2, 4),
            humanQueue = listOf(1, 3, 5),
            maxPieces = 3,
            difficulty = AiDifficulty.MASTER
        )
        assertTrue(move in listOf(6, 7, 8))
    }

    @Test
    fun `verifies special theme pricing and rank progression`() {
        assertEquals(1, BoardThemes.CRIMSON_SPARK.price)
        assertEquals(100000, BoardThemes.REAL_RAINBOW.price)
        assertEquals(100000, TokenStyle.RAMBO_DESIGN.price)

        val stats = PlayerStats(xp = 550)
        assertEquals(6, stats.level)
        assertEquals("Gold Strategist", stats.rankTitle)
    }

    @Test
    fun `color studio maps all 100000 indices cleanly`() {
        assertEquals(100_000, ColorStudioEngine.TOTAL_COLORS)
        val first = ColorStudioEngine.configForIndex(1)
        val mid = ColorStudioEngine.configForIndex(50_000)
        val last = ColorStudioEngine.configForIndex(100_000)
        assertEquals(1, first.colorIndex)
        assertEquals(50_000, mid.colorIndex)
        assertEquals(100_000, last.colorIndex)
        assertTrue(first.accentColor != last.accentColor)
    }

    @Test
    fun `design studio bijection holds across 100000 designs`() {
        assertEquals(100_000, DesignStudioEngine.TOTAL_DESIGNS)
        for (id in 1..DesignStudioEngine.TOTAL_DESIGNS) {
            val spec = DesignStudioEngine.designForId(id)
            assertEquals(id, spec.designId)
            assertEquals(id, DesignStudioEngine.idForSpec(spec))
        }
    }

    @Test
    fun `gravity drop lands at lowest open row and skips blocked cells`() {
        val board = MutableList<PlayerSymbol?>(9) { null }
        // Column 1 has row 2 occupied
        board[7] = PlayerSymbol.X
        val land1 = ShunyaChaukdiEngine.findGravityLandingCell(board, BoardSize.THREE_BY_THREE, 1)
        assertEquals(4, land1)

        // If cell 4 is shield-blocked, it should land at row 0 (index 1)
        val land2 = ShunyaChaukdiEngine.findGravityLandingCell(board, BoardSize.THREE_BY_THREE, 1, blockedCells = setOf(4))
        assertEquals(1, land2)
    }

    @Test
    fun `AI avoids shield-blocked cells`() {
        val board = listOf(
            PlayerSymbol.X, PlayerSymbol.X, null,
            null, PlayerSymbol.O, null,
            null, null, null
        )
        val move = ShunyaChaukdiEngine.computeAiMove(
            board = board,
            boardSize = BoardSize.THREE_BY_THREE,
            aiSymbol = PlayerSymbol.O,
            difficulty = AiDifficulty.MASTER,
            blockedCells = setOf(2)
        )
        assertTrue(move != 2 && board[move] == null)
    }

    @Test
    fun `every tactical puzzle winning move creates an actual win`() {
        for (puzzle in ArcadePuzzles.all) {
            for (winIdx in puzzle.winningMoves) {
                val sim = puzzle.initialBoard.toMutableList()
                sim[winIdx] = puzzle.playerTurn
                val win = ShunyaChaukdiEngine.checkWinner(sim, puzzle.boardSize)
                assertNotNull("Puzzle ${puzzle.id} move $winIdx should win", win)
                assertEquals(puzzle.playerTurn, win?.winner)
            }
        }
    }

    @Test
    fun `size clash allows larger piece to gobble smaller opponent piece`() {
        val stacks = List(9) { idx ->
            if (idx == 4) listOf(BoardPiece(PlayerSymbol.X, PieceSize.SMALL)) else emptyList()
        }
        // Small cannot gobble Small; Medium and Large can
        assertTrue(!ShunyaChaukdiEngine.canPlaceSizeClash(stacks, 4, PieceSize.SMALL, PlayerSymbol.O))
        assertTrue(ShunyaChaukdiEngine.canPlaceSizeClash(stacks, 4, PieceSize.MEDIUM, PlayerSymbol.O))
        assertTrue(ShunyaChaukdiEngine.canPlaceSizeClash(stacks, 4, PieceSize.LARGE, PlayerSymbol.O))

        val aiMove = ShunyaChaukdiEngine.computeSizeClashAiMove(
            stacks = stacks,
            aiInventory = defaultSizeClashInventory(),
            humanInventory = defaultSizeClashInventory(),
            aiSymbol = PlayerSymbol.O,
            difficulty = AiDifficulty.MASTER
        )
        assertNotNull(aiMove)
        assertTrue(aiMove!!.first in 0..8)
    }

    @Test
    fun `ultimate 9x9 sends opponent to local mini board and detects meta win`() {
        var state = UltimateBoardState()
        // X plays mini-board 0, local cell 4 (center) -> global index 4; activeMiniBoard becomes 4
        state = ShunyaChaukdiEngine.applyUltimateMove(state, 4, PlayerSymbol.X)
        assertEquals(4, state.activeMiniBoard)
        assertEquals(PlayerSymbol.X, state.cells[4])

        // Winning 3 mini-boards in a row (0, 1, 2) triggers grand meta win
        val wonState = UltimateBoardState(
            cells = List(81) { idx ->
                when (idx) {
                    in listOf(0, 1, 2, 9, 10, 11, 18, 19) -> PlayerSymbol.X
                    else -> null
                }
            },
            miniWinners = listOf(PlayerSymbol.X, PlayerSymbol.X, null, null, null, null, null, null, null)
        )
        val finalMeta = ShunyaChaukdiEngine.applyUltimateMove(wonState, 20, PlayerSymbol.X)
        assertEquals(listOf(0, 1, 2), finalMeta.winningMetaCells)
        assertEquals(5, ArcadeBosses.all.size)
    }

    @Test
    fun `reverse AI avoids suicidal three-in-a-row line`() {
        // O already has 0 and 1 -> cell 2 completes a line for O (suicide in Reverse!). Safe moves are 4, 5, 6, 7, 8
        val board = listOf(
            PlayerSymbol.O, PlayerSymbol.O, null,
            PlayerSymbol.X, null, null,
            null, null, null
        )
        val move = ShunyaChaukdiEngine.computeReverseAiMove(
            board = board,
            boardSize = BoardSize.THREE_BY_THREE,
            aiSymbol = PlayerSymbol.O,
            difficulty = AiDifficulty.MASTER
        )
        assertTrue("Reverse AI must avoid suicide cell 2, picked $move", move != 2 && board[move] == null)
    }

    @Test
    fun `knockout cup tiers, curated combos, and royal trophies are valid`() {
        assertEquals(3, TournamentTier.entries.size)
        TournamentTier.entries.forEach { tier ->
            assertEquals(3, tier.rivals.size)
            val bracket = TournamentBracketState(tier = tier, roundIndex = 1)
            assertEquals("Semifinal", bracket.roundLabel)
            assertEquals(tier.rivals[1], bracket.currentRival)
        }

        assertEquals(5, CuratedStudioCombos.featured.size)
        CuratedStudioCombos.featured.forEach { combo ->
            assertTrue(combo.colorIndex in 1..ColorStudioEngine.TOTAL_COLORS)
            assertTrue(combo.designId in 1..DesignStudioEngine.TOTAL_DESIGNS)
        }

        val emptyStats = PlayerStats()
        assertEquals(0, RoyalTrophies.all.count { it.isUnlocked(emptyStats) })
        val champStats = PlayerStats(
            totalWins = 5,
            reverseWinsCount = 1,
            sizeClashWinsCount = 1,
            ultimateWinsCount = 1,
            tournamentsWonCount = 1,
            defeatedBossIds = setOf("boss_raja", "boss_meera", "boss_vikram"),
            savedStudioCombos = listOf(StudioPresetCombo("Fav", 10, 20))
        )
        assertEquals(7, RoyalTrophies.all.count { it.isUnlocked(champStats) })
        assertEquals("Reverse", RuleVariant.REVERSE.label)
    }
}
