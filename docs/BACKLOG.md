# Backlog implementasi
| Tiket | Setelah | Hasil yang harus terlihat | Syarat selesai |
|---|---|---|---|
| B01 | Awal | Audit dan shell Compose | Wrapper bekerja, layar awal terbuka, versi dicatat |
| B02 | B01 | Provider nyata dan diagnostik debug | R02 R03 R08, tes izin, catat batas query, tanpa dump |
| B03 | Bisa paralel B02 | Rust dan bridge | R04, seluruh vektor lulus di Rust, smoke test FFI |
| B04 | B01 B03 | Demo dan cerita Compose | R01 R06 R09, 1/2/5 app, screenshot demo |
| B05 | B02 B04 | Tinjau data nyata dan filter | R03 R05 R10, cabut izin, ganti periode |
| B06 | B04 B05 | Poster dan chooser | R05 R07, PNG terbaca, privasi lolos |
| B07 | B01–06 | Kandidat APK debug | QA, clean build, bukti dan isu tersisa |

Jika B02 terhalang perangkat, lanjutkan B03–06 dengan fake provider dan catat tes nyata tertunda. P1 boleh ditunda dengan alasan. Jangan menyatakan B07 telah diverifikasi di Redmi bila hanya emulator yang diuji.
