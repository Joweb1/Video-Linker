package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFFF472B6), // Light Pink/Rose accent
    secondary = Color(0xFFD946EF), // Fuchsia / Purple accent
    tertiary = Color(0xFFEC4899), // Hot Pink
    background = Color(0xFF03010C),
    surface = Color(0xFF0F0B26),
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.White
  )

private val LightColorScheme =
  lightColorScheme(
    primary = Color(0xFFDB2777), // Deep Pink 600 accent
    secondary = Color(0xFF9333EA), // Purple 600 accent
    tertiary = Color(0xFFBE185D), // Rose 700 accent
    background = Color(0xFFFAFAFA),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled by default to keep our vibrant design intact
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
