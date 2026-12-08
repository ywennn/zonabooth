package com.example.androw.data.repository

import com.example.androw.data.db.EntityMappers.toDomain
import com.example.androw.data.db.EntityMappers.toEntity
import com.example.androw.data.db.dao.SessionDao
import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.model.UploadStatus
import com.example.androw.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Room-backed [SessionRepository]. This is the source of truth during an event
 * (SRS §10.1); remote sync and printing are derived, never authoritative.
 *
 * Every write is a plain local write. Network availability is irrelevant here,
 * which is what lets capture/render work fully offline (FR-150/FR-151).
 */
class SessionRepositoryImpl(
    private val dao: SessionDao,
) : SessionRepository {

    override suspend fun create(session: Session): Result<Unit> = wrap("create session") {
        dao.insertSession(session.toEntity())
    }

    override suspend fun update(session: Session): Result<Unit> = wrap("update session") {
        dao.updateSession(session.toEntity())
    }

    override suspend fun getById(id: String): Result<Session?> = wrap("load session") {
        dao.getById(id)?.toDomain()
    }

    override suspend fun findByShareToken(shareToken: String): Result<Session?> =
        wrap("lookup by share token") {
            dao.getByShareToken(shareToken)?.toDomain()
        }

    override fun observeById(id: String): Flow<Session?> =
        dao.observeById(id).map { it?.toDomain() }

    override fun observeAll(): Flow<List<Session>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeByStatus(status: SessionStatus): Flow<List<Session>> =
        dao.observeByStatus(status).map { list -> list.map { it.toDomain() } }

    override suspend fun updateStatus(
        id: String,
        status: SessionStatus,
        completedAt: Long?,
    ): Result<Unit> = wrap("update session status") {
        dao.updateStatus(id, status, completedAt)
    }

    override suspend fun updateUploadStatus(id: String, uploadStatus: UploadStatus): Result<Unit> =
        wrap("update upload status") {
            dao.updateUploadStatus(id, uploadStatus)
        }

    override suspend fun addAsset(asset: SessionAsset): Result<Unit> = wrap("add asset") {
        dao.insertAsset(asset.toEntity())
    }

    override suspend fun updateAsset(asset: SessionAsset): Result<Unit> = wrap("update asset") {
        dao.updateAsset(asset.toEntity())
    }

    override suspend fun assetsForSession(sessionId: String): Result<List<SessionAsset>> =
        wrap("load assets") {
            dao.assetsForSession(sessionId).map { it.toDomain() }
        }

    override suspend fun findUnfinished(): Result<List<Session>> = wrap("find unfinished") {
        dao.findUnfinished().map { it.toDomain() }
    }

    override suspend fun delete(id: String): Result<Unit> = wrap("delete session") {
        dao.deleteById(id)
    }
}
