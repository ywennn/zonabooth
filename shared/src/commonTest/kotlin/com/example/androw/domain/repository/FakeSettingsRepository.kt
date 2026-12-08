package com.example.androw.domain.repository

import com.example.androw.domain.model.BoothSettings
import com.example.androw.domain.model.DeviceConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Minimal in-memory settings store for domain-level tests.
 */
class FakeSettingsRepository : SettingsRepository {

    private val _settings = MutableStateFlow(BoothSettings())

    override fun observeSettings(): Flow<BoothSettings> = _settings.asStateFlow()

    override suspend fun getSettings(): BoothSettings = _settings.value


    override suspend fun updateSettings(settings: BoothSettings): Result<Unit> {
        _settings.value = settings
        return Result.success(Unit)
    }

    override suspend fun getDeviceConfig(): DeviceConfig = DeviceConfig()

    override suspend fun updateDeviceConfig(config: DeviceConfig): Result<Unit> =
        Result.success(Unit)

    private var pinHash: String? = null

    override suspend fun setPinHash(hash: String?): Result<Unit> {
        pinHash = hash
        // Keep BoothSettings in sync so pinHash lookups match the real
        // SettingsRepositoryImpl contract (which mirrors the stored hash).
        _settings.value = _settings.value.copy(pinHash = hash)
        return Result.success(Unit)
    }

    override suspend fun verifyPinHash(rawPin: String): Boolean =
        pinHash != null && pinHash == rawPin

    private var failures = 0

    override suspend fun registerPinFailure(): PinAttemptState {
        failures++
        // Keep the fake simple: lock out after 5 attempts.
        return PinAttemptState(attempts = failures, lockedOut = failures >= 5)
    }

    override suspend fun resetPinFailures() {
        failures = 0
    }
}
