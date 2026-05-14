package com.grameenlight.ui.screens.complainttracking

import androidx.compose.foundation.clickable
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
import com.grameenlight.domain.model.ComplaintStatus
import com.grameenlight.ui.components.*
import com.grameenlight.viewmodel.ComplaintViewModel
import java.text.SimpleDateFormat
import java.util.*

private val stepLabels = listOf("Pending", "Assigned", "Repairing", "Fixed")

@Composable
fun ComplaintTrackingScreen(
    onBack: () -> Unit,
    viewModel: ComplaintViewModel = hiltViewModel()
) {
    val complaints by viewModel.allComplaints.collectAsState(initial = emptyList())
    var expandedId by remember { mutableStateOf<String?>(null) }

    Scaffold(topBar = { GlTopBar(title = "Complaint Tracking", onBack = onBack) }) { padding ->
        if (complaints.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Inbox, null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Text("No complaints yet", style = MaterialTheme.typography.titleMedium)
                    Text("Report an issue from any pole.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("${complaints.size} complaints",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp))
                }
                items(complaints, key = { it.id }) { complaint ->
                    ComplaintTrackCard(
                        complaint = complaint,
                        expanded = expandedId == complaint.id,
                        onExpand = {
                            expandedId = if (expandedId == complaint.id) null else complaint.id
                        },
                        onAdvance = { viewModel.advanceStatus(complaint.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ComplaintTrackCard(
    complaint: Complaint,
    expanded: Boolean,
    onExpand: () -> Unit,
    onAdvance: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    GlCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onExpand),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(complaint.id, style = MaterialTheme.typography.labelLarge)
                    Text("Pole #${complaint.poleId} · ${complaint.issueType.displayName()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(sdf.format(Date(complaint.timestamp)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                ComplaintStatusChip(complaint.status.displayName())
                Spacer(Modifier.width(8.dp))
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (expanded) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))

                StepProgressBar(
                    steps = stepLabels,
                    currentStep = complaint.status.stepIndex(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (complaint.status != ComplaintStatus.FIXED) {
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onAdvance,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Filled.Update, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Advance Status")
                    }
                }
            }
        }
    }
}
