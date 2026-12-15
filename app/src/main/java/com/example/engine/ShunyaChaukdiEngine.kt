package com.example.engine

import com.example.model.AiDifficulty
import com.example.model.BoardPiece
import com.example.model.BoardSize
import com.example.model.PieceSize
import com.example.model.PlayerSymbol
import com.example.model.UltimateBoardState
import com.example.model.WinResult
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object ShunyaChaukdiEngine {

    fun generateWinLines(gridSize: Int, winLength: Int): List<List<Int>> {
        val lines = mutableListOf<List<Int>>()

        for (r in 0 until gridSize) {
            for (c in 0..(gridSize - winLength)) {
                lines.add((0 until winLength).map { offset -> r * gridSize + (c + offset) })
            }
        }
        for (c in 0 until gridSize) {
            for (r in 0..(gridSize - winLength)) {
                lines.add((0 until winLength).map { offset -> (r + offset) * gridSize + c })
            }
        }
        for (r in 0..(gridSize - winLength)) {
            for (c in 0..(gridSize - winLength)) {
                lines.add((0 until winLength).map { offset -> (r + offset) * gridSize + (c + offset) })
            }
        }
        for (r in 0..(gridSize - winLength)) {
            for (c in (winLength - 1) until gridSize) {
                lines.add((0 until winLength).map { offset -> (r + offset) * gridSize + (c - offset) })
            }
        }
        return lines
    }

    fun checkWinner(
        board: List<PlayerSymbol?>,
        boardSize: BoardSize
    ): WinResult? {
        val lines = generateWinLines(boardSize.grid, boardSize.winLength)
        for (line in lines) {
            val first = board[line.first()] ?: continue
            if (line.all { board[it] == first }) {
                return WinResult(winner = first, winningCells = line)
            }
        }
        return null
    }

    fun isBoardFull(board: List<PlayerSymbol?>, blockedCells: Set<Int> = emptySet()): Boolean =
        board.indices.none { board[it] == null && it !in blockedCells }

    fun findGravityLandingCell(
        board: List<PlayerSymbol?>,
        boardSize: BoardSize,
        tappedIndex: Int,
        blockedCells: Set<Int> = emptySet()
    ): Int? {
        val grid = boardSize.grid
        if (tappedIndex !in board.indices) return null
        val col = tappedIndex % grid
        for (row in (grid - 1) downTo 0) {
            val idx = row * grid + col
            if (board[idx] == null && idx !in blockedCells) {
                return idx
            }
        }
        return null
    }

    fun computeGravityAiMove(
        board: List<PlayerSymbol?>,
        boardSize: BoardSize,
        aiSymbol: PlayerSymbol,
        difficulty: AiDifficulty,
        blockedCells: Set<Int> = emptySet(),
        random: Random = Random.Default
    ): Int {
        val grid = boardSize.grid
        val legalDrops = (0 until grid).mapNotNull { col ->
            findGravityLandingCell(board, boardSize, col, blockedCells)
        }
        if (legalDrops.isEmpty()) return -1

        val humanSymbol = if (aiSymbol == PlayerSymbol.O) PlayerSymbol.X else PlayerSymbol.O

        val immediateWin = findImmediateWinningMove(board, boardSize, aiSymbol, legalDrops)
        if (immediateWin != null && (difficulty != AiDifficulty.EASY || random.nextFloat() < 0.5f)) {
            return immediateWin
        }

        val immediateBlock = findImmediateWinningMove(board, boardSize, humanSymbol, legalDrops)
        if (immediateBlock != null && (difficulty == AiDifficulty.MASTER || (difficulty == AiDifficulty.MEDIUM && random.nextFloat() < 0.8f))) {
            return immediateBlock
        }

        if (difficulty == AiDifficulty.EASY) {
            return legalDrops.random(random)
        }

        val lines = generateWinLines(grid, boardSize.winLength)
        val mutable = board.toMutableList()
        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (idx in legalDrops) {
            mutable[idx] = aiSymbol
            var score = evaluateHeuristic(mutable, lines, aiSymbol, humanSymbol)
            // Prefer center columns slightly
            val col = idx % grid
            val centerDist = kotlin.math.abs(col - (grid - 1) / 2f)
            score -= (centerDist * 6).toInt()
            mutable[idx] = null

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(idx)
            } else if (score == bestScore) {
                bestMoves.add(idx)
            }
        }
        return bestMoves.random(random)
    }

    fun computeInfinityAiMove(
        board: List<PlayerSymbol?>,
        boardSize: BoardSize,
        aiSymbol: PlayerSymbol,
        aiQueue: List<Int>,
        humanQueue: List<Int>,
        maxPieces: Int,
        difficulty: AiDifficulty,
        blockedCells: Set<Int> = emptySet(),
        random: Random = Random.Default
    ): Int {
        val available = board.indices.filter { board[it] == null && it !in blockedCells }
        if (available.isEmpty()) return -1

        val humanSymbol = if (aiSymbol == PlayerSymbol.O) PlayerSymbol.X else PlayerSymbol.O

        fun simulateNextBoard(
            baseBoard: List<PlayerSymbol?>,
            symbol: PlayerSymbol,
            queue: List<Int>,
            moveIdx: Int
        ): List<PlayerSymbol?> {
            val next = baseBoard.toMutableList()
            if (queue.size >= maxPieces) {
                val oldest = queue.first()
                next[oldest] = null
            }
            next[moveIdx] = symbol
            return next
        }

        // Check immediate AI win after vanishing oldest AI piece
        val winningMove = available.firstOrNull { idx ->
            val sim = simulateNextBoard(board, aiSymbol, aiQueue, idx)
            checkWinner(sim, boardSize)?.winner == aiSymbol
        }
        if (winningMove != null) {
            if (difficulty != AiDifficulty.EASY || random.nextFloat() < 0.5f) {
                return winningMove
            }
        }

        // Check immediate human threat after vanishing oldest human piece
        val blockMove = available.firstOrNull { idx ->
            val sim = simulateNextBoard(board, humanSymbol, humanQueue, idx)
            checkWinner(sim, boardSize)?.winner == humanSymbol
        }
        if (blockMove != null && (difficulty == AiDifficulty.MASTER || (difficulty == AiDifficulty.MEDIUM && random.nextFloat() < 0.8f))) {
            return blockMove
        }

        val lines = generateWinLines(boardSize.grid, boardSize.winLength)
        if (difficulty == AiDifficulty.EASY) {
            return available.random(random)
        }

        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()
        for (idx in available) {
            val sim = simulateNextBoard(board, aiSymbol, aiQueue, idx)
            val score = evaluateHeuristic(sim, lines, aiSymbol, humanSymbol)
            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(idx)
            } else if (score == bestScore) {
                bestMoves.add(idx)
            }
        }
        return bestMoves.random(random)
    }

    fun computeAiMove(
        board: List<PlayerSymbol?>,
        boardSize: BoardSize,
        aiSymbol: PlayerSymbol,
        difficulty: AiDifficulty,
        blockedCells: Set<Int> = emptySet(),
        random: Random = Random.Default
    ): Int {
        val available = board.indices.filter { board[it] == null && it !in blockedCells }
        if (available.isEmpty()) return -1

        val humanSymbol = if (aiSymbol == PlayerSymbol.O) PlayerSymbol.X else PlayerSymbol.O

        return when (difficulty) {
            AiDifficulty.EASY -> {
                val winningMove = findImmediateWinningMove(board, boardSize, aiSymbol, available)
                if (winningMove != null && random.nextFloat() < 0.4f) {
                    winningMove
                } else {
                    available.random(random)
                }
            }

            AiDifficulty.MEDIUM -> {
                findImmediateWinningMove(board, boardSize, aiSymbol, available)?.let { return it }
                if (random.nextFloat() < 0.75f) {
                    findImmediateWinningMove(board, boardSize, humanSymbol, available)?.let { return it }
                }
                if (random.nextFloat() < 0.6f) {
                    computeBestMove(board, boardSize, aiSymbol, humanSymbol, blockedCells, random)
                } else {
                    available.random(random)
                }
            }

            AiDifficulty.MASTER -> {
                findImmediateWinningMove(board, boardSize, aiSymbol, available)?.let { return it }
                findImmediateWinningMove(board, boardSize, humanSymbol, available)?.let { return it }
                computeBestMove(board, boardSize, aiSymbol, humanSymbol, blockedCells, random)
            }
        }
    }

    private fun findImmediateWinningMove(
        board: List<PlayerSymbol?>,
        boardSize: BoardSize,
        symbol: PlayerSymbol,
        available: List<Int>
    ): Int? {
        val mutable = board.toMutableList()
        for (idx in available) {
            mutable[idx] = symbol
            val won = checkWinner(mutable, boardSize)?.winner == symbol
            mutable[idx] = null
            if (won) return idx
        }
        return null
    }

    private fun computeBestMove(
        board: List<PlayerSymbol?>,
        boardSize: BoardSize,
        aiSymbol: PlayerSymbol,
        humanSymbol: PlayerSymbol,
        blockedCells: Set<Int>,
        random: Random
    ): Int {
        val available = board.indices.filter { board[it] == null && it !in blockedCells }
        if (available.isEmpty()) return -1

        if (boardSize == BoardSize.THREE_BY_THREE && available.size == 9) {
            val openings = listOf(4, 0, 2, 6, 8)
            return openings.random(random)
        }
        if (boardSize == BoardSize.FOUR_BY_FOUR && available.size >= 15) {
            val centerCells = listOf(5, 6, 9, 10).filter { it in available }
            if (centerCells.isNotEmpty()) return centerCells.random(random)
        }
        if (boardSize == BoardSize.FIVE_BY_FIVE && available.size >= 24) {
            val centerCells = listOf(12, 6, 8, 16, 18).filter { it in available }
            if (centerCells.isNotEmpty()) return centerCells.random(random)
        }

        val maxDepth = when (boardSize) {
            BoardSize.THREE_BY_THREE -> 9
            BoardSize.FOUR_BY_FOUR -> 4
            BoardSize.FIVE_BY_FIVE -> 3
        }
        val lines = generateWinLines(boardSize.grid, boardSize.winLength)
        val mutable = board.toMutableList()

        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (idx in available) {
            mutable[idx] = aiSymbol
            val score = minimax(
                board = mutable,
                lines = lines,
                depth = 0,
                maxDepth = maxDepth,
                isMaximizing = false,
                aiSymbol = aiSymbol,
                humanSymbol = humanSymbol,
                blockedCells = blockedCells,
                alpha = Int.MIN_VALUE,
                beta = Int.MAX_VALUE
            )
            mutable[idx] = null

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(idx)
            } else if (score == bestScore) {
                bestMoves.add(idx)
            }
        }
        return bestMoves.random(random)
    }

    private fun minimax(
        board: MutableList<PlayerSymbol?>,
        lines: List<List<Int>>,
        depth: Int,
        maxDepth: Int,
        isMaximizing: Boolean,
        aiSymbol: PlayerSymbol,
        humanSymbol: PlayerSymbol,
        blockedCells: Set<Int>,
        alpha: Int,
        beta: Int
    ): Int {
        val winner = checkWinnerFast(board, lines)
        if (winner == aiSymbol) return 1000 - depth
        if (winner == humanSymbol) return -1000 + depth
        if (board.indices.none { board[it] == null && it !in blockedCells }) return 0
        if (depth >= maxDepth) return evaluateHeuristic(board, lines, aiSymbol, humanSymbol)

        var currentAlpha = alpha
        var currentBeta = beta

        if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (i in board.indices) {
                if (board[i] == null && i !in blockedCells) {
                    board[i] = aiSymbol
                    val score = minimax(
                        board, lines, depth + 1, maxDepth, false,
                        aiSymbol, humanSymbol, blockedCells, currentAlpha, currentBeta
                    )
                    board[i] = null
                    best = max(best, score)
                    currentAlpha = max(currentAlpha, best)
                    if (currentBeta <= currentAlpha) break
                }
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (i in board.indices) {
                if (board[i] == null && i !in blockedCells) {
                    board[i] = humanSymbol
                    val score = minimax(
                        board, lines, depth + 1, maxDepth, true,
                        aiSymbol, humanSymbol, blockedCells, currentAlpha, currentBeta
                    )
                    board[i] = null
                    best = min(best, score)
                    currentBeta = min(currentBeta, best)
                    if (currentBeta <= currentAlpha) break
                }
            }
            return best
        }
    }

    private fun checkWinnerFast(
        board: List<PlayerSymbol?>,
        lines: List<List<Int>>
    ): PlayerSymbol? {
        for (line in lines) {
            val first = board[line[0]] ?: continue
            var allMatch = true
            for (k in 1 until line.size) {
                if (board[line[k]] != first) {
                    allMatch = false
                    break
                }
            }
            if (allMatch) return first
        }
        return null
    }

    private fun evaluateHeuristic(
        board: List<PlayerSymbol?>,
        lines: List<List<Int>>,
        aiSymbol: PlayerSymbol,
        humanSymbol: PlayerSymbol
    ): Int {
        var score = 0
        for (line in lines) {
            var aiCount = 0
            var humanCount = 0
            for (cell in line) {
                val cellVal = board[cell]
                if (cellVal == aiSymbol) {
                    aiCount++
                } else if (cellVal == humanSymbol) {
                    humanCount++
                }
            }
            if (aiCount > 0 && humanCount == 0) {
                score += aiCount * aiCount * 10
            } else if (humanCount > 0 && aiCount == 0) {
                score -= humanCount * humanCount * 12
            }
        }
        return score
    }

    // -------------------------------------------------------------------------
    // SIZE CLASH (Gobblet - Big Eats Small)
    // -------------------------------------------------------------------------

    fun canPlaceSizeClash(
        stacks: List<List<BoardPiece>>,
        index: Int,
        pieceSize: PieceSize,
        symbol: PlayerSymbol,
        blockedCells: Set<Int> = emptySet()
    ): Boolean {
        if (index !in stacks.indices || index in blockedCells) return false
        val top = stacks[index].lastOrNull() ?: return true
        return top.symbol != symbol && pieceSize.tier > top.size.tier
    }

    fun sizeClashTopBoard(stacks: List<List<BoardPiece>>): List<PlayerSymbol?> =
        stacks.map { it.lastOrNull()?.symbol }

    fun hasAnySizeClashMove(
        stacks: List<List<BoardPiece>>,
        inventory: Map<PieceSize, Int>,
        symbol: PlayerSymbol,
        blockedCells: Set<Int> = emptySet()
    ): Boolean {
        return PieceSize.entries.any { size ->
            (inventory[size] ?: 0) > 0 && stacks.indices.any { idx ->
                canPlaceSizeClash(stacks, idx, size, symbol, blockedCells)
            }
        }
    }

    fun computeSizeClashAiMove(
        stacks: List<List<BoardPiece>>,
        aiInventory: Map<PieceSize, Int>,
        humanInventory: Map<PieceSize, Int>,
        aiSymbol: PlayerSymbol,
        difficulty: AiDifficulty,
        blockedCells: Set<Int> = emptySet(),
        random: Random = Random.Default
    ): Pair<Int, PieceSize>? {
        val legalMoves = mutableListOf<Pair<Int, PieceSize>>()
        for (size in PieceSize.entries) {
            if ((aiInventory[size] ?: 0) <= 0) continue
            for (idx in stacks.indices) {
                if (canPlaceSizeClash(stacks, idx, size, aiSymbol, blockedCells)) {
                    legalMoves.add(idx to size)
                }
            }
        }
        if (legalMoves.isEmpty()) return null

        val humanSymbol = if (aiSymbol == PlayerSymbol.O) PlayerSymbol.X else PlayerSymbol.O
        val topBoard = sizeClashTopBoard(stacks)
        val lines = generateWinLines(3, 3)

        // 1. Immediate win (smallest sufficient piece)
        for ((idx, size) in legalMoves.sortedBy { it.second.tier }) {
            val sim = topBoard.toMutableList()
            sim[idx] = aiSymbol
            if (checkWinner(sim, BoardSize.THREE_BY_THREE)?.winner == aiSymbol) {
                if (difficulty != AiDifficulty.EASY || random.nextFloat() < 0.6f) {
                    return idx to size
                }
            }
        }

        if (difficulty == AiDifficulty.EASY) {
            return legalMoves.random(random)
        }

        // 2. Find human immediate threats (either empty winning cell OR human 2-in-a-row line)
        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Pair<Int, PieceSize>>()

        for ((idx, size) in legalMoves) {
            val simStacks = stacks.mapIndexed { i, stack ->
                if (i == idx) stack + BoardPiece(aiSymbol, size) else stack
            }
            val simTop = sizeClashTopBoard(simStacks)
            var score = evaluateHeuristic(simTop, lines, aiSymbol, humanSymbol)

            // Huge bonus if this move eliminates an immediate human win on next move
            val humanCanWinAfter = PieceSize.entries.any { hSize ->
                (humanInventory[hSize] ?: 0) > 0 && simStacks.indices.any { hIdx ->
                    if (!canPlaceSizeClash(simStacks, hIdx, hSize, humanSymbol, blockedCells)) false
                    else {
                        val afterHuman = simTop.toMutableList()
                        afterHuman[hIdx] = humanSymbol
                        checkWinner(afterHuman, BoardSize.THREE_BY_THREE)?.winner == humanSymbol
                    }
                }
            }
            if (humanCanWinAfter) {
                score -= 900
            }

            // Bonus for capturing opponent piece and conserving Large pieces when Small/Medium suffices
            val capturedTop = stacks[idx].lastOrNull()
            if (capturedTop != null && capturedTop.symbol == humanSymbol) {
                score += 45 + capturedTop.size.tier * 15
            }
            score -= size.tier * 8 // slight preference to save Large unless needed
            if (idx == 4) score += 18

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(idx to size)
            } else if (score == bestScore) {
                bestMoves.add(idx to size)
            }
        }
        return bestMoves.random(random)
    }

    // -------------------------------------------------------------------------
    // ULTIMATE 9x9 META-BOARD (Super Tic-Tac-Toe)
    // -------------------------------------------------------------------------

    fun checkMiniBoardWin(cells: List<PlayerSymbol?>, miniBoardIndex: Int): WinResult? {
        val offset = miniBoardIndex * 9
        val subBoard = cells.subList(offset, offset + 9)
        return checkWinner(subBoard, BoardSize.THREE_BY_THREE)
    }

    fun applyUltimateMove(
        state: UltimateBoardState,
        globalIndex: Int,
        symbol: PlayerSymbol
    ): UltimateBoardState {
        if (globalIndex !in 0..80 || state.cells[globalIndex] != null) return state
        val miniIdx = globalIndex / 9
        val localIdx = globalIndex % 9
        if (state.miniWinners[miniIdx] != null || miniIdx in state.miniDraws) return state

        val nextCells = state.cells.toMutableList()
        nextCells[globalIndex] = symbol

        val nextMiniWinners = state.miniWinners.toMutableList()
        val nextMiniDraws = state.miniDraws.toMutableSet()

        val miniWin = checkMiniBoardWin(nextCells, miniIdx)
        if (miniWin != null) {
            nextMiniWinners[miniIdx] = miniWin.winner
        } else {
            val offset = miniIdx * 9
            val full = (0 until 9).all { nextCells[offset + it] != null }
            if (full) {
                nextMiniDraws.add(miniIdx)
            }
        }

        val metaWin = checkWinner(nextMiniWinners, BoardSize.THREE_BY_THREE)
        val nextActive = if (metaWin != null) {
            null
        } else if (nextMiniWinners[localIdx] == null && localIdx !in nextMiniDraws) {
            localIdx
        } else {
            null
        }

        return UltimateBoardState(
            cells = nextCells,
            miniWinners = nextMiniWinners,
            miniDraws = nextMiniDraws,
            activeMiniBoard = nextActive,
            winningMetaCells = metaWin?.winningCells ?: emptyList()
        )
    }

    fun isUltimateDraw(state: UltimateBoardState): Boolean {
        if (state.winningMetaCells.isNotEmpty()) return false
        return (0 until 9).all { idx -> state.miniWinners[idx] != null || idx in state.miniDraws }
    }

    fun legalUltimateMoves(state: UltimateBoardState): List<Int> {
        if (state.winningMetaCells.isNotEmpty()) return emptyList()
        val active = state.activeMiniBoard
        if (active != null && state.miniWinners[active] == null && active !in state.miniDraws) {
            val offset = active * 9
            return (0 until 9).map { offset + it }.filter { state.cells[it] == null }
        }
        val allMoves = mutableListOf<Int>()
        for (b in 0 until 9) {
            if (state.miniWinners[b] == null && b !in state.miniDraws) {
                val offset = b * 9
                for (c in 0 until 9) {
                    val g = offset + c
                    if (state.cells[g] == null) allMoves.add(g)
                }
            }
        }
        return allMoves
    }

    fun computeUltimateAiMove(
        state: UltimateBoardState,
        aiSymbol: PlayerSymbol,
        difficulty: AiDifficulty,
        random: Random = Random.Default
    ): Int {
        val legal = legalUltimateMoves(state)
        if (legal.isEmpty()) return -1
        if (difficulty == AiDifficulty.EASY) {
            // 40% chance to take immediate meta/mini win
            for (g in legal) {
                val sim = applyUltimateMove(state, g, aiSymbol)
                if (sim.winningMetaCells.isNotEmpty()) return g
            }
            return legal.random(random)
        }

        val humanSymbol = if (aiSymbol == PlayerSymbol.O) PlayerSymbol.X else PlayerSymbol.O
        val lines3 = generateWinLines(3, 3)

        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (g in legal) {
            val sim = applyUltimateMove(state, g, aiSymbol)
            if (sim.winningMetaCells.isNotEmpty()) return g // Instant Grand Win!

            val miniIdx = g / 9
            val localIdx = g % 9
            var score = 0

            // Meta-board control
            score += evaluateHeuristic(sim.miniWinners, lines3, aiSymbol, humanSymbol) * 8

            // Mini-board capture bonus
            if (state.miniWinners[miniIdx] == null && sim.miniWinners[miniIdx] == aiSymbol) {
                score += 450
                if (miniIdx == 4) score += 120
                else if (miniIdx in listOf(0, 2, 6, 8)) score += 60
            }

            // Evaluate local mini-board improvement + blocking opponent mini-board threat
            val subBefore = state.cells.subList(miniIdx * 9, miniIdx * 9 + 9)
            val subAfter = sim.cells.subList(miniIdx * 9, miniIdx * 9 + 9)
            score += (evaluateHeuristic(subAfter, lines3, aiSymbol, humanSymbol) -
                evaluateHeuristic(subBefore, lines3, aiSymbol, humanSymbol)) * 2

            // Check if sending opponent to free choice or threatened mini-board
            if (sim.activeMiniBoard == null) {
                score -= 140
            } else if (difficulty == AiDifficulty.MASTER) {
                val targetSub = sim.cells.subList(localIdx * 9, localIdx * 9 + 9)
                val oppCanWinTarget = (0 until 9).any { c ->
                    if (targetSub[c] != null) false
                    else {
                        val t = targetSub.toMutableList()
                        t[c] = humanSymbol
                        checkWinner(t, BoardSize.THREE_BY_THREE)?.winner == humanSymbol
                    }
                }
                if (oppCanWinTarget) score -= 220
            }

            if (localIdx == 4) score += 18

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(g)
            } else if (score == bestScore) {
                bestMoves.add(g)
            }
        }
        return bestMoves.random(random)
    }

    // -------------------------------------------------------------------------
    // REVERSE TRAP (Misère - Completing a line loses!)
    // -------------------------------------------------------------------------

    fun computeReverseAiMove(
        board: List<PlayerSymbol?>,
        boardSize: BoardSize,
        aiSymbol: PlayerSymbol,
        difficulty: AiDifficulty,
        blockedCells: Set<Int> = emptySet(),
        random: Random = Random.Default
    ): Int {
        val available = board.indices.filter { board[it] == null && it !in blockedCells }
        if (available.isEmpty()) return -1

        val humanSymbol = if (aiSymbol == PlayerSymbol.O) PlayerSymbol.X else PlayerSymbol.O
        val mutable = board.toMutableList()

        // Filter out moves that immediately complete a line for AI (since completing a line loses!)
        val safeMoves = available.filter { idx ->
            mutable[idx] = aiSymbol
            val completedSelf = checkWinner(mutable, boardSize)?.winner == aiSymbol
            mutable[idx] = null
            !completedSelf
        }
        if (safeMoves.isEmpty()) {
            // Forced to complete a line — pick any legal move
            return available.random(random)
        }
        if (difficulty == AiDifficulty.EASY) {
            return safeMoves.random(random)
        }

        val lines = generateWinLines(boardSize.grid, boardSize.winLength)
        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (idx in safeMoves) {
            mutable[idx] = aiSymbol
            var score = 0

            // Prefer forcing the human into having zero safe moves next turn!
            val remMoves = available.filter { it != idx }
            if (remMoves.isNotEmpty()) {
                val humanSafeCount = remMoves.count { hIdx ->
                    mutable[hIdx] = humanSymbol
                    val losesForHuman = checkWinner(mutable, boardSize)?.winner == humanSymbol
                    mutable[hIdx] = null
                    !losesForHuman
                }
                if (humanSafeCount == 0) {
                    score += 5000 // Instant trap win!
                } else if (difficulty == AiDifficulty.MASTER) {
                    score -= humanSafeCount * 20
                }
            }

            // Avoid giving AI two-in-a-row traps while encouraging opponent's near-complete lines!
            for (line in lines) {
                var aiCount = 0
                var humanCount = 0
                for (c in line) {
                    val mark = mutable[c]
                    if (mark == aiSymbol) {
                        aiCount++
                    } else if (mark == humanSymbol) {
                        humanCount++
                    }
                }
                if (humanCount > 0 && aiCount == 0) {
                    // Opponent has unblocked symbols in this line -> dangerous for them!
                    score += humanCount * 14
                } else if (aiCount > 0 && humanCount == 0) {
                    // AI has unblocked symbols -> risk of accidentally completing a line later
                    score -= aiCount * aiCount * 11
                } else if (aiCount > 0 && humanCount > 0) {
                    // Mixed line is completely dead and safe!
                    score += 18
                }
            }

            mutable[idx] = null

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(idx)
            } else if (score == bestScore) {
                bestMoves.add(idx)
            }
        }
        return bestMoves.random(random)
    }
}

