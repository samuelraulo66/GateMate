package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Shield
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.filled.ContactSupport
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Help
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.GateMateViewModel
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    viewModel: GateMateViewModel,
    onNavigateToTenant: () -> Unit,
    onNavigateToOwner: () -> Unit,
    onNavigateToDeveloper: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onNavigateToUpdateCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appTitle by viewModel.appName.collectAsStateWithLifecycle()
    val logoIndex by viewModel.logoImageIndex.collectAsStateWithLifecycle()
    val footerText by viewModel.footerBrandingText.collectAsStateWithLifecycle()
    val versionLabel by viewModel.versionLabel.collectAsStateWithLifecycle()
    val currentDoorStatus by viewModel.currentDoorStatus.collectAsStateWithLifecycle()

    val todayDateStr = remember {
        try {
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        } catch (e: Exception) {
            "2026-05-26"
        }
    }
    val lastPopupDate = remember { viewModel.getLastPopupDate() }
    val shouldShow = remember { todayDateStr.isEmpty() || lastPopupDate != todayDateStr }
    var showNoticePopup by remember { mutableStateOf(shouldShow) }

    if (showNoticePopup) {
        AlertDialog(
            onDismissRequest = { 
                showNoticePopup = false 
                viewModel.setLastPopupDate(todayDateStr)
            },
            title = {
                Text(
                    text = "GateMate Notice ⚠️",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Text(
                    text = "If the app is not working properly, please use the Check For Updates tab to install the latest version.",
                    fontSize = 14.sp,
                    color = Color(0xFF475569),
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNoticePopup = false
                        viewModel.setLastPopupDate(todayDateStr)
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://drive.google.com/drive/folders/1cF4wpW0jvJy_Zf3IqhMBLVSlOMdwKmfc")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // ignore
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("dialog_check_updates_button")
                ) {
                    Text("CHECK UPDATES 🚀", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showNoticePopup = false 
                        viewModel.setLastPopupDate(todayDateStr)
                    },
                    modifier = Modifier.testTag("dialog_continue_button")
                ) {
                    Text("CONTINUE 👍", color = Color(0xFF2563EB), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            modifier = Modifier.testTag("notice_startup_dialog")
        )
    }

    val logoIcon = when (logoIndex) {
        1 -> Icons.Filled.Apartment
        2 -> Icons.Filled.Lock
        3 -> Icons.Filled.Key
        4 -> Icons.Filled.Shield
        else -> Icons.Filled.Business
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFF1F5F9) // Premium solid slate background for Material M3 feel
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC)) // Match elegant light blue theme
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant Top Hero Section Container with rounded bottom corners
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F172A), // Slate 900 for modern prestige dark header
                                Color(0xFF1E3A8A)  // Dark Blue
                            )
                        )
                    )
            ) {
                // Background buildings skyline illustration drawn programmatically
                BuildingSkylineIllustration(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .align(Alignment.BottomCenter)
                )

                // Top Right Action Buttons Overlay (Professional Action Icons)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 16.dp, end = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateToUpdateCenter,
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                            .testTag("action_check_updates")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Update,
                            contentDescription = "Check for Updates",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNavigateToSupport,
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                            .testTag("action_help_support")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContactSupport,
                            contentDescription = "Help & Support",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Foremost Centered Brand Details
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(top = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    var devTapCount by remember { mutableStateOf(0) }
                    var devLastTapTime by remember { mutableStateOf(0L) }

                    // Modern double glowing outer ring with hidden developer trigger (5 taps in 3s)
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                val currentTime = System.currentTimeMillis()
                                if (currentTime - devLastTapTime > 3000) {
                                    devTapCount = 1
                                } else {
                                    devTapCount += 1
                                }
                                devLastTapTime = currentTime
                                if (devTapCount >= 5) {
                                    devTapCount = 0
                                    onNavigateToDeveloper()
                                }
                            }
                            .testTag("gatemate_logo_trigger")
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
                                imageVector = logoIcon,
                                contentDescription = "Logo icon",
                                tint = Color(0xFF38BDF8), // Light Blue tint
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = appTitle,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.testTag("home_title")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "SMART BUILDING MANAGEMENT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF93C5FD), // Beautiful pale sky tint
                        letterSpacing = 1.8.sp
                    )
                }
            }

            // Central Cards Layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                MainGateStatusCard(statusRecord = currentDoorStatus)

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "SELECT ACCESS PORTAL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B), // Soft descriptor
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 4.dp)
                )

                // Action Card 1: TENANT LOGIN
                RoleCard(
                    title = "TENANT LOGIN",
                    subtitle = "Update your apartment status",
                    icon = Icons.Filled.Apartment,
                    primaryColor = Color(0xFF2563EB), // Sleek Royal Blue accent
                    bgColor = Color(0xFFEFF6FF),
                    onClick = {
                        viewModel.selectApartment(null)
                        viewModel.resetTenantUpdateState()
                        onNavigateToTenant()
                    },
                    tag = "btn_tenant_login"
                )

                // Action Card 2: OWNER LOGIN
                RoleCard(
                    title = "OWNER LOGIN",
                    subtitle = "Manage building live status",
                    icon = Icons.Filled.AdminPanelSettings,
                    primaryColor = Color(0xFF0F172A), // Midnight Dark contrast
                    bgColor = Color(0xFFF1F5F9),
                    onClick = onNavigateToOwner,
                    tag = "btn_owner_login"
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            // Footer branding section centered
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = footerText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E3A8A), // Blue styling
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

