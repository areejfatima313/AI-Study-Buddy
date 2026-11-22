package com.aistudybuddy.app.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.aistudybuddy.app.screens.splash.SplashScreen
import com.aistudybuddy.app.screens.auth.LoginScreen
import com.aistudybuddy.app.screens.home.HomeScreen
import com.aistudybuddy.app.screens.history.HistoryScreen
import com.aistudybuddy.app.screens.workspace.AIWorkspaceScreen
import kotlinx.coroutines.delay

object AppRoutes {
    const val Splash = "splash"
    const val Login = "login"
    const val Home = "home"
    const val History = "history"
    const val Workspace = "workspace/{feature}"

    fun workspace(feature: String): String {
        return "workspace/$feature"
    }
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Splash
    ) {

        // Splash
        composable(AppRoutes.Splash) {

            LaunchedEffect(Unit) {
                delay(1800)

                navController.navigate(AppRoutes.Login) {
                    popUpTo(AppRoutes.Splash) {
                        inclusive = true
                    }
                }
            }

            SplashScreen()
        }

        // Login / Signup
        composable(AppRoutes.Login) {

            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(AppRoutes.Home) {
                        popUpTo(AppRoutes.Login) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Home
        composable(AppRoutes.Home) {

            HomeScreen(
                onOpenWorkspace = { feature ->
                    navController.navigate(
                        AppRoutes.workspace(feature)
                    )
                },
                onHistoryClick = {
                    navController.navigate(AppRoutes.History)
                }
            )
        }

        // History
        composable(AppRoutes.History) {

            HistoryScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onHistoryClick = { title ->
                    navController.navigate(
                        AppRoutes.workspace("AI Tutor")
                    )
                }
            )
        }

        // AI Workspace
        composable(
            route = AppRoutes.Workspace,
            arguments = listOf(
                navArgument("feature") {
                    type = NavType.StringType
                    defaultValue = "AI Tutor"
                }
            )
        ) { backStackEntry ->

            val feature = backStackEntry.arguments
                ?.getString("feature") ?: "AI Tutor"

            AIWorkspaceScreen(
                initialTab = feature,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}