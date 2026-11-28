
package com.aistudybuddy.app.screens.auth

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudybuddy.app.R
import com.aistudybuddy.app.components.WaveBackground
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SignupScreen(
    onSignupSuccess: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {
    var fullName by remember { mutableStateOf("") }
    var signupEmail by remember { mutableStateOf("") }
    var signupPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Separate visibility states for both password fields
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    Box(modifier = Modifier.fillMaxSize()) {

        WaveBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(18.dp))

            AnimatedEntrance(delayMillis = 0) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(
                        R.drawable.study_buddy_robot_books
                    ),
                    contentDescription = "AI Study Buddy Robot with books",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                        .offset(y = 12.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            }

            AnimatedEntrance(delayMillis = 120) {
                Text(
                    text = "Create Account",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = AuthDarkPurple
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Join us and start learning smarter",
                fontSize = 15.sp,
                color = androidx.compose.ui.graphics.Color(0xFF514477)
            )

            Spacer(Modifier.height(30.dp))

            AnimatedEntrance(0) {
                AuthInput(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = "Full Name",
                    icon = Icons.Filled.Person
                )
            }

            Spacer(Modifier.height(8.dp))

            AnimatedEntrance(70) {
                AuthInput(
                    value = signupEmail,
                    onValueChange = { signupEmail = it },
                    placeholder = "Email Address",
                    icon = Icons.Filled.Email
                )
            }

            Spacer(Modifier.height(8.dp))

            // Password field with Show/Hide functionality
            AnimatedEntrance(140) {
                OutlinedTextField(
                    value = signupPassword,
                    onValueChange = { signupPassword = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Password")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Password"
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (passwordVisible) {
                                    "Hide password"
                                } else {
                                    "Show password"
                                },
                                tint = AuthPurple
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuthPurple,
                        unfocusedBorderColor = AuthPurple.copy(alpha = 0.4f)
                    )
                )
            }

            Spacer(Modifier.height(8.dp))

            // Confirm Password field with separate Show/Hide functionality
            AnimatedEntrance(210) {
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Confirm Password")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Confirm Password"
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                confirmPasswordVisible = !confirmPasswordVisible
                            }
                        ) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (confirmPasswordVisible) {
                                    "Hide confirm password"
                                } else {
                                    "Show confirm password"
                                },
                                tint = AuthPurple
                            )
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuthPurple,
                        unfocusedBorderColor = AuthPurple.copy(alpha = 0.4f)
                    )
                )
            }

            Spacer(Modifier.height(14.dp))

            AnimatedEntrance(280) {
                GradientAuthButton(
                    text = "Create Account",
                    onClick = {

                        when {

                            fullName.isBlank() ||
                                signupEmail.isBlank() ||
                                signupPassword.isBlank() ||
                                confirmPassword.isBlank() -> {

                                Toast.makeText(
                                    context,
                                    "Please fill all fields",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            signupPassword.length < 6 -> {

                                Toast.makeText(
                                    context,
                                    "Password must be at least 6 characters",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            signupPassword != confirmPassword -> {

                                Toast.makeText(
                                    context,
                                    "Passwords do not match",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            else -> {

                                auth.createUserWithEmailAndPassword(
                                    signupEmail.trim(),
                                    signupPassword
                                ).addOnCompleteListener { task ->

                                    if (task.isSuccessful) {

                                        val user = auth.currentUser

                                        if (user != null) {

                                            val userData = hashMapOf(
                                                "uid" to user.uid,
                                                "name" to fullName.trim(),
                                                "email" to signupEmail.trim(),
                                                "createdAt" to
                                                    FieldValue.serverTimestamp()
                                            )

                                            db.collection("users")
                                                .document(user.uid)
                                                .set(userData)
                                                .addOnSuccessListener {

                                                    Toast.makeText(
                                                        context,
                                                        "Account created successfully!",
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    onSignupSuccess()
                                                }
                                                .addOnFailureListener { error ->

                                                    Toast.makeText(
                                                        context,
                                                        error.localizedMessage
                                                            ?: "Profile save failed",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                        }

                                    } else {

                                        Toast.makeText(
                                            context,
                                            task.exception?.localizedMessage
                                                ?: "Signup failed",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        }
                    }
                )
            }

            Spacer(Modifier.height(22.dp))

            AnimatedEntrance(350) {
                Row(verticalAlignment = Alignment.CenterVertically) {

                    Text(
                        "Already have an account? ",
                        color = AuthDarkPurple,
                        fontSize = 13.sp
                    )

                    TextButton(onClick = onLoginClick) {
                        Text(
                            "Login",
                            color = AuthPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}
