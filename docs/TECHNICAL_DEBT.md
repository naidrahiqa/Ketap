# Pekerjaan lanjutan
- Profilkan pembacaan label dan ikon serta daftar panjang di perangkat dengan banyak aplikasi. Ukur median sesuai PRD. Cache 160 entri sudah ditambahkan, belum diukur di perangkat.
- Validasi ABI lain sebelum menambahkannya. Toolchain saat ini untuk Linux x86_64 ke arm64.
- Rentang dihitung dari bucket Android. Android tidak menyediakan bukti semua hari tersedia. Pertahankan label parsial; statistik tahunan penuh tetap ditahan.
- Sambungkan perangkat arm64 lalu pasang dan uji ulang build final package `io.github.naidrahiqa.ketap` 0.2.3 (`adb install -r`, `am instrument`) dan tinjau visual layar baru; suite 0.2.0 + fix GIF sudah lulus 5/5 di package lama.
- Minta penguji mengonfirmasi APK 0.2.3 menampilkan aplikasi pihak ketiga berlauncher (bukan hanya aplikasi sistem); bila masih gagal, minta versi Android/OEM dan label yang terlihat.
- Tinjau GIF 540 × 960, teks ringkas serta Duel teman di layar pada perangkat arm64.
- Video MP4 ditunda (GIF dipilih di D07). Signing rilis dan audit kebijakan belum diputuskan.
- Uji pengguna dan audit nama diperlukan sebelum distribusi.
