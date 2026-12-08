package com.example.androw.data.remote

import com.example.androw.BuildConfig
import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.repository.RemoteSyncDataSource
import com.example.androw.domain.repository.assetRemotePath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Supabase adapter for [RemoteSyncDataSource].
 *
 * Uses the plain REST API (PostgREST + Storage) over HttpURLConnection instead
 * of the supabase-kt SDK: zero new dependencies, no kapt/KSP, small method
 * surface, and it keeps this file the ONLY place that knows the wire format.
 * On this low-RAM build machine fewer dependencies also means faster builds.
 *
 * Configuration (SRS section 5.3):
 * - SUPABASE_URL and SUPABASE_ANON_KEY are injected from local.properties via
 *   BuildConfig; the file is gitignored so nothing is ever committed.
 * - The anon key is safe in the APK ONLY because bucket policies/RLS restrict
 *   what an anonymous device may write. A service-role key must NEVER appear
 *   here (AGENTS.md, SRS security rules).
 *
 * Idempotency (SRS section 10.2, FR-155):
 * - upsertSession posts the row keyed by session.id (on_conflict=session_id)
 *   so a retried upload overwrites instead of duplicating.
 * - uploadAsset writes to assetRemotePath() derived from stable IDs, so a retry
 *   overwrites the same storage object.
 */
class SupabaseRemoteSyncDataSource(
    private val baseUrl: String = BuildConfig.SUPABASE_URL,
    private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY,
) : RemoteSyncDataSource {

    /** Storage bucket for session assets (private bucket, SRS section 5.3). */
    private val bucket = "sessions"

    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && anonKey.isNotBlank()

    override suspend fun upsertSession(session: Session): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(isConfigured) { "Supabase is not configured (SUPABASE_URL / SUPABASE_ANON_KEY missing)" }
            val body = JSONObject().apply {
                put("session_id", session.id)
                put("booth_id", session.boothId)
                put("frame_id", session.frameId)
                put("frame_version", session.frameVersion)
                put("started_at", session.startedAt)
                put("completed_at", session.completedAt ?: JSONObject.NULL)
                put("status", session.status.name)
                put("share_token", session.shareToken)
                put("upload_status", session.uploadStatus.name)
            }
            request(
                method = "POST",
                url = "$baseUrl/rest/v1/sessions",
                contentType = "application/json",
                body = body.toString().toByteArray(),
                extraHeaders = mapOf(
                    "Prefer" to "resolution=merge-duplicates",
                    "X-Client-Info" to "androw-photobooth/1.0",
                ),
            )
        }
    }

    override suspend fun uploadAsset(asset: SessionAsset): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(isConfigured) { "Supabase is not configured (SUPABASE_URL / SUPABASE_ANON_KEY missing)" }
            val file = File(asset.localPath)
            if (!file.exists()) {
                throw IOException("Local file missing: ${asset.localPath}")
            }
            val remotePath = asset.remotePath ?: assetRemotePath(
                sessionId = asset.sessionId,
                assetType = asset.type.name.lowercase(),
                assetId = asset.id,
                extension = extensionFor(asset.mimeType),
            )
            request(
                method = "POST",
                url = "$baseUrl/storage/v1/object/$bucket/$remotePath",
                contentType = asset.mimeType,
                body = file.readBytes(),
                extraHeaders = mapOf(
                    "x-upsert" to "true",
                ),
            )
            remotePath
        }
    }

    /**
     * Activates the share token only after the files are confirmed present.
     *
     * Calls the `activate_share` RPC (defined in supabase/schema.sql) instead of
     * updating the row directly, so the "only expose a QR for files that really
     * exist" rule is enforced server-side and cannot be bypassed by a stale
     * client (FR-132, FR-133).
     */
    override suspend fun activateShareToken(sessionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(isConfigured) { "Supabase is not configured (SUPABASE_URL / SUPABASE_ANON_KEY missing)" }
            val body = JSONObject().apply { put("p_session_id", sessionId) }
            request(
                method = "POST",
                url = "$baseUrl/rest/v1/rpc/activate_share",
                contentType = "application/json",
                body = body.toString().toByteArray(),
            )
        }
    }

    /**
     * Performs one HTTP request and maps non-2xx responses to exceptions.
     *
     * Failures are surfaced, never swallowed (AGENTS.md): the caller
     * (DrainSyncQueueUseCase) decides whether a job is retried or given up.
     */
    private fun request(
        method: String,
        url: String,
        contentType: String,
        body: ByteArray,
        extraHeaders: Map<String, String> = emptyMap(),
    ) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            doOutput = true
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("apikey", anonKey)
            setRequestProperty("Authorization", "Bearer $anonKey")
            setRequestProperty("Content-Type", contentType)
            extraHeaders.forEach { (name, value) -> setRequestProperty(name, value) }
        }
        try {
            connection.outputStream.use { it.write(body) }
            val code = connection.responseCode
            if (code !in 200..299) {
                val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IOException("Supabase HTTP $code: $errorBody")
            }
            // Drain the stream so the connection can be pooled.
            connection.inputStream?.use { it.readBytes() }
            return
        } finally {
            connection.disconnect()
        }
    }

    private fun extensionFor(mimeType: String): String = when {
        mimeType.contains("jpeg", ignoreCase = true) -> "jpg"
        mimeType.contains("png", ignoreCase = true) -> "png"
        mimeType.contains("gif", ignoreCase = true) -> "gif"
        mimeType.contains("mp4", ignoreCase = true) -> "mp4"
        else -> "bin"
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 120_000
    }
}
