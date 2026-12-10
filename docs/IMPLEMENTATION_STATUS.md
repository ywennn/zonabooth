# Implementasi Domain — Status Nyata

Dokumen ini mencatat **apa yang sudah diimplementasi** di `:shared` agar tidak ada
pekerjaan yang diulang dan tidak ada kontrak yang ditulis dua kali. Mengacu pada
`AGENTS.md`, kedua file SRS, `docs/ARCHITECTURE_SESSION.md`, dan skill di
`.claude/skills/`.

Terakhir diperbarui setelah implementasi fondasi domain.

---

## 1. Aturan yang dipatuhi (sumber: AGENTS.md + skill)

| Aturan | Bukti di kode |
|---|---|
| Domain murni, tanpa Android | Semua di `domain/**` pada `commonMain`; hanya `nowMillis()` yang `expect/actual` |
| Tidak ada vendor SDK di domain/UI | `CameraController`/`PrinterController` hanya interface + data class |
| Abstraksi hardware + fake adapter | `FakeCameraController`, `FakePrinterController` di `commonMain` |
| Status cetak/upload terpisah dari status sesi | `PrintJob.status`, `SessionAsset.status`, `Session.uploadStatus` |
| Foto tersimpan lokal sebelum print/upload | `RecordCapturedPhotoUseCase` dipanggil per shot; `PrintAssetUseCase` hanya membaca path yang sudah ada |
| Derivatif gagal tidak menggugurkan JPG | `RenderOutputFactory` membuat entri terpisah; status per aset |
| Sinkronisasi idempoten | `SyncQueue.enqueue` memakai `asset.id`; `assetRemotePath()` deterministik |
| Share token acak | `generateShareToken()` dari `IdGenerator` UUID-v4 |
| PIN tidak plaintext | `SettingsRepository.setPinHash` / `verifyPinHash`, tidak ada field plaintext |
| Tidak ada secret di APK | `RemoteSyncDataSource` hanya menerima kredensial terbatas |

---

## 2. Yang sudah ada (jangan ditulis ulang)

### `domain/model/` (sudah ada sebelumnya)
`Session`, `SessionAsset`, `SessionStatus`, `UploadStatus`, `AssetStatus`,
`SessionAssetType`, `Frame`, `FrameSlot`, `PrintJob`, `PrintJobStatus`, `PaperSize`,
`SyncJob`, `SyncJobStatus`, `BoothSettings`, `DeviceConfig`, `CameraMode`,
`PrinterMode`, `Time` (`nowMillis`), `Ids` (`IdGenerator`, `generateShareToken`).

### `domain/hardware/` — kontrak + fake
- `CameraController` + `CameraState`, `CameraCapabilities`, `PreviewFrame`,
  `CaptureRequest`, `CapturedPhoto`
- `PrinterController` + `PrinterState`, `PrinterCapabilities`, `PrinterStatus`,
  `PrintRequest`, `PrintReceipt`
- `FakeCameraController` (opsi `failCaptures`)
- `FakePrinterController` (opsi `failPrints`, merekam `printedJobs`)

### `domain/repository/` — kontrak persistence
- `SessionRepository` — create/update/get/observe, `updateStatus`, aset, `findUnfinished`
- `FrameRepository` — simpan/aktif/duplikat/slot
- `PrintJobRepository` — enqueue, status, retry, query
- `SyncQueue` — outbox idempoten, `nextBatch` berprioritas, `pendingCount`
- `SettingsRepository` — `BoothSettings`, `DeviceConfig`, hash PIN, `PinAttemptState`
- `RemoteSyncDataSource` — `upsertSession`, `uploadAsset`, `activateShareToken`
  + helper `assetRemotePath()` (path remote deterministik)

### `domain/session/` — otoritas transisi
- `SessionStateMachine` — aturan transisi murni, `activeStates`, `terminalStates`,
  `canTransition`, `next`, `transition`, `requireRecovery`
- `SessionManager` — satu-satunya tempat transisi dipersist; `recoverUnfinished()`
  menandai sesi in-flight sebagai `RECOVERY_REQUIRED`

