package com.apps.hockeysimulator.opdbed.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val preferences: SharedPreferences = 
        context.getSharedPreferences("hockey_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_PAGE_LINK = "page_link"
    }
    
    fun saveAuthToken(token: String) {
        preferences.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }
    
    fun getAuthToken(): String? {
        return preferences.getString(KEY_AUTH_TOKEN, null)
    }
    
    fun savePageLink(link: String) {
        preferences.edit().putString(KEY_PAGE_LINK, link).apply()
    }
    
    fun getPageLink(): String? {
        return preferences.getString(KEY_PAGE_LINK, null)
    }
    
    fun hasAuthToken(): Boolean {
        return !getAuthToken().isNullOrEmpty()
    }
    
    fun clearAll() {
        preferences.edit().clear().apply()
    }
}


