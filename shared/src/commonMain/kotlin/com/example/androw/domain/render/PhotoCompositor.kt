package com.example.androw.domain.render

/**
 * Vendor-neutral contract for compositing captured photos into the final JPG.
 *
 * The renderer lives behind this interface so domain/use cases stay free of
 * Bitmap/Canvas (Android) types, and so a fake can drive tests without a real
 * image pipeline (AGENTS.md: interfaces at hardware/image boundaries).
 *
 * Implementation (Bitmap/Canvas) lives in :androidApp.
 */
interface PhotoCompositor {

    /**
     * Composites [photoPaths] into the active [frame] and writes the result as a
     * JPEG to [outputPath].
     *
     * Returns the byte size of the written file, or a failure if decoding,
     * compositing, or encoding failed. The renderer never deletes the source
     * photos: the ORIGINALs stay untouched on disk (image-processing skill).
     *
     * Output writes must be recoverable: write to a temp file then atomically
     * rename, so a crash never leaves a truncated final JPG that could later be
     * mistaken for a valid deliverable.
     */
    suspend fun composite(
        photoPaths: List<String>,
        frame: FrameSpec,
        outputPath: String,
    ): Result<Long>
}

/**
 * Frame geometry the compositor needs, resolved from the active frame template.
 *
 * Pure data: no Android types, safe to construct in common tests.
 */
data class FrameSpec(
    val frameId: String,
    val version: Int,
    val outputWidth: Int,
    val outputHeight: Int,
    val backgroundPath: String?,
    val slots: List<SlotSpec>,
)

/**
 * Where one captured photo goes inside the frame.
 */
data class SlotSpec(
    val index: Int,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val rotationDegrees: Float = 0f,
)
