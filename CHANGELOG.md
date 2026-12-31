# Perubahan belum dirilis
- 0.2.3: metadata label/ikon aplikasi diambil dari query launcher `MAIN/LAUNCHER` sebelum
  fallback `getApplicationInfo`, sehingga aplikasi hasil download tetap terbaca saat package
  visibility membatasi `getApplicationInfo`; tetap tanpa `QUERY_ALL_PACKAGES`; `versionCode` 5.
- Paket final `io.github.naidrahiqa.ketap` (menggantikan namespace sementara `id.naidra.ketap`);
  source, tes, manifest authority FileProvider dan dokumen ikut package baru.
- 0.2.2: polish UI/UX: chip periode ikut palet brand dan target 48 dp, kode duel masuk struk
  kertas, pesan error jadi judul, live region TalkBack untuk judul/pesan/error, label progress
  loading, `versionCode` 4.
- 0.2.1: naskah cerita, poster, dan UI dibuat lebih gawul (bahasa santai Gen Z, punchline
  waktu/layar) tanpa diagnosis, tebakan isi chat, atau klaim tahunan; `versionCode` 3.
- 0.2.0: ekspor GIF bergerak 540 × 960, bagikan teks ringkas, duel teman offline lewat kode
  `KETAP-DUEL-1` dengan perbandingan di Rust, varian narasi deterministik, bar ranking di cerita,
  cache label/ikon aplikasi, penanda heading dan ikon dekoratif untuk TalkBack.
- Perbaikan GIF: transisi ukuran kode LZW kini satu kode lebih lambat (`next > 2^size`) sehingga
  GIF besar 540 × 960 diterima BitmapFactory dan Pillow; regresi bingkai besar ditambahkan di GifTest.
- B01 menambahkan shell Compose, pemeriksaan akses, wrapper Gradle, dan crate Rust.
- Core Rust memilih satu rentang, memvalidasi bucket dan menghitung ulang dengan whitelist.
- Android membaca riwayat lokal, membuat cerita dan membagikan PNG opsional dari pilihan terpisah.
- CI memeriksa Rust, fixture dan Android serta menyimpan artefak debug.
- Pengujian perangkat mencakup ukuran layout dan median pemrosesan 500 bucket.
- Maskot struk, ikon di cerita serta poster, tombol Santai/Pedas, dan narasi yang mengikuti selisih duel serta jumlah aplikasi.
