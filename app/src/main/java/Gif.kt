package io.github.naidrahiqa.ketap

import java.io.ByteArrayOutputStream

/**
 * Small dependency-free GIF89a encoder for animated poster exports. Pure Kotlin so the format can
 * be verified with JVM unit tests; Android only supplies ARGB pixels.
 */
object GifEncoder {
    fun encode(
        width: Int,
        height: Int,
        frames: List<IntArray>,
        delayCs: Int = 35,
        loop: Int = 0,
    ): ByteArray {
        require(width > 0 && height > 0 && frames.isNotEmpty())
        require(frames.all { it.size == width * height })
        require(delayCs in 0..65535 && loop in 0..65535)
        val palette = palette(frames, width, height, 256)
        val cache = HashMap<Int, Int>(1024)
        val out = ByteArrayOutputStream()
        out.write("GIF89a".toByteArray(Charsets.US_ASCII))
        short(out, width)
        short(out, height)
        out.write(0xF7) // global color table, 256 entries
        out.write(0)
        out.write(0)
        for (i in 0 until 256) {
            val rgb = palette.getOrElse(i) { 0 }
            out.write((rgb shr 16) and 0xFF)
            out.write((rgb shr 8) and 0xFF)
            out.write(rgb and 0xFF)
        }
        out.write(0x21)
        out.write(0xFF)
        out.write(0x0B)
        out.write("NETSCAPE2.0".toByteArray(Charsets.US_ASCII))
        out.write(3)
        out.write(1)
        short(out, loop)
        out.write(0)
        for (frame in frames) {
            out.write(0x21)
            out.write(0xF9)
            out.write(4)
            out.write(0x04) // disposal: leave in place, no transparency
            short(out, delayCs)
            out.write(0)
            out.write(0)
            out.write(0x2C)
            short(out, 0)
            short(out, 0)
            short(out, width)
            short(out, height)
            out.write(0)
            out.write(8) // LZW minimum code size
            val indices = IntArray(frame.size)
            for (i in frame.indices) {
                val rgb = frame[i] and 0xFFFFFF
                indices[i] = cache.getOrPut(rgb) { nearest(rgb, palette) }
            }
            lzw(out, indices)
        }
        out.write(0x3B)
        return out.toByteArray()
    }

    private fun short(out: ByteArrayOutputStream, value: Int) {
        out.write(value and 0xFF)
        out.write((value shr 8) and 0xFF)
    }

    private fun channel(rgb: Int, shift: Int) = (rgb shr shift) and 0xFF

    private fun palette(frames: List<IntArray>, width: Int, height: Int, max: Int): IntArray {
        val histogram = HashMap<Int, Int>()
        val pixels = width * height
        val step = maxOf(1, frames.size * pixels / 120_000)
        var counter = 0
        for (frame in frames) {
            for (color in frame) {
                if (counter++ % step == 0) {
                    val rgb = color and 0xFFFFFF
                    histogram[rgb] = (histogram[rgb] ?: 0) + 1
                }
            }
        }
        if (histogram.isEmpty()) return IntArray(max)
        val entries = histogram.entries.map { it.key to it.value }.sortedBy { it.first }
        if (entries.size <= max) return IntArray(max) { entries.getOrElse(it) { 0 to 0 }.first }
        data class Box(val entries: List<Pair<Int, Int>>)
        fun widestShift(box: Box): Int =
            listOf(16, 8, 0).maxByOrNull { shift ->
                val values = box.entries.map { channel(it.first, shift) }
                values.max() - values.min()
            } ?: 16
        fun widestRange(box: Box): Int {
            val shift = widestShift(box)
            val values = box.entries.map { channel(it.first, shift) }
            return values.max() - values.min()
        }
        var boxes = mutableListOf(Box(entries))
        while (boxes.size < max) {
            val index =
                boxes.indices
                    .filter { boxes[it].entries.size > 1 }
                    .maxByOrNull { widestRange(boxes[it]) } ?: break
            val box = boxes.removeAt(index)
            if (widestRange(box) == 0) {
                boxes.add(box)
                break
            }
            val shift = widestShift(box)
            val sorted = box.entries.sortedBy { channel(it.first, shift) }
            val total = sorted.sumOf { it.second }
            var acc = 0
            var cut = 1
            for ((i, entry) in sorted.withIndex()) {
                acc += entry.second
                if (acc * 2 >= total) {
                    cut = (i + 1).coerceIn(1, sorted.size - 1)
                    break
                }
            }
            boxes.add(Box(sorted.subList(0, cut)))
            boxes.add(Box(sorted.subList(cut, sorted.size)))
        }
        val colors =
            boxes.map { box ->
                val weight = box.entries.sumOf { it.second }.coerceAtLeast(1)
                var r = 0
                var g = 0
                var b = 0
                for ((rgb, count) in box.entries) {
                    r += channel(rgb, 16) * count
                    g += channel(rgb, 8) * count
                    b += channel(rgb, 0) * count
                }
                ((r / weight) shl 16) or ((g / weight) shl 8) or (b / weight)
            }
        return IntArray(max) { colors.getOrElse(it) { 0 } }
    }

    private fun nearest(rgb: Int, palette: IntArray): Int {
        val r = channel(rgb, 16)
        val g = channel(rgb, 8)
        val b = channel(rgb, 0)
        var best = 0
        var distance = Int.MAX_VALUE
        for (i in palette.indices) {
            val p = palette[i]
            val dr = r - channel(p, 16)
            val dg = g - channel(p, 8)
            val db = b - channel(p, 0)
            val d = dr * dr + dg * dg + db * db
            if (d < distance) {
                distance = d
                best = i
                if (d == 0) break
            }
        }
        return best
    }

    private class Blocks(private val out: ByteArrayOutputStream) {
        private val block = ByteArray(255)
        private var length = 0

        fun write(byte: Int) {
            block[length++] = byte.toByte()
            if (length == 255) flush()
        }

        private fun flush() {
            if (length > 0) {
                out.write(length)
                out.write(block, 0, length)
                length = 0
            }
        }

        fun finish() {
            flush()
            out.write(0)
        }
    }

    private fun lzw(out: ByteArrayOutputStream, pixels: IntArray) {
        val blocks = Blocks(out)
        var bits = 0L
        var bitCount = 0
        fun emit(code: Int, size: Int) {
            bits = bits or (code.toLong() shl bitCount)
            bitCount += size
            while (bitCount >= 8) {
                blocks.write((bits and 0xFF).toInt())
                bits = bits ushr 8
                bitCount -= 8
            }
        }
        val clear = 256
        val end = 257
        var size = 9
        var next = 258
        val dict = HashMap<Int, Int>(8192)
        emit(clear, size)
        var prefix = pixels[0] and 0xFF
        for (i in 1 until pixels.size) {
            val k = pixels[i] and 0xFF
            val key = (prefix shl 8) or k
            val found = dict[key]
            if (found != null) {
                prefix = found
            } else {
                emit(prefix, size)
                if (next < 4096) {
                    dict[key] = next
                    next++
                    if (next > (1 shl size) && size < 12) size++
                } else {
                    emit(clear, size)
                    dict.clear()
                    size = 9
                    next = 258
                }
                prefix = k
            }
        }
        emit(prefix, size)
        emit(end, size)
        if (bitCount > 0) blocks.write((bits and 0xFF).toInt())
        blocks.finish()
    }
}