### `domain/usecase/`
- `CreateSessionUseCase` — buat + transisi ke `CAPTURING`
- `RecordCapturedPhotoUseCase` — simpan ORIGINAL `LOCAL_ONLY`
- `CaptureShotsUseCase` — capture via kontrak, validasi dimensi
- `RenderOutputFactory` — definisi aset JPG & derivatif
- `EnqueueUploadUseCase` — masuk antrean, prioritas JPG→GIF→ORIGINAL→MP4
- `PrintAssetUseCase` — job dicatat dulu, gagal tidak menghapus foto, `retry()`
- `DrainSyncQueueUseCase` — worker logic, aset hilang → job dihapus (bukan retry tanpa akhir)

### Test (`commonTest`) — in-memory + fake, tanpa Android
- `SessionStateMachineTest`, `SessionManagerTest`
- `CreateSessionUseCaseTest`, `RecordCapturedPhotoUseCaseTest`, `CaptureShotsUseCaseTest`
- `EnqueueUploadUseCaseTest`, `PrintAssetUseCaseTest`, `DrainSyncQueueUseCaseTest`
- Fake: `InMemorySessionRepository`, `InMemoryPrintJobRepository`,
  `InMemorySyncQueue`, `FakeSettingsRepository`, `FakeRemoteSyncDataSource`

---

## 3. Lapisan data Android (`:androidApp`) — SUDAH ADA

> **Keputusan arsitektur penting:** lapisan data berada di `:androidApp`, **bukan**
> di `:shared/androidMain`. Alasannya: KSP pada source set `androidMain` sebuah
> modul KMP juga mengompilasi `commonMain`, sehingga `expect/actual`
> (`nowMillis`, `getPlatform`) dilaporkan sebagai "declared in the same module"
> dan proses KSP gagal (PROCESSING_ERROR). Ini limitasi KSP+KMP, bukan bug kode.
> Kontrak tetap di `:shared` (domain), implementasi di `:androidApp` (Android).
> Sudah diverifikasi: `:androidApp:kspDebugKotlin` + `compileDebugKotlin` lolos.

| Area | File | Catatan |
|---|---|---|
| Room entities | `data/db/entity/*.kt` | `@ColumnInfo` snake_case agar cocok dengan SQL DAO |
| DAO | `data/db/dao/*.kt` | `SessionDao`, `PrintJobDao`, `SyncJobDao` |
| Database | `data/db/AppDatabase.kt` | versi 1, `EnumConverters` |
| Konverter enum | `data/db/EnumConverters.kt` | disimpan sebagai `name`, bukan ordinal |
| Mapper | `data/db/EntityMappers.kt` | entity <-> domain, eksplisit |
| Repository | `data/repository/*Impl.kt` | `Session`, `PrintJob`, `SyncQueue` + `wrap()` |
| Settings | `data/store/SettingsRepositoryImpl.kt` | DataStore; PIN **SHA-256**, lockout 5x |
| File storage | `data/file/SessionStorage.kt` | `files/sessions/{id}/originals\|rendered\|assets` |
| Worker | `data/sync/UploadWorker.kt` | membungkus `DrainSyncQueueUseCase`, retry maks 5 |
| DI | `di/AppContainer.kt` | service locator manual (bukan Hilt; alasan di file) |
| Application | `AndrowApplication.kt` | memanggil `recoverUnfinished()` saat start |

### Dependency yang ditambahkan (versi diverifikasi dari maven-metadata)
| Library | Versi | Sumber verifikasi |
|---|---|---|
| androidx.room | 2.8.5 | dl.google.com maven-metadata |
| androidx.datastore:datastore-preferences | 1.3.0 | dl.google.com maven-metadata |
| androidx.work:work-runtime-ktx | 2.12.0 | dl.google.com maven-metadata |
| com.google.devtools.ksp | 2.3.15 | repo1.maven.org (min Kotlin 2.2.10, Gradle 8.13+) |

---

## 4. Belum ada (langkah berikutnya, jangan diasumsikan ada)

### 4.0 UI/UX Visitor + Operator — SELESAI (skill `photobooth-ui-modern`)

