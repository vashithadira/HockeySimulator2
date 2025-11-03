package com.apps.hockeysimulator.opdbed.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class ServerApiManager {
    
    data class ServerResponse(
        val token: String?,
        val link: String?,
        val hasDelimiter: Boolean
    )
    
    suspend fun makeServerRequest(
        osVersion: String,
        language: String,
        region: String,
        deviceModel: String,
        batteryStatus: String,
        batteryLevel: Float
    ): ServerResponse = withContext(Dispatchers.IO) {
        try {
            val formattedBatteryLevel = if (batteryLevel == 1.0f) {
                "1"
            } else {
                batteryLevel.toString()
            }
            
            val baseLink = "https://wallen-eatery.space/a-vdm-4/server.php"
            val params = "p=Jh675eYuunk85" +
                    "&os=$osVersion" +
                    "&lng=$language" +
                    "&loc=$region" +
                    "&devicemodel=$deviceModel" +
                    "&bs=$batteryStatus" +
                    "&bl=$formattedBatteryLevel"
            
            val requestLink = "$baseLink?$params"
            val connection = URL(requestLink).openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            
            val responseCode = connection.responseCode
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()
                
                parseResponse(response)
            } else {
                ServerResponse(null, null, false)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ServerResponse(null, null, false)
        }
    }
    
    private fun parseResponse(response: String): ServerResponse {
        return if (response.contains("#")) {
            val parts = response.split("#", limit = 2)
            val token = parts.getOrNull(0)?.trim() ?: ""
            val link = parts.getOrNull(1)?.trim() ?: ""
            ServerResponse(token, link, true)
        } else {
            ServerResponse(null, null, false)
        }
    }
}


