
package com.aistudybuddy.app.screens.history

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Purple = Color(0xFF5426D9)
private val Bg = Color(0xFFF7F3FF)
private val Dark = Color(0xFF17152D)

private data class HistoryEntry(
    val title: String,
    val date: String,
    val createdAt: Long
)

@Composable
fun HistoryScreen(
    onBackClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onHistoryClick: (String) -> Unit = {}
) {
    val historyItems = remember { mutableStateListOf<HistoryEntry>() }
    var isLoading by remember { mutableStateOf(true) }

    val uid = FirebaseAuth.getInstance().currentUser?.uid

    LaunchedEffect(uid) {
        historyItems.clear()

        if (uid == null) {
            isLoading = false
            return@LaunchedEffect
        }

        isLoading = true

        val db = FirebaseFirestore.getInstance()
        val activities = mutableListOf<HistoryEntry>()
        var completedRequests = 0

        fun requestCompleted() {
            completedRequests++

            if (completedRequests == 3) {
                historyItems.clear()
                historyItems.addAll(
                    activities.sortedByDescending { it.createdAt }
                )
                isLoading = false
            }
        }

        // 1. AI Tutor History
        db.collection("users")
            .document(uid)
            .collection("tutorChats")
            .get()
            .addOnSuccessListener { result: QuerySnapshot ->

                result.documents.forEach { document ->
                    val question = document.getString("question")
                        ?: "AI Tutor Conversation"

                    // New documents: createdAtMillis
                    // Old documents: createdAt fallback
                    val timestamp =
                        document.getLong("createdAtMillis")
                            ?: document.getTimestamp("createdAt")
                                ?.toDate()?.time
                            ?: 0L

                    activities.add(
                        HistoryEntry(
                            title = question,
                            date = "AI Tutor • ${formatHistoryDate(timestamp)}",
                            createdAt = timestamp
                        )
                    )
                }

                requestCompleted()
            }
            .addOnFailureListener {
                requestCompleted()
            }

        // 2. Notes Summarizer History
        db.collection("users")
            .document(uid)
            .collection("summaries")
            .get()
            .addOnSuccessListener { result ->

                result.documents.forEach { document ->
                    val timestamp = document.getTimestamp("createdAt")
                        ?.toDate()?.time ?: 0L

                    activities.add(
                        HistoryEntry(
                            title = "Notes Summary",
                            date = "Summarizer • ${formatHistoryDate(timestamp)}",
                            createdAt = timestamp
                        )
                    )
                }

                requestCompleted()
            }
            .addOnFailureListener {
                requestCompleted()
            }

        // 3. Quiz History
        db.collection("users")
            .document(uid)
            .collection("quizResults")
            .get()
            .addOnSuccessListener { result ->

                result.documents.forEach { document ->
                    val topic = document.getString("topic")
                        ?: "Quiz"

                    val score = document.getLong("score") ?: 0
                    val total = document.getLong("totalQuestions") ?: 0

                    val timestamp = document.getTimestamp("createdAt")
                        ?.toDate()?.time ?: 0L

                    activities.add(
                        HistoryEntry(
                            title = "$topic Quiz",
                            date = "Quiz • Score: $score/$total • ${formatHistoryDate(timestamp)}",
                            createdAt = timestamp
                        )
                    )
                }

                requestCompleted()
            }
            .addOnFailureListener {
                requestCompleted()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
    ) {

        Spacer(Modifier.height(22.dp))

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    fontSize = 34.sp,
                    color = Dark
                )
            }

            Text(
                text = "Chat History",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Dark,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clickable { onDeleteClick() },
                contentAlignment = Alignment.Center
            ) {
                TrashIcon()
            }
        }

        // History List
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 17.dp)
        ) {

            Spacer(Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Purple
                        )
                    }
                }

                historyItems.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No history available yet.",
                            fontSize = 15.sp,
                            color = Color(0xFF77728F),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    historyItems.forEachIndexed { index, item ->

                        HistoryItem(
                            title = item.title,
                            date = item.date,
                            onClick = {
                                onHistoryClick(item.title)
                            }
                        )

                        if (index != historyItems.lastIndex) {
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

private fun formatHistoryDate(timestamp: Long): String {
    if (timestamp == 0L) return "Date unavailable"

    val date = Date(timestamp)

    val today = SimpleDateFormat(
        "yyyyMMdd",
        Locale.getDefault()
    ).format(Date())

    val itemDate = SimpleDateFormat(
        "yyyyMMdd",
        Locale.getDefault()
    ).format(date)

    val time = SimpleDateFormat(
        "hh:mm a",
        Locale.getDefault()
    ).format(date)

    return when {
        today == itemDate -> "Today • $time"

        itemDate == SimpleDateFormat(
            "yyyyMMdd",
            Locale.getDefault()
        ).format(Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)) ->
            "Yesterday • $time"

        else -> SimpleDateFormat(
            "MMM dd, yyyy • hh:mm a",
            Locale.getDefault()
        ).format(date)
    }
}

@Composable
private fun HistoryItem(
    title: String,
    date: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .border(
                width = 1.dp,
                color = Color(0xFFE5D9FF),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFE9DFFF)),
            contentAlignment = Alignment.Center
        ) {
            ChatBubbleIcon()
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Dark,
                maxLines = 1
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = date,
                fontSize = 14.sp,
                color = Color(0xFF77728F),
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "›",
                fontSize = 29.sp,
                color = Purple,
                lineHeight = 29.sp
            )
        }
    }
}

