
package com.aistudybuddy.app.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudybuddy.app.ui.theme.AppColors

@Composable
fun LoadingIndicator() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(38.dp),
            color = AppColors.Primary,
            strokeWidth = 4.dp
        )

        Text(
            text = "Loading...",
            fontSize = 14.sp,
            color = AppColors.TextPrimary
        )
    }
}
