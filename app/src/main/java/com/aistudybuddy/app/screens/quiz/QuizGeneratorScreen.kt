
package com.aistudybuddy.app.screens.quiz

import android.util.Log
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private const val TAG = "QuizFirestore"

private val MainGradient = Brush.horizontalGradient(
    listOf(Color(0xFF965EE3), Color(0xFF5D29BB))
)

private data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: Int,
    val explanation: String
)

private val pythonQuestions = listOf(
    QuizQuestion(
        "What is Python?",
        listOf("A programming language", "An operating system", "A web browser", "A database"),
        0,
        "Python is a high-level programming language."
    ),
    QuizQuestion(
        "Which symbol is used for comments in Python?",
        listOf("//", "#", "/* */", "<!-- -->"),
        1,
        "A single-line Python comment starts with #."
    ),
    QuizQuestion(
        "Which function displays output in Python?",
        listOf("show()", "display()", "print()", "write()"),
        2,
        "The print() function displays output."
    ),
    QuizQuestion(
        "Which data type stores True or False?",
        listOf("String", "Integer", "Boolean", "Float"),
        2,
        "The bool type stores True or False values."
    ),
    QuizQuestion(
        "Which symbol is used for assignment?",
        listOf("==", "=", "!=", ">="),
        1,
        "The = operator assigns a value to a variable."
    ),
    QuizQuestion(
        "Which of these is a valid variable name?",
        listOf("2name", "my-name", "my_name", "class"),
        2,
        "A variable name can contain letters, digits and underscores, but cannot start with a digit."
    ),
    QuizQuestion(
        "Which keyword defines a function?",
        listOf("function", "define", "fun", "def"),
        3,
        "Python uses the def keyword to define a function."
    ),
    QuizQuestion(
        "What is the output of 2 ** 3?",
        listOf("6", "8", "9", "5"),
        1,
        "The ** operator performs exponentiation: 2 raised to 3 is 8."
    ),
    QuizQuestion(
        "Which collection is ordered and changeable?",
        listOf("Tuple", "List", "String", "Integer"),
        1,
        "A Python list is ordered and mutable."
    ),
    QuizQuestion(
        "Which brackets create a list?",
        listOf("()", "{}", "[]", "<>"),
        2,
        "Square brackets [] are used to create a list."
    ),
    QuizQuestion(
        "Which keyword is used for a loop?",
        listOf("repeat", "for", "loop", "iterate"),
        1,
        "The for keyword is used to iterate over a sequence."
    ),
    QuizQuestion(
        "What does len() return?",
        listOf("The length of an object", "Its data type", "Its memory address", "Its last value"),
        0,
        "len() returns the number of items in an object."
    ),
    QuizQuestion(
        "Which value represents no value in Python?",
        listOf("None", "null", "void", "empty"),
        0,
        "Python uses None to represent the absence of a value."
    ),
    QuizQuestion(
        "Which operator checks equality?",
        listOf("=", "==", "!=", ":="),
        1,
        "The == operator compares two values for equality."
    ),
    QuizQuestion(
        "Which method adds an item to the end of a list?",
        listOf("add()", "insertEnd()", "append()", "push()"),
        2,
        "append() adds an item to the end of a list."
    ),
    QuizQuestion(
        "Which function converts a value to an integer?",
        listOf("str()", "int()", "float()", "bool()"),
        1,
        "int() converts a compatible value to an integer."
    ),
    QuizQuestion(
        "What is the result of 10 // 3?",
        listOf("3.33", "1", "3", "4"),
        2,
        "The // operator performs floor division."
    ),
    QuizQuestion(
        "Which statement handles an exception?",
        listOf("if/else", "try/except", "for/in", "def/return"),
        1,
        "try/except is used to handle exceptions."
    ),
    QuizQuestion(
        "Which data type stores key-value pairs?",
        listOf("List", "Tuple", "Dictionary", "Set"),
        2,
        "A dictionary stores data as key-value pairs."
    ),
    QuizQuestion(
        "How do you start a class definition?",
        listOf("object", "class", "struct", "new"),
        1,
        "The class keyword defines a class in Python."
    )
)

