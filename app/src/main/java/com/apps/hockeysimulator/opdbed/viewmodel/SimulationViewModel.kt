package com.apps.hockeysimulator.opdbed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apps.hockeysimulator.opdbed.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

data class ActiveEvent(
    val event: GameEvent,
    val id: String = "${System.currentTimeMillis()}-${Random.nextInt()}"
)

data class SimulationState(
    val homeTeam: Team? = null,
    val awayTeam: Team? = null,
    val currentPeriod: Int = 1,
    val timeRemaining: Int = 15,
    val gameTime: Int = 0,
    val homeScore: Int = 0,
    val awayScore: Int = 0,
    val isRunning: Boolean = false,
    val isPeriodEnded: Boolean = false,
    val isMatchEnded: Boolean = false,
    val activeEvents: List<ActiveEvent> = emptyList(),
    val homeStats: MatchStatistics? = null,
    val awayStats: MatchStatistics? = null
)

sealed class SimulationEvent {
    object PeriodEnded : SimulationEvent()
    object MatchFinished : SimulationEvent()
}

class SimulationViewModel : ViewModel() {
    private val _state = MutableStateFlow(SimulationState())
    val state: StateFlow<SimulationState> = _state.asStateFlow()
    
    private val _events = MutableSharedFlow<SimulationEvent>()
    val events: SharedFlow<SimulationEvent> = _events.asSharedFlow()
    
    private val allEvents = mutableListOf<GameEvent>()
    private var currentMatchKey: Pair<Int, Int>? = null
    private var period1HomeStats = mutableMapOf<String, Int>()
    private var period1AwayStats = mutableMapOf<String, Int>()
    private var period2HomeStats = mutableMapOf<String, Int>()
    private var period2AwayStats = mutableMapOf<String, Int>()
    private var period3HomeStats = mutableMapOf<String, Int>()
    private var period3AwayStats = mutableMapOf<String, Int>()
    
    fun initializeMatch(homeTeamId: Int, awayTeamId: Int) {
        val key = Pair(homeTeamId, awayTeamId)
        val currentState = _state.value
        if (currentMatchKey == key && currentState.homeTeam != null && currentState.awayTeam != null && !currentState.isMatchEnded) {
            return
        }
        val homeTeam = availableTeams.find { it.id == homeTeamId }
        val awayTeam = availableTeams.find { it.id == awayTeamId }
        currentMatchKey = key
        allEvents.clear()
        
        _state.value = SimulationState(
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            isRunning = false
        )
        
        period1HomeStats = mutableMapOf("shots" to 0, "saves" to 0, "faceoffs" to 0, "penalties" to 0)
        period1AwayStats = mutableMapOf("shots" to 0, "saves" to 0, "faceoffs" to 0, "penalties" to 0)
        period2HomeStats = mutableMapOf("shots" to 0, "saves" to 0, "faceoffs" to 0, "penalties" to 0)
        period2AwayStats = mutableMapOf("shots" to 0, "saves" to 0, "faceoffs" to 0, "penalties" to 0)
        period3HomeStats = mutableMapOf("shots" to 0, "saves" to 0, "faceoffs" to 0, "penalties" to 0)
        period3AwayStats = mutableMapOf("shots" to 0, "saves" to 0, "faceoffs" to 0, "penalties" to 0)
    }
    
    fun startPeriod() {
        val startGameTime = when (_state.value.currentPeriod) {
            1 -> 0
            2 -> 20
            3 -> 40
            else -> 0
        }
        
        _state.value = _state.value.copy(
            isRunning = true,
            isPeriodEnded = false,
            timeRemaining = 20,
            gameTime = startGameTime
        )
        
        viewModelScope.launch {
            simulatePeriod()
        }
    }
    
    private suspend fun simulatePeriod() {
        val period = _state.value.currentPeriod
        var time = 20
        val startGameTime = when (period) {
            1 -> 0
            2 -> 20
            3 -> 40
            else -> 0
        }
        val endGameTime = startGameTime + 20
        
        while (time > 0 && _state.value.isRunning) {
            delay(1000)
            time--
            
            val gameTime = startGameTime + (20 - time)
            
            _state.value = _state.value.copy(
                timeRemaining = time,
                gameTime = gameTime.coerceIn(startGameTime, endGameTime)
            )
            
            if (Random.nextFloat() < 0.4f) {
                generateRandomEvent(gameTime)
            }
        }
        
        val matchFinished = period == 3
        _state.value = _state.value.copy(
            isRunning = false,
            isPeriodEnded = true,
            isMatchEnded = matchFinished
        )
        
        calculateStatistics()
        viewModelScope.launch {
            _events.emit(if (matchFinished) SimulationEvent.MatchFinished else SimulationEvent.PeriodEnded)
        }
    }
    
