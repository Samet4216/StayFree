package com.freetime.app.veri

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun longForegroundIntervalsAreKeptAndClippedOnlyToTheRequestedRange() {
        val hourMillis = 60L * 60L * 1_000L
        val interval = ForegroundUsageInterval(
            packageName = "com.example.app",
            startMillis = 0L,
            endMillis = 10L * hourMillis
        )

        assertEquals(
            ForegroundUsageInterval("com.example.app", 2L * hourMillis, 9L * hourMillis),
            interval.clippedTo(2L * hourMillis, 9L * hourMillis)
        )
    }

    @Test
    fun largeEventAndAggregatedUsageMismatchUsesStatsAndMarksHourlyDataUnreliable() {
        val result = reconcileUsageDuration(
            eventMillis = 19L * 60L * 60L * 1_000L,
            statsMillis = 7L * 60L * 60L * 1_000L
        )

        assertEquals(7L * 60L * 60L * 1_000L, result.totalMillis)
        assertFalse(result.hourlyDataReliable)
    }

    @Test
    fun smallUsageMismatchKeepsEventTimingForHourlyData() {
        val result = reconcileUsageDuration(eventMillis = 119_000L, statsMillis = 120_000L)

        assertEquals(119_000L, result.totalMillis)
        assertTrue(result.hourlyDataReliable)
    }

    @Test
    fun statsWithoutAnyMatchingEventsCannotClaimHourlyDataIsReliable() {
        val result = reconcileUsageDuration(eventMillis = 0L, statsMillis = 60_000L)

        assertEquals(60_000L, result.totalMillis)
        assertFalse(result.hourlyDataReliable)
    }
}
