package com.karasu256.gamewiki.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.karasu256.gamewiki.navigation.CrossfadeTransitions
import com.karasu256.gamewiki.theme.DarkColorScheme
import com.karasu256.gamewiki.theme.LightColorScheme
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.generated.NavGraphs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme,
            ) {
                DestinationsNavHost(
                    navGraph = NavGraphs.root,
                    navController = rememberNavController(),
                    defaultTransitions = CrossfadeTransitions,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
