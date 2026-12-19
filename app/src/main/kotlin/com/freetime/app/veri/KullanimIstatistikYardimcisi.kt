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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object KullanimIstatistikYardimcisi {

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

        try {
            val events = usm.queryEvents(startMs, endMs)
            val event = UsageEvents.Event()
            val activeStartByPkg = mutableMapOf<String, Long>()

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val pkg = event.packageName ?: continue
                if (isIgnoredPackage(pkg, context.packageName)) continue

                when (event.eventType) {
                    UsageEvents.Event.KEYGUARD_HIDDEN -> unlocks++
                    UsageEvents.Event.ACTIVITY_RESUMED -> {
                        activeStartByPkg[pkg] = event.timeStamp
                        launchesByPkg[pkg] = (launchesByPkg[pkg] ?: 0) + 1
                    }
                    UsageEvents.Event.ACTIVITY_PAUSED,
                    UsageEvents.Event.ACTIVITY_STOPPED -> {
                        val started = activeStartByPkg.remove(pkg)
                        if (started != null && event.timeStamp > started) {
                            val dur = (event.timeStamp - started).coerceAtMost(4 * 3600_000L)
                            usageByPkg[pkg] = (usageByPkg[pkg] ?: 0L) + dur
                            accumulateHourly(pkg, started, started + dur, zone, hourlyMs, hourlyAppMs)
                        }
                    }
                }
            }
            for ((pkg, started) in activeStartByPkg) {
                if (endMs > started) {
                    val dur = (endMs - started).coerceAtMost(2 * 3600_000L)
                    usageByPkg[pkg] = (usageByPkg[pkg] ?: 0L) + dur
                    accumulateHourly(pkg, started, started + dur, zone, hourlyMs, hourlyAppMs)
                }
            }

            // Fallback to aggregated queryUsageStats if UsageEvents retention expired (e.g. >10 days ago)
            if (usageByPkg.isEmpty() || daysCount > 7) {
                val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, endMs)
                if (!stats.isNullOrEmpty() && usageByPkg.isEmpty()) {
                    for (stat in stats) {
                        if (isIgnoredPackage(stat.packageName, context.packageName)) continue
                        if (stat.totalTimeInForeground > 0L) {
                            usageByPkg[stat.packageName] =
                                (usageByPkg[stat.packageName] ?: 0L) + stat.totalTimeInForeground
                        }
                    }
                }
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
                pkg.substringAfterLast('.')
            }
        }

        val appList = usageByPkg.entries
            .filter { it.value >= 1_000L }
            .map { (pkg, ms) ->
                UygulamaKullanimIstatistigi(
                    packageName = pkg,
                    appName = resolveLabel(pkg),
                    totalMillis = ms,
                    launchCount = launchesByPkg[pkg] ?: 0
                )
            }
            .sortedByDescending { it.totalMillis }

        val totalMs = appList.sumOf { it.totalMillis }
        val divisor = daysCount.coerceAtLeast(1).toFloat()
        val hourlyPoints = (0..23).map { hour ->
            val avgMinutes = (hourlyMs[hour] / 60_000f) / divisor
            SaatlikKullanimNoktasi(hour = hour, minutes = avgMinutes.coerceAtMost(60f))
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
            unlockCount = unlocks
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
        unlockCount = 0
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
