package com.grameenlight.ui.screens.poledetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.domain.model.Complaint
import com.grameenlight.ui.components.ComplaintStatusChip
import com.grameenlight.ui.components.GlCard
import com.grameenlight.ui.components.GlTopBar
import com.grameenlight.ui.components.PoleStatusChip
import com.grameenlight.viewmodel.PoleViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PoleDetailScreen(
    poleId: Int,
    onReportIssue: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: PoleViewModel = hiltViewModel()
) {
    val pole by produceState<com.grameenlight.domain.model.Pole?>(initialValue = null) {
        value = viewModel.getPole(poleId)
    }
    val complaints by viewModel.getComplaintsForPole(poleId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = { GlTopBar(title = "Pole #$poleId", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onReportIssue(poleId) },
                icon = { Icon(Icons.Filled.ReportProblem, contentDescription = null) },
                text = { Text("Report Issue") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pole info card
            item {
                GlCard {
                    Column(Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.ElectricBolt, contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Pole #$poleId", style = MaterialTheme.typography.titleLarge)
                                    pole?.let {
                                        Text(it.location, style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            pole?.let { PoleStatusChip(it.status) }
                        }

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(16.dp))

                        pole?.let {
                            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                            DetailRow(Icons.Filled.CalendarToday, "Installed",
                                sdf.format(Date(it.installedDate)))
                            Spacer(Modifier.height(8.dp))
                            DetailRow(Icons.Filled.Assignment, "Complaints",
                                "${complaints.size} reported")
                        }
                    }
                }
            }

            // Complaints history
            item {
                Text(
                    text = "Complaint History",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (complaints.isEmpty()) {
                item {
                    GlCard {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null,
                                    tint = com.grameenlight.ui.theme.StatusGreen, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No complaints yet", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            } else {
                items(complaints, key = { it.id }) { complaint ->
                    ComplaintHistoryItem(complaint)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("$label: ", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ComplaintHistoryItem(complaint: Complaint) {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    GlCard {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(complaint.id, style = MaterialTheme.typography.labelLarge)
                ComplaintStatusChip(complaint.status.displayName())
            }
            Spacer(Modifier.height(6.dp))
            Text(complaint.issueType.displayName(), style = MaterialTheme.typography.bodyMedium)
            Text(sdf.format(Date(complaint.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
