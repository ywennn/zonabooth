package com.example.androw.domain.model

/**
 * Represents a sync job for uploading assets to cloud.
 * Uses asset.id as idempotency key to prevent duplicates on retry.
 */
data class SyncJob(
    val id: String = IdGenerator.newId(),
    val assetId: String,              // Also serves as idempotency key
    val sessionId: String,
    val assetType: SessionAssetType,
    val localPath: String,
    val remotePath: String? = null,
    val status: SyncJobStatus = SyncJobStatus.PENDING,
    val attempts: Int = 0,
    val lastAttemptAt: Long? = null,
    val lastError: String? = null,
    val createdAt: Long = nowMillis(),
)

enum class SyncJobStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
}
