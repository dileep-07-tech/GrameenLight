package com.grameenlight.ui.screens.energyanalytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.grameenlight.domain.model.mockEnergyStats
import com.grameenlight.ui.components.EnergyBarChart
import com.grameenlight.ui.components.GlCard
import com.grameenlight.ui.components.GlTopBar
import com.grameenlight.ui.theme.StatusGreen

@Composable
fun EnergyAnalyticsScreen(onBack: () -> Unit) {
    val totalKwh = mockEnergyStats.sumOf { it.savedKwh.toDouble() }.toFloat()
    val totalSaved = mockEnergyStats.sumOf { it.savedCost.toDouble() }.toFloat()
    val co2Kg = totalKwh * 0.82f   // India grid emission factor approx 0.82 kg CO2 per kWh

    Scaffold(topBar = { GlTopBar(title = "Energy Analytics", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary row
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EnergySummaryCard(
                    icon = Icons.Filled.FlashOn,
                    label = "Energy Saved",
                    value = "${totalKwh.toInt()} kWh",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                EnergySummaryCard(
                    icon = Icons.Filled.Savings,
                    label = "Cost Saved",
                    value = "₹${totalSaved.toInt()}",
                    tint = StatusGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            EnergySummaryCard(
                icon = Icons.Filled.Cloud,
                label = "CO₂ Reduced",
                value = "${co2Kg.toInt()} kg",
                tint = Color(0xFF00796B),
                modifier = Modifier.fillMaxWidth()
            )

            // Bar chart
            GlCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "Monthly Energy Saved (kWh)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(20.dp))
                    EnergyBarChart(
                        data = mockEnergyStats,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )
                }
            }

            // Monthly breakdown
            GlCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("Monthly Breakdown", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(12.dp))
                    mockEnergyStats.forEach { stat ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stat.month, style = MaterialTheme.typography.bodyMedium)
                            Text("${stat.savedKwh.toInt()} kWh",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary)
                            Text("₹${stat.savedCost.toInt()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StatusGreen)
                        }
                        if (stat != mockEnergyStats.last()) HorizontalDivider(thickness = 0.5.dp)
                    }
                }
            }

            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun EnergySummaryCard(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    GlCard(modifier = modifier) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium, color = tint)
            }
        }
    }
}
