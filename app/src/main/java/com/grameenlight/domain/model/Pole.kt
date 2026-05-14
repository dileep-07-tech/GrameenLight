package com.grameenlight.domain.model

data class Pole(
    val id: Int,
    val status: PoleStatus,
    val location: String,
    val installedDate: Long
)

enum class PoleStatus {
    WORKING, FUSED, DAYTIME_ON;

    fun displayName() = when (this) {
        WORKING -> "Working"
        FUSED -> "Fused"
        DAYTIME_ON -> "ON during Day"
    }
}
