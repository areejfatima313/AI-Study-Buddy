
package com.aistudybuddy.app.screens.auth

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudybuddy.app.R
import com.aistudybuddy.app.components.WaveBackground
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onSignupClick: () -> Unit = {}
) {
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {

            val accountTask =
                GoogleSignIn.getSignedInAccountFromIntent(result.data)

            accountTask.addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val account = task.result

                    val credential = GoogleAuthProvider.getCredential(
                        account.idToken,
                        null
                    )

                    auth.signInWithCredential(credential)
                        .addOnCompleteListener { loginTask ->

                            if (loginTask.isSuccessful) {

                                val user = auth.currentUser

                                if (user != null) {

                                    val userData = hashMapOf(
                                        "uid" to user.uid,
                                        "name" to (user.displayName ?: ""),
                                        "email" to (user.email ?: ""),
                                        "createdAt" to FieldValue.serverTimestamp()
                                    )

                                    db.collection("users")
                                        .document(user.uid)
                                        .set(userData, SetOptions.merge())
                                        .addOnCompleteListener { saveTask ->

                                            if (!saveTask.isSuccessful) {
                                                Toast.makeText(
                                                    context,
                                                    "Profile could not be saved",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }

                                            Toast.makeText(
                                                context,
                                                "Google login successful!",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            onLoginSuccess()
                                        }

                                } else {
                                    Toast.makeText(
                                        context,
                                        "User account not found",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                            } else {
                                Toast.makeText(
                                    context,
                                    loginTask.exception?.localizedMessage
                                        ?: "Google login failed",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }

                } else {
                    Toast.makeText(
                        context,
                        task.exception?.localizedMessage
                            ?: "Google Sign-In failed",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

        } else {
            Toast.makeText(
                context,
                "Google Sign-In cancelled",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun startGoogleSignIn() {

        val webClientId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )

        if (webClientId == 0) {
            Toast.makeText(
                context,
                "Google configuration missing. Check Firebase settings.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val options = GoogleSignInOptions.Builder(
            GoogleSignInOptions.DEFAULT_SIGN_IN
        )
            .requestIdToken(context.getString(webClientId))
            .requestEmail()
            .build()

        val googleClient = GoogleSignIn.getClient(context, options)

        googleLauncher.launch(googleClient.signInIntent)
    }

    fun resetPassword() {

        if (loginEmail.isBlank()) {
            Toast.makeText(
                context,
                "Please enter your email address first",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        auth.sendPasswordResetEmail(loginEmail.trim())
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    Toast.makeText(
                        context,
                        "Password reset email sent. Check your inbox.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        task.exception?.localizedMessage
                            ?: "Password reset failed",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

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
                Image(
                    painter = painterResource(
                        R.drawable.study_buddy_robot_books
                    ),
                    contentDescription = "AI Study Buddy Robot with books",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                        .offset(y = 12.dp),
                    contentScale = ContentScale.Fit
                )
            }

            AnimatedEntrance(delayMillis = 120) {
                Text(
                    text = "Welcome Back!",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = AuthDarkPurple
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Login to continue your journey",
                fontSize = 15.sp,
                color = Color(0xFF514477)
            )

            Spacer(Modifier.height(30.dp))

            AnimatedEntrance(delayMillis = 0) {
                AuthInput(
                    value = loginEmail,
                    onValueChange = { loginEmail = it },
                    placeholder = "Email Address",
                    icon = Icons.Filled.Email
                )
            }

            Spacer(Modifier.height(8.dp))

            AnimatedEntrance(delayMillis = 70) {
                AuthInput(
                    value = loginPassword,
                    onValueChange = { loginPassword = it },
                    placeholder = "Password",
                    icon = Icons.Filled.Lock,
                    isPassword = true
                )
            }

            Spacer(Modifier.height(8.dp))

            AnimatedEntrance(delayMillis = 140) {
                GradientAuthButton(
                    text = "Login",
                    onClick = {

                        if (loginEmail.isBlank() ||
                            loginPassword.isBlank()
                        ) {
                            Toast.makeText(
                                context,
                                "Please enter email and password",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else {

                            auth.signInWithEmailAndPassword(
                                loginEmail.trim(),
                                loginPassword
                            ).addOnCompleteListener { task ->

                                if (task.isSuccessful) {

                                    Toast.makeText(
                                        context,
                                        "Login successful!",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    onLoginSuccess()

                                } else {

                                    val error = task.exception

                                    Toast.makeText(
                                        context,
                                        "Login Error: ${error?.message}",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    android.util.Log.e(
                                        "LOGIN_ERROR",
                                        "Firebase Login Failed",
                                        error
                                    )
                                }
                            }
                        }
                    }
                )
            }

            Spacer(Modifier.height(8.dp))

            AnimatedEntrance(delayMillis = 190) {
                TextButton(
                    onClick = { resetPassword() }
                ) {
                    Text(
                        text = "Forgot Password?",
                        color = AuthPurple,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            AnimatedEntrance(delayMillis = 240) {
                OrDivider()
            }

            Spacer(Modifier.height(14.dp))

            AnimatedEntrance(delayMillis = 290) {
                GoogleButton(
                    onGoogleClick = { startGoogleSignIn() }
                )
            }

            Spacer(Modifier.height(22.dp))

            AnimatedEntrance(delayMillis = 340) {
                Row(verticalAlignment = Alignment.CenterVertically) {

                    Text(
                        "Don't have an account? ",
                        color = AuthDarkPurple,
                        fontSize = 13.sp
                    )

                    TextButton(onClick = onSignupClick) {
                        Text(
                            "Sign Up",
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
