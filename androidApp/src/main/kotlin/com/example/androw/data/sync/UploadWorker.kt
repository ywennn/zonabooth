package com.example.androw.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.androw.domain.usecase.DrainSyncQueueUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Uploads queued session assets to the remote backend via WorkManager.
 *
 * This is the Android-specific wrapper around the domain's
 * [DrainSyncQueueUseCase]; all business logic (idempotency, priority ordering,
 * asset-missing handling) lives in the domain layer and is testable without Android.
 *
 * Retry semantics:
 * - [DrainSyncQueueUseCase.drain] marks each job COMPLETED or FAILED individually,
 *   so a successful drain means the batch was processed; the caller reschedules
 *   the worker whenever more assets may remain.
 * - A failed drain retries with WorkManager backoff up to [MAX_RETRIES], then
 *   gives up (the jobs stay FAILED in the outbox for a later manual retry).
 */
class UploadWorker(
    context: Context,
    params: WorkerParameters,
    private val drainSyncQueueUseCase: DrainSyncQueueUseCase,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        drainSyncQueueUseCase.drain().fold(
            onSuccess = { Result.success() },
            onFailure = {
                if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.failure()
            },
        )
    }

    companion object {
        /** Exponential backoff max attempts before giving up (bounded retry). */
        const val MAX_RETRIES = 5
        const val UNIQUE_NAME = "upload_worker"
    }
}

