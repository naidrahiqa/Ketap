package io.github.naidrahiqa.ketap

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageItemInfo
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive
import uniffi.ketap.*

private val fallbackIcon by lazy { pictogram(-1) }
private val controlSpace = Regex("[\\p{C}\\s]+")

private data class AppMeta(val label: String, val icon: Bitmap)

private fun cleanLabel(raw: CharSequence?, pkg: String): String? {
    val label = raw?.toString()?.replace(controlSpace, " ")?.trim() ?: return null
    return label.takeIf { it.isNotBlank() && it != pkg }
}

@Suppress("DEPRECATION")
private fun launcherActivities(context: Context): Map<String, ActivityInfo> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val result = linkedMapOf<String, ActivityInfo>()
    for (resolve in pm.queryIntentActivities(intent, 0).sortedBy { it.activityInfo?.packageName.orEmpty() }) {
        val info = resolve.activityInfo ?: continue
        val pkg = info.packageName
        if (!pkg.isNullOrBlank() && pkg != context.packageName && pkg !in result) result[pkg] = info
    }
    return result
}

private object MetaCache {
    private val entries =
        object : LinkedHashMap<String, AppMeta>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AppMeta>?): Boolean =
                size > 160
        }

    @Synchronized
    fun get(pkg: String): AppMeta? = entries[pkg]

    @Synchronized
    fun put(pkg: String, meta: AppMeta) {
        entries[pkg] = meta
    }
}

data class Identity(val label: String, val icon: Bitmap = fallbackIcon, val known: Boolean = true)

data class Snapshot(
    val rows: List<Bucket>,
    val apps: Map<String, Identity>,
    val zone: ZoneId,
    val from: Long,
    val until: Long,
    val events: Boolean?,
)

object DemoSource {
    fun read(c: Context): Snapshot {
        val zone = ZoneId.of("Asia/Jakarta")
        val end = ZonedDateTime.of(2026, 12, 30, 22, 46, 0, 0, zone).toInstant().toEpochMilli()
        val start = end - 112380000L
        val apps =
            c.resources
                .getStringArray(R.array.demoApps)
                .mapIndexed { i, name -> i.toString() to Identity(name, pictogram(i)) }
                .toMap()
        val rows =
            listOf(10292000L, 8030000, 6010000, 3250000, 1200000, 180000).mapIndexed { i, ms ->
                Bucket(i.toString(), start, end, ms, Grain.DAILY)
            }
        return Snapshot(rows, apps, zone, start, end, null)
    }
}

class AndroidUsageSource(private val context: Context) {
    @Suppress("DEPRECATION")
    suspend fun read(): Snapshot {
        val now = ZonedDateTime.now()
        val start =
            now.minusYears(1).toLocalDate().atStartOfDay(now.zone).toInstant().toEpochMilli()
        val end = now.toInstant().toEpochMilli()
        val manager = context.getSystemService(UsageStatsManager::class.java)
        val pm = context.packageManager
        val ids = sortedMapOf<String, String>()
        val apps = mutableMapOf<String, Identity>()
        val rows = mutableListOf<Bucket>()
        val launcher = launcherActivities(context)
        fun meta(pkg: String): AppMeta? {
            MetaCache.get(pkg)?.let {
                return it
            }
            val loaded =
                runCatching {
                        val info: PackageItemInfo =
                            launcher[pkg] ?: pm.getApplicationInfo(pkg, 0)
                        val label = cleanLabel(info.loadLabel(pm), pkg) ?: return@runCatching null
                        AppMeta(
                            label,
                            runCatching { info.loadIcon(pm).toBitmap(144, 144) }
                                .getOrElse { fallbackIcon },
                        )
                    }
                    .getOrNull() ?: return null
            MetaCache.put(pkg, loaded)
            return loaded
        }
        for (grain in Grain.values()) {
            coroutineContext.ensureActive()
            val stats = manager.queryUsageStats(grain.ordinal, start, end) ?: error("query")
            for (row in stats.sortedBy { it.packageName }) {
                if (row.packageName == context.packageName) continue
                val id =
                    ids.getOrPut(row.packageName) {
                        val key = (ids.size + 1).toString().padStart(5, '0')
                        val found = meta(row.packageName)
                        apps[key] =
                            if (found != null) Identity(found.label, found.icon)
                            else
                                Identity(
                                    context.getString(R.string.alias, ids.size + 1),
                                    known = false,
                                )
                        key
                    }
                rows +=
                    Bucket(
                        id,
                        row.firstTimeStamp,
                        row.lastTimeStamp,
                        row.totalTimeInForeground,
                        grain,
                    )
            }
        }
        val events =
            if (BuildConfig.DEBUG)
                runCatching { manager.queryEvents(end - 86400000L, end)?.hasNextEvent() }
                    .getOrNull()
            else null
        return Snapshot(rows, apps, now.zone, start, end, events)
    }
}