@Composable
fun QuizGeneratorScreen(
    onBackClick: () -> Unit = {},
    onTutorClick: () -> Unit = {},
    onSummarizerClick: () -> Unit = {},
    onGenerateClick: (
        topic: String,
        questionCount: Int,
        className: String,
        subject: String
    ) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current

    var topic by remember { mutableStateOf("Python Basics") }
    var questionCount by remember { mutableStateOf("5") }
    var selectedClass by remember { mutableStateOf("BCS (1st Sem)") }
    var selectedSubject by remember { mutableStateOf("Programming") }

    var quizStarted by remember { mutableStateOf(false) }
    var quizSubmitted by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    var selectedAnswers by remember {
        mutableStateOf(mapOf<Int, Int>())
    }

    val questions = remember(questionCount) {
        pythonQuestions.take(questionCount.toIntOrNull() ?: 5)
    }

    val score = questions.indices.count { index ->
        selectedAnswers[index] == questions[index].correctAnswer
    }

    // Save quiz result to Firestore
    fun saveQuizResult() {
        if (isSaving) return

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Toast.makeText(
                context,
                "Please login before submitting quiz.",
                Toast.LENGTH_LONG
            ).show()

            Log.e(TAG, "User is not logged in")
            return
        }

        isSaving = true

        val percentage = (score * 100) / questions.size

        val questionsData = questions.mapIndexed { index, question ->
            hashMapOf<String, Any>(
                "question" to question.question,
                "options" to question.options,
                "correctAnswer" to question.correctAnswer,
                "selectedAnswer" to (selectedAnswers[index] ?: -1),
                "explanation" to question.explanation
            )
        }

        val quizData = hashMapOf<String, Any>(
            "topic" to topic.trim(),
            "questionCount" to questions.size,
            "class" to selectedClass,
            "subject" to selectedSubject,
            "score" to score,
            "totalQuestions" to questions.size,
            "percentage" to percentage,
            "questions" to questionsData,
            "createdAt" to FieldValue.serverTimestamp()
        )

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("quizResults")
            .add(quizData)
            .addOnSuccessListener { document ->

                Log.d(
                    TAG,
                    "Quiz saved successfully. Document ID: ${document.id}"
                )

                isSaving = false
                quizSubmitted = true

                Toast.makeText(
                    context,
                    "Quiz result saved successfully!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { error ->

                Log.e(
                    TAG,
                    "Quiz save failed: ${error.message}",
                    error
                )

                isSaving = false

                Toast.makeText(
                    context,
                    "Quiz save failed: ${error.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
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
                text = if (!quizStarted) "Quiz Generator"
                else if (!quizSubmitted) "Take Quiz" else "Quiz Result",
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

        if (!quizStarted) {

            WorkspaceTabsRow(
                selected = "Quiz",
                onTutorClick = onTutorClick,
                onSummarizerClick = onSummarizerClick,
                onQuizClick = { }
            )

            Spacer(Modifier.height(10.dp))

            Image(
                painter = painterResource(id = R.drawable.quiz_illustration),
                contentDescription = "Quiz illustration",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )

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
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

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
                    Text(
                        "Enter a topic...",
                        fontSize = 16.sp,
                        color = WsMuted
                    )
                },
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 16.sp,
                    color = WsNavy
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WsPurple,
                    unfocusedBorderColor = Color(0xFFDCD1F6),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.height(14.dp))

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
                ) {
                    questionCount = it
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuizDropdown(
                    prefix = "Class: ",
                    value = selectedClass,
                    options = listOf(
                        "BCS (1st Sem)",
                        "BCS (2nd Sem)",
                        "BCS (3rd Sem)",
                        "BCS (4th Sem)"
                    ),
                    icon = Icons.Default.ArrowDropDown,
                    iconSize = 28,
                    fontSize = 14,
                    modifier = Modifier.weight(1f)
                ) {
                    selectedClass = it
                }

                QuizDropdown(
                    prefix = "Subject: ",
                    value = selectedSubject,
                    options = listOf(
                        "Programming",
                        "Mathematics",
                        "Physics",
                        "Database",
                        "English"
                    ),
                    icon = Icons.Default.ArrowDropDown,
                    iconSize = 28,
                    fontSize = 14,
                    modifier = Modifier.weight(1.08f)
                ) {
                    selectedSubject = it
                }
            }

            Spacer(Modifier.height(16.dp))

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
                        if (topic.isNotBlank()) {
                            onGenerateClick(
                                topic.trim(),
                                questionCount.toIntOrNull() ?: 5,
                                selectedClass,
                                selectedSubject
                            )

                            selectedAnswers = emptyMap()
                            quizSubmitted = false
                            quizStarted = true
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
                    text = "Generate Quiz",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            if (topic.isBlank()) {
                Text(
                    text = "Please enter a topic first.",
                    color = Color.Red,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF4E9FD))
                    .border(
                        1.5.dp,
                        Color(0xFFE3D4F8),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "💡", fontSize = 34.sp)

                Spacer(Modifier.width(12.dp))

                Text(
                    text = "Demo question bank currently contains Python Basics MCQs.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = WsNavy
                )
            }

        } else if (!quizSubmitted) {

            Text(
                text = "$topic  •  ${questions.size} Questions",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = WsNavy
            )

            Text(
                text = "$selectedClass  |  $selectedSubject",
                fontSize = 14.sp,
                color = WsMuted
            )

            Spacer(Modifier.height(14.dp))

            questions.forEachIndexed { index, question ->

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(
                            1.dp,
                            Color(0xFFDCD1F6),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Question ${index + 1} of ${questions.size}",
                        color = WsPurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = question.question,
                        color = WsNavy,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(10.dp))

                    question.options.forEachIndexed { optionIndex, option ->

                        val isSelected =
                            selectedAnswers[index] == optionIndex

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) Color(0xFFEDE5FA)
                                    else Color(0xFFF8F6FC)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) WsPurple
                                    else Color(0xFFE5DDF2),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedAnswers =
                                        selectedAnswers + (index to optionIndex)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    selectedAnswers =
                                        selectedAnswers + (index to optionIndex)
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = WsPurple
                                )
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                text = "${'A' + optionIndex}. $option",
                                color = WsNavy,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Text(
                text = "Answered: ${selectedAnswers.size} / ${questions.size}",
                color = WsNavy,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    saveQuizResult()
                },
                enabled = selectedAnswers.size == questions.size && !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WsPurple
                )
            ) {
                Text(
                    text = if (isSaving) "Saving Quiz..." else "Submit Quiz",
                    fontSize = 17.sp
                )
            }

            TextButton(
                onClick = {
                    quizStarted = false
                    selectedAnswers = emptyMap()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel Quiz", color = WsPurple)
            }

        } else {

            Text(
                text = "Quiz Completed!",
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                color = WsNavy,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFF4E9FD))
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Your Score",
                    color = WsNavy,
                    fontSize = 18.sp
                )

                Text(
                    text = "$score / ${questions.size}",
                    color = WsPurple,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "${(score * 100) / questions.size}% Correct",
                    color = WsNavy,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Correct Answers & Explanations",
                color = WsNavy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            questions.forEachIndexed { index, question ->

                val userAnswer = selectedAnswers[index]
                val isCorrect = userAnswer == question.correctAnswer

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(
                            1.dp,
                            Color(0xFFDCD1F6),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Q${index + 1}. ${question.question}",
                        color = WsNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Your answer: ${question.options[userAnswer ?: 0]}",
                        color = if (isCorrect) Color(0xFF218838)
                        else Color(0xFFD32F2F),
                        fontSize = 14.sp
                    )

                    Text(
                        text = "Correct answer: ${question.options[question.correctAnswer]}",
                        color = Color(0xFF218838),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = question.explanation,
                        color = WsMuted,
                        fontSize = 13.sp
                    )
                }
            }

            Button(
                onClick = {
                    quizStarted = false
                    quizSubmitted = false
                    isSaving = false
                    selectedAnswers = emptyMap()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WsPurple
                )
            ) {
                Text("Generate Another Quiz", fontSize = 16.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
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
                .border(
                    1.5.dp,
                    Color(0xFFDCD1F6),
                    RoundedCornerShape(16.dp)
                )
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
                    text = {
                        Text(option, fontSize = 16.sp)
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
