package com.aistudybuddy.app.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.*
import com.aistudybuddy.app.R
import com.aistudybuddy.app.components.WaveBackground

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf("Login") }

    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    var fullName by remember { mutableStateOf("") }
    var signupEmail by remember { mutableStateOf("") }
    var signupPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val purple = Color(0xFF5426D9)
    val darkPurple = Color(0xFF281078)
    val lavender = Color(0xFFD9C8FA)

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = true,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(650))
        ) {
            WaveBackground(modifier = Modifier.fillMaxSize())
        }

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
                    painter = painterResource(R.drawable.study_buddy_robot_books),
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
                    text = if (selectedTab == "Login") "Welcome Back!" else "Create Account",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkPurple
                )
            }

            Spacer(Modifier.height(4.dp))

            AnimatedContent(
                targetState = selectedTab,
                label = "AuthSubtitle",
                transitionSpec = {
                    (fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 8 }) togetherWith
                        (fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 8 })
                }
            ) { tab ->
                Text(
                    text = if (tab == "Login")
                        "Login to continue your journey"
                    else
                        "Join us and start learning smarter",
                    fontSize = 15.sp,
                    color = Color(0xFF514477)
                )
            }

            Spacer(Modifier.height(24.dp))

            AnimatedEntrance(delayMillis = 280) {
                AuthTabs(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    purple = purple,
                    darkPurple = darkPurple,
                    lavender = lavender
                )
            }

            Spacer(Modifier.height(22.dp))

            AnimatedContent(
                targetState = selectedTab,
                label = "LoginSignupForm",
                transitionSpec = {
                    (fadeIn(tween(300, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 7 }) togetherWith
                        (fadeOut(tween(180)) +
                            slideOutVertically(tween(180)) { -it / 10 })
                }
            ) { tab ->
                if (tab == "Login") {
                  LoginForm(
    email = loginEmail,
    onEmailChange = { loginEmail = it },
    password = loginPassword,
    onPasswordChange = { loginPassword = it },
    onSignupClick = { selectedTab = "Signup" },
    onLoginSuccess = onLoginSuccess,
    purple = purple,
    darkPurple = darkPurple,
    lavender = lavender
)
                } else {
                    SignupForm(
                        fullName = fullName,
                        onFullNameChange = { fullName = it },
                        email = signupEmail,
                        onEmailChange = { signupEmail = it },
                        password = signupPassword,
                        onPasswordChange = { signupPassword = it },
                        confirmPassword = confirmPassword,
                        onConfirmPasswordChange = { confirmPassword = it },
                        onLoginClick = { selectedTab = "Login" },
                        purple = purple,
                        darkPurple = darkPurple,
                        lavender = lavender
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AuthTabs(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    purple: Color,
    darkPurple: Color,
    lavender: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(1.5.dp, lavender, RoundedCornerShape(30.dp))
            .background(Color.White, RoundedCornerShape(30.dp))
            .padding(2.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val tabWidth = maxWidth / 2
            val animatedOffset by animateDpAsState(
                targetValue = if (selectedTab == "Signup") tabWidth else 0.dp,
                animationSpec = tween(350, easing = FastOutSlowInEasing),
                label = "TabSlide"
            )

            Box(
                modifier = Modifier
                    .width(tabWidth)
                    .fillMaxHeight()
                    .offset(x = animatedOffset)
                    .background(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF7136F4), purple)),
                        shape = RoundedCornerShape(30.dp)
                    )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                listOf("Login", "Signup").forEach { tab ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onTabSelected(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == tab) Color.White else darkPurple
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginForm(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onSignupClick: () -> Unit,
    onLoginSuccess: () -> Unit,
    purple: Color,
    darkPurple: Color,
    lavender: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedEntrance(0) {
            AuthInput(email, onEmailChange, "Email Address", Icons.Filled.Email)
        }
        Spacer(Modifier.height(3.dp))

        AnimatedEntrance(70) {
            AuthInput(password, onPasswordChange, "Password", Icons.Filled.Lock, isPassword = true)
        }
        Spacer(Modifier.height(8.dp))

        AnimatedEntrance(140) {
            GradientAuthButton(
     text = "Login",
     purple = purple,
     onClick = onLoginSuccess
)
        }
        Spacer(Modifier.height(8.dp))

        AnimatedEntrance(190) {
            Text(
                text = "Forgot Password?",
                color = purple,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { }
            )
        }
        Spacer(Modifier.height(18.dp))

        AnimatedEntrance(240) {
            OrDivider(darkPurple = darkPurple, lavender = lavender)
        }
        Spacer(Modifier.height(14.dp))

        AnimatedEntrance(290) {
            GoogleButton(darkPurple = darkPurple, lavender = lavender)
        }
        Spacer(Modifier.height(22.dp))

        AnimatedEntrance(340) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account? ", color = darkPurple, fontSize = 13.sp)
                Text(
                    "Sign Up",
                    color = purple,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onSignupClick() }
                )
            }
        }
    }
}

@Composable
private fun SignupForm(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    purple: Color,
    darkPurple: Color,
    lavender: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedEntrance(0) {
            AuthInput(fullName, onFullNameChange, "Full Name", Icons.Filled.Person)
        }
        Spacer(Modifier.height(3.dp))

        AnimatedEntrance(70) {
            AuthInput(email, onEmailChange, "Email Address", Icons.Filled.Email)
        }
        Spacer(Modifier.height(3.dp))

        AnimatedEntrance(140) {
            AuthInput(password, onPasswordChange, "Password", Icons.Filled.Lock, isPassword = true)
        }
        Spacer(Modifier.height(3.dp))

        AnimatedEntrance(210) {
            AuthInput(
                confirmPassword,
                onConfirmPasswordChange,
                "Confirm Password",
                Icons.Filled.Lock,
                isPassword = true
            )
        }
        Spacer(Modifier.height(14.dp))

        AnimatedEntrance(280) {
            GradientAuthButton(text = "Create Account", purple = purple, onClick = {})
        }
        Spacer(Modifier.height(22.dp))

        AnimatedEntrance(350) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already have an account? ", color = darkPurple, fontSize = 13.sp)
                Text(
                    "Login",
                    color = purple,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onLoginClick() }
                )
            }
        }
    }
}

