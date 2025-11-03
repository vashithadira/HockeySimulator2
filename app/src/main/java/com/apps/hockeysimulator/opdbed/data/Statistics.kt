package com.apps.hockeysimulator.opdbed.data

data class PeriodStatistics(
    val shotsOnGoal: Int,
    val saves: Int,
    val faceoffWins: Int,
    val penalties: Int
)

data class MatchStatistics(
    val teamId: Int,
    val period1: PeriodStatistics,
    val period2: PeriodStatistics,
    val period3: PeriodStatistics,
    val totalGoals: Int
) {
    fun getTotalShots() = period1.shotsOnGoal + period2.shotsOnGoal + period3.shotsOnGoal
    fun getTotalSaves() = period1.saves + period2.saves + period3.saves
    fun getTotalFaceoffs() = period1.faceoffWins + period2.faceoffWins + period3.faceoffWins
    fun getTotalPenalties() = period1.penalties + period2.penalties + period3.penalties
}

