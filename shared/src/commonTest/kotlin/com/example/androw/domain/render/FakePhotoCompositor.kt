package com.example.androw.domain.render

import com.example.androw.domain.render.FrameSpec
import com.example.androw.domain.render.PhotoCompositor

/**
 * In-memory compositor for tests and development.
 *
 * Records the calls it received and returns a configurable size, so the
 * use-case ordering guarantees (write JPG before marking DONE, never delete
 * originals, never record an empty file) can be asserted without a real
 * Bitmap/Canvas pipeline.
 */
class FakePhotoCompositor(
    private val outputSize: Long = 1024L,
    private val failWith: Throwable? = null,
) : PhotoCompositor {

    val renderedOutputs = mutableListOf<String>()
    val lastPhotoPaths = mutableListOf<String>()
    var lastFrame: FrameSpec? = null

    override suspend fun composite(
        photoPaths: List<String>,
        frame: FrameSpec,
        outputPath: String,
    ): Result<Long> {
        lastPhotoPaths.clear()
        lastPhotoPaths.addAll(photoPaths)
        lastFrame = frame
        failWith?.let { return Result.failure(it) }
        renderedOutputs.add(outputPath)
        return Result.success(outputSize)
    }
}
