package com.grameenlight.data.local.dao

import androidx.room.*
import com.grameenlight.data.local.entity.ComplaintEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintDao {

    @Query("SELECT * FROM complaints ORDER BY timestamp DESC")
    fun getAllComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE id = :complaintId")
    suspend fun getComplaintById(complaintId: String): ComplaintEntity?

    @Query("SELECT * FROM complaints WHERE poleId = :poleId ORDER BY timestamp DESC")
    fun getComplaintsForPole(poleId: Int): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity)

    @Update
    suspend fun updateComplaint(complaint: ComplaintEntity)

    @Query("SELECT COUNT(*) FROM complaints WHERE status = 'Fixed'")
    fun getFixedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM complaints")
    fun getTotalCount(): Flow<Int>
}
