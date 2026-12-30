package id.naidra.ketap

import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.view.drawToBitmap
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Test
import uniffi.ketap.windows

class LayoutTest {
    @Test
    fun syntheticLayouts() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            for ((width, height, scale) in
                listOf(Triple(360, 800, 1.5f), Triple(390, 844, 1f), Triple(500, 960, 1f))) {
                scenario.onActivity { activity ->
                    val model = ViewModelProvider(activity)[RecapModel::class.java]
                    val data = DemoSource.read(activity)
                    val state =
                        State(
                            page = Page.Story,
                            demo = true,
                            data = data,
                            recap = windows(data.rows).single(),
                            scene = 1,
                        )
                    activity.setContent {
                        CompositionLocalProvider(
                            LocalDensity provides Density(2f, scale),
                            LocalContentColor provides Paper,
                        ) {
                            MaterialTheme(
                                colorScheme = darkColorScheme(primary = Lime, onPrimary = Ink)
                            ) {
                                Box(Modifier.requiredSize(width.dp, height.dp)) {
                                    Screen(state, model)
                                }
                            }
                        }
                    }
                }
                InstrumentationRegistry.getInstrumentation().waitForIdleSync()
                Thread.sleep(1200)
                scenario.onActivity { activity ->
                    val root = activity.findViewById<ViewGroup>(android.R.id.content)
                    val image = root.drawToBitmap()
                    File(activity.cacheDir, "demo-$width.png").outputStream().use {
                        check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                }
            }
        }
    }
}
