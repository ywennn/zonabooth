package com.example.androw.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.SyncJobStatus

/**
 * Room representation of [com.example.androw.domain.model.SyncJob].
 *
 * Idempotency is enforced at the storage layer: `asset_id` is the PRIMARY KEY,
 * so re-enqueuing the same asset on retry can never create a second row
 * (SRS FR-155 / §10.2). A `status` index lets the worker query pending jobs.
 */
@Entity(
    tableName = "sync_jobs",
    indices = [Index(value = ["status"])],
)
data class SyncJobEntity(
    @PrimaryKey
    @ColumnInfo(name = "asset_id")
    val assetId: String,
    val id: String,
    @ColumnInfo(name = "session_id")
    val sessionId: String,
    @ColumnInfo(name = "asset_type")
    val assetType: SessionAssetType,
    @ColumnInfo(name = "local_path")
    val localPath: String,
    @ColumnInfo(name = "remote_path")
    val remotePath: String?,
    val status: SyncJobStatus,
    val attempts: Int,
    @ColumnInfo(name = "last_attempt_at")
    val lastAttemptAt: Long?,
    @ColumnInfo(name = "last_error")
    val lastError: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
)
