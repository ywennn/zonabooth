package com.example.androw.domain.model

/**
 * Status of the session lifecycle.
 */
enum class SessionStatus {
    CREATED,
    CAPTURING,
    PAUSED,        // Camera disconnected; waiting for reconnect
    REVIEW,
    RETAKE,
    RENDERING,
    DONE,
    FAILED,
    RECOVERY_REQUIRED,
}

/**
 * Upload status for cloud synchronization.
 */
enum class UploadStatus {
    PENDING,
    IN_PROGRESS,
    UPLOADED,
    FAILED,
}

/**
 * Represents a photobooth session from start to finish.
 * All IDs are UUIDs for idempotency and retry safety.
 * Timestamps are stored as epoch milliseconds (compatible across platforms).
 */
data class Session(
    val id: String = IdGenerator.newId(),
    val boothId: String,
    val frameId: String,
    val frameVersion: Int = 1,
    val startedAt: Long = nowMillis(),
    val completedAt: Long? = null,
    val status: SessionStatus = SessionStatus.CREATED,
    val shareToken: String = generateShareToken(),
    val uploadStatus: UploadStatus = UploadStatus.PENDING,
)
