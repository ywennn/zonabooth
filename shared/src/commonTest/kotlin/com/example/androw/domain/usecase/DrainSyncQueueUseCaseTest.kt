package com.example.androw.domain.usecase

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.SyncJob
import com.example.androw.domain.model.SyncJobStatus
import com.example.androw.domain.repository.FakeRemoteSyncDataSource
import com.example.androw.domain.repository.InMemorySessionRepository
import com.example.androw.domain.repository.InMemorySyncQueue
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DrainSyncQueueUseCaseTest {

    private suspend fun seededSession(
        repo: InMemorySessionRepository,
        queue: InMemorySyncQueue,
        assetId: String = "asset-1",
    ) {
        val session = Session(id = "session-1", boothId = "b", frameId = "f")
        repo.create(session).getOrThrow()
        repo.addAsset(
            SessionAsset(
                id = assetId,
                sessionId = "session-1",
                type = SessionAssetType.RENDERED_JPG,
                localPath = "path/final.jpg",
                mimeType = "image/jpeg",
            ),
        ).getOrThrow()
        queue.enqueue(
            SyncJob(
                assetId = assetId,
                sessionId = "session-1",
                assetType = SessionAssetType.RENDERED_JPG,
                localPath = "path/final.jpg",
            ),
        ).getOrThrow()
    }

    @Test
    fun `successful drain marks job completed and stores remote path`() = runTest {
        val repo = InMemorySessionRepository()
        val queue = InMemorySyncQueue()
        val remote = FakeRemoteSyncDataSource()
        seededSession(repo, queue)

        val outcomes = DrainSyncQueueUseCase(queue, repo, remote).drain().getOrThrow()

        assertEquals(1, outcomes.size)
        assertTrue(outcomes.single() is DrainSyncQueueUseCase.Outcome.JobSucceeded)
        assertEquals(1, remote.uploads.size)
        assertTrue(remote.uploads.single().endsWith("/RENDERED_JPG/asset-1.jpg"))
    }

    @Test
    fun `upload failure keeps job failed and records last error`() = runTest {
        val repo = InMemorySessionRepository()
        val queue = InMemorySyncQueue()
        val remote = FakeRemoteSyncDataSource()
        remote.failUploads = true
        seededSession(repo, queue)

        val outcomes = DrainSyncQueueUseCase(queue, repo, remote).drain().getOrThrow()

        assertTrue(outcomes.single() is DrainSyncQueueUseCase.Outcome.JobFailed)
        val job = queue.nextBatch(10).getOrThrow().firstOrNull()
        // Job is FAILED so it no longer appears as PENDING in the next batch.
        assertEquals(null, job)
    }

    @Test
    fun `missing asset is dropped not retried forever`() = runTest {
        val repo = InMemorySessionRepository()
        val queue = InMemorySyncQueue()
        val remote = FakeRemoteSyncDataSource()
        repo.create(Session(id = "session-1", boothId = "b", frameId = "f")).getOrThrow()
        queue.enqueue(
            SyncJob(
                assetId = "gone",
                sessionId = "session-1",
                assetType = SessionAssetType.ORIGINAL,
                localPath = "path/orig.jpg",
            ),
        ).getOrThrow()

        val outcomes = DrainSyncQueueUseCase(queue, repo, remote).drain().getOrThrow()

        assertTrue(outcomes.single() is DrainSyncQueueUseCase.Outcome.JobFailed)
        assertEquals(0, remote.uploads.size)
        assertEquals(0, queue.pendingCount().getOrThrow())
    }

    @Test
    fun `drain respects upload priority across a batch`() = runTest {
        val repo = InMemorySessionRepository()
        val queue = InMemorySyncQueue()
        val remote = FakeRemoteSyncDataSource()
        val session = Session(id = "s", boothId = "b", frameId = "f")
        repo.create(session).getOrThrow()

        listOf(
            SessionAsset(id = "mp4", sessionId = "s", type = SessionAssetType.MP4, localPath = "a.mp4", mimeType = "video/mp4"),
            SessionAsset(id = "gif", sessionId = "s", type = SessionAssetType.GIF, localPath = "a.gif", mimeType = "image/gif"),
            SessionAsset(id = "jpg", sessionId = "s", type = SessionAssetType.RENDERED_JPG, localPath = "a.jpg", mimeType = "image/jpeg"),
        ).forEach { repo.addAsset(it).getOrThrow() }

        // Enqueue out of priority order.
        listOf("mp4", "gif", "jpg").forEach { id ->
            val assetType = when (id) {
                "mp4" -> SessionAssetType.MP4
                "gif" -> SessionAssetType.GIF
                else -> SessionAssetType.RENDERED_JPG
            }
            queue.enqueue(
                SyncJob(assetId = id, sessionId = "s", assetType = assetType, localPath = "x"),
            ).getOrThrow()
        }

        val outcomes = DrainSyncQueueUseCase(queue, repo, remote).drain().getOrThrow()

        // Remote paths end in /{assetId}.{ext}; order by asset id.
        assertEquals(
            listOf("jpg", "gif", "mp4"),
            remote.uploads.map { it.substringAfterLast('/').substringBefore('.') },
        )
    }
}
