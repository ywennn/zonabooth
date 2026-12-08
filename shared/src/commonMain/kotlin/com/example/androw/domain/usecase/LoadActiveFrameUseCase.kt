package com.example.androw.domain.usecase

import com.example.androw.domain.model.Frame
import com.example.androw.domain.model.FrameSlot
import com.example.androw.domain.render.FrameSpec
import com.example.androw.domain.render.SlotSpec
import com.example.androw.domain.repository.FrameRepository

/**
 * Resolves the single frame visitors are allowed to pick (SRS FR-090: the booth
 * shows one active frame) and maps it to the geometry the compositor needs.
 *
 * Kept in the domain so the mapping rules (active frame only, slots ordered by
 * index) are unit-testable without Android or Room.
 */
class LoadActiveFrameUseCase(
    private val frames: FrameRepository,
) {

    suspend fun invoke(): Result<FrameSpec> {
        val frame = frames.activeFrame().getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("No active frame configured"))

        val slots = frames.slotsFor(frame.id).getOrElse { return Result.failure(it) }
        if (slots.isEmpty()) {
            return Result.failure(IllegalStateException("Active frame ${frame.id} has no photo slots"))
        }

        return Result.success(frame.toSpec(slots))
    }

    /** Loads every selectable frame for the operator Frame screen (FR-013). */
    suspend fun observeAll() = frames.observeAll()
}

/**
 * Pure mapping from a [Frame] plus its ordered [FrameSlot] list to compositor
 * geometry. Exposed as a top-level function so operator screens (frame preview,
 * canvas editor) can build the same spec without duplicating the rule.
 */
fun Frame.toSpec(slots: List<FrameSlot>): FrameSpec = FrameSpec(
    frameId = id,
    version = version,
    outputWidth = width,
    outputHeight = height,
    backgroundPath = backgroundPath,
    slots = slots
        .sortedBy { it.index }
        .map { slot ->
            SlotSpec(
                index = slot.index,
                x = slot.x,
                y = slot.y,
                width = slot.width,
                height = slot.height,
                rotationDegrees = slot.rotation,
            )
        },
)
