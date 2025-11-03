package com.apps.hockeysimulator.opdbed.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MatchRepository(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("hockey_sim_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val KEY_MATCHES = "saved_matches"
    }
    
    fun saveMatch(match: Match) {
        val matches = getAllMatches().toMutableList()
        matches.add(match)
        
        val json = gson.toJson(matches)
        sharedPreferences.edit().putString(KEY_MATCHES, json).apply()
    }
    
    fun getAllMatches(): List<Match> {
        val json = sharedPreferences.getString(KEY_MATCHES, null) ?: return emptyList()
        val type = object : TypeToken<List<Match>>() {}.type
        return gson.fromJson(json, type)
    }
    
    fun getSeasonStandings(leagueId: Int? = null): List<SeasonTeamStats> {
        val matches = getAllMatches()
        val teamsInLeague = if (leagueId != null) {
            availableTeams.filter { it.leagueId == leagueId }
        } else {
            availableTeams
        }
        val statsMap = mutableMapOf<Int, MutableSeasonStats>()
        
        teamsInLeague.forEach { team ->
            statsMap[team.id] = MutableSeasonStats(team)
        }
        
        matches.forEach { match ->
            if (leagueId != null && match.homeTeam.leagueId != leagueId) {
                return@forEach
            }
            
            val homeStats = statsMap[match.homeTeam.id] ?: return@forEach
            val awayStats = statsMap[match.awayTeam.id] ?: return@forEach
            
            homeStats.goalsFor += match.homeScore
            homeStats.goalsAgainst += match.awayScore
            awayStats.goalsFor += match.awayScore
            awayStats.goalsAgainst += match.homeScore
            
            when {
                match.homeScore > match.awayScore -> {
                    homeStats.wins++
                    awayStats.losses++
                }
                match.homeScore < match.awayScore -> {
                    awayStats.wins++
                    homeStats.losses++
                }
                else -> {
                    homeStats.draws++
                    awayStats.draws++
                }
            }
        }
        
        return statsMap.values
            .map { it.toSeasonTeamStats() }
            .sortedWith(
                compareByDescending<SeasonTeamStats> { it.points }
                    .thenByDescending { it.goalDifference }
                    .thenByDescending { it.goalsFor }
            )
    }
    
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }
    
    private data class MutableSeasonStats(
        val team: Team,
        var wins: Int = 0,
        var draws: Int = 0,
        var losses: Int = 0,
        var goalsFor: Int = 0,
        var goalsAgainst: Int = 0
    ) {
        fun toSeasonTeamStats() = SeasonTeamStats(
            team = team,
            wins = wins,
            draws = draws,
            losses = losses,
            goalsFor = goalsFor,
            goalsAgainst = goalsAgainst
        )
    }
}

