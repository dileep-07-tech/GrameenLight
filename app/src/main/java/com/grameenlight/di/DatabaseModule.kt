package com.grameenlight.di

import android.content.Context
import androidx.room.Room
import com.grameenlight.data.local.AppDatabase
import com.grameenlight.data.local.dao.ComplaintDao
import com.grameenlight.data.local.dao.PoleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "grameenlight.db").build()

    @Provides
    fun providePoleDao(db: AppDatabase): PoleDao = db.poleDao()

    @Provides
    fun provideComplaintDao(db: AppDatabase): ComplaintDao = db.complaintDao()
}
