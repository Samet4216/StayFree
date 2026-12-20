package com.freetime.app.servis

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.freetime.app.veri.VeriDeposu
import com.freetime.app.veri.KuralDegerlendirici
import com.freetime.app.veri.KuralModu
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.arayuz.engel.EngelEkraniAktivitesi
import com.freetime.app.veri.GorevTuru
import com.freetime.app.veri.EngelAksiyonu
import com.freetime.app.veri.GunVerimlilikSonucu
import com.freetime.app.veri.VerimlilikMotoru
import com.freetime.app.veri.YedeklemeYardimcisi
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import java.util.concurrent.Executors

class ErisilebilirlikServisi : AccessibilityService() {

    private var currentForegroundPkg: String? = null
    private var currentSessionStartMs: Long = 0L
    private var lastContentEventMs: Long = 0L

    companion object {
        @Volatile
        var suppressIncognitoUntilMs: Long = 0L

        @Volatile
        var activeBlockTargetKey: String? = null
    }

    @Volatile
    private var cachedUsageMap: Map<String, Int> = emptyMap()
    private var lastUsageRefreshMs: Long = 0L

    // Real-time Chrome domain usage tracker
    private var activeDomain: String? = null
    private var activeDomainStartMs: Long = 0L
    private var lastChromeUrl: String? = null

    private val warned80PercentKeys = mutableSetOf<String>()
    private val warnedEmergencySoonKeys = mutableSetOf<String>()
    private val notifiedExpiredUnlockKeys = mutableSetOf<String>()
    private var lastEveningNotifyIso: String? = null
    private var lastHourlyArchiveMs: Long = 0L
    @Volatile
    private var scoreSnapshotInProgressFor: String? = null

    // Dedicated single background thread so UsageStats never blocks UI or scrolling
    private val bgExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val monitorRunnable = object : Runnable {
        override fun run() {
            runPeriodicCheck()
            mainHandler.postDelayed(this, 15_000L)
        }
    }

