# KETAP. • HP lu punya bukti.
Repo tujuan [naidrahiqa/Ketap](https://github.com/naidrahiqa/Ketap). Ikuti [alur Git](docs/GIT.md) sebelum mulai. Gunakan checkout yang ada, simpan di root repo.
Paket spesifikasi 2.1 untuk MVP Android. Status awal sebelum implementasi tercatat di PROGRESS.md. Mulai di folder yang memuat AGENTS.md. ZIP ini berdiri sendiri. Ekstrak ke folder baru jika versi lama sudah diedit.

## Mulai di CachyOS
1. Jalankan `python3 scripts/check.py` dari root. Ini memeriksa paket spesifikasi dan contoh, bukan aplikasi.
2. Jalankan `codex` dari checkout GitHub setelah menggabungkan paket.
3. Tempel instruksi pertama dari START.md. Untuk sesi berikutnya gunakan instruksi lanjut.
4. Buka PROGRESS.md untuk melihat bukti build. Hanya tandai tahap selesai bila kriteria di docs/BACKLOG.md lolos.

## Peta dokumen
- [PRD.md](PRD.md) menentukan tujuan, prioritas, metrik dan syarat penerimaan.
- [Alur](docs/FLOWS.md), [desain](docs/DESIGN.md) dan [naskah](docs/COPY.md) mengatur pengalaman dari instalasi sampai poster.
- [Arsitektur](docs/ARCHITECTURE.md), [kontrak](docs/CONTRACT.md), [perhitungan](docs/ANALYTICS.md) dan [keputusan](docs/ADR.md) memandu implementasi.
- [Privasi](docs/PRIVACY.md), [QA](QA.md), [penerimaan](docs/ACCEPTANCE.md) dan [rilis](docs/RELEASE.md) menentukan bukti sebelum distribusi.
- [Backlog](docs/BACKLOG.md), [status](PROGRESS.md), [prompt](PROMPT.md) dan empat SKILL.md lokal mengatur sesi coding.

Nama dan namespace masih sementara. Periksa ketersediaan sebelum publikasi. Jangan komit data perangkat. File fixture sintetis aman dipakai saat emulator kosong.

## Aplikasi Android
Buka **Coba contoh** untuk menjelajah tanpa izin. **Buka rekap gue** menggunakan Akses Penggunaan Android. Tinjau rentang, sembunyikan aplikasi, pilih nada, lalu baca cerita. Pilih hingga lima aplikasi lagi sebelum melihat poster 1080 × 1920. Hanya tombol bagikan yang membuka pemilih Android.

Compose dan ViewModel mengelola sesi. UsageStatsManager membaca empat granularitas. Rust melalui UniFFI memilih satu rentang observasi, mengurutkan durasi foreground dan menghitung duel teman. Rentang bisa berlubang dan beberapa aplikasi bisa aktif bersamaan. Tidak ada klaim waktu layar unik, frekuensi peluncuran atau tahun lengkap. Pemrosesan lokal tanpa akun atau internet. Lihat [privasi](docs/PRIVACY.md).

Dari pratinjau, pilihan yang sama bisa dibagikan sebagai PNG 1080 × 1920, GIF bergerak 540 × 960 atau teks ringkas. **Duel teman** membuat kode offline berisi periode dan aplikasi yang dipilih; kode teman ditempel manual dan dibandingkan hanya untuk periode yang sama. Versi aplikasi 0.2.2 (`versionCode` 4) tercatat di layar tentang.

Ikuti [lingkungan](docs/ENVIRONMENT.md), [build dan instalasi](docs/BUILD.md), [tes](docs/TESTING.md) dan [roadmap](ROADMAP.md).

```sh
python3 scripts/check.py
cargo test --manifest-path core/Cargo.toml
./gradlew testDebugUnitTest lintDebug assembleDebug
```

## Tampilan demo di perangkat API 36
Beranda, pilihan, periode dan ranking berasal dari layar 1080 × 2400. Duel, penutup dan poster dirender oleh LayoutTest di perangkat yang sama pada 390 × 844 dp. Semua gambar memakai data contoh.

<img src="docs/screens/home.png" alt="Beranda" width="230"> <img src="docs/screens/review.png" alt="Pilihan aplikasi" width="230"> <img src="docs/screens/period.png" alt="Periode" width="230">

<img src="docs/screens/rank.png" alt="Peringkat" width="230"> <img src="docs/screens/duel.png" alt="Duel" width="230"> <img src="docs/screens/closing.png" alt="Penutup" width="230">

<img src="docs/screens/preview.png" alt="Pratinjau" width="230">
