package com.example.androw.data.file

import android.content.Context
import com.example.androw.data.repository.wrap
import java.io.File

/**
 * Manages the local file layout for a photobooth session (SRS §6, FR-026).
 *
 * Directory layout (offline-first, under app-private external storage):
 * ```
 * files/sessions/{sessionId}/originals/   raw camera captures (never modified)
 * files/sessions/{sessionId}/rendered/    composited JPG (the deliverable)
 * files/sessions/{sessionId}/assets/      GIF / MP4 derivatives
 * ```
 *
 * The original capture is written before any processing, so a crash during
 * render/print/upload never destroys the source photo (FR-026, FR-035).
 */
class SessionStorage(private val context: Context) {

    /** Root directory holding every session; created lazily. */
    private fun sessionsRoot(): File =
        File(context.filesDir, "sessions").apply { if (!exists()) mkdirs() }

    fun originalsDir(sessionId: String): File =
        sessionDir(sessionId, "originals")

    fun renderedDir(sessionId: String): File =
        sessionDir(sessionId, "rendered")

    fun assetsDir(sessionId: String): File =
        sessionDir(sessionId, "assets")

    private fun sessionDir(sessionId: String, child: String): File =
        File(sessionsRoot(), sessionId)
            .apply { if (!exists()) mkdirs() }
            .resolve(child)
            .apply { if (!exists()) mkdirs() }

    /**
     * Writes [bytes] as the [index]-th original capture and returns its path.
     * Used immediately after a camera shot so the source is never memory-only.
     */
    fun writeOriginal(sessionId: String, index: Int, bytes: ByteArray): Result<String> =
        wrap("write original $index") {
            val file = originalsDir(sessionId).resolve("shot_%03d.jpg".format(index))
            file.writeBytes(bytes)
            file.absolutePath
        }

    /** Writes the composited JPG and returns its path. */
    fun writeRendered(sessionId: String, filename: String, bytes: ByteArray): Result<String> =
        wrap("write rendered") {
            val file = renderedDir(sessionId).resolve(filename)
            file.writeBytes(bytes)
            file.absolutePath
        }

    /** Writes a GIF/MP4 derivative and returns its path. */
    fun writeDerivative(sessionId: String, filename: String, bytes: ByteArray): Result<String> =
        wrap("write derivative") {
            val file = assetsDir(sessionId).resolve(filename)
            file.writeBytes(bytes)
            file.absolutePath
        }

    /**
     * Reads a file at [path] (absolute). Returns failure if missing — never null
     * masquerading as empty — so the caller can distinguish the two.
     */
    fun readFile(path: String): Result<ByteArray> = wrap("read $path") {
        val file = File(path)
        if (!file.exists()) error("file not found: $path")
        file.readBytes()
    }

    /** Size in bytes of [path], or 0 if it does not exist. */
    fun fileSize(path: String): Long {
        val file = File(path)
        return if (file.exists()) file.length() else 0L
    }

    /**
     * Deletes a session's files and removes the session directory. Used for
     * retention expiry or a user-requested deletion (addendum FR-244/FR-246).
     */
    fun deleteSession(sessionId: String): Result<Unit> = wrap("delete session files") {
        val dir = File(sessionsRoot(), sessionId)
        if (dir.exists()) dir.deleteRecursively()
    }

    /** Total bytes used by all sessions, surfaced on the operator dashboard. */
    fun totalBytesUsed(): Long = sessionsRoot().walkTopDown()
        .filter { it.isFile }
        .sumOf { it.length() }
}
