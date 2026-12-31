package io.github.naidrahiqa.ketap

import android.os.Bundle
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uniffi.ketap.Bucket
import uniffi.ketap.Grain
import uniffi.ketap.analyze
import uniffi.ketap.windows

class PerformanceTest {
    @Test
    fun summarizeFiveHundredBuckets() {
        val rows = List(500) { index ->
            val start = (index / 50) * 86400000L
            Bucket((index % 50).toString(), start, start + 86400000L, 1000L, Grain.DAILY)
        }
        val times = List(5) {
            val start = SystemClock.elapsedRealtimeNanos()
            val range = windows(rows).single()
            val ids = range.ordered.map { it.id }
            val recap = analyze(rows, ids, range.grain, range.start, range.end)
            val elapsed = SystemClock.elapsedRealtimeNanos() - start
            assertEquals(500000L, recap.sum)
            assertEquals(50, recap.ordered.size)
            elapsed
        }
        val median = times.sorted()[2] / 1000000.0
        InstrumentationRegistry.getInstrumentation().sendStatus(
            2, Bundle().apply { putString("stream", "Synthetic median (ms) = $median") }
        )
        assertTrue("Median over budget", median < 3000)
    }
}
