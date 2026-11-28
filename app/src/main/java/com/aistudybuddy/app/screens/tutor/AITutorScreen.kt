
package com.aistudybuddy.app.screens.tutor

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudybuddy.app.R
import com.aistudybuddy.app.screens.workspace.WorkspaceTabsRow
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

private const val TAG = "TutorFirestore"

private val Purple = Color(0xFF6A3DE0)
private val PurpleDark = Color(0xFF5B2BC9)
private val PurpleLight = Color(0xFF8456EE)
private val PageTop = Color(0xFFEEDDFD)
private val PageMid = Color(0xFFF8F1FE)
private val PageBottom = Color(0xFFF9F2FE)
private val Dark = Color(0xFF211B3D)
private val Navy = Color(0xFF2A2560)
private val Muted = Color(0xFF77728F)
private val ChipBg = Color(0xFFEFE6FF)
private val ChipBorder = Color(0xFFD3C2F7)

private val MainGradient =
    Brush.horizontalGradient(listOf(PurpleLight, PurpleDark))

@Composable
fun AITutorScreen(
    initialTab: String = "tutor",
    onBackClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onTryAgainClick: () -> Unit = {},
    onSummarizerClick: () -> Unit = {},
    onQuizClick: () -> Unit = {}
) {
    var question by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("BCS (1st Sem)") }
    var selectedSubject by remember { mutableStateOf("Programming") }

    var response by remember {
        mutableStateOf(
            "Kotlin is a modern programming language for Android development. " +
                "It is concise, safe and fully interoperable with Java."
        )
    }

    var saved by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val firestore = remember { FirebaseFirestore.getInstance() }
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    // Load latest saved chat from Firestore
    LaunchedEffect(userId) {
        Log.d(TAG, "Loading chats. UID: $userId")

        if (userId == null) {
            Log.e(TAG, "User is not logged in.")
            return@LaunchedEffect
        }

        firestore.collection("users")
            .document(userId)
            .collection("tutorChats")
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->

                Log.d(TAG, "Loaded documents: ${documents.size()}")

                if (!documents.isEmpty) {
                    val latestChat = documents.documents[0]

                    response = latestChat.getString("response")
                        ?: response

                    Log.d(TAG, "Latest chat loaded: ${latestChat.id}")
                } else {
                    Log.d(TAG, "No saved chats found.")
                }
            }
            .addOnFailureListener { exception ->
                Log.e(TAG, "Chat loading failed", exception)
            }
    }

    // Save question and response to Firestore
    fun askQuestion() {

        val currentQuestion = question.trim()

        if (currentQuestion.isEmpty()) {
            Log.w(TAG, "Question is empty.")
            return
        }

        if (isSaving) {
            Log.d(TAG, "A question is already being saved.")
            return
        }

        val currentUserId =
            FirebaseAuth.getInstance().currentUser?.uid

        Log.d(TAG, "Send button pressed.")
        Log.d(TAG, "Question: $currentQuestion")
        Log.d(TAG, "Current UID: $currentUserId")

        if (currentUserId == null) {
            Log.e(TAG, "Cannot save: No logged-in Firebase user.")

            Toast.makeText(
                context,
                "Please login first.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        isSaving = true

        // Demo response
        val generatedResponse = "Your question: $currentQuestion"

        response = generatedResponse

        // Current time in milliseconds
        val currentTimeMillis = System.currentTimeMillis()

        // Chat data with timestamps
        val chatData = hashMapOf(
            "question" to currentQuestion,
            "response" to generatedResponse,
            "class" to selectedClass,
            "subject" to selectedSubject,
            "createdAt" to FieldValue.serverTimestamp(),
            "createdAtMillis" to currentTimeMillis
        )

        Log.d(TAG, "Saving to users/$currentUserId/tutorChats")
        Log.d(TAG, "Created timestamp: $currentTimeMillis")

        firestore.collection("users")
            .document(currentUserId)
            .collection("tutorChats")
            .add(chatData)
            .addOnSuccessListener { documentReference ->

                Log.d(
                    TAG,
                    "SUCCESS: Chat saved. Document ID: ${documentReference.id}"
                )

                question = ""
                isSaving = false

                Toast.makeText(
                    context,
                    "Chat saved successfully!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { exception ->

                Log.e(
                    TAG,
                    "FAILED: Firestore chat save failed.",
                    exception
                )

                isSaving = false

                Toast.makeText(
                    context,
                    "Chat save failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to PageTop,
                    0.17f to PageMid,
                    1f to PageBottom
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = Navy,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = "AI Tutor",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Navy,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Image(
                painter = painterResource(id = R.drawable.robot_avatar),
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .shadow(
                        3.dp,
                        CircleShape,
                        ambientColor = Purple,
                        spotColor = Purple
                    )
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }

        Spacer(Modifier.height(10.dp))

        WorkspaceTabsRow(
            selected = "AI Tutor",
            onTutorClick = {},
            onSummarizerClick = onSummarizerClick,
            onQuizClick = onQuizClick
        )

        Spacer(Modifier.height(14.dp))

        Image(
            painter = painterResource(id = R.drawable.ai_tutor_illustration),
            contentDescription = "AI Tutor illustration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(146.dp)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Ask Your Question",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Dark,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Get instant, easy-to-understand\nanswers from AI",
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = Dark,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WorkspaceDropdown(
                icon = Icons.Default.School,
                label = "Class: ",
                value = selectedClass,
                options = listOf(
                    "BCS (1st Sem)",
                    "BCS (2nd Sem)",
                    "BCS (3rd Sem)",
                    "BCS (4th Sem)"
                ),
                modifier = Modifier.weight(1f)
            ) {
                selectedClass = it
            }

            WorkspaceDropdown(
                icon = Icons.Default.MenuBook,
                label = "Subject: ",
                value = selectedSubject,
                options = listOf(
                    "Programming",
                    "Mathematics",
                    "Physics",
                    "Database",
                    "English"
                ),
                modifier = Modifier.weight(1.1f)
            ) {
                selectedSubject = it
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                placeholder = {
                    Text(
                        "Type your question here...",
                        fontSize = 16.sp,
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
                    fontSize = 16.sp,
                    color = Dark
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple,
                    unfocusedBorderColor = Color(0xFFDCD1F6),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MainGradient)
                    .clickable(enabled = !isSaving) {
                        askQuestion()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(
                    6.dp,
                    RoundedCornerShape(20.dp),
                    ambientColor = Purple,
                    spotColor = Purple
                )
                .clip(RoundedCornerShape(20.dp))
                .background(MainGradient)
                .clickable(enabled = !isSaving) {
                    if (question.isNotBlank()) {
                        askQuestion()
                    } else {
                        onTryAgainClick()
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
                text = if (isSaving) "Saving..." else "Ask Question",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFFEAEFFF))
                .border(
                    1.5.dp,
                    Color(0xFFD3DCF5),
                    RoundedCornerShape(22.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AI Response:",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Dark,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(
                            1.dp,
                            Color(0xFFD3DCF5),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cloud AI",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Purple
                    )

                    Spacer(Modifier.width(5.dp))

                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = null,
                        tint = Color(0xFF3B9BFF),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = response,
                fontSize = 18.sp,
                lineHeight = 25.sp,
                color = Dark,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Follow-up Questions:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FollowUpChip("Explain in simple words") {
                question = "Explain in simple words"
            }

            FollowUpChip("Give example") {
                question = "Give example"
            }

            FollowUpChip("More details") {
                question = "More details"
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BottomActionButton(
                text = "Copy",
                icon = Icons.Outlined.ContentCopy,
                modifier = Modifier.weight(1f)
            ) {
                clipboard.setText(AnnotatedString(response))
            }

            BottomActionButton(
                text = "Save Answer",
                icon = if (saved) {
                    Icons.Default.Bookmark
                } else {
                    Icons.Outlined.BookmarkBorder
                },
                modifier = Modifier.weight(1.2f)
            ) {
                saved = !saved
                onSaveClick()
            }
        }

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun WorkspaceDropdown(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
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
                .height(46.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(
                    1.5.dp,
                    Color(0xFFDCD1F6),
                    RoundedCornerShape(18.dp)
                )
                .clickable { expanded = true }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Dark,
                modifier = Modifier.size(20.dp)
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = label + value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Dark,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = Dark,
                modifier = Modifier.size(22.dp)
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

@Composable
private fun FollowUpChip(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ChipBg)
            .border(
                BorderStroke(1.dp, ChipBorder),
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Dark,
            maxLines = 1
        )
    }
}

@Composable
private fun BottomActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF3ECFF))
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
            tint = Dark,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Dark,
            maxLines = 1
        )
    }
}
