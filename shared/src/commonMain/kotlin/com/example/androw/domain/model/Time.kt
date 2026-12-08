package com.example.androw.domain.model

/**
 * Cross-platform wall-clock time in epoch milliseconds.
 * Implemented per platform (androidMain actual) to keep domain free of
 * java.time / kotlinx-datetime assumptions until a time library is chosen.
 */
expect fun nowMillis(): Long
