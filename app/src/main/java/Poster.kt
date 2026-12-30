package id.naidra.ketap

import android.content.Context
import android.graphics.*
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import uniffi.ketap.Recap

fun dates(start: Long, end: Long, zone: ZoneId): String {
    val format =
        DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id")).withZone(zone)
    return format.format(Instant.ofEpochMilli(start)) +
        " — " +
        format.format(Instant.ofEpochMilli(end)) +
        " • " +
        zone.id
}

fun Context.duration(ms: Long, spoken: Boolean = false): String =
    if (ms in 1..999) getString(R.string.tiny)
    else
        getString(
            if (spoken) R.string.spoken else R.string.duration,
            ms / 3600000,
            ms / 60000 % 60,
            ms / 1000 % 60,
        )

fun line(key: String, hot: Boolean) =
    when (key) {
        "tie" -> if (hot) R.string.tie_hot else R.string.tie
        "major" -> if (hot) R.string.major_hot else R.string.major
        "long" -> if (hot) R.string.long_hot else R.string.long_time
        else -> if (hot) R.string.mix_hot else R.string.mix
    }

data class Poster(
    val period: String,
    val rows: List<Pair<String, String>>,
    val comment: String,
    val demo: Boolean,
    val tied: Boolean,
)

fun posterData(c: Context, r: Recap, d: Snapshot, demo: Boolean, hot: Boolean) =
    Poster(
        dates(r.start, r.end, d.zone),
        r.ordered.take(5).map { d.apps.getValue(it.id).label to c.duration(it.ms) },
        c.getString(line(r.narrative, hot)),
        demo,
        r.tied,
    )

fun render(c: Context, p: Poster): Bitmap {
    val image = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(image)
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    val ink = Color.rgb(20, 19, 24)
    val lime = Color.rgb(195, 252, 82)
    val paper = Color.rgb(255, 248, 233)
    val purple = Color.rgb(187, 161, 255)
    fun box(x: Int, y: Int, w: Int, h: Int, color: Int) {
        paint.color = color
        canvas.drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), paint)
    }
    fun text(
        value: String,
        x: Int,
        y: Int,
        size: Int,
        width: Int = 914,
        mono: Boolean = false,
        color: Int = ink,
    ) {
        paint.color = color
        paint.typeface =
            Typeface.create(if (mono) "monospace" else "sans-serif-black", Typeface.BOLD)
        paint.textSize = size.toFloat()
        while (paint.measureText(value) > width && paint.textSize > size * .65f) paint.textSize--
        val safe = TextUtils.ellipsize(value, paint, width.toFloat(), TextUtils.TruncateAt.END)
        canvas.drawText(safe.toString(), x.toFloat(), y.toFloat(), paint)
    }
    canvas.drawColor(ink)
    box(40, 140, 1000, 1640, paper)
    repeat(25) {
        paint.color = ink
        for (y in listOf(140f, 1780f)) canvas.drawCircle(60f + 40 * it, y, 15f, paint)
    }
    text(c.getString(R.string.app_name), 82, 310, 104)
    if (p.demo) {
        box(680, 230, 316, 90, lime)
        text(c.getString(R.string.stamp), 706, 295, 60, 270, true)
    }
    val period = p.period.split(" • ")
    text(period.first(), 84, 368, 38, 910, true)
    text(period.last(), 84, 413, 32, 910, true)
    box(70, 452, 940, 316, lime)
    text(c.getString(if (p.tied) R.string.tie else R.string.top), 96, 518, 44)
    text(p.rows.first().first, 96, 625, 96, 882)
    text(p.rows.first().second, 96, 730, 84, 884, true)
    p.rows.forEachIndexed { i, (name, time) ->
        val y = 880 + i * 114
        text(name, 84, y, 52, 495)
        text(time, 604, y, 42, 390, true)
        repeat(46) { box(84 + 20 * it, y + 32, 10, 3, ink) }
    }
    box(70, 1420, 940, 128, purple)
    text(p.comment, 96, 1503, 54, 882)
    text(c.getString(R.string.partial), 84, 1640, 44, 910, true)
    return image
}

private fun dir(c: Context) = File(c.cacheDir, "exports")

fun cleanExports(c: Context) {
    dir(c)
        .listFiles()
        ?.filter { System.currentTimeMillis() - it.lastModified() > 86400000L }
        ?.forEach { it.delete() }
}

fun newExport(c: Context) = File(dir(c), "${UUID.randomUUID()}.png")

fun save(c: Context, image: Bitmap, file: File): android.net.Uri {
    dir(c).mkdirs()
    file.outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    return FileProvider.getUriForFile(c, c.packageName + ".exports", file)
}
