package com.example.engine

import com.example.model.GameEvent
import com.example.model.GameRulesConfig
import com.example.model.GameState
import com.example.model.MoveOption
import com.example.model.PlayerColor
import com.example.model.PlayerSeatConfig
import com.example.model.PlayerState
import com.example.model.PlayerType
import com.example.model.TokenState
import com.example.model.TurnPhase

object LudoEngine {

    fun createInitialState(
        seats: List<PlayerSeatConfig>,
        rules: GameRulesConfig = GameRulesConfig()
    ): GameState {
        val activeSeats = seats.filter { it.type != PlayerType.OFF }
        require(activeSeats.size >= 2) { "At least 2 active players are required." }

        val tokensPerPlayer = rules.tokensPerPlayer.coerceIn(1, 4)
        var nextTokenId = 0
        val players = activeSeats.map { seat ->
            val tokens = List(tokensPerPlayer) { idx ->
                TokenState(
                    id = nextTokenId++,
                    color = seat.color,
                    indexInPlayer = idx,
                    progress = -1
                )
            }
            PlayerState(
                color = seat.color,
                name = seat.name.ifBlank { seat.color.displayName },
                type = seat.type,
                tokens = tokens
            )
        }

        val firstPlayer = players.first()
        return GameState(
            players = players,
            currentTurnIndex = 0,
            phase = TurnPhase.WAITING_TO_ROLL,
            diceValue = 6,
            consecutiveSixes = 0,
            legalMoves = emptyList(),
            rules = rules,
            statusMessage = "${firstPlayer.name}'s turn — Roll the dice!"
        )
    }

    fun calculateLegalMoves(state: GameState, roll: Int): List<MoveOption> {
        val player = state.currentPlayer
        if (player.hasFinishedAll || roll !in 1..6) return emptyList()

        val options = mutableListOf<MoveOption>()
        for (token in player.tokens) {
            if (token.isFinished) continue

            val targetProgress = when {
                token.isInYard -> if (roll == 6) 0 else null
                token.progress + roll <= 56 -> token.progress + roll
                else -> null
            } ?: continue

            val willFinish = targetProgress == 56
            val landsOnSafe = LudoBoardGeometry.isSafeProgress(
                color = player.color,
                progress = targetProgress,
                safeStarsEnabled = state.rules.safeStarsEnabled
            )
            val willCapture = if (targetProgress in 0..50 && !landsOnSafe) {
                val targetTrackIdx = LudoBoardGeometry.toTrackIndex(player.color, targetProgress)
                state.players.any { other ->
                    other.color != player.color && other.tokens.any { opp ->
                        opp.isOnMainTrack &&
                            LudoBoardGeometry.toTrackIndex(opp.color, opp.progress) == targetTrackIdx
                    }
                }
            } else {
                false
            }

            options += MoveOption(
                tokenId = token.id,
                fromProgress = token.progress,
                toProgress = targetProgress,
                willCapture = willCapture,
                willFinish = willFinish,
                landsOnSafeTile = landsOnSafe
            )
        }
        return options
    }

