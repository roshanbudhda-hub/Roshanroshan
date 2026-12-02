package com.example.model

enum class PlayerColor(
    val displayName: String,
    val startTrackOffset: Int
) {
    RED("Red", 0),
    GREEN("Green", 13),
    YELLOW("Yellow", 26),
    BLUE("Blue", 39)
}

enum class PlayerType {
    HUMAN,
    BOT,
    OFF
}

enum class BoardTheme(val displayName: String) {
    ROYAL_WOOD("Royal Wood"),
    EMERALD_CLUB("Emerald Club"),
    MIDNIGHT_NEON("Midnight Neon")
}

enum class TokenStyle(val displayName: String, val unlockCostCoins: Int) {
    CLASSIC_PAWN("Classic Goti", 0),
    STAR_DISC("Star Disc", 0),
    ROYAL_CROWN("Crown Pin", 500),
    CRYSTAL_SHIELD("Gem Shield", 800)
}

enum class GameVariant(val displayName: String, val tokensPerPlayer: Int) {
    CLASSIC("Classic (4 Tokens)", 4),
    QUICK("Quick Ludo (2 Tokens)", 2)
}

data class PlayerReaction(
    val color: PlayerColor,
    val label: String,
    val timestampMs: Long
)

data class PlayerSeatConfig(
    val color: PlayerColor,
    val name: String,
    val type: PlayerType
)

data class GameRulesConfig(
    val tripleSixForfeitsTurn: Boolean = true,
    val safeStarsEnabled: Boolean = true,
    val autoMoveSingleOption: Boolean = false,
    val tokensPerPlayer: Int = 4
)

/**
 * progress:
 * -1 = inside Home Yard
 * 0..50 = on the 52-square main outer track (trackIndex = (color.startTrackOffset + progress) % 52)
 * 51..55 = on the player's safe colored Home Stretch
 * 56 = finished in Center Home Triangle
 */
data class TokenState(
    val id: Int,
    val color: PlayerColor,
    val indexInPlayer: Int,
    val progress: Int = -1
) {
    val isInYard: Boolean get() = progress == -1
    val isFinished: Boolean get() = progress == 56
    val isOnHomeStretch: Boolean get() = progress in 51..55
    val isOnMainTrack: Boolean get() = progress in 0..50
}

data class PlayerState(
    val color: PlayerColor,
    val name: String,
    val type: PlayerType,
    val tokens: List<TokenState>,
    val finishRank: Int? = null,
    val capturesMade: Int = 0,
    val sixesRolled: Int = 0
) {
    val hasFinishedAll: Boolean get() = tokens.all { it.isFinished }
    val finishedCount: Int get() = tokens.count { it.isFinished }
}

enum class TurnPhase {
    WAITING_TO_ROLL,
    ROLLING_DICE,
    SELECTING_TOKEN,
    ANIMATING_MOVE,
    GAME_OVER
}

data class MoveOption(
    val tokenId: Int,
    val fromProgress: Int,
    val toProgress: Int,
    val willCapture: Boolean,
    val willFinish: Boolean,
    val landsOnSafeTile: Boolean
)

sealed interface GameEvent {
    data class Rolled(val color: PlayerColor, val value: Int, val forfeitedTripleSix: Boolean) : GameEvent
    data class Moved(val color: PlayerColor, val capturedOpponent: Boolean, val reachedHome: Boolean) : GameEvent
    data class NoMoves(val color: PlayerColor, val roll: Int) : GameEvent
    data class PlayerFinished(val color: PlayerColor, val rank: Int) : GameEvent
    data class MatchEnded(val winner: PlayerColor) : GameEvent
}

data class GameState(
    val players: List<PlayerState>,
    val currentTurnIndex: Int = 0,
    val phase: TurnPhase = TurnPhase.WAITING_TO_ROLL,
    val diceValue: Int = 6,
    val consecutiveSixes: Int = 0,
    val legalMoves: List<MoveOption> = emptyList(),
    val rules: GameRulesConfig = GameRulesConfig(),
    val statusMessage: String = "Roll the dice to begin!",
    val winnerOrder: List<PlayerColor> = emptyList(),
    val lastEvent: GameEvent? = null,
    val animatingTokenId: Int? = null,
    val animatingProgress: Int? = null,
    val recentRolls: List<Int> = emptyList()
) {
    val currentPlayer: PlayerState
        get() = players[currentTurnIndex]

    val isGameOver: Boolean
        get() = phase == TurnPhase.GAME_OVER
}
