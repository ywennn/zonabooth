package com.example.androw.data.db

import com.example.androw.data.db.entity.FrameEntity
import com.example.androw.data.db.entity.FrameSlotEntity
import com.example.androw.data.db.entity.PrintJobEntity
import com.example.androw.data.db.entity.SessionAssetEntity
import com.example.androw.data.db.entity.SessionEntity
import com.example.androw.data.db.entity.SyncJobEntity
import com.example.androw.domain.model.Frame
import com.example.androw.domain.model.FrameSlot
import com.example.androw.domain.model.PrintJob
import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SyncJob

/**
 * Mapping between Room entities and domain models.
 *
 * Kept explicit (not in the entity classes) so entities remain pure storage
 * types and the domain layer never sees an Android/Room type.
 */
internal object EntityMappers {

    fun Session.toEntity(): SessionEntity = SessionEntity(
        id = id,
        boothId = boothId,
        frameId = frameId,
        frameVersion = frameVersion,
        startedAt = startedAt,
        completedAt = completedAt,
        status = status,
        shareToken = shareToken,
        uploadStatus = uploadStatus,
    )

    fun SessionEntity.toDomain(): Session = Session(
        id = id,
        boothId = boothId,
        frameId = frameId,
        frameVersion = frameVersion,
        startedAt = startedAt,
        completedAt = completedAt,
        status = status,
        shareToken = shareToken,
        uploadStatus = uploadStatus,
    )

    fun SessionAsset.toEntity(): SessionAssetEntity = SessionAssetEntity(
        id = id,
        sessionId = sessionId,
        type = type,
        localPath = localPath,
        remotePath = remotePath,
        mimeType = mimeType,
        fileSize = fileSize,
        status = status,
        createdAt = createdAt,
        retryCount = retryCount,
    )

    fun SessionAssetEntity.toDomain(): SessionAsset = SessionAsset(
        id = id,
        sessionId = sessionId,
        type = type,
        localPath = localPath,
        remotePath = remotePath,
        mimeType = mimeType,
        fileSize = fileSize,
        status = status,
        createdAt = createdAt,
        retryCount = retryCount,
    )

    fun SyncJob.toEntity(): SyncJobEntity = SyncJobEntity(
        assetId = assetId,
        id = id,
        sessionId = sessionId,
        assetType = assetType,
        localPath = localPath,
        remotePath = remotePath,
        status = status,
        attempts = attempts,
        lastAttemptAt = lastAttemptAt,
        lastError = lastError,
        createdAt = createdAt,
    )

    fun SyncJobEntity.toDomain(): SyncJob = SyncJob(
        assetId = assetId,
        id = id,
        sessionId = sessionId,
        assetType = assetType,
        localPath = localPath,
        remotePath = remotePath,
        status = status,
        attempts = attempts,
        lastAttemptAt = lastAttemptAt,
        lastError = lastError,
        createdAt = createdAt,
    )

    fun PrintJob.toEntity(): PrintJobEntity = PrintJobEntity(
        id = id,
        sessionId = sessionId,
        assetId = assetId,
        printerId = printerId,
        copies = copies,
        paperSize = paperSize,
        status = status,
        createdAt = createdAt,
        completedAt = completedAt,
        errorMessage = errorMessage,
        retryCount = retryCount,
    )

    fun PrintJobEntity.toDomain(): PrintJob = PrintJob(
        id = id,
        sessionId = sessionId,
        assetId = assetId,
        printerId = printerId,
        copies = copies,
        paperSize = paperSize,
        status = status,
        createdAt = createdAt,
        completedAt = completedAt,
        errorMessage = errorMessage,
        retryCount = retryCount,
    )

    // --- Frames ---

    fun Frame.toEntity(): FrameEntity = FrameEntity(
        id = id,
        name = name,
        version = version,
        width = width,
        height = height,
        dpi = dpi,
        backgroundPath = backgroundPath,
        isActive = isActive,
    )

    fun FrameEntity.toDomain(): Frame = Frame(
        id = id,
        name = name,
        version = version,
        width = width,
        height = height,
        dpi = dpi,
        backgroundPath = backgroundPath,
        isActive = isActive,
    )

    fun FrameSlot.toEntity(): FrameSlotEntity = FrameSlotEntity(
        id = id,
        frameId = frameId,
        index = index,
        x = x,
        y = y,
        width = width,
        height = height,
        rotation = rotation,
        scale = scale,
    )

    fun FrameSlotEntity.toDomain(): FrameSlot = FrameSlot(
        id = id,
        frameId = frameId,
        index = index,
        x = x,
        y = y,
        width = width,
        height = height,
        rotation = rotation,
        scale = scale,
    )
}
