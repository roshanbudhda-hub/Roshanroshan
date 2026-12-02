package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import com.example.engine.LudoEngine
import com.example.model.GameEvent
import com.example.model.GameRulesConfig
import com.example.model.GameState
import com.example.model.PlayerColor
import com.example.model.PlayerSeatConfig
import com.example.model.PlayerType
import com.example.model.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class MatchSetupState(
    val playerCount: Int = 4,
    val seats: List<PlayerSeatConfig> = defaultBotMatchSeats()
)

fun defaultBotMatchSeats(): List<PlayerSeatConfig> = listOf(
    PlayerSeatConfig(PlayerColor.RED, "Roshan", PlayerType.HUMAN),
    PlayerSeatConfig(PlayerColor.GREEN, "Maya Bot", PlayerType.BOT),
    PlayerSeatConfig(PlayerColor.YELLOW, "Arjun Bot", PlayerType.BOT),
    PlayerSeatConfig(PlayerColor.BLUE, "Kabir Bot", PlayerType.BOT)
)

fun defaultPassAndPlaySeats(playerCount: Int = 4): List<PlayerSeatConfig> = listOf(
    PlayerSeatConfig(PlayerColor.RED, "Player 1", PlayerType.HUMAN),
    PlayerSeatConfig(
        PlayerColor.GREEN,
        "Player 2",
        if (playerCount == 2) PlayerType.OFF else PlayerType.HUMAN
    ),
    PlayerSeatConfig(PlayerColor.YELLOW, if (playerCount == 2) "Player 2" else "Player 3", PlayerType.HUMAN),
    PlayerSeatConfig(
        PlayerColor.BLUE,
        "Player 4",
        if (playerCount < 4) PlayerType.OFF else PlayerType.HUMAN
    )
)

class LudoViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val soundEffects = SoundEffectsManager()

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences()
        )

    private val _setupState = MutableStateFlow(MatchSetupState())
    val setupState: StateFlow<MatchSetupState> = _setupState.asStateFlow()

    private val _gameState = MutableStateFlow(
        LudoEngine.createInitialState(
            seats = defaultBotMatchSeats(),
            rules = GameRulesConfig()
        )
    )
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _hapticTrigger = MutableStateFlow(0L)
    val hapticTrigger: StateFlow<Long> = _hapticTrigger.asStateFlow()

    private var activeSeats: List<PlayerSeatConfig> = defaultBotMatchSeats()
    private var turnJob: Job? = null
    private var matchResultRecorded = false

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                soundEffects.isEnabled = prefs.soundEnabled
            }
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            prefsRepo.setSoundEnabled(!preferences.value.soundEnabled)
        }
    }

    fun toggleHaptics() {
        viewModelScope.launch {
            prefsRepo.setHapticsEnabled(!preferences.value.hapticsEnabled)
        }
    }

    fun setTripleSixForfeit(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setTripleSixForfeit(enabled)
        }
    }

    fun setSafeStarsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSafeStarsEnabled(enabled)
        }
    }

    fun setAutoMoveSingleOption(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAutoMoveSingleOption(enabled)
        }
    }

    fun applySetupPreset(playerCount: Int, vsBots: Boolean) {
        val seats = if (vsBots) {
            listOf(
                PlayerSeatConfig(PlayerColor.RED, "Roshan", PlayerType.HUMAN),
                PlayerSeatConfig(
                    PlayerColor.GREEN,
                    "Maya Bot",
                    if (playerCount == 2) PlayerType.OFF else PlayerType.BOT
                ),
                PlayerSeatConfig(PlayerColor.YELLOW, "Arjun Bot", PlayerType.BOT),
                PlayerSeatConfig(
                    PlayerColor.BLUE,
                    "Kabir Bot",
                    if (playerCount < 4) PlayerType.OFF else PlayerType.BOT
                )
            )
        } else {
            defaultPassAndPlaySeats(playerCount)
        }
        _setupState.value = MatchSetupState(playerCount = playerCount, seats = seats)
    }

    fun updatePlayerCount(count: Int) {
        val clamped = count.coerceIn(2, 4)
        _setupState.update { current ->
            val updatedSeats = current.seats.map { seat ->
                when (clamped) {
                    2 -> when (seat.color) {
                        PlayerColor.RED, PlayerColor.YELLOW ->
                            if (seat.type == PlayerType.OFF) seat.copy(type = PlayerType.HUMAN) else seat
                        else -> seat.copy(type = PlayerType.OFF)
                    }
                    3 -> when (seat.color) {
                        PlayerColor.BLUE -> seat.copy(type = PlayerType.OFF)
                        else -> if (seat.type == PlayerType.OFF) seat.copy(type = PlayerType.BOT) else seat
                    }
                    else -> if (seat.type == PlayerType.OFF) seat.copy(type = PlayerType.BOT) else seat
                }
            }
            current.copy(playerCount = clamped, seats = updatedSeats)
        }
    }

    fun updateSeatName(color: PlayerColor, newName: String) {
        _setupState.update { current ->
            current.copy(
                seats = current.seats.map { seat ->
                    if (seat.color == color) seat.copy(name = newName.take(16)) else seat
                }
            )
        }
    }

    fun toggleSeatType(color: PlayerColor) {
        _setupState.update { current ->
            val updated = current.seats.map { seat ->
                if (seat.color != color || seat.type == PlayerType.OFF) {
                    seat
                } else {
                    val nextType = if (seat.type == PlayerType.HUMAN) PlayerType.BOT else PlayerType.HUMAN
                    val nextName = if (nextType == PlayerType.BOT && seat.name.startsWith("Player")) {
                        "${seat.color.displayName} Bot"
                    } else if (nextType == PlayerType.HUMAN && seat.name.endsWith("Bot")) {
                        seat.color.displayName
                    } else {
                        seat.name
                    }
                    seat.copy(type = nextType, name = nextName)
                }
            }
            current.copy(seats = updated)
        }
    }

    fun startQuickVsBots() {
        applySetupPreset(playerCount = 4, vsBots = true)
        startMatchFromSetup()
    }

    fun startQuickPassAndPlay() {
        applySetupPreset(playerCount = 4, vsBots = false)
        startMatchFromSetup()
    }

    fun startMatchFromSetup() {
        val prefs = preferences.value
        val rules = GameRulesConfig(
            tripleSixForfeitsTurn = prefs.tripleSixForfeit,
            safeStarsEnabled = prefs.safeStarsEnabled,
            autoMoveSingleOption = prefs.autoMoveSingleOption
        )
        startMatch(_setupState.value.seats, rules)
    }

    fun restartCurrentMatch() {
        val prefs = preferences.value
        val rules = GameRulesConfig(
            tripleSixForfeitsTurn = prefs.tripleSixForfeit,
            safeStarsEnabled = prefs.safeStarsEnabled,
            autoMoveSingleOption = prefs.autoMoveSingleOption
        )
        startMatch(activeSeats, rules)
    }

    private fun startMatch(seats: List<PlayerSeatConfig>, rules: GameRulesConfig) {
        turnJob?.cancel()
        matchResultRecorded = false
        activeSeats = seats
        _gameState.value = LudoEngine.createInitialState(seats = seats, rules = rules)
        scheduleBotTurnIfNeeded()
    }

    fun onHumanRollDice() {
        val state = _gameState.value
        if (state.phase != TurnPhase.WAITING_TO_ROLL) return
        if (state.currentPlayer.type != PlayerType.HUMAN) return
        triggerDiceRoll()
    }

    fun onHumanSelectToken(tokenId: Int) {
        val state = _gameState.value
        if (state.phase != TurnPhase.SELECTING_TOKEN) return
        if (state.currentPlayer.type != PlayerType.HUMAN) return
        if (state.legalMoves.none { it.tokenId == tokenId }) return
        executeAnimatedMove(tokenId)
    }

    fun abortMatch() {
        turnJob?.cancel()
    }

    private fun triggerDiceRoll() {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            soundEffects.playDiceRoll()
            emitHaptic()

            _gameState.update { it.copy(phase = TurnPhase.ROLLING_DICE) }
            // Cycle dice faces smoothly for tactile feedback
            repeat(6) {
                _gameState.update { st -> st.copy(diceValue = Random.nextInt(1, 7)) }
                delay(65)
            }

            val finalRoll = Random.nextInt(1, 7)
            val afterRoll = LudoEngine.applyDiceRoll(_gameState.value, finalRoll)
            _gameState.value = afterRoll

            if (afterRoll.phase == TurnPhase.WAITING_TO_ROLL) {
                // No legal moves or triple-six forfeit: pause briefly so user reads status
                delay(750)
                scheduleBotTurnIfNeeded()
                return@launch
            }

            if (afterRoll.phase == TurnPhase.SELECTING_TOKEN) {
                if (afterRoll.currentPlayer.type == PlayerType.BOT) {
                    delay(420)
                    val botChoice = LudoEngine.chooseBotMove(afterRoll)
                    if (botChoice != null) {
                        executeAnimatedMoveInternal(botChoice.tokenId)
                    }
                } else if (afterRoll.rules.autoMoveSingleOption &&
                    afterRoll.legalMoves.distinctBy { it.fromProgress }.size == 1
                ) {
                    delay(260)
                    executeAnimatedMoveInternal(afterRoll.legalMoves.first().tokenId)
                }
            }
        }
    }

    private fun executeAnimatedMove(tokenId: Int) {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            executeAnimatedMoveInternal(tokenId)
        }
    }

    private suspend fun executeAnimatedMoveInternal(tokenId: Int) {
        val current = _gameState.value
        val move = current.legalMoves.firstOrNull { it.tokenId == tokenId } ?: return

        _gameState.update {
            it.copy(
                phase = TurnPhase.ANIMATING_MOVE,
                animatingTokenId = tokenId,
                animatingProgress = move.fromProgress
            )
        }

        if (move.fromProgress < 0) {
            // Hop out of yard onto start square
            delay(90)
            _gameState.update { it.copy(animatingProgress = move.toProgress) }
            soundEffects.playStep()
            delay(130)
        } else {
            for (step in (move.fromProgress + 1)..move.toProgress) {
                _gameState.update { it.copy(animatingProgress = step) }
                soundEffects.playStep()
                delay(80)
            }
        }

        val afterMove = LudoEngine.applyMove(_gameState.value, tokenId)
        _gameState.value = afterMove

        when (val evt = afterMove.lastEvent) {
            is GameEvent.Moved -> {
                if (evt.capturedOpponent) {
                    soundEffects.playCapture()
                    emitHaptic()
                } else if (evt.reachedHome) {
                    soundEffects.playHomeReached()
                    emitHaptic()
                }
            }
            is GameEvent.MatchEnded -> {
                soundEffects.playVictory()
                emitHaptic()
                if (!matchResultRecorded) {
                    matchResultRecorded = true
                    val winnerType = afterMove.players.firstOrNull { it.color == evt.winner }?.type
                    prefsRepo.recordMatchResult(humanWon = (winnerType == PlayerType.HUMAN))
                }
            }
            else -> Unit
        }

        scheduleBotTurnIfNeeded()
    }

    private fun scheduleBotTurnIfNeeded() {
        val state = _gameState.value
        if (state.phase == TurnPhase.WAITING_TO_ROLL && state.currentPlayer.type == PlayerType.BOT) {
            turnJob?.cancel()
            turnJob = viewModelScope.launch {
                delay(550)
                triggerDiceRoll()
            }
        }
    }

    private fun emitHaptic() {
        if (preferences.value.hapticsEnabled) {
            _hapticTrigger.value = System.nanoTime()
        }
    }

    override fun onCleared() {
        turnJob?.cancel()
        super.onCleared()
    }
}
