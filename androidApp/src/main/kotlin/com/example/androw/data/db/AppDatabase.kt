package com.example.androw.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.androw.data.db.dao.FrameDao
import com.example.androw.data.db.dao.PrintJobDao
import com.example.androw.data.db.dao.SessionDao
import com.example.androw.data.db.dao.SyncJobDao
import com.example.androw.data.db.entity.FrameEntity
import com.example.androw.data.db.entity.FrameSlotEntity
import com.example.androw.data.db.entity.PrintJobEntity
import com.example.androw.data.db.entity.SessionAssetEntity
import com.example.androw.data.db.entity.SessionEntity
import com.example.androw.data.db.entity.SyncJobEntity

/**
 * The single local database. It is the source of truth during an event
 * (SRS §10.1); remote sync and printing are derived from it, never authoritative.
 *
 * Schema history:
 * - v1: sessions, session_assets, print_jobs, sync_jobs
 * - v2: adds frames + frame_slots (image rendering needs frame geometry)
 *
 * Migrations are explicit and additive. A destructive fallback would discard
 * queued uploads on an app update, which SRS FR-263 forbids.
 */
@Database(
    entities = [
        SessionEntity::class,
        SessionAssetEntity::class,
        PrintJobEntity::class,
        SyncJobEntity::class,
        FrameEntity::class,
        FrameSlotEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(EnumConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao

    abstract fun printJobDao(): PrintJobDao

    abstract fun syncJobDao(): SyncJobDao

    abstract fun frameDao(): FrameDao

    companion object {
        const val NAME: String = "androw.db"

        /** v1 -> v2: frame templates and their slots. Purely additive. */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `frames` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `version` INTEGER NOT NULL,
                        `width` INTEGER NOT NULL,
                        `height` INTEGER NOT NULL,
                        `dpi` INTEGER NOT NULL,
                        `background_path` TEXT,
                        `is_active` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `frame_slots` (
                        `id` TEXT NOT NULL,
                        `frame_id` TEXT NOT NULL,
                        `slot_index` INTEGER NOT NULL,
                        `x` INTEGER NOT NULL,
                        `y` INTEGER NOT NULL,
                        `width` INTEGER NOT NULL,
                        `height` INTEGER NOT NULL,
                        `rotation` REAL NOT NULL,
                        `scale` REAL NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}

