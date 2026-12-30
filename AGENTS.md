# KETAP — HP lu punya bukti.
Repo tujuan [naidrahiqa/Ketap](https://github.com/naidrahiqa/Ketap). Ikuti [alur Git](docs/GIT.md) sebelum mulai. Gunakan checkout yang ada, simpan di root repo.
Setiap milestone terverifikasi harus di-commit dan di-push sesuai docs/GIT.md. Catat kegagalan sinkronisasi di PROGRESS.md dan lanjutkan pekerjaan lokal.
Buat aplikasi Android offline berbahasa Indonesia. Pengguna baru bisa langsung memperoleh cerita dari riwayat yang tersedia. Tidak perlu login, server, telemetry, AI eksternal, layanan background, root atau ADB dalam produk. ADB hanya untuk QA. Jangan simpan dump, serial, package pribadi, token, signing key atau local.properties ke Git.
 
## Cara kerja
Baca PROMPT.md dan skill yang relevan di .agents/skills/*/SKILL.md sebelum mengubah modul. Periksa git status dan toolchain. Pertahankan pekerjaan pengguna. Kerjakan perubahan langsung, iterasi sampai build dan tes lolos bila memungkinkan. Jangan mengubah sistem global atau mem-flash perangkat. Catat hasil tiap tahap di PROGRESS.md, termasuk perintah, bukti, keterbatasan dan langkah berikut. Lanjutkan pekerjaan independen bila perangkat belum tersedia.
 
## Batas modul
- app/ Kotlin + Compose untuk permission, provider Android, UI, lokalisasi dan ekspor.
- core/ Rust untuk validasi periode, ranking, perhitungan dan pemilihan narasi deterministik. Tanpa dependency Android di logika inti.
- Gunakan satu bridge UniFFI, dokumentasikan regenerasi binding dan packaging native. Jangan duplikasi kalkulasi di Kotlin. Pertukarkan angka ms 64-bit dan ID lokal. Jangan mengirim seluruh event ke UI.
- Pisahkan provider demo dari provider nyata. Demo hanya atas pilihan eksplisit dengan watermark CONTOH di layar dan hasil ekspor. Jangan isi data kosong dengan nilai fiktif.
- Semua string UI di resources. Uji offline, rotasi, tema gelap, ukuran teks besar dan izin dicabut. Sanitasi log termasuk saat debug.

## Kontrak kerja v2
Baca PRD.md dan docs/BACKLOG.md sebelum implementasi. Ikuti docs/CONTRACT.md dan docs/ANALYTICS.md untuk angka, docs/FLOWS.md dan docs/DESIGN.md untuk UI, docs/PRIVACY.md untuk ekspor. Jika brief lama ambigu, gunakan aturan cakupan paling konservatif. Setiap perubahan perilaku perlu tes dan pembaruan dokumen terkait. Pertahankan README paket saat menambah instruksi build. Jangan menandai tugas selesai berdasarkan mock. Baca skill lokal sebagai Markdown jika discovery otomatis tidak aktif.
