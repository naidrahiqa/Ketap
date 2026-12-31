package io.github.naidrahiqa.ketap

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PosterTextTest {
    private fun render(demo: Boolean, rows: List<Pair<String, String>>) =
        buildPosterText(
            period = "30 Des 2026 00:00 — 30 Des 2026 22:46 • Asia/Jakarta",
            demo = demo,
            rows = rows,
            total = "2j 51m 32d",
            comment = "Niatnya sebentar. Ternyata betah.",
            brand = "KETAP.",
            stamp = "CONTOH",
            totalLabel = "TOTAL DURASI PILIHAN",
            coverage = "Data tersedia • Riwayat bisa terputus. Setahun penuh belum terverifikasi.",
        )

    @Test
    fun includesSelectedRowsAndDemoStamp() {
        val text = render(true, listOf("Kamera Saku" to "2j 51m 32d"))
        assertTrue(text.contains("CONTOH"))
        assertTrue(text.contains("Kamera Saku — 2j 51m 32d"))
        assertTrue(text.contains("TOTAL DURASI PILIHAN: 2j 51m 32d"))
        assertTrue(text.contains("Asia/Jakarta"))
        assertTrue(text.contains("belum terverifikasi"))
    }

    @Test
    fun realRecapOmitsDemoStampAndHiddenRows() {
        val text = render(false, listOf("Petak Kata" to "1j 0m 0d"))
        assertFalse(text.contains("CONTOH"))
        assertFalse(text.contains("Kamera Saku"))
        assertTrue(text.contains("Petak Kata"))
    }
}
