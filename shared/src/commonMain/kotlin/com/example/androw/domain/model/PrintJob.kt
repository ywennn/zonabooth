package com.example.androw.domain.model

/**
 * Represents a print job for a session.
 */
data class PrintJob(
    val id: String = IdGenerator.newId(),
    val sessionId: String,
    val assetId: String,
    val printerId: String,
    val copies: Int = 1,
    val paperSize: PaperSize,
    val status: PrintJobStatus = PrintJobStatus.PENDING,
    val createdAt: Long = nowMillis(),
    val completedAt: Long? = null,
    val errorMessage: String? = null,
    val retryCount: Int = 0,
)

/**
 * Standard photo paper sizes.
 */
enum class PaperSize {
    TWO_R,
    THREE_R,
    FOUR_R,
    FIVE_R,
    SIX_R,
    STRIP_2X6,  // 2"x6" strip (4 photos typical)
    STRIP_4X6,  // 4"x6" strip
}

/**
 * Print job status.
 */
enum class PrintJobStatus {
    PENDING,
    PRINTING,
    COMPLETED,
    FAILED,
    CANCELLED,
}
