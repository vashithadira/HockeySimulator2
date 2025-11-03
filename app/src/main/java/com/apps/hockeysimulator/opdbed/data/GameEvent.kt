package com.apps.hockeysimulator.opdbed.data

enum class EventType {
    GOAL,
    PENALTY,
    SHOT_ON_GOAL,
    SAVE,
    FACEOFF_WIN
}

data class GameEvent(
    val type: EventType,
    val teamId: Int,
    val minute: Int,
    val playerName: String? = null
)

