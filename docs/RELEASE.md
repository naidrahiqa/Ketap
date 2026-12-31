# Checklist kandidat debug
1. Bangun dari checkout bersih tanpa menghapus perubahan lokal. Gunakan QA.md dan versi yang dicatat. Versi kandidat saat ini 0.2.1 (`versionCode` 3). Pastikan build tidak mengandalkan native library yang disalin manual.
2. Cocokkan ABI di APK dengan perangkat. Periksa manifest, provider, izin, cache dan tidak adanya telemetry. Uji jalur demo di mode pesawat.
3. Jalankan matriks penerimaan. Kebocoran, salah periode, data demo tanpa label, crash jalur utama atau hitung ganda memblokir distribusi.
4. Catat commit, nama varian, path APK, ukuran, checksum SHA-256, perangkat uji, hasil dan gap di PROGRESS.md. Pisahkan hasil host, emulator dan Redmi. Periksa juga ekspor teks, GIF 540 × 960 dan alur Duel teman di perangkat sebelum menandai lulus.
5. Jangan sertakan signing key atau upload ke store. Rilis publik membutuhkan review nama, kebijakan data, izin dan signing terpisah. Bila regresi, kembali ke artefak debug terakhir yang lolos dan buat tes sebelum perbaikan.
