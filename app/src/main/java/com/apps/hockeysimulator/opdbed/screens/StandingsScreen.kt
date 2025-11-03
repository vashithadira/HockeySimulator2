package com.apps.hockeysimulator.opdbed.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apps.hockeysimulator.opdbed.data.MatchRepository
import com.apps.hockeysimulator.opdbed.data.SeasonTeamStats
import com.apps.hockeysimulator.opdbed.data.availableLeagues

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandingsScreen(
    matchRepository: MatchRepository,
    onBack: () -> Unit
) {
    var selectedLeague by remember { mutableStateOf(availableLeagues.first()) }
    var expanded by remember { mutableStateOf(false) }
    val standings = matchRepository.getSeasonStandings(selectedLeague.id)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(16.dp)
    ) {
        Text(
            text = "Season Standings",
            fontSize = 28.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            TextField(
                value = selectedLeague.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("League") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                availableLeagues.forEach { league ->
                    DropdownMenuItem(
                        text = { Text(league.name) },
                        onClick = {
                            selectedLeague = league
                            expanded = false
                        }
                    )
                }
            }
        }
        
        if (standings.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matches played yet",
                    fontSize = 18.sp,
                    color = Color.Gray
                )
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2E2E2E))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.width(30.dp)
                    )
                    Text(
                        text = "Team",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "GP",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.width(35.dp)
                    )
                    Text(
                        text = "W",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.width(35.dp)
                    )
                    Text(
                        text = "D",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.width(35.dp)
                    )
                    Text(
                        text = "L",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.width(35.dp)
                    )
                    Text(
                        text = "GF:GA",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.width(50.dp)
                    )
                    Text(
                        text = "Pts",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(40.dp)
                    )
                }
            }
            
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(standings) { index, teamStats ->
                    StandingsRow(
                        position = index + 1,
                        teamStats = teamStats
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E2E2E))
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "Legend:",
                    fontSize = 14.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "GP - games played, W - wins, D - draws, L - losses",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = "GF:GA - goals for:goals against, Pts - points",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
        
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Back", fontSize = 20.sp)
        }
    }
}

@Composable
fun StandingsRow(
    position: Int,
    teamStats: SeasonTeamStats
) {
    val context = LocalContext.current
    val textColor = getContrastColorStandings(teamStats.team.colorPrimary)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(teamStats.team.colorPrimary).copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = position.toString(),
                fontSize = 16.sp,
                color = textColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(30.dp)
            )
            
            val logoId = remember(teamStats.team.id) {
                context.resources.getIdentifier(teamStats.team.logoResName, "drawable", context.packageName)
            }
            
            if (logoId != 0) {
                Image(
                    painter = painterResource(id = logoId),
                    contentDescription = "${teamStats.team.name} logo",
                    modifier = Modifier.size(32.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color(teamStats.team.colorSecondary),
                            MaterialTheme.shapes.small
                        )
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = teamStats.team.name,
                fontSize = 16.sp,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
            
            Text(
                text = teamStats.gamesPlayed.toString(),
                fontSize = 14.sp,
                color = textColor,
                modifier = Modifier.width(35.dp)
            )
            Text(
                text = teamStats.wins.toString(),
                fontSize = 14.sp,
                color = textColor,
                modifier = Modifier.width(35.dp)
            )
            Text(
                text = teamStats.draws.toString(),
                fontSize = 14.sp,
                color = textColor,
                modifier = Modifier.width(35.dp)
            )
            Text(
                text = teamStats.losses.toString(),
                fontSize = 14.sp,
                color = textColor,
                modifier = Modifier.width(35.dp)
            )
            Text(
                text = "${teamStats.goalsFor}:${teamStats.goalsAgainst}",
                fontSize = 14.sp,
                color = textColor,
                modifier = Modifier.width(50.dp)
            )
            Text(
                text = teamStats.points.toString(),
                fontSize = 16.sp,
                color = textColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(40.dp)
            )
        }
    }
}

private fun getContrastColorStandings(colorLong: Long): Color {
    val color = Color(colorLong)
    val red = color.red * 255
    val green = color.green * 255
    val blue = color.blue * 255
    val brightness = (red * 0.299 + green * 0.587 + blue * 0.114)
    return if (brightness > 186) Color.Black else Color.White
}

