# Lingkungan B01
CachyOS x86_64, RAM 11 GiB, ruang awal 33 GiB. Git 2.98, gh 2.108, SDK 36, build tools 36/37 tersedia, NDK 28.2.13676358. Perangkat API 36 arm64-v8a. Rust/Cargo 1.98.1. Gunakan linker clang NDK langsung tanpa cargo-ndk.

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export ANDROID_HOME=$HOME/Android/Sdk
export CARGO_BUILD_JOBS=2
rustup target add aarch64-linux-android
```

Build di host menggunakan OpenJDK 21.0.13.1, Gradle 9.6.1, AGP 9.3.1, plugin Compose 2.4.10 dan JNA 5.17.0. Lihat BUILD.md untuk prosedur.
