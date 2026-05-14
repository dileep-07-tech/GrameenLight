package com.grameenlight.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val poleId: Int,
    val issueType: String,    // "Fused", "DaytimeOn", "NotWorking"
    val status: String,       // "Pending", "Assigned", "UnderRepair", "Fixed"
    val timestamp: Long,
    val description: String = ""
)
