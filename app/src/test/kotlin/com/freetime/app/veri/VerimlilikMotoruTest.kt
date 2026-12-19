package com.freetime.app.veri

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VerimlilikMotoruTest {

    @Test
    fun difficultyMultiplierScalesWithPastUsage() {
        assertEquals(1.0, VerimlilikMotoru.computeDifficultyMultiplier(0.0), 0.01)
        assertEquals(2.0, VerimlilikMotoru.computeDifficultyMultiplier(30.0), 0.01)
        assertEquals(3.0, VerimlilikMotoru.computeDifficultyMultiplier(60.0), 0.01)
        assertEquals(4.0, VerimlilikMotoru.computeDifficultyMultiplier(150.0), 0.01)
    }

    @Test
    fun freshInstallHasZeroAutoUnlockedBadgesAndPendingScoreBefore21() {
        val result = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(),
            todayIso = "2026-12-19",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 0,
            past7DayAvgTotalMinutes = 0.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            currentHour = 14,
            currentMinute = 30
        )

        assertFalse(result.isScoreRevealed)
        assertEquals(0, result.badges.count { it.unlocked })
        assertEquals(250, result.badges.size)
        assertEquals(250, result.badges.map { it.id }.toSet().size)
    }

    @Test
    fun noOpenQuestStaysInProgressBefore21AndCompletesAt21() {
        val quest = GunlukGorev(
            dateIso = "2026-12-13",
            type = GorevTuru.NO_OPEN,
            title = "Instagram açma",
            packageName = "com.instagram.android",
            baseXp = 70,
            difficultyMultiplier = 3.0
        )
        val state = UygulamaDurumu(quests = listOf(quest))

        val daytime = VerimlilikMotoru.evaluate(
            state = state,
            todayIso = "2026-12-13",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 20,
            past7DayAvgTotalMinutes = 120.0,
            todayResistedCount = 2,
            todayEmergencyCount = 0,
            currentHour = 15
        )
        assertEquals(GorevDurumu.IN_PROGRESS, daytime.evaluatedTodayQuests.first().status)
        assertEquals(0, daytime.evaluatedTodayQuests.first().earnedXp)

        val evening = VerimlilikMotoru.evaluate(
            state = state,
            todayIso = "2026-12-13",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 20,
            past7DayAvgTotalMinutes = 120.0,
            todayResistedCount = 2,
            todayEmergencyCount = 0,
            past7DayAvgByPkg = mapOf("com.instagram.android" to 60.0),
            currentHour = 21
        )
        assertTrue(evening.isScoreRevealed)
        assertEquals(GorevDurumu.COMPLETED, evening.evaluatedTodayQuests.first().status)
        assertEquals(Nadirlik.EFSANEVI, evening.evaluatedTodayQuests.first().rarity)
        assertEquals(210, evening.evaluatedTodayQuests.first().earnedXp)
        assertTrue(evening.efficiencyScore >= 800)
        assertTrue(evening.badges.first { it.id == "q_rar_legend" }.unlocked)
    }

    @Test
    fun dailyChallengesReturn5AndRotateAcrossDays() {
        val day1 = VerimlilikMotoru.dailyRandomChallenges("2026-12-13")
        val day1Again = VerimlilikMotoru.dailyRandomChallenges("2026-12-13")
        val day2 = VerimlilikMotoru.dailyRandomChallenges("2026-12-14")

        assertEquals(5, day1.size)
        assertEquals(day1.map { it.title }, day1Again.map { it.title })
        assertNotEquals(day1.map { it.title }, day2.map { it.title })
    }

    @Test
    fun goalMultiplierIncreasesWithAmbitiousGoals() {
        val relaxed = KullaniciHedefleri(isConfigured = true, dailyScreenGoalMinutes = 240, maxDailyUnlocksGoal = 60, zeroIncognitoGoal = false)
        val ambitious = KullaniciHedefleri(
            isConfigured = true,
            dailyScreenGoalMinutes = 90,
            maxDailyUnlocksGoal = 25,
            zeroIncognitoGoal = true,
            appMinuteGoals = mapOf("com.instagram.android" to 15, "com.google.android.youtube" to 20)
        )
        val mRelaxed = VerimlilikMotoru.computeGoalMultiplier(relaxed, 240.0)
        val mAmbitious = VerimlilikMotoru.computeGoalMultiplier(ambitious, 240.0)
        assertTrue(mAmbitious > mRelaxed)
        assertTrue(mAmbitious >= 2.5)
    }

    @Test
    fun customQuestRequiresEveningAnswerAndHandlesYesOrNo() {
        val pendingQuest = GunlukGorev(
            dateIso = "2026-12-19",
            type = GorevTuru.CUSTOM_TASK,
            title = "25 sayfa kitap oku",
            baseXp = 55,
            difficultyMultiplier = 1.2
        )
        val pending = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(quests = listOf(pendingQuest)),
            todayIso = "2026-12-19",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 10,
            past7DayAvgTotalMinutes = 60.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            currentHour = 21
        )
        assertEquals(GorevDurumu.IN_PROGRESS, pending.evaluatedTodayQuests.first().status)

        val done = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(quests = listOf(pendingQuest.copy(manualAnswer = true, manualCompleted = true))),
            todayIso = "2026-12-19",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 10,
            past7DayAvgTotalMinutes = 60.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            currentHour = 21
        )
        assertEquals(GorevDurumu.COMPLETED, done.evaluatedTodayQuests.first().status)

        val failed = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(quests = listOf(pendingQuest.copy(manualAnswer = false, manualCompleted = false))),
            todayIso = "2026-12-19",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 10,
            past7DayAvgTotalMinutes = 60.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            currentHour = 21
        )
        assertEquals(GorevDurumu.FAILED, failed.evaluatedTodayQuests.first().status)
    }
}
