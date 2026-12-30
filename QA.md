# Checklist rilis debug
- cargo fmt --manifest-path core/Cargo.toml -- --check
- cargo test --manifest-path core/Cargo.toml
- cargo clippy --manifest-path core/Cargo.toml --all-targets -- -D warnings
- ./gradlew testDebugUnitTest lintDebug assembleDebug
- ./gradlew connectedDebugAndroidTest bila tersedia target uji yang disetujui.
 
## Kasus wajib
1. Fixture sintetis satu app A. Weekly, monthly dan yearly mencakup 29 Des 15.33 sampai 30 Des 22.46 WIB, masing-masing 10.292.000 ms. Daily di dalamnya 1.425.000 ms. Hasil periode panjang 2j 51m 32d sekali saja, tidak ada klaim setahun penuh. Daily 23m 45d. Tidak ada launch count.
2. A dan B durasi sama, C nol. Urutan stabil. Sembunyikan A lalu cek seluruh poster, B satu-satunya pemenang. Sembunyikan semua, tampilkan empty state. Tidak boleh ada duel.
3. Interval melintas tahun, ada gap, data kosong, izin ditolak lalu diberikan lalu dicabut. Tidak ada angka palsu atau cache bocor.
4. Demo offline → rekap → share. Watermark CONTOH tetap ada. Buka file hasil di viewer dan periksa ukuran serta nama panjang. Batalkan share dan kembali tanpa crash.
5. Ulangi dengan provider nyata. Catat cakupan, ABI, keterbatasan dan versi perangkat tanpa serial. Tidak perlu mengunggah statistik.
