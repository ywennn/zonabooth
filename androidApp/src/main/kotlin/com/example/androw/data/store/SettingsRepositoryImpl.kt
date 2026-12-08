package com.example.androw.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.androw.data.repository.wrap
import com.example.androw.domain.model.BoothSettings
import com.example.androw.domain.model.CameraMode
import com.example.androw.domain.model.DeviceConfig
import com.example.androw.domain.model.PaperSize
import com.example.androw.domain.model.PrinterMode
import com.example.androw.domain.repository.PinAttemptState
import com.example.androw.domain.repository.SettingsRepository
import java.security.MessageDigest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val MAX_PIN_FAILURES = 5

/**
 * Preferences-style DataStore for operator/booth configuration.
 *
 * Only the SHA-256 hash of the operator PIN is ever persisted, never the
 * plaintext (SRS §5.3, FR-003, addendum FR-212). Failed-PIN attempts are counted
 * here to implement a temporary lockout (addendum FR-213).
 */
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "booth_settings",
)

class SettingsRepositoryImpl(
    private val context: Context,
) : SettingsRepository {

    private object Keys {
        val BOOTH_ID = stringPreferencesKey("booth_id")
        val MAX_RETAKES = intPreferencesKey("max_retakes")
        val PHOTO_COUNT = intPreferencesKey("photo_count")
        val COUNTDOWN = intPreferencesKey("countdown_seconds")
        val RETENTION_DAYS = intPreferencesKey("retention_days")
        val KIOSK_MODE = booleanPreferencesKey("kiosk_mode")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val CAMERA_MODE = stringPreferencesKey("camera_mode")
        val PRINTER_MODE = stringPreferencesKey("printer_mode")
        val PAPER_SIZE = stringPreferencesKey("paper_size")
        val PRINT_COPIES = intPreferencesKey("print_copies")
        val GENERATE_GIF = booleanPreferencesKey("generate_gif")
        val GENERATE_MP4 = booleanPreferencesKey("generate_mp4")
        val PIN_FAILURES = intPreferencesKey("pin_failures")
    }

    override fun observeSettings(): Flow<BoothSettings> =
        context.settingsDataStore.data.map { prefs -> prefs.toBoothSettings() }

    override suspend fun getSettings(): BoothSettings =
        context.settingsDataStore.data.first().toBoothSettings()

    override suspend fun updateSettings(settings: BoothSettings): Result<Unit> =
        wrap("save settings") {
            context.settingsDataStore.edit { prefs ->
                prefs[Keys.BOOTH_ID] = settings.boothId
                prefs[Keys.MAX_RETAKES] = settings.maxRetakes
                prefs[Keys.PHOTO_COUNT] = settings.photoCount
                prefs[Keys.COUNTDOWN] = settings.countdownSeconds
                prefs[Keys.RETENTION_DAYS] = settings.retentionDays
                prefs[Keys.KIOSK_MODE] = settings.kioskMode
                // The PIN hash is only written via setPinHash; we preserve it here.
                prefs[Keys.CAMERA_MODE] = settings.cameraMode.name
                prefs[Keys.PRINTER_MODE] = settings.printerMode.name
                prefs[Keys.PAPER_SIZE] = settings.paperSize.name
                prefs[Keys.PRINT_COPIES] = settings.printCopies
                prefs[Keys.GENERATE_GIF] = settings.generateGif
                prefs[Keys.GENERATE_MP4] = settings.generateMp4
            }
        }

    override suspend fun getDeviceConfig(): DeviceConfig {
        val settings = getSettings()
        return DeviceConfig(
            cameraMode = settings.cameraMode,
            printerMode = settings.printerMode,
        )
    }

    override suspend fun updateDeviceConfig(config: DeviceConfig): Result<Unit> =
        wrap("save device config") {
            context.settingsDataStore.edit { prefs ->
                prefs[Keys.CAMERA_MODE] = config.cameraMode.name
                prefs[Keys.PRINTER_MODE] = config.printerMode.name
            }
        }

    override suspend fun setPinHash(hash: String?): Result<Unit> = wrap("set pin") {
        context.settingsDataStore.edit { prefs ->
            if (hash == null) prefs.remove(Keys.PIN_HASH) else prefs[Keys.PIN_HASH] = hash
            // Changing the PIN clears any in-progress lockout.
            prefs[Keys.PIN_FAILURES] = 0
        }
    }

    override suspend fun verifyPinHash(rawPin: String): Boolean {
        val stored = context.settingsDataStore.data.first()[Keys.PIN_HASH] ?: return false
        return hashPin(rawPin) == stored
    }

    override suspend fun registerPinFailure(): PinAttemptState {
        val attempts = (context.settingsDataStore.data.first()[Keys.PIN_FAILURES] ?: 0) + 1
        context.settingsDataStore.edit { it[Keys.PIN_FAILURES] = attempts }
        return PinAttemptState(attempts = attempts, lockedOut = attempts >= MAX_PIN_FAILURES)
    }

    override suspend fun resetPinFailures() {
        context.settingsDataStore.edit { it[Keys.PIN_FAILURES] = 0 }
    }

    private fun Preferences.toBoothSettings(): BoothSettings = BoothSettings(
        boothId = this[Keys.BOOTH_ID] ?: "booth-01",
        maxRetakes = this[Keys.MAX_RETAKES] ?: 1,
        photoCount = this[Keys.PHOTO_COUNT] ?: 4,
        countdownSeconds = this[Keys.COUNTDOWN] ?: 3,
        retentionDays = this[Keys.RETENTION_DAYS] ?: 7,
        kioskMode = this[Keys.KIOSK_MODE] ?: false,
        pinHash = this[Keys.PIN_HASH],
        cameraMode = runCatching {
            CameraMode.valueOf(this[Keys.CAMERA_MODE] ?: CameraMode.BUILT_IN.name)
        }.getOrDefault(CameraMode.BUILT_IN),
        printerMode = runCatching {
            PrinterMode.valueOf(this[Keys.PRINTER_MODE] ?: PrinterMode.ESC_POS_THERMAL.name)
        }.getOrDefault(PrinterMode.ESC_POS_THERMAL),
        paperSize = runCatching {
            PaperSize.valueOf(this[Keys.PAPER_SIZE] ?: PaperSize.STRIP_4X6.name)
        }.getOrDefault(PaperSize.STRIP_4X6),
        printCopies = this[Keys.PRINT_COPIES] ?: 1,
        generateGif = this[Keys.GENERATE_GIF] ?: true,
        generateMp4 = this[Keys.GENERATE_MP4] ?: true,
    )

    companion object {
        /**
         * SHA-256 of the raw PIN. Used both by [verifyPinHash] and by any UI that
         * calls [setPinHash], so both sides always agree on the representation.
         */
        fun hashPin(rawPin: String): String =
            MessageDigest.getInstance("SHA-256")
                .digest(rawPin.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
    }
}

