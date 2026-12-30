# Serah terima
Gunakan checkout ~/Projects/Ketap pada codex/ketap-mvp. Paket awal di ~/Projects/Aplikasi/ketap terpisah. Periksa git status -sb, git log -5 --oneline dan PROGRESS.md. Jalankan perintah di BUILD.md dengan JDK 21 dan ANDROID_HOME di shell. Hindari perubahan global. Validasi perangkat hanya dengan izin pemilik. Jangan simpan identitas aplikasi atau serial.

Status perangkat dan CI ada di PROGRESS.md. Setelah perubahan, periksa `gh run list --branch codex/ketap-mvp --limit 2`. Lanjutkan pengujian manual alur Settings lintas OEM, mode pesawat, pengaturan animasi mati, data kosong/terkunci, profil pemuatan ikon, dan tes pengguna. Rilis publik belum disetujui.

Pembaruan visual disetujui untuk fast-forward ke main. Sesudah sinkronisasi, gunakan main sebagai basis terbaru. Tetap pisahkan data contoh dan perangkat ketika membuat bukti tampilan.
