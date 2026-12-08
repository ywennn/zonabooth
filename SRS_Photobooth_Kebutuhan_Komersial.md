# Software Requirements Specification (SRS) — Addendum

## Kebutuhan Komersial Aplikasi Photobooth Kiosk Android

**Versi dokumen:** 1.0 (addendum untuk SRS Photobooth Kotlin Native v1.0)
**Status:** Draft kebutuhan awal
**Tujuan:** Menambahkan kebutuhan yang diperlukan agar aplikasi dapat dijual atau disewakan secara komersial kepada banyak klien dan booth.

Dokumen ini melengkapi, bukan menggantikan, SRS utama. Nomor kebutuhan memakai rentang **FR-200 ke atas** agar tidak bentrok dengan SRS utama. Definisi prioritas sama: **Must** (wajib untuk rilis komersial pertama), **Should** (penting, dapat menyusul), **Could** (tambahan).

------------------------------------------------------------------------

## 1. Pendahuluan

### 1.1 Tujuan
Menetapkan kebutuhan multi-tenant, lisensi, branding, operasional jarak jauh, privasi, pembayaran, pelaporan, distribusi, dan dukungan, sehingga produk dapat dioperasikan sebagai layanan komersial.

### 1.2 Model Bisnis yang Dipertimbangkan (belum final)
1. **Sewa per event:** klien membayar per hari/event.
2. **Langganan per booth:** biaya bulanan atau tahunan per perangkat.
3. **Jual hardware + lisensi:** paket booth lengkap dengan lisensi aplikasi.
4. **Booth berbayar per sesi:** pengunjung membayar (mis. QRIS) untuk tiap sesi.

Pemilihan model memengaruhi desain lisensi, pembayaran, dan pelaporan. Keputusan harus diambil sebelum implementasi modul terkait.

### 1.3 Istilah Tambahan

| Istilah | Penjelasan |
|---|---|
| Tenant | Pemilik akun/klien yang memiliki satu atau banyak booth dan event |
| Booth | Satu unit perangkat fisik (tablet + kamera + printer) |
| Event | Periode penggunaan booth dengan konfigurasi dan branding tertentu |
| Event Profile | Paket konfigurasi event: branding, frame, pengaturan sesi, retensi |
| Lisensi | Hak pakai aplikasi pada booth tertentu dalam periode tertentu |
| Aktivasi | Proses mengikat aplikasi pada booth dan tenant |
| Admin Platform | Pemilik produk yang mengelola semua tenant |
| Owner Tenant | Klien yang mengelola booth dan event miliknya |

------------------------------------------------------------------------

## 2. Aktor Tambahan

| Aktor | Hak akses dan aktivitas |
|---|---|
| Admin Platform | Mengelola tenant, lisensi, paket, pemantauan global, dan dukungan |
| Owner Tenant | Mengelola booth, event, branding, laporan, dan staf miliknya |
| Operator | Mengoperasikan booth di lokasi sesuai hak yang diberikan Owner |
| Pengunjung | Menggunakan booth, memberi persetujuan, mengunduh hasil |
| Payment Gateway | Memproses pembayaran per sesi (jika diaktifkan) |

------------------------------------------------------------------------

## 3. Kebutuhan Fungsional

### 3.1 Multi-Tenant dan Multi-Booth

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-200 | Sistem harus mendukung banyak tenant dengan data yang terisolasi satu sama lain. | Must |
| FR-201 | Satu tenant harus dapat memiliki banyak booth. | Must |
| FR-202 | Setiap booth harus memiliki identitas unik yang stabil. | Must |
| FR-203 | Sesi, aset, frame, dan log harus terkait dengan `tenant_id`, `booth_id`, dan `event_id`. | Must |
| FR-204 | Akses data antar-tenant harus dibatasi pada level backend (mis. Row Level Security). | Must |
| FR-205 | Owner Tenant harus dapat melihat daftar booth miliknya beserta statusnya. | Must |
| FR-206 | Owner Tenant harus dapat memiliki beberapa akun staf dengan peran berbeda. | Should |

