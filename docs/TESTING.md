# Pemeriksaan
Jalankan [QA](../QA.md) dan [matriks](ACCEPTANCE.md). Uji perangkat menggunakan arm64 dan build debug. connectedDebugAndroidTest dapat melepas aplikasi uji, jadi instal ulang APK sesudahnya. Untuk pemeriksaan izin, berikan dan cabut Akses Penggunaan lewat Pengaturan, kembali ke preview dan pastikan data ditutup. Gunakan hanya demo saat merekam tampilan. Periksa izin APK dengan `aapt dump permissions app/build/outputs/apk/debug/app-debug.apk`.

Lint ProtectedPermissions dikecualikan hanya pada PACKAGE_USAGE_STATS. Akses khusus ini diberikan pengguna lewat Settings, lalu diperiksa via AppOps. Deklarasi manifest sendiri tidak memberikan akses. Jangan perluas pengecualian ke izin lain.
