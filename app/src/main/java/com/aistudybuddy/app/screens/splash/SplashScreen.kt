
package com.aistudybuddy.app.screens.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import com.aistudybuddy.app.R
import com.aistudybuddy.app.components.WaveBackground
import com.aistudybuddy.app.components.LoadingIndicator
import com.aistudybuddy.app.ui.theme.AppColors

@Composable
fun SplashScreen() {

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        WaveBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Robot Image
            Image(
                painter = painterResource(
                    id = R.drawable.study_buddy_robot
                ),
                contentDescription = "AI Study Buddy Robot",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(260.dp)
            )

            // App Title
            Text(
                text = "AI Study\nBuddy",
                fontSize = 38.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.DarkPurple,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Subtitle
            Text(
                text = "Learn Smarter,\nNot Harder ✨",
                fontSize = 17.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.Medium,
                color = AppColors.TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Loading Indicator
            LoadingIndicator()
        }
    }
}
