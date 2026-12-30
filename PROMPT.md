# Prompt implementasi utama
Repo tujuan [naidrahiqa/Ketap](https://github.com/naidrahiqa/Ketap). Ikuti [alur Git](docs/GIT.md) sebelum mulai. Gunakan checkout yang ada, simpan di root repo.
Jadilah engineer Android dan Rust sekaligus product designer KETAP. Bangun aplikasi sampai APK debug yang bisa dicoba di Redmi 10 2022 Android 16 GSI, workstation CachyOS. Baca AGENTS.md, semua skill lokal, dan QA.md. Mulai sekarang, jangan berhenti di rencana. Buat UI langsung di Compose. Tidak ada dependensi pen.dev, Figma atau aset jarak jauh.

## 1 — Buktikan datanya
Periksa Java, SDK, NDK, ABI perangkat bila tersambung, Rust dan Gradle. Pilih versi stabil kompatibel, pin dan sertakan Gradle wrapper. Gunakan namespace sementara id.naidra.ketap. Buat layar diagnostik debug dengan izin, waktu permintaan dan interval aktual, jumlah record per interval, ketersediaan event, dan top durasi. Bedakan akses ditolak, data kosong, perangkat terkunci, dan error. Refresh saat kembali dari Settings. Bandingkan dengan data ADB hanya jika tersedia. Buat build awal dan unit test sebelum lanjut.

## 2 — Buat alur utuh
Implementasikan core dan bridge menurut skill ketap-core. Sediakan satu alur dari buka aplikasi sampai poster. Welcome → penjelasan izin → baca data lokal → cek periode dan sembunyikan aplikasi → cerita → pratinjau poster → share sheet. Beri opsi Coba contoh tanpa izin. Tunjukkan periode terbaik yang bisa didukung data. Bila cuma ada 31 jam, buat cerita pendek bertanggal. Sediakan pilihan periode hanya bila hasilnya dapat dipertanggungjawabkan. Jangan klaim 2026 penuh pada 30 Desember. Jangan paksa user menunggu animasi loading.

## 3 — Cerita yang layak dibagikan
Gunakan ketap-design. Buat 3–5 scene dinamis. Periode, juara durasi, top 5, duel dua aplikasi dan penutup. Lewati scene yang datanya kurang. Tawarkan gaya Santai dan Pedas. Contoh jika durasi pemenang di atas dua jam, “Katanya cuma mau cek DM.” pakai hanya untuk aplikasi percakapan yang dikenali. Default aman “Niatnya sebentar. Ternyata betah.” Jangan tebak isi chat atau diagnosis perilaku. Ekspor poster PNG tanpa komponen debug. Tunda video, akun, komparasi teman dan statistik peluncuran tahunan.

## 4 — Kirim hasil
Jalankan QA.md, perbaiki error yang ditemukan. Tambahkan README berisi setup CachyOS, perintah build bersih, instalasi manual dan batas data. Laporkan lokasi APK jika berhasil, tes yang benar-benar dijalankan, dan bagian yang belum diverifikasi. Jangan menyatakan sukses berdasarkan fixture saja.
