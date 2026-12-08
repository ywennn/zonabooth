# Arsitektur — Fitur Sesi Photobooth

Status: DRAFT rancangan (belum implementasi). Mengacu pada `AGENTS.md`,
`SRS_Photobooth_Kotlin_Native (1).md`, `SRS_Photobooth_Kebutuhan_Komersial.md`,
dan skill `.claude/skills/*`.

## 1. Current State

- Proyek KMP dua modul: `:androidApp` (entry, `MainActivity` -> `App()`) dan
  `:shared` (KMP library, target Android via `com.android.kotlin.multiplatform.library`).
- Kode bersama hanya template: `App.kt`, `Greeting.kt`, `GreetingUtil.kt`,
  `Platform.kt` (+ `Platform.android.kt` actual). Belum ada domain, data,
  hardware, processing, Room, DI, WorkManager, Supabase.
- Versi terkunci di `gradle/libs.versions.toml` (AGP 9.3.1, Kotlin 2.4.21,
  Compose MP 1.13.0, compileSdk 37, minSdk 24). Tidak akan diubah tanpa alasan.
- Belum ada VCS git di direktori ini.

## 2. Batas Modul (tanpa memaksa multi-modul)

Tetap 2 modul Gradle. Pemisahan layer dilakukan lewat **package** di `:shared`,
bukan modul baru, sesuai AGENTS.md ("hindari multi-modul tanpa alasan").

```
shared/src/commonMain/kotlin/com/example/androw/
  domain/        # Kotlin murni, tanpa Android, tanpa vendor SDK
    model/       # Session, SessionAsset, Frame, Slot, PrintJob, SyncJob, enums
    repository/  # interface: SessionRepository, FrameRepository, SyncQueue
    usecase/     # CaptureSessionUseCase, RenderSessionUseCase, EnqueueUploadUseCase...
    session/     # SessionStateMachine + SessionManager (transisi tunggal)
    hardware/    # CameraController, PrinterController (interface + state/Result)
  data/          # implementasi lokal
    db/          # Room entities, DAO, converters
    store/       # DataStore (settings, device config, PIN hash)
    file/        # SessionStorage (struktur folder terstruktur, scoped)
    repository/  # impl dari interface domain
    sync/        # WorkManager worker, offline queue, idempotency
    supabase/    # Supabase adapter (storage + table) DI belakang interface
  processing/    # compositor, canvas renderer, JPG exporter, GIF/MP4 generator, QR
  presentation/  # composable screen, ViewModel, UiState, navigation
```

### 2.1 Pemetaan ke source set (penting)

Domain murni TIDAK boleh menyentuh Android, jadi penempatan fisik mengikuti
kemampuan library, bukan sekadar nama package:

| Layer | Source set | Alasan |
|---|---|---|
| `domain/*` (model, usecase, interface, state machine) | `commonMain` | Kotlin murni, bisa diuji di commonTest |
| `processing/*` (kontrak komposisi/export; tipe output) | `commonMain` (kontrak) + `androidMain` (bitmap/encoder) | Bitmap/MediaCodec Android-only |
| `presentation/*` (Compose screen + ViewModel) | `commonMain` | Compose Multiplatform |
| `data/db` (Room), `data/sync` (WorkManager), `data/store` (DataStore), `data/file` (java.io) | `androidMain` | Android-only API |
| `data/supabase` (supabase-kt) | `androidMain` | Integrasi platform |
| `hardware` impl (CameraX / PTP / ESC-POS / sublimasi) | `androidMain` | Vendor/OS specific |

Kontrak hardware & Supabase didefinisikan sebagai interface di `commonMain`
(`domain/hardware`, `domain/repository`), implementasi Android di `androidMain`.
Ini menjaga aturan "Domain tidak mengenal Android" dan "vendor SDK di dalam adapter".

## 3. Kontrak Hardware (vendor-neutral)

```kotlin
// domain/hardware/CameraController.kt  (commonMain)
interface CameraController {
    val state: StateFlow<CameraState>
    val capabilities: CameraCapabilities      // live view? full-res transfer? settings?
    suspend fun connect(config: CameraConfig): Result<Unit>
    fun previewFrames(): Flow<PreviewFrame>
    suspend fun capture(request: CaptureRequest): Result<CapturedPhoto>
    suspend fun disconnect()
}

// domain/hardware/PrinterController.kt  (commonMain)
interface PrinterController {
    val state: StateFlow<PrinterState>
    val capabilities: PrinterCapabilities
    suspend fun connect(config: PrinterConfig): Result<Unit>
    suspend fun print(job: PrintRequest): Result<PrintReceipt>
    suspend fun queryStatus(): Result<PrinterStatus>
    suspend fun disconnect()
}
```

