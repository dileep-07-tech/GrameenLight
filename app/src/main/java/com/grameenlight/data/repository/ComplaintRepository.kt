package com.grameenlight.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.grameenlight.data.local.dao.ComplaintDao
import com.grameenlight.data.local.entity.ComplaintEntity
import com.grameenlight.domain.model.Complaint
import com.grameenlight.domain.model.ComplaintStatus
import com.grameenlight.domain.model.IssueType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ComplaintRepository @Inject constructor(
    private val complaintDao: ComplaintDao,
    private val firestore: FirebaseFirestore
) {

    private val complaintsCollection = firestore.collection("complaints")

    fun getAllComplaints(): Flow<List<Complaint>> =
        complaintDao.getAllComplaints().map { list -> list.map { it.toDomain() } }

    suspend fun getComplaintById(id: String): Complaint? =
        complaintDao.getComplaintById(id)?.toDomain()

    fun getComplaintsForPole(poleId: Int): Flow<List<Complaint>> =
        complaintDao.getComplaintsForPole(poleId).map { list -> list.map { it.toDomain() } }

    suspend fun submitComplaint(poleId: Int, issueType: IssueType, description: String): String {
        val id = "GRL-${UUID.randomUUID().toString().take(8).uppercase()}"
        val entity = ComplaintEntity(
            id = id,
            poleId = poleId,
            issueType = issueType.name,
            status = ComplaintStatus.PENDING.name,
            timestamp = System.currentTimeMillis(),
            description = description
        )
        // Save locally
        complaintDao.insertComplaint(entity)

        // Sync to Firestore (best-effort, won't crash if offline)
        runCatching {
            complaintsCollection.document(id).set(
                mapOf(
                    "id" to id,
                    "poleId" to poleId,
                    "issueType" to issueType.name,
                    "status" to ComplaintStatus.PENDING.name,
                    "timestamp" to entity.timestamp,
                    "description" to description
                )
            ).await()
        }
        return id
    }

    suspend fun advanceStatus(complaintId: String) {
        val complaint = complaintDao.getComplaintById(complaintId) ?: return
        val nextStatus = when (complaint.status) {
            "PENDING" -> "ASSIGNED"
            "ASSIGNED" -> "UNDER_REPAIR"
            "UNDER_REPAIR" -> "FIXED"
            else -> return
        }
        complaintDao.updateComplaint(complaint.copy(status = nextStatus))

        // Sync updated status to Firestore (best-effort)
        runCatching {
            complaintsCollection.document(complaintId)
                .update("status", nextStatus)
                .await()
        }
    }

    fun getFixedCount(): Flow<Int> = complaintDao.getFixedCount()
    fun getTotalCount(): Flow<Int> = complaintDao.getTotalCount()

    private fun ComplaintEntity.toDomain() = Complaint(
        id = id,
        poleId = poleId,
        issueType = when (issueType) {
            "FUSED" -> IssueType.FUSED
            "DAYTIME_ON" -> IssueType.DAYTIME_ON
            "NOT_WORKING" -> IssueType.NOT_WORKING
            else -> IssueType.NOT_WORKING
        },
        status = when (status) {
            "PENDING" -> ComplaintStatus.PENDING
            "ASSIGNED" -> ComplaintStatus.ASSIGNED
            "UNDER_REPAIR" -> ComplaintStatus.UNDER_REPAIR
            "FIXED" -> ComplaintStatus.FIXED
            else -> ComplaintStatus.PENDING
        },
        timestamp = timestamp,
        description = description
    )
}