### 3.2 Manajemen Peran dan Akses

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-210 | Sistem harus mendefinisikan peran minimal: Admin Platform, Owner Tenant, Operator. | Must |
| FR-211 | Operator harus dapat masuk ke booth tanpa harus memiliki akses penuh ke akun Owner. | Must |
| FR-212 | PIN operator harus disimpan dalam bentuk hash, bukan teks biasa. | Must |
| FR-213 | Percobaan PIN yang salah harus dibatasi dan memicu penguncian sementara. | Must |
| FR-214 | Owner dapat mengubah atau mereset PIN operator booth miliknya. | Should |
| FR-215 | Sistem sebaiknya mencatat siapa yang mengubah pengaturan penting (audit log). | Should |

### 3.3 Lisensi dan Aktivasi Perangkat

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-220 | Aplikasi harus diaktifkan pada booth menggunakan kode aktivasi atau mekanisme setara. | Must |
| FR-221 | Aktivasi harus mengikat aplikasi pada booth dan tenant tertentu. | Must |
| FR-222 | Lisensi harus memiliki masa berlaku (tanggal mulai dan berakhir) dan status. | Must |
| FR-223 | Aplikasi harus memvalidasi lisensi saat dibuka dan secara berkala ketika online. | Must |
| FR-224 | Aplikasi harus tetap berjalan selama **masa tenggang offline** yang dapat dikonfigurasi, agar event tanpa internet tidak terganggu. | Must |
| FR-225 | Lisensi yang berakhir tidak boleh menghentikan sesi yang sedang berjalan atau menghapus data lokal. | Must |
| FR-226 | Aplikasi harus menampilkan peringatan sebelum lisensi berakhir kepada operator. | Should |
| FR-227 | Admin Platform harus dapat mencabut atau memindahkan lisensi dari booth. | Must |
| FR-228 | Lisensi sebaiknya mendukung paket fitur (mis. dasar, GIF/video, pembayaran, white-label). | Should |
| FR-229 | Pemeriksaan lisensi sebaiknya tahan terhadap manipulasi sederhana (mis. mengubah jam perangkat). | Should |

### 3.4 Event Profile dan Branding

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-230 | Owner/Operator harus dapat membuat dan memilih Event Profile aktif pada booth. | Must |
| FR-231 | Event Profile harus memuat: nama event, logo, warna, teks Welcome, frame aktif, dan pengaturan sesi. | Must |
| FR-232 | Perubahan Event Profile tidak boleh merusak hasil sesi event sebelumnya. | Must |
| FR-233 | Event Profile harus dapat diduplikasi dari event lain. | Should |
| FR-234 | Halaman unduh web harus dapat memakai branding event (logo, warna, teks). | Should |
| FR-235 | Event Profile sebaiknya dapat disiapkan dari jarak jauh lalu disinkronkan ke booth. | Should |
| FR-236 | Opsi white-label (menghilangkan identitas produk) tersedia untuk paket tertentu. | Could |

### 3.5 Persetujuan Pengunjung dan Privasi

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-240 | Aplikasi harus dapat menampilkan layar persetujuan singkat sebelum sesi dimulai (dapat diaktifkan/dinonaktifkan per event). | Must |
| FR-241 | Layar persetujuan harus menjelaskan data yang disimpan, tujuan, dan masa penyimpanan. | Must |
| FR-242 | Sistem harus mencatat bahwa persetujuan diberikan (waktu, versi teks persetujuan) pada sesi. | Must |
| FR-243 | Jika pengunjung tidak menyetujui, sistem harus menyediakan opsi tanpa unggah cloud atau tidak melanjutkan sesi, sesuai konfigurasi event. | Should |
| FR-244 | Pengunjung harus dapat meminta penghapusan hasil melalui halaman unduh atau kontak yang tersedia. | Must |
| FR-245 | Sistem harus menghapus file lokal dan cloud sesuai kebijakan retensi per tenant/event. | Must |
| FR-246 | Sistem harus menyediakan cara menghapus seluruh data suatu sesi atau event atas permintaan. | Must |
| FR-247 | Tenant harus dapat mengisi teks kebijakan privasi/persetujuan miliknya. | Should |

