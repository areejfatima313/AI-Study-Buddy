package com.aistudybuddy.app.screens.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Shared by AIWorkspaceScreen and SummarizerScreen (and the Quiz screen later)

internal val WsPurple = Color(0xFF6A3DE0)
internal val WsNavy = Color(0xFF2A2560)
internal val WsMuted = Color(0xFF77728F)

internal val WsPageBackground = Brush.verticalGradient(
    0f to Color(0xFFEEDDFD),
    0.17f to Color(0xFFF8F1FE),
    1f to Color(0xFFF9F2FE)
)

/** The AI Tutor / Summarizer / Quiz tabs shown under the header on every workspace screen. */
@Composable
internal fun WorkspaceTabsRow(
    selected: String, // "AI Tutor", "Summarizer" or "Quiz"
    onTutorClick: () -> Unit,
    onSummarizerClick: () -> Unit,
    onQuizClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WorkspaceTab("AI Tutor", selected == "AI Tutor", Modifier.weight(1.095f), onTutorClick)
        WorkspaceTab("Summarizer", selected == "Summarizer", Modifier.weight(1.162f), onSummarizerClick)
        WorkspaceTab("Quiz", selected == "Quiz", Modifier.weight(1f), onQuizClick)
    }
}

@Composable
private fun WorkspaceTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .height(40.dp)
            .shadow(
                elevation = if (selected) 8.dp else 3.dp,
                shape = shape,
                ambientColor = WsPurple.copy(alpha = if (selected) 0.45f else 0.18f),
                spotColor = WsPurple.copy(alpha = if (selected) 0.45f else 0.18f)
            )
            .clip(shape)
            .then(
                if (selected) Modifier.background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF9055E8), Color(0xFF5D24C2)),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                else Modifier
                    .background(Color(0xFFFCF7FF))
                    .border(
                        1.5.dp,
                        Brush.verticalGradient(listOf(Color.White, Color(0xFFE3D6FA))),
                        shape
                    )
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else WsNavy,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}