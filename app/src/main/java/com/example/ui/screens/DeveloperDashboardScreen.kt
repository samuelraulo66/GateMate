package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ConnectionState
import com.example.data.database.ApartmentEntity
import com.example.ui.viewmodel.GateMateViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperDashboardScreen(
    viewModel: GateMateViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Registry, 1: Cloud & Logs, 2: App Customizer, 3: System Security

    val connection by viewModel.connectionState.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val logs by viewModel.syncLogs.collectAsStateWithLifecycle()
    val apartments by viewModel.apartments.collectAsStateWithLifecycle()
    val queueCount by viewModel.offlineQueueCount.collectAsStateWithLifecycle()

    // Dialog state controllers
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<ApartmentEntity?>(null) }
    var showEditPassDialog by remember { mutableStateOf<ApartmentEntity?>(null) }
    var showSetStatusDialog by remember { mutableStateOf<ApartmentEntity?>(null) }
    var showConfirmSecurityAction by remember { mutableStateOf<String?>(null) } // "passwords", "factory", "emergency"

    var infoToast by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Developer Control Console",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Super-Admin Enterprise Suite",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("btn_dev_logout")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = Color(0xFFEF4444)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                modifier = Modifier.testTag("dev_top_bar")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Live Status Header strip (Feature 5)
            LiveConnectivityStrip(connection, isSyncing, queueCount)

            // Dynamic Tab selection strip
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = Color.White,
                contentColor = Color(0xFF0284C7),
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Main Gate", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Filled.LockOpen, contentDescription = null) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Registry & Status", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Filled.Apartment, contentDescription = null) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("Cloud & Logs", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Filled.Terminal, contentDescription = null) }
                )
                Tab(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    text = { Text("Branding Customizer", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) }
                )
                Tab(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    text = { Text("System Security", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Filled.Shield, contentDescription = null) }
                )
            }

            // Tab Windows Contents
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeTab) {
                    0 -> TabMainGateStatusAndHistory(viewModel = viewModel)
                    1 -> TabRegistryAndStatus(
                        viewModel = viewModel,
                        apartments = apartments,
                        onAddClick = { showAddDialog = true },
                        onEditClick = { showEditDialog = it },
                        onPassClick = { showEditPassDialog = it },
                        onStatusClick = { showSetStatusDialog = it },
                        onClearStatus = { viewModel.clearApartmentStatus(it.id) }
                    )
                    2 -> TabCloudAndLogs(
                        viewModel = viewModel,
                        connection = connection,
                        logs = logs,
                        onShowToast = { infoToast = it }
                    )
                    3 -> TabBrandingCustomizer(
                        viewModel = viewModel,
                        onShowToast = { infoToast = it }
                    )
                    4 -> TabSecurityPanel(
                        viewModel = viewModel,
                        onTriggerAction = { showConfirmSecurityAction = it }
                    )
                }
            }
        }
    }

    // Informative SnackBar/Toast Alert
    infoToast?.let { msg ->
        AlertDialog(
            onDismissRequest = { infoToast = null },
            title = { Text("Success", color = Color(0xFF10B981), fontWeight = FontWeight.Bold) },
            text = { Text(msg, color = Color(0xFF334155)) },
            confirmButton = {
                TextButton(onClick = { infoToast = null }) {
                    Text("OK", color = Color(0xFF0284C7), fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    // FEATURE 1 & 2: Dialog add apartment
    if (showAddDialog) {
        var aptName by remember { mutableStateOf("") }
        var aptPass by remember { mutableStateOf("0000") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Registry Apartment", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = aptName,
                        onValueChange = { aptName = it },
                        label = { Text("Apartment Label / Name") },
                        placeholder = { Text("e.g. 4th Floor 4A") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_apt_name_input")
                    )
                    OutlinedTextField(
                        value = aptPass,
                        onValueChange = { input ->
                            aptPass = input
                        },
                        label = { Text("Tenant Passcode") },
                        placeholder = { Text("e.g. 1912") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_apt_pass_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (aptName.isNotBlank()) {
                            viewModel.addApartment(aptName, aptPass) {
                                showAddDialog = false
                                infoToast = "Apartment added to database successfully."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    modifier = Modifier.testTag("dialog_confirm_add")
                ) {
                    Text("CREATE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("CANCEL") }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    // FEATURE 1: Edit Apartment Name dialog
    showEditDialog?.let { apt ->
        var editedName by remember { mutableStateOf(apt.name) }
        AlertDialog(
            onDismissRequest = { showEditDialog = null },
            title = { Text("Edit Apartment Name", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("New Apartment Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_apt_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedName.isNotBlank()) {
                            viewModel.editApartmentName(apt.id, editedName) {
                                showEditDialog = null
                                infoToast = "Apartment updated successfully."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    modifier = Modifier.testTag("dialog_confirm_edit")
                ) {
                    Text("SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = null }) { Text("CANCEL") }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    // FEATURE 2: Edit Passcode Dialog
    showEditPassDialog?.let { apt ->
        var editedPass by remember { mutableStateOf(apt.tenantPassword) }
        AlertDialog(
            onDismissRequest = { showEditPassDialog = null },
            title = { Text("Edit Tenant Passcode", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editedPass,
                    onValueChange = { input ->
                        editedPass = input
                    },
                    label = { Text("New 4-Digit Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_apt_pass_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.changeTenantPassword(apt.id, editedPass) {
                            showEditPassDialog = null
                            infoToast = "Tenant password changed."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("SAVE PASSCODE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditPassDialog = null }) { Text("CANCEL") }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    // FEATURE 3: Set Status Dialog
    showSetStatusDialog?.let { apt ->
        val standardStatuses = listOf(
            viewModel.statusLabel1.collectAsStateWithLifecycle().value,
            viewModel.statusLabel2.collectAsStateWithLifecycle().value,
            viewModel.statusLabel3.collectAsStateWithLifecycle().value,
            viewModel.statusLabel4.collectAsStateWithLifecycle().value,
            viewModel.statusLabel5.collectAsStateWithLifecycle().value
        )
        AlertDialog(
            onDismissRequest = { showSetStatusDialog = null },
            title = { Text("Manually Override Status", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select status to force set for ${apt.name}:", fontSize = 14.sp, color = Color(0xFF475569))
                    standardStatuses.forEach { statusLabel ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setApartmentStatus(apt.id, statusLabel)
                                    showSetStatusDialog = null
                                    infoToast = "Status manually overridden successfully."
                                }
                        ) {
                            Text(
                                text = statusLabel,
                                modifier = Modifier.padding(16.dp),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSetStatusDialog = null }) { Text("CANCEL") }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    // FEATURE 8: Security Confirmation Dialog
    showConfirmSecurityAction?.let { action ->
        val promptText = when (action) {
            "passwords" -> "REST ALL PASSWORDS: This will revert developer password to '12345DEV', the owner password to '9999', all tenant passwords in the database to '0000', and global tenant passcode to '0000'."
            "factory" -> "FACTORY RESET SEED DATA: This will erase all apartments, reset all brand customization panels, passwords, and seed the default corporate portfolio."
            else -> "BUILDING EMERGENCY OVERRIDE: This will forcefully wipe all status updates, locking the gate state down to 'No Update' instantly and trigger sync remote."
        }
        AlertDialog(
            onDismissRequest = { showConfirmSecurityAction = null },
            title = { Text("Confirm Emergency System Operation", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold) },
            text = { Text(promptText) },
            confirmButton = {
                Button(
                    onClick = {
                        when (action) {
                            "passwords" -> {
                                viewModel.resetAllPasswords()
                                infoToast = "All credentials re-encrypted to default settings safely."
                            }
                            "factory" -> {
                                viewModel.factoryResetDemoData()
                                infoToast = "System flushed and recompiled with corporate portfolio defaults."
                            }
                            "emergency" -> {
                                viewModel.emergencyResetBuilding()
                                infoToast = "EMERGENCY CLEARED: All gates reverted to 'No Update'."
                            }
                        }
                        showConfirmSecurityAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("EXECUTE NOW")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSecurityAction = null }) { Text("CANCEL") }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// FEATURE 5 Live stripe
@Composable
fun LiveConnectivityStrip(
    connection: ConnectionState,
    isSyncing: Boolean,
    queueCount: Int
) {
    val isOnline = connection == ConnectionState.ONLINE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isOnline) Color(0xFFE0F2FE) else Color(0xFFFEE2E2))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(if (isOnline) Color(0xFF0284C7) else Color(0xFFEF4444), shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isOnline) "Cloud Sync Active" else "Offline Cache Mode",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isOnline) Color(0xFF0369A1) else Color(0xFF991B1B)
            )
            if (isSyncing) {
                Spacer(modifier = Modifier.width(8.dp))
                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = Color(0xFF0284C7))
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (queueCount > 0) Color(0xFFF59E0B) else Color(0xFF059669))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = "Unsynced Queue: $queueCount",
                fontSize = 11.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Tab -1: Main Gate Status & History Tab Content Panel
@Composable
fun TabMainGateStatusAndHistory(
    viewModel: GateMateViewModel,
    modifier: Modifier = Modifier
) {
    val currentDoorStatus by viewModel.currentDoorStatus.collectAsStateWithLifecycle()
    val doorHistory by viewModel.doorHistory.collectAsStateWithLifecycle()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        MainGateStatusCard(statusRecord = currentDoorStatus)
        
        Spacer(modifier = Modifier.height(14.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    viewModel.updateGateDoorStatus("OPEN", "Developer Admin", "Developer")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("btn_dev_open_door")
            ) {
                Text("OPEN DOOR 🔓", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
            }

            Button(
                onClick = {
                    viewModel.updateGateDoorStatus("LOCKED", "Developer Admin", "Developer")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("btn_dev_lock_door")
            ) {
                Text("LOCK DOOR 🔒", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GATE STATUS HISTORY",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                letterSpacing = 1.2.sp
            )
            if (doorHistory.isNotEmpty()) {
                TextButton(
                    onClick = { viewModel.clearDoorHistory() },
                    modifier = Modifier.testTag("btn_clear_door_history")
                ) {
                    Text("Clear History", color = Color(0xFFEF4444), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        if (doorHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No status history recorded yet.",
                        fontSize = 14.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .testTag("dev_door_history_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(doorHistory.take(50)) { item ->
                        val isLocked = item.status.equals("LOCKED", ignoreCase = true)
                        val statusText = if (isLocked) "LOCKED 🔒" else "OPEN 🔓"
                        val statusBg = if (isLocked) Color(0xFFFEE2E2) else Color(0xFFD1FAE5)
                        val statusColor = if (isLocked) Color(0xFF991B1B) else Color(0xFF065F46)
                        
                        val formattedTime = try {
                            SimpleDateFormat("hh:mm:ss a (MMM dd)", Locale.getDefault()).format(Date(item.timestamp))
                        } catch (e: Exception) {
                            "10:42 PM"
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(statusBg, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isLocked) "LOCKED 🔒" else "OPEN 🔓",
                                            color = statusColor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    
                                    Text(
                                        text = item.userRole,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309),
                                        modifier = Modifier
                                            .background(Color(0xFFFEF3C7), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                Text(
                                    text = "By: ${item.updatedBy}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }
                            
                            Text(
                                text = formattedTime,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Tab 0: Registry and status overrides
@Composable
fun TabRegistryAndStatus(
    viewModel: GateMateViewModel,
    apartments: List<ApartmentEntity>,
    onAddClick: () -> Unit,
    onEditClick: (ApartmentEntity) -> Unit,
    onPassClick: (ApartmentEntity) -> Unit,
    onStatusClick: (ApartmentEntity) -> Unit,
    onClearStatus: (ApartmentEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "APARTMENT MONITOR (${apartments.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                letterSpacing = 1.sp
            )
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("btn_add_apartment")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ADD UNIT", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (apartments.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Apartment, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No apartments registered or offline reset schema.", color = Color(0xFF64748B))
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(apartments) { index, apt ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth().testTag("apartment_item_${apt.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Header Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = apt.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF0F172A))
                                    Text(
                                        text = "ID: ${apt.id} • Key: ${apt.tenantPassword}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }

                                Row {
                                    // Reordering Up
                                    IconButton(
                                        onClick = {
                                            if (index > 0) {
                                                val mutable = apartments.toMutableList()
                                                val temp = mutable[index]
                                                mutable[index] = mutable[index - 1]
                                                mutable[index - 1] = temp
                                                viewModel.reorderApartments(mutable)
                                            }
                                        },
                                        enabled = index > 0,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                    // Reordering Down
                                    IconButton(
                                        onClick = {
                                            if (index < apartments.size - 1) {
                                                val mutable = apartments.toMutableList()
                                                val temp = mutable[index]
                                                mutable[index] = mutable[index + 1]
                                                mutable[index + 1] = temp
                                                viewModel.reorderApartments(mutable)
                                            }
                                        },
                                        enabled = index < apartments.size - 1,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Current Status Badge Row (Feature 3 & 4)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFF1F5F9))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = apt.status.uppercase(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (apt.status) {
                                                "No Update" -> Color(0xFF64748B)
                                                "WILL COME LATE" -> Color(0xFFEF4444)
                                                "I WILL CLOSE DOOR" -> Color(0xFFF97316)
                                                "OUT OF TOWN" -> Color(0xFF10B981)
                                                else -> Color(0xFF2563EB)
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Display Last Updated Time
                                    val timeString = remember(apt.lastUpdated) {
                                        val df = SimpleDateFormat("HH:mm", Locale.getDefault())
                                        df.format(Date(apt.lastUpdated))
                                    }
                                    Text(text = "Updated: $timeString", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                }

                                // Sync status icon indicator
                                Icon(
                                    imageVector = if (apt.isSynced) Icons.Filled.CloudDone else Icons.Filled.CloudQueue,
                                    contentDescription = null,
                                    tint = if (apt.isSynced) Color(0xFF0286C7) else Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))

                            // Interactive Operations row (Feature 1, 3)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { onEditClick(apt) },
                                    modifier = Modifier.weight(1f).testTag("btn_edit_name_${apt.id}")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Label", fontSize = 11.sp)
                                }

                                TextButton(
                                    onClick = { onPassClick(apt) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Key", fontSize = 11.sp)
                                }

                                TextButton(
                                    onClick = { onStatusClick(apt) },
                                    modifier = Modifier.weight(1.2f)
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Override", fontSize = 11.sp)
                                }

                                IconButton(
                                    onClick = { onClearStatus(apt) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Wipe Status", tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.deleteApartment(apt.id) {}
                                    },
                                    modifier = Modifier.size(36.dp).testTag("btn_delete_${apt.id}")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Tab 1: Cloud Controls & Live SQLite Logs
@Composable
fun TabCloudAndLogs(
    viewModel: GateMateViewModel,
    connection: ConnectionState,
    logs: List<com.example.data.SyncLog>,
    onShowToast: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Feature 5 Buttons Dashboard
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "FIREBASE INTEGRATION ENGINE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF0284C7),
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.reconnectFirebase()
                            onShowToast("Reconnection query pushed.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("RECONNECT", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.forceSync()
                            onShowToast("Manual cloud-sweep forced!")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("FORCE SYNC", fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.clearSQLiteQueue()
                            onShowToast("SQLite cached queue marked synced.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("FLUSH QUEUE", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.refreshData()
                            onShowToast("Re-pulling latest snapshots.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("REFRESH REMOTE", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Feature 7 System logs list
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SYSTEM EVENTS & DISPATCH LOGS",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                letterSpacing = 1.sp
            )

            IconButton(onClick = { viewModel.clearLogs() }) {
                Icon(Icons.Filled.Delete, contentDescription = "Clear logs", tint = Color(0xFF94A3B8))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Sleek Dark Slate Console screen
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (logs.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No system events dispatched yet.", color = Color(0xFF475569))
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(logs) { log ->
                        val logTime = remember(log.timestamp) {
                            val sdf = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
                            sdf.format(Date(log.timestamp))
                        }
                        Column {
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "[$logTime] ",
                                    fontSize = 11.sp,
                                    color = Color(0xFF38BDF8),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = log.message,
                                    fontSize = 12.sp,
                                    color = if (log.isError) Color(0xFFF87171) else Color(0xFFE2E8F0)
                                )
                            }
                            Divider(modifier = Modifier.padding(top = 4.dp), color = Color.White.copy(alpha = 0.05f))
                        }
                    }
                }
            }
        }
    }
}

// Tab 2: Brand/Label customization (Feature 6)
@Composable
fun TabBrandingCustomizer(
    viewModel: GateMateViewModel,
    onShowToast: (String) -> Unit
) {
    val appNameCurrent by viewModel.appName.collectAsStateWithLifecycle()
    val versionCurrent by viewModel.versionLabel.collectAsStateWithLifecycle()
    val footerCurrent by viewModel.footerBrandingText.collectAsStateWithLifecycle()
    val themeCurrent by viewModel.themeColorIndex.collectAsStateWithLifecycle()
    val logoIndexCurrent by viewModel.logoImageIndex.collectAsStateWithLifecycle()

    val label1 by viewModel.statusLabel1.collectAsStateWithLifecycle()
    val label2 by viewModel.statusLabel2.collectAsStateWithLifecycle()
    val label3 by viewModel.statusLabel3.collectAsStateWithLifecycle()
    val label4 by viewModel.statusLabel4.collectAsStateWithLifecycle()
    val label5 by viewModel.statusLabel5.collectAsStateWithLifecycle()

    var tempAppName by remember { mutableStateOf(appNameCurrent) }
    var tempVersion by remember { mutableStateOf(versionCurrent) }
    var tempFooter by remember { mutableStateOf(footerCurrent) }

    var tempL1 by remember { mutableStateOf(label1) }
    var tempL2 by remember { mutableStateOf(label2) }
    var tempL3 by remember { mutableStateOf(label3) }
    var tempL4 by remember { mutableStateOf(label4) }
    var tempL5 by remember { mutableStateOf(label5) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "CLIENT APP METADATA BRANDING",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )

                OutlinedTextField(
                    value = tempAppName,
                    onValueChange = { tempAppName = it },
                    label = { Text("Application Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempVersion,
                    onValueChange = { tempVersion = it },
                    label = { Text("System Version Stamp") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempFooter,
                    onValueChange = { tempFooter = it },
                    label = { Text("Footer Branding / Author Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.updateAppName(tempAppName)
                        viewModel.updateVersionLabel(tempVersion)
                        viewModel.updateFooterBrandingText(tempFooter)
                        onShowToast("Application branding configurations updated locally!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("SAVE META BRANDING")
                }
            }
        }

        // Theme and Asset indexes
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "VISUAL SCHEME & LUNCH ICON PRESETS",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )

                Text("Dynamic Primary Theme Color Scale:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val colorsList = listOf(Color(0xFF1E3A8A), Color(0xFF334155), Color(0xFF059669), Color(0xFFD97706), Color(0xFF7C3AED))
                    colorsList.forEachIndexed { idx, color ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable {
                                    viewModel.updateThemeColorIndex(idx)
                                    onShowToast("Dynamic Visual Secondary tone updated.")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (themeCurrent == idx) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text("Custom Entrance Icon Preset Symbol:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val icons = listOf(Icons.Filled.Business, Icons.Filled.Apartment, Icons.Filled.Lock, Icons.Filled.Key, Icons.Filled.Shield)
                    icons.forEachIndexed { idx, icon ->
                        IconButton(
                            onClick = {
                                viewModel.updateLogoImageIndex(idx)
                                onShowToast("Dynamic brand icon preset applied.")
                            },
                            modifier = Modifier
                                .background(
                                    if (logoIndexCurrent == idx) Color(0xFFE0F2FE) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                        ) {
                            Icon(imageVector = icon, contentDescription = null, tint = if (logoIndexCurrent == idx) Color(0xFF0284C7) else Color(0xFF64748B))
                        }
                    }
                }
            }
        }

        // Overriding custom Status labels
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "DYNAMIC STATUS LABELS",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )

                OutlinedTextField(
                    value = tempL1,
                    onValueChange = { tempL1 = it },
                    label = { Text("Status label 1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempL2,
                    onValueChange = { tempL2 = it },
                    label = { Text("Status label 2") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempL3,
                    onValueChange = { tempL3 = it },
                    label = { Text("Status label 3") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempL4,
                    onValueChange = { tempL4 = it },
                    label = { Text("Status label 4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempL5,
                    onValueChange = { tempL5 = it },
                    label = { Text("Status label 5") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.updateStatusLabels(tempL1, tempL2, tempL3, tempL4, tempL5)
                        onShowToast("Overridden Tenant gateway status labels applied.")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("SAVE STATUS CHOICES")
                }
            }
        }
    }
}

// Tab 3: Security & Passwords configuration (Feature 2 & Feature 8)
@Composable
fun TabSecurityPanel(
    viewModel: GateMateViewModel,
    onTriggerAction: (String) -> Unit
) {
    val currentOwnerPass by viewModel.ownerPasswordSec.collectAsStateWithLifecycle()
    val currentDevPass by viewModel.developerPasswordSec.collectAsStateWithLifecycle()
    val currentGlobalTenantPass by viewModel.globalTenantPasswordSec.collectAsStateWithLifecycle()

    var tempOwner by remember { mutableStateOf(currentOwnerPass) }
    var tempDeveloper by remember { mutableStateOf(currentDevPass) }
    var tempGlobalTenant by remember { mutableStateOf(currentGlobalTenantPass) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "SUITE PASSCODE SHELLS",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )

                OutlinedTextField(
                    value = tempDeveloper,
                    onValueChange = { input ->
                        tempDeveloper = input
                    },
                    label = { Text("Developer Security Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempOwner,
                    onValueChange = { input ->
                        tempOwner = input
                    },
                    label = { Text("Owner Master Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tempGlobalTenant,
                    onValueChange = { input ->
                        tempGlobalTenant = input
                    },
                    label = { Text("Global tenant passcode bypass") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (tempDeveloper.isNotBlank()) viewModel.updateDeveloperPassword(tempDeveloper)
                        if (tempOwner.isNotBlank()) viewModel.updateOwnerPassword(tempOwner)
                        if (tempGlobalTenant.isNotBlank()) viewModel.updateGlobalTenantPassword(tempGlobalTenant)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("SAVE CRYPTO PASSCODES")
                }
            }
        }

        // Feature 8 Emergency Control panel with confirmation dialog parameters
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFEE2E2)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "EMERGENCY & WIPE PROCEDURES",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEF4444),
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "Executing these functions modifies database entries and clears authentication tokens. Confirmation dialogs prevent accident wipes.",
                    fontSize = 12.sp,
                    color = Color(0xFF7F1D1D)
                )

                Button(
                    onClick = { onTriggerAction("passwords") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("RESET SYSTEM PASSWORDS", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onTriggerAction("emergency") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("EMERGENCY FLUSH BUILD STATUSES", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onTriggerAction("factory") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("FACTORY DESTRUCT SYSTEM WIPE", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
