package com.example.androw.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.androw.data.db.entity.PrintJobEntity
import com.example.androw.domain.model.PrintJobStatus
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the print queue. Kept independent from session status so a printer
 * failure never marks a session FAILED (SRS §3.3, FR-035).
 */
@Dao
interface PrintJobDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(job: PrintJobEntity)

    @Query("SELECT * FROM print_jobs WHERE id = :id")
    suspend fun getById(id: String): PrintJobEntity?

    @Query("SELECT * FROM print_jobs WHERE id = :id")
    fun observeById(id: String): Flow<PrintJobEntity?>

    @Query("SELECT * FROM print_jobs WHERE status = :status ORDER BY created_at ASC")
    fun observeByStatus(status: PrintJobStatus): Flow<List<PrintJobEntity>>

    @Query("SELECT * FROM print_jobs WHERE session_id = :sessionId ORDER BY created_at ASC")
    fun observeBySession(sessionId: String): Flow<List<PrintJobEntity>>

    @Query(
        """
        UPDATE print_jobs
        SET status = :status,
            error_message = COALESCE(:errorMessage, error_message),
            completed_at = COALESCE(:completedAt, completed_at)
        WHERE id = :id
        """,
    )
    suspend fun updateStatus(
        id: String,
        status: PrintJobStatus,
        errorMessage: String?,
        completedAt: Long?,
    )

    @Query("UPDATE print_jobs SET retry_count = retry_count + 1 WHERE id = :id")
    suspend fun incrementRetry(id: String)

    @Query("DELETE FROM print_jobs WHERE id = :id")
    suspend fun deleteById(id: String)
}
