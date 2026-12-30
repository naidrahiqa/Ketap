# Diagnosis
- Jika Gradle tidak menemukan SDK, ekspor ANDROID_HOME dan JAVA_HOME sesuai ENVIRONMENT.md di shell yang sama.
- Jika linker hilang, cocokkan NDK dan jalankan rustup target list --installed. Periksa isi APK dengan unzip -l untuk libketap.so dan libjnidispatch.so.
- Bila akses ditolak, buka Akses Penggunaan lewat KETAP. Jika riwayat kosong atau belum valid, coba demo secara eksplisit. Jangan menyalin dump ke proyek.
