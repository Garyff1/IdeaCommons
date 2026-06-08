package com.ideacommons.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ideacommons.app.navigation.IdeaCommonsNavHost
import com.ideacommons.app.ui.theme.IdeaCommonsTheme

/**
 * Single-activity host for all Compose screens.
 * Edge-to-edge rendering with Material 3 theming.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IdeaCommonsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    IdeaCommonsNavHost()
                }
            }
        }
    }
}
