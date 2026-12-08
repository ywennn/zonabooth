package com.example.androw.domain.model

import kotlin.random.Random

/**
 * Platform-agnostic ID generator for commonMain.
 * Produces UUID-v4 formatted random strings without java.util.UUID.
 * Stable, unique IDs are required for idempotent sync retries.
 */
object IdGenerator {

    fun newId(): String = buildString(36) {
        val hex = "0123456789abcdef"
        for (i in 0 until 36) {
            when (i) {
                8, 13, 18, 23 -> append('-')
                14 -> append('4') // UUID version 4
                19 -> append(hex[8 or Random.nextInt(4)]) // variant bits
                else -> append(hex[Random.nextInt(16)])
            }
        }
    }
}

/**
 * Generates a random, non-sequential share token for QR codes.
 * Never derived from the session sequence number (see SRS §11).
 */
fun generateShareToken(): String =
    IdGenerator.newId().replace("-", "").take(16)
