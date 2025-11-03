package com.apps.hockeysimulator.opdbed.data

import android.content.Context

data class League(
    val id: Int,
    val name: String
)

data class Team(
    val id: Int,
    val name: String,
    val colorPrimary: Long,
    val colorSecondary: Long,
    val leagueId: Int,
    val logoResName: String
)

val availableLeagues = listOf(
    League(1, "KHL"),
    League(2, "NHL"),
    League(3, "SHL")
)

val availableTeams = listOf(
    Team(1, "Spartak", 0xFFE74C3C, 0xFFC0392B, 1, "team_1_spartak"),
    Team(2, "Dynamo", 0xFF3498DB, 0xFF2980B9, 1, "team_2_dynamo"),
    Team(3, "CSKA", 0xFFE67E22, 0xFFD35400, 1, "team_3_cska"),
    Team(4, "Ak Bars", 0xFF2ECC71, 0xFF27AE60, 1, "team_4_ak_bars"),
    Team(5, "SKA", 0xFF9B59B6, 0xFF8E44AD, 1, "team_5_ska"),
    Team(6, "Avangard", 0xFF1ABC9C, 0xFF16A085, 1, "team_6_avangard"),
    Team(7, "Lokomotiv", 0xFFF39C12, 0xFFE67E22, 1, "team_7_lokomotiv"),
    Team(8, "Metallurg", 0xFF34495E, 0xFF2C3E50, 1, "team_8_metallurg"),
    
    Team(9, "Boston Bruins", 0xFFFFB81C, 0xFF000000, 2, "team_9_boston"),
    Team(10, "New York Rangers", 0xFF0038A8, 0xFFCE1126, 2, "team_10_rangers"),
    Team(11, "Toronto Maple Leafs", 0xFF003E7E, 0xFF00205B, 2, "team_11_toronto"),
    Team(12, "Montreal Canadiens", 0xFFAF1E2D, 0xFF192168, 2, "team_12_montreal"),
    Team(13, "Chicago Blackhawks", 0xFFCF0A2C, 0xFF000000, 2, "team_13_chicago"),
    Team(14, "Pittsburgh Penguins", 0xFFFFB81C, 0xFF000000, 2, "team_14_pittsburgh"),
    Team(15, "Detroit Red Wings", 0xFFCE1126, 0xFFFFFFFF, 2, "team_15_detroit"),
    Team(16, "Edmonton Oilers", 0xFFFF4C00, 0xFF041E42, 2, "team_16_edmonton"),
    
    Team(17, "Frölunda", 0xFFE41C38, 0xFF000000, 3, "team_17_frolunda"),
    Team(18, "Färjestad", 0xFFFFFFFF, 0xFF000000, 3, "team_18_farjestad"),
    Team(19, "HV71", 0xFF003DA5, 0xFFFFD100, 3, "team_19_hv71"),
    Team(20, "Djurgården", 0xFF002D72, 0xFFE30613, 3, "team_20_djurgarden"),
    Team(21, "Luleå", 0xFFE30613, 0xFF000000, 3, "team_21_lulea"),
    Team(22, "Växjö", 0xFF006341, 0xFFFFB81C, 3, "team_22_vaxjo"),
    Team(23, "Skellefteå", 0xFFFFD100, 0xFF000000, 3, "team_23_skelleftea"),
    Team(24, "Örebro", 0xFFE30613, 0xFF000000, 3, "team_24_orebro")
)

fun Team.getLogoResourceId(context: Context): Int {
    return context.resources.getIdentifier(logoResName, "drawable", context.packageName)
}

