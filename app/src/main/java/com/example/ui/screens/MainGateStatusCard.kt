package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.DoorStatusHistoryEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainGateStatusCard(
    statusRecord: DoorStatusHistoryEntity?,
    modifier: Modifier = Modifier
) {
    val rawStatus = statusRecord?.status ?: "LOCKED"
    val updatedBy = statusRecord?.updatedBy ?: "System Default"
    val timestamp = statusRecord?.timestamp ?: System.currentTimeMillis()
    val role = statusRecord?.userRole ?: "System"

    val isLocked = rawStatus.equals("LOCKED", ignoreCase = true) || rawStatus.equals("LOCK DOOR", ignoreCase = true)
    val isOpen = rawStatus.equals("OPEN", ignoreCase = true) || rawStatus.equals("OPEN DOOR", ignoreCase = true)
    val isWillClose = rawStatus.equals("I WILL CLOSE DOOR", ignoreCase = true)

    val cardBg: Color
    val cardBorder: Color
    val statusColor: Color
    val statusIcon: String
    val statusLabel: String
    val actionText: String

    if (isLocked) {
        cardBg = Color(0xFFFEF2F2)
        cardBorder = Color(0xFFFCA5A5)
        statusColor = Color(0xFFDC2626)
        statusIcon = "🔒"
        statusLabel = "LOCKED"
        actionText = "Locked by"
    } else if (isOpen) {
        cardBg = Color(0xFFEFF6FF)
        cardBorder = Color(0xFF93C5FD)
        statusColor = Color(0xFF2563EB)
        statusIcon = "🔓"
        statusLabel = "OPEN"
        actionText = "Opened by"
    } else if (isWillClose) {
        cardBg = Color(0xFFFFF7ED)
        cardBorder = Color(0xFFFDBA74)
        statusColor = Color(0xFFEA580C)
        statusIcon = "🔒"
        statusLabel = "I WILL CLOSE DOOR"
        actionText = "Requested by"
    } else {
        // Custom instructions e.g. "I WILL CLOSE DOOR", "WILL COME LATE", "OUT OF TOWN", "WON'T COME TODAY", "No Update"
        cardBg = Color(0xFFFFF7ED)
        cardBorder = Color(0xFFFDBA74)
        statusColor = Color(0xFFEA580C)
        statusIcon = when (rawStatus.uppercase()) {
            "I WILL CLOSE DOOR" -> "🔒"
            "WILL COME LATE" -> "⏰"
            "OUT OF TOWN" -> "✈️"
            "WON'T COME TODAY" -> "🚫"
            else -> "🚪"
        }
        statusLabel = rawStatus
        actionText = "Updated by"
    }

    val formattedUpdatedBy = if (updatedBy.contains("(") && updatedBy.contains(")")) {
        updatedBy
    } else {
        "$updatedBy ($role)"
    }

    val timeStr = try {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))
    } catch (e: Exception) {
        "04:08 PM"
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("main_gate_status_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "🚪", fontSize = 14.sp)
                    Text(
                        text = "MAIN GATE STATUS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLocked) Color(0xFF7F1D1D) else if (isOpen) Color(0xFF1E3A8A) else Color(0xFF9A3412),
                        letterSpacing = 1.2.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(statusColor, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$statusIcon $statusLabel",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = statusColor,
                modifier = Modifier.testTag("door_status_text")
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 1.dp,
                color = if (isLocked) Color(0xFFFCA5A5).copy(alpha = 0.4f) else if (isOpen) Color(0xFF93C5FD).copy(alpha = 0.4f) else Color(0xFFFDBA74).copy(alpha = 0.4f)
            )

            Text(
                text = "Last Action",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 1.0.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = actionText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formattedUpdatedBy,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        modifier = Modifier.testTag("door_updated_by_text")
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Time",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = timeStr,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        modifier = Modifier.testTag("door_timestamp_text")
                    )
                }
            }
        }
    }
}