Dirancang dari dua SRS: aktor Visitor (SRS §3.2, §4.8–4.12) dan Operator (SRS §3.1,
§4.2), plus persetujuan pengunjung (Addendum §3.5) dan keamanan PIN (Addendum §3.2).

| Area | File | Catatan |
|---|---|---|
| Design tokens | `core/designsystem/{Tokens,Theme,Motion,Typography,Icons}.kt` | Skala tipografi, ikon vektor tunggal, mapping ke Material3 |
| Komponen inti | `Buttons.kt`, `StatusComponents.kt`, `FlowComponents.kt`, `StateComponents.kt`, `OperatorComponents.kt` | StepIndicator, CountdownDisplay, ConfirmDialog, IdleWarningDialog, Empty/LoadingState, OperatorTopBar, FrameCard |
| Akses operator tersembunyi | `OperatorEntryTarget.kt` | Long-press 3 detik + ring progres; tak berlabel agar tak ditemukan pengunjung |
| Router | `presentation/PhotoboothScreen.kt` | Memetakan rute ViewModel → layar; tak ada aturan bisnis |
| Layar Visitor | `presentation/visitor/{WelcomeScreens,FrameScreens,CaptureScreens,ReviewScreens,ResultScreen}.kt` | Welcome, Consent (FR-240..243), FrameSelect, CameraReady (FR-091), Capture (dialog batal), Review (retake per foto + ulang semua), Rendering, Result (status cetak & unduh terpisah, FR-124) |
| Layar Operator | `presentation/operator/{OperatorHostScreen,OperatorPinScreen,OperatorDashboardScreen,OperatorScreens}.kt` | PIN keypad (FR-003, FR-212/213), Dashboard kesehatan (FR-011), **rail 6 destinasi** (skill §7.3): Perangkat (FR-012, cetak uji FR-031, antrean FR-033), Bingkai (FR-013), Sesi/riwayat (FR-016), Sinkron (FR-017), Pengaturan (FR-015) |
| Komponen rail | `core/designsystem/OperatorRail.kt` | Ikon + label, penanda aksen, badge antrean pada destinasi |
| ViewModel operator | `presentation/operator/OperatorViewModel.kt` | PIN via `AuthenticateOperatorUseCase`; antrean cetak/unggah, drain, cetak uji; checklist kesiapan (FR-018) |
| Idle timeout | `PhotoboothViewModel` | 45 detik lalu peringatan 10 detik (FR-004); dinonaktifkan saat Capture/Rendering |
| String terpusat | `core/i18n/{VisitorStrings,OperatorStrings}.kt` | Nada konsisten (skill §6); siap dipindah ke `strings.xml` |
| Test | `presentation/PhotoboothViewModelTest.kt`, `operator/OperatorViewModelTest.kt` | +10 test alur visitor & operator |

> **Batas:** belum ada `@Preview` per state, varian English, dan `strings.xml`
> multiplatform. Operator Dashboard/PIN masih memakai copy inline. Build & test
> penuh ditunda sampai pemasangan ke core feature, sesuai instruksi.

### 3.2 Image rendering + compositor — SELESAI (ARCHITECTURE_SESSION §12 step 5)

| Area | File | Catatan |
|---|---|---|
| Kontrak compositor | `shared/.../domain/render/PhotoCompositor.kt` | `commonMain`; vendor-neutral, tanpa Bitmap/Canvas |
| Use case render | `shared/.../domain/usecase/RenderSessionUseCase.kt` | JPG ditulis SEBELUM asset/`DONE`; gagal → `FAILED` tanpa menyentuh ORIGINAL |
| Compositor nyata | `androidApp/.../data/image/BitmapPhotoCompositor.kt` | `inSampleSize`, EXIF orientation, center-crop COVER, atomic write (`.part` → rename), IO dispatcher, recycle bitmap |
| Frame DAO + entity | `androidApp/.../data/db/` (`FrameDao`, `FrameEntity`) | tabel `frames` + `frame_slots` |
| Migrasi DB | `androidApp/.../data/db/AppDatabase.kt` | **v1→v2** additive, `MIGRATION_1_2`, tanpa destructive fallback |
| FrameRepository impl | `androidApp/.../data/repository/FrameRepositoryImpl.kt` | aktivasi satu frame (deactivate-all lalu activate) |
| CameraX adapter | `androidApp/.../data/camera/CameraXController.kt` | kamera BAWAAN saja; `isVendorVerified=false`; bukan driver DSLR |
| Dependency | `gradle/libs.versions.toml` | exifinterface 1.4.2, camerax 1.7.0 (diverifikasi maven-metadata) |
| Test | `commonTest/.../domain/usecase/RenderSessionUseCaseTest.kt` (+`FakePhotoCompositor`) | 4 test urutan render + kegagalan |

