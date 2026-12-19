package com.freetime.app.servis

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.freetime.app.veri.VeriDeposu
import com.freetime.app.veri.KuralDegerlendirici
import com.freetime.app.veri.KuralModu
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.arayuz.engel.EngelEkraniAktivitesi
import com.freetime.app.veri.GorevTuru
import com.freetime.app.veri.VerimlilikMotoru
import com.freetime.app.veri.YedeklemeYardimcisi
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.Executors

class ErisilebilirlikServisi : AccessibilityService() {

    private var currentForegroundPkg: String? = null
    private var currentSessionStartMs: Long = 0L
    private var lastTriggerKey: String? = null
    private var lastTriggerMs: Long = 0L
    private var lastContentEventMs: Long = 0L

    companion object {
        @Volatile
        var suppressIncognitoUntilMs: Long = 0L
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
    private var lastEveningNotifyIso: String? = null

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
        if (!isWindowChange && (now - lastContentEventMs) < 450L) {
            return
        }
        lastContentEventMs = now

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

        if (pkg in chromePackages && root != null) {
            // CRITICAL FIX: Never treat Chrome's 3-dot overflow menu ("Yeni Gizli sekme") as an open incognito tab!
            val isOverflowMenuOpen = isChromeOverflowMenuOpen(root)
            if (!isOverflowMenuOpen) {
                chromeUrl = extractChromeUrl(root)
                if (chromeUrl != null) {
                    lastChromeUrl = chromeUrl
                }
                isIncognito = if (now < suppressIncognitoUntilMs) {
                    false
                } else {
                    detectActualIncognitoPage(root)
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
            if (detectFacebookReels(root)) {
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
        val pm = getSystemService(POWER_SERVICE) as? PowerManager
        if (pm != null && !pm.isInteractive) {
            flushActiveDomain(System.currentTimeMillis())
            return
        }

        val pkg = currentForegroundPkg ?: return
        if (pkg in ignoredPackages) return

        val now = System.currentTimeMillis()
        val repo = VeriDeposu.getInstance(this)
        val state = repo.currentState

        // Aksam 21:00 yoklama ve gunluk verimlilik bildirimi (gunde 1 kez)
        val todayIso = LocalDate.now().toString()
        if (LocalTime.now().hour >= VerimlilikMotoru.REVEAL_HOUR && lastEveningNotifyIso != todayIso) {
            lastEveningNotifyIso = todayIso
            val pendingManual = state.quests.count {
                it.dateIso == todayIso && it.type == GorevTuru.CUSTOM_TASK && it.manualAnswer == null && !it.manualCompleted
            }
            BildirimYardimcisi.notifyEveningCheckIn(this, pendingManual)
            bgExecutor.execute {
                runCatching { YedeklemeYardimcisi.runDailyAutoPackageIfNeeded(this, repo) }
            }
        }

        if (pkg in chromePackages && activeDomain != null) {
            val elapsed = now - activeDomainStartMs
            if (elapsed >= 15_000L) {
                repo.recordWebsiteUsage(LocalDate.now().toString(), activeDomain!!, elapsed)
                activeDomainStartMs = now
            }
        }

        refreshUsageAsync()

        for (unlock in state.temporaryUnlocks) {
            val remaining = unlock.expiresAtMillis - now
            val warnKey = "${unlock.targetKey}_${unlock.expiresAtMillis}"
            if (remaining in 1..60_000L && warnedEmergencySoonKeys.add(warnKey)) {
                val targetName = unlock.targetKey.substringAfter(':').substringAfterLast('.')
                BildirimYardimcisi.notifyEmergencyExpiringSoon(this, targetName)
            }
        }

        if (state.settings.warnAt80Percent) {
            val todayIso = LocalDate.now().toString()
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

        evaluateAndEnforce(
            pkg = pkg,
            chromeUrl = if (pkg in chromePackages) lastChromeUrl else null,
            isIncognito = false,
            inAppFeature = null,
            now = now
        )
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

        if (decision.targetKey == lastTriggerKey && (now - lastTriggerMs) < 2_500L) {
            return
        }
        lastTriggerKey = decision.targetKey
        lastTriggerMs = now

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
                // Layer 2: If Chrome notifications are disabled (Android 13-16 default!), directly close the incognito tab via Chrome's UI!
                if (!closedByNotif) {
                    tryCloseIncognitoTabViaAccessibility()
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
    private fun tryCloseIncognitoTabViaAccessibility() {
        val root = rootInActiveWindow ?: return
        val tabSwitcher = root.findAccessibilityNodeInfosByViewId("com.android.chrome:id/tab_switcher_button")
            ?.firstOrNull()
        if (tabSwitcher != null && tabSwitcher.isClickable) {
            suppressIncognitoUntilMs = System.currentTimeMillis() + 2_000L
            tabSwitcher.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            mainHandler.postDelayed({
                val swRoot = rootInActiveWindow ?: return@postDelayed
                // Click close button on incognito tab card ("Sekmeyi kapat" / "Close" / action_button)
                val closeBtn = swRoot.findAccessibilityNodeInfosByViewId("com.android.chrome:id/action_button")
                    ?.firstOrNull { it.isClickable }
                    ?: findNodeByDescContains(swRoot, listOf("sekmeyi kapat", "close", "gizli sekme", "kapat"))
                closeBtn?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }, 220L)
        }
    }

    private fun findNodeByDescContains(
        node: AccessibilityNodeInfo?,
        keywords: List<String>,
        depth: Int = 6
    ): AccessibilityNodeInfo? {
        if (node == null || depth < 0) return null
        val desc = node.contentDescription?.toString()?.lowercase().orEmpty()
        if (node.isClickable && keywords.any { desc.contains(it) }) return node
        for (i in 0 until node.childCount) {
            findNodeByDescContains(node.getChild(i), keywords, depth - 1)?.let { return it }
        }
        return null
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

    private fun extractChromeUrl(root: AccessibilityNodeInfo): String? {
        val urlNodes = root.findAccessibilityNodeInfosByViewId("com.android.chrome:id/url_bar")
        val text = urlNodes?.firstOrNull()?.text?.toString()
        if (!text.isNullOrBlank()) return text
        return null
    }

    private fun extractCleanDomain(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim()?.lowercase() ?: return null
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
    private fun isChromeOverflowMenuOpen(root: AccessibilityNodeInfo): Boolean {
        val menuIds = listOf(
            "com.android.chrome:id/app_menu_list",
            "com.android.chrome:id/menu_item_text",
            "com.android.chrome:id/new_incognito_tab_menu_id"
        )
        if (menuIds.any { !root.findAccessibilityNodeInfosByViewId(it).isNullOrEmpty() }) {
            return true
        }
        // Also if root is a popup menu list without url_bar
        val hasUrlBar = !root.findAccessibilityNodeInfosByViewId("com.android.chrome:id/url_bar").isNullOrEmpty()
        if (!hasUrlBar) {
            val menuText = root.findAccessibilityNodeInfosByText("Yeni Gizli sekme")
            val menuTextEn = root.findAccessibilityNodeInfosByText("New Incognito tab")
            if (!menuText.isNullOrEmpty() || !menuTextEn.isNullOrEmpty()) {
                return true
            }
        }
        return false
    }

    /**
     * Fast O(1) resource-ID based detection of an ACTUAL open Chrome Incognito tab.
     * Avoids slow recursive tree walks and avoids menu-text false positives.
     */
    private fun detectActualIncognitoPage(root: AccessibilityNodeInfo): Boolean {
        val strictIncognitoIds = listOf(
            "com.android.chrome:id/incognito_badge",
            "com.android.chrome:id/new_tab_incognito_title",
            "com.android.chrome:id/incognito_ntp_scrollview",
            "com.android.chrome:id/incognito_ntp_container",
            "com.android.chrome:id/incognito_indicator"
        )
        for (id in strictIncognitoIds) {
            val found = root.findAccessibilityNodeInfosByViewId(id)
            if (!found.isNullOrEmpty()) return true
        }

        // Exact full-sentence Incognito New Tab Page header check (never matches menu labels!)
        val ntpPhrases = listOf(
            "Gizli moda geçtiniz",
            "You’ve gone incognito",
            "You've gone incognito"
        )
        for (phrase in ntpPhrases) {
            if (!root.findAccessibilityNodeInfosByText(phrase).isNullOrEmpty()) {
                return true
            }
        }
        return false
    }

    private fun detectYouTubeShorts(root: AccessibilityNodeInfo): Boolean {
        val shortsIds = listOf(
            "com.google.android.youtube:id/reel_recycler",
            "com.google.android.youtube:id/reel_watch_fragment_root",
            "com.google.android.youtube:id/reel_player_page_container"
        )
        return shortsIds.any { id ->
            !root.findAccessibilityNodeInfosByViewId(id).isNullOrEmpty()
        }
    }

    private fun detectInstagramFeed(root: AccessibilityNodeInfo): KuralHedefTuru? {
        val reelsIds = listOf(
            "com.instagram.android:id/clips_viewer_view_pager",
            "com.instagram.android:id/clips_video_container"
        )
        if (reelsIds.any { !root.findAccessibilityNodeInfosByViewId(it).isNullOrEmpty() }) {
            return KuralHedefTuru.IN_APP_REELS
        }
        val exploreIds = listOf(
            "com.instagram.android:id/action_bar_search_edit_text"
        )
        if (exploreIds.any { !root.findAccessibilityNodeInfosByViewId(it).isNullOrEmpty() }) {
            return KuralHedefTuru.IN_APP_EXPLORE
        }
        return null
    }

    private fun detectFacebookReels(root: AccessibilityNodeInfo): Boolean {
        val fbReelsIds = listOf(
            "com.facebook.katana:id/fb_shorts_viewer_container",
            "com.facebook.katana:id/reels_viewer_container",
            "com.facebook.katana:id/fb_shorts_video_view",
            "com.facebook.katana:id/reels_tab_container"
        )
        if (fbReelsIds.any { !root.findAccessibilityNodeInfosByViewId(it).isNullOrEmpty() }) {
            return true
        }
        // Check active Reels full-screen player indicators
        val reelsHeader = root.findAccessibilityNodeInfosByText("Reels")
        if (!reelsHeader.isNullOrEmpty()) {
            val hasCreateOrShare = !root.findAccessibilityNodeInfosByText("Reel oluştur").isNullOrEmpty() ||
                !root.findAccessibilityNodeInfosByText("Create reel").isNullOrEmpty() ||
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
        if (snapIds.any { !root.findAccessibilityNodeInfosByViewId(it).isNullOrEmpty() }) {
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
        val txt = node.text?.toString()?.trim()?.lowercase().orEmpty()
        val desc = node.contentDescription?.toString()?.trim()?.lowercase().orEmpty()
        if (node.isSelected && targets.any { t -> txt == t || desc == t || desc.startsWith("$t,") }) {
            return true
        }
        for (i in 0 until node.childCount) {
            if (hasSelectedNodeWithText(node.getChild(i), targets, depth - 1)) return true
        }
        return false
    }
}
