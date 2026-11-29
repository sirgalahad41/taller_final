package com.tunombre.holocron

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.tunombre.holocron.ui.navigation.HolocronNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HolocronTheme { HolocronNavHost() }
        }
    }
}

@Composable
private fun HolocronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFFFD54F),
            secondary = Color(0xFF80CBC4),
            background = Color(0xFF10131A),
            surface = Color(0xFF1B202B)
        ),
        content = content
    )
}
