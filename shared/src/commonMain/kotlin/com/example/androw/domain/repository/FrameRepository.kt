package com.example.androw.domain.repository

import com.example.androw.domain.model.Frame
import com.example.androw.domain.model.FrameSlot
import kotlinx.coroutines.flow.Flow

/**
 * Persistence contract for frame templates and their photo slots.
 *
 * A session stores `frameId` plus `frameVersion` so later frame edits cannot
 * corrupt results from earlier sessions (SRS FR-047, FR-048).
 */
interface FrameRepository {

    suspend fun save(frame: Frame): Result<Unit>

    suspend fun getById(id: String): Result<Frame?>

    /** The single frame that visitors may currently pick (SRS FR-090). */
    suspend fun activeFrame(): Result<Frame?>

    fun observeActive(): Flow<Frame?>

    fun observeAll(): Flow<List<Frame>>

    /** Activates one frame and deactivates the others for the booth. */
    suspend fun setActive(id: String): Result<Unit>

    suspend fun setSlots(frameId: String, slots: List<FrameSlot>): Result<Unit>

    suspend fun slotsFor(frameId: String): Result<List<FrameSlot>>

    /** Copy a frame and its slots into a new, independent frame (FR-046, FR-233). */
    suspend fun duplicate(id: String, newName: String): Result<Frame>

    suspend fun delete(id: String): Result<Unit>
}
