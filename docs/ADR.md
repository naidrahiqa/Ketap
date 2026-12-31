# Catatan keputusan
| ID | Keputusan | Konsekuensi dan pemicu evaluasi ulang |
|---|---|---|
| D01 | Kotlin Compose + Rust UniFFI | Build native lebih rumit. Pertahankan logika angka di core dan izin di Android. Evaluasi saat smoke test ABI gagal. |
| D02 | Pemrosesan lokal saat diminta | Tidak perlu akun. Riwayat terbatas pada sumber yang tersedia. Tambah impor hanya dengan kebutuhan nyata dan persetujuan baru. |
| D03 | Peringkat berdasarkan foreground | Angka peluncuran dari ADB tidak dipakai. Pertimbangkan sesi estimasi hanya setelah uji event dan label terpisah. |
| D04 | PNG lebih dahulu | Poster mudah diuji secara deterministik. Video ditunda sampai ekspor gambar stabil pada perangkat target. |
| D05 | Tidak ada penyimpanan histori | Setelah proses mati pengguna mengulang seleksi. Perubahan memerlukan keputusan retensi dan penghapusan. |
| D06 · 30 Des 2026 · tim implementasi | Linker clang NDK langsung untuk arm64 Linux x86_64 | Menghindari instalasi cargo-ndk yang belum tersedia. Tambah ABI sesudah ada target uji untuk smoke test nativeToPng. |
| D07 · 31 Des 2026 · rilis 0.2 | Ekspor teks ringkas, GIF bergerak 540 × 960, dan duel teman offline lewat kode bertanda tangan CRC32 | Video MP4 tetap ditunda sampai diuji di perangkat target; GIF dipilih karena encoder murni Kotlin bisa diuji JVM. Kode duel hanya memuat whitelist ekspor, divalidasi di Kotlin, dan dihitung Rust `versus`. Evaluasi bila butuh video atau perbandingan lintas periode. |
| D08 · 31 Des 2026 · rilis 0.2 | Versi `0.2.0` / `versionCode` 2, tetap satu Activity Compose dan namespace sementara `id.naidra.ketap` | Nama paket final, signing rilis dan audit kebijakan tetap menunggu keputusan terpisah. Tidak menambah ABI tanpa target uji. |
| D09 · 31 Des 2026 · finalisasi paket | Paket final `io.github.naidrahiqa.ketap` | Reverse-DNS dari namespace GitHub `naidrahiqa`, tidak membutuhkan domain sendiri. Menggantikan namespace sementara `id.naidra.ketap`; semua source/test pindah package dan authority FileProvider ikut `${applicationId}.exports`. Install debug package lama dianggap aplikasi terpisah, jadi perangkat uji perlu install ulang. Signing rilis dan uji perangkat package final tetap diperlukan sebelum distribusi. |

Untuk keputusan baru catat tanggal, alternatif, alasan, konsekuensi, pemilik dan tes yang berubah. Jangan mengubah keputusan lama tanpa jejak.
