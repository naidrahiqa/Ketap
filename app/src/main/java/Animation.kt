package io.github.naidrahiqa.ketap

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

/** Renders a short looping poster animation and encodes it as GIF89a. */
fun gifBytes(c: Context, p: Poster): ByteArray {
    val full = render(c, p)
    val scaled =
        try {
            Bitmap.createScaledBitmap(full, 540, 960, true)
        } finally {
            full.recycle()
        }
    try {
        val frames = ArrayList<IntArray>(4)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(195, 252, 82) }
        for (y in listOf(140f, 380f, 620f, 860f)) {
            val frame = scaled.copy(Bitmap.Config.ARGB_8888, true)
            try {
                Canvas(frame).drawRect(26f, y - 3f, 514f, y + 3f, paint)
                val pixels = IntArray(frame.width * frame.height)
                frame.getPixels(pixels, 0, frame.width, 0, 0, frame.width, frame.height)
                frames.add(pixels)
            } finally {
                frame.recycle()
            }
        }
        return GifEncoder.encode(540, 960, frames, delayCs = 35)
    } finally {
        scaled.recycle()
    }
}

fun saveGif(c: Context, p: Poster, file: java.io.File) {
    dir(c).mkdirs()
    file.writeBytes(gifBytes(c, p))
}
