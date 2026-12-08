package com.example.androw.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.model.UploadStatus

/**
 * Room representation of [com.example.androw.domain.model.Session].
 *
 * Columns use snake_case explicitly so they match the SQL written in the DAOs.
 * `share_token` is unique + indexed because the web download page looks sessions
 * up by it (SRS FR-131/FR-133); `booth_id` and `status` are indexed for the
 * dashboard and recovery queries.
 */
@Entity(
    tableName = "sessions",
    indices = [
        Index(value = ["share_token"], unique = true),
        Index(value = ["booth_id"]),
        Index(value = ["status"]),
    ],
)
data class SessionEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "booth_id")
    val boothId: String,
    @ColumnInfo(name = "frame_id")
    val frameId: String,
    @ColumnInfo(name = "frame_version")
    val frameVersion: Int,
    @ColumnInfo(name = "started_at")
    val startedAt: Long,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long?,
    val status: SessionStatus,
    @ColumnInfo(name = "share_token")
    val shareToken: String,
    @ColumnInfo(name = "upload_status")
    val uploadStatus: UploadStatus,
)
