# Photobooth Agent Kit

Paket instruksi untuk Claude Code pada project Photobooth Android Native Kotlin.

## Isi
- `AGENTS.md`: aturan umum project dan coding agent.
- `CLAUDE.md`: instruksi tambahan Claude Code.
- `.claude/skills/`: skill khusus berdasarkan jenis pekerjaan.

## Instalasi
1. Ekstrak ZIP.
2. Salin seluruh isi folder (termasuk folder tersembunyi `.claude`) ke root project Android, yaitu folder yang berisi `settings.gradle.kts` atau `settings.gradle`.
3. Buka terminal pada root project, lalu jalankan `claude`.
4. Minta Claude membaca struktur project terlebih dahulu.

Contoh prompt awal:
```text
Baca AGENTS.md dan skill yang relevan. Periksa struktur project ini.
Jangan ubah file dulu. Laporkan modul, arsitektur, teknologi, dan hal yang masih perlu dikonfirmasi.
```

## Memanggil skill
Di Claude Code gunakan slash command:
```text
/architecture-planner Rancang alur dan struktur fitur sesi photobooth
/android-feature Buat halaman pengaturan sesi mengikuti pola project
/camera-integration Buat kontrak CameraController dan fake implementation
/image-processing Rancang pipeline compositing foto dengan frame PNG
/printer-integration Buat kontrak printer dan fake printer
/testing-debugging Analisis error Gradle berikut: [tempel log]
/code-review Review perubahan yang belum di-commit
```
Skill juga dapat dipilih otomatis berdasarkan deskripsi tugas; menyebut slash command secara eksplisit membuat instruksi lebih terarah.

## Workflow yang disarankan
1. Orientasi: minta AI membaca instruksi dan struktur.
2. Rencana: minta daftar file yang akan diubah dan urutan implementasi.
3. Implementasi: kerjakan satu fitur/lapisan per tugas.
4. Verifikasi: jalankan test/build dan periksa output sebenarnya.
5. Review: jalankan `/code-review`.

## Catatan hardware
Model DSLR dan printer belum ditentukan. Jangan minta AI mengarang SDK atau kompatibilitas. Sebelum integrasi nyata, berikan merek, model persis, dan jenis koneksi.

## Menambah skill
Buat `.claude/skills/nama-skill/SKILL.md`. Nama folder menjadi slash command `/nama-skill`.
