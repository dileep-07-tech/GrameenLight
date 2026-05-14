package com.grameenlight.ui.screens.reportissue

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.domain.model.IssueType
import com.grameenlight.ui.components.GlTopBar
import com.grameenlight.viewmodel.ComplaintViewModel

@Composable
fun ReportIssueScreen(
    poleId: Int,
    onSubmitted: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ComplaintViewModel = hiltViewModel()
) {
    val submittedId by viewModel.submittedComplaintId.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    var selectedIssue by remember { mutableStateOf<IssueType?>(null) }
    var description by remember { mutableStateOf("") }

    LaunchedEffect(submittedId) {
        submittedId?.let { id ->
            viewModel.clearSubmission()
            onSubmitted(id)
        }
    }

    Scaffold(topBar = { GlTopBar(title = "Report Issue", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pole badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ElectricBolt, null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pole #$poleId", style = MaterialTheme.typography.titleMedium)
            }

            Text("Select Issue Type", style = MaterialTheme.typography.titleSmall)

            val issueOptions = listOf(
                Triple(IssueType.FUSED, Icons.Filled.FlashOff, "Light is broken / no light"),
                Triple(IssueType.DAYTIME_ON, Icons.Filled.WbSunny, "Light stays on during day"),
                Triple(IssueType.NOT_WORKING, Icons.Filled.DoNotDisturb, "Light not working at all")
            )

            issueOptions.forEach { (type, icon, desc) ->
                IssueOption(
                    icon = icon,
                    title = type.displayName(),
                    description = desc,
                    selected = selectedIssue == type,
                    onClick = { selectedIssue = type }
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Additional Details (optional)") },
                placeholder = { Text("Describe what you see...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    selectedIssue?.let { viewModel.submitComplaint(poleId, it, description) }
                },
                enabled = selectedIssue != null && !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.large
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Send, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Submit Report", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun IssueOption(
    icon: ImageVector,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .then(
                androidx.compose.ui.Modifier
                    .clip(RoundedCornerShape(16.dp))
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(description, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (selected) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
    }
}
