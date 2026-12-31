# Pemeriksaan
Jalankan [QA](../QA.md) dan [matriks](ACCEPTANCE.md). Uji perangkat menggunakan arm64 dan build debug. connectedDebugAndroidTest dapat melepas aplikasi uji, jadi instal ulang APK sesudahnya. Untuk pemeriksaan izin, berikan dan cabut Akses Penggunaan lewat Pengaturan, kembali ke preview dan pastikan data ditutup. Untuk regresi pelaporan aplikasi hasil download tidak terbaca, pastikan daftar memuat label aplikasi pihak ketiga yang punya launcher, bukan hanya aplikasi sistem. Gunakan hanya demo saat merekam tampilan. Periksa izin APK dengan `aapt dump permissions app/build/outputs/apk/debug/app-debug.apk` dan pastikan `QUERY_ALL_PACKAGES` tidak ada.

Lint ProtectedPermissions dikecualikan hanya pada PACKAGE_USAGE_STATS. Akses khusus ini diberikan pengguna lewat Settings, lalu diperiksa via AppOps. Deklarasi manifest sendiri tidak memberikan akses. Jangan perluas pengecualian ke izin lain.

## Bukti visual dan latensi
LayoutTest merender scene juara sintetis dalam kotak Compose 360×800 dp (150%), 390×844 dp dan 500×960 dp (100%) pada perangkat fisik. Tunggu animasi hanya dalam tes. PNG ditulis ke cache debug dan perlu diperiksa secara visual. Gunakan runner manual agar berkas masih tersedia sebelum uninstall.

```sh
./gradlew assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w io.github.naidrahiqa.ketap.test/androidx.test.runner.AndroidJUnitRunner
adb exec-out run-as io.github.naidrahiqa.ketap cat cache/demo-360.png > /tmp/demo-360.png
```

PerformanceTest mengukur median lima kali untuk 500 bucket sintetis, termasuk transfer UniFFI, windows dan analyze, tanpa query OS, pemuatan ikon, rendering atau I/O. Hasil debug tidak mewakili semua perangkat.

Pada lebar 390 dp, LayoutTest juga merender duel, penutup Pedas dan pratinjau dua aplikasi. File tambahan di cache bernama demo-390-3.png, demo-390-4.png dan demo-390-5.png. ExportTest memeriksa bahwa ikon aplikasi yang disembunyikan tidak ikut ke model poster dan perubahan nada mempertahankan baris.

## Tes 0.2
Unit test JVM menambah `DuelTest` (round-trip, checksum, validasi kartu), `GifTest` (GIF89a didekode ImageIO, jumlah bingkai, piksel palet tepat, kuantisasi 256 warna deterministik, bingkai 540 × 960 yang melintasi batas ukuran kode LZW) dan `PosterTextTest` (whitelist, stamp CONTOH, cakupan). `cargo test` menambah uji `versus` untuk pemimpin dan overflow/nilai negatif. ExportTest menguji teks, kartu duel, GIF 540 × 960 dan URI `.gif`; SessionTest menguji alur Duel teman dan penolakan kode rusak lewat native.
Pada perangkat API 36 arm64, run pertama menjalankan 5 tes instrumentasi: empat lulus, nativeToPng menemukan bug transisi ukuran kode LZW GIF yang lalu diperbaiki. Setelah perbaikan dan perangkat tersambung kembali, suite penuh lulus 5/5 dalam 29,9 detik; PerformanceTest median 58,68 ms untuk 500 bucket.
