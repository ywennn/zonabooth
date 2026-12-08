package com.example.androw.domain.usecase

import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.repository.InMemorySessionRepository
import com.example.androw.domain.repository.InMemorySyncQueue
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EnqueueUploadUseCaseTest {

    @Test
    fun `re-enqueuing the same asset never duplicates a job`() = runTest {
        val queue = InMemorySyncQueue()
        val useCase = EnqueueUploadUseCase(queue, InMemorySessionRepository())
        val asset = SessionAsset(
            id = "asset-1",
            sessionId = "session-1",
            type = SessionAssetType.RENDERED_JPG,
            localPath = "path/final.jpg",
            mimeType = "image/jpeg",
        )

        useCase.invoke(asset).getOrThrow()
        useCase.invoke(asset).getOrThrow()

        assertEquals(1, queue.pendingCount().getOrThrow())
    }

    @Test
    fun `already synced asset is skipped`() = runTest {
        val queue = InMemorySyncQueue()
        val useCase = EnqueueUploadUseCase(queue, InMemorySessionRepository())
        val asset = SessionAsset(
            id = "asset-1",
            sessionId = "session-1",
            type = SessionAssetType.RENDERED_JPG,
            localPath = "path/final.jpg",
            mimeType = "image/jpeg",
            remotePath = "remote/path/final.jpg",
        )

        useCase.invoke(asset).getOrThrow()

        assertEquals(0, queue.pendingCount().getOrThrow())
    }

    @Test
    fun `invokeAll queues in upload priority order JPG GIF ORIGINAL MP4`() = runTest {
        val queue = InMemorySyncQueue()
        val repo = InMemorySessionRepository()
        val useCase = EnqueueUploadUseCase(queue, repo)
        val sessionId = "session-1"

        val assets = listOf(
            SessionAsset(id = "mp4", sessionId = sessionId, type = SessionAssetType.MP4, localPath = "a.mp4", mimeType = "video/mp4"),
            SessionAsset(id = "orig", sessionId = sessionId, type = SessionAssetType.ORIGINAL, localPath = "a.jpg", mimeType = "image/jpeg"),
            SessionAsset(id = "gif", sessionId = sessionId, type = SessionAssetType.GIF, localPath = "a.gif", mimeType = "image/gif"),
            SessionAsset(id = "jpg", sessionId = sessionId, type = SessionAssetType.RENDERED_JPG, localPath = "a_final.jpg", mimeType = "image/jpeg"),
        )
        assets.forEach { repo.addAsset(it).getOrThrow() }

        val queued = useCase.invokeAll(sessionId).getOrThrow()

        assertEquals(4, queued)
        val batch = queue.nextBatch(10).getOrThrow().map { it.assetId }
        assertEquals(listOf("jpg", "gif", "orig", "mp4"), batch)
    }
}
