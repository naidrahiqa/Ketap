# Build lokal Linux x86_64
Ikuti [lingkungan](ENVIRONMENT.md). Siapkan platform Android 36, build tools 36.0.0 dan 37.0.0 serta NDK lewat SDK Manager. Unduhan pertama membutuhkan jaringan.

```sh
./gradlew clean testDebugUnitTest assembleDebug lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n io.github.naidrahiqa.ketap/.MainActivity
```

Gradle 9.6.1, AGP 9.3.1 dengan Kotlin bawaan, plugin Compose 2.4.10, Material 3 1.4.0. Minimum SDK 26, target 36. APK hanya arm64-v8a. Instalasi manual juga bisa dengan membuka berkas APK di HP dan mengikuti konfirmasi Android.

Task `:app:nativeBuild` menjalankan scripts/native.sh sebelum preBuild. Cargo membangun pustaka host dan CLI UniFFI 0.29.4 untuk menghasilkan Kotlin di app/build/native/java, lalu membangun libketap.so dengan clang NDK untuk app/build/native/jni. JNA 5.17.0 dimuat dari AAR. Gunakan `./gradlew :app:nativeBuild --rerun-tasks` setelah mengganti toolchain.

Versi 0.2.2 (`versionCode` 4) diset di `app/build.gradle.kts` dengan namespace/applicationId final `io.github.naidrahiqa.ketap`; belum ada konfigurasi signing rilis. Ekspor GIF dan teks tidak menambah izin, dependency atau berkas native baru.
