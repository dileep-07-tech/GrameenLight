package com.grameenlight.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "poles")
data class PoleEntity(
    @PrimaryKey val id: Int,
    val status: String,       // "Working", "Fused", "DaytimeOn"
    val location: String,
    val installedDate: Long
)
