package id.naidra.ketap

import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import javax.imageio.ImageReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GifTest {
    private fun color(x: Int, y: Int) =
        0xFF000000.toInt() or ((x * 17 and 0xFF) shl 16) or ((y * 31 and 0xFF) shl 8) or
            ((x + y) * 7 and 0xFF)

    @Test
    fun encodesDecodableFrames() {
        val width = 12
        val height = 8
        val first =
            IntArray(width * height) { i ->
                if ((i / width + i % width) % 2 == 0) 0xFFFFF8E9.toInt() else 0xFF141318.toInt()
            }
        val second = IntArray(width * height) { i -> color(i % width, i / width) }
        val bytes = GifEncoder.encode(width, height, listOf(first, second), delayCs = 20)
        assertEquals("GIF89a", String(bytes.copyOfRange(0, 6), Charsets.US_ASCII))
        assertEquals(0x3B, bytes.last().toInt() and 0xFF)
        val reader = reader(bytes)
        assertEquals(width, reader.getWidth(0))
        assertEquals(height, reader.getHeight(0))
        assertEquals(2, reader.getNumImages(true))
        val firstImage = reader.read(0)
        assertEquals(width, firstImage.width)
        assertEquals(height, firstImage.height)
        val secondImage = reader.read(1)
        for (y in 0 until height) {
            for (x in 0 until width) {
                assertEquals(first[y * width + x], firstImage.getRGB(x, y))
                assertEquals(second[y * width + x], secondImage.getRGB(x, y))
            }
        }
        reader.dispose()
    }

    @Test
    fun quantizesManyColorsAndIsDeterministic() {
        val width = 80
        val height = 60
        val frame = IntArray(width * height) { i -> 0xFF000000.toInt() or (i * 977 and 0xFFFFFF) }
        val a = GifEncoder.encode(width, height, listOf(frame))
        val b = GifEncoder.encode(width, height, listOf(frame))
        assertTrue(a.contentEquals(b))
        val reader = reader(a)
        assertEquals(width, reader.getWidth(0))
        assertEquals(height, reader.getHeight(0))
        assertEquals(1, reader.getNumImages(true))
        val decoded = reader.read(0)
        assertEquals(width, decoded.width)
        assertEquals(height, decoded.height)
        assertEquals(0xFF, decoded.getRGB(width / 2, height / 2) ushr 24)
        reader.dispose()
    }

    private fun reader(bytes: ByteArray): ImageReader {
        val stream = ImageIO.createImageInputStream(ByteArrayInputStream(bytes))
        val readers = ImageIO.getImageReadersByFormatName("gif")
        check(readers.hasNext())
        return readers.next().apply { input = stream }
    }
}
