package com.example.androw.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.androw.data.db.entity.SyncJobEntity
import com.example.androw.domain.model.SyncJobStatus
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the sync outbox.
 *
 * The ordering in [nextBatch] encodes the upload priority from SRS FR-157:
 * Final JPG -> GIF -> Original Photos -> MP4. Keeping that CASE expression in
 * SQL puts the priority definition in one place rather than scattering it
 * across workers.
 */
@Dao
interface SyncJobDao {

    /**
     * IGNORE (not ABORT) so re-enqueuing an asset whose idempotency key already
     * exists is a no-op, matching the domain's retry contract.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(job: SyncJobEntity): Long

    @Query("SELECT * FROM sync_jobs WHERE asset_id = :assetId LIMIT 1")
    suspend fun getByAssetId(assetId: String): SyncJobEntity?

    @Query("SELECT * FROM sync_jobs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SyncJobEntity?

    @Query(
        """
        SELECT * FROM sync_jobs
        WHERE status = 'PENDING'
        ORDER BY
            CASE asset_type
                WHEN 'RENDERED_JPG' THEN 0
                WHEN 'GIF' THEN 1
                WHEN 'ORIGINAL' THEN 2
                WHEN 'MP4' THEN 3
                ELSE 4
            END ASC,
            created_at ASC
        LIMIT :limit
        """,
    )
    suspend fun nextBatch(limit: Int): List<SyncJobEntity>

    @Query("SELECT * FROM sync_jobs WHERE status = 'PENDING' ORDER BY created_at ASC")
    fun observePending(): Flow<List<SyncJobEntity>>

    @Query("SELECT COUNT(*) FROM sync_jobs WHERE status = 'PENDING'")
    suspend fun pendingCount(): Int

    @Query(
        """
        UPDATE sync_jobs
        SET status = :status,
            last_error = COALESCE(:lastError, last_error),
            attempts = MAX(attempts, :attempts),
            last_attempt_at = COALESCE(:lastAttemptAt, last_attempt_at)
        WHERE id = :id
        """,
    )
    suspend fun updateStatus(
        id: String,
        status: SyncJobStatus,
        lastError: String?,
        attempts: Int,
        lastAttemptAt: Long?,
    )

    @Query("DELETE FROM sync_jobs WHERE id = :id")
    suspend fun deleteById(id: String)
}
