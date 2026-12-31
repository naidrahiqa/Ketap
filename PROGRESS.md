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

## 30 Des 2026 • B02–B06 integrasi
Core 3b14534 cocok dengan origin. app/src/main kini memuat sumber Android dan contoh, pemeriksaan AppOps, model sesi, UI Compose, renderer Canvas dan FileProvider. Native terhubung pada preBuild. APK memuat libketap.so dan libjnidispatch.so arm64. aapt dump permissions menunjukkan PACKAGE_USAGE_STATS dan izin internal receiver AndroidX saja.

- B02/B05 perangkat API 36 arm64. Dengan persetujuan pemilik, adb shell cmd appops mengubah GET_USAGE_STATS sementara. Dari status default, CTA menampilkan penjelasan. Setelah allow dan resume, layar Cek struk tampil dari provider nyata. Setelah ignore dan resume, kembali ke penjelasan izin. Mode dikembalikan dan diverifikasi default. Tidak mengambil screenshot nyata. Belum membandingkan total dengan sumber lain atau mencabut saat preview.
- B03/B04/B06 connectedDebugAndroidTest dua tes, nol kegagalan. Native menghitung fixture, penghapusan juara menghasilkan satu app tersisa, ukuran PNG 1080×1920, bitmap decode sama, URI berbeda. Kasus 1/2/5 app memeriksa jumlah scene. Lint awal gagal ProtectedPermissions, lihat TESTING.md. Screenshot demo awal menunjukkan teks hitam di atas Ink, diperbaiki dengan LocalContentColor dan diverifikasi ulang pada welcome.
- B04/B06 demo di layar 1080×2400 density 440. Tap Coba contoh, tinjau, lima scene, pilih dua aplikasi, pratinjau, Bagikan PNG, chooser terbuka, Back kembali ke preview tanpa klaim terkirim. Tidak memilih penerima. Satuan detik sempat terpisah di scene juara, diperbaiki dengan spasi nonbreaking. ./gradlew testDebugUnitTest assembleDebug lintDebug berhasil, 0 error dan 18 peringatan (termasuk versi, ABI, plurals dan ikon). Lanjutkan tes rekreasi dan build bersih B07.

## 30 Des 2026 • B07
ee96172 cocok dengan origin/codex/ketap-mvp. app/build/outputs/apk/debug/app-debug.apk arm64 debug 11657395 byte SHA-256 e615dd18bdd9ad22d694141a7da54369d0cb558b80e488a4152cbfa004c19f45. Gunakan docs/BUILD.md untuk reproduksi. CI validasi di .github/workflows/ci.yml lolos parse YAML lokal, eksekusi remote belum diketahui. README memuat screenshot demo perangkat. Tambahan roadmap, panduan kontribusi, keamanan, troubleshooting dan handoff. python3 scripts/check.py lulus.
APK uji dipasang dengan adb install -r -t. am instrument -w id.naidra.ketap.test/androidx.test.runner.AndroidJUnitRunner lulus 3 tes termasuk rekreasi Activity, hapus preview dan perubahan pilihan.
CI 08760c4 run 52790103030 gagal sdkmanager: command not found setelah Rust terpasang. Pakai path cmdline-tools/latest dari ANDROID_HOME sesuai SDK runner. YAML diparse ulang dan skrip diperiksa dengan bash -n.

### QA lanjutan
b7ec690 terverifikasi di origin. ./gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug berhasil dalam 2m37s dengan 0 error lint dan 18 peringatan. Uji sementara ADB dengan izin pemilik memakai CTA rekap nyata sampai pratinjau satu aplikasi. Sesudah pencabutan saat background dan resume, layar izin tampil serta tombol berbagi hilang. Mode AppOps kembali default. Tidak ada screenshot data nyata, pengiriman atau penerima yang dipilih.
CI b7ec690 sukses https://github.com/naidrahiqa/Ketap/actions/runs/52790260439. Checkout bersih ee96172 (kode aplikasi sama) via git worktree dan ./gradlew --offline assembleDebug sukses 39 task dalam 5m06s memakai cache dependensi lokal. SHA-256 799348e89013254aa71822d9ffd6c37fe7fd571960ace4ecd182cb5f0b5512ea berbeda dari APK incremental. Pemeriksaan zipfile menunjukkan hanya urutan classes4–6.dex berbeda, isi DEX identik setelah diurutkan. Belum bit-reproducible. Peringatan native JNA dikemas tanpa strip dan konversi redundan Kotlin buatan UniFFI.
LayoutTest dan PerformanceTest menambah bukti runtime. Lima tes instrumentasi lulus pada perangkat, median 102,42 ms untuk 500 bucket sintetis lewat windows + analyze (5 pengukuran). Inspeksi render scene juara 360×800 dp 150%, 390×844 dan 500×960 dp menunjukkan unit tetap bersama angka, pada 150% perlu scroll. Aplikasi debug tetap terpasang dan start ulang sukses. Lanjutkan matriks manual di docs/SESSION_HANDOFF.md. B07 belum menandakan rilis produksi.

