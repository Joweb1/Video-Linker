package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.EmbedViewModel
import com.example.ui.VideoEmbedScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      val systemInDarkTheme = isSystemInDarkTheme()
      val viewModel: EmbedViewModel = viewModel()
      
      // Initialize with device's system theme preference
      viewModel.initTheme(systemInDarkTheme)
      
      val isDarkTheme by viewModel.isDarkTheme.collectAsState()
      
      // Dynamic edge-to-edge styling for status bar and icons
      DisposableEffect(isDarkTheme) {
        enableEdgeToEdge(
            statusBarStyle = if (isDarkTheme) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
            }
        )
        onDispose {}
      }

      MyApplicationTheme(darkTheme = isDarkTheme) {
        VideoEmbedScreen(
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}
