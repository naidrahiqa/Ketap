# Desain langsung di Compose
Konsep visual berupa satu struk yang keluar dari celah gelap. Gunakan kertas gading, nomor besar rata kiri dan tinta hitam. Lime untuk aksi dan stempel, lavender untuk duel. Ikuti token warna di ketap-design. Tanpa gambar stok, grafik dekoratif atau bottom navigation.

## Komposisi pada 360 × 800 dp
- Safe insets + margin horizontal 20 dp. Grid 4 dp. Wordmark miring 32 sp di atas. Headline dua baris 48/48 sp. Struk contoh selebar konten dengan tepi zigzag dari Canvas dan stempel CONTOH. CTA 56 dp di bawah, tautan demo 48 dp. Di layar pendek buat isi scroll, biarkan tombol terjangkau.
- Tinjau periode memakai sheet kertas lurus, judul 28/32 sp, tanggal monospace 15 sp, chip status berteks. Baris app minimum 60 dp, ikon 36 dp, durasi tabular dan switch. Label panjang boleh dua baris lalu ellipsis, nama lengkap tersedia untuk TalkBack.
- Juara memakai angka 72–96 sp. Bila ruang sempit pecah unit ke baris kedua, jangan perkecil seluruh UI. Duel memakai dua bidang warna berlabel. Panjang proporsional terhadap jumlah kedua durasi, seri 50/50. Tidak memakai warna sebagai satu-satunya penanda.
- Story animasi masuk sekali, tanpa autoplay. Hormati animator duration scale nol. Semantics mengucapkan durasi lengkap satu kali. Semua kontrol punya label dan urutan fokus logis.

## Poster piksel
Kanvas 1080 × 1920. Isi penting di x 80–1000 dan y 230–1690. Brand dan periode y 230–410, juara y 430–780, maksimal lima baris y 800–1370, penutup dan status cakupan y 1390–1690. Pakai ukuran teks berbasis piksel untuk hasil konsisten, ukur lebar sebelum menggambar. Render gambar sekali, gunakan bitmap yang sama untuk preview dan PNG. Sediakan teks alternatif di UI. Demo wajib bertanda CONTOH permanen. Jangan pakai barcode berisi data pengguna.

## Revisi struk dan ikon
Maskot struk bergambar tangan muncul di beranda, penutup dan kaki poster. Stempel miring memakai lime atau lavender. Ikon di samping label bersifat dekoratif untuk TalkBack. Sumber nyata meraster ikon lokal ke 144 px, dengan simbol generik jika pemuatan gagal. Enam piktogram Canvas khusus contoh tidak dipakai untuk mengganti ikon aplikasi nyata.

Revisi 0.2: baris ranking di cerita menambahkan bar proporsional terhadap juara (dekoratif, tanpa informasi tambahan untuk TalkBack). Layar Duel teman memakai struk kertas untuk kode sendiri, kolom tempel di luar struk, dan struk hasil berisi total dua pihak serta selisih. Judul memakai semantik heading dan ikon dekoratif dibersihkan dari pohon aksesibilitas. Animasi GIF memakai bingkai 540 × 960 dari poster yang sama; PNG tetap 1080 × 1920.

Revisi 0.2.2: chip pilihan periode memakai warna brand dan tinggi minimum 48 dp, kode duel dibungkus struk kertas berlabel, pesan error utama menjadi judul dengan live region TalkBack (begitu juga judul cerita, pesan status dan error duel), dan progress loading punya label aksesibilitas. Tema tetap gelap sesuai konsep “struk keluar dari celah gelap”; tidak ada toggle tema terang.
