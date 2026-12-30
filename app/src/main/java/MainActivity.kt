package id.naidra.ketap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp

val Ink = Color(0xff141318)
val Paper = Color(0xfffff8e9)
val Lime = Color(0xffc3fc52)
val Lavender = Color(0xffbba1ff)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Text(stringResource(R.string.welcome), color = Lime, fontSize = 48.sp) }
    }
}
