package com.example.androw.domain.repository

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset

/**
 * Contract for uploading finished sessions and assets to the remote backend.
 *
 * Kept in the domain layer so business logic never depends on a concrete SDK
 * (Supabase, Firebase, ...). The Android adapter lives in :androidMain.
 *
 * Security rule (SRS §5.3, §11, backend-sync skill): this interface only ever
 * receives a limited-scope credential. A service-role / admin key must never be
 * passed in here or embedded in the app.
 */
interface RemoteSyncDataSource {

    /**
     * Creates or updates remote session metadata by client `session.id` so a
     * retried upload is idempotent (SRS §10.2).
     */
    suspend fun upsertSession(session: Session): Result<Unit>

    /**
     * Uploads an asset to a deterministic remote path derived from stable IDs so
     * a retry overwrites the same object instead of duplicating it.
     * Returns the remote path that was written.
     */
    suspend fun uploadAsset(asset: SessionAsset): Result<String>

    /**
     * Activates a share token only after its files are confirmed present, so a
     * QR code is never shown for files that are not actually available (FR-132,
     * FR-133, backend-sync skill).
     */
    suspend fun activateShareToken(sessionId: String): Result<Unit>
}

/** Deterministic remote object path for an asset (backend-sync skill). */
fun assetRemotePath(
    sessionId: String,
    assetType: String,
    assetId: String,
    extension: String,
): String = "sessions/$sessionId/$assetType/$assetId.$extension"
