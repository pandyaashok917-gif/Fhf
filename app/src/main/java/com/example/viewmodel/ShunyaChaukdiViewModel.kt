package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameSoundPlayer
import com.example.data.PlayerProgressRepository
import com.example.engine.ShunyaChaukdiEngine
import com.example.model.AiDifficulty
import com.example.model.ArcadeBossSpec
import com.example.model.ArcadeEmote
import com.example.model.BoardPiece
import com.example.model.BoardSize
import com.example.model.BoardThemeSpec
import com.example.model.ColorStudioEngine
import com.example.model.CustomColorConfig
import com.example.model.CustomDesignSpec
import com.example.model.DesignStudioEngine
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.MatchHistoryEntry
import com.example.model.MatchOutcome
import com.example.model.MissionSpec
import com.example.model.MoveSnapshot
import com.example.model.PieceSize
import com.example.model.PlayerSymbol
import com.example.model.PowerUpType
import com.example.model.RuleVariant
import com.example.model.SeriesMode
import com.example.model.StakeTier
import com.example.model.StudioPresetCombo
import com.example.model.TacticalPuzzleSpec
import com.example.model.TokenColorPalette
import com.example.model.TokenStyle
import com.example.model.TournamentBracketState
import com.example.model.TournamentTier
import com.example.model.UltimateBoardState
import com.example.model.defaultSizeClashInventory
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ShunyaChaukdiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlayerProgressRepository(application.applicationContext)
    private val soundPlayer = GameSoundPlayer()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null
    private var blitzTimerJob: Job? = null
    private val spinCooldownMillis = 30 * 60 * 1000L
    private val scratchCooldownMillis = 15 * 60 * 1000L
    private val blitzTurnDurationMs = 10_000L

    private var emoteJob: Job? = null

    init {
        viewModelScope.launch {
            repository.statsFlow.collect { stats ->
                val today = currentEpochDay()
                val now = System.currentTimeMillis()
                val fever = when {
                    stats.currentStreak >= 3 -> 2.0f
                    stats.currentStreak == 2 -> 1.5f
                    stats.currentStreak == 1 -> 1.25f
                    else -> 1.0f
                }
                val elapsedScratch = now - stats.lastScratchEpochMillis
                val remainingScratch = (scratchCooldownMillis - elapsedScratch).coerceAtLeast(0L)
                _uiState.update { current ->
                    val affordableStake = adjustStakeIfNeeded(
                        desired = current.selectedStake,
                        balance = stats.coinBalance,
                        stakeCommitted = current.stakeCommitted
                    )
                    current.copy(
                        stats = stats,
                        selectedStake = affordableStake,
                        feverMultiplier = fever,
                        isDailyBonusAvailable = today > stats.lastDailyClaimDay,
                        isSpinAvailable = (now - stats.lastSpinEpochMillis) >= spinCooldownMillis,
                        isScratchAvailable = remainingScratch == 0L,
                        scratchCooldownRemainingMs = remainingScratch
                    )
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val lastScratch = _uiState.value.stats.lastScratchEpochMillis
                if (lastScratch > 0L) {
                    val remaining = (scratchCooldownMillis - (System.currentTimeMillis() - lastScratch)).coerceAtLeast(0L)
                    if (remaining != _uiState.value.scratchCooldownRemainingMs || (remaining == 0L && !_uiState.value.isScratchAvailable)) {
                        _uiState.update {
                            it.copy(
                                isScratchAvailable = remaining == 0L,
                                scratchCooldownRemainingMs = remaining
                            )
                        }
                    }
                }
            }
        }
        _uiState.update { it.copy(mysteryCells = generateMysteryCells(it.boardSize.grid * it.boardSize.grid)) }
    }

    fun selectPieceSize(size: PieceSize) {
        val state = _uiState.value
        val activeInv = if (state.currentTurn == PlayerSymbol.X) state.xPieceInventory else state.oPieceInventory
        if ((activeInv[size] ?: 0) <= 0) return
        _uiState.update { it.copy(selectedPieceSize = size) }
    }

    fun onCellTapped(index: Int) {
        val state = _uiState.value
        if (state.isMatchFinished || state.isAiThinking) return
        if (state.gameMode == GameMode.VS_AI && state.currentTurn == PlayerSymbol.O) return

        if (state.ruleVariant == RuleVariant.ULTIMATE_9X9) {
            onUltimateCellTapped(index)
            return
        }

        if (index !in state.board.indices) return

        // Power-Up targeting only applies on standard/infinity/gravity/size-clash boards
        when (state.activePowerUp) {
            PowerUpType.BOMB -> {
                val oppSymbol = if (state.currentTurn == PlayerSymbol.X) PlayerSymbol.O else PlayerSymbol.X
                if (state.board[index] != oppSymbol) return
                executeBombPowerUp(index)
                return
            }
            PowerUpType.SHIELD -> {
                if (state.board[index] != null || index in state.blockedCells) return
                executeShieldPowerUp(index)
                return
            }
            else -> Unit
        }

        if (state.ruleVariant == RuleVariant.SIZE_CLASH) {
            val activeInv = if (state.currentTurn == PlayerSymbol.X) state.xPieceInventory else state.oPieceInventory
            val pieceSize = state.selectedPieceSize.let { wanted ->
                if ((activeInv[wanted] ?: 0) > 0) wanted
                else PieceSize.entries.firstOrNull { (activeInv[it] ?: 0) > 0 } ?: return
            }
            if (!ShunyaChaukdiEngine.canPlaceSizeClash(
                    stacks = state.sizeClashStacks,
                    index = index,
                    pieceSize = pieceSize,
                    symbol = state.currentTurn,
                    blockedCells = state.blockedCells.keys
                )
            ) return
            applySizeClashMove(index = index, pieceSize = pieceSize, isAiMove = false)
            return
        }

        val targetIndex = if (state.ruleVariant == RuleVariant.GRAVITY) {
            ShunyaChaukdiEngine.findGravityLandingCell(
                board = state.board,
                boardSize = state.boardSize,
                tappedIndex = index,
                blockedCells = state.blockedCells.keys
            ) ?: return
        } else {
            if (state.board[index] != null || index in state.blockedCells) return
            index
        }

        applyMove(index = targetIndex, isAiMove = false)
    }

    private fun onUltimateCellTapped(globalIndex: Int) {
        val state = _uiState.value
        val ult = state.ultimateState
        if (globalIndex !in 0..80) return
        val miniIdx = globalIndex / 9
        if (ult.activeMiniBoard != null && ult.activeMiniBoard != miniIdx) return
        if (ult.miniWinners[miniIdx] != null || miniIdx in ult.miniDraws) return
        if (ult.cells[globalIndex] != null) return

        applyUltimateMoveInternal(globalIndex = globalIndex, isAiMove = false)
    }

    private fun applyUltimateMoveInternal(globalIndex: Int, isAiMove: Boolean) {
        val state = _uiState.value
        val playingSymbol = state.currentTurn
        val stakeToCommit = commitStakeIfNeeded(isAiMove)

        val snapshot = MoveSnapshot(
            board = state.board,
            currentTurn = state.currentTurn,
            xQueue = state.xMoveQueue,
            oQueue = state.oMoveQueue,
            blockedCells = state.blockedCells,
            ultimateState = state.ultimateState
        )

        val nextUlt = ShunyaChaukdiEngine.applyUltimateMove(state.ultimateState, globalIndex, playingSymbol)
        if (state.stats.soundEnabled) {
            val miniWonNow = nextUlt.miniWinners.count { it != null } > state.ultimateState.miniWinners.count { it != null }
            if (miniWonNow) soundPlayer.playCaptureSmash()
            else if (playingSymbol == PlayerSymbol.X) soundPlayer.playMoveX()
            else soundPlayer.playMoveO()
        }

        if (nextUlt.winningMetaCells.isNotEmpty()) {
            blitzTimerJob?.cancel()
            val winner = nextUlt.miniWinners[nextUlt.winningMetaCells.first()] ?: playingSymbol
            _uiState.update { it.copy(ultimateState = nextUlt) }
            handleMatchFinished(
                updatedBoard = state.board,
                xQueue = state.xMoveQueue,
                oQueue = state.oMoveQueue,
                outcome = if (winner == PlayerSymbol.X) MatchOutcome.WIN_X else MatchOutcome.WIN_O,
                winningCells = nextUlt.winningMetaCells,
                stakeCommittedNow = state.stakeCommitted || stakeToCommit > 0
            )
            return
        }

        if (ShunyaChaukdiEngine.isUltimateDraw(nextUlt)) {
            blitzTimerJob?.cancel()
            _uiState.update { it.copy(ultimateState = nextUlt) }
            handleMatchFinished(
                updatedBoard = state.board,
                xQueue = state.xMoveQueue,
                oQueue = state.oMoveQueue,
                outcome = MatchOutcome.DRAW,
                winningCells = emptyList(),
                stakeCommittedNow = state.stakeCommitted || stakeToCommit > 0
            )
            return
        }

        val nextTurn = if (playingSymbol == PlayerSymbol.X) PlayerSymbol.O else PlayerSymbol.X
        val nextIsAi = state.gameMode == GameMode.VS_AI && nextTurn == PlayerSymbol.O

        _uiState.update {
            it.copy(
                ultimateState = nextUlt,
                moveHistory = if (isAiMove) it.moveHistory else it.moveHistory + snapshot,
                hintedCellIndex = null,
                currentTurn = nextTurn,
                stakeCommitted = it.stakeCommitted || stakeToCommit > 0,
                isAiThinking = nextIsAi,
                blitzRemainingMs = blitzTurnDurationMs
            )
        }

        if (nextIsAi) {
            triggerAiMove()
        } else if (state.isBlitzEnabled) {
            startBlitzCountdown()
        }
    }

    private fun applySizeClashMove(index: Int, pieceSize: PieceSize, isAiMove: Boolean) {
        val state = _uiState.value
        val playingSymbol = state.currentTurn
        val stakeToCommit = commitStakeIfNeeded(isAiMove)

        val wasCapture = state.sizeClashStacks[index].isNotEmpty()
        val snapshot = MoveSnapshot(
            board = state.board,
            currentTurn = state.currentTurn,
            xQueue = state.xMoveQueue,
            oQueue = state.oMoveQueue,
            blockedCells = state.blockedCells,
            sizeClashStacks = state.sizeClashStacks,
            xPieceInventory = state.xPieceInventory,
            oPieceInventory = state.oPieceInventory
        )

        val nextStacks = state.sizeClashStacks.mapIndexed { i, stack ->
            if (i == index) stack + BoardPiece(playingSymbol, pieceSize) else stack
        }
        val updatedBoard = ShunyaChaukdiEngine.sizeClashTopBoard(nextStacks)

        val nextXInv = if (playingSymbol == PlayerSymbol.X) {
            state.xPieceInventory.toMutableMap().apply {
                this[pieceSize] = ((this[pieceSize] ?: 0) - 1).coerceAtLeast(0)
            }
        } else {
            state.xPieceInventory
        }
        val nextOInv = if (playingSymbol == PlayerSymbol.O) {
            state.oPieceInventory.toMutableMap().apply {
                this[pieceSize] = ((this[pieceSize] ?: 0) - 1).coerceAtLeast(0)
            }
        } else {
            state.oPieceInventory
        }

        if (state.stats.soundEnabled) {
            if (wasCapture) soundPlayer.playCaptureSmash()
            else if (playingSymbol == PlayerSymbol.X) soundPlayer.playMoveX()
            else soundPlayer.playMoveO()
        }

        val captureToast = if (wasCapture && !isAiMove) "Gobble Smash! Crushed smaller piece!" else null
        val nextBlocked = state.blockedCells.mapNotNull { (cell, turns) ->
            val rem = turns - 1
            if (rem > 0) cell to rem else null
        }.toMap()

        val consumeDoubleTurn = !isAiMove && state.doubleMoveActive
        val nextTurn = if (consumeDoubleTurn) {
            playingSymbol
        } else {
            if (playingSymbol == PlayerSymbol.X) PlayerSymbol.O else PlayerSymbol.X
        }

        val winResult = ShunyaChaukdiEngine.checkWinner(updatedBoard, BoardSize.THREE_BY_THREE)
        if (winResult != null) {
            blitzTimerJob?.cancel()
            _uiState.update {
                it.copy(
                    sizeClashStacks = nextStacks,
                    xPieceInventory = nextXInv,
                    oPieceInventory = nextOInv
                )
            }
            handleMatchFinished(
                updatedBoard = updatedBoard,
                xQueue = state.xMoveQueue,
                oQueue = state.oMoveQueue,
                outcome = if (winResult.winner == PlayerSymbol.X) MatchOutcome.WIN_X else MatchOutcome.WIN_O,
                winningCells = winResult.winningCells,
                stakeCommittedNow = state.stakeCommitted || stakeToCommit > 0
            )
            return
        }

        val nextPlayerInv = if (nextTurn == PlayerSymbol.X) nextXInv else nextOInv
        val nextHasMoves = ShunyaChaukdiEngine.hasAnySizeClashMove(nextStacks, nextPlayerInv, nextTurn, nextBlocked.keys)
        if (!nextHasMoves) {
            blitzTimerJob?.cancel()
            _uiState.update {
                it.copy(
                    sizeClashStacks = nextStacks,
                    xPieceInventory = nextXInv,
                    oPieceInventory = nextOInv
                )
            }
            handleMatchFinished(
                updatedBoard = updatedBoard,
                xQueue = state.xMoveQueue,
                oQueue = state.oMoveQueue,
                outcome = MatchOutcome.DRAW,
                winningCells = emptyList(),
                stakeCommittedNow = state.stakeCommitted || stakeToCommit > 0
            )
            return
        }

        val nextSelectedSize = if ((nextPlayerInv[state.selectedPieceSize] ?: 0) > 0) {
            state.selectedPieceSize
        } else {
            PieceSize.entries.firstOrNull { (nextPlayerInv[it] ?: 0) > 0 } ?: PieceSize.MEDIUM
        }

        val nextIsAi = state.gameMode == GameMode.VS_AI && nextTurn == PlayerSymbol.O
        _uiState.update {
            it.copy(
                board = updatedBoard,
                sizeClashStacks = nextStacks,
                xPieceInventory = nextXInv,
                oPieceInventory = nextOInv,
                selectedPieceSize = nextSelectedSize,
                blockedCells = nextBlocked,
                activePowerUp = null,
                doubleMoveActive = false,
                moveHistory = if (isAiMove) it.moveHistory else it.moveHistory + snapshot,
                hintedCellIndex = null,
                currentTurn = nextTurn,
                stakeCommitted = it.stakeCommitted || stakeToCommit > 0,
                isAiThinking = nextIsAi,
                blitzRemainingMs = blitzTurnDurationMs,
                celebrationMessage = captureToast ?: it.celebrationMessage,
                celebrationTick = if (captureToast != null) it.celebrationTick + 1 else it.celebrationTick
            )
        }

        if (nextIsAi) {
            triggerAiMove()
        } else if (state.isBlitzEnabled) {
            startBlitzCountdown()
        }
    }

    private fun commitStakeIfNeeded(isAiMove: Boolean): Int {
        val state = _uiState.value
        val stakeToCommit = if (!isAiMove && !state.stakeCommitted && state.gameMode == GameMode.VS_AI &&
            state.activeBossId == null && !state.isTournamentMatchActive && state.selectedStake.amount > 0
        ) {
            if (state.stats.coinBalance >= state.selectedStake.amount) state.selectedStake.amount else 0
        } else {
            0
        }
        if (stakeToCommit > 0) {
            viewModelScope.launch { repository.deductCoins(stakeToCommit) }
        }
        return stakeToCommit
    }

    private fun executeBombPowerUp(targetIndex: Int) {
        val state = _uiState.value
        if (state.stats.bombCharges <= 0) return

        viewModelScope.launch {
            val ok = repository.consumePowerUp(PowerUpType.BOMB)
            if (!ok) return@launch
            if (state.stats.soundEnabled) soundPlayer.playBombBlast()

            if (state.ruleVariant == RuleVariant.SIZE_CLASH) {
                val updatedStacks = state.sizeClashStacks.mapIndexed { idx, stack ->
                    if (idx == targetIndex && stack.isNotEmpty()) stack.dropLast(1) else stack
                }
                val updatedBoard = ShunyaChaukdiEngine.sizeClashTopBoard(updatedStacks)
                _uiState.update {
                    it.copy(
                        board = updatedBoard,
                        sizeClashStacks = updatedStacks,
                        activePowerUp = null,
                        hintedCellIndex = null,
                        celebrationMessage = "Blast! Top piece removed!",
                        celebrationTick = it.celebrationTick + 1
                    )
                }
                return@launch
            }

            val updatedBoard = state.board.toMutableList()
            updatedBoard[targetIndex] = null
            _uiState.update {
                it.copy(
                    board = updatedBoard,
                    xMoveQueue = it.xMoveQueue.filterNot { cell -> cell == targetIndex },
                    oMoveQueue = it.oMoveQueue.filterNot { cell -> cell == targetIndex },
                    activePowerUp = null,
                    hintedCellIndex = null,
                    celebrationMessage = "Blast! Opponent mark cleared!",
                    celebrationTick = it.celebrationTick + 1
                )
            }
        }
    }

    private fun executeShieldPowerUp(targetIndex: Int) {
        val state = _uiState.value
        if (state.stats.shieldCharges <= 0) return

        viewModelScope.launch {
            val ok = repository.consumePowerUp(PowerUpType.SHIELD)
            if (!ok) return@launch
            if (state.stats.soundEnabled) soundPlayer.playShieldLock()

            val updatedBlocked = state.blockedCells.toMutableMap()
            updatedBlocked[targetIndex] = 4
            _uiState.update {
                it.copy(
                    blockedCells = updatedBlocked,
                    mysteryCells = it.mysteryCells - targetIndex,
                    activePowerUp = null,
                    hintedCellIndex = null,
                    celebrationMessage = "Shield Lock! Cell sealed for 2 rounds!",
                    celebrationTick = it.celebrationTick + 1
                )
            }
        }
    }

    fun onPowerUpSelected(type: PowerUpType) {
        val state = _uiState.value
        if (state.isMatchFinished || state.isAiThinking) return
        if (state.ruleVariant == RuleVariant.ULTIMATE_9X9) return
        if (state.gameMode == GameMode.VS_AI && state.currentTurn == PlayerSymbol.O) return
        if (state.stats.chargeCount(type) <= 0) return

        if (state.activePowerUp == type) {
            _uiState.update { it.copy(activePowerUp = null) }
            return
        }

        if (type == PowerUpType.DOUBLE_TURN) {
            if (state.doubleMoveActive) return
            viewModelScope.launch {
                val ok = repository.consumePowerUp(PowerUpType.DOUBLE_TURN)
                if (ok) {
                    if (state.stats.soundEnabled) soundPlayer.playDoubleBoost()
                    _uiState.update {
                        it.copy(
                            activePowerUp = null,
                            doubleMoveActive = true,
                            celebrationMessage = "2× Move Ready! Play twice!",
                            celebrationTick = it.celebrationTick + 1
                        )
                    }
                }
            }
        } else {
            _uiState.update { it.copy(activePowerUp = type) }
        }
    }

    fun onBuyPowerUpBundle(type: PowerUpType) {
        viewModelScope.launch {
            val bought = repository.buyPowerUpBundle(type)
            if (bought) {
                if (_uiState.value.stats.soundEnabled) soundPlayer.playCoinReward()
                _uiState.update {
                    it.copy(
                        celebrationMessage = "+${type.bundleCount} ${type.shortLabel} Unlocked!",
                        celebrationTick = it.celebrationTick + 1
                    )
                }
            }
        }
    }

    private fun applyMove(index: Int, isAiMove: Boolean) {
        val state = _uiState.value
        if (state.isMatchFinished) return
        if (index !in state.board.indices || state.board[index] != null || index in state.blockedCells) return

        val playingSymbol = state.currentTurn
        val stakeToCommit = commitStakeIfNeeded(isAiMove)

        var mysteryToast: String? = null
        val claimedMystery = index in state.mysteryCells
        val remainingMystery = if (claimedMystery) state.mysteryCells - index else state.mysteryCells
        if (claimedMystery && !isAiMove) {
            val roll = Random.nextInt(100)
            if (roll < 70) {
                val bonus = listOf(30, 50, 75).random()
                mysteryToast = "Mystery Tile! +$bonus Coins!"
                viewModelScope.launch { repository.addCoins(bonus) }
            } else {
                mysteryToast = "Mystery Tile! +1 Free Power-Up!"
                viewModelScope.launch { repository.grantRandomPowerUp() }
            }
            if (state.stats.soundEnabled) soundPlayer.playMysteryBonus()
        } else if (state.stats.soundEnabled) {
            if (playingSymbol == PlayerSymbol.X) soundPlayer.playMoveX() else soundPlayer.playMoveO()
        }

        val snapshot = MoveSnapshot(
            board = state.board,
            currentTurn = state.currentTurn,
            xQueue = state.xMoveQueue,
            oQueue = state.oMoveQueue,
            blockedCells = state.blockedCells
        )

        val updatedBoard = state.board.toMutableList()
        var updatedXQueue = state.xMoveQueue
        var updatedOQueue = state.oMoveQueue

        if (state.ruleVariant == RuleVariant.INFINITY) {
            val maxPieces = state.maxPiecesPerPlayer
            if (playingSymbol == PlayerSymbol.X) {
                if (updatedXQueue.size >= maxPieces) {
                    val vanished = updatedXQueue.first()
                    updatedBoard[vanished] = null
                    updatedXQueue = updatedXQueue.drop(1)
                }
                updatedXQueue = updatedXQueue + index
            } else {
                if (updatedOQueue.size >= maxPieces) {
                    val vanished = updatedOQueue.first()
                    updatedBoard[vanished] = null
                    updatedOQueue = updatedOQueue.drop(1)
                }
                updatedOQueue = updatedOQueue + index
            }
        }

        updatedBoard[index] = playingSymbol

        val nextBlocked = state.blockedCells.mapNotNull { (cell, turns) ->
            val rem = turns - 1
            if (rem > 0) cell to rem else null
        }.toMap()

        val consumeDoubleTurn = !isAiMove && state.doubleMoveActive
        val nextTurn = if (consumeDoubleTurn) {
            playingSymbol
        } else {
            if (playingSymbol == PlayerSymbol.X) PlayerSymbol.O else PlayerSymbol.X
        }

        val winResult = ShunyaChaukdiEngine.checkWinner(updatedBoard, state.boardSize)
        if (winResult != null) {
            blitzTimerJob?.cancel()
            val outcome = if (state.ruleVariant == RuleVariant.REVERSE) {
                // Reverse (Misère): completing a line loses for the finisher!
                if (winResult.winner == PlayerSymbol.X) MatchOutcome.WIN_O else MatchOutcome.WIN_X
            } else {
                if (winResult.winner == PlayerSymbol.X) MatchOutcome.WIN_X else MatchOutcome.WIN_O
            }
            handleMatchFinished(
                updatedBoard = updatedBoard,
                xQueue = updatedXQueue,
                oQueue = updatedOQueue,
                outcome = outcome,
                winningCells = winResult.winningCells,
                stakeCommittedNow = state.stakeCommitted || stakeToCommit > 0
            )
            return
        }

        if (state.ruleVariant != RuleVariant.INFINITY && ShunyaChaukdiEngine.isBoardFull(updatedBoard, nextBlocked.keys)) {
            blitzTimerJob?.cancel()
            handleMatchFinished(
                updatedBoard = updatedBoard,
                xQueue = updatedXQueue,
                oQueue = updatedOQueue,
                outcome = MatchOutcome.DRAW,
                winningCells = emptyList(),
                stakeCommittedNow = state.stakeCommitted || stakeToCommit > 0
            )
            return
        }

        val nextIsAi = state.gameMode == GameMode.VS_AI && nextTurn == PlayerSymbol.O
        _uiState.update {
            it.copy(
                board = updatedBoard,
                blockedCells = nextBlocked,
                mysteryCells = remainingMystery,
                activePowerUp = null,
                doubleMoveActive = false,
                xMoveQueue = updatedXQueue,
                oMoveQueue = updatedOQueue,
                moveHistory = if (isAiMove) it.moveHistory else it.moveHistory + snapshot,
                hintedCellIndex = null,
                currentTurn = nextTurn,
                stakeCommitted = it.stakeCommitted || stakeToCommit > 0,
                isAiThinking = nextIsAi,
                blitzRemainingMs = blitzTurnDurationMs,
                celebrationMessage = mysteryToast ?: it.celebrationMessage,
                celebrationTick = if (mysteryToast != null) it.celebrationTick + 1 else it.celebrationTick
            )
        }

        if (nextIsAi) {
            triggerAiMove()
        } else if (state.isBlitzEnabled) {
            startBlitzCountdown()
        }
    }

    private fun triggerAiMove() {
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        aiJob = viewModelScope.launch {
            delay(320L)
            val state = _uiState.value
            if (state.isMatchFinished || state.gameMode != GameMode.VS_AI || state.currentTurn != PlayerSymbol.O) {
                return@launch
            }

            when (state.ruleVariant) {
                RuleVariant.SIZE_CLASH -> {
                    val move = ShunyaChaukdiEngine.computeSizeClashAiMove(
                        stacks = state.sizeClashStacks,
                        aiInventory = state.oPieceInventory,
                        humanInventory = state.xPieceInventory,
                        aiSymbol = PlayerSymbol.O,
                        difficulty = state.aiDifficulty,
                        blockedCells = state.blockedCells.keys
                    )
                    if (move == null) {
                        _uiState.update { it.copy(isAiThinking = false) }
                        return@launch
                    }
                    applySizeClashMove(index = move.first, pieceSize = move.second, isAiMove = true)
                }

                RuleVariant.ULTIMATE_9X9 -> {
                    val move = ShunyaChaukdiEngine.computeUltimateAiMove(
                        state = state.ultimateState,
                        aiSymbol = PlayerSymbol.O,
                        difficulty = state.aiDifficulty
                    )
                    if (move !in 0..80) {
                        _uiState.update { it.copy(isAiThinking = false) }
                        return@launch
                    }
                    applyUltimateMoveInternal(globalIndex = move, isAiMove = true)
                }

                RuleVariant.INFINITY -> {
                    val aiIndex = ShunyaChaukdiEngine.computeInfinityAiMove(
                        board = state.board,
                        boardSize = state.boardSize,
                        aiSymbol = PlayerSymbol.O,
                        aiQueue = state.oMoveQueue,
                        humanQueue = state.xMoveQueue,
                        maxPieces = state.maxPiecesPerPlayer,
                        difficulty = state.aiDifficulty,
                        blockedCells = state.blockedCells.keys
                    )
                    if (aiIndex !in state.board.indices || state.board[aiIndex] != null) {
                        _uiState.update { it.copy(isAiThinking = false) }
                        return@launch
                    }
                    applyMove(index = aiIndex, isAiMove = true)
                }

                RuleVariant.GRAVITY -> {
                    val aiIndex = ShunyaChaukdiEngine.computeGravityAiMove(
                        board = state.board,
                        boardSize = state.boardSize,
                        aiSymbol = PlayerSymbol.O,
                        difficulty = state.aiDifficulty,
                        blockedCells = state.blockedCells.keys
                    )
                    if (aiIndex !in state.board.indices || state.board[aiIndex] != null) {
                        _uiState.update { it.copy(isAiThinking = false) }
                        return@launch
                    }
                    applyMove(index = aiIndex, isAiMove = true)
                }

                RuleVariant.STANDARD -> {
                    val aiIndex = ShunyaChaukdiEngine.computeAiMove(
                        board = state.board,
                        boardSize = state.boardSize,
                        aiSymbol = PlayerSymbol.O,
                        difficulty = state.aiDifficulty,
                        blockedCells = state.blockedCells.keys
                    )
                    if (aiIndex !in state.board.indices || state.board[aiIndex] != null) {
                        _uiState.update { it.copy(isAiThinking = false) }
                        return@launch
                    }
                    applyMove(index = aiIndex, isAiMove = true)
                }

                RuleVariant.REVERSE -> {
                    val aiIndex = ShunyaChaukdiEngine.computeReverseAiMove(
                        board = state.board,
                        boardSize = state.boardSize,
                        aiSymbol = PlayerSymbol.O,
                        difficulty = state.aiDifficulty,
                        blockedCells = state.blockedCells.keys
                    )
                    if (aiIndex !in state.board.indices || state.board[aiIndex] != null) {
                        _uiState.update { it.copy(isAiThinking = false) }
                        return@launch
                    }
                    applyMove(index = aiIndex, isAiMove = true)
                }
            }
        }
    }

    private fun startBlitzCountdown() {
        blitzTimerJob?.cancel()
        if (!_uiState.value.isBlitzEnabled || _uiState.value.isMatchFinished) return
        blitzTimerJob = viewModelScope.launch {
            var remaining = blitzTurnDurationMs
            while (remaining > 0L) {
                delay(100L)
                val current = _uiState.value
                if (!current.isBlitzEnabled || current.isMatchFinished || current.isAiThinking) {
                    return@launch
                }
                remaining = (remaining - 100L).coerceAtLeast(0L)
                _uiState.update { it.copy(blitzRemainingMs = remaining) }
            }
            val current = _uiState.value
            if (!current.isMatchFinished && !current.isAiThinking) {
                when (current.ruleVariant) {
                    RuleVariant.ULTIMATE_9X9 -> {
                        val legal = ShunyaChaukdiEngine.legalUltimateMoves(current.ultimateState)
                        if (legal.isNotEmpty()) {
                            applyUltimateMoveInternal(legal.random(), isAiMove = false)
                        }
                    }
                    RuleVariant.SIZE_CLASH -> {
                        val inv = if (current.currentTurn == PlayerSymbol.X) current.xPieceInventory else current.oPieceInventory
                        val chosenSize = PieceSize.entries.firstOrNull { (inv[it] ?: 0) > 0 }
                        if (chosenSize != null) {
                            val legal = current.sizeClashStacks.indices.filter {
                                ShunyaChaukdiEngine.canPlaceSizeClash(current.sizeClashStacks, it, chosenSize, current.currentTurn, current.blockedCells.keys)
                            }
                            if (legal.isNotEmpty()) {
                                applySizeClashMove(legal.random(), chosenSize, isAiMove = false)
                            }
                        }
                    }
                    RuleVariant.GRAVITY -> {
                        val available = (0 until current.boardSize.grid).mapNotNull { col ->
                            ShunyaChaukdiEngine.findGravityLandingCell(current.board, current.boardSize, col, current.blockedCells.keys)
                        }
                        if (available.isNotEmpty()) applyMove(available.random(), isAiMove = false)
                    }
                    else -> {
                        val available = current.board.indices.filter { current.board[it] == null && it !in current.blockedCells }
                        if (available.isNotEmpty()) applyMove(available.random(), isAiMove = false)
                    }
                }
            }
        }
    }

    fun requestHint() {
        val state = _uiState.value
        if (state.isMatchFinished || state.isAiThinking) return
        when (state.ruleVariant) {
            RuleVariant.SIZE_CLASH -> {
                val activeInv = if (state.currentTurn == PlayerSymbol.X) state.xPieceInventory else state.oPieceInventory
                val oppInv = if (state.currentTurn == PlayerSymbol.X) state.oPieceInventory else state.xPieceInventory
                val hint = ShunyaChaukdiEngine.computeSizeClashAiMove(
                    stacks = state.sizeClashStacks,
                    aiInventory = activeInv,
                    humanInventory = oppInv,
                    aiSymbol = state.currentTurn,
                    difficulty = AiDifficulty.MASTER,
                    blockedCells = state.blockedCells.keys
                )
                if (hint != null) {
                    if (state.stats.soundEnabled) soundPlayer.playHint()
                    _uiState.update { it.copy(hintedCellIndex = hint.first, selectedPieceSize = hint.second) }
                }
            }

            RuleVariant.ULTIMATE_9X9 -> {
                val hint = ShunyaChaukdiEngine.computeUltimateAiMove(
                    state = state.ultimateState,
                    aiSymbol = state.currentTurn,
                    difficulty = AiDifficulty.MASTER
                )
                if (hint in 0..80) {
                    if (state.stats.soundEnabled) soundPlayer.playHint()
                    _uiState.update { it.copy(hintedCellIndex = hint) }
                }
            }

            else -> {
                val hintIdx = when (state.ruleVariant) {
                    RuleVariant.INFINITY -> {
                        val activeQueue = if (state.currentTurn == PlayerSymbol.X) state.xMoveQueue else state.oMoveQueue
                        val oppQueue = if (state.currentTurn == PlayerSymbol.X) state.oMoveQueue else state.xMoveQueue
                        ShunyaChaukdiEngine.computeInfinityAiMove(
                            board = state.board,
                            boardSize = state.boardSize,
                            aiSymbol = state.currentTurn,
                            aiQueue = activeQueue,
                            humanQueue = oppQueue,
                            maxPieces = state.maxPiecesPerPlayer,
                            difficulty = AiDifficulty.MASTER,
                            blockedCells = state.blockedCells.keys
                        )
                    }
                    RuleVariant.GRAVITY -> ShunyaChaukdiEngine.computeGravityAiMove(
                        board = state.board,
                        boardSize = state.boardSize,
                        aiSymbol = state.currentTurn,
                        difficulty = AiDifficulty.MASTER,
                        blockedCells = state.blockedCells.keys
                    )
                    RuleVariant.REVERSE -> ShunyaChaukdiEngine.computeReverseAiMove(
                        board = state.board,
                        boardSize = state.boardSize,
                        aiSymbol = state.currentTurn,
                        difficulty = AiDifficulty.MASTER,
                        blockedCells = state.blockedCells.keys
                    )
                    else -> ShunyaChaukdiEngine.computeAiMove(
                        board = state.board,
                        boardSize = state.boardSize,
                        aiSymbol = state.currentTurn,
                        difficulty = AiDifficulty.MASTER,
                        blockedCells = state.blockedCells.keys
                    )
                }
                if (hintIdx in state.board.indices) {
                    if (state.stats.soundEnabled) soundPlayer.playHint()
                    _uiState.update { it.copy(hintedCellIndex = hintIdx) }
                }
            }
        }
    }

    fun undoLastMove() {
        val state = _uiState.value
        if (!state.canUndo) return
        val lastSnapshot = state.moveHistory.last()
        if (state.stats.soundEnabled) soundPlayer.playUndo()
        _uiState.update {
            it.copy(
                board = lastSnapshot.board,
                blockedCells = lastSnapshot.blockedCells,
                currentTurn = lastSnapshot.currentTurn,
                xMoveQueue = lastSnapshot.xQueue,
                oMoveQueue = lastSnapshot.oQueue,
                sizeClashStacks = lastSnapshot.sizeClashStacks,
                xPieceInventory = lastSnapshot.xPieceInventory,
                oPieceInventory = lastSnapshot.oPieceInventory,
                ultimateState = lastSnapshot.ultimateState,
                moveHistory = it.moveHistory.dropLast(1),
                activePowerUp = null,
                hintedCellIndex = null
            )
        }
    }

    private fun handleMatchFinished(
        updatedBoard: List<PlayerSymbol?>,
        xQueue: List<Int>,
        oQueue: List<Int>,
        outcome: MatchOutcome,
        winningCells: List<Int>,
        stakeCommittedNow: Boolean
    ) {
        val state = _uiState.value
        val boss = state.activeBoss
        val bracket = if (state.isTournamentMatchActive) state.tournamentBracket else null
        val stake = if (stakeCommittedNow && boss == null && bracket == null) state.selectedStake else StakeTier.FREE

        val nextCupX = state.cupXWins + if (outcome == MatchOutcome.WIN_X) 1 else 0
        val nextCupO = state.cupOWins + if (outcome == MatchOutcome.WIN_O) 1 else 0
        val newCupChampion: PlayerSymbol? = if (state.seriesMode == SeriesMode.BEST_OF_3 && boss == null && bracket == null) {
            when {
                nextCupX >= state.seriesMode.targetWins -> PlayerSymbol.X
                nextCupO >= state.seriesMode.targetWins -> PlayerSymbol.O
                else -> null
            }
        } else {
            null
        }

        var coinsCredited = 0
        var netDeltaForHistory = 0
        var celebration: String? = null
        var nextBossQuote: String? = state.bossBannerQuote
        var nextBracketState = state.tournamentBracket

        val boardBonus = when (state.boardSize) {
            BoardSize.THREE_BY_THREE -> 0
            BoardSize.FOUR_BY_FOUR -> 30
            BoardSize.FIVE_BY_FIVE -> 75
        }
        val variantBonus = when (state.ruleVariant) {
            RuleVariant.STANDARD -> 0
            RuleVariant.REVERSE -> 35
            RuleVariant.INFINITY -> 25
            RuleVariant.GRAVITY -> 25
            RuleVariant.SIZE_CLASH -> 45
            RuleVariant.ULTIMATE_9X9 -> 150
        }
        val blitzBonus = if (state.isBlitzEnabled) 35 else 0
        val cupChampionBonus = if (newCupChampion == PlayerSymbol.X && state.gameMode == GameMode.VS_AI) 120 else 0

        if (bracket != null && state.gameMode == GameMode.VS_AI) {
            when (outcome) {
                MatchOutcome.WIN_X -> {
                    val rival = bracket.currentRival
                    if (bracket.roundIndex >= 2) {
                        val jackpot = bracket.tier.rewardCoins
                        coinsCredited = jackpot
                        netDeltaForHistory = jackpot
                        nextBracketState = bracket.copy(isChampion = true)
                        celebration = "CUP CHAMPION! +$jackpot Coins!"
                        viewModelScope.launch {
                            repository.recordTournamentWin(jackpot, xpReward = 140)
                        }
                    } else {
                        val stageCoins = 60 + (bracket.roundIndex * 40)
                        coinsCredited = stageCoins
                        netDeltaForHistory = stageCoins
                        nextBracketState = bracket.copy(roundIndex = bracket.roundIndex + 1)
                        celebration = "${rival.title} Won! +$stageCoins • Next: ${nextBracketState.roundLabel}!"
                    }
                }
                MatchOutcome.WIN_O -> {
                    coinsCredited = 0
                    netDeltaForHistory = -bracket.tier.entryFee
                    nextBracketState = bracket.copy(isEliminated = true)
                    celebration = "Eliminated in ${bracket.roundLabel}!"
                }
                MatchOutcome.DRAW -> {
                    coinsCredited = 25
                    netDeltaForHistory = 25
                    celebration = "Tie Match! Replay ${bracket.roundLabel} (+25)"
                }
                MatchOutcome.IN_PROGRESS -> Unit
            }
        } else if (boss != null && state.gameMode == GameMode.VS_AI) {
            when (outcome) {
                MatchOutcome.WIN_X -> {
                    val alreadyDefeated = boss.id in state.stats.defeatedBossIds
                    val bossJackpot = if (alreadyDefeated) boss.rewardCoins / 3 else boss.rewardCoins
                    coinsCredited = bossJackpot
                    netDeltaForHistory = bossJackpot
                    nextBossQuote = boss.loseQuote
                    celebration = if (alreadyDefeated) {
                        "Rematch Won! +$bossJackpot Coins"
                    } else {
                        "Boss Defeated! +$bossJackpot Coins!"
                    }
                    viewModelScope.launch {
                        repository.markBossDefeated(boss.id, boss.rewardCoins, xpReward = 90)
                    }
                }
                MatchOutcome.WIN_O -> {
                    nextBossQuote = boss.winTaunt
                    coinsCredited = 0
                    netDeltaForHistory = 0
                }
                MatchOutcome.DRAW -> {
                    coinsCredited = 40
                    netDeltaForHistory = 40
                    celebration = "Close Fight! +40 Coins"
                }
                MatchOutcome.IN_PROGRESS -> Unit
            }
        } else {
            when (state.gameMode) {
                GameMode.VS_AI -> {
                    when (outcome) {
                        MatchOutcome.WIN_X -> {
                            val basePayout = if (stake == StakeTier.FREE) StakeTier.FREE.winPayout else stake.winPayout
                            val diffBonus = state.aiDifficulty.bonusCoins
                            val nextStreak = state.stats.currentStreak + 1
                            val streakBonus = if (nextStreak >= 3) 60 else 0
                            val rawReward = basePayout + diffBonus + boardBonus + variantBonus + blitzBonus + streakBonus + cupChampionBonus
                            coinsCredited = (rawReward * state.feverMultiplier).toInt()
                            netDeltaForHistory = coinsCredited - stake.amount
                            celebration = buildString {
                                if (newCupChampion == PlayerSymbol.X) append("Cup Champion! ")
                                append("+$coinsCredited Coins")
                                if (state.feverMultiplier > 1f) append(" (${state.feverMultiplier}× Fever!)")
                            }
                        }
                        MatchOutcome.DRAW -> {
                            val refund = stake.amount
                            val drawBonus = 20 + (boardBonus / 3)
                            coinsCredited = refund + drawBonus
                            netDeltaForHistory = drawBonus
                            celebration = "+$drawBonus Draw Bonus"
                        }
                        MatchOutcome.WIN_O -> {
                            coinsCredited = 0
                            netDeltaForHistory = -stake.amount
                        }
                        MatchOutcome.IN_PROGRESS -> Unit
                    }
                }

                GameMode.TWO_PLAYER -> {
                    val friendlyReward = 35 + (boardBonus / 2) + (variantBonus / 2) + if (newCupChampion != null) 50 else 0
                    coinsCredited = friendlyReward
                    netDeltaForHistory = friendlyReward
                    celebration = if (newCupChampion != null) {
                        "Cup Winner! +$friendlyReward Coins"
                    } else {
                        "+$friendlyReward Friendly Bonus"
                    }
                }
            }
        }

        val xpEarned = when {
            outcome == MatchOutcome.WIN_X -> 35 + if (newCupChampion == PlayerSymbol.X) 25 else 0
            outcome == MatchOutcome.DRAW -> 15
            else -> 10
        }

        if (state.stats.soundEnabled) {
            when {
                bracket != null && outcome == MatchOutcome.WIN_X && nextBracketState?.isChampion == true -> soundPlayer.playBossVictory()
                boss != null && outcome == MatchOutcome.WIN_X -> soundPlayer.playBossVictory()
                newCupChampion == PlayerSymbol.X -> soundPlayer.playTournamentWin()
                state.gameMode == GameMode.TWO_PLAYER -> soundPlayer.playWin()
                outcome == MatchOutcome.WIN_X -> soundPlayer.playWin()
                else -> soundPlayer.playDrawOrLose()
            }
        }

        val entry = MatchHistoryEntry(
            id = System.currentTimeMillis(),
            mode = state.gameMode,
            difficulty = if (state.gameMode == GameMode.VS_AI) state.aiDifficulty else null,
            boardSize = state.boardSize,
            outcome = outcome,
            coinsDelta = netDeltaForHistory,
            timestampMillis = System.currentTimeMillis()
        )

        // Note: boss win & cup champion win credit their jackpot via dedicated repo methods
        val skipDoubleCredit = (boss != null && outcome == MatchOutcome.WIN_X) ||
            (bracket != null && outcome == MatchOutcome.WIN_X && nextBracketState?.isChampion == true)
        val coinsToCreditInHistory = if (skipDoubleCredit) 0 else coinsCredited

        viewModelScope.launch {
            repository.recordMatchResult(
                entry = entry,
                isHumanWin = outcome == MatchOutcome.WIN_X,
                isHumanLoss = outcome == MatchOutcome.WIN_O,
                isDraw = outcome == MatchOutcome.DRAW,
                coinsCredited = coinsToCreditInHistory,
                xpEarned = if (skipDoubleCredit) 0 else xpEarned
            )
            if (outcome == MatchOutcome.WIN_X && state.gameMode == GameMode.VS_AI) {
                repository.recordVariantWin(state.ruleVariant)
            }
        }

        val triggerConfetti = outcome == MatchOutcome.WIN_X ||
            (state.gameMode == GameMode.TWO_PLAYER && outcome == MatchOutcome.WIN_O)

        _uiState.update {
            it.copy(
                board = updatedBoard,
                blockedCells = emptyMap(),
                mysteryCells = emptySet(),
                activePowerUp = null,
                doubleMoveActive = false,
                xMoveQueue = xQueue,
                oMoveQueue = oQueue,
                moveHistory = emptyList(),
                hintedCellIndex = null,
                outcome = outcome,
                winningCells = winningCells,
                bossBannerQuote = nextBossQuote,
                tournamentBracket = nextBracketState,
                isAiThinking = false,
                stakeCommitted = false,
                sessionXScore = it.sessionXScore + if (outcome == MatchOutcome.WIN_X) 1 else 0,
                sessionOScore = it.sessionOScore + if (outcome == MatchOutcome.WIN_O) 1 else 0,
                sessionDraws = it.sessionDraws + if (outcome == MatchOutcome.DRAW) 1 else 0,
                cupXWins = nextCupX,
                cupOWins = nextCupO,
                cupChampion = newCupChampion,
                lastCoinDelta = coinsCredited,
                celebrationMessage = celebration,
                celebrationTick = if (coinsCredited > 0 || celebration != null) it.celebrationTick + 1 else it.celebrationTick,
                winConfettiTick = if (triggerConfetti) it.winConfettiTick + 1 else it.winConfettiTick
            )
        }
    }

    fun startBossBattle(boss: ArcadeBossSpec) {
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        val cellCount = boss.boardSize.grid * boss.boardSize.grid
        _uiState.update {
            it.copy(
                activeBossId = boss.id,
                bossBannerQuote = boss.introLine,
                isTournamentMatchActive = false,
                gameMode = GameMode.VS_AI,
                ruleVariant = boss.ruleVariant,
                boardSize = boss.boardSize,
                aiDifficulty = boss.difficulty,
                seriesMode = SeriesMode.SINGLE,
                board = List(cellCount) { null },
                blockedCells = emptyMap(),
                mysteryCells = if (boss.ruleVariant == RuleVariant.SIZE_CLASH || boss.ruleVariant == RuleVariant.ULTIMATE_9X9) emptySet() else generateMysteryCells(cellCount),
                activePowerUp = null,
                doubleMoveActive = false,
                sizeClashStacks = List(9) { emptyList() },
                xPieceInventory = defaultSizeClashInventory(),
                oPieceInventory = defaultSizeClashInventory(),
                selectedPieceSize = PieceSize.MEDIUM,
                ultimateState = UltimateBoardState(),
                xMoveQueue = emptyList(),
                oMoveQueue = emptyList(),
                moveHistory = emptyList(),
                hintedCellIndex = null,
                currentTurn = PlayerSymbol.X,
                startingPlayer = PlayerSymbol.X,
                outcome = MatchOutcome.IN_PROGRESS,
                winningCells = emptyList(),
                isAiThinking = false,
                stakeCommitted = false,
                blitzRemainingMs = blitzTurnDurationMs,
                lastCoinDelta = 0,
                celebrationMessage = "Boss Battle: ${boss.name}!",
                celebrationTick = it.celebrationTick + 1
            )
        }
    }

    fun exitBossBattle() {
        _uiState.update {
            it.copy(
                activeBossId = null,
                bossBannerQuote = null
            )
        }
        startNewRound()
    }

    fun startTournament(tier: TournamentTier) {
        val balance = _uiState.value.stats.coinBalance
        if (tier.entryFee > balance) return
        if (tier.entryFee > 0) {
            viewModelScope.launch { repository.deductCoins(tier.entryFee) }
        }
        val bracket = TournamentBracketState(tier = tier, roundIndex = 0)
        _uiState.update { it.copy(tournamentBracket = bracket) }
        launchTournamentBracketRound(bracket)
    }

    fun playCurrentTournamentRound() {
        val bracket = _uiState.value.tournamentBracket ?: return
        if (bracket.isEliminated || bracket.isChampion) return
        launchTournamentBracketRound(bracket)
    }

    private fun launchTournamentBracketRound(bracket: TournamentBracketState) {
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        val rival = bracket.currentRival
        val cellCount = rival.boardSize.grid * rival.boardSize.grid
        _uiState.update {
            it.copy(
                activeBossId = null,
                bossBannerQuote = null,
                tournamentBracket = bracket,
                isTournamentMatchActive = true,
                gameMode = GameMode.VS_AI,
                ruleVariant = rival.ruleVariant,
                boardSize = rival.boardSize,
                aiDifficulty = rival.difficulty,
                seriesMode = SeriesMode.SINGLE,
                board = List(cellCount) { null },
                blockedCells = emptyMap(),
                mysteryCells = if (rival.ruleVariant == RuleVariant.SIZE_CLASH || rival.ruleVariant == RuleVariant.ULTIMATE_9X9) emptySet() else generateMysteryCells(cellCount),
                activePowerUp = null,
                doubleMoveActive = false,
                sizeClashStacks = List(9) { emptyList() },
                xPieceInventory = defaultSizeClashInventory(),
                oPieceInventory = defaultSizeClashInventory(),
                selectedPieceSize = PieceSize.MEDIUM,
                ultimateState = UltimateBoardState(),
                xMoveQueue = emptyList(),
                oMoveQueue = emptyList(),
                moveHistory = emptyList(),
                hintedCellIndex = null,
                currentTurn = PlayerSymbol.X,
                startingPlayer = PlayerSymbol.X,
                outcome = MatchOutcome.IN_PROGRESS,
                winningCells = emptyList(),
                isAiThinking = false,
                stakeCommitted = false,
                blitzRemainingMs = blitzTurnDurationMs,
                lastCoinDelta = 0,
                celebrationMessage = "${bracket.roundLabel} vs ${rival.name}!",
                celebrationTick = it.celebrationTick + 1
            )
        }
    }

    fun exitTournamentMatch() {
        _uiState.update {
            it.copy(
                isTournamentMatchActive = false
            )
        }
        startNewRound()
    }

    fun startNewRound() {
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        val state = _uiState.value
        val resetCup = state.seriesMode == SeriesMode.SINGLE || state.cupChampion != null
        val nextStarter = if (state.gameMode == GameMode.TWO_PLAYER) {
            if (state.startingPlayer == PlayerSymbol.X) PlayerSymbol.O else PlayerSymbol.X
        } else {
            PlayerSymbol.X
        }
        val cellCount = if (state.ruleVariant == RuleVariant.SIZE_CLASH) 9 else state.boardSize.grid * state.boardSize.grid
        val mystery = if (state.ruleVariant == RuleVariant.ULTIMATE_9X9 || state.ruleVariant == RuleVariant.SIZE_CLASH) emptySet() else generateMysteryCells(cellCount)

        _uiState.update {
            it.copy(
                board = List(cellCount) { null },
                blockedCells = emptyMap(),
                mysteryCells = mystery,
                activePowerUp = null,
                doubleMoveActive = false,
                sizeClashStacks = List(9) { emptyList() },
                xPieceInventory = defaultSizeClashInventory(),
                oPieceInventory = defaultSizeClashInventory(),
                selectedPieceSize = PieceSize.MEDIUM,
                ultimateState = UltimateBoardState(),
                xMoveQueue = emptyList(),
                oMoveQueue = emptyList(),
                moveHistory = emptyList(),
                hintedCellIndex = null,
                currentTurn = nextStarter,
                startingPlayer = nextStarter,
                outcome = MatchOutcome.IN_PROGRESS,
                winningCells = emptyList(),
                bossBannerQuote = it.activeBoss?.introLine,
                isAiThinking = false,
                stakeCommitted = false,
                blitzRemainingMs = blitzTurnDurationMs,
                cupXWins = if (resetCup) 0 else it.cupXWins,
                cupOWins = if (resetCup) 0 else it.cupOWins,
                cupRound = if (resetCup) 1 else it.cupRound + 1,
                cupChampion = null,
                lastCoinDelta = 0,
                celebrationMessage = null
            )
        }
        if (state.isBlitzEnabled) {
            startBlitzCountdown()
        }
    }

    fun selectGameMode(mode: GameMode) {
        if (_uiState.value.gameMode == mode && _uiState.value.activeBossId == null && !_uiState.value.isTournamentMatchActive) return
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        val size = _uiState.value.boardSize
        val cellCount = if (_uiState.value.ruleVariant == RuleVariant.SIZE_CLASH) 9 else size.grid * size.grid
        _uiState.update {
            it.copy(
                activeBossId = null,
                bossBannerQuote = null,
                isTournamentMatchActive = false,
                gameMode = mode,
                board = List(cellCount) { null },
                blockedCells = emptyMap(),
                mysteryCells = if (it.ruleVariant == RuleVariant.SIZE_CLASH || it.ruleVariant == RuleVariant.ULTIMATE_9X9) emptySet() else generateMysteryCells(cellCount),
                activePowerUp = null,
                doubleMoveActive = false,
                sizeClashStacks = List(9) { emptyList() },
                xPieceInventory = defaultSizeClashInventory(),
                oPieceInventory = defaultSizeClashInventory(),
                selectedPieceSize = PieceSize.MEDIUM,
                ultimateState = UltimateBoardState(),
                xMoveQueue = emptyList(),
                oMoveQueue = emptyList(),
                moveHistory = emptyList(),
                hintedCellIndex = null,
                currentTurn = PlayerSymbol.X,
                startingPlayer = PlayerSymbol.X,
                outcome = MatchOutcome.IN_PROGRESS,
                winningCells = emptyList(),
                isAiThinking = false,
                stakeCommitted = false,
                blitzRemainingMs = blitzTurnDurationMs,
                sessionXScore = 0,
                sessionOScore = 0,
                sessionDraws = 0,
                cupXWins = 0,
                cupOWins = 0,
                cupRound = 1,
                cupChampion = null,
                celebrationMessage = null
            )
        }
    }

    fun selectRuleVariant(variant: RuleVariant) {
        if (_uiState.value.ruleVariant == variant && _uiState.value.activeBossId == null && !_uiState.value.isTournamentMatchActive) return
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        val effectiveSize = if (variant == RuleVariant.SIZE_CLASH || variant == RuleVariant.ULTIMATE_9X9) {
            BoardSize.THREE_BY_THREE
        } else {
            _uiState.value.boardSize
        }
        val cellCount = effectiveSize.grid * effectiveSize.grid
        _uiState.update {
            it.copy(
                activeBossId = null,
                bossBannerQuote = null,
                isTournamentMatchActive = false,
                ruleVariant = variant,
                boardSize = effectiveSize,
                board = List(cellCount) { null },
                blockedCells = emptyMap(),
                mysteryCells = if (variant == RuleVariant.ULTIMATE_9X9 || variant == RuleVariant.SIZE_CLASH) emptySet() else generateMysteryCells(cellCount),
                activePowerUp = null,
                doubleMoveActive = false,
                sizeClashStacks = List(9) { emptyList() },
                xPieceInventory = defaultSizeClashInventory(),
                oPieceInventory = defaultSizeClashInventory(),
                selectedPieceSize = PieceSize.MEDIUM,
                ultimateState = UltimateBoardState(),
                xMoveQueue = emptyList(),
                oMoveQueue = emptyList(),
                moveHistory = emptyList(),
                hintedCellIndex = null,
                currentTurn = PlayerSymbol.X,
                startingPlayer = PlayerSymbol.X,
                outcome = MatchOutcome.IN_PROGRESS,
                winningCells = emptyList(),
                isAiThinking = false,
                stakeCommitted = false,
                blitzRemainingMs = blitzTurnDurationMs,
                celebrationMessage = null
            )
        }
    }

    fun selectSeriesMode(seriesMode: SeriesMode) {
        if (_uiState.value.seriesMode == seriesMode) return
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        val size = _uiState.value.boardSize
        val cellCount = size.grid * size.grid
        _uiState.update {
            it.copy(
                activeBossId = null,
                bossBannerQuote = null,
                isTournamentMatchActive = false,
                seriesMode = seriesMode,
                board = List(cellCount) { null },
                blockedCells = emptyMap(),
                mysteryCells = if (it.ruleVariant == RuleVariant.SIZE_CLASH || it.ruleVariant == RuleVariant.ULTIMATE_9X9) emptySet() else generateMysteryCells(cellCount),
                activePowerUp = null,
                doubleMoveActive = false,
                sizeClashStacks = List(9) { emptyList() },
                xPieceInventory = defaultSizeClashInventory(),
                oPieceInventory = defaultSizeClashInventory(),
                ultimateState = UltimateBoardState(),
                xMoveQueue = emptyList(),
                oMoveQueue = emptyList(),
                moveHistory = emptyList(),
                hintedCellIndex = null,
                currentTurn = PlayerSymbol.X,
                startingPlayer = PlayerSymbol.X,
                outcome = MatchOutcome.IN_PROGRESS,
                winningCells = emptyList(),
                isAiThinking = false,
                stakeCommitted = false,
                blitzRemainingMs = blitzTurnDurationMs,
                cupXWins = 0,
                cupOWins = 0,
                cupRound = 1,
                cupChampion = null,
                celebrationMessage = null
            )
        }
    }

    fun toggleBlitzMode() {
        val nextEnabled = !_uiState.value.isBlitzEnabled
        blitzTimerJob?.cancel()
        _uiState.update {
            it.copy(
                isBlitzEnabled = nextEnabled,
                blitzRemainingMs = blitzTurnDurationMs
            )
        }
        if (nextEnabled && !_uiState.value.isMatchFinished && !_uiState.value.isAiThinking && _uiState.value.moveCount > 0) {
            startBlitzCountdown()
        }
    }

    fun selectDifficulty(difficulty: AiDifficulty) {
        if (_uiState.value.aiDifficulty == difficulty) return
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        val size = _uiState.value.boardSize
        val cellCount = size.grid * size.grid
        _uiState.update {
            it.copy(
                activeBossId = null,
                bossBannerQuote = null,
                isTournamentMatchActive = false,
                aiDifficulty = difficulty,
                board = List(cellCount) { null },
                blockedCells = emptyMap(),
                mysteryCells = if (it.ruleVariant == RuleVariant.SIZE_CLASH || it.ruleVariant == RuleVariant.ULTIMATE_9X9) emptySet() else generateMysteryCells(cellCount),
                activePowerUp = null,
                doubleMoveActive = false,
                sizeClashStacks = List(9) { emptyList() },
                xPieceInventory = defaultSizeClashInventory(),
                oPieceInventory = defaultSizeClashInventory(),
                ultimateState = UltimateBoardState(),
                xMoveQueue = emptyList(),
                oMoveQueue = emptyList(),
                moveHistory = emptyList(),
                hintedCellIndex = null,
                currentTurn = PlayerSymbol.X,
                startingPlayer = PlayerSymbol.X,
                outcome = MatchOutcome.IN_PROGRESS,
                winningCells = emptyList(),
                isAiThinking = false,
                stakeCommitted = false,
                blitzRemainingMs = blitzTurnDurationMs,
                celebrationMessage = null
            )
        }
    }

    fun selectBoardSize(boardSize: BoardSize) {
        if (_uiState.value.boardSize == boardSize) return
        aiJob?.cancel()
        blitzTimerJob?.cancel()
        val safeVariant = if ((_uiState.value.ruleVariant == RuleVariant.SIZE_CLASH || _uiState.value.ruleVariant == RuleVariant.ULTIMATE_9X9) &&
            boardSize != BoardSize.THREE_BY_THREE
        ) {
            RuleVariant.STANDARD
        } else {
            _uiState.value.ruleVariant
        }
        val cellCount = boardSize.grid * boardSize.grid
        _uiState.update {
            it.copy(
                activeBossId = null,
                bossBannerQuote = null,
                isTournamentMatchActive = false,
                ruleVariant = safeVariant,
                boardSize = boardSize,
                board = List(cellCount) { null },
                blockedCells = emptyMap(),
                mysteryCells = if (safeVariant == RuleVariant.SIZE_CLASH || safeVariant == RuleVariant.ULTIMATE_9X9) emptySet() else generateMysteryCells(cellCount),
                activePowerUp = null,
                doubleMoveActive = false,
                sizeClashStacks = List(9) { emptyList() },
                xPieceInventory = defaultSizeClashInventory(),
                oPieceInventory = defaultSizeClashInventory(),
                ultimateState = UltimateBoardState(),
                xMoveQueue = emptyList(),
                oMoveQueue = emptyList(),
                moveHistory = emptyList(),
                hintedCellIndex = null,
                currentTurn = PlayerSymbol.X,
                startingPlayer = PlayerSymbol.X,
                outcome = MatchOutcome.IN_PROGRESS,
                winningCells = emptyList(),
                isAiThinking = false,
                stakeCommitted = false,
                blitzRemainingMs = blitzTurnDurationMs,
                celebrationMessage = null
            )
        }
    }

    fun selectStake(stake: StakeTier) {
        val state = _uiState.value
        if (state.moveCount > 0 && !state.isMatchFinished) return
        if (stake.amount > state.stats.coinBalance) return
        _uiState.update { it.copy(selectedStake = stake) }
    }

    fun claimFreeRefill() {
        val balance = _uiState.value.stats.coinBalance
        if (balance >= 50) return
        viewModelScope.launch {
            repository.addCoins(200)
            if (_uiState.value.stats.soundEnabled) soundPlayer.playCoinReward()
            _uiState.update {
                it.copy(
                    celebrationMessage = "+200 Free Refill!",
                    celebrationTick = it.celebrationTick + 1
                )
            }
        }
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            val claimed = repository.claimDailyBonus(currentEpochDay(), 500)
            if (claimed) {
                if (_uiState.value.stats.soundEnabled) soundPlayer.playCoinReward()
                _uiState.update {
                    it.copy(
                        celebrationMessage = "+500 Daily Gold!",
                        celebrationTick = it.celebrationTick + 1
                    )
                }
            }
        }
    }

    fun spinLuckyWheel(reward: Int) {
        viewModelScope.launch {
            val spun = repository.recordSpinReward(
                nowMillis = System.currentTimeMillis(),
                cooldownMillis = spinCooldownMillis,
                reward = reward
            )
            if (spun) {
                if (_uiState.value.stats.soundEnabled) soundPlayer.playCoinReward()
                _uiState.update {
                    it.copy(
                        lastSpinReward = reward,
                        celebrationMessage = "+$reward Lucky Spin!",
                        celebrationTick = it.celebrationTick + 1
                    )
                }
            }
        }
    }

    fun claimScratchReward(coins: Int, bonusPowerUp: Boolean) {
        viewModelScope.launch {
            val granted = repository.recordScratchReward(
                nowMillis = System.currentTimeMillis(),
                cooldownMillis = scratchCooldownMillis,
                rewardCoins = coins,
                bonusPowerUp = bonusPowerUp
            )
            if (_uiState.value.stats.soundEnabled) soundPlayer.playScratchReveal()
            val msg = buildString {
                append("Scratch Win! +$coins Coins")
                if (granted != null) append(" + 1 ${granted.shortLabel}!")
            }
            _uiState.update {
                it.copy(
                    celebrationMessage = msg,
                    celebrationTick = it.celebrationTick + 1
                )
            }
        }
    }

    fun claimMission(mission: MissionSpec) {
        viewModelScope.launch {
            val claimed = repository.claimMissionReward(mission.id, mission.rewardCoins)
            if (claimed) {
                if (_uiState.value.stats.soundEnabled) soundPlayer.playCoinReward()
                _uiState.update {
                    it.copy(
                        celebrationMessage = "+${mission.rewardCoins} Mission Bonus!",
                        celebrationTick = it.celebrationTick + 1
                    )
                }
            }
        }
    }

    fun updateProfile(name: String, avatarId: String) {
        viewModelScope.launch {
            repository.updateProfile(name, avatarId)
        }
    }

    fun onThemeAction(theme: BoardThemeSpec) {
        viewModelScope.launch {
            val unlocked = repository.unlockAndSelectTheme(theme.id, theme.price)
            if (unlocked && _uiState.value.stats.soundEnabled) {
                soundPlayer.playCoinReward()
            }
        }
    }

    fun onTokenAction(token: TokenStyle) {
        viewModelScope.launch {
            val unlocked = repository.unlockAndSelectToken(token.id, token.price)
            if (unlocked && _uiState.value.stats.soundEnabled) {
                soundPlayer.playCoinReward()
            }
        }
    }

    fun onPaletteAction(palette: TokenColorPalette) {
        viewModelScope.launch {
            val unlocked = repository.unlockAndSelectPalette(palette.id, palette.price)
            if (unlocked && _uiState.value.stats.soundEnabled) {
                soundPlayer.playCoinReward()
            }
        }
    }

    fun onApplyCustomColor(config: CustomColorConfig) {
        viewModelScope.launch {
            repository.saveCustomColorConfig(config)
            if (config.enabled) {
                if (_uiState.value.stats.soundEnabled) soundPlayer.playCoinReward()
                _uiState.update {
                    it.copy(
                        celebrationMessage = "Studio Color #${config.colorIndex} Equipped!",
                        celebrationTick = it.celebrationTick + 1
                    )
                }
            }
        }
    }

    fun onApplyCustomDesign(spec: CustomDesignSpec) {
        viewModelScope.launch {
            repository.saveCustomDesignSpec(spec)
            if (spec.enabled) {
                if (_uiState.value.stats.soundEnabled) soundPlayer.playCoinReward()
                _uiState.update {
                    it.copy(
                        celebrationMessage = "Design #${spec.designId} Equipped!",
                        celebrationTick = it.celebrationTick + 1
                    )
                }
            }
        }
    }

    fun onApplyStudioCombo(combo: StudioPresetCombo) {
        val colorCfg = ColorStudioEngine.configForIndex(combo.colorIndex).copy(enabled = true)
        val designSpec = DesignStudioEngine.designForId(combo.designId, enabled = true)
        viewModelScope.launch {
            repository.saveCustomColorConfig(colorCfg)
            repository.saveCustomDesignSpec(designSpec)
            if (_uiState.value.stats.soundEnabled) soundPlayer.playCoinReward()
            _uiState.update {
                it.copy(
                    celebrationMessage = "${combo.title} Applied!",
                    celebrationTick = it.celebrationTick + 1
                )
            }
        }
    }

    fun onSaveCurrentStudioCombo() {
        val stats = _uiState.value.stats
        val colorId = stats.customColorConfig.colorIndex
        val designId = stats.customDesignSpec.designId
        viewModelScope.launch {
            repository.saveStudioCombo(colorId, designId)
            if (stats.soundEnabled) soundPlayer.playCoinReward()
            _uiState.update {
                it.copy(
                    celebrationMessage = "Saved Favorite Mix #$colorId / #$designId!",
                    celebrationTick = it.celebrationTick + 1
                )
            }
        }
    }

    fun onRemoveStudioCombo(combo: StudioPresetCombo) {
        viewModelScope.launch {
            repository.removeStudioCombo(combo.colorIndex, combo.designId)
        }
    }

    fun onSendEmote(emote: ArcadeEmote) {
        emoteJob?.cancel()
        val display = "${emote.emoji} ${emote.label}"
        val now = System.currentTimeMillis()
        _uiState.update { it.copy(activeEmote = display to now) }
        emoteJob = viewModelScope.launch {
            delay(1700L)
            _uiState.update { current ->
                if (current.activeEmote?.second == now) current.copy(activeEmote = null) else current
            }
        }
    }

    fun onPuzzleSolved(puzzle: TacticalPuzzleSpec) {
        viewModelScope.launch {
            val firstTime = repository.markPuzzleSolved(puzzle.id, puzzle.rewardCoins, 40)
            if (_uiState.value.stats.soundEnabled) soundPlayer.playPuzzleSolved()
            if (firstTime) {
                _uiState.update {
                    it.copy(
                        celebrationMessage = "Puzzle Solved! +${puzzle.rewardCoins} Coins!",
                        celebrationTick = it.celebrationTick + 1
                    )
                }
            }
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun resetCareerStats() {
        viewModelScope.launch { repository.resetStats() }
    }

    private fun generateMysteryCells(cellCount: Int): Set<Int> {
        val count = if (cellCount >= 16) 2 else 1
        return (0 until cellCount).shuffled().take(count).toSet()
    }

    private fun adjustStakeIfNeeded(
        desired: StakeTier,
        balance: Int,
        stakeCommitted: Boolean
    ): StakeTier {
        if (stakeCommitted) return desired
        if (desired.amount <= balance) return desired
        return StakeTier.entries.lastOrNull { it.amount <= balance } ?: StakeTier.FREE
    }

    private fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L
}
