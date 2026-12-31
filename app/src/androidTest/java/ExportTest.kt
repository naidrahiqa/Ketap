package io.github.naidrahiqa.ketap

import android.graphics.BitmapFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import uniffi.ketap.*

class ExportTest {
    private val c = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun nativeToPng() {
        val demo = DemoSource.read(c)
        val all = windows(demo.rows).single()
        assertEquals(10292000L, all.ordered.first().ms)
        val redacted = analyze(demo.rows, listOf("1"), all.grain, all.start, all.end)
        assertEquals(8030000L, redacted.sum)
        val poster = posterData(c, redacted, demo, true, false)
        assertTrue(poster.demo)
        assertEquals(listOf(demo.apps.getValue("1").label), poster.rows.map { it.name })
        assertEquals(8030000L, poster.rows.single().ms)
        assertSame(demo.apps.getValue("1").icon, poster.rows.single().icon)
        val text = c.posterText(poster)
        assertTrue(text.contains("CONTOH"))
        assertTrue(text.contains(demo.apps.getValue("1").label))
        assertFalse(text.contains(demo.apps.getValue("0").label))
        assertTrue(text.contains("belum terverifikasi"))
        val card = duelCard(poster, redacted.start, redacted.end)
        assertEquals(card, DuelCode.decode(DuelCode.encode(card)))
        assertFalse(DuelCode.encode(card).contains(demo.apps.getValue("0").label))
        assertFalse(poster.rows.single().icon.sameAs(demo.apps.getValue("0").icon))
        assertEquals(c.duration(8030000), poster.total)
        val spicy = posterData(c, redacted, demo, true, true)
        assertNotEquals(spicy.comment, poster.comment)
        assertEquals(spicy.rows, poster.rows)
        val image = render(c, poster)
        val first = newExport(c)
        val next = newExport(c)
        try {
            val uri = save(c, image, first)
            assertNotEquals(uri, save(c, image, next))
            val decoded =
                c.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it)!! }
            assertEquals(1080, decoded.width)
            assertEquals(1920, decoded.height)
            assertTrue(decoded.sameAs(image))
        } finally {
            first.delete()
            next.delete()
        }
        val gif = gifBytes(c, poster)
        assertTrue(String(gif.copyOfRange(0, 6), Charsets.US_ASCII) == "GIF89a")
        val firstFrame = BitmapFactory.decodeByteArray(gif, 0, gif.size)!!
        assertEquals(540, firstFrame.width)
        assertEquals(960, firstFrame.height)
        val file = newExport(c, "gif")
        try {
            val gifUri = saveGifFile(c, poster, file)
            assertTrue(gifUri.toString().endsWith(".gif"))
            val decoded = c.contentResolver.openInputStream(gifUri).use { it!!.readBytes() }
            assertTrue(decoded.contentEquals(gif))
        } finally {
            file.delete()
        }
    }

    @Test
    fun flowSizes() {
        val demo = DemoSource.read(c)
        for ((count, scenes) in listOf(1 to 3, 2 to 4, 5 to 5)) {
            val recap = windows(demo.rows.take(count)).single()
            assertEquals(scenes, State(recap = recap).scenes.size)
            assertTrue(State(recap = recap).export.isEmpty())
        }
    }
}