@Composable
fun RoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    primaryColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleFactor by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = tween(durationMillis = 80)
    )

    Card(
        shape = RoundedCornerShape(24.dp), // Large premium modern roundness
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)), // Soft border lines
        modifier = Modifier
            .fillMaxWidth()
            .scale(scaleFactor)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Icon block
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(color = bgColor, shape = RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Texts
                Column {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // Arrow Chevron at right for premium feel
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun BuildingSkylineIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Programmatic translucent architectural blocks
        val buildingColor1 = Color(0x0AFFFFFF)
        val buildingColor2 = Color(0x12FFFFFF)
        val windowColor = Color(0x22FFFFFF)

        // Building Block 1
        drawRoundRect(
            color = buildingColor1,
            topLeft = Offset(x = width * 0.05f, y = height * 0.45f),
            size = Size(width = width * 0.15f, height = height * 0.55f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        for (i in 1..2) {
            val yOffset = height * 0.45f + (i * 24f)
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.08f, y = yOffset),
                size = Size(8f, 12f)
            )
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.12f, y = yOffset),
                size = Size(8f, 12f)
            )
        }

        // Building Block 2
        drawRoundRect(
            color = buildingColor2,
            topLeft = Offset(x = width * 0.23f, y = height * 0.22f),
            size = Size(width = width * 0.18f, height = height * 0.78f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        for (i in 1..5) {
            val yOffset = height * 0.22f + (i * 22f)
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.27f, y = yOffset),
                size = Size(10f, 14f)
            )
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.33f, y = yOffset),
                size = Size(10f, 14f)
            )
        }

        // Building Block 3 (Tall Central Tower)
        drawRoundRect(
            color = buildingColor1,
            topLeft = Offset(x = width * 0.45f, y = height * 0.05f),
            size = Size(width = width * 0.22f, height = height * 0.95f),
            cornerRadius = CornerRadius(20f, 20f)
        )
        for (i in 1..7) {
            val yOffset = height * 0.05f + (i * 20f)
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.49f, y = yOffset),
                size = Size(12f, 10f)
            )
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.55f, y = yOffset),
                size = Size(12f, 10f)
            )
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.61f, y = yOffset),
                size = Size(12f, 10f)
            )
        }

        // Building Block 4
        drawRoundRect(
            color = buildingColor2,
            topLeft = Offset(x = width * 0.71f, y = height * 0.32f),
            size = Size(width = width * 0.15f, height = height * 0.68f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        for (i in 1..4) {
            val yOffset = height * 0.32f + (i * 22f)
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.74f, y = yOffset),
                size = Size(8f, 12f)
            )
            drawRect(
                color = windowColor,
                topLeft = Offset(x = width * 0.80f, y = yOffset),
                size = Size(8f, 12f)
            )
        }

        // Building Block 5
        drawRoundRect(
            color = buildingColor1,
            topLeft = Offset(x = width * 0.89f, y = height * 0.52f),
            size = Size(width = width * 0.08f, height = height * 0.48f),
            cornerRadius = CornerRadius(10f, 10f)
        )
    }
}
