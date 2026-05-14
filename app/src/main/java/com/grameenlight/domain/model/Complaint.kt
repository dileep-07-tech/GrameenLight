package com.grameenlight.domain.model

data class Complaint(
    val id: String,
    val poleId: Int,
    val issueType: IssueType,
    val status: ComplaintStatus,
    val timestamp: Long,
    val description: String
)

enum class IssueType {
    FUSED, DAYTIME_ON, NOT_WORKING;

    fun displayName() = when (this) {
        FUSED -> "Fused / Broken"
        DAYTIME_ON -> "ON During Daytime"
        NOT_WORKING -> "Not Working"
    }
}

enum class ComplaintStatus {
    PENDING, ASSIGNED, UNDER_REPAIR, FIXED;

    fun displayName() = when (this) {
        PENDING -> "Pending"
        ASSIGNED -> "Assigned"
        UNDER_REPAIR -> "Under Repair"
        FIXED -> "Fixed"
    }

    fun stepIndex() = ordinal  // 0..3
}