    fun applyDiceRoll(state: GameState, roll: Int): GameState {
        require(roll in 1..6) { "Dice roll must be between 1 and 6" }
        if (state.isGameOver) return state

        val player = state.currentPlayer
        val newConsecutiveSixes = if (roll == 6) state.consecutiveSixes + 1 else 0
        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx == state.currentTurnIndex && roll == 6) {
                p.copy(sixesRolled = p.sixesRolled + 1)
            } else {
                p
            }
        }

        // Authentic Triple-Six Forfeit Rule
        if (state.rules.tripleSixForfeitsTurn && newConsecutiveSixes >= 3) {
            val nextIdx = nextUnfinishedPlayerIndex(updatedPlayers, state.currentTurnIndex)
            val nextPlayer = updatedPlayers[nextIdx]
            return state.copy(
                players = updatedPlayers,
                currentTurnIndex = nextIdx,
                phase = TurnPhase.WAITING_TO_ROLL,
                diceValue = roll,
                consecutiveSixes = 0,
                legalMoves = emptyList(),
                statusMessage = "${player.name} rolled three 6s! Turn forfeited → ${nextPlayer.name}'s turn.",
                lastEvent = GameEvent.Rolled(player.color, roll, forfeitedTripleSix = true)
            )
        }

        val tempState = state.copy(
            players = updatedPlayers,
            diceValue = roll,
            recentRolls = (state.recentRolls + roll).takeLast(4)
        )
        val moves = calculateLegalMoves(tempState, roll)

        if (moves.isEmpty()) {
            val nextIdx = nextUnfinishedPlayerIndex(updatedPlayers, state.currentTurnIndex)
            val nextPlayer = updatedPlayers[nextIdx]
            return tempState.copy(
                currentTurnIndex = nextIdx,
                phase = TurnPhase.WAITING_TO_ROLL,
                consecutiveSixes = 0,
                legalMoves = emptyList(),
                statusMessage = "${player.name} rolled $roll (no moves) → ${nextPlayer.name}'s turn.",
                lastEvent = GameEvent.NoMoves(player.color, roll)
            )
        }

        return tempState.copy(
            phase = TurnPhase.SELECTING_TOKEN,
            consecutiveSixes = newConsecutiveSixes,
            legalMoves = moves,
            statusMessage = "${player.name} rolled $roll! Tap a glowing token.",
            lastEvent = GameEvent.Rolled(player.color, roll, forfeitedTripleSix = false)
        )
    }

    fun applyMove(state: GameState, tokenId: Int): GameState {
        val option = state.legalMoves.firstOrNull { it.tokenId == tokenId } ?: return state
        val mover = state.currentPlayer
        val targetTrackIdx = if (option.toProgress in 0..50) {
            LudoBoardGeometry.toTrackIndex(mover.color, option.toProgress)
        } else {
            null
        }

        var captureCount = 0
        val updatedPlayers = state.players.mapIndexed { idx, player ->
            if (idx == state.currentTurnIndex) {
                val updatedTokens = player.tokens.map { token ->
                    if (token.id == tokenId) token.copy(progress = option.toProgress) else token
                }
                player.copy(tokens = updatedTokens)
            } else if (targetTrackIdx != null && !option.landsOnSafeTile) {
                val updatedTokens = player.tokens.map { oppToken ->
                    if (oppToken.isOnMainTrack &&
                        LudoBoardGeometry.toTrackIndex(oppToken.color, oppToken.progress) == targetTrackIdx
                    ) {
                        captureCount++
                        oppToken.copy(progress = -1)
                    } else {
                        oppToken
                    }
                }
                player.copy(tokens = updatedTokens)
            } else {
                player
            }
        }.mapIndexed { idx, player ->
            if (idx == state.currentTurnIndex && captureCount > 0) {
                player.copy(capturesMade = player.capturesMade + captureCount)
            } else {
                player
            }
        }

        // Check if mover just finished all 4 tokens
        var winnerOrder = state.winnerOrder
        val movedPlayer = updatedPlayers[state.currentTurnIndex]
        val finalPlayers = if (movedPlayer.hasFinishedAll && movedPlayer.finishRank == null) {
            val rank = winnerOrder.size + 1
            winnerOrder = winnerOrder + movedPlayer.color
            updatedPlayers.mapIndexed { idx, p ->
                if (idx == state.currentTurnIndex) p.copy(finishRank = rank) else p
            }
        } else {
            updatedPlayers
        }

        val remainingPlayers = finalPlayers.count { !it.hasFinishedAll }
        if (remainingPlayers <= 1) {
            // Assign final rank to the last remaining player
            val lastUnfinished = finalPlayers.firstOrNull { !it.hasFinishedAll }
            val completedOrder = if (lastUnfinished != null) {
                winnerOrder + lastUnfinished.color
            } else {
                winnerOrder
            }
            val rankedPlayers = finalPlayers.map { p ->
                if (p.finishRank == null) p.copy(finishRank = completedOrder.indexOf(p.color) + 1) else p
            }
            val winnerColor = completedOrder.first()
            val winnerName = rankedPlayers.first { it.color == winnerColor }.name
            return state.copy(
                players = rankedPlayers,
                phase = TurnPhase.GAME_OVER,
                legalMoves = emptyList(),
                consecutiveSixes = 0,
                winnerOrder = completedOrder,
                animatingTokenId = null,
                animatingProgress = null,
                statusMessage = "$winnerName wins the match!",
                lastEvent = GameEvent.MatchEnded(winnerColor)
            )
        }

        val movedPlayerNow = finalPlayers[state.currentTurnIndex]
        val earnedBonusRoll = !movedPlayerNow.hasFinishedAll &&
            (state.diceValue == 6 || captureCount > 0 || option.willFinish)

        val nextTurnIndex = if (earnedBonusRoll) {
            state.currentTurnIndex
        } else {
            nextUnfinishedPlayerIndex(finalPlayers, state.currentTurnIndex)
        }
        val nextPlayer = finalPlayers[nextTurnIndex]

        val message = when {
            movedPlayerNow.hasFinishedAll ->
                "${movedPlayerNow.name} finished #${movedPlayerNow.finishRank}! ${nextPlayer.name}'s turn."
            captureCount > 0 ->
                "${mover.name} captured an opponent! Bonus roll!"
            option.willFinish ->
                "${mover.name}'s token reached Home! Bonus roll!"
            state.diceValue == 6 ->
                "${mover.name} rolled a 6! Bonus roll!"
            else ->
                "${nextPlayer.name}'s turn — Roll the dice!"
        }

        return state.copy(
            players = finalPlayers,
            currentTurnIndex = nextTurnIndex,
            phase = TurnPhase.WAITING_TO_ROLL,
            consecutiveSixes = if (earnedBonusRoll && state.diceValue == 6) state.consecutiveSixes else 0,
            legalMoves = emptyList(),
            winnerOrder = winnerOrder,
            animatingTokenId = null,
            animatingProgress = null,
            statusMessage = message,
            lastEvent = GameEvent.Moved(
                color = mover.color,
                capturedOpponent = captureCount > 0,
                reachedHome = option.willFinish
            )
        )
    }

    /**
     * Tactical AI bot move selector.
     */
    fun chooseBotMove(state: GameState): MoveOption? {
        if (state.legalMoves.isEmpty()) return null
        val player = state.currentPlayer
        val tokenMap = player.tokens.associateBy { it.id }

        return state.legalMoves.maxByOrNull { move ->
            var score = 0
            val token = tokenMap.getValue(move.tokenId)

            if (move.willFinish) score += 1000
            if (move.willCapture) score += 800
            if (move.fromProgress == -1) score += 500
            if (move.toProgress in 51..55 && move.fromProgress <= 50) score += 450
            if (move.landsOnSafeTile) score += 250

            // Escape danger if currently on an unsafe main track square with opponent behind within 1..6 steps
            if (token.isOnMainTrack &&
                !LudoBoardGeometry.isSafeProgress(player.color, token.progress, state.rules.safeStarsEnabled)
            ) {
                val myTrack = LudoBoardGeometry.toTrackIndex(player.color, token.progress)!!
                val inDanger = state.players.any { other ->
                    other.color != player.color && other.tokens.any { opp ->
                        if (!opp.isOnMainTrack) return@any false
                        val oppTrack = LudoBoardGeometry.toTrackIndex(opp.color, opp.progress)!!
                        val dist = (myTrack - oppTrack + 52) % 52
                        dist in 1..6
                    }
                }
                if (inDanger) score += 320
            }

            // Slight preference for advancing the furthest token
            score += move.toProgress
            score
        }
    }

    private fun nextUnfinishedPlayerIndex(players: List<PlayerState>, currentIndex: Int): Int {
        val count = players.size
        for (offset in 1..count) {
            val idx = (currentIndex + offset) % count
            if (!players[idx].hasFinishedAll) return idx
        }
        return currentIndex
    }
}
