package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.GateMateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperLoginScreen(
    viewModel: GateMateViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val password by viewModel.developerPassword.collectAsStateWithLifecycle()
    var localPassword by remember { mutableStateOf("") }
    LaunchedEffect(password) {
        if (password != localPassword) {
            localPassword = password
        }
    }
    LaunchedEffect(Unit) {
        viewModel.onDeveloperPasswordChange("")
        viewModel.startFirebaseSync()
    }
    val isPasswordVisible by viewModel.isDeveloperPasswordVisible.collectAsStateWithLifecycle()
    val isAuthenticating by viewModel.isDeveloperAuthenticating.collectAsStateWithLifecycle()
    val showAuthError by viewModel.showDeveloperAuthErrorDialog.collectAsStateWithLifecycle()

    val footerBranding by viewModel.footerBrandingText.collectAsStateWithLifecycle()
    val appTitle by viewModel.appName.collectAsStateWithLifecycle()
    val versionLabel by viewModel.versionLabel.collectAsStateWithLifecycle()

    var rememberMe by remember { mutableStateOf(false) }

    // Dialog shown on Invalid password
    if (showAuthError) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeveloperAuthError() },
            title = {
                Text(
                    text = "Access Denied",
                    color = Color(0xFFEF4444),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Text(
                    text = "Invalid Developer Password. Please input the correct super-admin security passcode.",
                    fontSize = 15.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.dismissDeveloperAuthError() },
                    modifier = Modifier.testTag("dialog_dismiss_button")
                ) {
                    Text("OK", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
            },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.testTag("invalid_developer_password_alert")
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFF1F5F9)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant Top Hero Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F172A),
                                Color(0xFF0369A1) // Beautiful Slate to Ocean blue gradient
                            )
                        )
                    )
            ) {
                // Background Skyline Drawing
                BuildingSkylineIllustration(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .align(Alignment.BottomCenter)
                )

                // Top app bar back button overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go Back",
                            tint = Color.White
                        )
                    }
                }

                // Header Contents
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Double glowing outer ring
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = "Developer Shield Icon",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Developer Portal",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.testTag("developer_login_title")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Master console super-admin credentials",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF93C5FD),
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Input Form Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = "DEVELOPER PASSCODE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Password field
                        OutlinedTextField(
                            value = localPassword,
                            onValueChange = { input ->
                                localPassword = input
                                viewModel.onDeveloperPasswordChange(input)
                            },
                            placeholder = { Text("Enter Developer Password", color = Color(0xFF64748B)) },
                            label = { Text("Developer Password") },
                            singleLine = true,
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            enabled = !isAuthenticating,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFF0369A1).copy(alpha = 0.8f)
                                )
                            },
                            trailingIcon = {
                                val image = if (isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                                val description = if (isPasswordVisible) "Hide password" else "Show password"
                                IconButton(
                                    onClick = { viewModel.toggleDeveloperPasswordVisibility() },
                                    modifier = Modifier.testTag("toggle_developer_password_visibility")
                                ) {
                                    Icon(imageVector = image, contentDescription = description, tint = Color(0xFF64748B))
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF000000),
                                unfocusedTextColor = Color(0xFF000000),
                                focusedBorderColor = Color(0xFF0369A1),
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                disabledBorderColor = Color(0xFFE2E8F0),
                                focusedLabelColor = Color(0xFF0369A1),
                                unfocusedLabelColor = Color(0xFF64748B),
                                cursorColor = Color(0xFF2563EB),
                                focusedPlaceholderColor = Color(0xFF64748B),
                                unfocusedPlaceholderColor = Color(0xFF64748B),
                                focusedTrailingIconColor = Color(0xFF64748B),
                                unfocusedTrailingIconColor = Color(0xFF64748B)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("developer_password_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Remember My device
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { rememberMe = !rememberMe }
                                )
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFF0369A1),
                                    uncheckedColor = Color(0xFF94A3B8)
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Trust this developer machine",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF475569)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Premium Gradient Submit Button
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scaleFactor by animateFloatAsState(
                    targetValue = if (isPressed) 0.96f else 1.0f,
                    animationSpec = tween(durationMillis = 80)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .scale(scaleFactor)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (password.isNotBlank() && !isAuthenticating) {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF0284C7),
                                        Color(0xFF0369A1)
                                    )
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFCBD5E1),
                                        Color(0xFFE2E8F0)
                                    )
                                )
                            }
                        )
                        .clickable(
                            enabled = password.isNotBlank() && !isAuthenticating,
                            interactionSource = interactionSource,
                            indication = androidx.compose.foundation.LocalIndication.current,
                            onClick = { viewModel.authenticateDeveloper(onLoginSuccess) }
                        )
                        .testTag("submit_dev_login_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAuthenticating) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Authorizing super-user...",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    } else {
                        Text(
                            text = "LOGIN AS DEVELOPER",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (password.isNotBlank()) Color.White else Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            // Footer branding text
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = footerBranding,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E3A8A),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$appTitle $versionLabel",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
