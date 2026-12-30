# KETAP • Product Requirements Document
Versi dokumen 2.0 | Produk 0.1 Android | Status rancangan siap implementasi

## Masalah dan janji
Orang melihat rekap teman di Story pada akhir Desember. Mereka mau ikut saat itu juga. Mereka tidak mau membuat akun atau menyalakan pelacak sejak Januari. KETAP membaca ringkasan yang sudah tersedia di perangkat, memilih cerita sesuai bukti dan memberi pengguna kendali atas apa yang keluar dari HP.

Pertanyaan inti saat dibuka pertama kali adalah “Aplikasi mana yang paling banyak menyita waktu gue, selama kapan, dan apa yang aman gue bagikan?” Keberhasilan terjadi saat pengguna memahami satu temuan dan bisa membawa pulang poster, walau langsung menghapus aplikasi.

## Pengguna dan kondisi
- Raka baru pasang GSI kemarin. Ia perlu melihat tanggal dan jam yang jelas agar angka 2 jam tidak disangka total setahun.
- Naya sudah lama memakai HP. Ia ingin mengecek apakah rekap betul mencakup Januari sampai Desember, lalu menyembunyikan aplikasi kerja.
- Dito belum yakin memberikan akses. Ia bisa menelusuri contoh hingga ekspor dengan penanda CONTOH dan kembali tanpa permintaan izin berulang.

## Ruang lingkup dan penerimaan
| ID | Prioritas | Kebutuhan pengguna | Bukti selesai |
|---|---|---|---|
| R01 | P0 | Mencoba tanpa mendaftar | Mode pesawat, demo sampai PNG, tidak membuka Settings |
| R02 | P0 | Memilih izin dengan sadar | Jelaskan data sebelum Settings, cek ulang saat resume, izin ditolak tetap bisa demo |
| R03 | P0 | Mengetahui periode nyata | Tampilkan awal, akhir, zona, status cakupan dan alasan jika tahunan tidak tersedia |
| R04 | P0 | Melihat peringkat durasi | Hingga lima app unik, tanpa penggandaan periode, tanpa nama paket mentah di poster |
| R05 | P0 | Menyembunyikan app | Angka, narasi, ikon, duel dan poster dihitung ulang sebelum dibagikan |
| R06 | P0 | Menikmati cerita pendek | 3–5 scene, navigasi manual, bisa kembali, tetap nyaman saat animasi mati |
| R07 | P0 | Membagikan satu gambar | Preview sama dengan PNG 1080×1920, share hanya setelah tap eksplisit |
| R08 | P0 | Memahami kegagalan | Kosong, terkunci, akses dicabut dan native gagal ditangani terpisah |
| R09 | P1 | Memilih nada | Santai sebagai default, Pedas hanya atas pilihan, konten tetap aman |
| R10 | P1 | Mengganti rentang | Hanya opsi yang benar-benar didukung, ganti periode membatalkan preview lama |

## Batas MVP
Tidak ada login, backend, telemetry, impor dump, root, ranking lintas pengguna, penilaian kesehatan, generasi video, sinkronisasi, statistik frekuensi tahunan atau kewajiban memasang sejak Januari. Perbandingan dua aplikasi hanya dari periode yang sama. Tidak ada persentil “top 1%” tanpa populasi pembanding. Bahasa Indonesia dulu. Tahunan hanya jika bukti memenuhi aturan. Jika bukti kosong, tawarkan contoh.

## Target uji, belum hasil
Dalam uji terbimbing lima orang, target empat bisa menjelaskan rentang dan mencapai preview tanpa bantuan dalam 60 detik di luar waktu Settings. Catat manual waktu dari tap pembuka sampai preview, kurangi waktu di Settings. Minta mereka menunjuk app yang akan muncul di poster sebelum ekspor. Target nol kejutan setelah preview. Di Redmi target pemrosesan lokal sampai ringkasan di bawah 3 detik untuk 500 baris setelah query selesai, ukur median lima kali pada build yang sama. Kegagalan privasi atau label periode keliru memblokir rilis meski cepat.

## Keputusan saat data minim
Satu app valid cukup untuk rekap mini. Dua memungkinkan duel. Lima atau lebih tampilkan lima teratas, selalu sebut “dari aplikasi yang dipilih”. Jangan mengarang konten untuk mengisi slide. Riwayat sebelum instalasi mungkin tersedia, tetapi tidak dijanjikan. Jika pengujian GSI hanya menghasilkan rentang pendek, kirim rekap tanggal aktual dan tahan label tahunan.
