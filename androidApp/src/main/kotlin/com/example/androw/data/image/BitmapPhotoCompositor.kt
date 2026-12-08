package com.example.androw.data.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import androidx.exifinterface.media.ExifInterface
import com.example.androw.data.repository.wrap
import com.example.androw.domain.render.FrameSpec
import com.example.androw.domain.render.PhotoCompositor
import com.example.androw.domain.render.SlotSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** Print-quality default for a photobooth deliverable. */
const val DEFAULT_JPEG_QUALITY = 92

/** Bitmap/Canvas compositor. See class doc for the pipeline and memory rules. */
class BitmapPhotoCompositor(
    private val jpegQuality: Int = DEFAULT_JPEG_QUALITY,
) : PhotoCompositor {

    override suspend fun composite(
        photoPaths: List<String>,
        frame: FrameSpec,
        outputPath: String,
    ): Result<Long> = withContext(Dispatchers.IO) {
        wrap("composite photos") {
            require(frame.outputWidth > 0 && frame.outputHeight > 0) {
                "Invalid frame size: ${frame.outputWidth}x${frame.outputHeight}"
            }
            require(photoPaths.isNotEmpty()) { "No photos to composite" }
            require(jpegQuality in 1..100) { "Invalid JPEG quality: $jpegQuality" }

            val canvasBitmap = Bitmap.createBitmap(
                frame.outputWidth,
                frame.outputHeight,
                Bitmap.Config.ARGB_8888,
            )
            try {
                val canvas = Canvas(canvasBitmap)
                // White base so a missing background still yields a printable image.
                canvas.drawColor(Color.WHITE)

                frame.backgroundPath
                    ?.takeIf { it.isNotBlank() && File(it).exists() }
                    ?.let { path -> drawBackground(canvas, path, frame) }

                frame.slots.sortedBy { it.index }.forEachIndexed { i, slot ->
                    val photoPath = photoPaths.getOrNull(i) ?: return@forEachIndexed
                    drawPhotoIntoSlot(canvas, photoPath, slot)
                }

                writeJpegAtomically(canvasBitmap, outputPath)
            } finally {
                canvasBitmap.recycle()
            }
        }
    }

    private fun drawBackground(canvas: Canvas, path: String, frame: FrameSpec) {
        val bitmap = decodeSampled(path, frame.outputWidth, frame.outputHeight) ?: return
        try {
            val target = Rect(0, 0, frame.outputWidth, frame.outputHeight)
            canvas.drawBitmap(bitmap, null, target, Paint(Paint.FILTER_BITMAP_FLAG))
        } finally {
            bitmap.recycle()
        }
    }

    private fun drawPhotoIntoSlot(canvas: Canvas, photoPath: String, slot: SlotSpec) {
        if (!File(photoPath).exists()) return
        val bitmap = decodeSampled(photoPath, slot.width, slot.height) ?: return
        try {
            val slotRect = RectF(
                slot.x.toFloat(),
                slot.y.toFloat(),
                (slot.x + slot.width).toFloat(),
                (slot.y + slot.height).toFloat(),
            )
            val save = canvas.save()
            try {
                if (slot.rotationDegrees != 0f) {
                    canvas.rotate(slot.rotationDegrees, slotRect.centerX(), slotRect.centerY())
                }
                val scale = maxOf(
                    slotRect.width() / bitmap.width,
                    slotRect.height() / bitmap.height,
                )
                val scaledW = bitmap.width * scale
                val scaledH = bitmap.height * scale
                val left = slotRect.centerX() - scaledW / 2f
                val top = slotRect.centerY() - scaledH / 2f
                canvas.clipRect(slotRect)
                val dst = RectF(left, top, left + scaledW, top + scaledH)
                canvas.drawBitmap(bitmap, null, dst, Paint(Paint.FILTER_BITMAP_FLAG))
            } finally {
                canvas.restoreToCount(save)
            }
        } finally {
            bitmap.recycle()
        }
    }
    /** Smallest power-of-two subsample that still covers the target box. */
    private fun calculateInSampleSize(
        sourceWidth: Int,
        sourceHeight: Int,
        targetWidth: Int,
        targetHeight: Int,
    ): Int {
        var sample = 1
        var halfW = sourceWidth
        var halfH = sourceHeight
        while (halfW / 2 >= targetWidth && halfH / 2 >= targetHeight) {
            halfW /= 2
            halfH /= 2
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    /** Decodes with subsampling then applies EXIF orientation. Null if undecodable. */
    private fun decodeSampled(path: String, targetWidth: Int, targetHeight: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                bounds.outWidth,
                bounds.outHeight,
                targetWidth.coerceAtLeast(1),
                targetHeight.coerceAtLeast(1),
            )
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(path, options) ?: return null
        return applyExifOrientation(path, decoded)
    }
    private fun applyExifOrientation(path: String, bitmap: Bitmap): Bitmap {
        val degrees = runCatching {
            when (
                ExifInterface(path).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)

        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        return rotated
    }

    /** Encodes to `<path>.part` then renames; a crash never leaves a half JPG. */
    private fun writeJpegAtomically(bitmap: Bitmap, outputPath: String): Long {
        val target = File(outputPath)
        target.parentFile?.mkdirs()
        val temp = File("$outputPath.part")

        FileOutputStream(temp).use { out ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, out)) {
                error("JPEG encode failed")
            }
            out.flush()
            out.fd.sync()
        }

        if (target.exists() && !target.delete()) {
            temp.delete()
            error("Could not replace existing file: $outputPath")
        }
        if (!temp.renameTo(target)) {
            temp.delete()
            error("Could not move rendered file into place: $outputPath")
        }
        return target.length()
    }
}