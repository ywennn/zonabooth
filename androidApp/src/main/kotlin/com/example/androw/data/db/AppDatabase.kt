package com.example.androw.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.androw.data.db.dao.PrintJobDao
import com.example.androw.data.db.dao.SessionDao
import com.example.androw.data.db.dao.SyncJobDao
import com.example.androw.data.db.entity.PrintJobEntity
import com.example.androw.data.db.entity.SessionAssetEntity
import com.example.androw.data.db.entity.SessionEntity
import com.example.androw.data.db.entity.SyncJobEntity

/**
 * The single local database. It is the source of truth during an event
 * (SRS §10.1); remote sync and printing are derived from it, never authoritative.
 *
 * Version 1 is the initial schema. Future schema changes must ship a migration
 * (never a destructive fallback in release) so queued uploads survive an app
 * update (SRS FR-263).
 */
@Database(
    entities = [
        SessionEntity::class,
        SessionAssetEntity::class,
        PrintJobEntity::class,
        SyncJobEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(EnumConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao

    abstract fun printJobDao(): PrintJobDao

    abstract fun syncJobDao(): SyncJobDao

    companion object {
        const val NAME: String = "androw.db"
    }
}
