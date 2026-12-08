package com.example.androw.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.androw.data.db.entity.SessionAssetEntity
import com.example.androw.data.db.entity.SessionEntity
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.model.UploadStatus
import kotlinx.coroutines.flow.Flow

/**
 * DAO for sessions and their assets.
 *
 * The "unfinished" query returns every session not yet in a terminal state;
 * [com.example.androw.domain.session.SessionManager] turns those into
 * RECOVERY_REQUIRED on startup (SRS §10.3). Filtering in SQL avoids loading the
 * whole table just to find a handful of in-flight sessions.
 */
@Dao
interface SessionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: SessionEntity)

    @Update
    suspend fun updateSession(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getById(id: String): SessionEntity?

    @Query("SELECT * FROM sessions WHERE share_token = :shareToken LIMIT 1")
    suspend fun getByShareToken(shareToken: String): SessionEntity?

    @Query("SELECT * FROM sessions WHERE id = :id")
    fun observeById(id: String): Flow<SessionEntity?>

    @Query("SELECT * FROM sessions ORDER BY started_at DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE status = :status ORDER BY started_at DESC")
    fun observeByStatus(status: SessionStatus): Flow<List<SessionEntity>>

    @Query(
        """
        UPDATE sessions
        SET status = :status,
            completed_at = COALESCE(:completedAt, completed_at)
        WHERE id = :id
        """,
    )
    suspend fun updateStatus(id: String, status: SessionStatus, completedAt: Long?)

    @Query("UPDATE sessions SET upload_status = :uploadStatus WHERE id = :id")
    suspend fun updateUploadStatus(id: String, uploadStatus: UploadStatus)

    @Query(
        """
        SELECT * FROM sessions
        WHERE status NOT IN ('DONE', 'FAILED')
        ORDER BY started_at ASC
        """,
    )
    suspend fun findUnfinished(): List<SessionEntity>

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteById(id: String)

    // --- Assets ---

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAsset(asset: SessionAssetEntity)

    @Update
    suspend fun updateAsset(asset: SessionAssetEntity)

    @Query("SELECT * FROM session_assets WHERE session_id = :sessionId ORDER BY created_at ASC")
    suspend fun assetsForSession(sessionId: String): List<SessionAssetEntity>

    @Query("SELECT * FROM session_assets WHERE id = :assetId LIMIT 1")
    suspend fun assetById(assetId: String): SessionAssetEntity?
}
