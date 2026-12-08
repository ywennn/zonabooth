package com.example.androw.domain.repository

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset

/**
 * Fake remote for tests and offline development. Simulates a backend that
 * upserts metadata and accepts asset uploads into an in-memory store.
 */
class FakeRemoteSyncDataSource : RemoteSyncDataSource {

    val sessions = mutableListOf<Session>()
    val uploads = mutableListOf<String>()   // remote paths written, in order
    val activatedTokens = mutableListOf<String>()

    var failUploads: Boolean = false

    override suspend fun upsertSession(session: Session): Result<Unit> {
        sessions.removeAll { it.id == session.id }
        sessions += session
        return Result.success(Unit)
    }

    override suspend fun uploadAsset(asset: SessionAsset): Result<String> {
        if (failUploads) {
            return Result.failure(IllegalStateException("Simulated upload failure"))
        }
        val ext = asset.localPath.substringAfterLast('.', "bin")
        val path = assetRemotePath(asset.sessionId, asset.type.name, asset.id, ext)
        uploads += path
        return Result.success(path)
    }

    override suspend fun activateShareToken(sessionId: String): Result<Unit> {
        activatedTokens += sessionId
        return Result.success(Unit)
    }
}
