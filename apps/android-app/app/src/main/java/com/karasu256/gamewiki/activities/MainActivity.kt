package com.karasu256.gamewiki.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.karasu256.gamewiki.navigation.CrossfadeTransitions
import com.karasu256.gamewiki.navigation.DetailController
import com.karasu256.gamewiki.screens.CharacterDetailScreen
import com.karasu256.gamewiki.screens.CharacterEditScreen
import com.karasu256.gamewiki.theme.DarkColorScheme
import com.karasu256.gamewiki.theme.LightColorScheme
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.generated.NavGraphs
import com.ramcosta.composedestinations.navigation.dependency

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme,
            ) {
                val detailController = remember { DetailController() }
                Box(modifier = Modifier.fillMaxSize()) {
                    DestinationsNavHost(
                        navGraph = NavGraphs.root,
                        navController = rememberNavController(),
                        defaultTransitions = CrossfadeTransitions,
                        dependenciesContainerBuilder = { dependency(detailController) },
                        modifier = Modifier.fillMaxSize(),
                    )
                    detailController.selection?.let { selection ->
                        CharacterDetailScreen(
                            character = selection.character,
                            attribute = selection.attribute,
                            onClose = detailController::close,
                            onEdit = detailController::edit,
                            edited = detailController.edited,
                        )
                    }
                    detailController.editing?.let { draft ->
                        CharacterEditScreen(
                            draft = draft,
                            onSaved = detailController::saved,
                            onClose = detailController::closeEdit,
                        )
                    }
                }
            }
        }
    }
}
