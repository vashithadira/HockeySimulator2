package com.apps.hockeysimulator.opdbed.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apps.hockeysimulator.opdbed.data.League
import com.apps.hockeysimulator.opdbed.data.Team
import com.apps.hockeysimulator.opdbed.data.availableLeagues
import com.apps.hockeysimulator.opdbed.data.availableTeams

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamSelectionScreen(
    onTeamsSelected: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedLeague by remember { mutableStateOf(availableLeagues.first()) }
    var selectedHomeTeam by remember { mutableStateOf<Team?>(null) }
    var selectedAwayTeam by remember { mutableStateOf<Team?>(null) }
    var expanded by remember { mutableStateOf(false) }
    
    val filteredTeams = remember(selectedLeague) {
        availableTeams.filter { it.leagueId == selectedLeague.id }
    }
    
    LaunchedEffect(selectedLeague) {
        selectedHomeTeam = null
        selectedAwayTeam = null
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Select Teams",
            style = MaterialTheme.typography.headlineMedium,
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
        
        Text(
            text = "Home Team:",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(filteredTeams) { team ->
                TeamItem(
                    team = team,
                    isSelected = selectedHomeTeam?.id == team.id,
                    isDisabled = selectedAwayTeam?.id == team.id,
                    onClick = { selectedHomeTeam = team }
                )
            }
        }
        
        Divider(modifier = Modifier.padding(vertical = 16.dp))
        
        Text(
            text = "Away Team:",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(filteredTeams) { team ->
                TeamItem(
                    team = team,
                    isSelected = selectedAwayTeam?.id == team.id,
                    isDisabled = selectedHomeTeam?.id == team.id,
                    onClick = { selectedAwayTeam = team }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(1f)
            ) {
                Text("Back")
            }
            
            Button(
                onClick = {
                    if (selectedHomeTeam != null && selectedAwayTeam != null) {
                        onTeamsSelected(selectedHomeTeam!!.id, selectedAwayTeam!!.id)
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = selectedHomeTeam != null && selectedAwayTeam != null
            ) {
                Text("Start Simulation")
            }
        }
    }
}

@Composable
fun TeamItem(
    team: Team,
    isSelected: Boolean,
    isDisabled: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val backgroundColor = if (isDisabled) {
        Color.Gray.copy(alpha = 0.3f)
    } else {
        Color(team.colorPrimary)
    }
    
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }
    
    val textColor = if (isDisabled) {
        Color.White
    } else {
        getContrastColor(team.colorPrimary)
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(60.dp)
            .border(3.dp, borderColor, MaterialTheme.shapes.medium)
            .background(backgroundColor, MaterialTheme.shapes.medium)
            .clickable(enabled = !isDisabled) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val logoId = remember(team.id) {
            context.resources.getIdentifier(team.logoResName, "drawable", context.packageName)
        }
        
        if (logoId != 0) {
            Image(
                painter = painterResource(id = logoId),
                contentDescription = "${team.name} logo",
                modifier = Modifier.size(40.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(team.colorSecondary), MaterialTheme.shapes.small)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = team.name,
            fontSize = 18.sp,
            color = textColor
        )
    }
}

private fun getContrastColor(colorLong: Long): Color {
    val color = Color(colorLong)
    val red = color.red * 255
    val green = color.green * 255
    val blue = color.blue * 255
    val brightness = (red * 0.299 + green * 0.587 + blue * 0.114)
    return if (brightness > 186) Color.Black else Color.White
}