*Catatan: kepatuhan terhadap UU Pelindungan Data Pribadi (UU No. 27 Tahun 2022) dan ketentuan terkait harus dikonfirmasi dengan konsultan hukum sebelum peluncuran komersial.*

### 3.6 Pemantauan dan Dukungan Jarak Jauh

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-250 | Aplikasi harus mengirim laporan crash ke layanan pelaporan. | Must |
| FR-251 | Aplikasi harus mengirim "heartbeat" kesehatan booth (versi app, status kamera/printer, ruang penyimpanan, antrean tertunda) saat online. | Must |
| FR-252 | Owner dan Admin Platform harus dapat melihat status terakhir setiap booth. | Must |
| FR-253 | Sistem sebaiknya memberi notifikasi (email/push) ketika booth bermasalah (mis. offline lama, printer error, penyimpanan penuh). | Should |
| FR-254 | Operator harus dapat mengekspor paket diagnosis (log, konfigurasi, status) untuk dikirim ke dukungan. | Must |
| FR-255 | Log tidak boleh memuat kredensial, token rahasia, atau data pribadi pengunjung yang tidak perlu. | Must |
| FR-256 | Admin sebaiknya dapat mengubah konfigurasi tertentu booth dari jarak jauh (remote config). | Could |

### 3.7 Distribusi dan Pembaruan Aplikasi

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-260 | Sistem harus memiliki mekanisme pembaruan aplikasi yang terdefinisi (mis. MDM, Play Private/Internal, atau update in-app). | Must |
| FR-261 | Aplikasi harus menampilkan versi yang terpasang pada Dashboard Operator. | Must |
| FR-262 | Pembaruan tidak boleh dijalankan otomatis saat sesi pengunjung berlangsung. | Must |
| FR-263 | Migrasi database lokal harus aman dan tidak menghilangkan sesi/antrean yang belum tersinkron. | Must |
| FR-264 | Sistem sebaiknya mendukung rilis bertahap (staged rollout) dan kemampuan rollback. | Should |
| FR-265 | Backend harus kompatibel dengan beberapa versi aplikasi lama selama periode transisi. | Should |

### 3.8 Pembayaran per Sesi (opsional, sesuai model bisnis)

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-270 | Booth harus dapat dikonfigurasi sebagai gratis atau berbayar per event. | Should |
| FR-271 | Sistem harus mendukung pembayaran QRIS melalui payment gateway yang ditentukan. | Should |
| FR-272 | Sesi berbayar hanya dimulai setelah pembayaran terkonfirmasi. | Should |
| FR-273 | Sistem harus menangani kasus pembayaran berhasil tetapi sesi gagal (retry sesi atau pengembalian dana sesuai kebijakan). | Should |
| FR-274 | Setiap transaksi harus memiliki ID unik dan dicatat untuk rekonsiliasi. | Should |
| FR-275 | Sistem sebaiknya mendukung kode voucher atau sesi gratis. | Could |
| FR-276 | Sistem harus menangani pembayaran saat koneksi tidak stabil tanpa menciptakan transaksi ganda. | Should |
| FR-277 | Data kartu atau kredensial pembayaran tidak boleh diproses atau disimpan oleh aplikasi; seluruhnya ditangani payment gateway. | Must (jika fitur aktif) |

### 3.9 Dashboard Web Owner/Admin

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-280 | Dashboard web harus menyediakan login untuk Owner Tenant dan Admin Platform. | Should |
| FR-281 | Owner dapat melihat daftar booth, status, dan versi aplikasi. | Should |
| FR-282 | Owner dapat membuat dan mengelola event dan Event Profile. | Should |
| FR-283 | Owner dapat melihat galeri sesi per event sesuai kebijakan privasi dan retensi. | Should |
| FR-284 | Admin Platform dapat mengelola tenant, lisensi, dan paket. | Should |
| FR-285 | Owner dapat mengatur retensi dan menghapus data event. | Should |
| FR-286 | Dashboard dapat mengunduh seluruh hasil event dalam satu paket (mis. ZIP) atas permintaan. | Could |

