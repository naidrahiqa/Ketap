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
