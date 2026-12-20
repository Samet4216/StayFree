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
    private val lastStopTimeByPackage = mutableMapOf<String, Long>()
    private var lastSessionPackage: String? = null

    fun onActivityResumed(packageName: String, className: String?, timestampMillis: Long): Boolean {
        val activeActivities = activeActivitiesByPackage.getOrPut(packageName) { mutableMapOf() }
        val packageWasInactive = activeActivities.isEmpty()
        if (packageWasInactive) packageStartByPackage[packageName] = timestampMillis
        val activityKey = className?.takeIf { it.isNotBlank() } ?: packageName
        activeActivities.putIfAbsent(activityKey, timestampMillis)

        // Real app launch: only when switching from another app / launcher / screen-off,
        // or after the same package was closed for at least 5 seconds.
        // Internal activity transitions inside the same app (e.g. WhatsApp Home -> Chat -> Photo)
        // happen within milliseconds and must NOT inflate the launch counter!
        val lastStop = lastStopTimeByPackage[packageName]
        val isRealLaunch = packageWasInactive && (
            lastSessionPackage != packageName ||
                (lastStop != null && (timestampMillis - lastStop) >= 5_000L)
            )
        lastSessionPackage = packageName
        return isRealLaunch
    }

    fun onLauncherOrExternalBreak() {
        lastSessionPackage = null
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
        lastStopTimeByPackage[packageName] = timestampMillis
        return if (timestampMillis > startedAt) {
            ForegroundUsageInterval(packageName, startedAt, timestampMillis)
        } else {
            null
        }
    }

    fun closeOpenIntervals(timestampMillis: Long): List<ForegroundUsageInterval> {
        val intervals = packageStartByPackage.mapNotNull { (packageName, startedAt) ->
            lastStopTimeByPackage[packageName] = timestampMillis
            if (timestampMillis > startedAt) {
                ForegroundUsageInterval(packageName, startedAt, timestampMillis)
            } else {
                null
            }
        }
        activeActivitiesByPackage.clear()
        packageStartByPackage.clear()
        lastSessionPackage = null
        return intervals
    }
}

object KullanimIstatistikYardimcisi {
    private const val TAG = "KullanimIstatistik"

    private val launcherPackages = setOf(
        "com.google.android.apps.nexuslauncher",
        "com.android.launcher",
        "com.android.launcher3",
        "com.sec.android.app.launcher",
        "com.miui.home",
        "com.huawei.android.launcher",
        "com.oppo.launcher",
        "com.oneplus.launcher"
    )

    private val systemIgnoredPackages = launcherPackages + setOf(
        "android",
        "com.android.systemui",
        "com.google.android.gms",
        "com.google.android.gsf",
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

    data class Past7DaySummary(
        val avgTotalMinutes: Double,
        val avgMinutesByPackage: Map<String, Double>
    )

    fun getPast7DaySummary(context: Context): Past7DaySummary {
        val today = LocalDate.now(ZoneId.systemDefault())
        val report = getUsageReportForRange(context, today.minusDays(7), today.minusDays(1))
        return Past7DaySummary(
            avgTotalMinutes = report.totalMillis / 60_000.0 / 7.0,
            avgMinutesByPackage = report.apps.associate { it.packageName to (it.totalMillis / 60_000.0 / 7.0) }
        )
    }

    /**
     * Proactively saves daily hourly snapshots for the last [daysBack] days while Android
     * still retains granular UsageEvents.
     */
    fun archiveRecentHourlyUsage(context: Context, daysBack: Int = 7) {
        val today = LocalDate.now(ZoneId.systemDefault())
        for (offset in 0 until daysBack.coerceIn(1, 14)) {
            val day = today.minusDays(offset.toLong())
            runCatching {
                getUsageReportForRange(context, day, day)
            }
        }
    }

    /**
     * Fast daily totals for a multi-week date range (used by AnalizEkrani) using a single
     * UsageStats daily bucket query + saved snapshots + today's exact report instead of 38 separate queries.
     */
    fun getDailyTotalMinutesMap(
        context: Context,
        startDate: LocalDate,
        endDate: LocalDate
    ): Map<LocalDate, Int> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyMap()
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val nowMs = System.currentTimeMillis()
        val startMs = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = endDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli().coerceAtMost(nowMs)
        if (endMs <= startMs) return emptyMap()

        val totalsMs = mutableMapOf<LocalDate, Long>()

        // 1. Seed from locally archived daily hourly snapshots (most accurate for past days)
        val archived = runCatching {
            VeriDeposu.getInstance(context).getDailyHourlySnapshotsInRange(startDate, endDate)
        }.getOrDefault(emptyMap())
        for ((iso, snap) in archived) {
            runCatching { LocalDate.parse(iso) }.getOrNull()?.let { d ->
                if (snap.totalMillis > 0L) totalsMs[d] = snap.totalMillis
            }
        }

        // 2. Fill missing historical days from a single INTERVAL_DAILY UsageStats query
        runCatching {
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, endMs).orEmpty()
            val statsByDay = mutableMapOf<LocalDate, Long>()
            for (stat in stats) {
                if (isIgnoredPackage(stat.packageName, context.packageName)) continue
                if (stat.totalTimeInForeground <= 0L) continue
                val midpoint = (stat.firstTimeStamp + stat.lastTimeStamp) / 2L
                val bucketDay = Instant.ofEpochMilli(midpoint).atZone(zone).toLocalDate()
                if (!bucketDay.isBefore(startDate) && !bucketDay.isAfter(endDate)) {
                    statsByDay[bucketDay] = (statsByDay[bucketDay] ?: 0L) + stat.totalTimeInForeground
                }
            }
            for ((day, ms) in statsByDay) {
                if (!totalsMs.containsKey(day) || totalsMs[day] == 0L) {
                    totalsMs[day] = ms
                }
            }
        }

