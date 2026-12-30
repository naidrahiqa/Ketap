# Instruksi siap tempel
Repo tujuan [naidrahiqa/Ketap](https://github.com/naidrahiqa/Ketap). Ikuti [alur Git](docs/GIT.md) sebelum mulai. Gunakan checkout yang ada, simpan di root repo.
## Sesi pertama
Buka AGENTS.md, PRD.md, PROMPT.md, PROGRESS.md dan docs/BACKLOG.md. Baca kontrak dan skill lokal sesuai tahap. Implementasikan KETAP langsung di repo ini dari B01 sampai B07. Mulai dengan audit toolchain CachyOS dan spike UsageStats pada Redmi 10 2022 Android 16 GSI bila tersedia. Jangan berhenti di scaffolding. Jika perangkat tidak tersedia, lanjutkan dengan fixture terpisah dan catat verifikasi yang tertunda. Build APK debug, jalankan tes yang tersedia, perbarui PROGRESS.md dan beri path hasil. Gunakan Compose langsung tanpa pen.dev.

## Melanjutkan setelah konteks habis
Baca AGENTS.md dan PROGRESS.md. Cocokkan catatan dengan git status, diff dan file yang ada. Pilih tiket pertama yang belum lolos. Reproduksi kegagalan terakhir sebelum mengubah kode. Lanjut hingga semua tiket yang memungkinkan selesai. Jangan overwrite pekerjaan pengguna.

## Review UI
Jalankan demo di emulator jika tersedia. Periksa welcome, detail periode, juara, duel dan poster pada lebar 360 dp dan font 150%. Cocokkan dengan docs/DESIGN.md. Benahi teks terpotong, tombol di bawah navigation bar, animasi berlebihan dan hierarki angka. Tampilkan bukti dari demo saja. Jika tidak bisa render, tandai visual belum diverifikasi.

## Audit sebelum berbagi
Ikuti docs/PRIVACY.md dan docs/RELEASE.md. Coba sembunyikan juara setelah preview, cabut izin, lalu ulangi ekspor. Cari nama atau ikon lama di semua jalur. Perbaiki kegagalan dan tambahkan regression test. Jangan publish, upload atau mengirim apa pun.
