
package com.aistudybuddy.app.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.layout.ContentScale
import com.aistudybuddy.app.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

private val HomePurple = Color(0xFF5426D9)
private val HomePageBg = Color(0xFFF5F0FF)

private data class HomeActivity(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val iconBg: Color,
    val createdAt: Long
)

@Composable
fun HomeScreen(
    onOpenWorkspace: (String) -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {

    val uid = FirebaseAuth.getInstance().currentUser?.uid

    var recentActivities by remember {
        mutableStateOf<List<HomeActivity>>(emptyList())
    }

    var isLoadingHistory by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(uid) {

        recentActivities = emptyList()

        if (uid == null) {
            isLoadingHistory = false
            return@LaunchedEffect
        }

        isLoadingHistory = true

        val db = FirebaseFirestore.getInstance()
        val activities = mutableListOf<HomeActivity>()

        var completedRequests = 0

        fun updateActivities() {

            recentActivities = activities
                .sortedByDescending { it.createdAt }
                .take(5)

            completedRequests++

            if (completedRequests == 3) {
                isLoadingHistory = false
            }
        }

        // AI Tutor History
        db.collection("users")
            .document(uid)
            .collection("tutorChats")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { result ->

                result.documents.forEach { document ->

                    val question = document.getString("question")
                        ?: "Previous question"

                    val timestamp = document.getTimestamp("createdAt")

                    activities.add(
                        HomeActivity(
                            emoji = "📘",
                            title = "AI Tutor",
                            subtitle = question.take(45),
                            iconBg = Color(0xFFE7DFFF),
                            createdAt = timestamp?.toDate()?.time ?: 0L
                        )
                    )
                }

                updateActivities()
            }
            .addOnFailureListener {
                updateActivities()
            }

        // Notes Summarizer History
        db.collection("users")
            .document(uid)
            .collection("summaries")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { result ->

                result.documents.forEach { document ->

                    val notes = document.getString("notes")
                        ?: "Notes saved"

                    val timestamp = document.getTimestamp("createdAt")

                    activities.add(
                        HomeActivity(
                            emoji = "📝",
                            title = "Notes Summary",
                            subtitle = notes.take(45),
                            iconBg = Color(0xFFDDF6E9),
                            createdAt = timestamp?.toDate()?.time ?: 0L
                        )
                    )
                }

                updateActivities()
            }
            .addOnFailureListener {
                updateActivities()
            }

        // Quiz History
        db.collection("users")
            .document(uid)
            .collection("quizResults")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { result ->

                result.documents.forEach { document ->

                    val topic = document.getString("topic") ?: "Quiz"
                    val score = document.getLong("score") ?: 0
                    val total = document.getLong("totalQuestions") ?: 0
                    val percentage = document.getLong("percentage") ?: 0
                    val timestamp = document.getTimestamp("createdAt")

                    activities.add(
                        HomeActivity(
                            emoji = "🏆",
                            title = "Quiz: $topic",
                            subtitle = "Score: $score/$total • $percentage%",
                            iconBg = Color(0xFFFFE5E1),
                            createdAt = timestamp?.toDate()?.time ?: 0L
                        )
                    )
                }

                updateActivities()
            }
            .addOnFailureListener {
                updateActivities()
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HomePageBg)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
        ) {

            Spacer(Modifier.height(28.dp))

            HomeEntrance(delay = 0) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            "Welcome back,",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF17152D)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                "Areej!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF17152D)
                            )

                            Spacer(Modifier.width(6.dp))

                            Text(
                                "👋",
                                fontSize = 19.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { },
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            "🔔",
                            fontSize = 21.sp
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 7.dp, end = 7.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF4968))
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            HomeEntrance(delay = 100) {
                StudyBuddyBanner()
            }

            Spacer(Modifier.height(18.dp))

            HomeEntrance(delay = 180) {

                Text(
                    "Quick Access",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF17152D)
                )
            }

            Spacer(Modifier.height(10.dp))

            HomeEntrance(delay = 240) {

                QuickAccessCard(
                    emoji = "📘",
                    title = "AI Tutor",
                    subtitle = "Ask anything",
                    cardColor = Color(0xFFE5DDFD),
                    iconBg = Color(0xFFB9C9FF),
                    arrowColor = Color(0xFF7752D8),
                    onClick = {
                        onOpenWorkspace("tutor")
                    }
                )
            }

            Spacer(Modifier.height(8.dp))

            HomeEntrance(delay = 310) {

                QuickAccessCard(
                    emoji = "📝",
                    title = "Notes Summarizer",
                    subtitle = "Summarize your notes",
                    cardColor = Color(0xFFDDF6E9),
                    iconBg = Color(0xFFBDEBCF),
                    arrowColor = Color(0xFF269B63),
                    onClick = {
                        onOpenWorkspace("summarizer")
                    }
                )
            }

            Spacer(Modifier.height(8.dp))

            HomeEntrance(delay = 380) {

                QuickAccessCard(
                    emoji = "🏆",
                    title = "Quiz Generator",
                    subtitle = "Generate MCQs",
                    cardColor = Color(0xFFFFE5E1),
                    iconBg = Color(0xFFFFC9BD),
                    arrowColor = Color(0xFFE17B69),
                    onClick = {
                        onOpenWorkspace("quiz")
                    }
                )
            }

            Spacer(Modifier.height(18.dp))

            HomeEntrance(delay = 450) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Recent Activity",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF17152D),
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        "View All  ›",
                        color = HomePurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            onHistoryClick()
                        }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (isLoadingHistory) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = HomePurple,
                        modifier = Modifier.size(25.dp),
                        strokeWidth = 2.dp
                    )
                }

            } else if (recentActivities.isEmpty()) {

                Text(
                    text = "No recent activity yet.",
                    fontSize = 12.sp,
                    color = Color(0xFF6E6988),
                    modifier = Modifier.padding(vertical = 12.dp)
                )

            } else {

                recentActivities.forEachIndexed { index, activity ->

                    HomeEntrance(delay = 520 + (index * 70)) {

                        RecentActivityCard(
                            emoji = activity.emoji,
                            title = activity.title,
                            subtitle = activity.subtitle,
                            iconBg = activity.iconBg
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }

            // LOGOUT BUTTON
            Spacer(Modifier.height(20.dp))

           Button(
    onClick = onLogoutClick,
    modifier = Modifier
        .width(130.dp)
        .height(45.dp),
    colors = ButtonDefaults.buttonColors(
        containerColor = Color(0xFFEAEAEA),
        contentColor = Color(0xFFD93636)
    ),
    shape = RoundedCornerShape(14.dp)
) {
    Text(
        text = "Logout",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFD93636)
    )
}

            Spacer(Modifier.height(24.dp))
        }
    }
}


