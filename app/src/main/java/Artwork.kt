package io.github.naidrahiqa.ketap

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Original pictograms for the six fictional apps. The last design is a neutral fallback.
fun pictogram(index: Int): Bitmap {
    val image = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(image)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val colors = listOf(0xFFFF8E72, 0xFFBBA1FF, 0xFF87D9FE, 0xFFFFCE59, 0xFFC3FC52, 0xFF80E6C3)
    p.color = colors.getOrElse(index) { 0xFFE3DACB }.toInt()
    canvas.drawRoundRect(3f, 3f, 141f, 141f, 44f, 44f, p)
    val dark = Color.rgb(20, 19, 24)
    p.color = dark
    p.strokeWidth = 10f
    p.strokeCap = Paint.Cap.ROUND
    fun dot(x: Int, y: Int, r: Int) = canvas.drawCircle(x.toFloat(), y.toFloat(), r.toFloat(), p)
    fun rect(x: Int, y: Int, w: Int, h: Int, r: Int = 6) =
        canvas.drawRoundRect(
            x.toFloat(),
            y.toFloat(),
            (x + w).toFloat(),
            (y + h).toFloat(),
            r.toFloat(),
            r.toFloat(),
            p,
        )
    when (index) {
        0 -> {
            rect(23, 45, 98, 66, 15)
            rect(43, 31, 35, 22)
            p.color = Color.WHITE
            dot(72, 77, 24)
            dot(107, 57, 5)
            p.color = dark
            dot(72, 77, 15)
        }
        1 -> {
            rect(46, 36, 62, 17)
            rect(46, 38, 11, 57)
            rect(97, 37, 11, 47)
            dot(39, 94, 18)
            dot(90, 83, 18)
        }
        2 -> {
            rect(24, 64, 26, 46)
            rect(57, 28, 30, 82)
            rect(94, 50, 26, 60)
            p.color = Color.WHITE
            repeat(3) { rect(65, 40 + it * 18, 14, 8) }
        }
        3 -> {
            canvas.rotate(-13f, 72f, 72f)
            rect(36, 25, 76, 94, 12)
            p.color = Color.WHITE
            rect(47, 94, 65, 14)
            rect(52, 43, 43, 9)
            rect(52, 60, 26, 8)
        }
        5 -> {
            dot(91, 51, 26)
            p.color = Color.WHITE
            dot(49, 87, 22)
            dot(71, 77, 32)
            dot(100, 90, 19)
            rect(48, 86, 54, 23)
        }
        else ->
            repeat(4) {
                if (index == 4 && it == 1) p.color = Color.WHITE else p.color = dark
                rect(32 + 44 * (it % 2), 32 + 44 * (it / 2), 36, 36, 10)
            }
    }
    return image
}

@Composable
fun Badge(app: Identity, size: Int = 44) {
    Image(
        app.icon.asImageBitmap(),
        null,
        Modifier.size(size.dp).clearAndSetSemantics {},
    )
}

@Composable
fun Mascot(size: Int) {
    Image(
        painterResource(R.drawable.bukti),
        null,
        Modifier.size(size.dp).clearAndSetSemantics {},
    )
}

@Composable
fun Headliner(app: Identity, size: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Badge(app, size)
        Text(
            app.label,
            Modifier.weight(1f),
            fontSize = 23.sp,
            lineHeight = 25.sp,
            fontWeight = FontWeight.Black,
        )
    }
}
