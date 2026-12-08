package com.example.androw.domain.repository

import com.example.androw.domain.model.Frame
import com.example.androw.domain.model.FrameSlot
import com.example.androw.domain.model.IdGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory [FrameRepository] for domain and presentation tests.
 *
 * Seeds one active frame with the requested number of slots so the visitor flow
 * can be driven end to end without Room or real frame assets.
 */
class FakeFrameRepository(
    slotCount: Int = 4,
    frameWidth: Int = 1200,
    frameHeight: Int = 1800,
) : FrameRepository {

    private val frames = LinkedHashMap<String, Frame>()
    private val slots = LinkedHashMap<String, List<FrameSlot>>()
    private val _active = MutableStateFlow<Frame?>(null)

    init {
        val frame = Frame(
            id = "frame-default",
            name = "Default",
            version = 1,
            width = frameWidth,
            height = frameHeight,
            dpi = 300,
            isActive = true,
        )
        frames[frame.id] = frame
        slots[frame.id] = (0 until slotCount).map { index ->
            FrameSlot(
                id = IdGenerator.newId(),
                frameId = frame.id,
                index = index,
                x = 0,
                y = index * (frameHeight / slotCount.coerceAtLeast(1)),
                width = frameWidth,
                height = frameHeight / slotCount.coerceAtLeast(1),
            )
        }
        _active.value = frame
    }

    override suspend fun save(frame: Frame): Result<Unit> {
        frames[frame.id] = frame
        refreshActive()
        return Result.success(Unit)
    }

    override suspend fun getById(id: String): Result<Frame?> = Result.success(frames[id])

    override suspend fun activeFrame(): Result<Frame?> = Result.success(_active.value)

    override fun observeActive(): Flow<Frame?> = _active.asStateFlow()

    override fun observeAll(): Flow<List<Frame>> =
        MutableStateFlow(frames.values.toList()).asStateFlow()

    override suspend fun setActive(id: String): Result<Unit> {
        frames.keys.toList().forEach { key ->
            frames[key] = frames.getValue(key).copy(isActive = key == id)
        }
        refreshActive()
        return Result.success(Unit)
    }

    override suspend fun setSlots(frameId: String, slots: List<FrameSlot>): Result<Unit> {
        this.slots[frameId] = slots
        return Result.success(Unit)
    }

    override suspend fun slotsFor(frameId: String): Result<List<FrameSlot>> =
        Result.success(slots[frameId].orEmpty())

    override suspend fun duplicate(id: String, newName: String): Result<Frame> {
        val source = frames[id] ?: return Result.failure(IllegalStateException("Frame not found: $id"))
        val copy = source.copy(id = IdGenerator.newId(), name = newName, isActive = false)
        frames[copy.id] = copy
        slots[copy.id] = slots[id].orEmpty().map {
            it.copy(id = IdGenerator.newId(), frameId = copy.id)
        }
        return Result.success(copy)
    }

    override suspend fun delete(id: String): Result<Unit> {
        frames.remove(id)
        slots.remove(id)
        refreshActive()
        return Result.success(Unit)
    }

    private fun refreshActive() {
        _active.value = frames.values.firstOrNull { it.isActive }
    }
}
