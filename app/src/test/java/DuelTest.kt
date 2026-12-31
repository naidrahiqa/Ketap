package io.github.naidrahiqa.ketap

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DuelTest {
    private val card =
        DuelCard(
            demo = true,
            start = 1_000,
            end = 10_000,
            total = 5_000,
            rows = listOf(DuelEntry("Kamera Saku", 3_000), DuelEntry("Petak Kata", 2_000)),
        )

    @Test
    fun roundTripSurvivesWhitespaceAndCase() {
        val code = DuelCode.encode(card)
        assertEquals(card, DuelCode.decode(code))
        assertEquals(card, DuelCode.decode("  $code\n"))
        assertEquals(card, DuelCode.decode(code.replace("KETAP-DUEL-1:", "KETAP-DUEL-1:\n")))
    }

    @Test
    fun rejectsTamperedOrMalformedCodes() {
        val code = DuelCode.encode(card)
        assertNull(DuelCode.decode(""))
        assertNull(DuelCode.decode("KETAP-DUEL-1:"))
        assertNull(DuelCode.decode(code.dropLast(1) + "0"))
        assertNull(DuelCode.decode(code.replace(".", "..")))
        val body = code.removePrefix("KETAP-DUEL-1:").substringBeforeLast('.')
        assertNull(DuelCode.decode("KETAP-DUEL-1:${body}X.${code.substringAfterLast('.')}"))
        assertNotNull(DuelCode.decode(code))
    }

    @Test
    fun rejectsInvalidCards() {
        assertNull(
            DuelCode.decode(
                DuelCode.encode(card.copy(total = 1, rows = listOf(DuelEntry("A", 1))))
                    .replaceFirst("1", "0")
            )
        )
        assertFalse(
            runCatching { DuelCode.encode(card.copy(rows = emptyList())) }.isSuccess
        )
        assertFalse(
            runCatching { DuelCode.encode(card.copy(total = 4_999)) }.isSuccess
        )
        assertFalse(
            runCatching { DuelCode.encode(card.copy(rows = listOf(DuelEntry("A\nB", 5_000)))) }
                .isSuccess
        )
        assertFalse(runCatching { DuelCode.encode(card.copy(start = 10_000)) }.isSuccess)
    }

    @Test
    fun labelsStayCleanAndBounded() {
        val spaced = card.copy(rows = listOf(DuelEntry("Aplikasi Satu", 5_000)))
        assertTrue(DuelCode.decode(DuelCode.encode(spaced))!!.rows.single().label == "Aplikasi Satu")
    }
}
