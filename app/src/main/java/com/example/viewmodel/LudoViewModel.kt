package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BackgroundMusicManager
import com.example.audio.SoundEffectsManager
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import com.example.engine.LudoEngine
import com.example.model.BoardTheme
import com.example.model.GameEvent
import com.example.model.GameRulesConfig
import com.example.model.GameState
import com.example.model.GameVariant
import com.example.model.PlayerColor
import com.example.model.PlayerReaction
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
    val variant: GameVariant = GameVariant.CLASSIC,
    val seats: List<PlayerSeatConfig> = defaultBotMatchSeats()
)

fun defaultBotMatchSeats(): List<PlayerSeatConfig> = listOf(
    PlayerSeatConfig(PlayerColor.BLUE, "Player 1", PlayerType.HUMAN),
    PlayerSeatConfig(PlayerColor.RED, "Maya Bot", PlayerType.BOT),
    PlayerSeatConfig(PlayerColor.GREEN, "Arjun Bot", PlayerType.BOT),
    PlayerSeatConfig(PlayerColor.YELLOW, "Kabir Bot", PlayerType.BOT)
)

fun defaultPassAndPlaySeats(playerCount: Int = 4): List<PlayerSeatConfig> = listOf(
    PlayerSeatConfig(PlayerColor.BLUE, "Player 1", PlayerType.HUMAN),
    PlayerSeatConfig(
        PlayerColor.RED,
        "Player 2",
        if (playerCount == 2) PlayerType.OFF else PlayerType.HUMAN
    ),
    PlayerSeatConfig(
        PlayerColor.GREEN,
        if (playerCount == 2) "Player 2" else "Player 3",
        PlayerType.HUMAN
    ),
    PlayerSeatConfig(
        PlayerColor.YELLOW,
        "Player 4",
        if (playerCount < 4) PlayerType.OFF else PlayerType.HUMAN
    )
)

class LudoViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val soundEffects = SoundEffectsManager()
    private val bgMusic = BackgroundMusicManager()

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

    private val _activeReaction = MutableStateFlow<PlayerReaction?>(null)
    val activeReaction: StateFlow<PlayerReaction?> = _activeReaction.asStateFlow()

    private val _hapticTrigger = MutableStateFlow(0L)
    val hapticTrigger: StateFlow<Long> = _hapticTrigger.asStateFlow()

    private var activeSeats: List<PlayerSeatConfig> = defaultBotMatchSeats()
    private var activeVariant: GameVariant = GameVariant.CLASSIC
    private var turnJob: Job? = null
    private var reactionJob: Job? = null
    private var matchResultRecorded = false

    private var startupChimePlayed = false

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                soundEffects.isEnabled = prefs.soundEnabled
                bgMusic.setEnabled(prefs.musicEnabled)
                if (!startupChimePlayed) {
                    startupChimePlayed = true
                    if (prefs.soundEnabled) {
                        soundEffects.playStartupJingle()
                    }
                }
            }
        }
    }

    fun onAppForeground() {
        bgMusic.onForeground()
    }

    fun onAppBackground() {
        bgMusic.onBackground()
    }

    fun toggleMusic() {
        soundEffects.playTap()
        viewModelScope.launch {
            prefsRepo.setMusicEnabled(!preferences.value.musicEnabled)
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val next = !preferences.value.soundEnabled
            prefsRepo.setSoundEnabled(next)
            if (next) soundEffects.playTap()
        }
    }

    fun playUiTap() {
        soundEffects.playTap()
    }

    fun claimDailyBonus() {
        soundEffects.playHomeReached()
        emitHaptic()
        viewModelScope.launch {
            val epochDay = System.currentTimeMillis() / 86_400_000L
            prefsRepo.claimDailyBonus(currentEpochDay = epochDay, amount = 500)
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

    fun setBoardTheme(theme: BoardTheme) {
        viewModelScope.launch {
            prefsRepo.setBoardTheme(theme)
        }
    }

    fun selectOrUnlockTokenStyle(style: com.example.model.TokenStyle) {
        soundEffects.playTap()
        viewModelScope.launch {
            val ok = prefsRepo.selectOrUnlockTokenStyle(style)
            if (ok) {
                soundEffects.playHomeReached()
                emitHaptic()
            }
        }
    }

    fun performLuckySpin(coinsWon: Int, diamondsWon: Int, useFreeSpin: Boolean) {
        soundEffects.playHomeReached()
        emitHaptic()
        viewModelScope.launch {
            val epochDay = System.currentTimeMillis() / 86_400_000L
            prefsRepo.performSpinReward(
                currentEpochDay = epochDay,
                useFreeSpin = useFreeSpin,
                spinCostCoins = 100,
                coinsWon = coinsWon,
                diamondsWon = diamondsWon
            )
        }
    }

    fun resetStats() {
        viewModelScope.launch {
            prefsRepo.resetStats()
        }
    }

    fun sendHumanReaction(label: String) {
        val state = _gameState.value
        val targetPlayer = if (state.currentPlayer.type == PlayerType.HUMAN) {
            state.currentPlayer
        } else {
            state.players.firstOrNull { it.type == PlayerType.HUMAN } ?: state.currentPlayer
        }
        emitReaction(targetPlayer.color, label)
    }

    private fun emitReaction(color: PlayerColor, label: String) {
        reactionJob?.cancel()
        _activeReaction.value = PlayerReaction(
            color = color,
            label = label,
            timestampMs = System.currentTimeMillis()
        )
        reactionJob = viewModelScope.launch {
            delay(2200)
            _activeReaction.value = null
        }
    }

    fun updateGameVariant(variant: GameVariant) {
        _setupState.update { it.copy(variant = variant) }
    }

    fun applySetupPreset(playerCount: Int, vsBots: Boolean) {
        val seats = if (vsBots) {
            listOf(
                PlayerSeatConfig(PlayerColor.BLUE, "Player 1", PlayerType.HUMAN),
                PlayerSeatConfig(
                    PlayerColor.RED,
                    "Maya Bot",
                    if (playerCount == 2) PlayerType.OFF else PlayerType.BOT
                ),
                PlayerSeatConfig(PlayerColor.GREEN, if (playerCount == 2) "Player 2 Bot" else "Arjun Bot", PlayerType.BOT),
                PlayerSeatConfig(
                    PlayerColor.YELLOW,
                    "Kabir Bot",
                    if (playerCount < 4) PlayerType.OFF else PlayerType.BOT
                )
            )
        } else {
            defaultPassAndPlaySeats(playerCount)
        }
        _setupState.update { it.copy(playerCount = playerCount, seats = seats) }
    }

    fun updatePlayerCount(count: Int) {
        val clamped = count.coerceIn(2, 4)
        _setupState.update { current ->
            val updatedSeats = current.seats.map { seat ->
                when (clamped) {
                    2 -> when (seat.color) {
                        PlayerColor.BLUE, PlayerColor.GREEN ->
                            if (seat.type == PlayerType.OFF) seat.copy(type = PlayerType.HUMAN) else seat
                        else -> seat.copy(type = PlayerType.OFF)
                    }
                    3 -> when (seat.color) {
                        PlayerColor.YELLOW -> seat.copy(type = PlayerType.OFF)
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
        _setupState.update { it.copy(variant = GameVariant.CLASSIC) }
        startMatchFromSetup()
    }

    fun startQuickBlitzVsBots() {
        applySetupPreset(playerCount = 4, vsBots = true)
        _setupState.update { it.copy(variant = GameVariant.QUICK) }
        startMatchFromSetup()
    }

    fun startQuickPassAndPlay() {
        applySetupPreset(playerCount = 4, vsBots = false)
        _setupState.update { it.copy(variant = GameVariant.CLASSIC) }
        startMatchFromSetup()
    }

    fun startQuickTwoPlayerDuel() {
        applySetupPreset(playerCount = 2, vsBots = false)
        _setupState.update { it.copy(variant = GameVariant.CLASSIC) }
        startMatchFromSetup()
    }

    fun startMatchWithConfig(vsBots: Boolean, variant: GameVariant, playerCount: Int) {
        applySetupPreset(playerCount = playerCount.coerceIn(2, 4), vsBots = vsBots)
        _setupState.update { it.copy(variant = variant) }
        startMatchFromSetup()
    }

    fun startMatchFromSetup() {
        val prefs = preferences.value
        val setup = _setupState.value
        val rules = GameRulesConfig(
            tripleSixForfeitsTurn = prefs.tripleSixForfeit,
            safeStarsEnabled = prefs.safeStarsEnabled,
            autoMoveSingleOption = prefs.autoMoveSingleOption,
            tokensPerPlayer = setup.variant.tokensPerPlayer
        )
        startMatch(setup.seats, setup.variant, rules)
    }

    fun restartCurrentMatch() {
        val prefs = preferences.value
        val rules = GameRulesConfig(
            tripleSixForfeitsTurn = prefs.tripleSixForfeit,
            safeStarsEnabled = prefs.safeStarsEnabled,
            autoMoveSingleOption = prefs.autoMoveSingleOption,
            tokensPerPlayer = activeVariant.tokensPerPlayer
        )
        startMatch(activeSeats, activeVariant, rules)
    }

    private fun startMatch(
        seats: List<PlayerSeatConfig>,
        variant: GameVariant,
        rules: GameRulesConfig
    ) {
        turnJob?.cancel()
        reactionJob?.cancel()
        _activeReaction.value = null
        matchResultRecorded = false
        activeSeats = seats
        activeVariant = variant
        _gameState.value = LudoEngine.createInitialState(seats = seats, rules = rules)
        scheduleBotTurnIfNeeded()
    }

    fun onHumanRollDice() {
        val state = _gameState.value
        if (state.phase != TurnPhase.WAITING_TO_ROLL) return
        if (state.currentPlayer.type != PlayerType.HUMAN) return
        soundEffects.playTap()
        triggerDiceRoll()
    }

    fun onHumanSelectToken(tokenId: Int) {
        val state = _gameState.value
        if (state.phase != TurnPhase.SELECTING_TOKEN) return
        if (state.currentPlayer.type != PlayerType.HUMAN) return
        if (state.legalMoves.none { it.tokenId == tokenId }) return
        soundEffects.playTap()
        executeAnimatedMove(tokenId)
    }

    fun abortMatch() {
        turnJob?.cancel()
        reactionJob?.cancel()
        _activeReaction.value = null
    }

    private fun triggerDiceRoll() {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            soundEffects.playDiceRoll()
            emitHaptic()

            _gameState.update { it.copy(phase = TurnPhase.ROLLING_DICE) }
            repeat(6) {
                _gameState.update { st -> st.copy(diceValue = Random.nextInt(1, 7)) }
                delay(65)
            }

            val finalRoll = Random.nextInt(1, 7)
            val afterRoll = LudoEngine.applyDiceRoll(_gameState.value, finalRoll)
            _gameState.value = afterRoll

            if (afterRoll.phase == TurnPhase.WAITING_TO_ROLL) {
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
        val moverType = current.currentPlayer.type

        _gameState.update {
            it.copy(
                phase = TurnPhase.ANIMATING_MOVE,
                animatingTokenId = tokenId,
                animatingProgress = move.fromProgress
            )
        }

        if (move.fromProgress < 0) {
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
                    if (moverType == PlayerType.BOT) {
                        emitReaction(evt.color, "⚡ Boom!")
                    }
                } else if (evt.reachedHome) {
                    soundEffects.playHomeReached()
                    emitHaptic()
                    if (moverType == PlayerType.BOT) {
                        emitReaction(evt.color, "👑 Home!")
                    }
                }
            }
            is GameEvent.MatchEnded -> {
                soundEffects.playVictory()
                emitHaptic()
                if (!matchResultRecorded) {
                    matchResultRecorded = true
                    val winnerType = afterMove.players.firstOrNull { it.color == evt.winner }?.type
                    val humanWon = winnerType == PlayerType.HUMAN
                    val reward = if (humanWon) {
                        if (activeVariant == GameVariant.CLASSIC) 250 else 150
                    } else {
                        0
                    }
                    prefsRepo.recordMatchResult(humanWon = humanWon, rewardCoins = reward)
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
        reactionJob?.cancel()
        bgMusic.release()
        super.onCleared()
    }
}