@Composable
private fun StudyBuddyBanner() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF7A4BF0),
                        Color(0xFF5122D6),
                        Color(0xFF3615A9)
                    )
                )
            )
    ) {

        Box(
            modifier = Modifier
                .size(115.dp)
                .offset(x = 118.dp, y = (-42).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f))
        )

        Box(
            modifier = Modifier
                .size(90.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 25.dp, y = 25.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        )

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 14.dp)
                .fillMaxWidth(0.62f)
        ) {

            Text(
                "AI Study Buddy",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(4.dp))

            Text(
                "Your Smart Learning\nAssistant",
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = Color.White.copy(alpha = 0.92f)
            )
        }

        Text(
            "✦",
            color = Color.White,
            fontSize = 18.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(start = 65.dp, top = 18.dp)
        )

        Text(
            "✧",
            color = Color.White,
            fontSize = 17.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 12.dp, top = 15.dp)
        )

        Image(
            painter = painterResource(
                R.drawable.study_buddy_robot_books
            ),
            contentDescription = "Study Buddy robot with books",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(112.dp)
                .height(124.dp)
                .offset(x = 3.dp, y = 8.dp),
            contentScale = ContentScale.Fit
        )
    }
}


@Composable
private fun QuickAccessCard(
    emoji: String,
    title: String,
    subtitle: String,
    cardColor: Color,
    iconBg: Color,
    arrowColor: Color,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(cardColor)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {

            Text(
                emoji,
                fontSize = 27.sp
            )
        }

        Spacer(Modifier.width(11.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202039)
            )

            Text(
                subtitle,
                fontSize = 11.sp,
                color = Color(0xFF45415E)
            )
        }

        Box(
            modifier = Modifier
                .size(23.dp)
                .border(
                    width = 1.5.dp,
                    color = arrowColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "›",
                color = arrowColor,
                fontSize = 19.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}


@Composable
private fun RecentActivityCard(
    emoji: String,
    title: String,
    subtitle: String,
    iconBg: Color
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .border(
                1.dp,
                Color(0xFFE9E2FA),
                RoundedCornerShape(13.dp)
            )
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(31.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {

            Text(
                emoji,
                fontSize = 17.sp
            )
        }

        Spacer(Modifier.width(9.dp))

        Column {

            Text(
                title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF24213D)
            )

            Text(
                subtitle,
                fontSize = 9.sp,
                color = Color(0xFF6E6988)
            )
        }
    }
}


@Composable
private fun HomeEntrance(
    delay: Int,
    content: @Composable () -> Unit
) {

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(
            animationSpec = tween(
                durationMillis = 450,
                delayMillis = delay,
                easing = FastOutSlowInEasing
            )
        ) + slideInVertically(
            initialOffsetY = { it / 6 },
            animationSpec = tween(
                durationMillis = 450,
                delayMillis = delay,
                easing = FastOutSlowInEasing
            )
        )
    ) {

        content()
    }
}
