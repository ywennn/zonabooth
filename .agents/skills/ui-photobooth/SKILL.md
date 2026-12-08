---
name: photobooth-ui-modern
description: Panduan UI/UX modern anti AI-slop untuk aplikasi Photobooth Kiosk Android (Jetpack Compose). Mencakup arah visual, palet warna, tipografi, animasi, UX ramah pengguna, copywriting profesional, dan navigasi lengkap Visitor + Operator. Gunakan setiap membuat atau merevisi layar, komponen, teks UI, atau alur navigasi.
---

# UI Modern Anti AI-Slop — Photobooth Kiosk

Skill ini menggantikan dan memperluas `SKILL-ui-anti-ai-slop.md`. Jika ada konflik, skill ini yang dipakai.

------------------------------------------------------------------------

## 0. Cara memakai skill ini
Sebelum menulis kode layar apa pun:
1. Baca bagian 1 (arah visual) dan 2 (token). Semua warna, ukuran, dan animasi harus berasal dari token.
2. Cari layar terkait di bagian 7 (navigasi) dan bagian 6 (copywriting) agar teks dan alur konsisten.
3. Selesaikan dengan checklist di bagian 10.

------------------------------------------------------------------------

## 1. Arah visual: "Modern Studio"

**Satu kalimat:** studio foto modern yang bersih. Latar gelap netral supaya foto dan preview kamera menjadi bintang, satu warna aksen hangat untuk aksi utama, tipografi tegas, ruang kosong yang lega.

Kata kunci: *fokus, tenang, presisi, hangat, profesional.*

### Yang DILARANG (ciri AI-slop)
- Gradient ungu-biru/pink-ungu, atau gradient sebagai latar utama.
- Glassmorphism/blur di mana-mana, glow neon, blob dekoratif.
- Emoji sebagai ikon atau dekorasi UI.
- Kartu seragam dengan sudut membulat dan bayangan lembut yang sama di semua layar.
- Tiga kartu fitur sejajar sebagai solusi semua layout.
- Copy generik: "Selamat datang di masa depan", "Pengalaman tanpa batas", "Abadikan momen berhargamu".
- Statistik/data palsu, nama placeholder, lorem ipsum.
- Semua tombol berbentuk pil dengan bobot visual sama.
- Animasi dekoratif yang berjalan terus-menerus.
- Ikon campur-aduk dari beberapa set gaya berbeda.

### Prinsip pembeda
- **Satu aksi utama per layar**, besar dan jelas. Aksi lain lebih tenang.
- **Foto dan preview adalah konten utama**; UI mundur ke belakang.
- **Kontras tegas**, bukan abu-abu pucat.
- **Bentuk konsisten**: satu bahasa sudut (lihat token Shape), satu set ikon, satu gaya ilustrasi (atau tidak ada).
- **Detail fungsional, bukan hiasan**: garis tipis, label status, indikator jelas.

------------------------------------------------------------------------

## 2. Design Tokens (wajib, simpan di `core/designsystem/`)

Dilarang hardcode warna, ukuran, durasi, atau font di Composable.

### 2.1 Warna

Tema utama Visitor Mode: **gelap**. Operator Mode: gelap juga untuk konsistensi, dengan permukaan sedikit lebih terang agar padat informasi tetap terbaca. Sediakan varian terang (`ThemeMode.Light`) sebagai opsi event siang/outdoor.

**Netral (gelap)**

| Token | Hex | Penggunaan |
|---|---|---|
| `ink950` | `#0D0E11` | Latar utama |
| `ink900` | `#14161A` | Latar layar sekunder |
| `ink800` | `#1C1F25` | Permukaan kartu/panel |
| `ink700` | `#262A32` | Permukaan terangkat, input |
| `ink600` | `#363B45` | Garis/border kuat |
| `ink500` | `#4A505C` | Border halus, disabled |
| `ink300` | `#9AA1AD` | Teks sekunder |
| `ink200` | `#C5CAD3` | Teks tersier di atas gelap |
| `paper50` | `#F6F3EE` | Teks utama di atas gelap, latar tema terang |
| `white` | `#FFFFFF` | Teks pada aksen kuat |

**Aksen (satu saja sebagai identitas)**

