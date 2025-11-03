package com.apps.hockeysimulator.opdbed.screens

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HockeyScreen(pageAddress: String) {
    val context = LocalContext.current
    var isPageLoading by remember { mutableStateOf(true) }
    var hasPageLoaded by remember { mutableStateOf(false) }
    var browserView: WebView? by remember { mutableStateOf(null) }
    
    BackHandler(enabled = true) {
        browserView?.let { view ->
            if (view.canGoBack()) {
                view.goBack()
            }
        }
    }
    
    DisposableEffect(Unit) {
        val activity = context as? ComponentActivity
        
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    browserView = this
                    
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.setSupportZoom(true)
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    settings.allowFileAccess = true
                    settings.javaScriptCanOpenWindowsAutomatically = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, pageLink: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, pageLink, favicon)
                            if (!hasPageLoaded) {
                                isPageLoading = true
                            }
                        }
                        
                        override fun onPageFinished(view: WebView?, pageLink: String?) {
                            super.onPageFinished(view, pageLink)
                            hasPageLoaded = true
                            isPageLoading = false
                        }
                        
                        override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                            return false
                        }
                    }
                    
                    webChromeClient = WebChromeClient()
                    
                    loadUrl(pageAddress)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        
        if (isPageLoading && !hasPageLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }
}

