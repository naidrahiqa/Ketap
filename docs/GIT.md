# Penyimpanan KETAP
Repo tujuan [naidrahiqa/Ketap](https://github.com/naidrahiqa/Ketap). Remote origin HTTPS https://github.com/naidrahiqa/Ketap.git atau SSH git@github.com:naidrahiqa/Ketap.git. Direktori lokal yang disarankan ~/Projects/Ketap.

## Jika belum punya checkout
Ekstrak paket di folder sementara. Jalankan dari direktori KETAP hasil ekstraksi. Perintah ini untuk checkout baru, berhenti bila tujuan sudah ada.

```bash
mkdir -p ~/Projects &&
git clone https://github.com/naidrahiqa/Ketap.git ~/Projects/Ketap &&
cp -an ./. ~/Projects/Ketap/ &&
cd ~/Projects/Ketap &&
git status --short
```

cp -an menyertakan .agents dan melewati file yang sudah ada. Jika ada README.md, AGENTS.md atau .gitignore bawaan, bandingkan dan gabungkan secara manual atau lewat Codex sebelum implementasi. Jangan menyalin folder .git dari repo lain.

## Jika sudah punya checkout
Buka langsung checkout yang ada. Periksa git remote -v, git status --short --branch dan git branch -a. Cocokkan URL fetch dan push dengan tujuan. Jangan ubah origin yang berbeda. Bandingkan isi paket dengan checkout dan gabungkan tanpa menghapus pekerjaan sebelumnya. Jangan git init di dalam checkout.

## Alur Codex
- Gunakan branch kerja codex/ketap-mvp jika belum ada kebijakan lain. Jika repo kosong tanpa commit gunakan main sebagai branch awal. Untuk repo berisi, ikuti branch default remote. Jangan pindah branch saat ada perubahan pengguna yang bisa ikut terbawa.
- Jalankan python3 scripts/check.py dan tes terkait. Periksa git diff dan git diff --cached. Stage path terkait saja. Pisahkan commit dokumentasi dari kode, misalnya docs: add KETAP product and engineering specs.
- Simpan perubahan lokal. Pengguna mengizinkan commit dan push tiap milestone terverifikasi ke codex/ketap-mvp. Jika repo kosong, push commit spesifikasi awal ke main dahulu. Verifikasi hash remote setelah push. Jangan merge atau rilis otomatis. Verifikasi tujuan, branch dan isi staged lebih dulu. Jangan force push atau menyertakan kredensial, file lokal, dump ADB, APK, atau kunci signing. Setelah push cocokkan hash remote dengan HEAD.
