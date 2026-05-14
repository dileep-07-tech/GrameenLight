package com.grameenlight.data.local.dao

import androidx.room.*
import com.grameenlight.data.local.entity.PoleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PoleDao {

    @Query("SELECT * FROM poles ORDER BY id ASC")
    fun getAllPoles(): Flow<List<PoleEntity>>

    @Query("SELECT * FROM poles WHERE id = :poleId")
    suspend fun getPoleById(poleId: Int): PoleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(poles: List<PoleEntity>)

    @Update
    suspend fun updatePole(pole: PoleEntity)

    @Query("SELECT COUNT(*) FROM poles")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM poles WHERE status = 'Working'")
    fun getWorkingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM poles WHERE status = 'Fused'")
    fun getFusedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM poles WHERE status = 'DaytimeOn'")
    fun getDaytimeOnCount(): Flow<Int>
}
