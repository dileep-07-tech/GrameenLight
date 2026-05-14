package com.grameenlight.domain.model

data class EnergyStats(
    val month: String,
    val savedKwh: Float,
    val savedCost: Float   // in INR
)

// Mock monthly energy savings data
val mockEnergyStats = listOf(
    EnergyStats("Jan", 120f, 720f),
    EnergyStats("Feb", 95f, 570f),
    EnergyStats("Mar", 140f, 840f),
    EnergyStats("Apr", 110f, 660f),
    EnergyStats("May", 180f, 1080f),
    EnergyStats("Jun", 160f, 960f),
)
