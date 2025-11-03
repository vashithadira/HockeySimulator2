package com.apps.hockeysimulator.opdbed.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apps.hockeysimulator.opdbed.viewmodel.SimulationViewModel

@Composable
fun PeriodBreakScreen(
    viewModel: SimulationViewModel = viewModel(),
    onContinue: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val homeStats = state.homeStats
    val awayStats = state.awayStats
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${when(state.currentPeriod) { 1 -> "1st"; 2 -> "2nd"; else -> "3rd" }} Period Break",
            fontSize = 28.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = state.homeTeam?.name ?: "",
                    fontSize = 20.sp,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                
                Spacer(modifier = Modifier.width(80.dp))
                
                Text(
                    text = state.awayTeam?.name ?: "",
                    fontSize = 20.sp,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.homeScore.toString(),
                    fontSize = 48.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = "  :  ",
                    fontSize = 48.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = state.awayScore.toString(),
                    fontSize = 48.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Divider(color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
        
        Text(
            text = "${when(state.currentPeriod) { 1 -> "1st"; 2 -> "2nd"; else -> "3rd" }} Period Statistics",
            fontSize = 22.sp,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        if (homeStats != null && awayStats != null) {
            val periodStats = when(state.currentPeriod) {
                1 -> Pair(homeStats.period1, awayStats.period1)
                2 -> Pair(homeStats.period2, awayStats.period2)
                else -> Pair(homeStats.period3, awayStats.period3)
            }
            StatRow("Shots on Goal", periodStats.first.shotsOnGoal, periodStats.second.shotsOnGoal)
            StatRow("Saves", periodStats.first.saves, periodStats.second.saves)
            StatRow("Faceoffs", periodStats.first.faceoffWins, periodStats.second.faceoffWins)
            StatRow("Penalties", periodStats.first.penalties, periodStats.second.penalties)
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = {
                viewModel.continueToNextPeriod()
                onContinue()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Continue", fontSize = 20.sp)
        }
    }
}

@Composable
fun StatRow(label: String, homeStat: Int, awayStat: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = homeStat.toString(),
            fontSize = 18.sp,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        
        Text(
            text = label,
            fontSize = 16.sp,
            color = Color.LightGray,
            modifier = Modifier.weight(2f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        Text(
            text = awayStat.toString(),
            fontSize = 18.sp,
            color = Color.White,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

