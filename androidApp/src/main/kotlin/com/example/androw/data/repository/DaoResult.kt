package com.example.androw.data.repository

/**
 * Wraps a DAO operation in a [Result] so the domain layer never sees a raw
 * exception; the error message names the operation for operator-facing diagnostics.
 */
internal inline fun <T> wrap(what: String, block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: Exception) {
        Result.failure(IllegalStateException("$what failed: ${e.message}", e))
    }
