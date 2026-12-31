# Kontrak domain v1
Spesifikasi record UniFFI berikut memakai nama konseptual. JSON di fixtures adalah vektor uji minimal untuk satu rentang terpilih. Tidak perlu parser JSON di jalur produksi.

| Record | Field dan tipe | Invariant |
|---|---|---|
| Bucket | id String, start_ms i64, end_ms i64, foreground_ms i64, grain enum | Waktu epoch ms, start < end, durasi nonnegatif |
| Request | rows List Bucket, allowed_ids List String, grain enum, start_ms i64, end_ms i64, complete_evidence bool | Rentang satu pilihan, whitelist eksplisit, bukti default false |
| Entry | id String, duration_ms i64 | Hanya hasil positif |
| Recap | ordered List Entry, sum_ms i64, start_ms i64, end_ms i64, coverage enum, narrative_key String | Semua hasil yang diizinkan, UI mengambil lima pertama |
| Error | InvalidRange, InvalidDuration, Conflict, Overflow, Empty | Kode stabil, tanpa label privat |

Grain berisi daily, weekly, monthly atau yearly. Coverage berisi available atau calendar_year. Kotlin menghitung batas kalender berdasarkan zona dan menyimpan zona, sumber demo/real, identitas lokal serta revision di luar bridge. complete_evidence hanya true untuk satu tahun kalender lampau yang terverifikasi sesuai ANALYTICS.md. Jangan mempercayai flag dari input eksternal. Snapshot contoh tidak boleh mengganti data nyata.

Fixture memadatkan baris sebagai [id,start_ms,end_ms,foreground_ms,grain]. Field range memuat dua batas. allowed menjadi allowed_ids. expected berupa pasangan [id,duration_ms] terurut atau nama error. Untuk vektor pendek, angka ms dihitung dari epoch sintetis kecil. Seluruh kasus fixture memiliki complete_evidence false.

## Implementasi MVP
windows mengembalikan pilihan rentang observasi valid per grain, terpanjang dahulu, lalu akhir terbaru dan grain terinci untuk batas identik. Rentang tanpa hasil valid dilewati. analyze menghitung ulang dari whitelist. Kotlin menyimpan hasil mentah pilihan hanya untuk editor. Field waktu start, end, ms dan sum selalu i64 milidetik. Coverage konstan available karena sumber tidak memberi bukti kontinuitas. Tidak ada input yang mengaktifkan klaim tahunan. Entry.percent memakai penyebut sum dan duel adalah bagian aplikasi pertama terhadap jumlah dua teratas.

Recap.gap_ms adalah i64 milidetik. Tampilkan hanya jika ada dua entri atau lebih. Kunci solo dan close dijelaskan di ANALYTICS.md.

## Kontrak duel teman 0.2
`versus(mine: i64, theirs: i64) -> Result<Versus, Problem>` menerima dua total nonnegatif dan mengembalikan `Versus { leader, delta_ms }`. `VersusLeader` berisi `Mine`, `Theirs` atau `Tie`; `delta_ms = mine - theirs`. Nilai negatif ditolak dengan `InvalidDuration`. Validasi kode `KETAP-DUEL-1` (checksum CRC32, periode, jumlah baris 1–5, total sama dengan jumlah baris, label 1–80 karakter setelah sanitasi, flag CONTOH) berada di Kotlin karena itu parsing input, bukan perhitungan ranking. Perbandingan periode dan status demo juga di Kotlin sebelum memanggil `versus`.
