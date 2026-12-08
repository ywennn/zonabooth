# Laporan Fitur Photobooth — Progres Implementasi

Laporan progres implementasi aplikasi fotobooth Android-native (Kotlin) berdasarkan
SRS + `ARCHITECTURE_SESSION.md`. Dicocokkan dengan file nyata di repositori dan hasil
build/test aktual (bukan perkiraan).

- **Total test:** 53 — **0 gagal** (`:shared:testAndroidHostTest`)
- **APK debug:** `androidApp-debug.apk` 16,29 MB (`:androidApp:assembleDebug` BUILD SUCCESSFUL)
- **Commit:** 5 (`cccb76b` → `9d096ad` → `cdc3145` → `0060e77` → `d42869d`), tersinkron GitHub `ywennn/zonabooth`
- **Toolchain terkunci:** AGP 9.3.1, Kotlin 2.4.21, compileSdk 37, minSdk 24

---

## 1. Fondasi Domain (`:shared` / commonMain — Kotlin murni, tanpa Android)

Status: **SELESAI**

- **Model domain** (`domain/model/`): `Session`, `SessionAsset`, `PrintJob`,
  `SyncJob`, `Frame` + `FrameSlot`, `BoothSettings` + `DeviceConfig`,
  `Ids` (UUID + share token acak), `Time`.
  - Status **terpisah** sesuai SRS: status sesi, status cetak (`PrintJob`),
    status per-aset, dan status upload (`Session.uploadStatus`) tidak saling terikat.
- **Kontrak hardware vendor-neutral** (`domain/hardware/`):
  `CameraController` + `PrinterController` (beserta state/capability).
  Tipe SDK vendor tidak bocor ke domain/UI.
- **Fake adapter** untuk dev & test: `FakeCameraController`, `FakePrinterController`.
- **Repository interface** (`domain/repository/`): `SessionRepository`,
  `FrameRepository`, `PrintJobRepository`, `SyncQueue`, `SettingsRepository`,
  `RemoteSyncDataSource`.
- **State machine sesi** (`domain/session/`):
  - `SessionStateMachine` — aturan transisi murni (`CREATED → CAPTURING → PAUSED ↔
    CAPTURING → REVIEW ↔ RETAKE → RENDERING → DONE`, serta `FAILED`/`RECOVERY_REQUIRED`).
  - `SessionManager` — satu-satunya otoritas transisi + persist; `recoverUnfinished()`
    menandai sesi in-flight jadi `RECOVERY_REQUIRED` setelah crash/proses mati.
- **Use case** (`domain/usecase/`): `CreateSession`, `RecordCapturedPhoto`,
  `CaptureShots`, `RenderSession`, `EnqueueUpload`, `PrintAsset`, `DrainSyncQueue`.

Aturan keandalan yang dijaga domain:
- Foto tersimpan lokal **sebelum** diproses/dicetak/diunggah.
- Gagal cetak/GIF/upload **tidak menghapus** JPG final.
- Sinkronisasi idempoten (`asset.id` sebagai kunci, path remote deterministik).
- PIN disimpan sebagai hash, bukan plaintext.

---

## 2. Lapisan Data Lokal (`:androidApp`)

Status: **SELESAI**

- **Room** (`data/db/`):
  - Entity: `Session`, `SessionAsset`, `PrintJob`, `SyncJob`, `Frame`, `FrameSlot`
  - DAO: `SessionDao`, `PrintJobDao`, `SyncJobDao`, `FrameDao`
  - `EntityMappers` eksplisit entity ↔ domain; `EnumConverters` simpan enum sebagai `name`
  - Skema **v2** dengan migrasi additive `MIGRATION_1_2` (menambah tabel frame);
    **tanpa** `fallbackToDestructiveMigration` (SRS FR-263)
- **DataStore** (`data/store/SettingsRepositoryImpl.kt`): pengaturan booth,
  hash PIN (**SHA-256**), lockout 5× percobaan salah.
