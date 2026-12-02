package com.example.engine

import com.example.model.PlayerColor
import com.example.model.PlayerSeatConfig
import com.example.model.PlayerType
import com.example.model.TurnPhase

data class SnakesLaddersPlayer(
    val color: PlayerColor,
    val name: String,
    val type: PlayerType,
    val position: Int = 0,
    val finishRank: Int? = null,
    val laddersClimbed: Int = 0,
    val snakesBitten: Int = 0
) {
    val hasWon: Boolean get() = position == 100
}

sealed interface SnakesLaddersEvent {
    data class Moved(val color: PlayerColor, val climbedLadder: Boolean, val bittenBySnake: Boolean) : SnakesLaddersEvent
    data class Overshot(val color: PlayerColor, val roll: Int) : SnakesLaddersEvent
    data class MatchEnded(val winner: PlayerColor) : SnakesLaddersEvent
}

data class SnakesLaddersState(
    val players: List<SnakesLaddersPlayer>,
    val currentTurnIndex: Int = 0,
    val phase: TurnPhase = TurnPhase.WAITING_TO_ROLL,
    val diceValue: Int = 6,
    val statusMessage: String = "Roll the dice to climb to 100!",
    val animatingColor: PlayerColor? = null,
    val animatingPosition: Int? = null,
    val recentRolls: List<Int> = emptyList(),
    val lastEvent: SnakesLaddersEvent? = null
) {
    val currentPlayer: SnakesLaddersPlayer get() = players[currentTurnIndex]
    val isGameOver: Boolean get() = phase == TurnPhase.GAME_OVER
}

object SnakesLaddersEngine {

    val ladders: Map<Int, Int> = mapOf(
        4 to 25,
        13 to 46,
        33 to 49,
        42 to 63,
        50 to 69,
        62 to 81,
        74 to 92
    )

    val snakes: Map<Int, Int> = mapOf(
        27 to 5,
        40 to 3,
        43 to 18,
        54 to 31,
        66 to 45,
        76 to 58,
        89 to 53,
        99 to 41
    )

    fun createInitialState(seats: List<PlayerSeatConfig>): SnakesLaddersState {
        val active = seats.filter { it.type != PlayerType.OFF }
        require(active.size >= 2) { "At least 2 players required." }

        val players = active.map { seat ->
            SnakesLaddersPlayer(
                color = seat.color,
                name = seat.name.ifBlank { seat.color.displayName },
                type = seat.type,
                position = 0
            )
        }
        return SnakesLaddersState(
            players = players,
            currentTurnIndex = 0,
            phase = TurnPhase.WAITING_TO_ROLL,
            diceValue = 6,
            statusMessage = "${players.first().name}'s turn — Roll the dice!"
        )
    }

    /**
     * Converts square 1..100 to (row, col) in 10x10 boustrophedon zig-zag coordinates (0..9).
     */
    fun squareToGrid(square: Int): GridCell {
        val clamped = square.coerceIn(1, 100)
        val zeroBased = clamped - 1
        val rowFromBottom = zeroBased / 10
        val row = 9 - rowFromBottom
        val colInRow = zeroBased % 10
        val col = if (rowFromBottom % 2 == 0) colInRow else 9 - colInRow
        return GridCell(row = row, col = col)
    }

    fun applyRoll(state: SnakesLaddersState, roll: Int): SnakesLaddersState {
        require(roll in 1..6)
        if (state.isGameOver) return state

        val player = state.currentPlayer
        val nextPositionRaw = player.position + roll
        val updatedRolls = (state.recentRolls + roll).takeLast(4)

        if (nextPositionRaw > 100) {
            val nextIdx = (state.currentTurnIndex + 1) % state.players.size
            val nextPlayer = state.players[nextIdx]
            return state.copy(
                currentTurnIndex = nextIdx,
                phase = TurnPhase.WAITING_TO_ROLL,
                diceValue = roll,
                recentRolls = updatedRolls,
                statusMessage = "${player.name} rolled $roll (needs ${100 - player.position}) → ${nextPlayer.name}'s turn.",
                lastEvent = SnakesLaddersEvent.Overshot(player.color, roll)
            )
        }

        val ladderDest = ladders[nextPositionRaw]
        val snakeDest = snakes[nextPositionRaw]
        val finalPos = ladderDest ?: snakeDest ?: nextPositionRaw
        val climbed = ladderDest != null
        val bitten = snakeDest != null

        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx == state.currentTurnIndex) {
                p.copy(
                    position = finalPos,
                    finishRank = if (finalPos == 100) 1 else null,
                    laddersClimbed = p.laddersClimbed + if (climbed) 1 else 0,
                    snakesBitten = p.snakesBitten + if (bitten) 1 else 0
                )
            } else {
                p
            }
        }

        if (finalPos == 100) {
            val ranked = updatedPlayers
                .sortedByDescending { it.position }
                .mapIndexed { rankIdx, p -> p.copy(finishRank = rankIdx + 1) }
                .associateBy { it.color }

            val finalOrdered = updatedPlayers.map { ranked.getValue(it.color) }
            return state.copy(
                players = finalOrdered,
                phase = TurnPhase.GAME_OVER,
                diceValue = roll,
                recentRolls = updatedRolls,
                animatingColor = null,
                animatingPosition = null,
                statusMessage = "${player.name} reached 100 and wins Saap Sidhi!",
                lastEvent = SnakesLaddersEvent.MatchEnded(player.color)
            )
        }

        val bonusRoll = roll == 6
        val nextIdx = if (bonusRoll) state.currentTurnIndex else (state.currentTurnIndex + 1) % updatedPlayers.size
        val nextPlayer = updatedPlayers[nextIdx]

        val msg = when {
            climbed -> "${player.name} climbed a ladder to $finalPos!${if (bonusRoll) " Bonus roll!" else ""}"
            bitten -> "${player.name} slid down a snake to $finalPos!${if (bonusRoll) " Bonus roll!" else ""}"
            bonusRoll -> "${player.name} rolled a 6! Bonus roll!"
            else -> "${player.name} moved to $finalPos → ${nextPlayer.name}'s turn."
        }

        return state.copy(
            players = updatedPlayers,
            currentTurnIndex = nextIdx,
            phase = TurnPhase.WAITING_TO_ROLL,
            diceValue = roll,
            recentRolls = updatedRolls,
            animatingColor = null,
            animatingPosition = null,
            statusMessage = msg,
            lastEvent = SnakesLaddersEvent.Moved(player.color, climbed, bitten)
        )
    }
}
