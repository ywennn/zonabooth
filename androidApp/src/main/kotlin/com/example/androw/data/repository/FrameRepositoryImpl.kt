package com.example.androw.data.repository

import com.example.androw.data.db.EntityMappers.toDomain
import com.example.androw.data.db.EntityMappers.toEntity
import com.example.androw.data.db.dao.FrameDao
import com.example.androw.domain.model.Frame
import com.example.androw.domain.model.FrameSlot
import com.example.androw.domain.repository.FrameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Room-backed [FrameRepository].
 *
 * Activation is a two-step write (deactivate all, then activate one) so the
 * booth never ends up with two active frames: visitors must see a single
 * choice (SRS FR-090).
 */
class FrameRepositoryImpl(
    private val dao: FrameDao,
) : FrameRepository {

    override suspend fun save(frame: Frame): Result<Unit> = wrap("save frame") {
        dao.upsertFrame(frame.toEntity())
    }

    override suspend fun getById(id: String): Result<Frame?> = wrap("load frame") {
        dao.getById(id)?.toDomain()
    }

    override suspend fun activeFrame(): Result<Frame?> = wrap("load active frame") {
        dao.activeFrame()?.toDomain()
    }

    override fun observeActive(): Flow<Frame?> =
        dao.observeActive().map { it?.toDomain() }

    override fun observeAll(): Flow<List<Frame>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun setActive(id: String): Result<Unit> = wrap("set active frame") {
        dao.deactivateAll()
        dao.activate(id)
    }

    override suspend fun setSlots(frameId: String, slots: List<FrameSlot>): Result<Unit> =
        wrap("set frame slots") {
            dao.deleteSlots(frameId)
            slots.forEach { dao.upsertSlot(it.toEntity()) }
        }

    override suspend fun slotsFor(frameId: String): Result<List<FrameSlot>> =
        wrap("load frame slots") {
            dao.slotsFor(frameId).map { it.toDomain() }
        }

    override suspend fun duplicate(id: String, newName: String): Result<Frame> =
        wrap("duplicate frame") {
            val source = dao.getById(id) ?: error("Frame not found: $id")
            val copy = source.toDomain().copy(
                id = com.example.androw.domain.model.IdGenerator.newId(),
                name = newName,
                version = 1,
                isActive = false,
            )
            dao.upsertFrame(copy.toEntity())
            val slots = dao.slotsFor(id).map { it.toDomain() }
            slots.forEach { slot ->
                dao.upsertSlot(
                    slot.copy(
                        id = com.example.androw.domain.model.IdGenerator.newId(),
                        frameId = copy.id,
                    ).toEntity(),
                )
            }
            copy
        }

    override suspend fun delete(id: String): Result<Unit> = wrap("delete frame") {
        dao.deleteSlots(id)
        dao.deleteById(id)
    }
}