- **File storage** (`data/file/SessionStorage.kt`):
  `files/sessions/{id}/originals | rendered | assets` + `deleteSession` + `totalBytesUsed`.
- **Repository impl** (`data/repository/`): `Session`, `PrintJob`, `SyncQueue`, `Frame`;
  `DaoResult.wrap()` membungkus exception jadi `Result` (tidak menelan error).
- **WorkManager** (`data/sync/UploadWorker.kt`): constraint jaringan+pengisian daya,
  exponential backoff, idempoten, membungkus `DrainSyncQueueUseCase`, retry maks 5.
- **DI manual** (`di/AppContainer.kt`): service locator lazy; `AndrowApplication`
  memanggil `recoverUnfinished()` saat start.

---

## 3. Design System + Alur Pengunjung Lengkap (skill UI)

Status: **SELESAI**

Skill `ui-anti-ai-slop` / `SKILL-ui-modern-photobooth` diterapkan sebagai lapisan
`core/designsystem/`, bukan warna hardcoded di layar.

- **`Tokens.kt`** — warna, spasi (grid 8 pt), radius, tipografi, target sentuh
  minimum 64 dp.
- **`Theme.kt`** — `PhotoboothTheme` menyediakan token lewat `CompositionLocal`.
- **`Buttons.kt`** — `PrimaryActionButton` (varian besar untuk kiosk),
  `SecondaryActionButton`, `TextActionButton`, `OperatorHardwareKey`.
- **`Motion.kt`** — durasi/easing standar + `PressScale` (feedback tekan).
- **`StatusComponents.kt`** — `ProgressDots` (indikator jumlah foto),
  `StatusBanner`, `EmptyState`, `LoadingOverlay`.
- **`ClickableKiosk.kt`** — modifier klik/tekan dengan target sentuh kiosk dan
  guard agar tidak dobel-tap saat `busy`.

Alur pengunjung (`presentation/PhotoboothViewModel.kt` + `PhotoboothScreen.kt`):

`Welcome → FrameSelect → Capture → Review → Rendering → Result → Welcome`

- **FrameSelect** — menampilkan satu frame aktif (FR-090) via
  `LoadActiveFrameUseCase`; gagal bila tidak ada frame / slot kosong.
- **Capture** — hitung `n / target` dengan `ProgressDots`, tombol ambil + batal.
- **Review** — pratinjau jumlah foto, **retake per foto** (membuang satu shot).
- **Rendering** — memanggil `RenderSessionUseCase`; transisi domain
  `REVIEW → RENDERING`.
- **Result** — path JPG hasil render + tombol selesai mengembalikan ke Welcome.
- **Operator** — layar terpisah (FR-004): alur pengunjung tidak pernah
  menyentuh pengaturan.

> Temuan nyata saat test: setelah shot terakhir, sesi **harus** di-transisi
> `CAPTURING → REVIEW`, kalau tidak `REVIEW → RENDERING` ditolak state machine.
> Sudah diperbaiki di ViewModel dan dikunci oleh test.

- **Wiring**: `App(viewModel)` dibungkus `PhotoboothTheme`; `MainActivity`
  membuat VM lewat `viewModelFactory` + `AppContainer`.

---

## 4. Image Rendering + Kamera Bawaan (§12 langkah 5)

Status: **SELESAI** (pipeline render) / adapter dibuat, belum di-wire ke UI

- **Kontrak compositor** (`domain/render/PhotoCompositor.kt`, di `commonMain`):
  vendor-neutral + `FrameSpec`/`SlotSpec` (geometri murni, tanpa Bitmap/Canvas).
- **`RenderSessionUseCase`**: transisi `REVIEW → RENDERING`, panggil compositor,
  tolak output kosong, catat aset `RENDERED_JPG` **hanya setelah file ada**;
  gagal → `FAILED` **tanpa menyentuh** ORIGINAL.
