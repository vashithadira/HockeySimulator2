package com.apps.hockeysimulator.opdbed.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apps.hockeysimulator.opdbed.data.MatchRepository
import com.apps.hockeysimulator.opdbed.viewmodel.SimulationViewModel

@Composable
fun MatchResultScreen(
    matchRepository: MatchRepository,
    viewModel: SimulationViewModel = viewModel(),
    onMainMenu: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val state by viewModel.state.collectAsState()
    val homeStats = state.homeStats
    val awayStats = state.awayStats
    
    LaunchedEffect(Unit) {
        matchRepository.saveMatch(viewModel.getMatch())
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Match Finished",
            fontSize = 32.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E2E2E))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = state.homeTeam?.name ?: "",
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    state.homeTeam?.let { team ->
                        val logoId = remember(team.id) {
                            context.resources.getIdentifier(team.logoResName, "drawable", context.packageName)
                        }
                        
                        if (logoId != 0) {
                            Image(
                                painter = painterResource(id = logoId),
                                contentDescription = "${team.name} logo",
                                modifier = Modifier.size(60.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(
                                        Color(team.colorPrimary),
                                        MaterialTheme.shapes.small
                                    )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.homeScore.toString(),
                        fontSize = 56.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Text(
                    text = ":",
                    fontSize = 56.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = state.awayTeam?.name ?: "",
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    state.awayTeam?.let { team ->
                        val logoId = remember(team.id) {
                            context.resources.getIdentifier(team.logoResName, "drawable", context.packageName)
                        }
                        
                        if (logoId != 0) {
                            Image(
                                painter = painterResource(id = logoId),
                                contentDescription = "${team.name} logo",
                                modifier = Modifier.size(60.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(
                                        Color(team.colorPrimary),
                                        MaterialTheme.shapes.small
                                    )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.awayScore.toString(),
                        fontSize = 56.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        if (homeStats != null && awayStats != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2E2E2E))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Statistics",
                        fontSize = 22.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.homeTeam?.name ?: "",
                            fontSize = 16.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Text(
                            text = state.awayTeam?.name ?: "",
                            fontSize = 16.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    StatBarRow(
                        leftTotal = homeStats.totalGoals,
                        leftP1 = 0,
                        leftP2 = 0,
                        leftP3 = 0,
                        label = "Goals",
                        rightP1 = 0,
                        rightP2 = 0,
                        rightP3 = 0,
                        rightTotal = awayStats.totalGoals,
                        leftColor = Color(state.homeTeam?.colorPrimary ?: 0xFF3498DB),
                        rightColor = Color(state.awayTeam?.colorPrimary ?: 0xFFE74C3C)
                    )
                    
                    StatBarRow(
                        leftTotal = homeStats.getTotalShots(),
                        leftP1 = homeStats.period1.shotsOnGoal,
                        leftP2 = homeStats.period2.shotsOnGoal,
                        leftP3 = homeStats.period3.shotsOnGoal,
                        label = "Shots on Goal",
                        rightP1 = awayStats.period1.shotsOnGoal,
                        rightP2 = awayStats.period2.shotsOnGoal,
                        rightP3 = awayStats.period3.shotsOnGoal,
                        rightTotal = awayStats.getTotalShots(),
                        leftColor = Color(state.homeTeam?.colorPrimary ?: 0xFF3498DB),
                        rightColor = Color(state.awayTeam?.colorPrimary ?: 0xFFE74C3C)
                    )
                    
                    StatBarRow(
                        leftTotal = homeStats.getTotalFaceoffs(),
                        leftP1 = homeStats.period1.faceoffWins,
                        leftP2 = homeStats.period2.faceoffWins,
                        leftP3 = homeStats.period3.faceoffWins,
                        label = "Faceoffs",
                        rightP1 = awayStats.period1.faceoffWins,
                        rightP2 = awayStats.period2.faceoffWins,
                        rightP3 = awayStats.period3.faceoffWins,
                        rightTotal = awayStats.getTotalFaceoffs(),
                        leftColor = Color(state.homeTeam?.colorPrimary ?: 0xFF3498DB),
                        rightColor = Color(state.awayTeam?.colorPrimary ?: 0xFFE74C3C)
                    )
                    
                    StatBarRow(
                        leftTotal = homeStats.getTotalSaves(),
                        leftP1 = homeStats.period1.saves,
                        leftP2 = homeStats.period2.saves,
                        leftP3 = homeStats.period3.saves,
                        label = "Saves",
                        rightP1 = awayStats.period1.saves,
                        rightP2 = awayStats.period2.saves,
                        rightP3 = awayStats.period3.saves,
                        rightTotal = awayStats.getTotalSaves(),
                        leftColor = Color(state.homeTeam?.colorPrimary ?: 0xFF3498DB),
                        rightColor = Color(state.awayTeam?.colorPrimary ?: 0xFFE74C3C)
                    )
                    
                    StatBarRow(
                        leftTotal = homeStats.getTotalPenalties(),
                        leftP1 = homeStats.period1.penalties,
                        leftP2 = homeStats.period2.penalties,
                        leftP3 = homeStats.period3.penalties,
                        label = "Penalties",
                        rightP1 = awayStats.period1.penalties,
                        rightP2 = awayStats.period2.penalties,
                        rightP3 = awayStats.period3.penalties,
                        rightTotal = awayStats.getTotalPenalties(),
                        leftColor = Color(state.homeTeam?.colorPrimary ?: 0xFF3498DB),
                        rightColor = Color(state.awayTeam?.colorPrimary ?: 0xFFE74C3C)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onMainMenu,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Main Menu", fontSize = 20.sp)
        }
    }
}

@Composable
fun StatBarRow(
    leftTotal: Int,
    leftP1: Int,
    leftP2: Int,
    leftP3: Int,
    label: String,
    rightP1: Int,
    rightP2: Int,
    rightP3: Int,
    rightTotal: Int,
    leftColor: Color,
    rightColor: Color
) {
    val showPeriodBreakdown = leftP1 + leftP2 + leftP3 + rightP1 + rightP2 + rightP3 > 0
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$leftTotal",
                fontSize = 18.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(50.dp)
            )
            
            if (showPeriodBreakdown) {
                Text(
                    text = "$leftP1-$leftP2-$leftP3",
                    fontSize = 14.sp,
                    color = Color.LightGray,
                    modifier = Modifier.width(80.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                Spacer(modifier = Modifier.width(80.dp))
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            if (showPeriodBreakdown) {
                Text(
                    text = "$rightP1-$rightP2-$rightP3",
                    fontSize = 14.sp,
                    color = Color.LightGray,
                    modifier = Modifier.width(80.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                Spacer(modifier = Modifier.width(80.dp))
            }
            
            Text(
                text = "$rightTotal",
                fontSize = 18.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(50.dp),
                textAlign = TextAlign.End
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        val total = leftTotal + rightTotal
        val leftFraction = if (total > 0) leftTotal.toFloat() / total else 0f
        val rightFraction = if (total > 0) rightTotal.toFloat() / total else 0f
        val leftAlpha = if (leftTotal > 0) 1f else 0.25f
        val rightAlpha = if (rightTotal > 0) 1f else 0.25f
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (leftFraction > 0f || total == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (total == 0) 1f else leftFraction)
                            .fillMaxHeight()
                            .background(leftColor.copy(alpha = leftAlpha), MaterialTheme.shapes.small)
                    )
                }
            }
            
            Text(
                text = label,
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier
                    .background(Color(0xFF1E1E1E))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                textAlign = TextAlign.Center
            )
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (rightFraction > 0f || total == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (total == 0) 1f else rightFraction)
                            .fillMaxHeight()
                            .background(rightColor.copy(alpha = rightAlpha), MaterialTheme.shapes.small)
                    )
                }
            }
        }
    }
}