### 3.10 Pelaporan dan Analitik

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-290 | Sistem harus mencatat metrik dasar: jumlah sesi, jumlah cetak, jumlah unduhan, per booth dan event. | Should |
| FR-291 | Owner dapat melihat ringkasan per event (jumlah sesi, frame terpopuler, jumlah cetak). | Should |
| FR-292 | Laporan dapat diekspor (CSV atau PDF). | Could |
| FR-293 | Jika pembayaran aktif, laporan harus memuat pendapatan dan transaksi. | Should |
| FR-294 | Analitik pengunjung tidak boleh mengidentifikasi individu tanpa persetujuan. | Must |

### 3.11 Berbagi dan Fitur Nilai Tambah

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-300 | Sistem sebaiknya menyediakan halaman galeri event yang dapat dibagikan. | Could |
| FR-301 | Sistem sebaiknya mendukung pengiriman hasil melalui WhatsApp atau email. | Could |
| FR-302 | Sistem sebaiknya menyediakan filter, stiker, atau background replacement sebagai fitur premium. | Could |
| FR-303 | Pustaka frame/template siap pakai dapat disediakan untuk tenant. | Could |
| FR-304 | Fitur premium harus dikontrol oleh paket lisensi (lihat FR-228). | Should |

### 3.12 Penagihan dan Administrasi Tenant

| ID | Kebutuhan | Prioritas |
|---|---|---|
| FR-310 | Admin Platform harus dapat membuat tenant baru dan menetapkan paket. | Must |
| FR-311 | Sistem harus mencatat riwayat lisensi dan perubahan paket. | Should |
| FR-312 | Sistem sebaiknya menyediakan data penggunaan untuk penagihan (booth aktif, event, sesi). | Should |
| FR-313 | Integrasi penagihan otomatis (invoice, pembayaran langganan) dapat ditambahkan. | Could |

------------------------------------------------------------------------

## 4. Kebutuhan Non-Fungsional Tambahan

### 4.1 Keamanan
- Isolasi data antar-tenant diuji secara eksplisit (percobaan akses lintas tenant harus gagal).
- Kunci administratif/service-role tidak ada di APK; aplikasi memakai kredensial terbatas per booth.
- Komunikasi dengan backend menggunakan TLS; pertimbangkan certificate pinning.
- Penyimpanan lokal sensitif (token booth, konfigurasi) dilindungi menggunakan Android Keystore/EncryptedSharedPreferences atau setara.
- Endpoint publik (halaman unduh, token) memiliki rate limiting dan respons seragam terhadap token tidak valid.
- Audit keamanan dasar dan pemindaian dependensi sebelum rilis komersial.

### 4.2 Keandalan dan Ketersediaan
- Booth harus tetap beroperasi penuh tanpa backend (offline-first tetap berlaku untuk semua fitur komersial yang memungkinkan).
- Kegagalan layanan lisensi, pembayaran, atau pelaporan tidak boleh menghilangkan foto atau menghentikan sesi berjalan (kecuali verifikasi pembayaran pada mode berbayar).
- Backup basis data backend dan prosedur pemulihan harus terdefinisi.
- Target ketersediaan layanan cloud (SLA) perlu ditetapkan sesuai paket yang dijual.

### 4.3 Skalabilitas dan Biaya
- Arsitektur backend harus mampu menangani pertumbuhan jumlah booth dan sesi tanpa perubahan desain besar.
- Estimasi biaya cloud per sesi (penyimpanan, bandwidth, pemrosesan) harus dihitung dan dipakai dalam penentuan harga.
- Kompresi dan kebijakan retensi harus mengendalikan biaya penyimpanan (mis. penghapusan otomatis setelah N hari).

### 4.4 Kepatuhan dan Legal
- Syarat dan Ketentuan layanan serta Kebijakan Privasi tersedia untuk tenant dan pengunjung.
- Perjanjian pengolahan data antara pemilik produk dan tenant ditetapkan.
- Lisensi pihak ketiga (library, SDK kamera/printer, font, aset) diperiksa untuk penggunaan komersial.
- Hak atas aset frame/template dan font yang digunakan harus jelas.

