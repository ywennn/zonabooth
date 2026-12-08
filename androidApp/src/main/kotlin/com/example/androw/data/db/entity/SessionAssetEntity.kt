package com.example.androw.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.androw.domain.model.AssetStatus
import com.example.androw.domain.model.SessionAssetType

/**
 * Room representation of [com.example.androw.domain.model.SessionAsset].
 *
 * The FK to `sessions` has no ON DELETE CASCADE on purpose: nothing may delete a
 * stored photo as a side effect. Retention/removal is done by explicit repository
 * calls (SRS FR-035, addendum FR-244/FR-246).
 */
@Entity(
    tableName = "session_assets",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
        ),
    ],
    indices = [
        Index(value = ["session_id"]),
        Index(value = ["session_id", "status"]),
    ],
)
data class SessionAssetEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "session_id")
    val sessionId: String,
    val type: SessionAssetType,
    @ColumnInfo(name = "local_path")
    val localPath: String,
    @ColumnInfo(name = "remote_path")
    val remotePath: String?,
    @ColumnInfo(name = "mime_type")
    val mimeType: String,
    @ColumnInfo(name = "file_size")
    val fileSize: Long,
    val status: AssetStatus,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "retry_count")
    val retryCount: Int,
)
