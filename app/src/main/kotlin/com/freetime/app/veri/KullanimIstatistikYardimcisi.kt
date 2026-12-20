package com.freetime.app.veri

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs

private const val USAGE_RECONCILIATION_MIN_TOLERANCE_MS = 5 * 60_000L

internal data class ForegroundUsageInterval(
    val packageName: String,
    val startMillis: Long,
    val endMillis: Long
)

internal fun ForegroundUsageInterval.clippedTo(
    rangeStartMillis: Long,
    rangeEndMillis: Long
): ForegroundUsageInterval? {
    val clippedStart = startMillis.coerceAtLeast(rangeStartMillis)
    val clippedEnd = endMillis.coerceAtMost(rangeEndMillis)
    return if (clippedEnd > clippedStart) {
        copy(startMillis = clippedStart, endMillis = clippedEnd)
    } else {
        null
    }
}

internal data class UsageDurationReconciliation(
    val totalMillis: Long,
    val hourlyDataReliable: Boolean
)

internal fun reconcileUsageDuration(
    eventMillis: Long,
    statsMillis: Long
): UsageDurationReconciliation {
    val discrepancyMillis = abs(statsMillis - eventMillis)
    val toleranceMillis = maxOf(USAGE_RECONCILIATION_MIN_TOLERANCE_MS, statsMillis / 20L)
    return if (eventMillis > 0L && discrepancyMillis <= toleranceMillis) {
        UsageDurationReconciliation(eventMillis, hourlyDataReliable = true)
    } else {
        UsageDurationReconciliation(statsMillis, hourlyDataReliable = false)
    }
}

internal class ForegroundUsageTracker {
    private val activeActivitiesByPackage = mutableMapOf<String, MutableMap<String, Long>>()
    private val packageStartByPackage = mutableMapOf<String, Long>()

    fun onActivityResumed(packageName: String, className: String?, timestampMillis: Long): Boolean {
        val activeActivities = activeActivitiesByPackage.getOrPut(packageName) { mutableMapOf() }
        val packageWasInactive = activeActivities.isEmpty()
        if (packageWasInactive) packageStartByPackage[packageName] = timestampMillis
        val activityKey = className?.takeIf { it.isNotBlank() } ?: packageName
        activeActivities.putIfAbsent(activityKey, timestampMillis)
        return packageWasInactive
    }

    fun onActivityStopped(
        packageName: String,
        className: String?,
        timestampMillis: Long
    ): ForegroundUsageInterval? {
        val activeActivities = activeActivitiesByPackage[packageName] ?: return null
        val activityKey = className?.takeIf { it.isNotBlank() } ?: packageName
        val startedAt = packageStartByPackage[packageName] ?: return null
        if (activeActivities.remove(activityKey) == null || activeActivities.isNotEmpty()) return null
        activeActivitiesByPackage.remove(packageName)
        packageStartByPackage.remove(packageName)
        return if (timestampMillis > startedAt) {
            ForegroundUsageInterval(packageName, startedAt, timestampMillis)
        } else {
            null
        }
    }

    fun closeOpenIntervals(timestampMillis: Long): List<ForegroundUsageInterval> {
        val intervals = packageStartByPackage.mapNotNull { (packageName, startedAt) ->
            if (timestampMillis > startedAt) {
                ForegroundUsageInterval(packageName, startedAt, timestampMillis)
            } else {
                null
            }
        }
        activeActivitiesByPackage.clear()
        packageStartByPackage.clear()
        return intervals
    }
}

object KullanimIstatistikYardimcisi {
    private const val TAG = "KullanimIstatistik"

    private val systemIgnoredPackages = setOf(
        "android",
        "com.android.systemui",
        "com.google.android.gms",
        "com.google.android.gsf",
        "com.google.android.apps.nexuslauncher",
        "com.android.launcher",
        "com.android.launcher3",
        "com.sec.android.app.launcher",
        "com.miui.home",
        "com.huawei.android.launcher",
        "com.oppo.launcher",
        "com.oneplus.launcher",
        "com.google.android.inputmethod.latin",
        "com.samsung.android.honeyboard",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller"
    )

    private fun isIgnoredPackage(pkg: String, selfPackage: String): Boolean {
        return pkg == selfPackage || pkg in systemIgnoredPackages
    }

    private val iconCache = LruCache<String, ImageBitmap>(120)

    fun getCachedIcon(packageName: String): ImageBitmap? = iconCache.get(packageName)

    fun loadAppIconImageBitmap(context: Context, packageName: String, sizePx: Int = 88): ImageBitmap? {
        iconCache.get(packageName)?.let { return it }
        val bmp = loadAppIconBitmap(context, packageName, sizePx)?.asImageBitmap() ?: return null
        iconCache.put(packageName, bmp)
        return bmp
    }

