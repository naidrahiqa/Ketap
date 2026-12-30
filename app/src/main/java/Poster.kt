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
        "solo" -> if (hot) R.string.solo_hot else R.string.solo
        "close" -> if (hot) R.string.close_hot else R.string.close
        "tie" -> if (hot) R.string.tie_hot else R.string.tie
        "major" -> if (hot) R.string.major_hot else R.string.major
        "long" -> if (hot) R.string.long_hot else R.string.long_time
        else -> if (hot) R.string.mix_hot else R.string.mix
    }

data class PosterRow(val name: String, val duration: String, val icon: Bitmap)

data class Poster(
    val period: String,
    val rows: List<PosterRow>,
    val comment: String,
    val total: String,
    val demo: Boolean,
    val tied: Boolean,
)

fun posterData(c: Context, r: Recap, d: Snapshot, demo: Boolean, hot: Boolean) =
    Poster(
        dates(r.start, r.end, d.zone),
        r.ordered.take(5).map {
            val app = d.apps.getValue(it.id)
            PosterRow(app.label, c.duration(it.ms), app.icon)
        },
        c.getString(line(r.narrative, hot)),
        c.duration(r.sum),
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
    fun icon(row: PosterRow, x: Int, y: Int, size: Int) {
        canvas.drawBitmap(
            row.icon,
            null,
            Rect(x, y, x + size, y + size),
            Paint(Paint.FILTER_BITMAP_FLAG),
        )
    }
    canvas.save()
    canvas.rotate(-4f, 84f, 310f)
    text(c.getString(R.string.app_name), 82, 310, 108)
    canvas.restore()
    if (p.demo) {
        canvas.save()
        canvas.rotate(5f, 840f, 270f)
        box(678, 234, 316, 88, ink)
        box(674, 226, 316, 88, purple)
        text(c.getString(R.string.stamp), 704, 292, 58, 270, true)
        canvas.restore()
    }
    val period = p.period.split(" • ")
    text(period.first(), 84, 368, 38, 910, true)
    text(period.last(), 84, 413, 32, 910, true)
    box(82, 466, 924, 305, ink)
    box(70, 452, 924, 305, lime)
    val leader = p.rows.first()
    icon(leader, 96, 490, 138)
    text(c.getString(if (p.tied) R.string.tie else R.string.top), 260, 530, 39, 710, true)
    text(leader.name, 260, 616, 84, 696)
    text(leader.duration, 96, 722, 88, 870, true)
    p.rows.forEachIndexed { i, row ->
        val y = 850 + i * 104
        icon(row, 84, y - 49, 67)
        text(row.name, 166, y, 46, 406)
        text(row.duration, 590, y, 42, 405, true)
        repeat(46) { box(84 + 20 * it, y + 35, 10, 3, ink) }
    }
    text(c.getString(R.string.total), 84, 1375, 30, 425, true)
    text(p.total, 536, 1375, 43, 456, true)
    canvas.save()
    canvas.rotate(-2f, 540f, 1498f)
    box(86, 1434, 910, 132, ink)
    box(78, 1424, 910, 132, purple)
    text(p.comment, 98, 1508, 48, 870)
    canvas.restore()
    text(c.getString(R.string.partial), 84, 1664, 40, 646, true)
    c.getDrawable(R.drawable.bukti)?.apply {
        setBounds(782, 1568, 994, 1768)
        draw(canvas)
    }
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