> **Batas hardware (AGENTS.md):** `BitmapPhotoCompositor` bekerja dengan ORIGINAL
> di disk dan tidak pernah menghapusnya. `CameraXController` hanya mengendalikan
> kamera bawaan tablet — **bukan DSLR**. Integrasi DSLR/sublimasi tetap DIBLOKIR.
> `CameraXController` belum dipasang ke DI (butuh `LifecycleOwner` dari Activity);
> wiring itu menyusul bersama preview live-view.

### 3.3 Printing + upload queue — SELESAI (ARCHITECTURE_SESSION §12 step 6)

| Area | File | Catatan |
|---|---|---|
| Kontrak printer | `shared/.../domain/hardware/PrinterController.kt` | `commonMain`; vendor-neutral, sudah ada sejak fondasi |
| Use case cetak | `shared/.../domain/usecase/PrintAssetUseCase.kt` | job ditulis `PENDING` **sebelum** printer disentuh; `retry()` untuk operator |
| Adapter printer | `shared/.../domain/hardware/FakePrinterController.kt` | `isVendorVerified=false`, merekam setiap request |
| Queue upload | `shared/.../domain/usecase/EnqueueUploadUseCase.kt` | idempotency key = `asset.id`; prioritas JPG→GIF→ORIGINAL→MP4 |
| **Drain antrean cetak** | `shared/.../domain/usecase/DrainPrintQueueUseCase.kt` | Memproses job `PENDING` yang tertinggal (mis. setelah app restart). Status `PENDING→PRINTING→COMPLETED/FAILED` (FR-033). Retry terbatas 3× lalu parkir `FAILED` (FR-034/FR-123). File hilang → `FAILED` tanpa menyentuh printer. Tidak pernah menghapus JPG / mengubah status sesi (FR-035/FR-124) |
| **Test print operator** | `shared/.../domain/usecase/TestPrintUseCase.kt` | FR-031. **Tidak** membuat `PrintJob` — diagnostik bukan deliverable pengunjung. Menolak jalan bila printer `not ready` |
| Copies (FR-076) | `shared/.../domain/model/BoothSettings.kt` + `SettingsRepositoryImpl` | `printCopies` dipersist di DataStore |
| Wiring DI | `androidApp/.../di/AppContainer.kt` | `printerController`, `printAssetUseCase`, `enqueueUploadUseCase` |
| UI cetak | `shared/.../presentation/PhotoboothScreen.kt` (layar Result) | status Idle/Printing/Done/Failed; tombol "Cetak hasil" / "Cetak lagi" |
| Aksi cetak | `shared/.../presentation/PhotoboothViewModel.kt` | `printResult()`; render sukses langsung `enqueueUpload` |
| Test | `commonTest/.../presentation/PhotoboothViewModelTest.kt` | 4 test baru: cetak sukses, cetak gagal tetap simpan JPG (FR-124), cetak tanpa hasil, antre upload |

> **Batas hardware (AGENTS.md):** printer aktif masih `FakePrinterController`.
> Adapter ESC/POS maupun sublimasi **belum** dibuat karena model printer,
> lebar media, dan antarmuka belum diverifikasi (ARCHITECTURE_SESSION §11.2/§11.3).
> Tidak ada klaim cetak nyata sampai uji fisik dilakukan.

