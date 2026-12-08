package com.example.androw.domain.repository

import com.example.androw.domain.model.BoothSettings
import com.example.androw.domain.model.DeviceConfig
import kotlinx.coroutines.flow.Flow

/**
 * Access to operator/booth configuration backed by DataStore on Android.
 *
 * The plaintext PIN is never persisted here; only a hash (SRS §5.3, FR-003,
 * addendum FR-212). This repository exposes a pre-hashed value.
 */
interface SettingsRepository {

    fun observeSettings(): Flow<BoothSettings>

    suspend fun getSettings(): BoothSettings

    suspend fun updateSettings(settings: BoothSettings): Result<Unit>

    suspend fun getDeviceConfig(): DeviceConfig

    suspend fun updateDeviceConfig(config: DeviceConfig): Result<Unit>

    /** Sets a new PIN by hashing it; `null` clears the operator PIN. */
    suspend fun setPinHash(hash: String?): Result<Unit>

    suspend fun verifyPinHash(rawPin: String): Boolean

    /**
     * Records a failed PIN attempt and reports whether the operator is
     * temporarily locked out (addendum FR-213).
     */
    suspend fun registerPinFailure(): PinAttemptState

    suspend fun resetPinFailures()
}

data class PinAttemptState(
    val attempts: Int,
    val lockedOut: Boolean,
)
