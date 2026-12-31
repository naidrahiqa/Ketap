# Naskah UI
| Kunci | Teks |
|---|---|
| welcome_title | HP lu punya bukti. |
| welcome_sub | Lihat aplikasi yang paling lama lu pakai. Datanya tetap di HP. |
| permission | KETAP membaca nama aplikasi dan durasi pemakaian yang disimpan Android. Lu bisa cabut akses kapan aja di Pengaturan. |
| range_partial | Data yang tersedia cuma mencakup sebagian periode. Ini tanggal yang kebaca. |
| range_annual | Rekap {tahun} • berdasarkan statistik yang tersedia |
| empty | Belum ada durasi yang bisa dirangkum. Mau lihat contoh dulu? |
| locked | Buka kunci HP dulu, lalu coba lagi. |
| revoked | Akses penggunaan dimatikan. Rekap lokal sudah ditutup. |
| native_error | Rekap gagal dihitung. Coba lagi atau kembali ke awal. |
| share_empty | Pilih aplikasi yang boleh muncul di poster. |
| export_error | Gambar belum berhasil dibuat. Pilihan lu masih ada. |
| tied | Sama kuat. Waktunya persis imbang. |

Santai memakai angka dan observasi. Pedas boleh bercanda soal waktu, misalnya “Sebentar versi lu lumayan panjang.” Jangan menyimpulkan kecanduan, hubungan, agama, keuangan atau isi percakapan. Simpan kunci templat di Rust dan interpolasi nilai di resources Kotlin. Tampilkan tanggal lintas tahun dengan kedua tahun dan zona aktual. Gunakan “2 j 51 m 32 d” di ruang sempit dan bacakan “2 jam 51 menit 32 detik”.

Santai dan Pedas kini dipilih secara eksplisit. Jumlah aplikasi, selisih duel, dan penutup mengikuti hasil pilihan. Jika seri, hindari menyebut juara tunggal. Jika hanya satu aplikasi, hindari membandingkan dengan peserta yang tidak ada. Poster mengulang pemilihan komentar berdasarkan isi ekspor saja.

0.2 menambah naskah duel teman, ekspor teks/GIF dan varian `_alt` untuk penutup; semua string ada di `res/values/strings.xml`. Varian `_alt` hanya dipilih deterministik dari total menit, tetap tanpa diagnosis atau tebakan isi percakapan. Pesan penolakan kode duel menyebut alasan spesifik: format, periode beda atau campur demo.

Revisi 0.2.1 membuat kosakata lebih gawul: sapaan lu/gue, partikel nih/dong/kok/ya, istilah gas, auto, mepet, bolong-bolong, ngumpulin, dan punchline santai seperti “level maraton” atau “rumah kedua”. Santai tetap berpijak pada angka dan observasi; Pedas boleh nyeletuk soal waktu, layar, dan kebiasaan “bentar”. Batas aman tetap: tanpa hinaan, tanpa diagnosis kecanduan/perilaku, tanpa tebakan isi percakapan atau hubungan, tanpa klaim setahun penuh. Nada izin, privasi, error dan label resmi CAKUPAN PARSIAL tetap jelas.

Revisi 0.2.3 tidak mengubah naskah; memperbaiki pemetaan label/ikon aplikasi agar aplikasi hasil download ikut terdeteksi.
