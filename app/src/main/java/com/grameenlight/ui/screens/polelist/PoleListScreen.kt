package com.grameenlight.ui.screens.polelist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.domain.model.Pole
import com.grameenlight.domain.model.PoleStatus
import com.grameenlight.ui.components.GlCard
import com.grameenlight.ui.components.GlTopBar
import com.grameenlight.ui.components.PoleStatusChip
import com.grameenlight.viewmodel.PoleViewModel

@Composable
fun PoleListScreen(
    onPoleClick: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: PoleViewModel = hiltViewModel()
) {
    val poles by viewModel.poles.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { GlTopBar(title = "All Poles", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "${poles.size} poles found",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            items(poles, key = { it.id }) { pole ->
                PoleListItem(pole = pole, onClick = { onPoleClick(pole.id) })
            }
        }
    }
}

@Composable
private fun PoleListItem(pole: Pole, onClick: () -> Unit) {
    GlCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pole icon with status tint
            val iconTint = when (pole.status) {
                PoleStatus.WORKING -> com.grameenlight.ui.theme.StatusGreen
                PoleStatus.FUSED -> com.grameenlight.ui.theme.StatusRed
                PoleStatus.DAYTIME_ON -> com.grameenlight.ui.theme.StatusYellow
            }
            Icon(
                imageVector = Icons.Filled.ElectricBolt,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pole #${pole.id}",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = pole.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            PoleStatusChip(status = pole.status)
        }
    }
}