@Composable
private fun GradientAuthButton(
    text: String,
    purple: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(
                brush = Brush.horizontalGradient(listOf(Color(0xFF7136F4), purple)),
                shape = RoundedCornerShape(30.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun OrDivider(darkPurple: Color, lavender: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = lavender)
        Text("  or continue with  ", fontSize = 13.sp, color = darkPurple)
        HorizontalDivider(modifier = Modifier.weight(1f), color = lavender)
    }
}

@Composable
private fun GoogleButton(darkPurple: Color, lavender: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(1.5.dp, lavender, RoundedCornerShape(30.dp))
            .background(Color.White, RoundedCornerShape(30.dp))
            .clickable { },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.google_logo),
            contentDescription = "Google",
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, lavender, CircleShape)
                .padding(4.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            "Continue with Google",
            color = darkPurple,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun AnimatedEntrance(
    delayMillis: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = true,
        modifier = modifier,
        enter = fadeIn(
            animationSpec = tween(450, delayMillis, FastOutSlowInEasing)
        ) + slideInVertically(
            initialOffsetY = { height -> height / 5 },
            animationSpec = tween(450, delayMillis, FastOutSlowInEasing)
        )
    ) {
        content()
    }
}

@Composable
fun AuthInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    isPassword: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(49.dp)
            .border(1.5.dp, Color(0xFFD9C8FA), RoundedCornerShape(18.dp))
            .background(Color.White, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = placeholder,
            tint = Color(0xFF7950E8),
            modifier = Modifier.size(23.dp)
        )
        Spacer(Modifier.width(15.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = Color(0xFF8B82A6),
                    fontSize = 14.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 14.sp,
                    color = Color(0xFF281078)
                ),
                visualTransformation = if (isPassword)
                    PasswordVisualTransformation()
                else
                    VisualTransformation.None
            )
        }
    }
}
