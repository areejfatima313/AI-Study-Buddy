
package com.aistudybuddy.app.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.*
import com.aistudybuddy.app.R

val AuthPurple = Color(0xFF5426D9)
val AuthDarkPurple = Color(0xFF281078)
val AuthLavender = Color(0xFFD9C8FA)

@Composable
fun AnimatedEntrance(
    delayMillis: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = true,
        modifier = modifier,
        enter = fadeIn(
            animationSpec = tween(
                450,
                delayMillis,
                FastOutSlowInEasing
            )
        ) + slideInVertically(
            initialOffsetY = { height -> height / 5 },
            animationSpec = tween(
                450,
                delayMillis,
                FastOutSlowInEasing
            )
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
    var passwordVisible by remember {
        mutableStateOf(false)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(49.dp)
            .border(
                1.5.dp,
                AuthLavender,
                RoundedCornerShape(18.dp)
            )
            .background(
                Color.White,
                RoundedCornerShape(18.dp)
            )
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
                modifier = Modifier.fillMaxWidth(),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 14.sp,
                    color = AuthDarkPurple
                ),
                visualTransformation = if (
                    isPassword && !passwordVisible
                ) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                }
            )
        }

        if (isPassword) {
            IconButton(
                onClick = {
                    passwordVisible = !passwordVisible
                },
                modifier = Modifier.size(35.dp)
            ) {
                Icon(
                    imageVector = if (passwordVisible) {
                        Icons.Filled.Visibility
                    } else {
                        Icons.Filled.VisibilityOff
                    },
                    contentDescription = if (passwordVisible) {
                        "Hide Password"
                    } else {
                        "Show Password"
                    },
                    tint = Color(0xFF7950E8),
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
fun GradientAuthButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF7136F4), AuthPurple)
                ),
                shape = RoundedCornerShape(30.dp)
            )
            .clickable {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun OrDivider() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = AuthLavender
        )

        Text(
            "  or continue with  ",
            fontSize = 13.sp,
            color = AuthDarkPurple
        )

        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = AuthLavender
        )
    }
}

@Composable
fun GoogleButton(
    onGoogleClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(
                1.5.dp,
                AuthLavender,
                RoundedCornerShape(30.dp)
            )
            .background(
                Color.White,
                RoundedCornerShape(30.dp)
            )
            .clickable {
                onGoogleClick()
            },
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
                .border(1.dp, AuthLavender, CircleShape)
                .padding(4.dp)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            "Continue with Google",
            color = AuthDarkPurple,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}
