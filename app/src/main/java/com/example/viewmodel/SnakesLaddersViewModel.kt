package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.data.PreferencesRepository
import com.example.engine.SnakesLaddersEngine
import com.example.engine.SnakesLaddersEvent
import com.example.engine.SnakesLaddersState
import com.example.model.PlayerColor
import com.example.model.PlayerSeatConfig
import com.example.model.PlayerType
import com.example.model.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class SnakesLaddersViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val soundEffects = SoundEffectsManager()

    private val _state = MutableStateFlow(
        SnakesLaddersEngine.createInitialState(defaultSaapSidhiSeats(vsBots = true))
    )
    val state: StateFlow<SnakesLaddersState> = _state.asStateFlow()

    private val _hapticTrigger = MutableStateFlow(0L)
    val hapticTrigger: StateFlow<Long> = _hapticTrigger.asStateFlow()

    private var activeSeats: List<PlayerSeatConfig> = defaultSaapSidhiSeats(vsBots = true)
    private var turnJob: Job? = null
    private var hapticsEnabled = true
    private var rewardRecorded = false

    init {
        viewModelScope.launch {
            prefsRepo.preferences.collect { prefs ->
                soundEffects.isEnabled = prefs.soundEnabled
                hapticsEnabled = prefs.hapticsEnabled
            }
        }
    }

    fun startNewMatch(vsBots: Boolean, playerCount: Int = 2) {
        activeSeats = defaultSaapSidhiSeats(vsBots = vsBots, playerCount = playerCount)
        restartMatch()
    }

    fun restartMatch() {
        turnJob?.cancel()
        rewardRecorded = false
        _state.value = SnakesLaddersEngine.createInitialState(activeSeats)
        scheduleBotIfNeeded()
    }

    fun onHumanRollDice() {
        val current = _state.value
        if (current.phase != TurnPhase.WAITING_TO_ROLL) return
        if (current.currentPlayer.type != PlayerType.HUMAN) return
        soundEffects.playTap()
        triggerRoll()
    }

    fun abortMatch() {
        turnJob?.cancel()
    }

    private fun triggerRoll() {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            soundEffects.playDiceRoll()
            emitHaptic()

            _state.update { it.copy(phase = TurnPhase.ROLLING_DICE) }
            repeat(6) {
                _state.update { s -> s.copy(diceValue = Random.nextInt(1, 7)) }
                delay(65)
            }

            val finalRoll = Random.nextInt(1, 7)
            val current = _state.value
            val mover = current.currentPlayer
            val rawTarget = mover.position + finalRoll

            if (rawTarget <= 100) {
                _state.update {
                    it.copy(
                        phase = TurnPhase.ANIMATING_MOVE,
                        diceValue = finalRoll,
                        animatingColor = mover.color,
                        animatingPosition = mover.position
                    )
                }
                for (step in (mover.position + 1)..rawTarget) {
                    _state.update { it.copy(animatingPosition = step) }
                    soundEffects.playStep()
                    delay(95)
                }

                val ladderDest = SnakesLaddersEngine.ladders[rawTarget]
                val snakeDest = SnakesLaddersEngine.snakes[rawTarget]
                if (ladderDest != null) {
                    soundEffects.playLadderClimb()
                    emitHaptic()
                    delay(180)
                    _state.update { it.copy(animatingPosition = ladderDest) }
                    delay(200)
                } else if (snakeDest != null) {
                    soundEffects.playSnakeSlide()
                    emitHaptic()
                    delay(180)
                    _state.update { it.copy(animatingPosition = snakeDest) }
                    delay(200)
                }
            }

            val afterMove = SnakesLaddersEngine.applyRoll(_state.value, finalRoll)
            _state.value = afterMove

            if (afterMove.lastEvent is SnakesLaddersEvent.MatchEnded) {
                soundEffects.playVictory()
                emitHaptic()
                if (!rewardRecorded) {
                    rewardRecorded = true
                    val winner = afterMove.players.firstOrNull { it.color == (afterMove.lastEvent as SnakesLaddersEvent.MatchEnded).winner }
                    prefsRepo.recordMatchResult(
                        humanWon = (winner?.type == PlayerType.HUMAN),
                        rewardCoins = if (winner?.type == PlayerType.HUMAN) 150 else 0
                    )
                }
            } else if (afterMove.lastEvent is SnakesLaddersEvent.Overshot) {
                delay(600)
            }

            scheduleBotIfNeeded()
        }
    }

    private fun scheduleBotIfNeeded() {
        val current = _state.value
        if (current.phase == TurnPhase.WAITING_TO_ROLL && current.currentPlayer.type == PlayerType.BOT) {
            turnJob?.cancel()
            turnJob = viewModelScope.launch {
                delay(550)
                triggerRoll()
            }
        }
    }

    private fun emitHaptic() {
        if (hapticsEnabled) {
            _hapticTrigger.value = System.nanoTime()
        }
    }

    override fun onCleared() {
        turnJob?.cancel()
        super.onCleared()
    }

    companion object {
        fun defaultSaapSidhiSeats(vsBots: Boolean, playerCount: Int = 2): List<PlayerSeatConfig> {
            val secondType = if (vsBots) PlayerType.BOT else PlayerType.HUMAN
            val secondName = if (vsBots) "Maya Bot" else "Player 2"
            return listOf(
                PlayerSeatConfig(PlayerColor.RED, if (vsBots) "Roshan" else "Player 1", PlayerType.HUMAN),
                PlayerSeatConfig(PlayerColor.BLUE, secondName, secondType),
                PlayerSeatConfig(
                    PlayerColor.GREEN,
                    if (vsBots) "Arjun Bot" else "Player 3",
                    if (playerCount >= 3) secondType else PlayerType.OFF
                ),
                PlayerSeatConfig(
                    PlayerColor.YELLOW,
                    if (vsBots) "Kabir Bot" else "Player 4",
                    if (playerCount >= 4) secondType else PlayerType.OFF
                )
            )
        }
    }
}
