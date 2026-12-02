package com.example

import com.example.engine.LudoBoardGeometry
import com.example.engine.LudoEngine
import com.example.model.GameRulesConfig
import com.example.model.PlayerColor
import com.example.model.PlayerSeatConfig
import com.example.model.PlayerType
import com.example.model.TurnPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoEngineTest {

    private fun twoPlayerSeats() = listOf(
        PlayerSeatConfig(PlayerColor.RED, "Roshan", PlayerType.HUMAN),
        PlayerSeatConfig(PlayerColor.GREEN, "Off", PlayerType.OFF),
        PlayerSeatConfig(PlayerColor.YELLOW, "Bot", PlayerType.BOT),
        PlayerSeatConfig(PlayerColor.BLUE, "Off", PlayerType.OFF)
    )

    @Test
    fun `token needs 6 to exit yard and grants bonus roll`() {
        val initial = LudoEngine.createInitialState(twoPlayerSeats())
        val rollFour = LudoEngine.applyDiceRoll(initial, 4)
        assertEquals(TurnPhase.WAITING_TO_ROLL, rollFour.phase)
        assertEquals(1, rollFour.currentTurnIndex)

        val stateBackToRed = rollFour.copy(currentTurnIndex = 0)
        val rollSix = LudoEngine.applyDiceRoll(stateBackToRed, 6)
        assertEquals(TurnPhase.SELECTING_TOKEN, rollSix.phase)
        assertEquals(4, rollSix.legalMoves.size)
        assertTrue(rollSix.legalMoves.all { it.fromProgress == -1 && it.toProgress == 0 })

        val afterMove = LudoEngine.applyMove(rollSix, rollSix.legalMoves.first().tokenId)
        assertEquals(0, afterMove.currentTurnIndex) // Bonus roll kept for Red
        assertEquals(0, afterMove.players[0].tokens[0].progress)
    }

    @Test
    fun `triple six forfeits turn when rule enabled`() {
        var state = LudoEngine.createInitialState(twoPlayerSeats(), GameRulesConfig(tripleSixForfeitsTurn = true))
        state = LudoEngine.applyDiceRoll(state, 6)
        state = LudoEngine.applyMove(state, state.legalMoves.first().tokenId)
        assertEquals(1, state.consecutiveSixes)

        state = LudoEngine.applyDiceRoll(state, 6)
        state = LudoEngine.applyMove(state, state.legalMoves.first().tokenId)
        assertEquals(2, state.consecutiveSixes)

        state = LudoEngine.applyDiceRoll(state, 6)
        assertEquals(1, state.currentTurnIndex)
        assertEquals(0, state.consecutiveSixes)
        assertEquals(TurnPhase.WAITING_TO_ROLL, state.phase)
    }

    @Test
    fun `capturing opponent sends token back to yard and awards bonus turn`() {
        var state = LudoEngine.createInitialState(twoPlayerSeats())
        // Put Red token 0 at progress 1 (track index 1 - unsafe) and Yellow token 0 at progress 1
        // Wait: Red progress 27 = trackIndex 27 (unsafe), Yellow progress 1 = trackIndex 27!
        val redTokens = state.players[0].tokens.mapIndexed { idx, t ->
            if (idx == 0) t.copy(progress = 25) else t
        }
        val yellowTokens = state.players[1].tokens.mapIndexed { idx, t ->
            if (idx == 0) t.copy(progress = 1) else t
        }
        state = state.copy(
            players = listOf(
                state.players[0].copy(tokens = redTokens),
                state.players[1].copy(tokens = yellowTokens)
            )
        )

        // Red rolls 2 -> moves from 25 to 27 (trackIndex 27, same as Yellow progress 1)
        val rolled = LudoEngine.applyDiceRoll(state, 2)
        assertEquals(1, rolled.legalMoves.size)
        assertTrue(rolled.legalMoves.first().willCapture)

        val afterCapture = LudoEngine.applyMove(rolled, rolled.legalMoves.first().tokenId)
        assertEquals(27, afterCapture.players[0].tokens[0].progress)
        assertEquals(-1, afterCapture.players[1].tokens[0].progress) // Captured back to yard
        assertEquals(1, afterCapture.players[0].capturesMade)
        assertEquals(0, afterCapture.currentTurnIndex) // Bonus turn for capture
    }

    @Test
    fun `safe star tiles prevent capture`() {
        var state = LudoEngine.createInitialState(twoPlayerSeats(), GameRulesConfig(safeStarsEnabled = true))
        // Track index 8 is Star Safe. Red progress 8 -> trackIndex 8. Yellow progress 34 -> (26+34)%52 = 8.
        val redTokens = state.players[0].tokens.mapIndexed { idx, t ->
            if (idx == 0) t.copy(progress = 6) else t
        }
        val yellowTokens = state.players[1].tokens.mapIndexed { idx, t ->
            if (idx == 0) t.copy(progress = 34) else t
        }
        state = state.copy(
            players = listOf(
                state.players[0].copy(tokens = redTokens),
                state.players[1].copy(tokens = yellowTokens)
            )
        )

        val rolled = LudoEngine.applyDiceRoll(state, 2)
        assertFalse(rolled.legalMoves.first().willCapture)
        assertTrue(rolled.legalMoves.first().landsOnSafeTile)

        val afterMove = LudoEngine.applyMove(rolled, rolled.legalMoves.first().tokenId)
        assertEquals(34, afterMove.players[1].tokens[0].progress) // Not captured
        assertEquals(1, afterMove.currentTurnIndex) // Turn passes
    }

    @Test
    fun `exact roll required to finish token and win match`() {
        var state = LudoEngine.createInitialState(twoPlayerSeats())
        val almostDoneTokens = state.players[0].tokens.mapIndexed { idx, t ->
            if (idx < 3) t.copy(progress = 56) else t.copy(progress = 54)
        }
        state = state.copy(players = listOf(state.players[0].copy(tokens = almostDoneTokens), state.players[1]))

        val rollThree = LudoEngine.applyDiceRoll(state, 3)
        assertEquals(TurnPhase.WAITING_TO_ROLL, rollThree.phase) // 54 + 3 > 56, cannot overshoot

        val rollTwo = LudoEngine.applyDiceRoll(state, 2)
        assertEquals(TurnPhase.SELECTING_TOKEN, rollTwo.phase)
        assertTrue(rollTwo.legalMoves.first().willFinish)

        val won = LudoEngine.applyMove(rollTwo, rollTwo.legalMoves.first().tokenId)
        assertEquals(TurnPhase.GAME_OVER, won.phase)
        assertEquals(PlayerColor.RED, won.winnerOrder.first())
    }

    @Test
    fun `board geometry home stretch aligns after progress 50`() {
        assertEquals(52, LudoBoardGeometry.mainTrack.size)
        for (color in PlayerColor.entries) {
            assertEquals(5, LudoBoardGeometry.homeStretches.getValue(color).size)
        }
    }

    @Test
    fun `quick ludo variant initializes 2 tokens and wins when both finish`() {
        val quickRules = GameRulesConfig(tokensPerPlayer = 2)
        var state = LudoEngine.createInitialState(twoPlayerSeats(), quickRules)
        assertEquals(2, state.players[0].tokens.size)
        assertEquals(2, state.players[1].tokens.size)

        val redTokens = state.players[0].tokens.mapIndexed { idx, t ->
            if (idx == 0) t.copy(progress = 56) else t.copy(progress = 55)
        }
        state = state.copy(players = listOf(state.players[0].copy(tokens = redTokens), state.players[1]))

        val rolledOne = LudoEngine.applyDiceRoll(state, 1)
        val won = LudoEngine.applyMove(rolledOne, rolledOne.legalMoves.first().tokenId)
        assertEquals(TurnPhase.GAME_OVER, won.phase)
        assertEquals(PlayerColor.RED, won.winnerOrder.first())
    }
}
