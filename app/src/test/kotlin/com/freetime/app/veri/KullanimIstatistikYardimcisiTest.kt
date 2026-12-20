package com.freetime.app.veri

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KullanimIstatistikYardimcisiTest {

    @Test
    fun keepsPackageForegroundUntilItsLastActivityPauses() {
        val tracker = ForegroundUsageTracker()
        assertEquals(true, tracker.onActivityResumed("com.example.app", "MainActivity", 1_000L))
        assertEquals(false, tracker.onActivityResumed("com.example.app", "DetailActivity", 2_000L))

        assertNull(tracker.onActivityStopped("com.example.app", "MainActivity", 3_000L))
        assertEquals(
            ForegroundUsageInterval("com.example.app", 1_000L, 5_000L),
            tracker.onActivityStopped("com.example.app", "DetailActivity", 5_000L)
        )
    }

    @Test
    fun repeatedStopEventsDoNotCreateOrExtendIntervals() {
        val tracker = ForegroundUsageTracker()
        tracker.onActivityResumed("com.example.app", "MainActivity", 1_000L)

        assertEquals(
            ForegroundUsageInterval("com.example.app", 1_000L, 4_000L),
            tracker.onActivityStopped("com.example.app", "MainActivity", 4_000L)
        )
        assertNull(tracker.onActivityStopped("com.example.app", "MainActivity", 6_000L))
    }
}