- **`BitmapPhotoCompositor`** (`data/image/`):
  - decode `inSampleSize` (24 MP tak pernah jadi bitmap penuh di RAM)
  - EXIF orientation (`ExifInterface`)
  - crop **COVER** per slot + `clipRect` (tanpa letterbox, tak bocor antar slot)
  - layer background + dasar putih
  - tulis **atomik** (`.part` → rename), `fd.sync()`, `Dispatchers.IO`, `recycle()` di `finally`
- **Frame** (`data/db/`): `FrameEntity`/`FrameDao`, `FrameRepositoryImpl`
  (satu frame aktif), migrasi v1→v2.
- **`CameraXController`** (`data/camera/`): hanya kamera **bawaan** tablet.
  `capabilities` jujur: `hasLiveView=false`, `hasSettingsControl=false`,
  `isVendorVerified=false`. **Bukan driver DSLR.** Belum di-wire ke DI
  (butuh `LifecycleOwner` dari Activity).

---

## 5. Blokir / Belum Dikerjakan

| Area | Status | Penghalang |
|---|---|---|
| Adapter kamera **DSLR** nyata | DIBLOKIR | butuh model + firmware + koneksi + SDK resmi + uji fisik |
| Adapter **printer** nyata (thermal/sublimasi) | DIBLOKIR | butuh model + media size + SDK/protokol + uji cetak |
| `RemoteSyncDataSource` impl (Supabase) | BELUM | butuh URL/bucket/RLS backend (SRS §16 belum final) |
| GIF / MP4 generator | BELUM | turunan opsional, beban CPU/codec |
| QR generator | BELUM | perlu library QR |
| Live-view preview ke UI | BELUM | `CameraXController` belum di-wire ke DI/UI |
| Kiosk / lock task | BELUM | butuh device owner + fallback screen pinning |

> Per AGENTS.md: perangkat keras **tidak diklaim** terverifikasi sebelum diuji fisik.

---

## 6. Hasil Test per Suite (nyata)

| Suite | Tests | Gagal |
|---|---:|---:|
| SessionStateMachineTest | 10 | 0 |
| SessionManagerTest | 7 | 0 |
| PrintAssetUseCaseTest | 4 | 0 |
| PhotoboothViewModelTest | 4 | 0 |
| RenderSessionUseCaseTest | 4 | 0 |
| DrainSyncQueueUseCaseTest | 4 | 0 |
| CaptureShotsUseCaseTest | 3 | 0 |
| EnqueueUploadUseCaseTest | 3 | 0 |
| CreateSessionUseCaseTest | 1 | 0 |
| RecordCapturedPhotoUseCaseTest | 1 | 0 |
| SharedLogicAndroidHostTest | 1 | 0 |
| SharedCommonTest | 1 | 0 |
| **Total** | **43** | **0** |

Test memakai fake/in-memory repository (`commonTest`) — berjalan di JVM tanpa emulator.

---

## 7. Riwayat Commit

| Commit | Isi |
|---|---|
| `cccb76b` | Fondasi domain + lapisan data lokal |
| `9d096ad` | Lapisan presentation minimal (alur sesi pengunjung) |
| `cdc3145` | Pipeline rendering gambar + adapter kamera bawaan |

Semua tersinkron dengan `origin/main` (GitHub `ywennn/zonabooth`).

---

## 8. Catatan Lingkungan Build

Build butuh env khusus karena keterbatasan mesin (bukan masalah kode):

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot'
$env:GRADLE_USER_HOME='D:\gradle-build-home'   # disk C sisa <1 GB
$env:GRADLE_OPTS='-Xmx1100m -XX:MaxMetaspaceSize=384m'
$env:KOTLIN_DAEMON_JVMARGS='-Xmx800m -XX:MaxMetaspaceSize=320m'  # RAM ~7 GB
.\gradlew.bat :shared:testAndroidHostTest --console=plain --max-workers=1
```