### 4.5 Pemeliharaan
- Versi API backend memiliki kontrol versi dan kompatibilitas mundur.
- Terdapat lingkungan terpisah: development, staging, production.
- Proses CI/CD untuk build, pengujian, dan rilis aplikasi dan backend.

------------------------------------------------------------------------

## 5. Rancangan Data Tambahan

### 5.1 Entitas Backend Tambahan

| Entitas | Fungsi |
|---|---|
| `tenants` | Data klien/pemilik |
| `tenant_users` | Akun staf dan perannya per tenant |
| `licenses` | Lisensi, masa berlaku, paket, status |
| `booth_activations` | Pengikatan perangkat ke booth dan tenant |
| `events` | Data event |
| `event_profiles` | Branding dan konfigurasi event |
| `consent_records` | Catatan persetujuan pengunjung per sesi |
| `device_heartbeats` | Status kesehatan booth berkala |
| `app_releases` | Versi aplikasi dan kebijakan rilis |
| `payments` | Transaksi per sesi (jika diaktifkan) |
| `audit_logs` | Catatan perubahan penting |
| `usage_metrics` | Agregasi penggunaan untuk laporan dan penagihan |

### 5.2 Penambahan pada Entitas Lokal

- `AppLicenseState`: status lisensi terakhir, waktu validasi terakhir, masa tenggang offline.
- `EventProfile`: salinan lokal konfigurasi dan branding event aktif.
- `ConsentRecord`: persetujuan per sesi (disinkronkan ke backend).
- `HeartbeatJob`: antrean laporan kesehatan.
- Kolom tambahan pada `Session`: `tenant_id`, `event_id`, `consent_id`, `payment_id` (opsional).

------------------------------------------------------------------------

## 6. Pengujian dan Kriteria Penerimaan Komersial

### 6.1 Pengujian Tambahan
- Isolasi tenant: pengguna tenant A tidak dapat membaca atau menulis data tenant B.
- Lisensi: aktivasi, perpanjangan, kedaluwarsa, pencabutan, dan masa tenggang offline.
- Event berjalan penuh tanpa internet dengan lisensi dalam masa tenggang.
- Pergantian Event Profile tidak mengubah sesi lama.
- Persetujuan tercatat dan permintaan penghapusan benar-benar menghapus file lokal dan cloud.
- Update aplikasi dengan antrean upload tertunda tidak menghilangkan data.
- Pembayaran (jika aktif): sukses, gagal, timeout, pembayaran ganda, dan sesi gagal setelah bayar.
- Uji beban: banyak booth mengirim heartbeat dan unggahan bersamaan.

### 6.2 Kriteria Go-Live Komersial
Aplikasi belum boleh dijual sebelum:

1. Seluruh kriteria Go-Live pada SRS utama terpenuhi.
2. Isolasi tenant dan keamanan kunci lulus pengujian.
3. Aktivasi, lisensi, dan masa tenggang offline berfungsi dan teruji.
4. Persetujuan, retensi, dan penghapusan data berfungsi.
5. Crash reporting dan heartbeat aktif dan dapat dipantau.
6. Mekanisme pembaruan aplikasi teruji pada perangkat nyata.
7. Syarat Layanan, Kebijakan Privasi, dan pemeriksaan lisensi pihak ketiga selesai.
8. Biaya per sesi telah dihitung dan harga ditetapkan.
9. Dokumentasi dan SOP operator tersedia, dan dukungan teknis sudah siap.
10. Minimal satu event percontohan (pilot) berhasil dijalankan.

------------------------------------------------------------------------

## 7. Dokumentasi dan Dukungan

| Kebutuhan | Penjelasan |
|---|---|
| Panduan operator | Langkah persiapan, operasi, dan penutupan event |
| Checklist pra-event | Kamera, printer, kertas/tinta, baterai, internet, penyimpanan, lisensi |
| Panduan pemecahan masalah | Kamera/printer terputus, upload gagal, lisensi bermasalah |
| Panduan Owner | Mengelola booth, event, branding, laporan |
| Paket cadangan | Kabel, adaptor, tablet atau printer cadangan |
| Kanal dukungan | Kontak, jam layanan, dan target waktu respons (SLA) |
| Pelatihan | Materi singkat untuk operator baru |