        // 3. Today always uses exact live report (which also archives today's hourly data)
        if (!today.isBefore(startDate) && !today.isAfter(endDate)) {
            val todayRep = getUsageReportForRange(context, today, today)
            totalsMs[today] = todayRep.totalMillis
        }

        return totalsMs.mapValues { (_, ms) -> (ms / 60_000L).toInt() }
    }

    /**
     * Returns past 7 days average daily usage (in minutes) per packageName to calculate Quest Difficulty Multipliers.
     */
    fun getPast7DayAvgMinutesByPackage(context: Context): Map<String, Double> {
        return getPast7DaySummary(context).avgMinutesByPackage
    }

    fun getPast7DayAvgTotalMinutes(context: Context): Double {
        return getPast7DaySummary(context).avgTotalMinutes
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

            var lastUnlockMs = 0L
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                when (event.eventType) {
                    UsageEvents.Event.KEYGUARD_HIDDEN -> {
                        if (event.timeStamp - lastUnlockMs >= 2_000L) {
                            unlocks++
                            lastUnlockMs = event.timeStamp
                        }
                        continue
                    }
                    UsageEvents.Event.SCREEN_NON_INTERACTIVE,
                    UsageEvents.Event.DEVICE_SHUTDOWN -> {
                        foregroundTracker.closeOpenIntervals(event.timeStamp).forEach { interval ->
                            addInterval(interval)
                        }
                        continue
                    }
                }
                val pkg = event.packageName ?: continue
                if (isIgnoredPackage(pkg, context.packageName)) {
                    // Returning to Home launcher or FreeTime ends the current app session
                    // so re-opening WhatsApp afterwards IS counted as a genuine new launch.
                    if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED &&
                        (pkg in launcherPackages || pkg == context.packageName)
                    ) {
                        foregroundTracker.onLauncherOrExternalBreak()
                    }
                    continue
                }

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
                    if (stat.totalTimeInForeground <= 0L) continue
                    // Filter out UTC/boundary-shifted buckets from adjacent days so yesterday's
                    // UsageStats bucket never inflates today's totals!
                    val midpoint = (stat.firstTimeStamp + stat.lastTimeStamp) / 2L
                    if (midpoint !in startMs..endMs) continue
                    statsByPkg[stat.packageName] =
                        (statsByPkg[stat.packageName] ?: 0L) + stat.totalTimeInForeground
                }
            }
            if (stats != null) {
                usageStatsTotalMillis = statsByPkg.values.sum()
                val overallRec = reconcileUsageDuration(eventTotalMillis, usageStatsTotalMillis)
                if (!overallRec.hourlyDataReliable && eventTotalMillis == 0L) {
                    hourlyDataAvailable = false
                }
            }

            for ((pkg, statsMillis) in statsByPkg) {
                val eventMillis = usageByPkg[pkg] ?: 0L
                val reconciliation = reconcileUsageDuration(eventMillis, statsMillis)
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

        // Persist single-day hourly data while Android still has UsageEvents; restore from archive if purged
        val repo = runCatching { VeriDeposu.getInstance(context) }.getOrNull()
        val liveHourlySum = hourlyMs.sum()
        if (startDate == endDate) {
            val dateIso = startDate.toString()
            if (liveHourlySum > 0L) {
                val snapAppsByHour = (0..23).mapNotNull { hour ->
                    val hourApps = hourlyAppMs[hour].entries
                        .filter { it.value >= 1_000L }
                        .sortedByDescending { it.value }
                        .take(10)
                        .map { (pkg, ms) ->
                            SaatlikUygulamaKaydi(
                                packageName = pkg,
                                appName = resolveLabel(pkg),
                                totalMillis = ms
                            )
                        }
                    if (hourApps.isNotEmpty()) hour to hourApps else null
                }.toMap()
                repo?.saveDailyHourlySnapshot(
                    GunlukSaatlikKullanimKaydi(
                        dateIso = dateIso,
                        totalMillis = totalMs.coerceAtLeast(liveHourlySum),
                        hourlyMillis = hourlyMs.toList(),
                        appsByHour = snapAppsByHour,
                        unlockCount = unlocks
                    )
                )
            }
            val archived = repo?.getDailyHourlySnapshot(dateIso)
            if (archived != null && (!hourlyDataAvailable || liveHourlySum == 0L) && archived.hourlyMillis.sum() > liveHourlySum) {
                val restoredPoints = (0..23).map { hour ->
                    val ms = archived.hourlyMillis.getOrElse(hour) { 0L }
                    SaatlikKullanimNoktasi(hour = hour, minutes = ms / 60_000f)
                }
                val restoredAppsByHour = (0..23).associateWith { hour ->
                    archived.appsByHour[hour].orEmpty().map { item ->
                        UygulamaKullanimIstatistigi(
                            packageName = item.packageName,
                            appName = item.appName,
                            totalMillis = item.totalMillis,
                            launchCount = 0
                        )
                    }
                }
                return AralikKullanimRaporu(
                    totalMillis = totalMs.coerceAtLeast(archived.totalMillis),
                    apps = appList,
                    hourlyPoints = restoredPoints,
                    appsByHour = restoredAppsByHour,
                    totalHourlyMillis = (0..23).map { archived.hourlyMillis.getOrElse(it) { 0L } },
                    totalAppsByHour = restoredAppsByHour,
                    unlockCount = if (unlocks > 0) unlocks else archived.unlockCount,
                    hourlyDataAvailable = true,
                    eventTotalMillis = archived.hourlyMillis.sum(),
                    usageStatsTotalMillis = usageStatsTotalMillis
                )
            }
        } else if (!hourlyDataAvailable && repo != null) {
            // Multi-day range: if Android purged older UsageEvents, reconstruct hourly averages from archived days
            val archivedMap = repo.getDailyHourlySnapshotsInRange(startDate, endDate)
            if (archivedMap.isNotEmpty()) {
                val mergedHourlyMs = LongArray(24)
                val mergedHourlyAppMs = Array(24) { mutableMapOf<String, Long>() }
                val mergedAppNames = mutableMapOf<String, String>()
                var archivedSum = 0L
                for (snap in archivedMap.values) {
                    for (h in 0..23) {
                        val ms = snap.hourlyMillis.getOrElse(h) { 0L }
                        mergedHourlyMs[h] += ms
                        archivedSum += ms
                    }
                    for ((h, hourApps) in snap.appsByHour) {
                        if (h in 0..23) {
                            for (a in hourApps) {
                                mergedHourlyAppMs[h][a.packageName] =
                                    (mergedHourlyAppMs[h][a.packageName] ?: 0L) + a.totalMillis
                                mergedAppNames[a.packageName] = a.appName
                            }
                        }
                    }
                }
                if (archivedSum > liveHourlySum) {
                    val coveredDays = archivedMap.size.coerceAtLeast(1)
                    val restoredPoints = (0..23).map { hour ->
                        SaatlikKullanimNoktasi(hour = hour, minutes = (mergedHourlyMs[hour] / 60_000f) / coveredDays.toFloat())
                    }
                    val restoredAppsByHour = (0..23).associateWith { hour ->
                        mergedHourlyAppMs[hour].entries
                            .filter { it.value >= 1_000L }
                            .map { (pkg, ms) ->
                                UygulamaKullanimIstatistigi(
                                    packageName = pkg,
                                    appName = mergedAppNames[pkg] ?: resolveLabel(pkg),
                                    totalMillis = ms / coveredDays,
                                    launchCount = 0
                                )
                            }
                            .sortedByDescending { it.totalMillis }
                    }
                    val restoredTotalAppsByHour = (0..23).associateWith { hour ->
                        mergedHourlyAppMs[hour].entries
                            .filter { it.value >= 1_000L }
                            .map { (pkg, ms) ->
                                UygulamaKullanimIstatistigi(
                                    packageName = pkg,
                                    appName = mergedAppNames[pkg] ?: resolveLabel(pkg),
                                    totalMillis = ms,
                                    launchCount = 0
                                )
                            }
                            .sortedByDescending { it.totalMillis }
                    }
                    return AralikKullanimRaporu(
                        totalMillis = totalMs,
                        apps = appList,
                        hourlyPoints = restoredPoints,
                        appsByHour = restoredAppsByHour,
                        totalHourlyMillis = mergedHourlyMs.toList(),
                        totalAppsByHour = restoredTotalAppsByHour,
                        unlockCount = unlocks,
                        hourlyDataAvailable = archivedMap.size >= daysCount,
                        eventTotalMillis = archivedSum,
                        usageStatsTotalMillis = usageStatsTotalMillis
                    )
                }
            }
        }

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

        val totalAppsByHour = (0..23).associateWith { hour ->
            hourlyAppMs[hour].entries
                .filter { it.value >= 1_000L }
                .map { (pkg, ms) ->
                    UygulamaKullanimIstatistigi(
                        packageName = pkg,
                        appName = resolveLabel(pkg),
                        totalMillis = ms,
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
            totalHourlyMillis = hourlyMs.toList(),
            totalAppsByHour = totalAppsByHour,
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
