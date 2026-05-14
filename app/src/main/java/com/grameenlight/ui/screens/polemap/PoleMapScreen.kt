package com.grameenlight.ui.screens.polemap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.domain.model.Pole
import com.grameenlight.domain.model.PoleStatus
import com.grameenlight.ui.components.GlTopBar
import com.grameenlight.ui.theme.StatusGreen
import com.grameenlight.ui.theme.StatusRed
import com.grameenlight.ui.theme.StatusYellow
import com.grameenlight.viewmodel.PoleViewModel

@Composable
fun PoleMapScreen(
    onPoleClick: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: PoleViewModel = hiltViewModel()
) {
    val poles by viewModel.poles.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { GlTopBar(title = "Pole Map", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LegendItem(color = StatusGreen, label = "Working")
                LegendItem(color = StatusRed, label = "Fused")
                LegendItem(color = StatusYellow, label = "Day ON")
            }

            HorizontalDivider(thickness = 0.5.dp)
            Spacer(Modifier.height(12.dp))

            Text(
                text = "${poles.size} poles in village",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Grid map
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(poles, key = { it.id }) { pole ->
                    PoleMapCell(pole = pole, onClick = { onPoleClick(pole.id) })
                }
            }
        }
    }
}

@Composable
private fun PoleMapCell(pole: Pole, onClick: () -> Unit) {
    val statusColor = when (pole.status) {
        PoleStatus.WORKING -> StatusGreen
        PoleStatus.FUSED -> StatusRed
        PoleStatus.DAYTIME_ON -> StatusYellow
    }
    val bgColor = statusColor.copy(alpha = 0.12f)

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                width = 1.5.dp,
                color = statusColor.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Colour dot
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(statusColor)
        )

        Icon(
            imageVector = Icons.Filled.ElectricBolt,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(24.dp)
        )

        Text(
            text = "Pole #${pole.id}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = pole.location,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LegendItem(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
