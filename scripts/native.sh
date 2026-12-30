#!/usr/bin/env bash
set -euo pipefail
cd core
export CARGO_BUILD_JOBS=${CARGO_BUILD_JOBS:-2}
export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$ANDROID_HOME/ndk/28.2.13676358/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android26-clang"
cargo build --locked --features cli
target/debug/bindings generate --library target/debug/libketap.so --language kotlin --no-format --out-dir "$1/java"
cargo build --locked --lib --target aarch64-linux-android
mkdir -p "$1/jni/arm64-v8a"
cp target/aarch64-linux-android/debug/libketap.so "$1/jni/arm64-v8a/"
