package com.freetime.app.veri

import org.junit.Assert.assertEquals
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
    fun noOpenQuestAwardsWeightedXpAndBuilds250UniqueBadges() {
        val quest = GunlukGorev(
            dateIso = "2026-12-13",
            type = GorevTuru.NO_OPEN,
            title = "Instagram açma",
            packageName = "com.instagram.android",
            baseXp = 70,
            difficultyMultiplier = 3.0
        )
        val state = UygulamaDurumu(quests = listOf(quest))

        val result = VerimlilikMotoru.evaluate(
            state = state,
            todayIso = "2026-12-13",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 20,
            past7DayAvgTotalMinutes = 120.0,
            todayResistedCount = 2,
            todayEmergencyCount = 0
        )

        assertEquals(250, result.badges.size)
        assertEquals(250, result.badges.map { it.id }.toSet().size)
        assertEquals(GorevDurumu.COMPLETED, result.evaluatedTodayQuests.first().status)
        assertEquals(Nadirlik.EFSANEVI, result.evaluatedTodayQuests.first().rarity)
        assertEquals(210, result.evaluatedTodayQuests.first().earnedXp)
        assertTrue(result.efficiencyScore >= 85)
        assertTrue(result.badges.first { it.id == "q_rar_legend" }.unlocked)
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
}
