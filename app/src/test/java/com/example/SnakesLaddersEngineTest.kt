package com.example

import com.example.engine.SnakesLaddersEngine
import com.example.model.PlayerColor
import com.example.model.PlayerSeatConfig
import com.example.model.PlayerType
import com.example.model.TurnPhase
import org.junit.Assert.assertEquals
import org.junit.Test

class SnakesLaddersEngineTest {

    private fun twoSeats() = listOf(
        PlayerSeatConfig(PlayerColor.RED, "Roshan", PlayerType.HUMAN),
        PlayerSeatConfig(PlayerColor.BLUE, "Maya Bot", PlayerType.BOT)
    )

    @Test
    fun `zig zag grid coordinates map square 1 and 100 accurately`() {
        val sq1 = SnakesLaddersEngine.squareToGrid(1)
        assertEquals(9, sq1.row)
        assertEquals(0, sq1.col)

        val sq10 = SnakesLaddersEngine.squareToGrid(10)
        assertEquals(9, sq10.row)
        assertEquals(9, sq10.col)

        val sq11 = SnakesLaddersEngine.squareToGrid(11)
        assertEquals(8, sq11.row)
        assertEquals(9, sq11.col)

        val sq100 = SnakesLaddersEngine.squareToGrid(100)
        assertEquals(0, sq100.row)
        assertEquals(0, sq100.col)
    }

    @Test
    fun `landing on ladder climbs up and snake slides down`() {
        var state = SnakesLaddersEngine.createInitialState(twoSeats())
        // Roll 4 -> square 4 has ladder to 25
        state = SnakesLaddersEngine.applyRoll(state, 4)
        assertEquals(25, state.players[0].position)
        assertEquals(1, state.players[0].laddersClimbed)
        assertEquals(1, state.currentTurnIndex)

        // Roll 2 for Player 2 -> square 2, back to Player 1
        state = SnakesLaddersEngine.applyRoll(state, 2)
        assertEquals(0, state.currentTurnIndex)

        // Player 1 at 25 rolls 2 -> square 27 has snake to 5
        state = SnakesLaddersEngine.applyRoll(state, 2)
        assertEquals(5, state.players[0].position)
        assertEquals(1, state.players[0].snakesBitten)
    }

    @Test
    fun `exact roll required to reach 100 and win`() {
        var state = SnakesLaddersEngine.createInitialState(twoSeats())
        state = state.copy(
            players = listOf(
                state.players[0].copy(position = 97),
                state.players[1]
            )
        )
        // Roll 5 overshoots 100 -> stays at 97, passes turn
        val overshot = SnakesLaddersEngine.applyRoll(state, 5)
        assertEquals(97, overshot.players[0].position)
        assertEquals(1, overshot.currentTurnIndex)

        // Exact 3 wins
        val won = SnakesLaddersEngine.applyRoll(state, 3)
        assertEquals(TurnPhase.GAME_OVER, won.phase)
        assertEquals(100, won.players[0].position)
    }
}
