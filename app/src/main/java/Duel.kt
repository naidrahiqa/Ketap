package io.github.naidrahiqa.ketap

import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.Locale
import java.util.zip.CRC32

data class DuelEntry(val label: String, val ms: Long)

data class DuelCard(
    val demo: Boolean,
    val start: Long,
    val end: Long,
    val total: Long,
    val rows: List<DuelEntry>,
)

/**
 * Offline friend comparison card. The code only carries the apps the user explicitly selected for
 * export: label, duration, period and a demo flag. Nothing leaves the device until the user shares
 * the text; pasted codes stay in memory.
 */
object DuelCode {
    private const val PREFIX = "KETAP-DUEL-1:"
    private val encoder = Base64.getUrlEncoder().withoutPadding()
    private val decoder = Base64.getUrlDecoder()

    private fun cleanLabel(value: String): String? {
        val cleaned = value.replace(Regex("[\\p{C}\\s]+"), " ").trim()
        return cleaned.takeIf { it.isNotEmpty() && it.length <= 80 }
    }

    private fun valid(card: DuelCard): Boolean {
        if (card.start >= card.end) return false
        if (card.rows.isEmpty() || card.rows.size > 5) return false
        if (card.rows.any { it.ms <= 0 }) return false
        if (card.rows.any { cleanLabel(it.label) != it.label }) return false
        if (card.total <= 0 || card.rows.sumOf { it.ms } != card.total) return false
        return true
    }

    fun encode(card: DuelCard): String {
        require(valid(card)) { "invalid duel card" }
        val payload =
            buildString {
                    append(if (card.demo) "1" else "0")
                    append('\n')
                    append(card.start)
                    append('\n')
                    append(card.end)
                    append('\n')
                    append(card.total)
                    append('\n')
                    for (row in card.rows) {
                        append(encoder.encodeToString(row.label.toByteArray(StandardCharsets.UTF_8)))
                        append('\t')
                        append(row.ms)
                        append('\n')
                    }
                }
                .toByteArray(StandardCharsets.UTF_8)
        val crc = CRC32().apply { update(payload) }.value
        return PREFIX +
            encoder.encodeToString(payload) +
            "." +
            String.format(Locale.ROOT, "%08x", crc)
    }

    fun decode(input: String): DuelCard? {
        val code = input.filterNot { it.isWhitespace() }
        if (!code.startsWith(PREFIX) || code.length > 2048) return null
        val rest = code.removePrefix(PREFIX)
        val dot = rest.lastIndexOf('.')
        if (dot <= 0 || dot == rest.lastIndex) return null
        val body = rest.substring(0, dot)
        val checksum = rest.substring(dot + 1)
        if (checksum.length != 8 || checksum.any { it !in "0123456789abcdefABCDEF" }) return null
        val payload =
            runCatching { decoder.decode(body) }.getOrNull() ?: return null
        val actual = CRC32().apply { update(payload) }.value
        if (!String.format(Locale.ROOT, "%08x", actual).equals(checksum, ignoreCase = true))
            return null
        val lines = String(payload, StandardCharsets.UTF_8).split('\n').dropLastWhile { it.isEmpty() }
        if (lines.size !in 5..9) return null
        val demo =
            when (lines[0]) {
                "0" -> false
                "1" -> true
                else -> return null
            }
        val start = lines[1].toLongOrNull() ?: return null
        val end = lines[2].toLongOrNull() ?: return null
        val total = lines[3].toLongOrNull() ?: return null
        val rows =
            lines.drop(4).map { line ->
                val parts = line.split('\t')
                if (parts.size != 2) return null
                val labelBytes =
                    runCatching { decoder.decode(parts[0]) }.getOrNull() ?: return null
                val label = cleanLabel(String(labelBytes, StandardCharsets.UTF_8)) ?: return null
                val ms = parts[1].toLongOrNull() ?: return null
                DuelEntry(label, ms)
            }
        val card = DuelCard(demo, start, end, total, rows)
        return card.takeIf { valid(it) }
    }
}

fun duelCard(p: Poster, start: Long, end: Long): DuelCard =
    DuelCard(
        demo = p.demo,
        start = start,
        end = end,
        total = p.rows.sumOf { it.ms },
        rows = p.rows.map { DuelEntry(it.name, it.ms) },
    )
