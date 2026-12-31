# Matriks uji penerimaan
| ID | Skenario | Hasil wajib |
|---|---|---|
| R01 | Instal baru tanpa internet, tap Coba contoh, ekspor | Tidak meminta izin, seluruh scene dan PNG bertanda CONTOH |
| R02 | Tolak lalu izinkan di Settings | Tidak looping, satu refresh, data asli hanya setelah izin |
| R03 | Query yearly mencakup 31 jam atau melampaui tahun | Label tanggal aktual dan alasan, tanpa klaim setahun |
| R04 | Masukkan fixture multi-interval dan seri | Durasi satu kali, seri tidak mengklaim pemenang tunggal |
| R05 | Sembunyikan juara sesudah preview | Tidak tersisa ikon, nama, angka, pembanding atau narasi juara lama |
| R06 | Satu app, rotasi, font 150%, animasi mati | Tiga scene terjangkau, posisi terjaga, bisa mundur |
| R07 | Ekspor dua kali dengan pilihan berbeda, batalkan chooser | PNG 1080×1920 cocok preview, URI berbeda, tidak ada klaim terkirim |
| R08 | Simulasikan locked, denied, empty dan lib hilang | Empat penjelasan berbeda, pemulihan tanpa crash |
| R09 | Ubah nada dari Santai ke Pedas | Hanya teks berubah, angka identik |
| R10 | Ganti periode ketika query awal lambat | Hasil lama diabaikan, periode terpilih tetap aktif |

Regresi tambahan mencakup jendela tanpa data, hanya durasi nol, label 80 karakter, zona berubah ketika aplikasi aktif, duplikat, interval konflik, overflow i64 dan izin dicabut saat render. Rekam expected, actual, status serta bukti yang disanitasi.

## Tambahan 0.2
| ID | Skenario | Hasil wajib |
|---|---|---|
| R11 | Ekspor teks dan GIF dari pilihan yang sama | Teks memuat CONTOH saat demo, hanya aplikasi terpilih, total dan status cakupan; GIF valid 540 × 960 dan tombol berbagi memakai tipe sesuai |
| R12 | Duel teman | Kode sendiri bisa dibagikan; kode teman rusak, periode beda atau campur demo ditolak dengan pesan terpisah; kode cocok menampilkan total dan selisih dari Rust tanpa internet |
| R13 | Variasi narasi dan bar ranking | Varian `_alt` dipilih deterministik dari total, nada tetap hanya mengubah teks, angka dan urutan identik; bar tidak masuk pohon TalkBack |

Regresi 0.2 juga mencakup cache label/ikon yang tidak membawa pilihan lama antar snapshot, serta penghapusan poster, kartu duel dan hasil duel saat pilihan ekspor berubah.
