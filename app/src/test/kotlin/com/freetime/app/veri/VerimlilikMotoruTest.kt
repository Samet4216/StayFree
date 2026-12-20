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

    @Test
    fun onlyPersistedSuccessfulAutomaticQuestsEarnHistoricalXp() {
        val quests = listOf(
            GunlukGorev(
                dateIso = "2026-12-19",
                type = GorevTuru.NO_OPEN,
                title = "Başarısız görev",
                baseXp = 50,
                outcomeCompleted = false
            ),
            GunlukGorev(
                dateIso = "2026-12-19",
                type = GorevTuru.UNDER_LIMIT,
                title = "Başarılı görev",
                baseXp = 60,
                outcomeCompleted = true
            ),
            GunlukGorev(
                dateIso = "2026-12-19",
                type = GorevTuru.TOTAL_SCREEN_UNDER,
                title = "Sonucu bilinmeyen eski görev",
                baseXp = 70
            )
        )

        val result = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(quests = quests),
            todayIso = "2026-12-20",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 0,
            past7DayAvgTotalMinutes = 0.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            currentHour = 21
        )

        assertEquals(60, result.totalXp)
    }

    @Test
    fun noOpenQuestFailsAfterASubMinuteLaunch() {
        val quest = GunlukGorev(
            dateIso = "2026-12-20",
            type = GorevTuru.NO_OPEN,
            title = "Uygulamayı açma",
            packageName = "com.example.app"
        )
        val result = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(quests = listOf(quest)),
            todayIso = "2026-12-20",
            todayUsageMinutesByPkg = mapOf("com.example.app" to 0),
            todayTotalMinutes = 1,
            past7DayAvgTotalMinutes = 20.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            todayLaunchesByPkg = mapOf("com.example.app" to 1),
            currentHour = 21
        )

        assertEquals(GorevDurumu.FAILED, result.evaluatedTodayQuests.single().status)
        assertEquals(0, result.evaluatedTodayQuests.single().earnedXp)
    }

    @Test
    fun finalizedAutomaticQuestDoesNotChangeAfterReveal() {
        val quest = GunlukGorev(
            dateIso = "2026-12-20",
            type = GorevTuru.NO_OPEN,
            title = "Uygulamayı açma",
            packageName = "com.example.app",
            outcomeCompleted = true
        )
        val result = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(quests = listOf(quest)),
            todayIso = "2026-12-20",
            todayUsageMinutesByPkg = mapOf("com.example.app" to 10),
            todayTotalMinutes = 30,
            past7DayAvgTotalMinutes = 30.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            todayLaunchesByPkg = mapOf("com.example.app" to 1),
            currentHour = 22
        )

        assertEquals(GorevDurumu.COMPLETED, result.evaluatedTodayQuests.single().status)
        assertTrue(result.evaluatedTodayQuests.single().earnedXp > 0)
    }

    @Test
    fun lifetimeResistanceXpDoesNotDependOnRetainedEventList() {
        val result = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(totalResistedCount = 1_000),
            todayIso = "2026-12-20",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 0,
            past7DayAvgTotalMinutes = 0.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            currentHour = 21
        )

        assertEquals(12_000, result.totalXp)
    }

    @Test
    fun unavailableHourlyDataDoesNotGrantCircadianRewards() {
        val result = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(),
            dayUsageMinutesByPkg = mapOf("com.example.app" to 40),
            dayTotalMinutes = 40,
            past7DayAvgTotalMinutes = 120.0,
            past7DayAvgByPkg = emptyMap(),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0,
            dayHourlyPoints = (0..23).map { SaatlikKullanimNoktasi(it, 0f) },
            dayHourlyDataAvailable = false
        )

        assertEquals(0, result.breakdown.circadianScore)
        assertFalse(result.breakdown.modifiers.any {
            it.title == "Temiz Gece Uykusu" || it.title == "Bilinçli Sabah Başlangıcı"
        })
    }

    @Test
    fun lowHistoryUsageDoesNotTriggerMigrationPenalty() {
        val result = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(),
            dayUsageMinutesByPkg = mapOf("com.example.bank" to 25),
            dayTotalMinutes = 60,
            past7DayAvgTotalMinutes = 100.0,
            past7DayAvgByPkg = mapOf("com.example.bank" to 5.0),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0
        )

        assertFalse(result.breakdown.modifiers.any { it.title == "Bağımlılık Göçü Uyarısı" })
    }

    @Test
    fun migrationPenaltyRequiresAFeedAppToReplaceAFormerHighUseApp() {
        val result = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(),
            dayUsageMinutesByPkg = mapOf(
                "com.instagram.android" to 10,
                "com.google.android.youtube" to 60
            ),
            dayTotalMinutes = 90,
            past7DayAvgTotalMinutes = 120.0,
            past7DayAvgByPkg = mapOf(
                "com.instagram.android" to 60.0,
                "com.google.android.youtube" to 5.0
            ),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0
        )

        assertTrue(result.breakdown.modifiers.any { it.title == "Bağımlılık Göçü Uyarısı" })
    }
}