## 30 Des 2026 • Revisi visual dan narasi
Pengguna menyetujui penggabungan ke main sesudah tes. Basis 3786dbc sudah sinkron. Perubahan meliputi Artwork.kt dan bukti.xml (maskot, piktogram contoh dan fallback), Sources.kt (ikon lokal), MainActivity.kt (cerita, pilihan nada), Poster.kt (ikon dan total ekspor), resources serta core/src/lib.rs (selisih dan narasi duel). Build debug arm64 app/build/outputs/apk/debug/app-debug.apk SHA-256 c704dd212b7f56538fec14d0053a48c6b1c012aebdb9f1ba1fef853fc308e902.
python3 scripts/check.py lulus 10 vektor. cargo fmt -- --check, cargo test (4 tes) dan cargo clippy --all-targets -- -D warnings lulus. Tes perangkat memakai data contoh. Alur UI eksternal kehilangan fokus setelah ranking sehingga pemeriksaan duel dan poster dipindahkan ke LayoutTest. Pengujian kali ini tidak merekam data pribadi atau memberi ulang akses penggunaan.
Lima tes instrumentasi lulus melalui am instrument, median 62,90 ms pada fixture 500 bucket. Tinjauan visual demo mencakup ikon, ranking, selisih pada duel, penutup Pedas, serta poster dua aplikasi yang dihitung ulang. LayoutTest menghasilkan cuplikan 390 dp untuk tiga layar terakhir. Koneksi klien Gradle sempat terputus saat lint, sehingga validasi diulang dengan satu worker. Tidak ada perubahan izin perangkat pada sesi visual.
./gradlew --offline --max-workers=1 testDebugUnitTest assembleDebug lintDebug lulus, 0 error dan 23 peringatan. Verifikasi pascamerge tercatat di bawah.