Aturan implementasi (sesuai skill camera/printer):
- **Kamera bawaan** Redmi Pad 2 -> adapter CameraX (`androidMain`), capability
  dilaporkan jujur (preview + capture full-res tersedia).
- **Kamera eksternal DSLR** -> adapter PTP/vendor di `androidMain`, TAPI **real
  integrasi DIBLOKIR** sampai model + firmware + SDK resmi + uji fisik tersedia.
  Yang boleh dibuat sekarang: kontrak + `FakeDslrCameraController` + capability
  reporting + test. Jangan mengarang method SDK.
- **Printer thermal** -> adapter ESC/POS (USB/Bluetooth/WiFi) via interface.
- **Printer sublimasi** -> adapter vendor SDK; **DIBLOKIR** sampai model spesifik
  (Epson/DNP/Canon) + media size + uji cetak tersedia.
- Semua implementasi nyata selalu punya pasangan `Fake*` untuk dev & test.
- Pemilihan impl aktif lewat DI berdasarkan `DeviceConfig` (DataStore).

## 4. Model Domain Inti (commonMain)

```kotlin
data class Session(
    val id: String,                 // UUID stabil
    val boothId: String,
    val frameId: String,
    val frameVersion: Int,
    val startedAt: Instant,
    val completedAt: Instant?,
    val status: SessionStatus,      // CREATED, CAPTURING, REVIEW, RENDERING, DONE, FAILED, RECOVERY_REQUIRED
    val shareToken: String,         // acak, bukan urutan sesi
    val uploadStatus: UploadStatus, // PENDING, IN_PROGRESS, UPLOADED, FAILED
)

enum class SessionAssetType { ORIGINAL, RENDERED_JPG, GIF, MP4 }

data class SessionAsset(
    val id: String,
    val sessionId: String,
    val type: SessionAssetType,
    val localPath: String,
    val remotePath: String?,
    val mimeType: String,
    val fileSize: Long,
    val status: AssetStatus,        // LOCAL_ONLY, QUEUED, SYNCED, FAILED
)
```

Semua ID pakai UUID (idempotensi retry, tidak ada duplikasi file).

## 5. Session State Machine (satu transisi tunggal)

```
CREATED -> CAPTURING -> REVIEW -+-> RENDERING -> DONE
                        |  ^      |
                        v  |      v
                     RETAKE      FAILED
                        |
                 (semua transisi dipersist ke Room)
```

- Transisi hanya lewat `SessionManager` (use case tunggal). Composable tidak
  memutuskan transisi.
- Setiap transisi disimpan ke Room. Setelah crash/restart, `SessionManager`
  membaca sesi `IN_PROGRESS` -> status `RECOVERY_REQUIRED` -> operator lanjut/ulang.
- Kamera terputus saat `CAPTURING`: state -> `PAUSED`, notifikasi operator,
  lanjut setelah reconnect (tidak menghilangkan foto yang sudah diambil).

## 6. Alur Data / Kontrol (happy path + offline)

1. Visitor pilih frame -> `CreateSessionUseCase` -> sesi `CREATED` di Room, `shareToken` acak.
2. `CameraController.capture()` per shot -> `SessionStorage` simpan ORIGINAL
   ke `sessions/{id}/originals/` -> asset `LOCAL_ONLY`.
3. Review/retake (batas sesuai setting) -> transisi `REVIEW`.
4. `RenderSessionUseCase` (background/IO dispatcher):
   - compositing foto + frame -> `rendered/final.jpg` (asset RENDERED_JPG)
   - GIF -> `gif/anim.gif`, MP4 -> `video/clip.mp4` (derivatif; gagal tidak
     menggugurkan JPG).
5. Print: `PrinterController.print()` -> `print_jobs` di Room; gagal -> tetap
   tersimpan, bisa retry.
6. Upload: tiap asset perlu sync -> `EnqueueUploadUseCase` buat `sync_jobs`
   (idempotency key = asset.id). `WorkManager` memproses saat jaringan ada.
7. QR: hanya ditampilkan aktif setelah `uploadStatus == UPLOADED`; URL =
   Supabase signed URL (masa berlaku). QR menuju halaman unduh Supabase.

Prinsip kunci: JPG final tersimpan lokal & valid SEBELUM print/upload. Gagal
internet/printer/GIF/MP4 tidak boleh menggugurkan JPG.

## 7. Persistensi & Storage

- **Room** (`androidMain`): entitas `Session`, `SessionAsset`, `Frame`,
  `FrameSlot`, `PrintJob`, `SyncJob`, `BoothSettings`, `DeviceConfig`.
  DAO berbasis `Flow` agar UI reaktif. Converters untuk enum & Instant.
- **DataStore** (`androidMain`): pengaturan operator, `DeviceConfig` (pilih
  impl kamera/printer), hash PIN (bukan plaintext), batas retake, retensi file.
