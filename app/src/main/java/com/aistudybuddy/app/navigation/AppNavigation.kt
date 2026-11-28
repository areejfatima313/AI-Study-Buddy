
package com.aistudybuddy.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import kotlinx.coroutines.delay

import com.google.firebase.auth.FirebaseAuth

import com.aistudybuddy.app.screens.splash.SplashScreen
import com.aistudybuddy.app.screens.auth.LoginScreen
import com.aistudybuddy.app.screens.auth.SignupScreen
import com.aistudybuddy.app.screens.home.HomeScreen
import com.aistudybuddy.app.screens.history.HistoryScreen
import com.aistudybuddy.app.screens.tutor.AITutorScreen
import com.aistudybuddy.app.screens.summarizer.SummarizerScreen
import com.aistudybuddy.app.screens.quiz.QuizGeneratorScreen


object AppRoutes {

    const val Splash = "splash"
    const val Login = "login"
    const val Signup = "signup"
    const val Home = "home"
    const val History = "history"
    const val Workspace = "workspace/{feature}"
    const val Summarizer = "summarizer"
    const val Quiz = "quiz"

    fun workspace(feature: String): String {
        return "workspace/$feature"
    }
}


@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar =
        currentRoute == AppRoutes.Home ||
        currentRoute == AppRoutes.History ||
        currentRoute == AppRoutes.Workspace ||
        currentRoute == AppRoutes.Summarizer ||
        currentRoute == AppRoutes.Quiz

    val purple = Color(0xFF5426D9)
    val darkPurple = Color(0xFF281078)
    val lavender = Color(0xFFEDE5FA)

    Scaffold(

        bottomBar = {

            if (showBottomBar) {

                NavigationBar(
                    containerColor = Color.White,
                    contentColor = darkPurple
                ) {

                    // HOME
                    NavigationBarItem(

                        selected = currentRoute == AppRoutes.Home,

                        onClick = {

                            navController.navigate(AppRoutes.Home) {

                                popUpTo(AppRoutes.Home) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },

                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = "Home"
                            )
                        },

                        label = {
                            Text("Home")
                        },

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = purple,
                            selectedTextColor = purple,
                            indicatorColor = lavender,
                            unselectedIconColor = darkPurple,
                            unselectedTextColor = darkPurple
                        )
                    )


                    // HISTORY
                    NavigationBarItem(

                        selected = currentRoute == AppRoutes.History,

                        onClick = {

                            navController.navigate(AppRoutes.History) {

                                popUpTo(AppRoutes.Home) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },

                        icon = {
                            Icon(
                                imageVector = Icons.Filled.DateRange,
                                contentDescription = "History"
                            )
                        },

                        label = {
                            Text("History")
                        },

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = purple,
                            selectedTextColor = purple,
                            indicatorColor = lavender,
                            unselectedIconColor = darkPurple,
                            unselectedTextColor = darkPurple
                        )
                    )


                    // AI WORKSPACE
                    NavigationBarItem(

                        selected =
                            currentRoute == AppRoutes.Workspace ||
                            currentRoute == AppRoutes.Summarizer ||
                            currentRoute == AppRoutes.Quiz,

                        onClick = {

                            navController.navigate(
                                AppRoutes.workspace("tutor")
                            ) {

                                popUpTo(AppRoutes.Home) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },

                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "AI Workspace"
                            )
                        },

                        label = {
                            Text("AI Workspace")
                        },

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = purple,
                            selectedTextColor = purple,
                            indicatorColor = lavender,
                            unselectedIconColor = darkPurple,
                            unselectedTextColor = darkPurple
                        )
                    )
                }
            }
        }

    ) { innerPadding ->

        NavHost(

            navController = navController,

            startDestination = AppRoutes.Splash,

            modifier = Modifier.padding(innerPadding)

        ) {

            // SPLASH SCREEN WITH AUTO LOGIN
            composable(AppRoutes.Splash) {

                LaunchedEffect(Unit) {

                    delay(1800)

                    val currentUser =
                        FirebaseAuth.getInstance().currentUser

                    val destination =
                        if (currentUser != null) {
                            AppRoutes.Home
                        } else {
                            AppRoutes.Login
                        }

                    navController.navigate(destination) {

                        popUpTo(AppRoutes.Splash) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }

                SplashScreen()
            }


            // LOGIN SCREEN
            composable(AppRoutes.Login) {

                LoginScreen(

                    onLoginSuccess = {

                        navController.navigate(AppRoutes.Home) {

                            popUpTo(AppRoutes.Login) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    },

                    onSignupClick = {

                        navController.navigate(AppRoutes.Signup)
                    }
                )
            }


            // SIGNUP SCREEN
            composable(AppRoutes.Signup) {

                SignupScreen(

                    onSignupSuccess = {

                        navController.navigate(AppRoutes.Home) {

                            popUpTo(AppRoutes.Signup) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    },

                    onLoginClick = {

                        navController.popBackStack()
                    }
                )
            }


            // HOME SCREEN WITH LOGOUT
            composable(AppRoutes.Home) {

                HomeScreen(

                    onOpenWorkspace = { feature ->

                        when (feature) {

                            "summarizer" -> {
                                navController.navigate(AppRoutes.Summarizer)
                            }

                            "quiz" -> {
                                navController.navigate(AppRoutes.Quiz)
                            }

                            else -> {
                                navController.navigate(
                                    AppRoutes.workspace(feature)
                                )
                            }
                        }
                    },

                    onHistoryClick = {

                        navController.navigate(AppRoutes.History) {

                            launchSingleTop = true
                        }
                    },

                    // FIREBASE LOGOUT
                    onLogoutClick = {

                        FirebaseAuth.getInstance().signOut()

                        navController.navigate(AppRoutes.Login) {

                            popUpTo(0) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }


            // HISTORY SCREEN
            composable(AppRoutes.History) {

                HistoryScreen(

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onHistoryClick = {

                        navController.navigate(
                            AppRoutes.workspace("tutor")
                        )
                    }
                )
            }


            // AI TUTOR WORKSPACE
            composable(

                route = AppRoutes.Workspace,

                arguments = listOf(

                    navArgument("feature") {

                        type = NavType.StringType
                        defaultValue = "tutor"
                    }
                )

            ) { backStackEntry ->

                val feature = backStackEntry.arguments
                    ?.getString("feature") ?: "tutor"

                AITutorScreen(

                    initialTab = feature,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onSummarizerClick = {

                        navController.navigate(AppRoutes.Summarizer) {

                            popUpTo(AppRoutes.Workspace) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    },

                    onQuizClick = {

                        navController.navigate(AppRoutes.Quiz) {

                            popUpTo(AppRoutes.Workspace) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }


            // NOTES SUMMARIZER
            composable(AppRoutes.Summarizer) {

                SummarizerScreen(

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onTutorClick = {

                        navController.navigate(
                            AppRoutes.workspace("tutor")
                        ) {

                            popUpTo(AppRoutes.Summarizer) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    },

                    onQuizClick = {

                        navController.navigate(AppRoutes.Quiz) {

                            popUpTo(AppRoutes.Summarizer) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }


            // QUIZ GENERATOR
            composable(AppRoutes.Quiz) {

                QuizGeneratorScreen(

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onTutorClick = {

                        navController.navigate(
                            AppRoutes.workspace("tutor")
                        ) {

                            popUpTo(AppRoutes.Quiz) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    },

                    onSummarizerClick = {

                        navController.navigate(AppRoutes.Summarizer) {

                            popUpTo(AppRoutes.Quiz) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