@Composable
private fun TrashIcon() {
    Canvas(
        modifier = Modifier.size(24.dp)
    ) {
        val stroke = 1.7.dp.toPx()

        drawLine(
            Purple,
            androidx.compose.ui.geometry.Offset(
                size.width * 0.20f,
                size.height * 0.25f
            ),
            androidx.compose.ui.geometry.Offset(
                size.width * 0.80f,
                size.height * 0.25f
            ),
            strokeWidth = stroke
        )

        drawLine(
            Purple,
            androidx.compose.ui.geometry.Offset(
                size.width * 0.40f,
                size.height * 0.15f
            ),
            androidx.compose.ui.geometry.Offset(
                size.width * 0.60f,
                size.height * 0.15f
            ),
            strokeWidth = stroke
        )

        drawLine(
            Purple,
            androidx.compose.ui.geometry.Offset(
                size.width * 0.40f,
                size.height * 0.15f
            ),
            androidx.compose.ui.geometry.Offset(
                size.width * 0.40f,
                size.height * 0.25f
            ),
            strokeWidth = stroke
        )

        drawLine(
            Purple,
            androidx.compose.ui.geometry.Offset(
                size.width * 0.60f,
                size.height * 0.15f
            ),
            androidx.compose.ui.geometry.Offset(
                size.width * 0.60f,
                size.height * 0.25f
            ),
            strokeWidth = stroke
        )

        val bin = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.30f)
            lineTo(size.width * 0.34f, size.height * 0.82f)
            quadraticTo(
                size.width * 0.50f,
                size.height * 0.90f,
                size.width * 0.66f,
                size.height * 0.82f
            )
            lineTo(size.width * 0.72f, size.height * 0.30f)
        }

        drawPath(
            path = bin,
            color = Purple,
            style = Stroke(width = stroke)
        )

        listOf(0.44f, 0.56f).forEach { x ->
            drawLine(
                Purple,
                androidx.compose.ui.geometry.Offset(
                    size.width * x,
                    size.height * 0.40f
                ),
                androidx.compose.ui.geometry.Offset(
                    size.width * x,
                    size.height * 0.72f
                ),
                strokeWidth = stroke
            )
        }
    }
}

@Composable
private fun ChatBubbleIcon() {
    Canvas(
        modifier = Modifier.size(34.dp)
    ) {
        val bubble = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.12f)

            cubicTo(
                size.width * 0.08f,
                size.height * 0.12f,
                size.width * 0.05f,
                size.height * 0.22f,
                size.width * 0.05f,
                size.height * 0.34f
            )

            lineTo(size.width * 0.05f, size.height * 0.62f)

            cubicTo(
                size.width * 0.05f,
                size.height * 0.78f,
                size.width * 0.15f,
                size.height * 0.84f,
                size.width * 0.30f,
                size.height * 0.84f
            )

            lineTo(size.width * 0.25f, size.height * 0.98f)
            lineTo(size.width * 0.48f, size.height * 0.83f)
            lineTo(size.width * 0.72f, size.height * 0.83f)

            cubicTo(
                size.width * 0.90f,
                size.height * 0.83f,
                size.width * 0.95f,
                size.height * 0.72f,
                size.width * 0.95f,
                size.height * 0.58f
            )

            lineTo(size.width * 0.95f, size.height * 0.34f)

            cubicTo(
                size.width * 0.95f,
                size.height * 0.20f,
                size.width * 0.85f,
                size.height * 0.12f,
                size.width * 0.70f,
                size.height * 0.12f
            )

            close()
        }

        drawPath(
            path = bubble,
            color = Purple
        )

        drawCircle(
            color = Color.White,
            radius = size.width * 0.09f,
            center = androidx.compose.ui.geometry.Offset(
                size.width * 0.36f,
                size.height * 0.48f
            )
        )

        drawCircle(
            color = Color.White,
            radius = size.width * 0.09f,
            center = androidx.compose.ui.geometry.Offset(
                size.width * 0.64f,
                size.height * 0.48f
            )
        )
    }
}