| Token | Hex | Penggunaan |
|---|---|---|
| `flash500` | `#FF5A36` | Aksi utama (Mulai, Ambil Foto), countdown aktif |
| `flash600` | `#E8481F` | Tekan/pressed |
| `flash300` | `#FF9A82` | Aksen pada latar gelap untuk teks kecil/ikon |
| `flashContainer` | `#3A1A12` | Latar lembut berisi aksen |

Warna aksen boleh diganti per Event Profile (white-label), tetapi harus lolos uji kontras (lihat 2.2). Simpan sebagai `accent`, `onAccent`, `accentPressed`, `accentContainer`.

**Status (bermakna, bukan dekorasi)**

| Token | Hex | Arti |
|---|---|---|
| `success` | `#2FBF71` | Siap, tersambung, selesai |
| `warning` | `#F5A524` | Perlu perhatian, menunggu |
| `error` | `#E5484D` | Gagal, terputus |
| `info` | `#4C9AFF` | Informasi netral, sedang diproses |

Status **tidak boleh hanya warna**: selalu sertakan ikon + teks.

**Tema terang (opsional)**: latar `paper50`, permukaan `#FFFFFF`, teks `ink950`, aksen sama.

### 2.2 Aturan kontras
- Teks isi: kontras minimal 4.5:1. Teks besar (≥ 24sp) dan komponen UI: minimal 3:1.
- Teks putih di atas `flash500`: gunakan hanya untuk teks tebal ≥ 18sp (periksa kontras; jika kurang, pakai `ink950` sebagai teks pada aksen terang).
- Uji tema terang di bawah cahaya ruangan terang atau outdoor; kiosk sering dilihat dengan silau.
- Dilarang memakai teks `ink300` pada permukaan `ink700` untuk informasi penting.

### 2.3 Elevasi dan bentuk
- Hindari bayangan tebal. Pisahkan lapisan dengan **perbedaan warna permukaan** dan **border 1dp** (`ink600`).
- Satu bahasa sudut:
  - `shapeSmall` = 8dp (chip, input)
  - `shapeMedium` = 14dp (kartu, panel)
  - `shapeLarge` = 24dp (modal, kartu frame)
  - `shapeAction` = 16dp (tombol utama kiosk)
  - Pil penuh (`50%`) hanya untuk chip status dan toggle.
- Jangan campur lebih dari tiga radius pada satu layar.

### 2.4 Tipografi

Karena aplikasi **offline-first**, font harus di-**bundle** di `res/font` (jangan memakai downloadable fonts).

| Peran | Font yang disarankan | Catatan |
|---|---|---|
| Display (judul besar, countdown) | **Bricolage Grotesque** (Bold/ExtraBold) | Karakter tegas, tidak generik. Alternatif: Sora, Outfit |
| Body/UI | **DM Sans** (Regular/Medium/SemiBold) | Terbaca di tablet. Alternatif: Manrope |
| Angka/kode (PIN, ID sesi, log) | **JetBrains Mono** atau DM Mono | Hanya Operator Mode |

Pastikan lisensi font mengizinkan penggunaan komersial dan embedding (mis. SIL OFL). Catat lisensinya.

