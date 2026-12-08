package com.example.androw.domain.model

/**
 * Represents a single asset (photo, video, gif) belonging to a session.
 * Assets are stored locally first, then optionally synced to cloud.
 */
data class SessionAsset(
    val id: String = IdGenerator.newId(),
    val sessionId: String,
    val type: SessionAssetType,
    val localPath: String,
    val remotePath: String? = null,
    val mimeType: String,
    val fileSize: Long = 0,
    val status: AssetStatus = AssetStatus.LOCAL_ONLY,
    val createdAt: Long = nowMillis(),
    val retryCount: Int = 0,
)

/**
 * Types of assets a session can produce.
 */
enum class SessionAssetType {
    ORIGINAL,      // Original capture from camera
    RENDERED_JPG,  // Final composited JPG
    GIF,           // Animated GIF (MP4 fallback)
    MP4,           // MP4 Video
}

/**
 * Sync status for individual assets.
 */
enum class AssetStatus {
    LOCAL_ONLY,   // Only stored on device
    QUEUED,       // Waiting to be synced
    SYNCING,      // Currently uploading
    SYNCED,       // Successfully uploaded to cloud
    FAILED,       // Sync failed (retryable)
}
