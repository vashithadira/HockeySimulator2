package com.apps.hockeysimulator.opdbed.navigation

sealed class Screen(val route: String) {
    object MainMenu : Screen("main_menu")
    object TeamSelection : Screen("team_selection")
    object Simulation : Screen("simulation/{homeTeamId}/{awayTeamId}") {
        fun createRoute(homeTeamId: Int, awayTeamId: Int) = "simulation/$homeTeamId/$awayTeamId"
    }
    object PeriodBreak : Screen("period_break")
    object MatchResult : Screen("match_result")
    object Standings : Screen("standings")
    object HockeyScreen : Screen("hockey_screen")
}

