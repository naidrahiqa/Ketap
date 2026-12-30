# KETAP. • HP lu punya bukti.
Repo tujuan [naidrahiqa/Ketap](https://github.com/naidrahiqa/Ketap). Ikuti [alur Git](docs/GIT.md) sebelum mulai. Gunakan checkout yang ada, simpan di root repo.
Paket spesifikasi 2.1 untuk MVP Android. Belum ada Gradle project atau APK. Mulai di folder yang memuat AGENTS.md. ZIP ini berdiri sendiri. Ekstrak ke folder baru jika versi lama sudah diedit.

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
