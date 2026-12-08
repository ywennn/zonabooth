package com.example.androw.domain.repository

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.model.UploadStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory [SessionRepository] used by domain tests. Holds rows in a map so
 * SessionManager transition/persistence behaviour can be asserted without Room.
 */
class InMemorySessionRepository : SessionRepository {

    private val sessions = LinkedHashMap<String, Session>()
    private val assets = mutableListOf<SessionAsset>()
    private val _all = MutableStateFlow<List<Session>>(emptyList())

    private fun refresh() {
        _all.value = sessions.values.toList()
    }

    override suspend fun create(session: Session): Result<Unit> {
        sessions[session.id] = session
        refresh()
        return Result.success(Unit)
    }

    override suspend fun update(session: Session): Result<Unit> {
        if (!sessions.containsKey(session.id)) {
            return Result.failure(IllegalStateException("Session not found: ${session.id}"))
        }
        sessions[session.id] = session
        refresh()
        return Result.success(Unit)
    }

    override suspend fun getById(id: String): Result<Session?> =
        Result.success(sessions[id])

    override suspend fun findByShareToken(shareToken: String): Result<Session?> =
        Result.success(sessions.values.firstOrNull { it.shareToken == shareToken })

    override fun observeById(id: String): Flow<Session?> = MutableStateFlow(sessions[id])

    override fun observeAll(): Flow<List<Session>> = _all.asStateFlow()

    override fun observeByStatus(status: SessionStatus): Flow<List<Session>> =
        MutableStateFlow(sessions.values.filter { it.status == status })

    override suspend fun updateStatus(
        id: String,
        status: SessionStatus,
        completedAt: Long?,
    ): Result<Unit> {
        val current = sessions[id]
            ?: return Result.failure(IllegalStateException("Session not found: $id"))
        sessions[id] = current.copy(
            status = status,
            completedAt = completedAt ?: current.completedAt,
        )
        refresh()
        return Result.success(Unit)
    }

    override suspend fun updateUploadStatus(id: String, uploadStatus: UploadStatus): Result<Unit> {
        val current = sessions[id]
            ?: return Result.failure(IllegalStateException("Session not found: $id"))
        sessions[id] = current.copy(uploadStatus = uploadStatus)
        refresh()
        return Result.success(Unit)
    }

    override suspend fun addAsset(asset: SessionAsset): Result<Unit> {
        assets += asset
        return Result.success(Unit)
    }

    override suspend fun updateAsset(asset: SessionAsset): Result<Unit> {
        val index = assets.indexOfFirst { it.id == asset.id }
        if (index < 0) return Result.failure(IllegalStateException("Asset not found: ${asset.id}"))
        assets[index] = asset
        return Result.success(Unit)
    }

    override suspend fun assetsForSession(sessionId: String): Result<List<SessionAsset>> =
        Result.success(assets.filter { it.sessionId == sessionId })

    override suspend fun findUnfinished(): Result<List<Session>> =
        Result.success(sessions.values.filter { it.status in ACTIVE_STATES })

    override suspend fun delete(id: String): Result<Unit> {
        sessions.remove(id)
        refresh()
        return Result.success(Unit)
    }

    companion object {
        private val ACTIVE_STATES = setOf(
            SessionStatus.CREATED,
            SessionStatus.CAPTURING,
            SessionStatus.PAUSED,
            SessionStatus.REVIEW,
            SessionStatus.RETAKE,
            SessionStatus.RENDERING,
        )
    }
}
