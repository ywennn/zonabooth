package com.example.androw.core.i18n

/**
 * Operator copy (skill 6.4). Terser than visitor copy: operators are under time
 * pressure and want the fact plus the fix, not a friendly sentence.
 */
object OperatorStrings {
    const val dashboard = "Dashboard"
    const val ready = "Siap digunakan"
    const val devices = "Perangkat"
    const val history = "Riwayat sesi"
    const val refresh = "Segarkan"
    const val readinessTitle = "Pemeriksaan kesiapan"
    const val fix = "Perbaiki"
    const val startVisitorMode = "Mulai Visitor Mode"

    const val pinTitle = "Mode Operator"
    const val pinSubtitle = "Masukkan PIN operator."
    const val pinClear = "Hapus"
    const val pinBack = "Kembali ke Visitor"

    fun remainingAttempts(n: Int) = "PIN salah. Sisa $n percobaan."
    fun notReady(count: Int) = "Belum siap: $count hal perlu diperbaiki"
    const val lockedOut = "Terlalu banyak percobaan. Coba lagi nanti."
    const val pinNotConfigured = "PIN operator belum diatur. Atur PIN lebih dulu."
}
