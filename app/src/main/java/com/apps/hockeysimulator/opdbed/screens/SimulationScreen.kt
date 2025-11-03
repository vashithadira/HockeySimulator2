package com.apps.hockeysimulator.opdbed.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apps.hockeysimulator.opdbed.data.EventType
import com.apps.hockeysimulator.opdbed.data.availableTeams
import com.apps.hockeysimulator.opdbed.viewmodel.SimulationEvent
import com.apps.hockeysimulator.opdbed.viewmodel.SimulationViewModel

@Composable
fun SimulationScreen(
    homeTeamId: Int,
    awayTeamId: Int,
    viewModel: SimulationViewModel = viewModel(),
    onPeriodBreak: () -> Unit,
    onMatchEnd: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.initializeMatch(homeTeamId, awayTeamId)
    }
    
    LaunchedEffect(state.currentPeriod, state.isPeriodEnded) {
        if (!state.isPeriodEnded && !state.isRunning) {
            viewModel.startPeriod()
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                SimulationEvent.PeriodEnded -> onPeriodBreak()
                SimulationEvent.MatchFinished -> onMatchEnd()
            }
        }
    }
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        val context = LocalContext.current
        val rinkBgId = remember {
            context.resources.getIdentifier("hockey_rink_bg", "drawable", context.packageName)
        }
        
        if (rinkBgId != 0) {
            Image(
                painter = painterResource(id = rinkBgId),
                contentDescription = "Hockey rink",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2E7D32))
            )
        }
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(Color.Red)
                .align(Alignment.Center)
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                state.awayTeam?.let { team ->
                    TeamScoreCard(
                        team = team,
                        score = state.awayScore,
                        isTop = true,
                        modifier = Modifier.size(120.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Period ${state.currentPeriod}",
                        fontSize = 24.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                    val animatedGameTime by animateFloatAsState(
                        targetValue = state.gameTime.toFloat(),
                        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
                        label = "gameTimeAnim"
                    )
                    val minutes = animatedGameTime.toInt()
                    val seconds = ((animatedGameTime - minutes) * 60).toInt()
                    Text(
                        text = "%02d:%02d".format(minutes, seconds),
                        fontSize = 48.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                state.homeTeam?.let { team ->
                    TeamScoreCard(
                        team = team,
                        score = state.homeScore,
                        isTop = false,
                        modifier = Modifier.size(120.dp)
                    )
                }
            }
        }
        
        state.activeEvents.forEach { activeEvent ->
            key(activeEvent.id) {
                EventAnimation(
                    event = activeEvent.event,
                    homeTeamId = homeTeamId,
                    eventId = activeEvent.id,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun TeamScoreCard(
    team: com.apps.hockeysimulator.opdbed.data.Team,
    score: Int,
    isTop: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val teamColor = Color(team.colorPrimary)
    val textColor = getContrastColorFromColor(teamColor)
    
    Column(
        modifier = modifier
            .background(teamColor, MaterialTheme.shapes.medium)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val logoId = remember(team.id) {
            context.resources.getIdentifier(team.logoResName, "drawable", context.packageName)
        }
        
        if (logoId != 0) {
            Image(
                painter = painterResource(id = logoId),
                contentDescription = "${team.name} logo",
                modifier = Modifier.size(50.dp),
                contentScale = ContentScale.Fit
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = score.toString(),
            fontSize = 32.sp,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = team.name,
            fontSize = 14.sp,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

private fun getContrastColorFromColor(color: Color): Color {
    val red = color.red * 255
    val green = color.green * 255
    val blue = color.blue * 255
    val brightness = (red * 0.299 + green * 0.587 + blue * 0.114)
    return if (brightness > 186) Color.Black else Color.White
}

@Composable
fun EventAnimation(
    event: com.apps.hockeysimulator.opdbed.data.GameEvent,
    homeTeamId: Int,
    eventId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isHomeTeam = event.teamId == homeTeamId
    val targetOffsetY = if (isHomeTeam) -300f else 300f
    
    val infiniteTransition = rememberInfiniteTransition(label = "event_$eventId")
    
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = targetOffsetY,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offsetY"
    )
    
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha"
    )
    
    Box(
        modifier = modifier
            .offset(y = offsetY.dp)
            .alpha(alpha)
            .size(80.dp)
            .background(Color.Black.copy(alpha = 0.6f), MaterialTheme.shapes.large),
        contentAlignment = Alignment.Center
    ) {
        when (event.type) {
            EventType.GOAL -> {
                val puckId = remember {
                    context.resources.getIdentifier("puck_icon", "drawable", context.packageName)
                }
                if (puckId != 0) {
                    Image(
                        painter = painterResource(id = puckId),
                        contentDescription = "Puck",
                        modifier = Modifier.size(60.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFFFFD700), MaterialTheme.shapes.large),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "⚫", fontSize = 32.sp, color = Color.White)
                    }
                }
            }
            EventType.PENALTY -> {
                val warningId = remember {
                    context.resources.getIdentifier("warning_icon", "drawable", context.packageName)
                }
                if (warningId != 0) {
                    Image(
                        painter = painterResource(id = warningId),
                        contentDescription = "Penalty",
                        modifier = Modifier.size(60.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFFFF0000), MaterialTheme.shapes.large),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "!", fontSize = 32.sp, color = Color.White)
                    }
                }
            }
            EventType.SHOT_ON_GOAL -> {
                val targetId = remember {
                    context.resources.getIdentifier("target_icon", "drawable", context.packageName)
                }
                if (targetId != 0) {
                    Image(
                        painter = painterResource(id = targetId),
                        contentDescription = "Shot on goal",
                        modifier = Modifier.size(60.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFF00BFFF), MaterialTheme.shapes.large),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "↑", fontSize = 32.sp, color = Color.White)
                    }
                }
            }
            EventType.SAVE, EventType.FACEOFF_WIN -> {
                val eventColor = when (event.type) {
                    EventType.SAVE -> Color(0xFF32CD32)
                    EventType.FACEOFF_WIN -> Color(0xFF2196F3)
                    else -> Color.White
                }
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(eventColor, MaterialTheme.shapes.large),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (event.type) {
                            EventType.SAVE -> "✋"
                            EventType.FACEOFF_WIN -> "●"
                            else -> ""
                        },
                        fontSize = 32.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

