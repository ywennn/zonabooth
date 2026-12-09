package com.example.androw.core.i18n

/**
 * Visitor-facing copy (skill §6.2, §6.3).
 *
 * Centralised so the whole app uses one voice and so the later move to
 * `strings.xml` / Compose resources is a mechanical swap of this object instead of a
 * hunt through Composables. Indonesian is the default per skill §5.3; an English
 * object will sit beside this one.
 *
 * Copy rules applied here: action sentences start with a verb, buttons are at most
 * three words, and every error states what happened, the state of the visitor's
 * photo, and what to do next.
 */
object VisitorStrings {
    // Welcome / consent
    const val welcomeTitle = "Siap difoto?"
    const val welcomeSubtitle = "Sentuh layar untuk mulai."
    const val startButton = "Mulai"
    const val consentTitle = "Sebelum mulai"
    const val consentAccept = "Setuju dan lanjut"
    const val back = "Kembali"

    // Frame selection
    const val frameTitle = "Pilih bingkai"
    const val frameSubtitle = "Bingkai ini yang dipakai booth saat ini."
    const val frameConfirm = "Pakai bingkai ini"
    const val frameLoading = "Menyiapkan bingkai…"

    // Camera ready / capture
    const val cameraHint = "Lihat ke kamera dan atur posisi."
    const val startCapture = "Mulai foto"
    const val captureButton = "Ambil foto"
    const val cancelSession = "Batalkan sesi"
    const val cancelTitle = "Batalkan sesi?"
    const val cancelContinue = "Lanjut foto"

    // Review
    const val reviewTitle = "Cek hasilmu"
    const val reviewSubtitle = "Sentuh foto untuk mengulang yang itu saja."
    const val retake = "Ulangi"
    const val retakeAll = "Ulangi semua"
    const val renderButton = "Lihat hasil akhir"

    // Rendering
    const val renderingTitle = "Menyusun fotomu…"
    const val renderingDetail = "Menyiapkan hasil cetak. Mohon tunggu."

    // Result
    const val resultTitle = "Fotomu sudah jadi."
    const val printButton = "Cetak hasil"
    const val printAgainButton = "Cetak lagi"
    const val finishButton = "Selesai"
    const val downloadSection = "Unduh digital"

    // Idle
    const val idleTitle = "Masih di sini?"
    const val idleStay = "Saya masih di sini"
}
