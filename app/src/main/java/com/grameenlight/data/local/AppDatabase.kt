package com.grameenlight.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.grameenlight.data.local.dao.ComplaintDao
import com.grameenlight.data.local.dao.PoleDao
import com.grameenlight.data.local.entity.ComplaintEntity
import com.grameenlight.data.local.entity.PoleEntity

@Database(
    entities = [PoleEntity::class, ComplaintEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun poleDao(): PoleDao
    abstract fun complaintDao(): ComplaintDao
}