> Catatan teknis UI: layar Result memakai **satu** tombol primer sekaligus
> menampilkan status cetak; mengikuti skill "satu aksi primer per layar".


---

| Area | Status | Catatan |
|---|---|---|
| `RemoteSyncDataSource` impl | **SUDAH (belum diuji)** | `SupabaseRemoteSyncDataSource` — PostgREST + Storage REST via `HttpURLConnection`, nol SDK baru. Belum pernah dijalankan ke project Supabase nyata; lihat `docs/SUPABASE_SETUP.md` |
| Skema backend | **DRAF, belum di-apply** | `supabase/schema.sql`: bucket private, RLS insert/update-only, `activate_share` RPC. RLS tenant (FR-204) **belum** |
| GIF / MP4 generator | BELUM | Derivatif, opsional |
| QR generator | BELUM | Library QR Android |
| Adapter kamera DSLR nyata | DIBLOKIR | Butuh model DSLR + firmware + SDK resmi |
| Adapter printer nyata | DIBLOKIR | Butuh model printer + media size + uji cetak |

### 3.1 Presentation minimal — SELESAI (ARCHITECTURE_SESSION §12 step 4)

| Area | File | Catatan |
|---|---|---|
| ViewModel | `shared/.../presentation/PhotoboothViewModel.kt` | `commonMain`; state UI (route/session/count/busy/error); connect kamera saat mulai sesi |
| Screen | `shared/.../presentation/PhotoboothScreen.kt` | Compose Material3: Welcome / Operator / Capture |
| Wire | `shared/.../App.kt` | `App(viewModel)` menerima VM via constructor |
| Android root | `androidApp/.../MainActivity.kt` | `viewModelFactory` + `AppContainer` |
| DI tambahan | `di/AppContainer.kt` | `cameraController` (Fake), `appScope`, use case |
| Test | `commonTest/.../PhotoboothViewModelTest.kt` | 4 test: alur start→capture→sukses/gagal, navigasi operator |

> Presentation memakai **FakeCameraController**. Adapter kamera nyata (CameraX /
> DSLR) belum dipasang — langkah 5, dan DSLR tetap DIBLOKIR (AGENTS.md).

---

> Yang sudah selesai dan **tidak perlu diulang**: Room DAO+entity, DataStore,
> `SessionStorage`, WorkManager `UploadWorker`, DI manual. Lihat §3.

---

## 5. Perintah verifikasi

Build butuh Gradle home di drive lain (disk C sisa < 1 GB) dan memori dibatasi
(RAM fisik mesin ~7 GB):

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot'
$env:GRADLE_USER_HOME='D:\gradle-build-home'
$env:GRADLE_OPTS='-Xmx1100m -XX:MaxMetaspaceSize=384m'
$env:KOTLIN_DAEMON_JVMARGS='-Xmx800m -XX:MaxMetaspaceSize=320m'

.\gradlew.bat :shared:testAndroidHostTest --console=plain --max-workers=1
.\gradlew.bat :androidApp:assembleDebug  --console=plain --max-workers=1
```

### Hasil verifikasi terakhir (nyata, bukan asumsi)
| Perintah | Hasil |
|---|---|
| `:androidApp:kspDebugKotlin` | lolos (Room codegen + frame entity berjalan) |
| `:androidApp:compileDebugKotlin` | BUILD SUCCESSFUL |
| `:androidApp:assembleDebug` | BUILD SUCCESSFUL, `androidApp-debug.apk` **16,29 MB** |
| `:shared:testAndroidHostTest` | **78 test, 0 gagal, 0 error** (74 sebelumnya + 4 destinasi/antrean operator) |

### Catatan lingkungan (bukan masalah kode)
- Kotlin daemon dengan heap default 3072 MB gagal start di mesin ini
  (`Unable to allocate ... for the requested 3145728KB heap`). Selalu set
  `KOTLIN_DAEMON_JVMARGS` lebih kecil saat build.
- Dexing (`mergeExtDexDebug`, `dexBuilderDebug`) lambat di RAM kecil;
  `--max-workers=1` membuatnya selesai tanpa kehabisan memori.


