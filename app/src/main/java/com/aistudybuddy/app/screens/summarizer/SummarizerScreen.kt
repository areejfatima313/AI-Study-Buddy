
package com.aistudybuddy.app.screens.summarizer

import android.util.Log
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudybuddy.app.R
import com.aistudybuddy.app.screens.workspace.WorkspaceTabsRow
import com.aistudybuddy.app.screens.workspace.WsMuted
import com.aistudybuddy.app.screens.workspace.WsNavy
import com.aistudybuddy.app.screens.workspace.WsPageBackground
import com.aistudybuddy.app.screens.workspace.WsPurple
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

private val Green = Color(0xFF2BB673)
private val MainGradient = Brush.horizontalGradient(
    listOf(Color(0xFF955DE4), Color(0xFF6A2BD0))
)

private const val MAX_CHARS = 2000
private const val TAG = "SummarizerFirestore"

@Composable
fun SummarizerScreen(
    onBackClick: () -> Unit = {},
    onTutorClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onSaveClick: (List<String>) -> Unit = {}
) {
    var notes by remember { mutableStateOf("") }

    var keyPoints by remember {
        mutableStateOf(
            listOf(
                "OOP is a programming paradigm.",
                "It uses classes and objects.",
                "It helps in code reusability."
            )
        )
    }

    var saved by remember { mutableStateOf(false) }

    val clipboard = LocalClipboardManager.current

    // Firebase instances
    val firestore = remember {
        FirebaseFirestore.getInstance()
    }

    val userId = FirebaseAuth.getInstance().currentUser?.uid

    // Load latest saved summary from Firestore
    LaunchedEffect(userId) {

        if (userId == null) {
            Log.e(TAG, "User is not logged in.")
            return@LaunchedEffect
        }

        Log.d(TAG, "Loading saved summaries for user: $userId")

        firestore.collection("users")
            .document(userId)
            .collection("summaries")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->

                if (!documents.isEmpty) {

                    val latestSummary = documents.documents[0]

                    notes = latestSummary.getString("notes") ?: notes

                    val savedPoints = latestSummary.get("keyPoints") as? List<*>

                    if (savedPoints != null) {
                        val points = savedPoints.mapNotNull {
                            it as? String
                        }

                        if (points.isNotEmpty()) {
                            keyPoints = points
                        }
                    }

                    saved = true

                    Log.d(
                        TAG,
                        "Latest summary loaded: ${latestSummary.id}"
                    )

                } else {
                    Log.d(TAG, "No saved summaries found.")
                }
            }
            .addOnFailureListener { exception ->
                Log.e(
                    TAG,
                    "Failed to load summary: ${exception.message}",
                    exception
                )
            }
    }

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
                text = "Notes Summarizer",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = WsNavy,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .shadow(
                        3.dp,
                        RoundedCornerShape(10.dp),
                        ambientColor = WsPurple,
                        spotColor = WsPurple
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .background(MainGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // ---------- Tabs ----------
        WorkspaceTabsRow(
            selected = "Summarizer",
            onTutorClick = onTutorClick,
            onSummarizerClick = { },
            onQuizClick = onQuizClick
        )

        Spacer(Modifier.height(10.dp))

        // ---------- Illustration ----------
        Image(
            painter = painterResource(id = R.drawable.notes_illustration),
            contentDescription = "Notes illustration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = "Paste Your Notes",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = WsNavy,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Get a short and clear summary\nwith key points",
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = WsNavy,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        // ---------- Notes input ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(146.dp)
        ) {
            OutlinedTextField(
                value = notes,
                onValueChange = {
                    if (it.length <= MAX_CHARS) {
                        notes = it
                    }
                },
                placeholder = {
                    Text(
                        text = "Paste your notes here...",
                        fontSize = 15.sp,
                        color = WsMuted
                    )
                },
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(20.dp),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 15.sp,
                    color = WsNavy
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WsPurple,
                    unfocusedBorderColor = Color(0xFFDCD1F6),
                    focusedContainerColor = Color(0xFFFCFAFF),
                    unfocusedContainerColor = Color(0xFFFCFAFF)
                )
            )

            Text(
                text = "${notes.length}/$MAX_CHARS",
                fontSize = 13.sp,
                color = WsMuted,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 12.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        // ---------- Generate Summary ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .shadow(
                    6.dp,
                    RoundedCornerShape(18.dp),
                    ambientColor = WsPurple,
                    spotColor = WsPurple
                )
                .clip(RoundedCornerShape(18.dp))
                .background(MainGradient)
                .clickable {

                    if (notes.isNotBlank()) {

                        // Current demo summarizer logic
                        val points = notes
                            .split(Regex("(?<=[.!?])\\s+|\\n+"))
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .take(3)

                        if (points.isNotEmpty()) {
                            keyPoints = points
                        }

                        saved = false

                        Log.d(TAG, "Summary generated.")
                    }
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
                text = "Generate Summary",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(16.dp))

        // ---------- Summary Result card ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFF1EAFC))
                .border(
                    1.5.dp,
                    Color(0xFFDCD2F2),
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Summary Result:",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = WsNavy,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFDDF6E8))
                        .border(
                            1.dp,
                            Color(0xFFBFE9D0),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "On-Device AI",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1F6B45)
                    )

                    Spacer(Modifier.width(6.dp))

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Green,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Key Points:",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = WsNavy
            )

            Spacer(Modifier.height(10.dp))

            keyPoints.forEach { point ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Green,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = point,
                        fontSize = 16.sp,
                        lineHeight = 21.sp,
                        color = WsNavy
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ---------- Copy / Save Summary ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SummaryActionButton(
                text = "Copy",
                icon = Icons.Outlined.ContentCopy,
                modifier = Modifier.weight(1f)
            ) {
                clipboard.setText(
                    AnnotatedString(
                        keyPoints.joinToString("\n") { "• $it" }
                    )
                )
            }

            SummaryActionButton(
                text = "Save Summary",
                icon = if (saved) {
                    Icons.Default.Bookmark
                } else {
                    Icons.Outlined.BookmarkBorder
                },
                modifier = Modifier.weight(1.2f)
            ) {

                if (notes.isBlank()) {

                    Log.e(TAG, "Cannot save: Notes are empty.")

                } else if (userId == null) {

                    Log.e(TAG, "Cannot save: User is not logged in.")

                } else {

                    Log.d(TAG, "Saving summary to Firestore...")

                    val summaryData = hashMapOf(
                        "notes" to notes,
                        "keyPoints" to keyPoints,
                        "createdAt" to FieldValue.serverTimestamp()
                    )

                    firestore.collection("users")
                        .document(userId)
                        .collection("summaries")
                        .add(summaryData)
                        .addOnSuccessListener { document ->

                            saved = true

                            Log.d(
                                TAG,
                                "Summary saved successfully. Document ID: ${document.id}"
                            )

                            onSaveClick(keyPoints)
                        }
                        .addOnFailureListener { exception ->

                            saved = false

                            Log.e(
                                TAG,
                                "Summary save failed: ${exception.message}",
                                exception
                            )
                        }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun SummaryActionButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF6EFFF))
            .border(
                1.5.dp,
                Color(0xFFD9CBF7),
                RoundedCornerShape(18.dp)
            )
            .clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = WsNavy,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = WsNavy,
            maxLines = 1
        )
    }
}
