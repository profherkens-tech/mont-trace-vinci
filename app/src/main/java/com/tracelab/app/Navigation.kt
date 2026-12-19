package com.tracelab.app

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tracelab.core.model.PieceType
import com.tracelab.features.academy.AcademyScreen
import com.tracelab.features.pieces.PieceMenuScreen
import com.tracelab.features.tracing.TracingScreen

@Composable
fun TracelabNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = "modes",
    ) {
        composable("modes") {
            ModeSelectionScreen(
                onModeSelected = { mode -> navController.navigate("home/$mode") },
            )
        }
        composable("home/{mode}") { entry ->
            val mode = entry.arguments?.getString("mode") ?: "STUDENT"
            PieceMenuScreen(
                mode = mode,
                onBack = { navController.navigate("modes") {
                    popUpTo("modes") { inclusive = false }
                    launchSingleTop = true
                } },
                onPieceSelected = { type -> navController.navigate("tracing/${type.name}") },
                onOpenAcademy = { navController.navigate("academy") },
            )
        }
        composable("tracing/{type}") { backStackEntry ->
            val type = runCatching {
                PieceType.valueOf(backStackEntry.arguments?.getString("type") ?: "")
            }.getOrDefault(PieceType.CONE_FRUSTUM)
            TracingScreen(type = type)
        }
        composable("academy") {
            AcademyScreen()
        }
    }
}