- **SessionStorage** (`androidMain`, java.io + scoped storage):
  ```
  photobooth/sessions/{id}/originals|rendered|gif|video|metadata/
  photobooth/frames/  photobooth/temp/  photobooth/logs/
  ```
  File dibagikan/ekspor ke galeri lewat MediaStore/FileProvider, bukan path mentah.

## 8. Sinkronisasi (local-first, idempotent)

- Tabel `sync_jobs`: `id` (= asset.id), `assetType`, `localPath`, `state`,
  `attempts`, `idempotencyKey`, `lastError`.
- `UploadWorker` (WorkManager): constraint NetworkType → unggah file + metadata
  sesi ke **Supabase** (Storage bucket + tabel `sessions`/`session_assets`).
- Idempotensi: gunakan `asset.id` sebagai object path/key; retry tidak membuat
  duplikat. Status lokal diubah saat server konfirmasi.
- Supabase di belakang interface `RemoteSyncDataSource` (`commonMain`); impl
  supabase-kt di `androidMain`. Kredensial Supabase = anon key saja (bukan
  service-role) + RLS; tidak ada secret di APK.

## 9. Diagram Alur (ringkas)

```
Visitor UI ──> ViewModel ──> UseCase ──> SessionManager ──> SessionRepository
                                                    │
                                    ┌───────────────┼────────────────┐
                              Room (state)     SessionStorage    Hardware (Camera/Printer)
                                                    │
                                            SyncJob ──> WorkManager ──> Supabase
```

## 10. Risiko

| Area | Risiko | Mitigasi |
|---|---|---|
| Kamera DSLR | Model/koneksi/SDK belum ada; USB OTG bukan jaminan PTP | Kontrak + fake + capability; real blocked |
| Printer sublimasi | SDK vendor wajib, media size belum ditetapkan | Kontrak + fake; real blocked |
| Printer thermal | ESC/POS tidak universal | Deteksi capability, adapter terpisah |
| Image processing | Bitmap besar → OOM di tablet | `inSampleSize`, recycle, off main thread, streaming |
| GIF/MP4 | Beban CPU/memori; MediaCodec device-dependent | Derivatif opsional; JPG tetap sukses walau gagal |
| Supabase | Kredensial & RLS salah → data bocor | anon key + RLS, signed URL, tanpa service-role |
| Kiosk | Lock task butuh device owner | Fallback screen pinning + PIN operator |

## 11. Pertanyaan Hardware yang Belum Final (blocker real integrasi)

1. Model & firmware DSLR (+ metode koneksi: USB/OTG, WiFi, LAN) + SDK resmi?
2. Model persis printer sublimasi (Epson/DNP/Canon) + ukuran media (2R–6R/strip)?
3. Model printer thermal + lebar kertas (58/80mm) + interface (USB/Bluetooth/WiFi)?
4. Resolusi/DPI target cetak & kualitas JPG?
5. Detail Supabase: URL proyek, nama bucket, skema tabel, kebijakan RLS, masa berlaku signed URL?

## 12. Urutan Implementasi (bertahap, aman)

1. **Fondasi domain** (commonMain): model, enums, interface repository & hardware,
   SessionStateMachine + unit test di commonTest.
2. **Fake adapters + use case** (capture/render/enqueue) + test.
3. **Data lokal** (androidMain): Room + DAO + DataStore + SessionStorage + test host.
4. **Presentation minimal**: Welcome + Operator Mode dasar + Visitor flow dengan Fake.
5. **Image processing nyata** (compositor JPG → GIF → MP4) dengan kamera bawaan (CameraX).
6. **Printing**: ESC/POS thermal adapter (bila model tersedia) + queue/retry.
7. **Sync/Supabase**: RemoteSyncDataSource + UploadWorker + QR (aktif setelah upload).
8. **Reliability/Kiosk**: recovery, retensi, stress test.
9. **Real DSLR + sublimasi** setelah keputusan hardware §11 — DIBLOKIR sampai itu.

## 13. Rencana Verifikasi

- `./gradlew :shared:testAndroidHostTest` (unit/host test) dan
  `./gradlew :shared:assemble` / `:androidApp:assembleDebug` (kompilasi).
- Test domain di `commonTest`: state machine transisi, idempotensi retry,
  recovery setelah restart, derivatif gagal tidak menggugurkan JPG.
- Test instrumented: Room, WorkManager (`TestListenableWorkerBuilder`), flow sesi
  dengan fake hardware.
- Real hardware: hanya diklaim setelah uji fisik di Redmi Pad 2 + unit target.

> Catatan: dokumen ini rancangan. Implementasi tetap mengikuti `AGENTS.md`:
> perangkat keras tidak diklaim terverifikasi sebelum diuji fisik.

