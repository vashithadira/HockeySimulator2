package com.apps.hockeysimulator.opdbed

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.apps.hockeysimulator.opdbed.data.MatchRepository
import com.apps.hockeysimulator.opdbed.navigation.Screen
import com.apps.hockeysimulator.opdbed.screens.*
import com.apps.hockeysimulator.opdbed.ui.theme.HockeySimulatorTheme
import com.apps.hockeysimulator.opdbed.utils.DeviceInfoManager
import com.apps.hockeysimulator.opdbed.utils.PreferencesManager
import com.apps.hockeysimulator.opdbed.utils.ServerApiManager
import com.apps.hockeysimulator.opdbed.viewmodel.SimulationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private lateinit var matchRepository: MatchRepository
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var deviceInfoManager: DeviceInfoManager
    private lateinit var serverApiManager: ServerApiManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        matchRepository = MatchRepository(applicationContext)
        preferencesManager = PreferencesManager(applicationContext)
        deviceInfoManager = DeviceInfoManager(applicationContext)
        serverApiManager = ServerApiManager()
        
        enableEdgeToEdge()
        hideSystemUI()
        
        setContent {
            HockeySimulatorTheme {
                HockeySimulatorApp(
                    matchRepository = matchRepository,
                    preferencesManager = preferencesManager,
                    deviceInfoManager = deviceInfoManager,
                    serverApiManager = serverApiManager
                )
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        hideSystemUI()
    }
    
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
    
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        hideSystemUI()
    }
    
    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
fun HockeySimulatorApp(
    matchRepository: MatchRepository,
    preferencesManager: PreferencesManager,
    deviceInfoManager: DeviceInfoManager,
    serverApiManager: ServerApiManager
) {
    val navController = rememberNavController()
    val simulationViewModel: SimulationViewModel = viewModel()
    var isInitialized by remember { mutableStateOf(false) }
    var startDestination by remember { mutableStateOf(Screen.MainMenu.route) }
    
    LaunchedEffect(Unit) {
        if (preferencesManager.hasAuthToken()) {
            startDestination = Screen.HockeyScreen.route
            isInitialized = true
        } else {
            withContext(Dispatchers.IO) {
                try {
                    val osVersion = deviceInfoManager.getOsVersion()
                    val language = deviceInfoManager.getLanguage()
                    val region = deviceInfoManager.getRegion()
                    val deviceModel = deviceInfoManager.getDeviceModel()
                    val batteryStatus = deviceInfoManager.getBatteryStatus()
                    val batteryLevel = deviceInfoManager.getBatteryLevel()
                    
                    val response = serverApiManager.makeServerRequest(
                        osVersion = osVersion,
                        language = language,
                        region = region,
                        deviceModel = deviceModel,
                        batteryStatus = batteryStatus,
                        batteryLevel = batteryLevel
                    )
                    
                    withContext(Dispatchers.Main) {
                        if (response.hasDelimiter && !response.token.isNullOrEmpty() && !response.link.isNullOrEmpty()) {
                            preferencesManager.saveAuthToken(response.token)
                            preferencesManager.savePageLink(response.link)
                            startDestination = Screen.HockeyScreen.route
                        }
                        isInitialized = true
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        isInitialized = true
                    }
                }
            }
        }
    }
    
    if (!isInitialized) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.MainMenu.route) {
            MainMenuScreen(
                onSimulateMatch = {
                    navController.navigate(Screen.TeamSelection.route)
                },
                onViewStandings = {
                    navController.navigate(Screen.Standings.route)
                },
                onResetData = {
                    matchRepository.clearAllData()
                }
            )
        }
        
        composable(Screen.TeamSelection.route) {
            TeamSelectionScreen(
                onTeamsSelected = { homeTeamId, awayTeamId ->
                    navController.navigate(Screen.Simulation.createRoute(homeTeamId, awayTeamId))
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.Simulation.route,
            arguments = listOf(
                navArgument("homeTeamId") { type = NavType.IntType },
                navArgument("awayTeamId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val homeTeamId = backStackEntry.arguments?.getInt("homeTeamId") ?: 0
            val awayTeamId = backStackEntry.arguments?.getInt("awayTeamId") ?: 0
            
            SimulationScreen(
                homeTeamId = homeTeamId,
                awayTeamId = awayTeamId,
                viewModel = simulationViewModel,
                onPeriodBreak = {
                    navController.navigate(Screen.PeriodBreak.route)
                },
                onMatchEnd = {
                    navController.navigate(Screen.MatchResult.route) {
                        popUpTo(Screen.MainMenu.route)
                    }
                }
            )
        }
        
        composable(Screen.PeriodBreak.route) {
            PeriodBreakScreen(
                viewModel = simulationViewModel,
                onContinue = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.MatchResult.route) {
            MatchResultScreen(
                matchRepository = matchRepository,
                viewModel = simulationViewModel,
                onMainMenu = {
                    navController.navigate(Screen.MainMenu.route) {
                        popUpTo(Screen.MainMenu.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Standings.route) {
            StandingsScreen(
                matchRepository = matchRepository,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.HockeyScreen.route) {
            val savedLink = preferencesManager.getPageLink()
            if (!savedLink.isNullOrEmpty()) {
                HockeyScreen(pageAddress = savedLink)
            }
        }
    }
}