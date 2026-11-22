
package com.aistudybuddy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.aistudybuddy.app.screens.splash.SplashScreen
import com.aistudybuddy.app.ui.theme.AIStudyBuddyTheme
import com.aistudybuddy.app.screens.auth.LoginScreen
import com.aistudybuddy.app.screens.history.HistoryScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.aistudybuddy.app.screens.workspace.AIWorkspaceScreen
import com.aistudybuddy.app.navigation.AppNavigation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
WindowCompat.setDecorFitsSystemWindows(window, false)

val controller = WindowCompat.getInsetsController(
    window,
    window.decorView
)

controller.hide(
    WindowInsetsCompat.Type.systemBars()
)

controller.systemBarsBehavior =
    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
  setContent {
    AIStudyBuddyTheme {
        AppNavigation()
    }
}
    }
}
