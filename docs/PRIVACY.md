# Model ancaman dan mitigasi
Aset sensitif meliputi identitas aplikasi, durasi, waktu penggunaan dan hasil ekspor. Batas kepercayaan ada di akses statistik OS, preview lokal dan saat pengguna memilih aplikasi penerima.
- Minimalkan akses. Jangan minta kontak, lokasi, aksesibilitas, daftar seluruh paket atau internet. Periksa merged manifest termasuk dependensi. Produksi tidak membaca dump ADB. Label/ikon aplikasi dipetakan dari aktivitas peluncur yang dideklarasikan di `<queries>` `MAIN`/`LAUNCHER` (fallback info aplikasi yang terlihat); tidak memakai `QUERY_ALL_PACKAGES`.
- Jangan menyimpan data nyata di saved state, log, crash report, screenshot pengujian atau fixture. Gunakan demo untuk dokumentasi. Saat background gunakan tampilan netral di recent apps pada layar privat bila didukung. Jangan janjikan pemblokiran semua tangkapan layar.
- Seleksi ekspor mulai kosong. Selalu potong dengan pilihan privat terkini. Hitung ulang dari whitelist. Bila pengguna mengubah pilihan, invalidasi bitmap dan jangan gunakan kembali URI terdahulu.
- Buat nama file acak di cache internal ekspor. Hanya berikan izin baca sementara untuk satu URI. Hapus file tidak dibagikan saat dibatalkan. Bersihkan file lama saat startup atau ekspor berikutnya setelah 24 jam agar penerima punya waktu membaca. Jangan janjikan penarikan kembali salinan yang sudah dibagikan.
- Uji pencabutan izin ketika preview terbuka. Tidak boleh ada ekspor baru dari snapshot lama. Data yang pernah diterima aplikasi lain berada di luar kendali KETAP.

Ikon ikut mengungkap identitas aplikasi. Layar pemilihan ekspor menyebutkannya sebelum pratinjau. Model poster hanya memuat baris hasil whitelist Rust dan bitmap ikon yang sesuai. Total poster dihitung untuk pilihan ekspor tersebut.

Ekspor teks ringkas dan GIF bergerak memakai whitelist ekspor yang sama dengan PNG. Teks hanya berisi periode, nama dan durasi aplikasi terpilih, total, komentar dan status CONTOH bila demo. GIF ditulis sementara ke `cache/exports/` dengan nama acak dan ikut dibersihkan setelah 24 jam seperti PNG.

Kode duel teman (`KETAP-DUEL-1`) memuat flag CONTOH, batas periode, total dan maksimal lima pasangan label–durasi dari aplikasi yang dipilih untuk ekspor. Kode hanya dibuat saat pengguna menekan bagikan dan keluar lewat share sheet eksplisit. Kode teman yang ditempel diproses di memori, divalidasi checksum, jumlah baris, total, periode dan flag CONTOH, lalu dibandingkan lewat Rust. Kode tidak disimpan, dikirim otomatis, atau dicatat di log. Aplikasi tidak memakai internet atau akun.
