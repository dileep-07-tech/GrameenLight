package com.grameenlight.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.grameenlight.data.local.dao.PoleDao
import com.grameenlight.data.local.entity.PoleEntity
import com.grameenlight.domain.model.Pole
import com.grameenlight.domain.model.PoleStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PoleRepository @Inject constructor(
    private val poleDao: PoleDao,
    private val firestore: FirebaseFirestore
) {

    private val polesCollection = firestore.collection("poles")

    fun getAllPoles(): Flow<List<Pole>> =
        poleDao.getAllPoles().map { list -> list.map { it.toDomain() } }

    suspend fun getPoleById(poleId: Int): Pole? =
        poleDao.getPoleById(poleId)?.toDomain()

    suspend fun seedSampleData() {
        if (poleDao.getCount() > 0) return
        val samplePoles = listOf(
            PoleEntity(1, "Working", "Main Road, Near School", System.currentTimeMillis() - 86400000L * 365),
            PoleEntity(2, "Fused", "Market Street, Stall 3", System.currentTimeMillis() - 86400000L * 200),
            PoleEntity(3, "DaytimeOn", "Panchayat Road", System.currentTimeMillis() - 86400000L * 180),
            PoleEntity(4, "Working", "Temple Lane", System.currentTimeMillis() - 86400000L * 150),
            PoleEntity(5, "Fused", "Water Tank Road", System.currentTimeMillis() - 86400000L * 120),
            PoleEntity(6, "Working", "East Farm Road", System.currentTimeMillis() - 86400000L * 100),
            PoleEntity(7, "DaytimeOn", "North Colony Lane", System.currentTimeMillis() - 86400000L * 90),
            PoleEntity(8, "Working", "Hospital Road", System.currentTimeMillis() - 86400000L * 60),
            PoleEntity(9, "Fused", "Junction Point A", System.currentTimeMillis() - 86400000L * 45),
            PoleEntity(10, "Working", "Bus Stand Road", System.currentTimeMillis() - 86400000L * 30),
            PoleEntity(11, "Working", "Village Square", System.currentTimeMillis() - 86400000L * 20),
            PoleEntity(12, "Fused", "South Lane, End", System.currentTimeMillis() - 86400000L * 10),
        )
        poleDao.insertAll(samplePoles)

        // Sync all poles to Firestore (best-effort)
        runCatching {
            val batch = firestore.batch()
            samplePoles.forEach { pole ->
                val doc = polesCollection.document(pole.id.toString())
                batch.set(doc, mapOf(
                    "id" to pole.id,
                    "status" to pole.status,
                    "location" to pole.location,
                    "installedDate" to pole.installedDate
                ))
            }
            batch.commit().await()
        }
    }

    suspend fun updatePoleStatus(poleId: Int, newStatus: String) {
        // Update locally
        poleDao.getPoleById(poleId)?.let { entity ->
            poleDao.insertAll(listOf(entity.copy(status = newStatus)))
        }
        // Sync to Firestore (best-effort)
        runCatching {
            polesCollection.document(poleId.toString())
                .update("status", newStatus)
                .await()
        }
    }

    fun getWorkingCount(): Flow<Int> = poleDao.getWorkingCount()
    fun getFusedCount(): Flow<Int> = poleDao.getFusedCount()
    fun getDaytimeOnCount(): Flow<Int> = poleDao.getDaytimeOnCount()

    private fun PoleEntity.toDomain() = Pole(
        id = id,
        status = when (status) {
            "Working" -> PoleStatus.WORKING
            "Fused" -> PoleStatus.FUSED
            "DaytimeOn" -> PoleStatus.DAYTIME_ON
            else -> PoleStatus.WORKING
        },
        location = location,
        installedDate = installedDate
    )
}