    fun getInstalledLaunchableApps(context: Context): List<YukluUygulamaBilgisi> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        return resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm).toString().takeIf { it.isNotBlank() } ?: pkg
                YukluUygulamaBilgisi(packageName = pkg, appName = label)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }

    fun loadAppIconBitmap(context: Context, packageName: String, sizePx: Int = 96): Bitmap? {
        return try {
            val drawable: Drawable = context.packageManager.getApplicationIcon(packageName)
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                return drawable.bitmap
            }
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    fun getTodayAppUsageMinutes(context: Context): Map<String, Int> {
        val today = LocalDate.now(ZoneId.systemDefault())
        val report = getUsageReportForRange(context, today, today)
        return report.apps.associate { it.packageName to (it.totalMillis / 60_000L).toInt() }
    }

    /**
     * Returns past 7 days average daily usage (in minutes) per packageName to calculate Quest Difficulty Multipliers.
     */
    fun getPast7DayAvgMinutesByPackage(context: Context): Map<String, Double> {
        val today = LocalDate.now(ZoneId.systemDefault())
        val start = today.minusDays(7)
        val end = today.minusDays(1)
        val report = getUsageReportForRange(context, start, end)
        return report.apps.associate { it.packageName to (it.totalMillis / 60_000.0 / 7.0) }
    }

    fun getPast7DayAvgTotalMinutes(context: Context): Double {
        val today = LocalDate.now(ZoneId.systemDefault())
        val report = getUsageReportForRange(context, today.minusDays(7), today.minusDays(1))
        return report.totalMillis / 60_000.0 / 7.0
    }

    /**
     * Computes exact usage from 00:00 of startDate through 23:59:59.999 of endDate (or now if today).
     * Reconstructs foreground intervals from UsageEvents for accurate hourly dot charts & exact daily bounds.
     */
    fun getUsageReportForRange(
        context: Context,
        startDate: LocalDate,
        endDate: LocalDate
    ): AralikKullanimRaporu {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyReport()
        val pm = context.packageManager
        val zone = ZoneId.systemDefault()
        val nowMs = System.currentTimeMillis()
        val startMs = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val rawEndMs = endDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = rawEndMs.coerceAtMost(nowMs)

        if (endMs <= startMs) return emptyReport()

        val daysCount = ChronoUnit.DAYS.between(startDate, endDate).toInt() + 1
        val usageByPkg = mutableMapOf<String, Long>()
        val launchesByPkg = mutableMapOf<String, Int>()
        val hourlyMs = LongArray(24)
        val hourlyAppMs = Array(24) { mutableMapOf<String, Long>() }
        var unlocks = 0
        var hourlyDataAvailable = false
        var eventTotalMillis = 0L
        var usageStatsTotalMillis: Long? = null

        try {
            val events = usm.queryEvents(startMs, endMs)
            val event = UsageEvents.Event()
            val foregroundTracker = ForegroundUsageTracker()

            fun addInterval(interval: ForegroundUsageInterval) {
                val boundedInterval = interval.clippedTo(startMs, endMs) ?: return
                val duration = boundedInterval.endMillis - boundedInterval.startMillis
                usageByPkg[boundedInterval.packageName] =
                    (usageByPkg[boundedInterval.packageName] ?: 0L) + duration
                accumulateHourly(
                    boundedInterval.packageName,
                    boundedInterval.startMillis,
                    boundedInterval.endMillis,
                    zone,
                    hourlyMs,
                    hourlyAppMs
                )
            }

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.eventType == UsageEvents.Event.KEYGUARD_HIDDEN) {
                    unlocks++
                    continue
                }
                val pkg = event.packageName ?: continue
                if (isIgnoredPackage(pkg, context.packageName)) continue

                when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED -> {
                        val isPackageLaunch = foregroundTracker.onActivityResumed(
                            pkg,
                            event.className,
                            event.timeStamp
                        )
                        if (isPackageLaunch) {
                            launchesByPkg[pkg] = (launchesByPkg[pkg] ?: 0) + 1
                        }
                        hourlyDataAvailable = true
                    }
                    UsageEvents.Event.ACTIVITY_PAUSED,
                    UsageEvents.Event.ACTIVITY_STOPPED -> {
                        val interval = foregroundTracker.onActivityStopped(
                            pkg,
                            event.className,
                            event.timeStamp
                        )
                        if (interval != null) {
                            addInterval(interval)
                        }
                    }
                }
            }

            foregroundTracker.closeOpenIntervals(endMs).forEach { interval ->
                addInterval(interval)
            }
            eventTotalMillis = usageByPkg.values.sum()

            val statsByPkg = mutableMapOf<String, Long>()
            val stats = try {
                usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, endMs)
            } catch (error: Exception) {
                hourlyDataAvailable = false
                Log.w(TAG, "Could not reconcile UsageEvents with aggregated stats", error)
                null
            }
            if (!stats.isNullOrEmpty()) {
                for (stat in stats) {
                    if (isIgnoredPackage(stat.packageName, context.packageName)) continue
                    if (stat.totalTimeInForeground > 0L) {
                        statsByPkg[stat.packageName] =
                            (statsByPkg[stat.packageName] ?: 0L) + stat.totalTimeInForeground
                    }
                }
            }
            if (stats != null) {
                usageStatsTotalMillis = statsByPkg.values.sum()
            }

            for ((pkg, statsMillis) in statsByPkg) {
                val eventMillis = usageByPkg[pkg] ?: 0L
                val reconciliation = reconcileUsageDuration(eventMillis, statsMillis)
                if (!reconciliation.hourlyDataReliable) {
                    hourlyDataAvailable = false
                }
                usageByPkg[pkg] = reconciliation.totalMillis
            }
            if (usageByPkg.isEmpty() && statsByPkg.isEmpty() && stats != null) {
                hourlyDataAvailable = true
            }
        } catch (_: Exception) {
            return emptyReport()
        }

        val labelCache = mutableMapOf<String, String>()
        fun resolveLabel(pkg: String): String = labelCache.getOrPut(pkg) {
            try {
                val ai = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(ai).toString()
            } catch (_: Exception) {
                pkg
            }
        }

        val appList = (usageByPkg.keys + launchesByPkg.keys)
            .filter { pkg ->
                (usageByPkg[pkg] ?: 0L) >= 1_000L || (launchesByPkg[pkg] ?: 0) > 0
            }
            .map { pkg ->
                UygulamaKullanimIstatistigi(
                    packageName = pkg,
                    appName = resolveLabel(pkg),
                    totalMillis = usageByPkg[pkg] ?: 0L,
                    launchCount = launchesByPkg[pkg] ?: 0
                )
            }
            .sortedByDescending { it.totalMillis }

        val totalMs = appList.sumOf { it.totalMillis }
        val divisor = daysCount.coerceAtLeast(1).toFloat()
        val hourlyPoints = (0..23).map { hour ->
            val avgMinutes = (hourlyMs[hour] / 60_000f) / divisor
            SaatlikKullanimNoktasi(hour = hour, minutes = avgMinutes)
        }

        val appsByHour = (0..23).associateWith { hour ->
            hourlyAppMs[hour].entries
                .filter { it.value >= 1_000L }
                .map { (pkg, ms) ->
                    UygulamaKullanimIstatistigi(
                        packageName = pkg,
                        appName = resolveLabel(pkg),
                        totalMillis = (ms / daysCount.coerceAtLeast(1)),
                        launchCount = 0
                    )
                }
                .sortedByDescending { it.totalMillis }
        }

        return AralikKullanimRaporu(
            totalMillis = totalMs,
            apps = appList,
            hourlyPoints = hourlyPoints,
            appsByHour = appsByHour,
            unlockCount = unlocks,
            hourlyDataAvailable = hourlyDataAvailable,
            eventTotalMillis = eventTotalMillis,
            usageStatsTotalMillis = usageStatsTotalMillis
        )
    }

    private fun accumulateHourly(
        pkg: String,
        startMs: Long,
        endMs: Long,
        zone: ZoneId,
        hourlyMs: LongArray,
        hourlyAppMs: Array<MutableMap<String, Long>>
    ) {
        var cursor = startMs
        while (cursor < endMs) {
            val zdt = Instant.ofEpochMilli(cursor).atZone(zone)
            val hour = zdt.hour
            val nextHourMs = zdt.truncatedTo(ChronoUnit.HOURS).plusHours(1).toInstant().toEpochMilli()
            val sliceEnd = endMs.coerceAtMost(nextHourMs)
            val delta = (sliceEnd - cursor).coerceAtLeast(0L)
            hourlyMs[hour] += delta
            if (delta > 0L) {
                hourlyAppMs[hour][pkg] = (hourlyAppMs[hour][pkg] ?: 0L) + delta
            }
            cursor = sliceEnd
        }
    }

    private fun emptyReport(): AralikKullanimRaporu = AralikKullanimRaporu(
        totalMillis = 0L,
        apps = emptyList(),
        hourlyPoints = (0..23).map { SaatlikKullanimNoktasi(it, 0f) },
        unlockCount = 0,
        hourlyDataAvailable = false
    )

    fun formatDuration(millis: Long): String {
        val totalMinutes = (millis / 60_000L).toInt()
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours > 0 && minutes > 0 -> "${hours}s ${minutes}dk"
            hours > 0 -> "${hours}s"
            totalMinutes > 0 -> "${minutes}dk"
            millis >= 1_000L -> "${(millis / 1000L)}sn"
            else -> "0dk"
        }
    }

    fun formatTurkishDateHeader(date: LocalDate, today: LocalDate = LocalDate.now()): String {
        return when (date) {
            today -> "Bugün"
            today.minusDays(1) -> "Dün"
            else -> {
                val monthTr = when (date.monthValue) {
                    1 -> "OCAK"
                    2 -> "ŞUBAT"
                    3 -> "MART"
                    4 -> "NİSAN"
                    5 -> "MAYIS"
                    6 -> "HAZİRAN"
                    7 -> "TEMMUZ"
                    8 -> "AĞUSTOS"
                    9 -> "EYLÜL"
                    10 -> "EKİM"
                    11 -> "KASIM"
                    else -> "ARALIK"
                }
                "${date.dayOfMonth} $monthTr ${date.year}"
            }
        }
    }
}
