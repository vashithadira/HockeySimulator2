package com.apps.hockeysimulator.opdbed.utils

import com.apps.hockeysimulator.opdbed.R

fun getTeamLogoResource(teamId: Int): Int {
    return when (teamId) {
        1 -> R.drawable.ic_launcher_foreground
        2 -> R.drawable.ic_launcher_foreground
        3 -> R.drawable.ic_launcher_foreground
        4 -> R.drawable.ic_launcher_foreground
        5 -> R.drawable.ic_launcher_foreground
        6 -> R.drawable.ic_launcher_foreground
        7 -> R.drawable.ic_launcher_foreground
        8 -> R.drawable.ic_launcher_foreground
        else -> R.drawable.ic_launcher_foreground
    }
}