------------------------------------------------------------------------

## 8. Roadmap Tambahan

### Tahap A — Fondasi Komersial (paralel dengan Tahap 2–4 SRS utama)
- Skema multi-tenant dan RLS.
- `tenant_id`, `booth_id`, `event_id` di seluruh entitas.
- Kerangka lisensi dan aktivasi.
- Crash reporting dan heartbeat dasar.

**Output:** fondasi data dan keamanan yang siap dijual.

### Tahap B — Event Profile dan Privasi (paralel dengan Tahap 5–8)
- Event Profile dan branding.
- Layar persetujuan dan pencatatan consent.
- Retensi dan penghapusan data.
- Branding halaman unduh.

**Output:** satu booth dapat dipakai untuk event klien berbeda dengan identitas berbeda.

### Tahap C — Operasional Skala Kecil (setelah Tahap 9 SRS utama)
- Mekanisme pembaruan aplikasi.
- Dashboard web dasar untuk Owner/Admin.
- Notifikasi masalah booth.
- Dokumentasi operator dan SOP.
- **Event percontohan (pilot).**

**Output:** siap dijual terbatas kepada klien pertama.

### Tahap D — Monetisasi dan Pertumbuhan
- Pembayaran QRIS per sesi (jika sesuai model bisnis).
- Laporan dan analitik.
- Galeri event dan berbagi lanjutan.
- Fitur premium (filter, background, stiker).
- Penagihan otomatis.

**Output:** produk komersial penuh.

------------------------------------------------------------------------

## 9. Risiko dan Keputusan yang Belum Final

| Area | Risiko / keputusan |
|---|---|
| Model bisnis | Sewa, langganan, jual paket, atau berbayar per sesi belum diputuskan |
| Legal | Kepatuhan UU PDP, persetujuan, dan retensi perlu ditinjau konsultan hukum |
| Lisensi | Mekanisme anti-penyalinan dan lama masa tenggang offline belum ditentukan |
| Distribusi | MDM, Play Private, atau sideload untuk update belum diputuskan |
| Pembayaran | Pemilihan payment gateway, biaya, dan kebijakan refund belum ditetapkan |
| Biaya cloud | Biaya per sesi belum dihitung; berisiko merugikan jika harga terlalu rendah |
| Multi-tenant | Strategi isolasi (RLS bersama vs proyek terpisah) belum diputuskan |
| Dukungan | Kapasitas dan SLA dukungan lapangan belum ditetapkan |
| White-label | Apakah diizinkan dan pada paket apa belum diputuskan |
| Hardware | Paket booth standar (tablet, kamera, printer) untuk dijual belum ditetapkan |

------------------------------------------------------------------------

## 10. Rekomendasi Prioritas

**Rancang dari awal (murah sekarang, mahal jika ditambal belakangan):**
multi-tenant dan ID tenant/booth/event, lisensi dan aktivasi, Event Profile, crash reporting dan heartbeat, rencana pembaruan aplikasi, serta persetujuan dan retensi data.

**Tunda sampai MVP stabil dan terbukti di event nyata:**
pembayaran QRIS, dashboard web lengkap, analitik dan laporan, galeri event, fitur kreatif premium, dan penagihan otomatis.

**Prinsip utama tetap:** hasil foto aman tersimpan lokal terlebih dahulu; kegagalan lisensi, jaringan, pembayaran, printer, atau fitur tambahan tidak boleh menghilangkan hasil sesi yang sedang berjalan.

------------------------------------------------------------------------

## 11. Catatan Finalisasi

Sebelum menjadi spesifikasi implementasi final, tetapkan:

- Model bisnis dan struktur harga.
- Apakah booth berbayar per sesi diperlukan pada rilis pertama.
- Jumlah booth dan tenant yang ditargetkan pada tahun pertama.
- Strategi distribusi dan pembaruan aplikasi.
- Provider backend, pembayaran, dan crash reporting.
- Kebijakan privasi, retensi, dan masa tenggang lisensi offline.
- Paket fitur yang dijual dan pembedanya.
- Kanal dan standar dukungan pelanggan.
