# Serah terima
Gunakan checkout ~/Projects/Ketap pada main. Paket awal di ~/Projects/Aplikasi/ketap terpisah. Periksa git status -sb, git log -5 --oneline dan PROGRESS.md. Jalankan perintah di BUILD.md dengan JDK 21 dan ANDROID_HOME di shell. Hindari perubahan global. Validasi perangkat hanya dengan izin pemilik. Jangan simpan identitas aplikasi atau serial.

Status perangkat dan CI ada di PROGRESS.md. Setelah perubahan, periksa `gh run list --branch main --limit 2`. Lanjutkan pengujian manual alur Settings lintas OEM, mode pesawat, pengaturan animasi mati, data kosong/terkunci, profil pemuatan ikon, GIF/teks/Duel teman dan tes pengguna. Rilis publik belum disetujui.

Pembaruan visual e995b77 sudah masuk main. CI kedua branch lulus. Tetap pisahkan data contoh dan perangkat ketika membuat bukti tampilan.

Update 0.2.0 menambahkan ekspor GIF bergerak 540 × 960, bagikan teks ringkas, Duel teman offline (`KETAP-DUEL-1`, perbandingan di Rust), varian narasi `_alt`, bar ranking, cache label/ikon, semantik heading/dekoratif, `versionCode` 2 dan `versionName` 0.2.0. Host lulus: `scripts/check.py`, cargo fmt/clippy/test (5 tes), unit test JVM (9 tes), assembleDebug/AndroidTest dan lint (0 error, 24 peringatan). Belum ada perangkat atau emulator terhubung: seluruh tes instrumentasi termasuk ExportTest/SessionTest 0.2 belum dijalankan ulang. Klaim tahunan tetap ditahan sesuai kontrak; video MP4 tetap ditunda. Langkah berikut: jalankan `connectedDebugAndroidTest` di perangkat arm64, tinjau GIF dan Duel secara manual, lalu putuskan nama paket/signing rilis.
