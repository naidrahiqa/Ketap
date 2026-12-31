# Arsitektur implementasi
Satu Activity, Compose, state satu arah. AppContainer merakit provider dan bridge secara eksplisit. Hindari framework DI bila belum dibutuhkan. Tidak ada database atau HTTP client.

1. UsageAccess memeriksa izin dan status unlock. AndroidUsageSource mengambil snapshot di Dispatchers.IO dengan satu now tetap per refresh. DemoSource hanya membaca fixture terpisah.
2. Mapper membuat ID lokal stabil dalam snapshot, memetakan label dan ikon hanya di Android. Label dan ikon diprioritaskan dari `queryIntentActivities` (`MAIN`/`LAUNCHER`, sesuai `<queries>` manifest) lalu fallback `getApplicationInfo`; ini menghindari kegagalan package visibility pada aplikasi hasil download tanpa meminta `QUERY_ALL_PACKAGES`. Kirim ID dan angka ke Rust. App label yang tidak tersedia memakai alias “Aplikasi 1” dengan ikon generik. Sembunyikan identitas yang meragukan secara default.
3. RecapEngine memanggil UniFFI di Dispatchers.Default. Satu panggilan per seleksi. Rust mengembalikan model immutable atau kode error. Jangan kirim bitmap atau Context melintasi FFI.
4. RecapViewModel memegang StateFlow dan revision. Saat input berubah batalkan job lama, naikkan revision dan buang hasil yang stale. Compose mengumpulkan dengan lifecycle. Penyaring poster memakai whitelist terpisah.
5. PosterRenderer menerima model tersanitasi, merender di luar main thread dan membatasi satu ekspor aktif. FileProvider hanya memaparkan cache/exports/. URI tidak pernah disimpan di log.

## Build dari checkout bersih
Catat versi JDK, Gradle wrapper, Android plugin, Kotlin, Compose, SDK, NDK, Rust, cargo-ndk dan UniFFI yang terbukti cocok. Pin di repo setelah audit. Commit lockfile aplikasi dan wrapper. Buat task Gradle untuk generate binding dan compile native per ABI, deklarasikan inputs/outputs dan dependensi preBuild. Hindari path SDK absolut. Gunakan direktori build untuk binding dan jniLibs. Verifikasi lib di APK dan panggil smoke test untuk tiap ABI yang didistribusikan. Jika native gagal dimuat, tampilkan error yang bisa dipulihkan. Jangan diam-diam beralih ke data demo.