**Skala (kiosk, tablet 10")**

| Token | Ukuran / line-height | Penggunaan |
|---|---|---|
| `countdown` | 220sp / 220sp | Angka countdown |
| `displayXL` | 56sp / 60sp | Judul Welcome |
| `displayL` | 40sp / 46sp | Judul layar |
| `titleL` | 28sp / 34sp | Judul bagian |
| `titleM` | 22sp / 28sp | Judul kartu |
| `bodyL` | 20sp / 28sp | Teks utama kiosk |
| `bodyM` | 17sp / 24sp | Teks Operator Mode |
| `label` | 15sp / 20sp, Medium | Label tombol sekunder, chip |
| `caption` | 13sp / 18sp | Keterangan kecil (jangan untuk info penting) |

Aturan: teks Visitor Mode minimal 17sp; judul memakai font Display, selebihnya Body. Maksimal 6 level per layar.

### 2.5 Spasi dan grid
- Skala 4dp: `4, 8, 12, 16, 24, 32, 48, 64`.
- Margin layar Visitor: 48dp; Operator: 32dp.
- Landscape tablet: grid 12 kolom; konten utama tidak melebar penuh (maks 1200dp untuk teks).
- Beri ruang kosong; jangan memenuhi layar hanya karena ada ruang.

### 2.6 Ikon
- Satu set saja: **Material Symbols Rounded** (bobot 400, optical size sesuai) atau satu set kustom.
- Ukuran: 24dp (UI), 32dp (aksi), 48–64dp (Visitor, status besar).
- Ikon selalu punya `contentDescription` bermakna.

------------------------------------------------------------------------

## 3. Komponen inti (bangun sekali, pakai di mana-mana)

| Komponen | Aturan |
|---|---|
| `PrimaryButton` | Tinggi 72dp (Visitor) / 56dp (Operator), lebar penuh atau min 280dp, latar `accent`, teks `titleM` Bold, `shapeAction`. Satu per layar. |
| `SecondaryButton` | Outline `ink600`, teks `paper50`, tinggi sama. |
| `TertiaryTextButton` | Hanya teks + ikon; untuk "Kembali", "Lewati". Target sentuh tetap ≥ 56dp. |
| `FrameCard` | Preview frame dengan rasio asli; border `ink600`, terpilih: border 3dp `accent` + ikon centang. Bukan kartu serba sama dengan teks panjang. |
| `StatusChip` | Ikon + label + warna status (mis. "Kamera • Tersambung"). |
| `CountdownRing` | Angka besar di tengah + ring progres tipis; lihat animasi. |
| `ProgressDots` | Jumlah foto (mis. 2 dari 4) dengan titik terisi/kosong + teks. |
| `InlineBanner` | Pesan kontekstual (warning/error/info) dengan aksi. |
| `ConfirmDialog` | Judul spesifik, penjelasan akibat, tombol aksi bernama jelas ("Hapus frame", bukan "OK"). |
| `EmptyState` | Ilustrasi sederhana/ikon + 1 kalimat + 1 aksi. |
| `LoadingState` | Skeleton atau progres bermakna; jangan spinner polos untuk proses > 2 detik. |
| `OperatorTopBar` | Judul layar, status ringkas booth, tombol keluar ke Visitor Mode. |

Semua komponen: stateless, menerima state + lambda; punya `@Preview` untuk tiap state dan ukuran tablet (landscape & portrait).

------------------------------------------------------------------------

## 4. Animasi dan Motion

### 4.1 Prinsip
- Animasi **menjelaskan perubahan** (dari mana, ke mana, apa yang terjadi), bukan menghias.
- Cepat dan halus: pengunjung sedang antre.
- Jangan membebani CPU/GPU saat preview kamera berjalan.

### 4.2 Token motion

| Token | Nilai | Penggunaan |
|---|---|---|
| `durationInstant` | 90 ms | Respons sentuh (press) |
| `durationShort` | 180 ms | Perubahan komponen kecil, chip, toggle |
| `durationMedium` | 280 ms | Transisi antar-layar, muncul panel |
| `durationLong` | 420 ms | Transisi besar, hasil muncul |
| `easeStandard` | `CubicBezier(0.2, 0.0, 0.0, 1.0)` | Elemen masuk/geser |
| `easeEmphasized` | `CubicBezier(0.3, 0.0, 0.0, 1.0)` | Fokus/aksen |
| `easeExit` | `CubicBezier(0.4, 0.0, 1.0, 1.0)` | Elemen keluar |

Elemen keluar lebih cepat daripada masuk.

### 4.3 Animasi per momen

| Momen | Animasi |
|---|---|
| Tekan tombol | Skala 0.97 selama `durationInstant`, kembali dengan `easeStandard`; haptic ringan jika ada. |
| Pindah layar Visitor | Geser horizontal 24dp + fade, `durationMedium`; arah maju ke kanan, mundur ke kiri. |
| Pilih frame | Kartu terpilih membesar 1.03 + border aksen; yang lain meredup ke 70%. |
| Countdown | Angka berganti dengan skala-turun + fade (1.15 → 1.0) per detik; ring menyusut sinkron. Tiga detik terakhir: angka berubah ke warna aksen, getaran skala halus. |
| Ambil foto | Flash putih 120 ms (opasitas 0 → 0.85 → 0), lalu thumbnail hasil "terbang" mengecil ke slot progres. |
| Progres foto | Titik terisi dengan animasi skala (0 → 1.2 → 1.0). |
| Review | Foto masuk bertahap (stagger 60 ms) dari bawah 16dp + fade. |
| Rendering | Progres bermakna ("Menyusun foto…", "Menyiapkan cetak…") dengan bar determinate jika memungkinkan. |
| Hasil siap | Hasil muncul dengan skala 0.96 → 1.0 + fade, `durationLong`; centang status muncul setelahnya. |
| QR muncul | Fade + skala halus; bila belum online, tampilkan kartu "Menunggu upload" statis tanpa animasi kemenangan. |
| Error/peringatan | Banner turun dari atas 12dp + fade; jangan menggoyang layar. |
| Idle timeout | Dialog "Masih di sini?" dengan ring hitung mundur 10 detik. |

### 4.4 Aturan teknis
- Gunakan `animate*AsState`, `AnimatedContent`, `updateTransition`, `AnimatedVisibility`; hindari animasi yang memicu recomposition besar.
- **Jangan** menganimasikan di atas `PreviewView`/`TextureView` kamera selain overlay ringan; pindahkan efek berat ke layer terpisah (`graphicsLayer`).
- Hormati pengaturan aksesibilitas "Hapus animasi" / `reduceMotion`: ganti dengan fade pendek atau langsung.
- Animasi berulang (pulse) hanya pada elemen yang sedang menunggu aksi dan berhenti setelah 3 siklus.
- Target 60 fps; uji di tablet target saat preview kamera aktif.

### 4.5 Suara dan haptik (opsional)
- Bunyi tik countdown dan shutter dapat diatur di Session Settings (FR-077). Default: shutter aktif, tik countdown aktif.
- Jangan memakai suara untuk navigasi biasa.

------------------------------------------------------------------------

## 5. UX yang ramah pengguna

### 5.1 Prinsip Visitor Mode
1. **Satu keputusan per layar.** Jangan minta memilih frame, jumlah cetak, dan filter sekaligus.
2. **Selalu tahu posisi:** indikator langkah (mis. "Langkah 2 dari 4: Foto") pada layar-layar sesi.
3. **Selalu ada jalan keluar:** tombol "Kembali"/"Batal" jelas sampai sesi dimulai; setelah mulai, batalkan lewat konfirmasi.
4. **Tidak ada jalan buntu:** setiap error punya tindakan berikutnya yang jelas atau memanggil operator.
5. **Target sentuh besar:** tombol utama 72dp, jarak antar-target ≥ 16dp, hindari tombol di tepi layar yang mudah tersentuh tidak sengaja.
6. **Umpan balik instan:** respons visual < 100 ms pada setiap sentuhan.
7. **Jangan membuat pengunjung menunggu tanpa informasi:** proses > 2 detik tampilkan progres bermakna.
8. **Jangan menghukum kesalahan:** retake dan batal murah dan mudah.
9. **Tahan terhadap sentuhan ganda:** debounce tombol aksi (≈ 400 ms) dan nonaktifkan setelah ditekan.
10. **Idle timeout** kembali ke Welcome setelah peringatan; data sesi yang belum selesai ditangani sesuai pengaturan (batal atau pulihkan).

### 5.2 Prinsip Operator Mode
- Padat informasi namun tertata; operator sering berada di bawah tekanan waktu.
- **Status sekilas:** panel kesehatan (kamera, printer, penyimpanan, koneksi, antrean sync, lisensi) selalu terlihat di Dashboard.
- **Pemeriksaan kesiapan** berupa checklist dengan hasil per item dan tombol "Perbaiki" yang membawa langsung ke layar terkait.
- Tindakan destruktif perlu konfirmasi spesifik; tindakan aman cukup satu ketukan.
- Pengaturan dikelompokkan jelas dan punya nilai default yang masuk akal; tampilkan "Tersimpan" setelah perubahan, atau tombol Simpan yang jelas (jangan ambigu).
- Tampilkan satuan dan pratinjau efek (mis. ukuran cetak, rasio) di dekat kontrolnya.

### 5.3 Aksesibilitas
- `contentDescription`, role, dan urutan fokus benar; mendukung TalkBack untuk Operator Mode.
- Kontras sesuai 2.2; status tidak hanya dengan warna.
- Mendukung ukuran font sistem hingga 130% tanpa teks terpotong pada layar kritis.
- Mendukung dua bahasa (**Indonesia** default, **English** opsional) lewat `strings.xml`; tidak ada teks hardcode.
- Hindari kedipan cepat (> 3 kali/detik).

### 5.4 State yang wajib ada pada setiap layar
Loading, Empty, Content, Error (dengan tindakan), Offline/terbatas, dan Disabled (dengan alasan). Setiap state punya `@Preview`.

### 5.5 Kondisi khusus kiosk
- Layar selalu menyala; cegah rotasi tidak sengaja (kunci orientasi sesuai perangkat).
- Sembunyikan system bar (immersive mode); atur lock task.
- Jaga agar sentuhan palm/rejection tidak memicu aksi tidak sengaja pada tepi layar.
- Perbolehkan layar tetap berfungsi saat jaringan hilang; indikator jaringan hanya di Operator Mode, bukan menakut-nakuti pengunjung.

------------------------------------------------------------------------

## 6. Copywriting profesional (Bahasa Indonesia)

### 6.1 Suara dan nada
- **Ramah, jelas, singkat, percaya diri.** Seperti staf studio yang sigap.
- Bahasa Indonesia baku yang luwes (hindari terlalu kaku maupun slang berlebihan). Gunakan "kamu" untuk Visitor jika brand santai, atau netral tanpa kata ganti (kalimat perintah). Pilih satu dan konsisten untuk seluruh aplikasi.
- Operator Mode: lebih lugas dan teknis, tanpa basa-basi.
- Kalimat aksi diawali kata kerja. Tombol maksimal 3 kata.
- Satu ide per kalimat. Hindari tanda seru berlebihan (maksimal satu pada momen keberhasilan).
- Jangan menyalahkan pengguna; jelaskan keadaan dan langkah berikutnya.
- Hindari: istilah teknis pada Visitor ("sinkronisasi gagal", "timeout"), jargon pemasaran kosong, kalimat pasif panjang, huruf KAPITAL untuk seluruh kalimat.

### 6.2 Bank copy (Visitor Mode)

| Konteks | Teks |
|---|---|
| Welcome judul | "Siap difoto?" atau nama event dari Event Profile |
| Welcome sub | "Sentuh layar untuk mulai." |
| Tombol utama Welcome | "Mulai" |
| Persetujuan judul | "Sebelum mulai" |
| Persetujuan isi | "Foto kamu akan disimpan sementara agar bisa diunduh lewat QR. Data dihapus otomatis setelah {N} hari." |
| Persetujuan tombol | "Setuju dan lanjut" / "Kembali" |
| Pilih frame judul | "Pilih bingkai" |
| Pilih frame sub | "Ada {n} pilihan. Sentuh untuk melihat." |
| Tombol lanjut | "Pakai bingkai ini" |
| Persiapan kamera | "Lihat ke kamera dan atur posisi." |
| Tombol mulai sesi | "Mulai foto" |
| Countdown sub | "Foto {i} dari {n}" |
| Setelah jepret | "Bagus!" (satu kata, bukan kalimat panjang) |
| Review judul | "Cek hasilmu" |
| Review sub | "Sentuh foto untuk mengulang yang itu saja." |
| Retake tombol | "Ulangi foto ini" |
| Retake semua | "Ulangi semua" |
| Lanjut | "Lihat hasil akhir" |
| Rendering | "Menyusun fotomu…" lalu "Menyiapkan hasil cetak…" |
| Hasil siap | "Fotomu sudah jadi." |
| Cetak berjalan | "Sedang mencetak. Biasanya sekitar {n} detik." |
| Cetak antre | "Cetakan kamu masuk antrean." |
| Printer gagal | "Cetakan belum bisa keluar. Fotomu aman tersimpan, panggil petugas untuk bantuan." |
| QR siap | "Pindai untuk unduh fotomu." |
| QR menunggu | "Link unduh sedang disiapkan. QR akan aktif sebentar lagi." |
| Selesai | "Terima kasih! Sampai jumpa." |
| Idle peringatan | "Masih di sini? Layar akan kembali ke awal dalam {n} detik." |
| Idle tombol | "Saya masih di sini" |

### 6.3 Bank copy (error ke Visitor)
Formula: **apa yang terjadi + keadaan fotomu + tindakan**.

| Kondisi | Teks |
|---|---|
| Kamera terputus saat sesi | "Kamera sedang tidak terbaca. Fotomu yang sudah diambil aman. Mohon tunggu, petugas akan membantu." |
| Penyimpanan penuh | "Booth sedang tidak bisa menyimpan foto baru. Mohon hubungi petugas." |
| Sesi kedaluwarsa | "Waktu sesi habis. Mulai lagi kapan saja." |
| Tidak ada koneksi (unduh) | "Link unduh akan aktif begitu booth terhubung. Fotomu sudah tersimpan." |
| Gagal render | "Hasil akhir belum bisa dibuat. Foto aslimu aman. Coba lagi atau panggil petugas." |

### 6.4 Bank copy (Operator Mode)

| Konteks | Teks |
|---|---|
| Dashboard judul | "Dashboard" |
| Status siap | "Siap digunakan" |
| Status belum siap | "Belum siap: {n} hal perlu diperbaiki" |
| Kamera tersambung | "Kamera tersambung • {model}" |
| Kamera terputus | "Kamera tidak terdeteksi. Periksa kabel/koneksi lalu tekan Hubungkan ulang." |
| Printer offline | "Printer tidak merespons. Pastikan menyala dan terhubung." |
| Penyimpanan hampir penuh | "Sisa penyimpanan {x} GB. Hapus sesi lama atau ubah retensi." |
| Antrean upload | "{n} file menunggu diunggah" |
| Upload sukses | "Semua file sudah terunggah" |
| Lisensi akan berakhir | "Lisensi berakhir dalam {n} hari. Hubungi admin untuk memperpanjang." |
| Tes cetak | "Cetak halaman uji" |
| Simpan | "Simpan perubahan" / "Tersimpan" |
| Hapus frame konfirmasi judul | "Hapus frame “{nama}”?" |
| Hapus frame konfirmasi isi | "Frame tidak lagi muncul di Visitor Mode. Hasil sesi lama tidak terpengaruh." |
| Hapus frame tombol | "Hapus frame" / "Batal" |
| PIN salah | "PIN salah. Sisa {n} percobaan." |
| PIN terkunci | "Terlalu banyak percobaan. Coba lagi dalam {mm:ss}." |
| Masuk Visitor Mode | "Mulai Visitor Mode" |
| Keluar Visitor Mode | "Keluar ke Operator" |

### 6.5 Aturan pengelolaan teks
- Semua teks di `strings.xml` (id + en), memakai placeholder terformat (`%1$d`), bukan penggabungan string.
- Tangani bentuk jamak/angka dengan benar.
- Satu istilah untuk satu konsep: *bingkai* (frame) di Visitor, *Frame* boleh di Operator; *sesi*, *cetak*, *unduh*, *hasil*. Jangan campur "print/cetak", "download/unduh".
- Teks panjang diuji di layar kecil dan ukuran font 130%.
- Tinjau copy oleh orang kedua sebelum rilis.

------------------------------------------------------------------------

## 7. Navigasi lengkap

Gunakan **Navigation Compose** dengan dua grafik terpisah dan route bertipe (sealed class / type-safe routes). Visitor dan Operator tidak berbagi back stack.

### 7.1 Peta navigasi Visitor Mode (linear, ditandai langkah)

```text
Welcome
  └─ [Consent]            (jika diaktifkan di Event Profile)
      └─ FrameSelect
          └─ CameraReady  (preview + atur posisi)
              └─ Capture  (countdown + jepret berulang)
                  └─ Review (retake per foto / semua)
                      └─ Rendering
                          └─ Result (cetak + QR + status)
                              └─ Finish → Welcome (reset sesi)
```

Aturan:
- Back dari FrameSelect → Welcome; dari CameraReady → FrameSelect.
- **Capture** dan **Rendering** tidak bisa kembali dengan tombol back; hanya "Batalkan sesi" dengan konfirmasi (Capture) atau tidak ada (Rendering).
- Back sistem Android dinonaktifkan di Visitor Mode, kecuali yang didefinisikan di atas.
- Setiap transisi tahap menyimpan status sesi (pemulihan).
- Idle timeout dari layar mana pun sebelum Capture → Welcome; setelah Capture dimulai → peringatan lalu sesi ditandai `CANCELLED`/`RECOVERY_REQUIRED` sesuai pengaturan.
- Indikator langkah muncul di FrameSelect → Result (mis. 4 titik).
- Tidak ada menu hamburger atau tab pada Visitor Mode.

### 7.2 Akses ke Operator Mode
- Dari Welcome: **tekan-tahan 3 detik** pada area logo/sudut tertentu (area terlihat samar untuk operator, tidak ditandai bagi pengunjung). Beri umpan balik progres halus (ring) setelah 1 detik.
- Masukkan PIN → `OperatorDashboard`.
- Keluar: tombol "Mulai Visitor Mode" (setelah pemeriksaan kesiapan) atau "Keluar ke Operator" dari Visitor melalui akses yang sama.
- Sesi operator berakhir otomatis setelah tidak aktif {N} menit.

### 7.3 Peta navigasi Operator Mode
Gunakan **navigation rail** (kiri) pada tablet landscape; bottom bar pada portrait. Maksimal 6 destinasi utama.

```text
OperatorDashboard                (rail: Dashboard)
  ├─ Pemeriksaan Kesiapan        (checklist → tombol "Perbaiki" ke layar terkait)
  └─ Mulai Visitor Mode

Perangkat                        (rail: Perangkat)
  ├─ Kamera   (status, live preview, resolusi, test capture)
  └─ Printer  (status, konfigurasi, test print, antrean cetak)

Frame                            (rail: Frame)
  ├─ Daftar Frame  (aktif/nonaktif, duplikat, hapus)
  ├─ Impor Frame   (dari file)
  └─ Canvas Editor (canvas, slot foto, layer, elemen, preview, simpan)

Sesi                             (rail: Sesi)
  ├─ Pengaturan Sesi (countdown, jumlah foto, retake, timeout, cetak, format file, retensi)
  └─ Riwayat Sesi    (daftar, detail, status cetak/upload, buka hasil lokal)

Sinkronisasi & Cloud             (rail: Sinkron)
  ├─ Status Cloud
  └─ Antrean Upload (jumlah tertunda, coba ulang)

Pengaturan                       (rail: Pengaturan)
  ├─ Event Profile (branding, teks, frame aktif)
  ├─ Keamanan (ubah PIN, timeout operator)
  ├─ Lisensi & Versi
  ├─ Bahasa & Tema
  └─ Diagnosis (ekspor log)
```

Aturan:
- Rail menampilkan ikon + label; destinasi aktif jelas (indikator aksen).
- Badge pada Dashboard/Sinkron jika ada masalah atau antrean.
- Back dalam Operator Mode berperilaku standar (stack per destinasi rail), dengan tombol "Kembali" eksplisit di TopBar pada layar bertingkat.
- **Canvas Editor** layar penuh: panel properti kanan, alat kiri, kanvas tengah; keluar dengan konfirmasi jika ada perubahan belum disimpan.
- Perpindahan dari layar "Perbaiki" memakai deep link internal ke layar + bagian yang relevan.
- Pertahankan state per destinasi (scroll, tab) saat berpindah rail (`saveState/restoreState`).

### 7.4 Konsistensi dan pengamanan rute
- Rute Operator dilindungi guard: tanpa sesi operator valid → kembali ke Welcome.
- Rute Visitor tidak bisa diakses dari Operator selain lewat "Mulai Visitor Mode".
- Tidak ada deep link eksternal ke layar kiosk.
- Pulihkan posisi yang benar setelah proses mati (sesi `RECOVERY_REQUIRED` → layar pemulihan khusus untuk operator).

### 7.5 Layar pendukung
Layar Welcome, Consent, Idle-warning dialog, Camera-disconnected overlay, Printer-problem overlay, Recovery, Operator PIN, dan Error global harus ada dan terdaftar di grafik navigasi.

------------------------------------------------------------------------

## 8. Pola layar kunci (detail tata letak)

### Welcome
- Latar `ink950`; bila ada Event Profile, tampilkan logo event dan satu foto/loop pendek yang ringan (jangan video berat).
- Judul `displayXL` di kiri-bawah atau tengah; satu `PrimaryButton` "Mulai".
- Area operator tersembunyi di sudut dengan umpan balik halus.

### FrameSelect
- Grid/baris horizontal `FrameCard` dengan rasio sebenarnya; banyak frame: gulir horizontal dengan indikator.
- Panel preview frame terpilih besar di sisi satunya (landscape); tombol "Pakai bingkai ini" menempel di bawah.

### CameraReady & Capture
- Preview kamera memenuhi sebagian besar layar dengan `shapeLarge`; overlay minimal.
- Panduan oval/garis bantu tipis (opsional) agar tidak mengganggu.
- Countdown: angka `countdown` di tengah dengan latar semi-transparan `ink950` @ 40% agar terbaca di atas preview.
- `ProgressDots` di bagian atas atau bawah; tombol "Batal" tersier di sudut.

### Review
- Foto ditata mengikuti jumlah slot; sentuh foto → opsi "Ulangi foto ini".
- Aksi utama "Lihat hasil akhir"; aksi sekunder "Ulangi semua" jika diizinkan.

### Result
- Hasil akhir (preview frame jadi) di sisi kiri; di kanan: status cetak (ikon + teks), QR (atau "Menunggu upload"), tombol "Selesai".
- QR besar dengan ruang tenang (quiet zone) cukup dan kontras maksimal (hitam di atas putih).
- Status cetak dan upload ditampilkan terpisah dan jujur.

### Operator Dashboard
- Baris `StatusChip` untuk kamera, printer, penyimpanan, jaringan, sync, lisensi.
- Kartu "Pemeriksaan kesiapan" dengan daftar dan aksi perbaikan; tombol "Mulai Visitor Mode" aktif hanya jika siap (atau dengan peringatan jelas).

------------------------------------------------------------------------

## 9. Implementasi Compose (pola wajib)

```kotlin
// core/designsystem/Theme.kt (ringkas)
@Immutable data class PhotoboothColors(
    val background: Color, val surface: Color, val surfaceRaised: Color,
    val border: Color, val textPrimary: Color, val textSecondary: Color,
    val accent: Color, val onAccent: Color, val accentPressed: Color,
    val success: Color, val warning: Color, val error: Color, val info: Color,
)
val LocalPhotoboothColors = staticCompositionLocalOf<PhotoboothColors> { error("no colors") }
val LocalMotion = staticCompositionLocalOf { Motion.Default }
val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun PhotoboothTheme(mode: ThemeMode, accent: AccentOverride? = null, content: @Composable () -> Unit) { /* ... */ }
```

Aturan kode UI:
- Akses warna/tipografi/bentuk lewat `PhotoboothTheme.colors/typography/shapes`, bukan konstanta langsung.
- `UiState` immutable; event sekali pakai via `Channel`; Composable stateless.
- Tombol aksi: debounce + status `enabled`/`loading` dari state.
- Setiap layar punya `@Preview` (landscape 1280x800, portrait, font 130%, tiap state).
- Tidak ada logika kamera/printer/jaringan di Composable.
- String hanya dari `stringResource`.

------------------------------------------------------------------------

## 10. Checklist review sebelum selesai

**Visual**
- [ ] Semua warna, ukuran, bentuk, font, durasi berasal dari token
- [ ] Hanya satu aksen; status memakai ikon + teks
- [ ] Tidak ada gradient/glassmorphism/emoji/ilustrasi generik
- [ ] Kontras lolos 4.5:1 (teks) dan 3:1 (komponen)
- [ ] Satu set ikon, maksimal tiga radius per layar

**UX**
- [ ] Satu aksi utama per layar; target sentuh ≥ 56dp (utama 72dp)
- [ ] Indikator langkah dan jalan keluar tersedia
- [ ] Tidak ada jalan buntu; error punya tindakan
- [ ] Debounce tombol; state Loading/Empty/Error/Offline lengkap
- [ ] Terbaca dari jarak kiosk; font 130% aman

**Animasi**
- [ ] Durasi/easing dari token; ada versi `reduceMotion`
- [ ] Tidak menurunkan fps preview kamera (diuji di tablet target)
- [ ] Tidak ada animasi dekoratif tanpa henti

**Copywriting**
- [ ] Semua teks di `strings.xml` (id + en), tanpa hardcode
- [ ] Nada konsisten; istilah konsisten
- [ ] Error mengikuti formula apa-terjadi + keadaan foto + tindakan
- [ ] Status QR/upload jujur ("Menunggu upload")

**Navigasi**
- [ ] Visitor linear tanpa back sistem pada Capture/Rendering
- [ ] Operator memakai rail dengan ≤ 6 destinasi, state tersimpan
- [ ] Guard rute dan akses operator (PIN + long-press) berfungsi
- [ ] Layar pendukung (Consent, Recovery, overlay masalah, idle) terdaftar

**Uji perangkat**
- [ ] Diuji di tablet target, kondisi cahaya terang, dan layar sentuh basah/sidik jari
- [ ] Diuji dengan preview kamera aktif dan saat jaringan hilang
