package com.apps.hockeysimulator.opdbed.data

data class Match(
    val homeTeam: Team,
    val awayTeam: Team,
    val homeScore: Int,
    val awayScore: Int
)

data class SeasonTeamStats(
    val team: Team,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0
) {
    val points: Int
        get() = wins * 3 + draws
    
    val gamesPlayed: Int
        get() = wins + draws + losses
    
    val goalDifference: Int
        get() = goalsFor - goalsAgainst
}

