# Catatan keputusan
| ID | Keputusan | Konsekuensi dan pemicu evaluasi ulang |
|---|---|---|
| D01 | Kotlin Compose + Rust UniFFI | Build native lebih rumit. Pertahankan logika angka di core dan izin di Android. Evaluasi saat smoke test ABI gagal. |
| D02 | Pemrosesan lokal saat diminta | Tidak perlu akun. Riwayat terbatas pada sumber yang tersedia. Tambah impor hanya dengan kebutuhan nyata dan persetujuan baru. |
| D03 | Peringkat berdasarkan foreground | Angka peluncuran dari ADB tidak dipakai. Pertimbangkan sesi estimasi hanya setelah uji event dan label terpisah. |
| D04 | PNG lebih dahulu | Poster mudah diuji secara deterministik. Video ditunda sampai ekspor gambar stabil pada perangkat target. |
| D05 | Tidak ada penyimpanan histori | Setelah proses mati pengguna mengulang seleksi. Perubahan memerlukan keputusan retensi dan penghapusan. |
| D06 · 30 Des 2026 · tim implementasi | Linker clang NDK langsung untuk arm64 Linux x86_64 | Menghindari instalasi cargo-ndk yang belum tersedia. Tambah ABI sesudah ada target uji untuk smoke test nativeToPng. |

Untuk keputusan baru catat tanggal, alternatif, alasan, konsekuensi, pemilik dan tes yang berubah. Jangan mengubah keputusan lama tanpa jejak.
