package com.freetime.app.veri

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.roundToInt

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
    fun rollingSevenDayAverageBecomesTheDailyScreenGoal() {
        val goals = KullaniciHedefleri(
            isConfigured = true,
            dailyScreenGoalMinutes = 120
        )
        assertEquals(420, VerimlilikMotoru.resolveDailyScreenGoalMinutes(goals, 420.0))
        assertEquals(120, VerimlilikMotoru.resolveDailyScreenGoalMinutes(goals, 0.0))

        val result = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(userGoals = goals),
            dayUsageMinutesByPkg = mapOf("com.example.app" to 360),
            dayTotalMinutes = 360,
            past7DayAvgTotalMinutes = 420.0,
            past7DayAvgByPkg = emptyMap(),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0
        )
        assertEquals(420, result.breakdown.dailyGoalMinutes)
        assertTrue(result.breakdown.screenFreedomScore > 135)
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
        assertEquals(0, pending.evaluatedTodayQuests.first().penaltyXp)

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
    fun failedQuestDeductsTwentyPercentOfItsPotentialXp() {
        val quest = GunlukGorev(
            dateIso = "2026-12-20",
            type = GorevTuru.NO_OPEN,
            title = "Uygulamayı açma",
            packageName = "com.example.app",
            baseXp = 70,
            difficultyMultiplier = 2.0,
            outcomeCompleted = false
        )
        val result = VerimlilikMotoru.evaluate(
            state = UygulamaDurumu(quests = listOf(quest)),
            todayIso = "2026-12-20",
            todayUsageMinutesByPkg = emptyMap(),
            todayTotalMinutes = 0,
            past7DayAvgTotalMinutes = 30.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            currentHour = 21
        )

        assertEquals(GorevDurumu.FAILED, result.evaluatedTodayQuests.single().status)
        assertEquals(0, result.evaluatedTodayQuests.single().earnedXp)
        assertEquals(28, result.evaluatedTodayQuests.single().penaltyXp)
        val beforePenalty = ((result.efficiencyScore * 0.1).roundToInt() *
            result.breakdown.goalMultiplier).roundToInt()
        assertEquals(beforePenalty - 28, result.todayEarnedXp)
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
    fun unavailableHourlyDataStartsCircadianAt200WithoutBonusModifiers() {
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

        assertEquals(200, result.breakdown.circadianScore)
        assertFalse(result.breakdown.modifiers.any {
            it.title == "Temiz Gece Uykusu" || it.title == "Bilinçli Sabah Başlangıcı"
        })
    }

    @Test
    fun circadianScoreSubtractsPostMidnightMinutesFromTwoHundred() {
        val hours = (0..23).map { hour ->
            val minutes = when (hour) {
                0 -> 10f
                1 -> 15f
                5 -> 3f
                23 -> 45f
                else -> 0f
            }
            SaatlikKullanimNoktasi(hour, minutes)
        }
        val result = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(),
            dayUsageMinutesByPkg = mapOf("com.example.app" to 73),
            dayTotalMinutes = 73,
            past7DayAvgTotalMinutes = 420.0,
            past7DayAvgByPkg = emptyMap(),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0,
            dayHourlyPoints = hours,
            dayHourlyDataAvailable = true
        )

        assertEquals(172, result.breakdown.circadianScore)
        assertFalse(result.breakdown.modifiers.any { it.title == "Gece Kaydırma Tuzağı" })
    }

    @Test
    fun nightUsageUntil2AmDeducts120PointsLeaving80() {
        val hours = (0..23).map { hour ->
            val minutes = when (hour) {
                0 -> 60f
                1 -> 60f
                else -> 0f
            }
            SaatlikKullanimNoktasi(hour, minutes)
        }
        val result = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(),
            dayUsageMinutesByPkg = mapOf("com.example.app" to 120),
            dayTotalMinutes = 120,
            past7DayAvgTotalMinutes = 120.0,
            past7DayAvgByPkg = emptyMap(),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0,
            dayHourlyPoints = hours,
            dayHourlyDataAvailable = false
        )

        assertEquals(80, result.breakdown.circadianScore)
    }

    @Test
    fun screenFreedomRewardsAverageAndReductionAndDropsAboveAverage() {
        val atAverage = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(),
            dayUsageMinutesByPkg = mapOf("com.example.app" to 120),
            dayTotalMinutes = 120,
            past7DayAvgTotalMinutes = 120.0,
            past7DayAvgByPkg = emptyMap(),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0
        )
        val reduced = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(),
            dayUsageMinutesByPkg = mapOf("com.example.app" to 96),
            dayTotalMinutes = 96,
            past7DayAvgTotalMinutes = 120.0,
            past7DayAvgByPkg = emptyMap(),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0
        )
        val overAverage = VerimlilikMotoru.evaluateDayScore(
            state = UygulamaDurumu(),
            dayUsageMinutesByPkg = mapOf("com.example.app" to 132),
            dayTotalMinutes = 132,
            past7DayAvgTotalMinutes = 120.0,
            past7DayAvgByPkg = emptyMap(),
            dayResistedCount = 0,
            dayEmergencyCount = 0,
            dayIncognitoBlocked = 0
        )

        assertEquals(190, atAverage.breakdown.screenFreedomScore)
        assertTrue(reduced.breakdown.screenFreedomScore > atAverage.breakdown.screenFreedomScore)
        assertTrue(reduced.breakdown.modifiers.any { it.title == "Ekran Azaltma Ödülü" && it.pointsDelta == 25 })
        assertTrue(overAverage.breakdown.screenFreedomScore in 90..105)
    }

    @Test
    fun lowHistoryUsageDoesNotTriggerUsageShiftReport() {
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

        assertFalse(result.breakdown.modifiers.any { it.title == "Kullanım Kayması Raporu" })
    }

    @Test
    fun usageShiftIsReportedWithoutPenaltyWhenAFeedAppReplacesAFormerHighUseApp() {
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

        val report = result.breakdown.modifiers.single { it.title == "Kullanım Kayması Raporu" }
        assertEquals(0, report.pointsDelta)
        assertTrue(report.detail.contains("50 dk azaldı"))
        assertTrue(report.detail.contains("55 dk arttı"))
        assertEquals(75, result.breakdown.habitBreakScore)
    }

    @Test
    fun persistedBadgesRemainUnlockedNextDayAndSpMinimalRequires700() {
        val state = UygulamaDurumu(
            unlockedBadgeIds = setOf("eff_900", "scr_60"),
            rules = listOf(
                EngelKurali(targetType = KuralHedefTuru.APP, targetValue = "com.example.app", displayName = "App")
            ),
            notes = listOf(GunlukNot(dateIso = "2026-12-20", content = "Not")),
            quests = listOf(GunlukGorev(dateIso = "2026-12-20", type = GorevTuru.CUSTOM_TASK, title = "Görev"))
        )

        val result = VerimlilikMotoru.evaluate(
            state = state,
            todayIso = "2026-12-20",
            todayUsageMinutesByPkg = mapOf("com.example.app" to 110),
            todayTotalMinutes = 110,
            past7DayAvgTotalMinutes = 100.0,
            todayResistedCount = 0,
            todayEmergencyCount = 0,
            currentHour = 21
        )

        assertTrue(result.badges.first { it.id == "eff_900" }.unlocked)
        assertTrue(result.badges.first { it.id == "scr_60" }.unlocked)
        assertTrue(result.efficiencyScore in 70..699)
        assertFalse(result.badges.first { it.id == "sp_minimal" }.unlocked)
    }
}