    private fun generateRandomEvent(minute: Int) {
        val homeTeam = _state.value.homeTeam ?: return
        val awayTeam = _state.value.awayTeam ?: return
        val period = _state.value.currentPeriod
        
        val eventType = when (Random.nextFloat()) {
            in 0f..0.15f -> EventType.GOAL
            in 0.15f..0.25f -> EventType.PENALTY
            in 0.25f..0.55f -> EventType.SHOT_ON_GOAL
            in 0.55f..0.8f -> EventType.SAVE
            else -> EventType.FACEOFF_WIN
        }
        
        val isHomeTeam = Random.nextBoolean()
        val teamId = if (isHomeTeam) homeTeam.id else awayTeam.id
        
        val event = GameEvent(
            type = eventType,
            teamId = teamId,
            minute = minute
        )
        
        allEvents.add(event)
        
        when (eventType) {
            EventType.GOAL -> {
                if (isHomeTeam) {
                    _state.value = _state.value.copy(homeScore = _state.value.homeScore + 1)
                } else {
                    _state.value = _state.value.copy(awayScore = _state.value.awayScore + 1)
                }
            }
            EventType.SHOT_ON_GOAL -> {
                val stats = when (period) {
                    1 -> if (isHomeTeam) period1HomeStats else period1AwayStats
                    2 -> if (isHomeTeam) period2HomeStats else period2AwayStats
                    else -> if (isHomeTeam) period3HomeStats else period3AwayStats
                }
                stats["shots"] = stats["shots"]!! + 1
            }
            EventType.SAVE -> {
                val stats = when (period) {
                    1 -> if (isHomeTeam) period1HomeStats else period1AwayStats
                    2 -> if (isHomeTeam) period2HomeStats else period2AwayStats
                    else -> if (isHomeTeam) period3HomeStats else period3AwayStats
                }
                stats["saves"] = stats["saves"]!! + 1
            }
            EventType.FACEOFF_WIN -> {
                val stats = when (period) {
                    1 -> if (isHomeTeam) period1HomeStats else period1AwayStats
                    2 -> if (isHomeTeam) period2HomeStats else period2AwayStats
                    else -> if (isHomeTeam) period3HomeStats else period3AwayStats
                }
                stats["faceoffs"] = stats["faceoffs"]!! + 1
            }
            EventType.PENALTY -> {
                val stats = when (period) {
                    1 -> if (isHomeTeam) period1HomeStats else period1AwayStats
                    2 -> if (isHomeTeam) period2HomeStats else period2AwayStats
                    else -> if (isHomeTeam) period3HomeStats else period3AwayStats
                }
                stats["penalties"] = stats["penalties"]!! + 1
            }
        }
        
        val activeEvent = ActiveEvent(event)
        _state.value = _state.value.copy(
            activeEvents = _state.value.activeEvents + activeEvent
        )
        
        viewModelScope.launch {
            delay(1500)
            _state.value = _state.value.copy(
                activeEvents = _state.value.activeEvents.filter { it.id != activeEvent.id }
            )
        }
    }
    
    private fun calculateStatistics() {
        val homeTeam = _state.value.homeTeam ?: return
        val awayTeam = _state.value.awayTeam ?: return
        
        val homeStats = MatchStatistics(
            teamId = homeTeam.id,
            period1 = PeriodStatistics(
                shotsOnGoal = period1HomeStats["shots"]!!,
                saves = period1HomeStats["saves"]!!,
                faceoffWins = period1HomeStats["faceoffs"]!!,
                penalties = period1HomeStats["penalties"]!!
            ),
            period2 = PeriodStatistics(
                shotsOnGoal = period2HomeStats["shots"]!!,
                saves = period2HomeStats["saves"]!!,
                faceoffWins = period2HomeStats["faceoffs"]!!,
                penalties = period2HomeStats["penalties"]!!
            ),
            period3 = PeriodStatistics(
                shotsOnGoal = period3HomeStats["shots"]!!,
                saves = period3HomeStats["saves"]!!,
                faceoffWins = period3HomeStats["faceoffs"]!!,
                penalties = period3HomeStats["penalties"]!!
            ),
            totalGoals = _state.value.homeScore
        )
        
        val awayStats = MatchStatistics(
            teamId = awayTeam.id,
            period1 = PeriodStatistics(
                shotsOnGoal = period1AwayStats["shots"]!!,
                saves = period1AwayStats["saves"]!!,
                faceoffWins = period1AwayStats["faceoffs"]!!,
                penalties = period1AwayStats["penalties"]!!
            ),
            period2 = PeriodStatistics(
                shotsOnGoal = period2AwayStats["shots"]!!,
                saves = period2AwayStats["saves"]!!,
                faceoffWins = period2AwayStats["faceoffs"]!!,
                penalties = period2AwayStats["penalties"]!!
            ),
            period3 = PeriodStatistics(
                shotsOnGoal = period3AwayStats["shots"]!!,
                saves = period3AwayStats["saves"]!!,
                faceoffWins = period3AwayStats["faceoffs"]!!,
                penalties = period3AwayStats["penalties"]!!
            ),
            totalGoals = _state.value.awayScore
        )
        
        _state.value = _state.value.copy(
            homeStats = homeStats,
            awayStats = awayStats
        )
    }
    
    fun continueToNextPeriod() {
        when (_state.value.currentPeriod) {
            1 -> _state.value = _state.value.copy(
                currentPeriod = 2,
                isPeriodEnded = false
            )
            2 -> _state.value = _state.value.copy(
                currentPeriod = 3,
                isPeriodEnded = false
            )
        }
    }
    
    fun getMatch(): Match {
        return Match(
            homeTeam = _state.value.homeTeam!!,
            awayTeam = _state.value.awayTeam!!,
            homeScore = _state.value.homeScore,
            awayScore = _state.value.awayScore
        )
    }
}

