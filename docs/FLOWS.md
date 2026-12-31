# Alur dan state layar
| State | Yang terlihat | Aksi utama | Kembali atau gagal |
|---|---|---|---|
| S0 Welcome | Wordmark, struk contoh, janji offline | Buka rekap gue → S1 atau S2 bila izin valid | Coba contoh → S3 demo |
| S1 Izin | Data yang dibaca, cara mencabut | Buka pengaturan → periksa ulang saat resume | Tetap S1 jika ditolak, tawarkan demo |
| S2 Baca | Status singkat, tombol batal | Sukses → S3 | Batal ke S0, error ke E |
| S3 Tinjau | Rentang, alasan, daftar lokal dan toggle | Lihat cerita → S4 | Semua disembunyikan menonaktifkan tombol |
| S4 Cerita | Progress segmen, satu temuan per scene | Berikutnya atau Buat poster → S5 | Mundur satu scene, dari scene awal ke S3 |
| S5 Pilih isi | Nama app untuk ekspor awalnya kosong | Pilih satu atau lebih → S6 | Hanya app yang lolos S3 |
| S6 Preview | Gambar final dan tanggal, watermark demo | Bagikan PNG, GIF atau teks → pemilih sistem; Duel teman → S6b | Edit ke S5, batal tetap S6 |
| S6b Duel | Struk sendiri, kode duel dan kolom tempel kode teman | Bagikan kode; Bandingkan → hasil atau pesan alasan | Kembali ke S6, kode teman tetap di memori sampai dibersihkan |
| E Masalah | Penjelasan spesifik dan satu aksi pemulihan | Ulangi atau buka izin | S0 selalu tersedia |

## Perilaku lintas layar
Rotasi mempertahankan posisi dan seleksi dalam ViewModel. Setelah proses mati, mulai ulang tanpa data pengguna tersimpan. Saat kembali dari Settings jangan membuka Settings lagi otomatis. Revalidasi akses real sebelum ekspor dan saat kembali ke foreground. Saat izin dicabut, batalkan query, hapus hasil memori dan preview, kembali ke S1. Abaikan hasil async dengan generation ID lama. Batalkan ekspor jika seleksi berubah selama render. Jika chooser ditutup, jangan tampilkan klaim “terkirim”. Mengubah pilihan ekspor menghapus bitmap, poster, kartu duel dan hasil duel lama. Duel hanya membandingkan kode dengan periode dan status demo yang sama; kode rusak atau campur demo ditolak dengan pesan terpisah.

## Urutan cerita
Satu app → periode, juara, penutup. Dua app → tambah duel setelah juara. Tiga atau lebih → sisipkan ranking sebelum duel. Seri menampilkan durasi sama tanpa pemenang tunggal. Story tetap privat. Saat S5 dipilih ulang, buat ringkasan baru khusus poster. Tombol aksesibilitas menyediakan alternatif gesture.

## Kontrol MVP
Ketuk nada aktif untuk berganti Santai/Pedas. Pilihan periode hanya muncul jika ada lebih dari satu rentang valid. S5 membatasi lima aplikasi agar tiap pilihan terlihat pada PNG. Ubah pilihan atau periode untuk membatalkan hasil lama. Diagnostik di akhir tinjauan debug menampilkan jumlah bucket dan batas per interval, ketersediaan event 24 jam terakhir, serta durasi teratas periode aktif.
