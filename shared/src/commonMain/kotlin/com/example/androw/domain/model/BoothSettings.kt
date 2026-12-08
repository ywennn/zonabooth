package com.example.androw.domain.model

/**
 * Operator/booth configuration, persisted in DataStore.
 */
data class BoothSettings(
    val boothId: String = "booth-01",
    val maxRetakes: Int = 1,
    val photoCount: Int = 4,
    val countdownSeconds: Int = 3,
    val retentionDays: Int = 7,
    val kioskMode: Boolean = false,
    val pinHash: String? = null,      // Never store plaintext PIN
    val cameraMode: CameraMode = CameraMode.BUILT_IN,
    val printerMode: PrinterMode = PrinterMode.ESC_POS_THERMAL,
    val paperSize: PaperSize = PaperSize.STRIP_4X6,
    val printCopies: Int = 1,           // FR-076: operator-configurable copies per session
    val generateGif: Boolean = true,
    val generateMp4: Boolean = true,
)

/**
 * Camera integration mode selection.
 */
enum class CameraMode {
    BUILT_IN,      // CameraX on Redmi Pad 2
    EXTERNAL_DSLR, // Blocked until model/SDK verified
}

/**
 * Printer integration mode selection.
 */
enum class PrinterMode {
    ESC_POS_THERMAL,     // Thermal strip printer
    DYE_SUBLIMATION,     // Sublimation photo printer
    FAKE,                // Development / testing
}

/**
 * Immutable device configuration shared with DI to pick active adapters.
 */
data class DeviceConfig(
    val cameraMode: CameraMode = CameraMode.BUILT_IN,
    val printerMode: PrinterMode = PrinterMode.FAKE,
    val printerAddress: String? = null,
    val cameraModel: String? = null,
)
