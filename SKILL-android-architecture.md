---
name: photobooth-android-architecture
description: Panduan arsitektur Kotlin/Compose (Clean Architecture + MVVM, Hilt, Room, abstraksi hardware kamera/printer, kiosk, recovery) untuk Photobooth. Gunakan saat membuat fitur, repository, ViewModel, atau integrasi perangkat.
---

# Arsitektur Android — Photobooth Kiosk

## Stack
Kotlin, Jetpack Compose, Clean Architecture + MVVM, Hilt, Room, DataStore, Coroutines + Flow, WorkManager, CameraX/Camera2 (bila tersedia), library QR. Kunci versi AGP/Kotlin/Compose/library sebagai **satu kombinasi teruji**; jangan upgrade terpisah.

## Lapisan
- **Presentation:** Screen Composable, ViewModel, UiState, Navigation.
- **Domain:** model, repository interface, use case (Kotlin murni, tanpa dependensi Android).
- **Data:** repository impl, Room DAO, remote source, file storage, sync.
- **Hardware:** `CameraController`, `PrinterController` + implementasi (UVC, PTP, SDK vendor).
- **Processing:** compositor, canvas renderer, JPG exporter, GIF/video generator, QR.

Aturan dependensi: Presentation → Domain ← Data/Hardware/Processing. Domain tidak mengenal Android.

## Konvensi kode
- Satu ViewModel per layar; `StateFlow<UiState>` immutable (`data class`), event sekali pakai via `Channel`.
- Use case satu tanggung jawab: `CaptureMultiplePhotosUseCase`, `RenderSessionUseCase`, `EnqueueUploadUseCase`.
- Gunakan `Result`/sealed class untuk error domain; jangan lempar exception mentah ke UI.
- Dispatcher di-inject (`IoDispatcher`, `DefaultDispatcher`) agar mudah diuji.
- Rendering & kompresi di luar main thread; hindari alokasi Bitmap besar berulang (pakai pool/`inSampleSize`, recycle).
- Tanpa `GlobalScope`. Scope mengikuti ViewModel/WorkManager.

## Abstraksi hardware
```kotlin
interface CameraController {
    val state: StateFlow<CameraState>
    suspend fun connect(): Result<Unit>
    fun previewFrames(): Flow<PreviewFrame>
    suspend fun capture(): Result<CapturedPhoto>
    suspend fun disconnect()
}
interface PrinterController {
    val state: StateFlow<PrinterState>
    suspend fun print(job: PrintRequest): Result<PrintReceipt>
}
```
- Sediakan `FakeCameraController`/`FakePrinterController` untuk pengembangan tanpa perangkat dan untuk test.
- Pilih implementasi aktif lewat DI berdasarkan `DeviceConfig`.
- **Wajib PoC hardware dulu** (preview, capture, transfer, cetak) sebelum mengunci jalur integrasi.

## Manajemen sesi
- State machine eksplisit; transisi hanya lewat satu `SessionManager`/use case.
- Setiap transisi dipersist ke Room → pulih setelah crash/restart (`RECOVERY_REQUIRED`).
- Foto disimpan ke storage terstruktur `sessions/{id}/originals|rendered|gif|video|metadata` (patuhi scoped storage).
- Kamera terputus saat sesi: jeda capture, notifikasi operator, izinkan lanjut setelah reconnect.

## Kiosk
- Lock task/device owner bergantung konfigurasi perangkat; sediakan fallback (screen pinning).
- Cegah keluar via tombol back/recents; Operator Mode via long-press + PIN (simpan hash PIN, bukan plaintext; batasi percobaan).
- Keep screen on; tangani lifecycle & konfigurasi layar tanpa kehilangan sesi aktif.

## Pengujian
- Unit test: use case, state machine, retry/idempotensi.
- Instrumented: Room, WorkManager (`TestListenableWorkerBuilder`), alur sesi dengan fake hardware.
- Ketahanan: cabut kamera, matikan printer, force-close, restart tablet, storage hampir penuh.
- Uji di tablet + kamera + printer target sebelum go-live.

## Checklist PR
- [ ] Tidak ada logika bisnis di Composable
- [ ] Tidak ada akses hardware langsung di luar lapisan Hardware
- [ ] Operasi berat bukan di main thread
- [ ] State sesi dipersist; ada test recovery
- [ ] Error punya pesan tindakan untuk operator
- [ ] Tidak ada secret/kredensial di kode
