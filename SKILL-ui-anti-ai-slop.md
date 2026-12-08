---
name: photobooth-ui-anti-ai-slop
description: Panduan UI Jetpack Compose untuk Photobooth Kiosk (Visitor Mode & Operator Mode) agar tampilan terasa dirancang manusia, bukan template generik hasil AI. Gunakan setiap membuat atau merevisi layar/komponen UI.
---

# UI Anti AI-Slop — Photobooth Kiosk (Compose)

## Tujuan
UI harus punya identitas visual jelas, fungsional untuk layar sentuh tablet, dan tidak terlihat seperti output generik.

## Ciri "AI slop" yang DILARANG
- Gradient ungu-biru/pink default di mana-mana.
- Kartu bertumpuk dengan sudut membulat + bayangan lembut identik di semua layar.
- Emoji sebagai ikon (gunakan icon set konsisten: Material Symbols atau set kustom).
- Teks generik: "Welcome to the future", "Seamless experience", "Unleash your creativity".
- Glassmorphism tanpa alasan, glow neon, blob dekoratif acak.
- Semua tombol berbentuk pil dengan gaya sama tanpa hierarki.
- Lorem ipsum, placeholder "John Doe", angka statistik palsu.
- Layout simetris-kaku 3 kartu sejajar sebagai solusi semua masalah.

## Langkah wajib sebelum membuat layar
1. Tentukan **arah visual** satu kalimat (contoh: "studio foto analog: krem hangat, tinta hitam, aksen merah strip film"). Semua layar mengikuti ini.
2. Definisikan token di `core/designsystem/`: `Color`, `Typography`, `Spacing`, `Shape`, `Motion`. Dilarang hardcode warna/ukuran di Composable.
3. Pilih **satu font display** berkarakter + **satu font body** terbaca. Jangan default sistem untuk judul besar.
4. Tentukan hierarki: satu aksi utama per layar, aksi sekunder lebih tenang.

## Prinsip Visitor Mode (kiosk)
- Satu keputusan per layar. Tombol utama sangat besar (min 72dp tinggi, target sentuh ≥ 56dp).
- Countdown dan progres foto = elemen terbesar di layar, kontras tinggi, terbaca dari 1–2 meter.
- Teks pendek, kalimat aksi: "Pilih bingkai", "Mulai", "Ulangi foto 2". Bahasa Indonesia natural, bukan terjemahan kaku.
- Tidak ada gestur tersembunyi untuk pengunjung; akses operator hanya lewat long-press area khusus + PIN.
- Idle timeout kembali ke Welcome dengan peringatan hitung mundur yang terlihat.
- Preview kamera adalah bintang layar; chrome UI minimal di atasnya.
- Status printer/upload tampil jujur: "Menunggu upload", bukan centang palsu. QR tidak ditampilkan aktif sebelum file benar-benar online.

## Prinsip Operator Mode
- Padat informasi tapi tertata: status kamera/printer/storage/sync terlihat sekilas dengan warna + ikon + teks (jangan hanya warna).
- Pesan error menyebut penyebab dan tindakan: "Kamera terputus. Cek kabel USB lalu tekan Hubungkan ulang."
- Tindakan destruktif (hapus frame, hapus sesi) butuh konfirmasi spesifik, bukan dialog generik.
- Canvas Editor: handle transform jelas, snap guide, satuan (mm/inch/px) selalu terlihat.

## Tipografi & Warna
- Skala tipografi terbatas (maks 6 level). Kiosk: body ≥ 18sp, judul ≥ 32sp.
- Palet: 1 netral dominan, 1 aksen, 1 warna status (sukses/peringatan/error). Kontras WCAG AA minimum.
- Dukungan layar terang acara outdoor: hindari teks abu terang di latar putih.

## Motion
- Animasi bermakna: transisi antar-tahap sesi, pulse countdown, flash capture. Durasi 150–350 ms.
- Hormati `reduceMotion`. Jangan animasi dekoratif terus-menerus yang menguras CPU saat preview kamera.

## State UI
- Setiap layar punya state eksplisit: Loading, Empty, Error, Content, Offline. Jangan hanya happy path.
- State dari ViewModel via `StateFlow<UiState>`; event satu kali via `Channel`/`SharedFlow`.
- Composable stateless + preview `@Preview` untuk tiap state utama dan ukuran tablet (landscape & portrait).

## Checklist review sebelum selesai
- [ ] Tidak ada warna/dimensi hardcode di luar design system
- [ ] Tidak ada teks/ikon generik atau emoji
- [ ] Satu aksi utama jelas per layar
- [ ] Teks terbaca dari jarak kiosk
- [ ] Semua state (loading/empty/error/offline) ada
- [ ] Tidak ada Composable mengakses kamera/printer langsung (lewat ViewModel)
- [ ] Diuji di tablet target, bukan hanya emulator
