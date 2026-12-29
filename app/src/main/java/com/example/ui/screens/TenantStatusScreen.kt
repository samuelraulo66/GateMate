package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectionState
import com.example.data.database.toApartmentDisplayLabel
import com.example.data.database.DoorStatusHistoryEntity
import com.example.ui.viewmodel.GateMateViewModel
import com.example.ui.viewmodel.TenantUpdateState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantStatusScreen(
    viewModel: GateMateViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedApt by viewModel.selectedApartmentName.collectAsState()
    val connState by viewModel.connectionState.collectAsState()
    val updateState by viewModel.tenantUpdateState.collectAsState()
    val apartments by viewModel.apartments.collectAsState()
    val currentDoorStatus by viewModel.currentDoorStatus.collectAsState()
    var pendingDoorStatusToChange by remember { mutableStateOf<String?>(null) }

    androidx.activity.compose.BackHandler {
        viewModel.selectApartment(null)
        viewModel.resetTenantUpdateState()
        onNavigateBack()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    
    val timeFormatter = remember { SimpleDateFormat("hh:mm:ss a (dd MMM)", Locale.getDefault()) }

    // Find the currently authenticated apartment entity
    val activeApartmentObj = remember(apartments, selectedApt) {
        apartments.find { it.name == selectedApt }
    }

    var showChangeStatusDialog by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    // Status items mapping
    val statusActions = remember {
        listOf(
            StatusActionConfig(
                label = "WILL COME LATE",
                subtitle = "Arriving after standard gate hours",
                statusValue = "WILL COME LATE",
                color = Color(0xFFEF4444), // Crimson Red
                bgColor = Color(0xFFFEF2F2),
                icon = Icons.Filled.AccessTime
            ),
            StatusActionConfig(
                label = "I WILL CLOSE DOOR",
                subtitle = "Requesting secondary door lock",
                statusValue = "I WILL CLOSE DOOR",
                color = Color(0xFFF97316), // Premium Orange
                bgColor = Color(0xFFFFF7ED),
                icon = Icons.Filled.MeetingRoom
            ),
            StatusActionConfig(
                label = "OUT OF TOWN",
                subtitle = "Away for travel or vacation",
                statusValue = "OUT OF TOWN",
                color = Color(0xFF10B981), // Emerald Green
                bgColor = Color(0xFFECFDF5),
                icon = Icons.Filled.Flight
            ),
            StatusActionConfig(
                label = "WON'T COME TODAY",
                subtitle = "Will not visit the house today",
                statusValue = "WON'T COME TODAY",
                color = Color(0xFF2563EB), // Royal Blue
                bgColor = Color(0xFFEFF6FF),
                icon = Icons.Filled.Block
            )
        )
    }

    LaunchedEffect(updateState) {
        when (updateState) {
            is TenantUpdateState.Success -> {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Status synchronized successfully!")
                }
            }
            is TenantUpdateState.Error -> {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar((updateState as TenantUpdateState.Error).message)
                }
            }
            else -> {}
        }
    }

    // DIALOG 1: CHANGE STATUS OPTIONS
    if (showChangeStatusDialog) {
        AlertDialog(
            onDismissRequest = { showChangeStatusDialog = false },
            title = {
                Text(
                    text = "Select New Instruction",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_selection_dialog")
                ) {
                    Text(
                        text = "Choose a smart gateway option below. Updates instantly sync to the building console.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    statusActions.forEach { action ->
                        TenantStatusOptionRow(
                            config = action,
                            onClick = {
                                showChangeStatusDialog = false
                                // SECURITY CHECK: Ensure tenant edits ONLY their own apartment
                                val currentApt = selectedApt
                                if (currentApt.isNullOrBlank()) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Unauthorized: Invalid session.")
                                    }
                                } else {
                                    viewModel.updateTenantStatus(action.statusValue, currentApt) {}
                                }
                            }
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showChangeStatusDialog = false }
                ) {
                    Text("CLOSE", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("change_status_dialog")
        )
    }

    // DIALOG 2: CLEAR CONFIRMATION
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text(
                    text = "Clear Current Status",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to clear your gate instruction? Your current active status will be reset back to 'NO UPDATE'.",
                    fontSize = 15.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirmDialog = false
                        // SECURITY CHECK: Ensure tenant edits ONLY their own apartment
                        val currentApt = selectedApt
                        if (currentApt.isNullOrBlank()) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Unauthorized: Invalid session.")
                            }
                        } else {
                            viewModel.updateTenantStatus("No Update", currentApt) {}
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_confirm_clear_yes")
                ) {
                    Text("YES, CLEAR", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirmDialog = false },
                    modifier = Modifier.testTag("btn_confirm_clear_cancel")
                ) {
                    Text("CANCEL", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("clear_status_confirm_dialog")
        )
    }

    if (pendingDoorStatusToChange != null) {
        val targetStatus = pendingDoorStatusToChange!!
        AlertDialog(
            onDismissRequest = { pendingDoorStatusToChange = null },
            title = {
                Text(
                    text = "Confirm Door Status Update?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Column {
                    Text(
                        text = "Are you sure you want to change the Main Gate Door Status?",
                        fontSize = 14.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Text(
                        text = "Status: $targetStatus",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (targetStatus == "LOCKED") Color(0xFFEF4444) else Color(0xFF10B981),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = "Updated By: ${selectedApt?.toApartmentDisplayLabel() ?: "Current Apartment"}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val currentApt = selectedApt ?: activeApartmentObj?.name ?: "Unknown Apartment"
                        viewModel.updateGateDoorStatus(targetStatus, currentApt, "Tenant")
                        viewModel.updateTenantStatus(targetStatus, currentApt) {}
                        pendingDoorStatusToChange = null
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Gate door status update confirmed: $targetStatus")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("dialog_confirm_door_update_button")
                ) {
                    Text("CONFIRM", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDoorStatusToChange = null },
                    modifier = Modifier.testTag("dialog_cancel_door_update_button")
                ) {
                    Text("CANCEL", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("confirm_door_status_dialog")
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.testTag("tenant_snackbar")) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tenant Status Update",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.selectApartment(null)
                            onNavigateBack()
                        },
                        modifier = Modifier
                            .testTag("btn_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier.background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E3A8A)
                        )
                    )
                )
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Sub-header stats blocks
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                
                // 1. Apartment Info Header Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tenant_apartment_header")
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(
                                    color = Color(0xFFEFF6FF),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Apartment,
                                contentDescription = null,
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = "APARTMENT UNIT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = selectedApt?.toApartmentDisplayLabel() ?: "Select Apartment",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A),
                                modifier = Modifier.testTag("tenant_apt_name")
                            )
                        }
                    }
                }

                // 2. NEW FEATURE: CURRENT STATUS CARD INFO
                val currentStatusText = activeApartmentObj?.status ?: "No Update"
                val rawTimestamp = activeApartmentObj?.lastUpdated ?: 0L

                val isNoUpdate = currentStatusText.equals("No Update", ignoreCase = true) || currentStatusText.isBlank()

                val (pillLabel, activeColor, activeBg, activeIcon) = when (currentStatusText) {
                    "WILL COME LATE" -> TenantTriple4(
                        "WILL COME LATE",
                        Color(0xFFE11D48), // Rose 600
                        Color(0xFFFFF1F2), // Rose 50
                        Icons.Filled.AccessTime
                    )
                    "I WILL CLOSE DOOR" -> TenantTriple4(
                        "I WILL CLOSE DOOR",
                        Color(0xFFD97706), // Amber 600
                        Color(0xFFFFFBEB), // Amber 50
                        Icons.Filled.MeetingRoom
                    )
                    "OUT OF TOWN" -> TenantTriple4(
                        "OUT OF TOWN",
                        Color(0xFF059669), // Emerald 600
                        Color(0xFFECFDF5), // Emerald 50
                        Icons.Filled.Flight
                    )
                    "WON'T COME TODAY" -> TenantTriple4(
                        "WON'T COME TODAY",
                        Color(0xFF2563EB), // Blue 600
                        Color(0xFFEFF6FF), // Blue 50
                        Icons.Filled.Block
                    )
                    else -> TenantTriple4(
                        "NO UPDATE",
                        Color(0xFF64748B), // Slate 500
                        Color(0xFFF1F5F9), // Slate 100
                        Icons.Filled.Block
                    )
                }

                val formattedTimeLabel = if (rawTimestamp == 0L || isNoUpdate) {
                    "N/A"
                } else {
                    timeFormatter.format(Date(rawTimestamp))
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("current_status_card")
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "CURRENT GATE STATUS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            letterSpacing = 1.2.sp
                        )
                        
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Decorative dynamic icon wrapper
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(activeBg, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = activeIcon,
                                    contentDescription = null,
                                    tint = activeColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pillLabel,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = activeColor,
                                    modifier = Modifier.testTag("current_status_value")
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Updated: $formattedTimeLabel",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF94A3B8),
                                        modifier = Modifier.testTag("last_updated_timestamp")
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Cloud Sync State Banner Card
                val isOnline = connState == ConnectionState.ONLINE
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOnline) Color(0xFFECFDF5) else Color(0xFFFFF7ED)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isOnline) Color(0xFFD1FAE5) else Color(0xFFFFE3E3)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = if (isOnline) Color(0xFF10B981).copy(alpha = 0.12f) else Color(0xFFF97316).copy(alpha = 0.12f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudQueue,
                                contentDescription = null,
                                tint = if (isOnline) Color(0xFF059669) else Color(0xFFD97706),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = if (isOnline) "Cloud Sync Active" else "Offline Cache Mode",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOnline) Color(0xFF047857) else Color(0xFFC2410C)
                            )
                            Text(
                                text = if (isOnline) "Real-time updates enabled" else "Changes will sync automatically later",
                                fontSize = 12.sp,
                                color = if (isOnline) Color(0xFF065F46) else Color(0xFF9A3412)
                            )
                        }
                    }
                }

                // NEW FEATURE: COOPERATIVE DOOR STATUS CARD & BUTTONS
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "MAIN GATE DOOR STATUS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 4.dp)
                )

                MainGateStatusCard(statusRecord = currentDoorStatus)

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { pendingDoorStatusToChange = "OPEN" },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)), // Emerald Green
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_open_door")
                    ) {
                        Text("OPEN DOOR 🔓", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    }

                    Button(
                        onClick = { pendingDoorStatusToChange = "LOCKED" },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)), // Crimson Red
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_lock_door")
                    ) {
                        Text("LOCK DOOR 🔒", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val isSaving = updateState is TenantUpdateState.Saving

                // Direct Status Action Buttons
                Text(
                    text = "SELECT STATUS INSTRUCTION DIRECTLY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    statusActions.forEach { action ->
                        TenantStatusActionButton(
                            config = action,
                            enabled = !isSaving,
                            onClick = {
                                val currentApt = selectedApt ?: activeApartmentObj?.name
                                if (currentApt.isNullOrBlank()) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Unauthorized: Invalid session.")
                                    }
                                } else {
                                    viewModel.updateTenantStatus(action.statusValue, currentApt) {}
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "ADDITIONAL CONTROLS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // 4. ACTION BUTTONS: CHANGE STATUS & CLEAR MY STATUS
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Button 1: CHANGE STATUS
                    Button(
                        onClick = { showChangeStatusDialog = true },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("btn_change_status")
                    ) {
                        Text(
                            text = "CHANGE STATUS",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Button 2: CLEAR MY STATUS
                    Button(
                        onClick = { showClearConfirmDialog = true },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF1F5F9),
                            contentColor = Color(0xFFEF4444)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("btn_clear_my_status")
                    ) {
                        Text(
                            text = "CLEAR MY STATUS",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress synchronizer overlay
                AnimatedVisibility(
                    visible = isSaving,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFF2563EB).copy(alpha = 0.08f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF2563EB)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Syncing update queue...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2563EB)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            // Footer Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Developed by - Er. Sam",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E3A8A),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "GateMate v1.0",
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
fun TenantStatusOptionRow(
    config: StatusActionConfig,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleFactor by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = tween(durationMillis = 80)
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scaleFactor)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .testTag("status_option_${config.statusValue.replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Colored icon container
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(color = config.bgColor, shape = RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = config.icon,
                        contentDescription = null,
                        tint = config.color,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = config.label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = config.subtitle,
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            Icon(
                imageVector = Icons.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = Color(0xFFCBD5E1),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun TenantStatusActionButton(
    config: StatusActionConfig,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleFactor by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = tween(durationMillis = 80)
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) Color.White else Color(0xFFF1F5F9)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 2.dp else 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scaleFactor)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .testTag("btn_status_${config.statusValue.replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Colored icon container
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(color = config.bgColor, shape = RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = config.icon,
                        contentDescription = null,
                        tint = config.color,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = config.label,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = config.subtitle,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            Icon(
                imageVector = Icons.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = Color(0xFFCBD5E1),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

data class StatusActionConfig(
    val label: String,
    val subtitle: String,
    val statusValue: String,
    val color: Color,
    val bgColor: Color,
    val icon: ImageVector
)

data class TenantTriple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
