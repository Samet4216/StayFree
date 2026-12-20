package com.freetime.app.veri

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KuralDegerlendiriciTest {

    @Test
    fun incognitoBlocksWithoutEmergencyOption() {
        val state = UygulamaDurumu()
        val decision = KuralDegerlendirici.evaluate(
            input = KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                isIncognito = true
            ),
            state = state
        )
        assertNotNull(decision)
        assertEquals(KuralHedefTuru.INCOGNITO, decision!!.targetType)
        assertFalse(decision.allowEmergencyUnlock)
        assertTrue(decision.messageBody.contains("Gizli sekme"))
    }

    @Test
    fun websiteRuleBlocksChromeUrlAndRespectsCustomMessage() {
        val customMsg = OzelMesaj(id = "m1", title = "X", body = "X'i kapat ve çalış.")
        val rule = EngelKurali(
            targetType = KuralHedefTuru.WEBSITE,
            targetValue = "x.com",
            displayName = "x.com",
            mode = KuralModu.FULL_BLOCK,
            customMessageId = "m1"
        )
        val state = UygulamaDurumu(
            rules = listOf(rule),
            messages = UygulamaDurumu.defaultMessages() + customMsg
        )

        val decision = KuralDegerlendirici.evaluate(
            input = KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://x.com/home"
            ),
            state = state
        )
        assertNotNull(decision)
        assertEquals("X'i kapat ve çalış.", decision!!.messageBody)
        assertTrue(decision.allowEmergencyUnlock)
    }

    @Test
    fun temporaryUnlockBypassesAppRuleUntilExpiry() {
        val now = 1_700_000_000_000L
        val rule = EngelKurali(
            targetType = KuralHedefTuru.APP,
            targetValue = "com.instagram.android",
            displayName = "Instagram",
            mode = KuralModu.FULL_BLOCK
        )
        val state = UygulamaDurumu(
            rules = listOf(rule),
            temporaryUnlocks = listOf(
                GeciciKilitAcma(targetKey = "APP:com.instagram.android", expiresAtMillis = now + 60_000L)
            )
        )

        val duringUnlock = KuralDegerlendirici.evaluate(
            input = KuralDegerlendirici.ContextInput(packageName = "com.instagram.android", nowMillis = now),
            state = state
        )
        assertNull(duringUnlock)

        val afterExpiry = KuralDegerlendirici.evaluate(
            input = KuralDegerlendirici.ContextInput(packageName = "com.instagram.android", nowMillis = now + 120_000L),
            state = state
        )
        assertNotNull(afterExpiry)
    }

    @Test
    fun overnightTimeRangeWorksAcrossMidnight() {
        assertTrue(KuralDegerlendirici.isWithinTimeRange(23 * 60 + 30, 23 * 60, 7 * 60))
        assertTrue(KuralDegerlendirici.isWithinTimeRange(2 * 60, 23 * 60, 7 * 60))
        assertFalse(KuralDegerlendirici.isWithinTimeRange(12 * 60, 23 * 60, 7 * 60))
    }

    @Test
    fun shortKeywordsDoNotMatchEveryUrl() {
        val shortKeywordRules = listOf("x", "com").map { keyword ->
            EngelKurali(
                targetType = KuralHedefTuru.KEYWORD,
                targetValue = keyword,
                displayName = keyword
            )
        }

        shortKeywordRules.forEach { rule ->
            val decision = KuralDegerlendirici.evaluate(
                input = KuralDegerlendirici.ContextInput(
                    packageName = "com.android.chrome",
                    chromeUrl = "https://example.com/search?q=anything"
                ),
                state = UygulamaDurumu(rules = listOf(rule))
            )
            assertNull(decision)
        }
    }

    @Test
    fun websiteRulesMatchDomainsWithoutMatchingLookalikeHosts() {
        val rule = EngelKurali(
            targetType = KuralHedefTuru.WEBSITE,
            targetValue = "example.com",
            displayName = "Example"
        )
        val state = UygulamaDurumu(rules = listOf(rule))

        val actualSite = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://news.example.com/article"
            ),
            state
        )
        val lookalike = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://notexample.com/"
            ),
            state
        )

        assertNotNull(actualSite)
        assertNull(lookalike)
    }

    @Test
    fun keywordRulesRequireMinimumLengthAndTokenBoundaries() {
        val rule = EngelKurali(
            targetType = KuralHedefTuru.KEYWORD,
            targetValue = "feed",
            displayName = "Feed"
        )
        val state = UygulamaDurumu(rules = listOf(rule))

        val fullToken = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://example.com/search?q=feed"
            ),
            state
        )
        val embeddedToken = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://example.com/search?q=feedreader"
            ),
            state
        )

        assertNotNull(fullToken)
        assertNull(embeddedToken)
    }

    @Test
    fun topLevelSuffixIsNotAcceptedAsAWebsiteRule() {
        val rule = EngelKurali(
            targetType = KuralHedefTuru.WEBSITE,
            targetValue = "com",
            displayName = "com"
        )

        val decision = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://example.com"
            ),
            UygulamaDurumu(rules = listOf(rule))
        )

        assertNull(decision)
    }

    @Test
    fun multipleMatchingWebRulesDoNotShadowTriggeredSecondRule() {
        val inactiveSchedule = EngelKurali(
            targetType = KuralHedefTuru.WEBSITE,
            targetValue = "example.com",
            displayName = "Example Schedule",
            mode = KuralModu.SCHEDULE,
            scheduleStartMinute = 2 * 60,
            scheduleEndMinute = 3 * 60
        )
        val activeKeyword = EngelKurali(
            targetType = KuralHedefTuru.KEYWORD,
            targetValue = "shorts",
            displayName = "Shorts Keyword",
            mode = KuralModu.FULL_BLOCK
        )
        val noonMillis = java.time.LocalDate.of(2026, 12, 20)
            .atTime(12, 0)
            .atZone(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val decision = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://example.com/shorts",
                nowMillis = noonMillis
            ),
            UygulamaDurumu(rules = listOf(inactiveSchedule, activeKeyword))
        )

        assertNotNull(decision)
        assertEquals(KuralHedefTuru.KEYWORD, decision!!.targetType)
    }

    @Test
    fun websiteDailyLimitUsesWebsiteUsageInsteadOfChromeTotal() {
        val nowMillis = java.time.LocalDate.of(2026, 12, 20)
            .atTime(15, 0)
            .atZone(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val rule = EngelKurali(
            targetType = KuralHedefTuru.WEBSITE,
            targetValue = "news.com",
            displayName = "news.com",
            mode = KuralModu.DAILY_LIMIT,
            dailyLimitMinutes = 15
        )
        val underLimitState = UygulamaDurumu(
            rules = listOf(rule),
            websiteUsage = listOf(WebSiteKullanimKaydi("2026-12-20", "news.com", 5 * 60_000L))
        )
        val overLimitState = UygulamaDurumu(
            rules = listOf(rule),
            websiteUsage = listOf(WebSiteKullanimKaydi("2026-12-20", "news.com", 16 * 60_000L))
        )

        val underDecision = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://news.com/world",
                nowMillis = nowMillis,
                todayAppUsageMinutes = mapOf("com.android.chrome" to 120)
            ),
            underLimitState
        )
        val overDecision = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://news.com/world",
                nowMillis = nowMillis,
                todayAppUsageMinutes = mapOf("com.android.chrome" to 120)
            ),
            overLimitState
        )

        assertNull(underDecision)
        assertNotNull(overDecision)
    }

    @Test
    fun activeModeWithBlockWebsitesBlocksChromeUrls() {
        val mode = OzelMod(
            id = "focus_web",
            name = "Web Kapalı",
            blockWebsites = true,
            active = true
        )
        val decision = KuralDegerlendirici.evaluate(
            KuralDegerlendirici.ContextInput(
                packageName = "com.android.chrome",
                chromeUrl = "https://reddit.com/r/all"
            ),
            UygulamaDurumu(modes = listOf(mode))
        )

        assertNotNull(decision)
        assertEquals(KuralHedefTuru.WEBSITE, decision!!.targetType)
    }
}
