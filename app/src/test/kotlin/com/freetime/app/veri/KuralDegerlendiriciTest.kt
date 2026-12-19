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
}