### Serah terima setelah merge
Fast-forward ke main selesai. git ls-remote mengonfirmasi HEAD dan kedua branch menunjuk ke e995b7771d7e83e5d49a76d654d066c201157fa2 sebelum pembaruan catatan ini. CI aplikasi lulus di [main](https://github.com/naidrahiqa/Ketap/actions/runs/52793546096) dan [codex/ketap-mvp](https://github.com/naidrahiqa/Ketap/actions/runs/52793535969). [Artefak debug arm64](https://github.com/naidrahiqa/Ketap/actions/runs/52793546096/artifacts/18259006335) tersedia selama masa retensi GitHub. CI memberi peringatan deprekasi Node 20. Sesi berikutnya mulai dari main dan lihat docs/SESSION_HANDOFF.md. Tunggu arahan produk berikutnya.

## 31 Des 2026 • Update 0.2
Update lintas arah: ekspor GIF bergerak 540 × 960 (`Gif.kt` encoder GIF89a murni Kotlin, `Animation.kt` bingkai scanline dari poster), bagikan teks ringkas lewat whitelist ekspor, Duel teman offline dengan kode `KETAP-DUEL-1` (CRC32 + validasi di `Duel.kt`), perbandingan total di Rust `versus` (`VersusLeader`/`Versus`), varian narasi `_alt` deterministik, bar ranking dekoratif, cache label/ikon (maks 160), semantik heading dan ikon dekoratif, versi `0.2.0`/`versionCode` 2. Dokumen PRD/FLOWS/PRIVACY/CONTRACT/ANALYTICS/DESIGN/ACCEPTANCE/TESTING/BUILD/RELEASE/ADR/COPY/QA/SESSION_HANDOFF diperbarui.
Perintah host: `python3 scripts/check.py` lulus (10 vektor, link README, R01–R10); dari `core`: `cargo fmt -- --check`, `cargo clippy --locked --all-targets -- -D warnings`, `cargo test --locked` lulus 5 tes; `JAVA_HOME=/usr/lib/jvm/java-21-openjdk ANDROID_HOME=$HOME/Android/Sdk ./gradlew --offline --max-workers=2 testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug` sukses 45s. Unit test JVM 10 lulus (AccessTest 1, DuelTest 4, GifTest 3, PosterTextTest 2). Lint 0 error, 24 peringatan (termasuk UseKtx baru di Animation.kt; sisanya peringatan versi/plurals/ABI/ikon lama). APK debug arm64 11563133 byte SHA-256 63486b98046a19ab7617f4f4b559f6815b9328f9d2d14bb81e672ab109bdc9d7.
Batasan: perangkat sempat terputus dan reboot sekali, lalu tersambung kembali; suite instrumentasi penuh lulus 5/5. Emulator binary tidak terpasang. Video MP4 tetap ditunda (D07), statistik tahunan penuh tetap ditahan sesuai ANALYTICS karena tidak ada bukti kontinuitas. Nama paket final, signing rilis, ABI lain dan profil ikon/daftar panjang belum dikerjakan.
Berikutnya: tinjau GIF dan Duel di layar, lalu putuskan nama paket/signing rilis.

### Uji perangkat dan perbaikan GIF
Perangkat Redmi 10 2022, API 36, arm64 (tanpa mencatat serial). APK dan test APK dipasang via `adb install -r`; `adb shell am instrument -w id.naidra.ketap.test/androidx.test.runner.AndroidJUnitRunner` menjalankan 5 tes dalam 30,9 detik. Run pertama: LayoutTest, PerformanceTest (median 67,63 ms untuk 500 bucket), SessionTest (termasuk duel Rust `versus`), dan ExportTest.flowSizes lulus; ExportTest.nativeToPng gagal `NullPointerException` di `BitmapFactory.decodeByteArray` untuk GIF.
Penyebab: encoder LZW di `Gif.kt` menaikkan ukuran kode saat `next == 2^size`, satu kode lebih awal dari decoder; stream valid untuk gambar kecil tetapi rusak saat ukuran kode naik. Diperbaiki menjadi `next > 2^size`. `GifTest` ditambah bingkai 540 × 960 empat warna yang melintasi batas kode dan memeriksa seluruh piksel lewat ImageIO.
Setelah perbaikan, APK dan test APK dibangun ulang, dipasang, dan `ExportTest#nativeToPng` lulus di perangkat (GIF 540 × 960, 4 bingkai); berkas probe didekode Pillow 4 bingkai. Perangkat sempat terputus lalu reboot sekali; percobaan instrumentasi saat itu terhenti `INSTRUMENTATION_ABORTED: System has crashed` di tengah LayoutTest. Setelah perangkat tersambung kembali dan boot selesai, rerun penuh `adb shell am instrument -w id.naidra.ketap.test/androidx.test.runner.AndroidJUnitRunner` lulus 5 tes dalam 29,9 detik; PerformanceTest median 58,68 ms untuk 500 bucket. Suite mencakup ExportTest (PNG, teks, kartu duel, GIF), LayoutTest, PerformanceTest dan SessionTest (termasuk duel Rust). Belum ada screenshot manual layar Duel/bar/GIF.

Update 0.2 masuk main sebagai 5a8528fb149753eafe72cd6f01e757fe8b7c2ebf. CI [run 52927259991](https://github.com/naidrahiqa/Ketap/actions/runs/52927259991) sukses (validate 3m49s, artefak debug arm64 terunggah) dengan anotasi deprekasi Node 20 yang sama. Hanya sumber, tes, konfigurasi versi dan dokumen yang di-push; APK, cache dan berkas lokal tidak dilacak Git. Perbaikan batas kode LZW GIF dan pembaruan bukti perangkat menyusul di commit berikutnya.
