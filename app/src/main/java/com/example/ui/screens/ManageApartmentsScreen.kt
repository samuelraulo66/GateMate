package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ApartmentEntity
import com.example.data.database.toApartmentDisplayLabel
import com.example.ui.viewmodel.GateMateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageApartmentsScreen(
    viewModel: GateMateViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val apartments by viewModel.apartments.collectAsState()

    var activeDialogApartment by remember { mutableStateOf<ApartmentEntity?>(null) }
    var dialogType by remember { mutableStateOf<ManageDialogType?>(null) }
    var inputText by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Manage Apartments",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("btn_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go Back",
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

            Text(
                text = "APARTMENT SETTINGS PORTAL",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Text(
                text = "Modify flat names, access keys, reset flags, or exclude old units from the GateMate directory.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(bottom = 20.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("manage_apartment_list")
            ) {
                items(apartments, key = { it.id }) { apt ->
                    ManagedApartmentCard(
                        apartment = apt,
                        onChangePassword = {
                            activeDialogApartment = apt
                            dialogType = ManageDialogType.PASSWORD
                            inputText = apt.tenantPassword
                        },
                        onEditName = {
                            activeDialogApartment = apt
                            dialogType = ManageDialogType.NAME
                            inputText = apt.name
                        },
                        onResetStatus = {
                            viewModel.resetApartmentStatus(apt.id)
                        },
                        onDelete = {
                            activeDialogApartment = apt
                            dialogType = ManageDialogType.DELETE
                        }
                    )
                }
            }
        }
    }

    // Modal dialogue handlers
    activeDialogApartment?.let { apt ->
        val currentType = dialogType ?: return@let
        when (currentType) {
            ManageDialogType.PASSWORD -> {
                AlertDialog(
                    onDismissRequest = {
                        activeDialogApartment = null
                        dialogType = null
                    },
                    title = {
                        Text(
                            text = "Change Password",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF0F172A)
                        )
                    },
                    text = {
                        Column {
                            Text(
                                text = "Set secure login password passcode for unit ${apt.displayName}:",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B),
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { input ->
                                    inputText = input
                                },
                                placeholder = { Text("Enter password passcode", color = Color(0xFF64748B)) },
                                label = { Text("New Password") },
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
                                    .testTag("manage_password_input")
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.changeTenantPassword(apt.id, inputText) {}
                                activeDialogApartment = null
                                dialogType = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("confirm_change_password")
                        ) {
                            Text("SAVE", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        ToCancelTextBtn {
                            activeDialogApartment = null
                            dialogType = null
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("change_password_dialog")
                )
            }
            ManageDialogType.NAME -> {
                AlertDialog(
                    onDismissRequest = {
                        activeDialogApartment = null
                        dialogType = null
                    },
                    title = {
                        Text(
                            text = "Rename Apartment",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF0F172A)
                        )
                    },
                    text = {
                        Column {
                            Text(
                              text = "Set a new identification tagline or label for this apartment block:",
                              fontSize = 14.sp,
                              color = Color(0xFF64748B),
                              modifier = Modifier.padding(bottom = 16.dp)
                            )
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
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
                                    .testTag("manage_name_input")
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    viewModel.editApartmentName(apt.id, inputText.trim()) {}
                                }
                                activeDialogApartment = null
                                dialogType = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("confirm_edit_name")
                        ) {
                            Text("SAVE", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        ToCancelTextBtn {
                            activeDialogApartment = null
                            dialogType = null
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("edit_name_dialog")
                )
            }
            ManageDialogType.DELETE -> {
                AlertDialog(
                    onDismissRequest = {
                        activeDialogApartment = null
                        dialogType = null
                    },
                    title = {
                        Text(
                            text = "Delete Unit",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF0F172A)
                        )
                    },
                    text = {
                        Text(
                            text = "Are you sure you want to delete '${apt.name}' from the building index? This will remove the access record permanently from both admin and resident logbooks.",
                            fontSize = 14.sp,
                            color = Color(0xFF64748B)
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.deleteApartment(apt.id) {}
                                activeDialogApartment = null
                                dialogType = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("confirm_delete_apartment")
                        ) {
                            Text("DELETE", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        ToCancelTextBtn {
                            activeDialogApartment = null
                            dialogType = null
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("delete_apartment_dialog")
                )
            }
        }
    }
}

@Composable
fun ToCancelTextBtn(onDismiss: () -> Unit) {
    TextButton(
        onClick = onDismiss
    ) {
        Text("CANCEL", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
    }
}

enum class ManageDialogType {
    PASSWORD,
    NAME,
    DELETE
}

@Composable
fun ManagedApartmentCard(
    apartment: ApartmentEntity,
    onChangePassword: () -> Unit,
    onEditName: () -> Unit,
    onResetStatus: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("managed_apt_card_${apartment.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = apartment.displayName.toApartmentDisplayLabel(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Key,
                            contentDescription = "Passcode",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Access Lock Code: ${apartment.tenantPassword}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                // Small modern Status Pill
                val (pillText, pillBg, pillTextC) = when (apartment.status) {
                    "WILL COME LATE" -> Triple("WILL LATE", Color(0xFFFEF2F2), Color(0xFFEF4444))
                    "I WILL CLOSE DOOR" -> Triple("CLOSE DOOR", Color(0xFFFFF7ED), Color(0xFFF97316))
                    "OUT OF TOWN" -> Triple("OUT OF TOWN", Color(0xFFECFDF5), Color(0xFF10B981))
                    "WON'T COME TODAY" -> Triple("WON'T COME", Color(0xFFEFF6FF), Color(0xFF2563EB))
                    else -> Triple("NO UPDATE", Color(0xFFF1F5F9), Color(0xFF64748B))
                }

                Box(
                    modifier = Modifier
                        .background(pillBg, RoundedCornerShape(99.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = pillText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = pillTextC,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action row buttons nicely spaced and sized
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Change Password trigger
                Button(
                    onClick = onChangePassword,
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(34.dp)
                        .testTag("btn_change_password_${apartment.id}")
                ) {
                    Text("PASSCODE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                // Edit Name trigger
                Button(
                    onClick = onEditName,
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(34.dp)
                        .testTag("btn_edit_name_${apartment.id}")
                ) {
                    Text("RENAME", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                // Reset Status trigger
                Button(
                    onClick = onResetStatus,
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .testTag("btn_reset_status_${apartment.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Sync",
                        tint = Color(0xFF475569),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("RESET", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                }

                // Delete unit trigger
                Button(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEF2F2)),
                    modifier = Modifier
                        .weight(0.8f)
                        .height(34.dp)
                        .testTag("btn_delete_${apartment.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Remove",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("DEL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                }
            }
        }
    }
}
