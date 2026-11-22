package com.aistudybuddy.app.screens.workspace

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

private val Purple = Color(0xFF5426D9)
private val PageBg = Color(0xFFF7F3FF)
private val Dark = Color(0xFF211B3D)
private val Muted = Color(0xFF77728F)

@Composable
fun AIWorkspaceScreen(
    initialTab: String = "tutor",
    onBackClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onTryAgainClick: () -> Unit = {}
) {
    var selectedTab by remember {
    mutableStateOf(
        when (initialTab) {
            "summarizer" -> "Summarizer"
            "quiz" -> "Quiz Generator"
            else -> "AI Tutor"
        }
    )
}
    var question by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("Class 10") }
    var selectedSubject by remember { mutableStateOf("Mathematics") }
    var response by remember {
        mutableStateOf(
            "Newton's First Law states that an object at rest stays at rest..."
        )
    }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp)
    ) {

        // Header
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                fontSize = 32.sp,
                color = Dark,
                modifier = Modifier
                    .size(38.dp)
                    .clickable { onBackClick() },
                textAlign = TextAlign.Center
            )

            Text(
                text = "AI Workspace",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Dark,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Text(
                text = "👑",
                fontSize = 25.sp,
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(14.dp))

        // Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            BigWorkspaceTab(
                title = "AI Tutor",
                icon = "🎓",
                selected = selectedTab == "AI Tutor",
                modifier = Modifier.weight(1f)
            ) {
                selectedTab = "AI Tutor"
            }

            BigWorkspaceTab(
                title = "Summarizer",
                icon = "▤",
                selected = selectedTab == "Summarizer",
                modifier = Modifier.weight(1f)
            ) {
                selectedTab = "Summarizer"
            }

            BigWorkspaceTab(
                title = "Quiz Generator",
                icon = "🏆",
                selected = selectedTab == "Quiz Generator",
                modifier = Modifier.weight(1f)
            ) {
                selectedTab = "Quiz Generator"
            }
        }

        Spacer(Modifier.height(16.dp))

        // Greeting
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE5D9FF)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🤖",
                    fontSize = 35.sp
                )
            }

            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(23.dp))
                    .background(Color(0xFFEDE5FF))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Hi! Ask me anything\nabout your studies! 🌟",
                    fontSize = 17.sp,
                    lineHeight = 23.sp,
                    color = Dark
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Question input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                placeholder = {
                    Text(
                        "Type your question...",
                        fontSize = 18.sp,
                        color = Muted,
                        maxLines = 1
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 18.sp,
                    color = Dark
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple,
                    unfocusedBorderColor = Color(0xFFDCD1F6),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(Purple)
                    .clickable {
                        if (question.isNotBlank()) {
                            response = "Your question: ${question.trim()}"
                            question = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "➤",
                    fontSize = 23.sp,
                    color = Color.White
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // AI Response
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(23.dp))
                .background(Color(0xFFEAF0FF))
                .border(
                    1.5.dp,
                    Color(0xFFD7E2FA),
                    RoundedCornerShape(23.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                         .size(11.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF24B875))
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "AI Response (On-Device AI)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF258A5B)
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = response,
                fontSize = 17.sp,
                lineHeight = 23.sp,
                color = Dark,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color.White)
                        .clickable { }
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Copy",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Muted
                    )
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                         .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color.White)
                        .clickable { saved = !saved },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (saved) "🔖" else "♧",
                        fontSize = 21.sp,
                        color = Purple
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Class and subject heading
        Text(
            text = "📌 Class & Subject Selection",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(Modifier.height(9.dp))

        // Dropdowns
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BigWorkspaceDropdown(
                value = selectedClass,
                options = listOf(
                    "Class 9",
                    "Class 10",
                    "Class 11",
                    "Class 12"
                ),
                modifier = Modifier.weight(1f)
            ) {
                selectedClass = it
            }

            BigWorkspaceDropdown(
                value = selectedSubject,
                options = listOf(
                    "Mathematics",
                    "Physics",
                    "Chemistry",
                    "Biology",
                    "Computer"
                ),
                modifier = Modifier.weight(1.15f)
            ) {
                selectedSubject = it
            }
        }

        Spacer(Modifier.height(14.dp))

        // Bottom actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BigWorkspaceButton(
                text = "Save Response",
                icon = "↓",
                modifier = Modifier.weight(1f),
                onClick = onSaveClick
            )

            BigWorkspaceButton(
                text = "Try Again",
                icon = "⟳",
                modifier = Modifier.weight(1f),
                onClick = onTryAgainClick
            )
        }

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun BigWorkspaceTab(
    title: String,
    icon: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(70.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(
                if (selected) Purple else Color(0xFFF0ECFA)
            )
            .border(
                1.5.dp,
                if (selected) Purple else Color(0xFFE2DAF4),
                RoundedCornerShape(21.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = icon,
            fontSize = 23.sp,
            color = if (selected) Color.White else Muted
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = title,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else Dark,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun BigWorkspaceDropdown(
    value: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(Color.White)
                .border(
                    1.5.dp,
                    Color(0xFFE0D7F4),
                    RoundedCornerShape(17.dp)
                )
                .clickable { expanded = true }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                fontSize = 14.sp,
                color = Dark,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "⌄",
                fontSize = 21.sp,
                color = Muted
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            fontSize = 16.sp
                        )
                    },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BigWorkspaceButton(
    text: String,
    icon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(Color(0xFFE9DFFF))
            .border(
                1.5.dp,
                Color(0xFFDDD0FA),
                RoundedCornerShape(21.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Purple
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Purple,
            maxLines = 1
        )
    }
}
