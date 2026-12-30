# Status awal
Paket spesifikasi siap. B01–B07 belum dimulai. Belum ada bukti build, APK, uji SDK publik atau verifikasi perangkat. Mulai B01.

## Format catatan per sesi
- Tanggal, tiket dan status
- File berubah dan alasan
- Perintah serta hasil aktual
- Bukti host, emulator dan perangkat fisik secara terpisah
- Batasan dan keputusan yang belum selesai
- Tiket berikutnya beserta langkah reproduksi pertama

## 30 Des 2026 • B01
Checkout baru dari origin kosong. Spesifikasi 35a7491 cocok dengan HEAD remote main. Tidak ada .agents/skills di paket atau checkout. Audit di docs/ENVIRONMENT.md. Wrapper, modul app, core dan tes AccessTest ditambahkan. python3 scripts/check.py lulus 10 vektor. ./gradlew assembleDebug sukses 5m39s. Berikutnya integrasi provider dan UniFFI.
testDebugUnitTest berhasil. adb install dan am start -W berhasil (cold 5282 ms, API 36 arm64). Manifest hanya Usage Stats dan izin receiver internal AndroidX.

B01 d5ad89d terverifikasi di origin/codex/ketap-mvp.

## B03 • inti host 30 Des 2026
core/src dan scripts/native.sh menambah validasi, ranking stabil, pemilihan rentang terpanjang, persentase, duel, narasi dan generator Kotlin. cargo fmt -- --check, cargo test (3 tes, termasuk 10 vektor) dan cargo clippy --all-targets -- -D warnings lulus dari core. Build clang NDK arm64 menghasilkan libketap.so. Berikutnya smoke test di perangkat dan integrasi B02–B06. AGP menolak Provider pada srcDir sehingga dipakai direktori konkret.
