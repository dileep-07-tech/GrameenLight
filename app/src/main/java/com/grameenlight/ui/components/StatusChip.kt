package com.grameenlight.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.grameenlight.domain.model.PoleStatus
import com.grameenlight.ui.theme.*

@Composable
fun PoleStatusChip(status: PoleStatus, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (status) {
        PoleStatus.WORKING -> Triple(StatusGreenLight, StatusGreen, "Working")
        PoleStatus.FUSED -> Triple(StatusRedLight, StatusRed, "Fused")
        PoleStatus.DAYTIME_ON -> Triple(StatusYellowLight, StatusYellow, "ON During Day")
    }
    StatusChip(label = label, bg = bg, fg = fg, modifier = modifier)
}

@Composable
fun ComplaintStatusChip(statusLabel: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (statusLabel) {
        "Pending" -> Pair(StatusYellowLight, StatusYellow)
        "Assigned" -> Pair(Color(0xFFE3F2FD), Color(0xFF1565C0))
        "Under Repair" -> Pair(Color(0xFFFFF3E0), Color(0xFFE65100))
        "Fixed" -> Pair(StatusGreenLight, StatusGreen)
        else -> Pair(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }
    StatusChip(label = statusLabel, bg = bg, fg = fg, modifier = modifier)
}

@Composable
private fun StatusChip(
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(fg)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}
