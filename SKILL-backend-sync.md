---
name: photobooth-backend-sync
description: Panduan backend, sinkronisasi offline-first, upload idempoten, share token, signed URL, dan halaman unduh untuk Photobooth. Gunakan saat mengerjakan data layer, WorkManager, Supabase/backend, atau web download.
---

# Backend & Sinkronisasi — Photobooth

## Prinsip inti
1. **Lokal adalah sumber kebenaran saat event.** Room + file lokal ditulis dulu; backend menyusul.
2. Foto aman tersimpan lokal **sebelum** print/upload.
3. Kegagalan internet/printer/GIF/video tidak boleh menghapus JPG final.
4. Semua operasi jaringan **idempoten**.

## Model data & status
- Status utama sesi: `INITIALIZED → CAPTURING → REVIEW → RENDERING → READY → COMPLETED` (+ `FAILED`, `CANCELLED`, `RECOVERY_REQUIRED`).
- `printStatus` dan `uploadStatus` disimpan **terpisah** dari status sesi.
- Entitas Room: AppSettings, DeviceConfig, Frame, FrameSlot, FrameElement, Session, SessionPhoto, SessionAsset, PrintJob, SyncJob.
- Simpan **snapshot/versi frame** pada sesi (`frame_version`) agar perubahan frame tidak merusak sesi lama.

## Sync queue (Outbox)
- Satu `SyncJob` per file/aksi: `id`, `session_id`, `asset_id`, `type`, `idempotency_key`, `attempt`, `next_retry_at`, `status`, `last_error`.
- Urutan prioritas upload: Final JPG → GIF → Original Photos → Live View MP4.
- WorkManager: constraint `NETWORK_CONNECTED`, backoff eksponensial, unique work per job.
- Retry aman: jika respons hilang setelah server menerima file, retry tidak menduplikasi.

## Idempotensi
- Path remote deterministik: `sessions/{session_id}/{asset_type}/{asset_id}.{ext}`.
- Upload dengan upsert/`If-None-Match` atau cek keberadaan; metadata di-upsert berdasarkan `id` klien (UUID dibuat di perangkat).
- Header `Idempotency-Key` untuk endpoint yang membuat resource.

## Share token & QR
- Token acak kriptografis (≥ 128 bit, mis. 22+ karakter base64url). Jangan pakai ID urut atau turunan session id.
- Pola URL: `https://<domain>/s/{share_token}` (domain produksi disesuaikan).
- QR dibuat lokal, tetapi **UI menampilkan "Menunggu upload"** sampai backend mengonfirmasi file ada dan token aktif.
- Token punya `expires_at`; halaman web memvalidasi token sebelum menampilkan file.

## Keamanan
- Bucket **private**. Unduh lewat signed URL berumur pendek yang dibuat backend (Edge Function/API), bukan di APK.
- Service-role/secret key **tidak boleh** ada di APK atau repo. Aplikasi memakai kunci terbatas + RLS.
- RLS per booth: perangkat hanya menulis data booth miliknya.
- Log tidak boleh memuat token, kunci, atau URL bertanda tangan penuh.
- Rate limit endpoint token; respons seragam untuk token salah/kedaluwarsa (hindari enumerasi).
- Retensi: job pembersihan berkala untuk file kedaluwarsa (lokal & cloud).

## Skema backend yang disarankan
`booths`, `booth_settings`, `devices`, `frames`, `frame_slots`, `frame_elements`, `sessions`, `session_assets`, `print_jobs`, `sync_logs`.
- Index: `sessions(share_token)` unik, `session_assets(session_id)`.
- Tambah `created_at`, `updated_at`, `deleted_at` (soft delete bila perlu).

## Web download page
- Validasi token → tampilkan tiap file sebagai unduhan terpisah (tanpa ZIP wajib).
- State: file diproses / belum tersedia / kedaluwarsa / token tidak valid.
- Ringan, mobile-first (pengunjung membuka dari HP via QR).

## Checklist
- [ ] Semua tulis lokal dulu, baru enqueue SyncJob
- [ ] Idempotency key + path deterministik
- [ ] Tidak ada secret di APK
- [ ] Signed URL + expiry
- [ ] Status print/upload terpisah dari status sesi
- [ ] Test: putus jaringan di tengah upload, retry berulang, restart tablet
