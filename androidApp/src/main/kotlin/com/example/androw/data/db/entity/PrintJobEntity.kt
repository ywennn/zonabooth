package com.example.androw.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.androw.domain.model.PaperSize
import com.example.androw.domain.model.PrintJobStatus

/**
 * Room representation of [com.example.androw.domain.model.PrintJob].
 *
 * Print state lives here, deliberately separate from the session's own status,
 * so a printer failure can never flip a finished session to FAILED (SRS §3.3,
 * FR-035, FR-124).
 */
@Entity(
    tableName = "print_jobs",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
        ),
    ],
    indices = [
        Index(value = ["session_id"]),
        Index(value = ["status"]),
    ],
)
data class PrintJobEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "session_id")
    val sessionId: String,
    @ColumnInfo(name = "asset_id")
    val assetId: String,
    @ColumnInfo(name = "printer_id")
    val printerId: String,
    val copies: Int,
    @ColumnInfo(name = "paper_size")
    val paperSize: PaperSize,
    val status: PrintJobStatus,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long?,
    @ColumnInfo(name = "error_message")
    val errorMessage: String?,
    @ColumnInfo(name = "retry_count")
    val retryCount: Int,
)
