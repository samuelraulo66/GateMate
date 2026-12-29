package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectionState
import com.example.data.database.ApartmentEntity
import com.example.data.database.toApartmentDisplayLabel
import com.example.ui.viewmodel.GateMateViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(
    viewModel: GateMateViewModel,
    onLogout: () -> Unit,
    onNavigateToManage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val apartments by viewModel.apartments.collectAsState()
    val connState by viewModel.connectionState.collectAsState()
    val syncLogs by viewModel.syncLogs.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val showLogoutConfirm by viewModel.showLogoutConfirm.collectAsState()
    val currentDoorStatus by viewModel.currentDoorStatus.collectAsState()
    val doorHistory by viewModel.doorHistory.collectAsState()

    var showLogsPanel by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var apartmentToReset by remember { mutableStateOf<ApartmentEntity?>(null) }
    var showDoorHistoryDialog by remember { mutableStateOf(false) }

    // DOOR HISTORY DIALOG FOR OWNER
    if (showDoorHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showDoorHistoryDialog = false },
            title = {
                Text(
                    text = "Gate Status History 📜",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 350.dp)
                ) {
                    if (doorHistory.isEmpty()) {
                        Text(
                            text = "No status history recorded yet.",
                            fontSize = 14.sp,
                            color = Color(0xFF64748B),
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("owner_door_history_list")
                        ) {
                            items(doorHistory.take(30)) { item ->
                                val isLocked = item.status.equals("LOCKED", ignoreCase = true)
                                val statusBg = if (isLocked) Color(0xFFFEE2E2) else Color(0xFFD1FAE5)
                                val statusColor = if (isLocked) Color(0xFF991B1B) else Color(0xFF065F46)
                                val timeFormatted = try {
                                    SimpleDateFormat("hh:mm a (MMM dd)", Locale.getDefault()).format(Date(item.timestamp))
                                } catch (e: Exception) {
                                    "04:08 PM"
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(statusBg, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (isLocked) "LOCKED 🔒" else "OPEN 🔓",
                                                    color = statusColor,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${item.updatedBy} (${item.userRole})",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1E293B)
                                        )
                                    }
                                    Text(
                                        text = timeFormatted,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showDoorHistoryDialog = false },
                    modifier = Modifier.testTag("btn_close_door_history")
                ) {
                    Text("CLOSE", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }

    // Add Apartment State
    var showAddApartmentDialog by remember { mutableStateOf(false) }
    var newApartmentName by remember { mutableStateOf("") }
    var newApartmentPassword by remember { mutableStateOf("0000") }

    // ADD APARTMENT DIALOG
    if (showAddApartmentDialog) {
        AlertDialog(
            onDismissRequest = { showAddApartmentDialog = false },
            title = {
                Text(
                    text = "Add Apartment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Column {
                    Text(
                        text = "Register a new apartment unit to the smart gate ecosystem.",
                        fontSize = 14.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    OutlinedTextField(
                        value = newApartmentName,
                        onValueChange = { newApartmentName = it },
                        placeholder = { Text("e.g. Ground Floor 2BHK", color = Color(0xFF64748B)) },
                        label = { Text("Apartment Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF000000),
                            unfocusedTextColor = Color(0xFF000000),
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedLabelColor = Color(0xFF2563EB),
                            unfocusedLabelColor = Color(0xFF64748B),
                            cursorColor = Color(0xFF2563EB),
                            focusedPlaceholderColor = Color(0xFF64748B),
                            unfocusedPlaceholderColor = Color(0xFF64748B)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .testTag("input_apartment_name")
                    )
                    OutlinedTextField(
                        value = newApartmentPassword,
                        onValueChange = { input ->
                            newApartmentPassword = input
                        },
                        placeholder = { Text("e.g. 0000", color = Color(0xFF64748B)) },
                        label = { Text("Tenant Password") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF000000),
                            unfocusedTextColor = Color(0xFF000000),
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedLabelColor = Color(0xFF2563EB),
                            unfocusedLabelColor = Color(0xFF64748B),
                            cursorColor = Color(0xFF2563EB),
                            focusedPlaceholderColor = Color(0xFF64748B),
                            unfocusedPlaceholderColor = Color(0xFF64748B)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_tenant_password")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newApartmentName.isNotBlank() && newApartmentPassword.isNotBlank()) {
                            viewModel.addApartment(
                                name = newApartmentName.trim(),
                                password = newApartmentPassword.trim()
                            ) { success ->
                                if (success) {
                                    newApartmentName = ""
                                    newApartmentPassword = "0000"
                                }
                            }
                            showAddApartmentDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("dialog_add_apartment_confirm")
                ) {
                    Text("SAVE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddApartmentDialog = false
                        newApartmentName = ""
                        newApartmentPassword = "0000"
                    },
                    modifier = Modifier.testTag("dialog_add_apartment_cancel")
                ) {
                    Text("CANCEL", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("add_apartment_dialog")
        )
    }

    val timeFormatter = remember { SimpleDateFormat("hh:mm:ss a", Locale.getDefault()) }

    // LOGOUT CONFIRMATION DIALOG
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowLogoutConfirm(false) },
            title = {
                Text(
                    text = "Confirm Logout",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to log out of the Building Management Dashboard?",
                    fontSize = 15.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setShowLogoutConfirm(false)
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("dialog_logout_confirm")
                ) {
                    Text("Confirm Logout", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.setShowLogoutConfirm(false) },
                    modifier = Modifier.testTag("dialog_logout_cancel")
                ) {
                    Text("Cancel", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("logout_dialog")
        )
    }

    // CLEAR ALL STATUS CONFIRMATION DIALOG
    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            title = {
                Text(
                    text = "Reset All",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Text(
                    text = "Clear all apartment live statuses?",
                    fontSize = 15.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllStatuses()
                        showClearAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("dialog_clear_all_confirm")
                ) {
                    Text("YES", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearAllDialog = false },
                    modifier = Modifier.testTag("dialog_clear_all_cancel")
                ) {
                    Text("CANCEL", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("clear_all_dialog")
        )
    }

    // INDIVIDUAL RESET CONFIRMATION DIALOG
    if (apartmentToReset != null) {
        AlertDialog(
            onDismissRequest = { apartmentToReset = null },
            title = {
                Text(
                    text = "Reset Status",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Text(
                    text = "Clear status for '${apartmentToReset!!.displayName}'?",
                    fontSize = 15.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        apartmentToReset?.let { apt ->
                            viewModel.resetApartmentStatus(apt.name)
                        }
                        apartmentToReset = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("dialog_reset_confirm")
                ) {
                    Text("YES", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { apartmentToReset = null },
                    modifier = Modifier.testTag("dialog_reset_cancel")
                ) {
                    Text("CANCEL", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("reset_apartment_dialog")
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "GateMate Admin",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Smart Building Console",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF93C5FD)
                        )
                    }
                },
                actions = {
                    // Clear all statuses button
                    IconButton(
                        onClick = { showClearAllDialog = true },
                        modifier = Modifier.testTag("btn_clear_all_statuses")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Clear all statuses",
                            tint = Color.White
                        )
                    }

                    // Manual Re-sync action button
                    IconButton(
                        onClick = { viewModel.retrySync() },
                        enabled = connState != ConnectionState.OFFLINE && !isSyncing,
                        modifier = Modifier.testTag("btn_manual_sync")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Sync Cloud",
                                tint = if (connState == ConnectionState.OFFLINE) Color(0xFF94A3B8) else Color.White
                            )
                        }
                    }

                    // Logout trigger
                    IconButton(
                        onClick = { viewModel.setShowLogoutConfirm(true) },
                        modifier = Modifier.testTag("btn_logout_action")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout Owner",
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
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            MainGateStatusCard(statusRecord = currentDoorStatus)

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.updateGateDoorStatus("OPEN", "Building Owner", "Owner")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_owner_open_door")
                ) {
                    Text("OPEN 🔓", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        viewModel.updateGateDoorStatus("LOCKED", "Building Owner", "Owner")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_owner_lock_door")
                ) {
                    Text("LOCK 🔒", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }

                Button(
                    onClick = { showDoorHistoryDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_owner_door_history")
                ) {
                    Text("HISTORY 📜", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cloud Connection Toggle Panel Widget
            ConnectionStatusPanel(
                connState = connState,
                onToggleConnection = { isOnline ->
                    viewModel.setConnectionMode(
                        if (isOnline) ConnectionState.ONLINE else ConnectionState.OFFLINE
                    )
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Action triggers panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Add Apartment trigger
                Button(
                    onClick = { showAddApartmentDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("btn_add_apartment")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Apartment", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // Edit/Manage Apartments link
                Button(
                    onClick = onNavigateToManage,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("btn_manage_apartments")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Apartments", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section descriptor title
            Text(
                text = "BUILDING LIVE STATUS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 1.5.sp,
                modifier = Modifier
                    .padding(start = 4.dp, bottom = 12.dp)
                    .testTag("dashboard_title")
            )

            // Dynamic grid display of apartments
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (apartments.isEmpty()) {
                    // Setup mode empty state
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Setting up building databanks...",
                            fontSize = 14.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("apartment_list")
                    ) {
                        items(apartments, key = { it.name }) { apt ->
                            ApartmentLiveStatusCard(
                                apartment = apt,
                                formattedTime = timeFormatter.format(Date(apt.lastUpdated)),
                                onResetClick = { apartmentToReset = apt }
                            )
                        }

                        // Developer/Branding Sync logs collapsable row
                        item {
                            Spacer(modifier = Modifier.height(18.dp))
                            SyncLogsHeaderRow(
                                listSize = syncLogs.size,
                                isExpanded = showLogsPanel,
                                onToggle = { showLogsPanel = !showLogsPanel },
                                onClear = { viewModel.clearLogs() }
                            )
                        }

                        if (showLogsPanel) {
                            if (syncLogs.isEmpty()) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) {
                                        Text(
                                            text = "No logs recorded yet. Changes will print here.",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF94A3B8),
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            } else {
                                items(syncLogs) { log ->
                                    SyncLogDetailRow(log = log, formatter = timeFormatter)
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(32.dp))
                            
                            // Branding Footers
                            Column(
                                modifier = Modifier.fillMaxWidth(),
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
            }
        }
    }
}

@Composable
fun ConnectionStatusPanel(
    connState: ConnectionState,
    onToggleConnection: (Boolean) -> Unit
) {
    val isOnline = connState == ConnectionState.ONLINE
    
    val panelBg = if (isOnline) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
    val panelBorder = if (isOnline) Color(0xFFD1FAE5) else Color(0xFFFEE2E2)
    val dotColor = if (isOnline) Color(0xFF10B981) else Color(0xFFEF4444)
    val stateText = if (isOnline) "Cloud Connected" else "Disconnected (Offline Cache)"
    val helperText = if (isOnline) "Live listener synchronizer operational" else "Statuses will queue in local SQLite outbox"

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = panelBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, panelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = stateText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = helperText,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Simulated Online Toggle Switch
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isOnline) "ON" else "OFF",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = dotColor,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Switch(
                    checked = isOnline,
                    onCheckedChange = onToggleConnection,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF10B981),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFEF4444)
                    ),
                    modifier = Modifier.testTag("switch_connection_mode")
                )
            }
        }
    }
}

@Composable
fun ApartmentLiveStatusCard(
    apartment: ApartmentEntity,
    formattedTime: String,
    onResetClick: () -> Unit
) {
    val displayName = apartment.name.toApartmentDisplayLabel()

    val floorText = when {
        apartment.displayName.contains("Ground", ignoreCase = true) -> "Ground Floor"
        apartment.displayName.contains("1st", ignoreCase = true) -> "1st Floor"
        apartment.displayName.contains("2nd", ignoreCase = true) -> "2nd Floor"
        apartment.displayName.contains("3rd", ignoreCase = true) -> "3rd Floor"
        else -> "Core Floor"
    }

    // Modern semantic pills matching styling guidelines exactly
    val (statusLabel, pillBg, pillBorder, pillTextColor) = when (apartment.status) {
        "WILL COME LATE" -> Triple4(
            "WILL COME LATE",
            Color(0xFFFFF1F2), // Rose 50
            Color(0xFFFFD3D8),
            Color(0xFFE11D48)  // Rose 600
        )
        "I WILL CLOSE DOOR" -> Triple4(
            "CLOSING DOOR",
            Color(0xFFFFFBEB), // Amber 50
            Color(0xFFFDE68A),
            Color(0xFFD97706)  // Amber 600
        )
        "OUT OF TOWN" -> Triple4(
            "OUT OF TOWN",
            Color(0xFFECFDF5), // Emerald 50
            Color(0xFFA7F3D0),
            Color(0xFF059669)  // Emerald 600
        )
        "WON'T COME TODAY" -> Triple4(
            "WON'T COME",
            Color(0xFFEFF6FF), // Blue 50
            Color(0xFFBFDBFE),
            Color(0xFF2563EB)  // Blue 600
        )
        else -> Triple4(
            "NO UPDATE",
            Color(0xFFF1F5F9), // Slate 100
            Color(0xFFE2E8F0),
            Color(0xFF64748B)  // Slate 500
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("apt_card_${apartment.name.replace(" ", "_")}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Apartment description Column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = floorText.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        if (!apartment.isSynced) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFEF3C7), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "OUTBOX",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                    }
                }

                // Styled Status Pill
                Box(
                    modifier = Modifier
                        .background(pillBg, RoundedCornerShape(99.dp))
                        .border(1.dp, pillBorder, RoundedCornerShape(99.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = pillTextColor,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Footer separator row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Last updated timestamp
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = "Clock Icon",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formattedTime,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF94A3B8)
                    )
                }

                // Flat Clear controller action (Clear Individual Status)
                IconButton(
                    onClick = onResetClick,
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                        .testTag("btn_reset_${apartment.name.replace(" ", "_")}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reset Single Status",
                        tint = Color(0xFF475569),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SyncLogsHeaderRow(
    listSize: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onToggle() }
        ) {
            Icon(
                imageVector = Icons.Filled.Terminal,
                contentDescription = null,
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Cloud Sync Socket Logs ($listSize)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2563EB)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isExpanded) "[Collapse]" else "[Expand]",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3B82F6)
            )
        }

        if (listSize > 0 && isExpanded) {
            Text(
                text = "Clear Logs",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFEF4444),
                modifier = Modifier
                    .clickable { onClear() }
                    .padding(4.dp)
                    .testTag("btn_clear_logs")
            )
        }
    }
}

@Composable
fun SyncLogDetailRow(
    log: com.example.data.SyncLog,
    formatter: SimpleDateFormat
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "[${formatter.format(Date(log.timestamp))}]",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3B82F6)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = log.message,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (log.isError) Color(0xFFEF4444) else Color(0xFF475569),
            modifier = Modifier.weight(1f)
        )
    }
}

data class Triple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