    private val chromePackages = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary"
    )

    private val ignoredPackages = setOf(
        "com.freetime.app",
        "com.android.systemui",
        "com.google.android.inputmethod.latin",
        "com.samsung.android.honeyboard"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        BildirimYardimcisi.ensureChannel(this)
        refreshUsageAsync()
        mainHandler.removeCallbacks(monitorRunnable)
        mainHandler.postDelayed(monitorRunnable, 15_000L)
    }

    override fun onDestroy() {
        flushActiveDomain(System.currentTimeMillis())
        mainHandler.removeCallbacks(monitorRunnable)
        bgExecutor.shutdownNow()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg in ignoredPackages) return

        val now = System.currentTimeMillis()
        val isWindowChange = event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED

        // Throttle high-frequency TYPE_WINDOW_CONTENT_CHANGED events to prevent lag during scrolling
        // Do NOT update lastContentEventMs on window state changes so the immediate post-navigation
        // content event (e.g., Chrome URL bar or YouTube Shorts loading) is never dropped.
        if (!isWindowChange) {
            if ((now - lastContentEventMs) < 450L) {
                return
            }
            lastContentEventMs = now
        }

        if (pkg != currentForegroundPkg) {
            if (currentForegroundPkg in chromePackages && pkg !in chromePackages) {
                flushActiveDomain(now)
                lastChromeUrl = null
            }
            currentForegroundPkg = pkg
            currentSessionStartMs = now
        }

        if (now - lastUsageRefreshMs > 30_000L) {
            lastUsageRefreshMs = now
            refreshUsageAsync()
        }

        val root = rootInActiveWindow
        var chromeUrl: String? = null
        var isIncognito = false
        var inAppFeature: KuralHedefTuru? = null

        try {
            if (pkg in chromePackages && root != null) {
                val isOverflowMenuOpen = isChromeOverflowMenuOpen(root, pkg)
                if (!isOverflowMenuOpen) {
                    chromeUrl = extractChromeUrl(root, pkg)
                    if (chromeUrl != null) {
                        lastChromeUrl = chromeUrl
                    }
                    isIncognito = if (now < suppressIncognitoUntilMs) {
                        false
                    } else {
                        detectActualIncognitoPage(root, pkg)
                    }

                    val domain = if (!isIncognito) extractCleanDomain(chromeUrl) else null
                    trackChromeDomain(domain, now)
                }
            } else if (pkg == "com.google.android.youtube" && root != null) {
                if (detectYouTubeShorts(root)) {
                    inAppFeature = KuralHedefTuru.IN_APP_SHORTS
                }
            } else if (pkg == "com.instagram.android" && root != null) {
                inAppFeature = detectInstagramFeed(root)
            } else if ((pkg == "com.facebook.katana" || pkg == "com.facebook.lite") && root != null) {
                if (detectFacebookReels(root, pkg)) {
                    inAppFeature = KuralHedefTuru.IN_APP_FB_REELS
                }
            } else if (pkg == "com.snapchat.android" && root != null) {
                if (detectSnapchatSpotlight(root)) {
                    inAppFeature = KuralHedefTuru.IN_APP_SNAP_SPOTLIGHT
                }
            } else if (pkg == "com.twitter.android" && root != null) {
                if (detectXForYou(root)) {
                    inAppFeature = KuralHedefTuru.IN_APP_X_FOR_YOU
                }
            }
        } finally {
            recycleNode(root)
        }

        evaluateAndEnforce(
            pkg = pkg,
            chromeUrl = chromeUrl,
            isIncognito = isIncognito,
            inAppFeature = inAppFeature,
            now = now
        )
    }

    private fun refreshUsageAsync() {
        bgExecutor.execute {
            runCatching {
                cachedUsageMap = KullanimIstatistikYardimcisi.getTodayAppUsageMinutes(this)
            }
        }
    }

    private fun runPeriodicCheck() {
        val now = System.currentTimeMillis()
        saveDailyScoreSnapshotIfNeeded(now)

        val repo = VeriDeposu.getInstance(this)
        val state = repo.currentState
        val todayIso = LocalDate.now().toString()

        // Periodically archive hourly UsageEvents (every 30 min) before Android purges them
        if (now - lastHourlyArchiveMs >= 30 * 60_000L) {
            lastHourlyArchiveMs = now
            bgExecutor.execute {
                runCatching { KullanimIstatistikYardimcisi.archiveRecentHourlyUsage(this, daysBack = 7) }
            }
        }

        // Prune old warning sets so they never grow unbounded over days
        if (warned80PercentKeys.size > 60) {
            warned80PercentKeys.retainAll { it.startsWith("$todayIso:") }
        }
        if (warnedEmergencySoonKeys.size > 60) {
            warnedEmergencySoonKeys.clear()
        }
        if (notifiedExpiredUnlockKeys.size > 60) {
            notifiedExpiredUnlockKeys.clear()
        }

        // Aksam 21:00 yoklama ve gunluk verimlilik bildirimi (gunde 1 kez, ekran/uygulama durumundan bagimsiz)
        if (LocalTime.now().hour >= VerimlilikMotoru.REVEAL_HOUR && lastEveningNotifyIso != todayIso) {
            lastEveningNotifyIso = todayIso
            val pendingManual = state.quests.count {
                it.dateIso == todayIso && it.type == GorevTuru.CUSTOM_TASK && it.manualAnswer == null && !it.manualCompleted
            }
            BildirimYardimcisi.notifyEveningCheckIn(this, pendingManual)
            val todayLaterCount = state.laterBox.count { it.dateIso == todayIso }
            if (todayLaterCount > 0) {
                BildirimYardimcisi.notifyLaterBoxEveningReview(this, todayLaterCount)
            }
            bgExecutor.execute {
                runCatching { YedeklemeYardimcisi.runDailyAutoPackageIfNeeded(this, repo) }
            }
        }

        // Her Pazar 23:00'te bu haftanin ozetini sessizce haftalik raporlara arsivle
        val nowTime = LocalTime.now()
        val todayDate = LocalDate.now()
        if (todayDate.dayOfWeek == java.time.DayOfWeek.SUNDAY && nowTime.hour >= 23) {
            val weekStart = todayDate.minusDays(6)
            val weekStartIso = weekStart.toString()
            if (state.weeklyReports.none { it.weekStartIso == weekStartIso }) {
                bgExecutor.execute {
                    runCatching {
                        val rep = KullanimIstatistikYardimcisi.getUsageReportForRange(this, weekStart, todayDate)
                        val totalMin = (rep.totalMillis / 60_000L).toInt()
                        if (totalMin > 0) {
                            repo.saveWeeklyReport(
                                com.freetime.app.veri.HaftalikRaporKaydi(
                                    weekStartIso = weekStartIso,
                                    weekEndIso = todayDate.toString(),
                                    totalMinutes = totalMin,
                                    dailyAvgMinutes = totalMin / 7,
                                    topApps = rep.apps.take(15).map {
                                        com.freetime.app.veri.HaftalikUygulamaOzeti(
                                            packageName = it.packageName,
                                            appName = it.appName,
                                            totalMinutes = (it.totalMillis / 60_000L).toInt()
                                        )
                                    }
                                )
                            )
                        }
                    }
                }
            }
        }

        // Acil durum uyarilari (bitmek uzere & suresi doldu)
        for (unlock in state.temporaryUnlocks) {
            val remaining = unlock.expiresAtMillis - now
            val warnKey = "${unlock.targetKey}_${unlock.expiresAtMillis}"
            val targetName = unlock.targetKey.substringAfter(':')
            if (remaining in 1..60_000L && warnedEmergencySoonKeys.add(warnKey)) {
                BildirimYardimcisi.notifyEmergencyExpiringSoon(this, targetName)
            } else if (remaining <= 0L && remaining > -60_000L && notifiedExpiredUnlockKeys.add(warnKey)) {
                BildirimYardimcisi.notifyEmergencyExpired(this, targetName)
            }
        }

        val pm = getSystemService(POWER_SERVICE) as? PowerManager
        if (pm != null && !pm.isInteractive) {
            flushActiveDomain(now)
            return
        }

        val pkg = currentForegroundPkg ?: return
        if (pkg in ignoredPackages) return

        if (pkg in chromePackages && activeDomain != null) {
            val elapsed = now - activeDomainStartMs
            if (elapsed >= 15_000L) {
                repo.recordWebsiteUsage(todayIso, activeDomain!!, elapsed)
                activeDomainStartMs = now
            }
        }

        refreshUsageAsync()

        if (state.settings.warnAt80Percent) {
            val appRule = state.rules.find {
                it.enabled && it.targetType == KuralHedefTuru.APP &&
                    it.targetValue == pkg && it.mode == KuralModu.DAILY_LIMIT
            }
            if (appRule != null && appRule.dailyLimitMinutes >= 5) {
                val usedMin = cachedUsageMap[pkg] ?: 0
                val threshold = (appRule.dailyLimitMinutes * 0.8).toInt().coerceAtLeast(1)
                val warnKey = "$todayIso:$pkg"
                if (usedMin in threshold until appRule.dailyLimitMinutes && warned80PercentKeys.add(warnKey)) {
                    val left = (appRule.dailyLimitMinutes - usedMin).coerceAtLeast(1)
                    BildirimYardimcisi.notify80PercentWarning(this, appRule.displayName, left)
                }
            }
        }

        val root = if (pkg in chromePackages) rootInActiveWindow else null
        val isIncognito: Boolean
        val chromeUrl: String?
        try {
            isIncognito = root != null &&
                now >= suppressIncognitoUntilMs &&
                !isChromeOverflowMenuOpen(root, pkg) &&
                detectActualIncognitoPage(root, pkg)
            chromeUrl = if (pkg in chromePackages) {
                root?.let { extractChromeUrl(it, pkg) }?.also { lastChromeUrl = it } ?: lastChromeUrl
            } else null
        } finally {
            recycleNode(root)
        }

        evaluateAndEnforce(
            pkg = pkg,
            chromeUrl = chromeUrl,
            isIncognito = isIncognito,
            inAppFeature = null,
            now = now
        )
    }

    private fun saveDailyScoreSnapshotIfNeeded(nowMillis: Long) {
        val now = java.time.Instant.ofEpochMilli(nowMillis).atZone(java.time.ZoneId.systemDefault())
        if (now.hour < VerimlilikMotoru.REVEAL_HOUR) return
        val today = now.toLocalDate()
        val dateIso = today.toString()
        if (!IzinYardimcisi.getStatus(this).allCoreGranted) return
        val repo = VeriDeposu.getInstance(this)
        if (repo.currentState.dailyScoreSnapshots.any { it.dateIso == dateIso }) return
        synchronized(this) {
            if (scoreSnapshotInProgressFor == dateIso) return
            scoreSnapshotInProgressFor = dateIso
        }

        bgExecutor.execute {
            var saved = false
            try {
                val report = KullanimIstatistikYardimcisi.getUsageReportForRange(this, today, today)
                val events = repo.getTodayEvents(nowMillis)
                if (!report.hourlyDataAvailable && report.totalMillis == 0L && events.isEmpty()) return@execute
                val usageByPackage = report.apps.associate {
                    it.packageName to (it.totalMillis / 60_000L).toInt()
                }
                val launchesByPackage = report.apps.associate { it.packageName to it.launchCount }
                repo.finalizeDailyQuests(
                    dateIso,
                    usageByPackage,
                    (report.totalMillis / 60_000L).toInt(),
                    launchesByPackage
                )
                val past7DaySummary = KullanimIstatistikYardimcisi.getPast7DaySummary(this)
                val state = repo.currentState
                val summary = VerimlilikMotoru.evaluate(
                    state = state,
                    todayIso = dateIso,
                    todayUsageMinutesByPkg = usageByPackage,
                    todayTotalMinutes = (report.totalMillis / 60_000L).toInt(),
                    past7DayAvgTotalMinutes = past7DaySummary.avgTotalMinutes,
                    todayResistedCount = events.count { it.actionTaken == EngelAksiyonu.EXITED },
                    todayEmergencyCount = events.count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED },
                    todayUnlocks = report.unlockCount,
                    allPermissionsGranted = IzinYardimcisi.getStatus(this).allCoreGranted,
                    past7DayAvgByPkg = past7DaySummary.avgMinutesByPackage,
                    appLabelsByPkg = report.apps.associate { it.packageName to it.appName },
                    todayHourlyPoints = report.hourlyPoints,
                    todayLaunchesByPkg = report.apps.associate { it.packageName to it.launchCount },
                    todayHourlyDataAvailable = report.hourlyDataAvailable,
                    currentHour = now.hour,
                    currentMinute = now.minute
                )
                repo.saveDailyScoreSnapshotIfAbsent(
                    dateIso,
                    GunVerimlilikSonucu(summary.efficiencyScore, summary.efficiencyLabel, summary.breakdown)
                )
                repo.recordUnlockedBadges(summary.badges.filter { it.unlocked }.map { it.id })
                saved = true
            } catch (error: Exception) {
                Log.e("ErisilebilirlikServisi", "Failed to save daily score snapshot for $dateIso", error)
            } finally {
                synchronized(this) {
                    if (!saved && scoreSnapshotInProgressFor == dateIso) {
                        scoreSnapshotInProgressFor = null
                    }
                }
            }
        }
    }

    private fun evaluateAndEnforce(
        pkg: String,
        chromeUrl: String?,
        isIncognito: Boolean,
        inAppFeature: KuralHedefTuru?,
        now: Long
    ) {
        val sessionMinutes = ((now - currentSessionStartMs) / 60_000L).toInt()
        val repo = VeriDeposu.getInstance(this)
        val decision = KuralDegerlendirici.evaluate(
            input = KuralDegerlendirici.ContextInput(
                packageName = pkg,
                chromeUrl = chromeUrl,
                isIncognito = isIncognito,
                inAppFeature = inAppFeature,
                nowMillis = now,
                todayAppUsageMinutes = cachedUsageMap,
                currentSessionMinutes = sessionMinutes
            ),
            state = repo.currentState
        ) ?: return

        if (activeBlockTargetKey == decision.targetKey) return

        when (decision.targetType) {
            KuralHedefTuru.IN_APP_SHORTS,
            KuralHedefTuru.IN_APP_REELS,
            KuralHedefTuru.IN_APP_EXPLORE,
            KuralHedefTuru.IN_APP_FB_REELS,
            KuralHedefTuru.IN_APP_SNAP_SPOTLIGHT,
            KuralHedefTuru.IN_APP_X_FOR_YOU -> performGlobalAction(GLOBAL_ACTION_BACK)
            KuralHedefTuru.INCOGNITO -> {
                // Layer 1: Close via Chrome's official notification PendingIntent if active
                val closedByNotif = GizliSekmeBildirimDinleyici.closeAllChromeIncognitoTabs()
                // Layer 2: If Chrome notifications are disabled (Android 13-16 default!), directly close
                // the incognito tab via Chrome's UI BEFORE launching EngelEkraniAktivitesi so we don't steal focus!
                if (!closedByNotif) {
                    activeBlockTargetKey = decision.targetKey
                    val startedClosing = tryCloseIncognitoTabViaAccessibility(pkg) {
                        EngelEkraniAktivitesi.launch(this, decision)
                    }
                    if (startedClosing) {
                        mainHandler.postDelayed({ GizliSekmeBildirimDinleyici.closeAllChromeIncognitoTabs() }, 500L)
                        return
                    }
                    activeBlockTargetKey = null
                }
                mainHandler.postDelayed({ GizliSekmeBildirimDinleyici.closeAllChromeIncognitoTabs() }, 450L)
            }
            else -> Unit
        }

        EngelEkraniAktivitesi.launch(this, decision)
    }

    /**
     * Layer 2 Accessibility fallback: When Chrome notifications are disabled on Android 13-16,
     * opens Chrome's tab switcher and clicks the incognito tab's close (X) button before showing the overlay.
     */
    private fun tryCloseIncognitoTabViaAccessibility(
        chromePkg: String,
        onComplete: () -> Unit
    ): Boolean {
        val root = rootInActiveWindow ?: return false
        return try {
            val clicked = performClickByViewId(root, "$chromePkg:id/tab_switcher_button")
            if (clicked) {
                suppressIncognitoUntilMs = System.currentTimeMillis() + 2_500L
                mainHandler.postDelayed({
                    val swRoot = rootInActiveWindow
                    if (swRoot != null) {
                        try {
                            val closed = performClickByViewId(swRoot, "$chromePkg:id/action_button")
                            if (!closed) {
                                clickNodeByDescContains(
                                    swRoot,
                                    listOf("sekmeyi kapat", "close", "gizli sekme", "kapat")
                                )
                            }
                        } finally {
                            recycleNode(swRoot)
                        }
                    }
                    mainHandler.postDelayed(onComplete, 140L)
                }, 220L)
            }
            clicked
        } finally {
            recycleNode(root)
        }
    }

    private fun clickNodeByDescContains(
        node: AccessibilityNodeInfo?,
        keywords: List<String>,
        depth: Int = 6
    ): Boolean {
        if (node == null || depth < 0) return false
        val desc = node.contentDescription?.toString()?.lowercase(Locale.ROOT).orEmpty()
        if (node.isClickable && keywords.any { desc.contains(it) }) {
            return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val clicked = try {
                clickNodeByDescContains(child, keywords, depth - 1)
            } finally {
                recycleNode(child)
            }
            if (clicked) return true
        }
        return false
    }

    private inline fun <T> withNodeResults(
        nodes: List<AccessibilityNodeInfo>?,
        action: (List<AccessibilityNodeInfo>) -> T
    ): T {
        try {
            return action(nodes.orEmpty())
        } finally {
            nodes?.forEach(::recycleNode)
        }
    }

    @Suppress("DEPRECATION")
    private fun recycleNode(node: AccessibilityNodeInfo?) {
        if (node != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            node.recycle()
        }
    }

    private fun hasViewId(root: AccessibilityNodeInfo, viewId: String): Boolean =
        withNodeResults(root.findAccessibilityNodeInfosByViewId(viewId)) { it.isNotEmpty() }

    private fun hasText(root: AccessibilityNodeInfo, text: String): Boolean =
        withNodeResults(root.findAccessibilityNodeInfosByText(text)) { it.isNotEmpty() }

    private fun readTextByViewId(root: AccessibilityNodeInfo, viewId: String): String? =
        withNodeResults(root.findAccessibilityNodeInfosByViewId(viewId)) { nodes ->
            nodes.firstOrNull()?.text?.toString()?.takeIf { it.isNotBlank() }
        }

    private fun performClickByViewId(root: AccessibilityNodeInfo, viewId: String): Boolean =
        withNodeResults(root.findAccessibilityNodeInfosByViewId(viewId)) { nodes ->
            nodes.firstOrNull { it.isClickable }
                ?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
        }

    private fun trackChromeDomain(domain: String?, now: Long) {
        if (domain == activeDomain) {
            if (domain != null && (now - activeDomainStartMs) >= 30_000L) {
                VeriDeposu.getInstance(this)
                    .recordWebsiteUsage(LocalDate.now().toString(), domain, now - activeDomainStartMs)
                activeDomainStartMs = now
            }
            return
        }
        flushActiveDomain(now)
        activeDomain = domain
        activeDomainStartMs = now
    }

    private fun flushActiveDomain(now: Long) {
        val domain = activeDomain ?: return
        val delta = now - activeDomainStartMs
        if (delta >= 2_000L) {
            VeriDeposu.getInstance(this)
                .recordWebsiteUsage(LocalDate.now().toString(), domain, delta)
        }
        activeDomain = null
        activeDomainStartMs = 0L
    }

    override fun onInterrupt() {
        flushActiveDomain(System.currentTimeMillis())
    }

    private fun extractChromeUrl(root: AccessibilityNodeInfo, chromePkg: String): String? {
        return readTextByViewId(root, "$chromePkg:id/url_bar")
    }

    private fun extractCleanDomain(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim()?.lowercase(Locale.ROOT) ?: return null
        if (trimmed.isBlank() || trimmed.contains(" ") || !trimmed.contains(".")) return null
        if (trimmed.startsWith("chrome://") || trimmed.startsWith("about:")) return null
        val host = trimmed
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .removePrefix("m.")
            .substringBefore("/")
            .substringBefore("?")
            .substringBefore(":")
        return if (host.length in 3..80 && host.contains(".")) host else null
    }

    /**
     * Detects when Chrome's 3-dot overflow menu is currently open so menu items like
     * "Yeni Gizli sekme" NEVER cause a false positive block!
     */
    private fun isChromeOverflowMenuOpen(root: AccessibilityNodeInfo, chromePkg: String): Boolean {
        val menuIds = listOf(
            "$chromePkg:id/app_menu_list",
            "$chromePkg:id/menu_item_text",
            "$chromePkg:id/new_incognito_tab_menu_id"
        )
        if (menuIds.any { hasViewId(root, it) }) {
            return true
        }
        // Also if root is a popup menu list without url_bar
        val hasUrlBar = hasViewId(root, "$chromePkg:id/url_bar")
        if (!hasUrlBar) {
            if (hasText(root, "Yeni Gizli sekme") || hasText(root, "New Incognito tab")) {
                return true
            }
        }
        return false
    }

    /**
     * Fast O(1) resource-ID based detection of an ACTUAL open Chrome Incognito tab.
     * Avoids slow recursive tree walks and avoids menu-text false positives.
     */
    private fun detectActualIncognitoPage(root: AccessibilityNodeInfo, chromePkg: String): Boolean {
        val strictIncognitoIds = listOf(
            "$chromePkg:id/incognito_badge",
            "$chromePkg:id/new_tab_incognito_title",
            "$chromePkg:id/incognito_ntp_scrollview",
            "$chromePkg:id/incognito_ntp_container",
            "$chromePkg:id/incognito_indicator"
        )
        for (id in strictIncognitoIds) {
            if (hasViewId(root, id)) return true
        }

        // Exact full-sentence Incognito New Tab Page header check (never matches menu labels!)
        val ntpPhrases = listOf(
            "Gizli moda geçtiniz",
            "You’ve gone incognito",
            "You've gone incognito"
        )
        for (phrase in ntpPhrases) {
            if (hasText(root, phrase)) return true
        }
        return false
    }

    private fun detectYouTubeShorts(root: AccessibilityNodeInfo): Boolean {
        val shortsIds = listOf(
            "com.google.android.youtube:id/reel_recycler",
            "com.google.android.youtube:id/reel_watch_fragment_root",
            "com.google.android.youtube:id/reel_player_page_container"
        )
        return shortsIds.any { id -> hasViewId(root, id) }
    }

    private fun detectInstagramFeed(root: AccessibilityNodeInfo): KuralHedefTuru? {
        val reelsIds = listOf(
            "com.instagram.android:id/clips_viewer_view_pager",
            "com.instagram.android:id/clips_video_container"
        )
        if (reelsIds.any { hasViewId(root, it) }) {
            return KuralHedefTuru.IN_APP_REELS
        }
        val exploreIds = listOf(
            "com.instagram.android:id/action_bar_search_edit_text"
        )
        if (exploreIds.any { hasViewId(root, it) }) {
            return KuralHedefTuru.IN_APP_EXPLORE
        }
        return null
    }

    private fun detectFacebookReels(root: AccessibilityNodeInfo, fbPkg: String): Boolean {
        val fbReelsIds = listOf(
            "$fbPkg:id/fb_shorts_viewer_container",
            "$fbPkg:id/reels_viewer_container",
            "$fbPkg:id/fb_shorts_video_view",
            "$fbPkg:id/reels_tab_container"
        )
        if (fbReelsIds.any { hasViewId(root, it) }) {
            return true
        }
        // Check active Reels full-screen player indicators
        if (hasText(root, "Reels")) {
            val hasCreateOrShare = hasText(root, "Reel oluştur") ||
                hasText(root, "Create reel") ||
                hasSelectedNodeWithText(root, listOf("reels"))
            if (hasCreateOrShare) return true
        }
        return false
    }

    private fun detectSnapchatSpotlight(root: AccessibilityNodeInfo): Boolean {
        val snapIds = listOf(
            "com.snapchat.android:id/spotlight_feed_container",
            "com.snapchat.android:id/spotlight_opera_view",
            "com.snapchat.android:id/spotlight_page_container"
        )
        if (snapIds.any { hasViewId(root, it) }) {
            return true
        }
        return hasSelectedNodeWithText(root, listOf("spotlight", "öne çıkanlar"))
    }

    private fun detectXForYou(root: AccessibilityNodeInfo): Boolean {
        // Detects when X (Twitter) home timeline is on the "Sana özel" / "For you" algorithmic tab
        return hasSelectedNodeWithText(root, listOf("sana özel", "for you"))
    }

    private fun hasSelectedNodeWithText(
        node: AccessibilityNodeInfo?,
        targets: List<String>,
        depth: Int = 7
    ): Boolean {
        if (node == null || depth < 0) return false
        val txt = node.text?.toString()?.trim()?.lowercase(Locale.ROOT).orEmpty()
        val desc = node.contentDescription?.toString()?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (node.isSelected && targets.any { t -> txt == t || desc == t || desc.startsWith("$t,") }) {
            return true
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val selected = try {
                hasSelectedNodeWithText(child, targets, depth - 1)
            } finally {
                recycleNode(child)
            }
            if (selected) return true
        }
        return false
    }
}
