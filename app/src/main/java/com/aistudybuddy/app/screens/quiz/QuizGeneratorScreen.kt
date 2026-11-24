package com.aistudybuddy.app.screens.quiz

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudybuddy.app.R
import com.aistudybuddy.app.screens.workspace.WorkspaceTabsRow
import com.aistudybuddy.app.screens.workspace.WsMuted
import com.aistudybuddy.app.screens.workspace.WsNavy
import com.aistudybuddy.app.screens.workspace.WsPageBackground
import com.aistudybuddy.app.screens.workspace.WsPurple

private val MainGradient = Brush.horizontalGradient(listOf(Color(0xFF965EE3), Color(0xFF5D29BB)))

@Composable
fun QuizGeneratorScreen(
    onBackClick: () -> Unit = {},
    onTutorClick: () -> Unit = {},
    onSummarizerClick: () -> Unit = {},
    onGenerateClick: (topic: String, questionCount: Int, className: String, subject: String) -> Unit =
        { _, _, _, _ -> }
) {
    var topic by remember { mutableStateOf("Python Basics") }
    var questionCount by remember { mutableStateOf("5") }
    var selectedClass by remember { mutableStateOf("BCS (1st Sem)") }
    var selectedSubject by remember { mutableStateOf("Programming") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WsPageBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {

        Spacer(Modifier.height(10.dp))

        // ---------- Top bar ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = WsNavy,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = "Quiz Generator",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = WsNavy,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Text(
                text = "🏆",
                fontSize = 30.sp,
                modifier = Modifier.width(40.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(10.dp))

        // ---------- Tabs ----------
        WorkspaceTabsRow(
            selected = "Quiz",
            onTutorClick = onTutorClick,
            onSummarizerClick = onSummarizerClick,
            onQuizClick = { }
        )

        Spacer(Modifier.height(10.dp))

        // ---------- Illustration (add drawable: quiz_illustration) ----------
        Image(
            painter = painterResource(id = R.drawable.quiz_illustration),
            contentDescription = "Quiz illustration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = "Generate a Quiz",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = WsNavy,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Enter a topic and choose number of questions",
            fontSize = 15.sp,
            color = WsNavy,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        Spacer(Modifier.height(14.dp))

        // ---------- Topic ----------
        Text(
            text = "Topic",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = WsNavy
        )

        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            placeholder = {
                Text("Enter a topic...", fontSize = 16.sp, color = WsMuted)
            },
            textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, color = WsNavy),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WsPurple,
                unfocusedBorderColor = Color(0xFFDCD1F6),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(Modifier.height(14.dp))

        // ---------- Number of Questions ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Number of Questions",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = WsNavy,
                maxLines = 1,
                modifier = Modifier.weight(1.1f)
            )

            QuizDropdown(
                value = questionCount,
                options = listOf("5", "10", "15", "20"),
                icon = Icons.Default.KeyboardArrowDown,
                iconSize = 24,
                fontSize = 16,
                modifier = Modifier.weight(0.9f)
            ) { questionCount = it }
        }

        Spacer(Modifier.height(12.dp))

        // ---------- Class & Subject ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuizDropdown(
                prefix = "Class: ",
                value = selectedClass,
                options = listOf("BCS (1st Sem)", "BCS (2nd Sem)", "BCS (3rd Sem)", "BCS (4th Sem)"),
                icon = Icons.Default.ArrowDropDown,
                iconSize = 28,
                fontSize = 14,
                modifier = Modifier.weight(1f)
            ) { selectedClass = it }

            QuizDropdown(
                prefix = "Subject: ",
                value = selectedSubject,
                options = listOf("Programming", "Mathematics", "Physics", "Database", "English"),
                icon = Icons.Default.ArrowDropDown,
                iconSize = 28,
                fontSize = 14,
                modifier = Modifier.weight(1.08f)
            ) { selectedSubject = it }
        }

        Spacer(Modifier.height(16.dp))

        // ---------- Generate Quiz ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = WsPurple, spotColor = WsPurple)
                .clip(RoundedCornerShape(18.dp))
                .background(MainGradient)
                .clickable {
                    onGenerateClick(
                        topic.trim(),
                        questionCount.toIntOrNull() ?: 5,
                        selectedClass,
                        selectedSubject
                    )
                },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoFixHigh,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Generate Quiz",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(14.dp))

        // ---------- Tip card ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFF4E9FD))
                .border(1.5.dp, Color(0xFFE3D4F8), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "💡", fontSize = 34.sp)

            Spacer(Modifier.width(12.dp))

            Text(
                text = "Test your knowledge with\nAI-generated MCQs!",
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = WsNavy
            )
        }

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun QuizDropdown(
    value: String,
    options: List<String>,
    icon: ImageVector,
    iconSize: Int,
    fontSize: Int,
    modifier: Modifier = Modifier,
    prefix: String = "",
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(1.5.dp, Color(0xFFDCD1F6), RoundedCornerShape(16.dp))
                .clickable { expanded = true }
                .padding(start = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = prefix + value,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Medium,
                color = WsNavy,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = WsNavy,
                modifier = Modifier.size(iconSize.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 16.sp) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}