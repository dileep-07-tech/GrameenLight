package com.grameenlight.ui.screens.home

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.ui.components.GlCard
import com.grameenlight.ui.theme.*
import com.grameenlight.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onViewPoles: () -> Unit,
    onViewPoleMap: () -> Unit,
    onTrackComplaints: () -> Unit,
    onViewAnalytics: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val username by viewModel.username.collectAsState(initial = "")
    val working by viewModel.workingCount.collectAsState(initial = 0)
    val fused by viewModel.fusedCount.collectAsState(initial = 0)
    val daytimeOn by viewModel.daytimeOnCount.collectAsState(initial = 0)
    val fixedCount by viewModel.fixedComplaintsCount.collectAsState(initial = 0)
    val totalCount by viewModel.totalComplaintsCount.collectAsState(initial = 0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Hello, ${username.ifBlank { "Friend" }} \uD83D\uDC4B",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "GrameenLight",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Village Streetlight Monitor",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Pole status summary
        Text(
            text = "Pole Status",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("Working", working.toString(), StatusGreen, StatusGreenLight, Modifier.weight(1f))
            StatCard("Fused", fused.toString(), StatusRed, StatusRedLight, Modifier.weight(1f))
            StatCard("Day ON", daytimeOn.toString(), StatusYellow, StatusYellowLight, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))

        // Complaints summary
        GlCard(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Complaints", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$totalCount", style = MaterialTheme.typography.headlineSmall)
                }
                VerticalDivider(Modifier.height(40.dp).width(1.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("Resolved", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$fixedCount", style = MaterialTheme.typography.headlineSmall,
                        color = StatusGreen)
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // Navigation tiles
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            NavTile(
                icon = Icons.Filled.GridView,
                title = "View All Poles",
                subtitle = "See status of every streetlight pole",
                color = MaterialTheme.colorScheme.primaryContainer,
                onClick = onViewPoles
            )
            NavTile(
                icon = Icons.Filled.Map,
                title = "Pole Map",
                subtitle = "Colour-coded village map of all poles",
                color = MaterialTheme.colorScheme.primaryContainer,
                onClick = onViewPoleMap
            )
            NavTile(
                icon = Icons.Filled.Assignment,
                title = "Track Complaints",
                subtitle = "Check progress of submitted reports",
                color = MaterialTheme.colorScheme.secondaryContainer,
                onClick = onTrackComplaints
            )
            NavTile(
                icon = Icons.Filled.FlashOn,
                title = "Energy Analytics",
                subtitle = "Monthly energy savings overview",
                color = MaterialTheme.colorScheme.tertiaryContainer,
                onClick = onViewAnalytics
            )
        }

        Spacer(Modifier.height(32.dp))
        Spacer(Modifier.navigationBarsPadding())
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    textColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = textColor)
            Text(label, style = MaterialTheme.typography.labelMedium, color = textColor.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun NavTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    GlCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
