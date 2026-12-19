package com.freetime.app.veri

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.random.Random

enum class GorevDurumu {
    IN_PROGRESS,
    COMPLETED,
    FAILED
}

data class DegerlendirilmisGorev(
    val quest: GunlukGorev,
    val status: GorevDurumu,
    val rarity: Nadirlik,
    val currentMinutes: Int,
    val earnedXp: Int,
    val potentialXp: Int
)

data class GorevSablonu(
    val title: String,
    val subtitle: String,
    val type: GorevTuru,
    val targetMinutes: Int,
    val baseXp: Int,
    val multiplier: Double,
    val rarity: Nadirlik
)

data class CokBakilanUygulamaOzeti(
    val packageName: String,
    val appName: String,
    val pastAvgMinutes: Int,
    val todayMinutes: Int,
    val reductionPercent: Int // positive = azaltti, negative = artti
)

data class PuanDagilimi(
    val blockedAppScore: Int,        // 0..300 (Yasakli uygulamalara bakmamak ve durtu disiplini)
    val belowAverageScore: Int,      // 0..300 (7 gunluk ortalamadan dusuk toplam kullanim)
    val topAppsReductionScore: Int,  // 0..300 (Cok bakilan uygulamalarin suresini azaltma)
    val questScore: Int,             // 0..100 (Tamamlanan bireysel gorevler)
    val goalMultiplier: Double,      // 1.0..3.5x
    val past7DayAvgMinutes: Int,
    val dailyGoalMinutes: Int,
    val topWatchedApps: List<CokBakilanUygulamaOzeti> = emptyList()
)

data class GunVerimlilikSonucu(
    val points: Int,                 // 0..1000 Puan
    val label: String,
    val breakdown: PuanDagilimi
)

data class VerimlilikOzeti(
    val level: Int,
    val totalXp: Int,
    val levelProgress: Float,
    val xpInCurrentLevel: Int,
    val xpPerLevel: Int,
    val todayEarnedXp: Int,
    val efficiencyScore: Int,        // 0..1000 Puan
    val isScoreRevealed: Boolean,    // Aksam 21:00+ ise true
    val minutesUntilReveal: Int,     // 21:00'e kalan dakika
    val efficiencyLabel: String,
    val breakdown: PuanDagilimi,
    val evaluatedTodayQuests: List<DegerlendirilmisGorev>,
    val badges: List<RozetOgesi>
)

object VerimlilikMotoru {

    private const val XP_PER_LEVEL = 250
    const val REVEAL_HOUR = 21

    fun computeDifficultyMultiplier(pastDailyAvgMinutes: Double): Double {
        val raw = (1.0 + pastDailyAvgMinutes / 30.0).coerceIn(1.0, 4.0)
        return (raw * 10.0).roundToInt() / 10.0
    }

    fun computeGoalMultiplier(goals: KullaniciHedefleri, past7DayAvgTotalMinutes: Double): Double {
        val goalMin = goals.dailyScreenGoalMinutes.coerceAtLeast(15).toDouble()
        val reductionBoost = if (past7DayAvgTotalMinutes >= 30.0) {
            ((past7DayAvgTotalMinutes / goalMin) - 1.0).coerceIn(0.0, 1.5)
        } else {
            when {
                goals.dailyScreenGoalMinutes <= 45 -> 1.2
                goals.dailyScreenGoalMinutes <= 60 -> 0.9
                goals.dailyScreenGoalMinutes <= 90 -> 0.6
                goals.dailyScreenGoalMinutes <= 120 -> 0.35
                goals.dailyScreenGoalMinutes <= 180 -> 0.15
                else -> 0.0
            }
        }
        val appGoalBoost = (goals.appMinuteGoals.size * 0.12).coerceAtMost(0.6)
        val unlockBoost = when {
            goals.maxDailyUnlocksGoal <= 25 -> 0.2
            goals.maxDailyUnlocksGoal <= 40 -> 0.1
            else -> 0.0
        }
        val incogBoost = if (goals.zeroIncognitoGoal) 0.1 else 0.0
        val raw = (1.0 + reductionBoost + appGoalBoost + unlockBoost + incogBoost).coerceIn(1.0, 3.5)
        return (raw * 10.0).roundToInt() / 10.0
    }

    fun computeBaseXp(type: GorevTuru, targetMinutes: Int, pastAvgMinutes: Int): Int {
        return when (type) {
            GorevTuru.NO_OPEN -> 70
            GorevTuru.UNDER_LIMIT -> {
                val reduction = (pastAvgMinutes - targetMinutes).coerceAtLeast(0)
                (45 + (reduction / 2)).coerceIn(45, 95)
            }
            GorevTuru.TOTAL_SCREEN_UNDER -> 80
            GorevTuru.CUSTOM_TASK -> 50
        }
    }

    /**
     * Her biri bagimsiz, bireysel ve gercek emek isteyen gunluk gorev sablonlari.
     * Zaman bazli gorevler aksam 21:00'e kadar "Devam Ediyor" olarak kalir; hemen tamamlanmaz.
     */
    fun dailyRandomChallenges(todayIso: String): List<GorevSablonu> {
        val epochDay = runCatching { LocalDate.parse(todayIso).toEpochDay() }.getOrDefault(1L)
        val rng = Random(epochDay * 31337L + 97L)

        val commonPool = listOf(
            GorevSablonu("45 dk kesintisiz derin çalışma", "Telefonu başka odaya koy ve tek işe odaklan", GorevTuru.CUSTOM_TASK, 45, 55, 1.2, Nadirlik.SIRADAN),
            GorevSablonu("25 sayfa kitap oku", "Ekran kaydırmak yerine okuma hedefini bitir", GorevTuru.CUSTOM_TASK, 0, 55, 1.2, Nadirlik.SIRADAN),
            GorevSablonu("30 dk telefonsuz yürüyüş", "Kulaklık veya ekran olmadan dışarı çık", GorevTuru.CUSTOM_TASK, 30, 55, 1.2, Nadirlik.SIRADAN),
            GorevSablonu("Tüm öğünleri ekransız ye", "Yemek sırasında telefonu masaya koyma", GorevTuru.CUSTOM_TASK, 0, 50, 1.1, Nadirlik.SIRADAN),
            GorevSablonu("21:00'e kadar max 150 dk ekran", "Akşam 21:00'de kesinleşir • 2.5 saat altında kal", GorevTuru.TOTAL_SCREEN_UNDER, 150, 65, 1.3, Nadirlik.SIRADAN)
        )

        val rarePool = listOf(
            GorevSablonu("21:00'e kadar max 110 dk ekran", "Akşam 21:00'de kesinleşir • Ortalamanı kır", GorevTuru.TOTAL_SCREEN_UNDER, 110, 80, 1.6, Nadirlik.NADIR),
            GorevSablonu("2 saatlik Pomodoro üretim bloğu", "4x25 dk telefonsuz odak seansı tamamla", GorevTuru.CUSTOM_TASK, 120, 75, 1.7, Nadirlik.NADIR),
            GorevSablonu("Bugün sıfır kısa video (Shorts/Reels)", "Gün boyu tek bir kısa video akışına girme", GorevTuru.CUSTOM_TASK, 0, 75, 1.6, Nadirlik.NADIR),
            GorevSablonu("Sabah ilk 1 saat telefonsuz başla", "Uyandıktan sonraki ilk 60 dk ekrana bakma", GorevTuru.CUSTOM_TASK, 60, 70, 1.5, Nadirlik.NADIR)
        )

        val epicPool = listOf(
            GorevSablonu("21:00'e kadar max 75 dk ekran", "Yüksek disiplin günü • 21:00'de kesinleşir", GorevTuru.TOTAL_SCREEN_UNDER, 75, 90, 2.2, Nadirlik.DESTANSI),
            GorevSablonu("3 saat kesintisiz gerçek üretim", "Ders, proje veya iş için tam odak bloğu", GorevTuru.CUSTOM_TASK, 180, 90, 2.2, Nadirlik.DESTANSI),
            GorevSablonu("Tüm gün sosyal medyadan uzak dur", "Tek bir kaydırma yapmadan günü bitir", GorevTuru.CUSTOM_TASK, 0, 90, 2.3, Nadirlik.DESTANSI),
            GorevSablonu("Akşam 20:00'den sonra sıfır ekran", "Geceyi tamamen gerçek hayata ayır", GorevTuru.CUSTOM_TASK, 0, 85, 2.1, Nadirlik.DESTANSI)
        )

        val legendaryPool = listOf(
            GorevSablonu("Minimalist Gün: Max 50 dk ekran", "21:00'de kesinleşir • Tüm gün 50 dk altı", GorevTuru.TOTAL_SCREEN_UNDER, 50, 95, 2.9, Nadirlik.EFSANEVI),
            GorevSablonu("Tam Gün Dopamin Diyeti", "Oyun, sosyal medya ve video olmadan gün boyu odak", GorevTuru.CUSTOM_TASK, 0, 95, 2.9, Nadirlik.EFSANEVI),
            GorevSablonu("4 saat derin çalışma maratonu", "Telefon tamamen kapalıyken 4 saat üret", GorevTuru.CUSTOM_TASK, 240, 95, 3.0, Nadirlik.EFSANEVI)
        )

        val mythicPool = listOf(
            GorevSablonu("Mitik Detoks: Max 30 dk ekran", "Gerçek irade sınavı • 21:00'de kesinleşir", GorevTuru.TOTAL_SCREEN_UNDER, 30, 100, 3.8, Nadirlik.MITIK),
            GorevSablonu("Zincirleri Kır: Max 20 dk ekran", "Telefonu sadece zorunlu araç olarak kullan", GorevTuru.TOTAL_SCREEN_UNDER, 20, 100, 4.0, Nadirlik.MITIK)
        )

        return listOf(
            commonPool[rng.nextInt(commonPool.size)],
            rarePool[rng.nextInt(rarePool.size)],
            epicPool[rng.nextInt(epicPool.size)],
            legendaryPool[rng.nextInt(legendaryPool.size)],
            mythicPool[rng.nextInt(mythicPool.size)]
        )
    }

    /**
     * Puan bazli (0..1000 Puan) gunluk verimlilik hesaplamasi.
     * Hem bugun (21:00'de aciklanir) hem de takvimdeki gecmis gunler icin ayni adil formulu kullanir.
     */
    fun evaluateDayScore(
        state: UygulamaDurumu,
        dayUsageMinutesByPkg: Map<String, Int>,
        dayTotalMinutes: Int,
        past7DayAvgTotalMinutes: Double,
        past7DayAvgByPkg: Map<String, Double>,
        appLabelsByPkg: Map<String, String> = emptyMap(),
        dayResistedCount: Int,
        dayEmergencyCount: Int,
        dayIncognitoBlocked: Int,
        completedQuestsRatio: Double? = null
    ): GunVerimlilikSonucu {
        val goals = state.userGoals
        val goalMultiplier = computeGoalMultiplier(goals, past7DayAvgTotalMinutes)

        // 1) Yasakli uygulamalara bakmamak & durtu disiplini (0..300 Puan)
        val blockedTargets = mutableMapOf<String, Int>()
        blockedTargets.putAll(goals.appMinuteGoals)
        state.rules.filter { it.enabled && it.targetType == KuralHedefTuru.APP }.forEach { r ->
            when (r.mode) {
                KuralModu.FULL_BLOCK -> blockedTargets[r.targetValue] = 0
                KuralModu.DAILY_LIMIT -> blockedTargets.putIfAbsent(r.targetValue, r.dailyLimitMinutes)
                else -> Unit
            }
        }
        val ruleComplianceBase = if (blockedTargets.isNotEmpty()) {
            val ratios = blockedTargets.map { (pkg, limitMin) ->
                val used = dayUsageMinutesByPkg[pkg] ?: 0
                when {
                    limitMin <= 0 -> if (used == 0) 1.0 else exp(-0.20 * used)
                    used <= limitMin -> 1.0
                    else -> exp(-1.5 * (used - limitMin).toDouble() / limitMin.coerceAtLeast(10).toDouble())
                }
            }
            (200.0 * ratios.average()).roundToInt()
        } else {
            // Hic kural eklenmisse acil durum / gizli sekme uyumuna gore dengeli taban
            if (dayTotalMinutes > 0 || dayResistedCount > 0) 150 else 0
        }
        val resistanceBonus = (dayResistedCount * 25).coerceAtMost(100)
        val cleanBonus = (if (dayEmergencyCount == 0 && (dayTotalMinutes > 0 || dayResistedCount > 0)) 60 else 0) +
            (if (dayIncognitoBlocked == 0 && (dayTotalMinutes > 0 || dayResistedCount > 0)) 40 else 0)
        val penalties = dayEmergencyCount * 75 + dayIncognitoBlocked * 50
        val blockedAppScore = (ruleComplianceBase + resistanceBonus + cleanBonus - penalties).coerceIn(0, 300)

        // 2) Ortalamadan dusuk toplam kullanim (0..300 Puan)
        val baselineTotal = when {
            past7DayAvgTotalMinutes >= 15.0 -> past7DayAvgTotalMinutes
            else -> goals.dailyScreenGoalMinutes.coerceAtLeast(30).toDouble()
        }
        val belowAverageScore = if (dayTotalMinutes == 0 && past7DayAvgTotalMinutes < 1.0) {
            0
        } else {
            val ratio = dayTotalMinutes.toDouble() / baselineTotal
            // <= 0.50 ortalama -> 300 puan, == 1.0 ortalama -> 180 puan, >= 1.75 ortalama -> 0 puan
            val norm = when {
                ratio <= 0.50 -> 1.0
                ratio <= 1.0 -> 0.60 + 0.40 * ((1.0 - ratio) / 0.50)
                else -> (0.60 * ((1.75 - ratio) / 0.75)).coerceAtLeast(0.0)
            }
            (300.0 * norm).roundToInt().coerceIn(0, 300)
        }

        // 3) Onceki verilerden cok bakilan uygulamalari tespit et ve suresi azaldikca puan artir (0..300 Puan)
        val topHistorical = past7DayAvgByPkg.entries
            .filter { it.value >= 5.0 }
            .sortedByDescending { it.value }
            .take(3)

        val topWatchedApps = topHistorical.map { (pkg, avgMin) ->
            val todayMin = dayUsageMinutesByPkg[pkg] ?: 0
            val avgRounded = avgMin.roundToInt().coerceAtLeast(1)
            val reductionPct = (((avgMin - todayMin) / avgMin) * 100.0).roundToInt().coerceIn(-200, 100)
            CokBakilanUygulamaOzeti(
                packageName = pkg,
                appName = appLabelsByPkg[pkg] ?: pkg.substringAfterLast('.'),
                pastAvgMinutes = avgRounded,
                todayMinutes = todayMin,
                reductionPercent = reductionPct
            )
        }

        val topAppsReductionScore = if (topHistorical.isNotEmpty()) {
            val scores = topHistorical.map { (pkg, avgMin) ->
                val todayMin = dayUsageMinutesByPkg[pkg] ?: 0
                val ratio = todayMin.toDouble() / avgMin.coerceAtLeast(1.0)
                // Suresi %50+ azaldiysa tam puan, ayniysa yarim puan, %60+ arttiysa 0 puan
                when {
                    ratio <= 0.40 -> 1.0
                    ratio <= 1.0 -> 0.50 + 0.50 * ((1.0 - ratio) / 0.60)
                    else -> (0.50 * ((1.60 - ratio) / 0.60)).coerceAtLeast(0.0)
                }
            }
            (300.0 * scores.average()).roundToInt().coerceIn(0, 300)
        } else {
            // Henuz 7 gunluk uygulama gecmisi yoksa toplam kullanim dengesine gore puanla
            if (dayTotalMinutes > 0) (belowAverageScore * 0.85).roundToInt().coerceIn(0, 300) else 0
        }

        // 4) Bireysel gorev basarisi (0..100 Puan)
        val questScore = when {
            completedQuestsRatio != null -> (100.0 * completedQuestsRatio.coerceIn(0.0, 1.0)).roundToInt()
            else -> 0
        }

        val totalPoints = (blockedAppScore + belowAverageScore + topAppsReductionScore + questScore).coerceIn(0, 1000)
        val label = labelForPoints(totalPoints)

        return GunVerimlilikSonucu(
            points = totalPoints,
            label = label,
            breakdown = PuanDagilimi(
                blockedAppScore = blockedAppScore,
                belowAverageScore = belowAverageScore,
                topAppsReductionScore = topAppsReductionScore,
                questScore = questScore,
                goalMultiplier = goalMultiplier,
                past7DayAvgMinutes = past7DayAvgTotalMinutes.roundToInt(),
                dailyGoalMinutes = goals.dailyScreenGoalMinutes,
                topWatchedApps = topWatchedApps
            )
        )
    }

    fun labelForPoints(points: Int): String = when {
        points >= 850 -> "Efsane Gün"
        points >= 700 -> "Çok Verimli"
        points >= 500 -> "İyi Gün"
        points >= 300 -> "Orta Gün"
        points > 0 -> "Zorlu Gün"
        else -> "Veri Bekleniyor"
    }

    fun evaluate(
        state: UygulamaDurumu,
        todayIso: String,
        todayUsageMinutesByPkg: Map<String, Int>,
        todayTotalMinutes: Int,
        past7DayAvgTotalMinutes: Double,
        todayResistedCount: Int,
        todayEmergencyCount: Int,
        todayUnlocks: Int = 0,
        allPermissionsGranted: Boolean = false,
        past7DayAvgByPkg: Map<String, Double> = emptyMap(),
        appLabelsByPkg: Map<String, String> = emptyMap(),
        currentHour: Int = LocalTime.now().hour,
        currentMinute: Int = LocalTime.now().minute
    ): VerimlilikOzeti {
        val isScoreRevealed = currentHour >= REVEAL_HOUR
        val minutesUntilReveal = if (isScoreRevealed) {
            0
        } else {
            ((REVEAL_HOUR * 60) - (currentHour * 60 + currentMinute)).coerceAtLeast(1)
        }

        val todayQuests = state.quests.filter { it.dateIso == todayIso }
        val pastQuests = state.quests.filter { it.dateIso != todayIso }

        val evaluatedToday = todayQuests.map { quest ->
            val potentialXp = (quest.baseXp * quest.difficultyMultiplier).roundToInt()
            val rarity = Nadirlik.fromMultiplier(quest.difficultyMultiplier)
            val (status, currentMin) = when (quest.type) {
                GorevTuru.NO_OPEN -> {
                    val used = todayUsageMinutesByPkg[quest.packageName] ?: 0
                    val st = when {
                        used > 0 -> GorevDurumu.FAILED
                        isScoreRevealed -> GorevDurumu.COMPLETED
                        else -> GorevDurumu.IN_PROGRESS
                    }
                    st to used
                }
                GorevTuru.UNDER_LIMIT -> {
                    val used = todayUsageMinutesByPkg[quest.packageName] ?: 0
                    val st = when {
                        used > quest.targetMinutes -> GorevDurumu.FAILED
                        isScoreRevealed -> GorevDurumu.COMPLETED
                        else -> GorevDurumu.IN_PROGRESS
                    }
                    st to used
                }
                GorevTuru.TOTAL_SCREEN_UNDER -> {
                    val st = when {
                        todayTotalMinutes > quest.targetMinutes -> GorevDurumu.FAILED
                        isScoreRevealed -> GorevDurumu.COMPLETED
                        else -> GorevDurumu.IN_PROGRESS
                    }
                    st to todayTotalMinutes
                }
                GorevTuru.CUSTOM_TASK -> {
                    val ans = quest.manualAnswer ?: if (quest.manualCompleted) true else null
                    val st = when (ans) {
                        true -> GorevDurumu.COMPLETED
                        false -> GorevDurumu.FAILED
                        null -> GorevDurumu.IN_PROGRESS
                    }
                    st to 0
                }
            }
            DegerlendirilmisGorev(
                quest = quest,
                status = status,
                rarity = rarity,
                currentMinutes = currentMin,
                earnedXp = if (status == GorevDurumu.COMPLETED) potentialXp else 0,
                potentialXp = potentialXp
            )
        }

        val todayQuestXp = evaluatedToday.sumOf { it.earnedXp }
        val pastCompletedQuests = pastQuests.filter {
            it.type != GorevTuru.CUSTOM_TASK || it.manualAnswer == true || it.manualCompleted
        }
        val pastQuestXp = pastCompletedQuests.sumOf { (it.baseXp * it.difficultyMultiplier).roundToInt() }

        val totalResistedAllTime = state.events.count { it.actionTaken == EngelAksiyonu.EXITED }
        val totalIncognitoBlocked = state.events.count { it.targetType == KuralHedefTuru.INCOGNITO }
        val todayIncognitoBlocked = state.events.count {
            it.targetType == KuralHedefTuru.INCOGNITO &&
                Instant.ofEpochMilli(it.timestampMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .toString() == todayIso
        }

        val totalPotentialQuestXp = evaluatedToday.sumOf { it.potentialXp }
        val questRatio = if (totalPotentialQuestXp > 0) {
            todayQuestXp.toDouble() / totalPotentialQuestXp.toDouble()
        } else null

        val dayResult = evaluateDayScore(
            state = state,
            dayUsageMinutesByPkg = todayUsageMinutesByPkg,
            dayTotalMinutes = todayTotalMinutes,
            past7DayAvgTotalMinutes = past7DayAvgTotalMinutes,
            past7DayAvgByPkg = past7DayAvgByPkg,
            appLabelsByPkg = appLabelsByPkg,
            dayResistedCount = todayResistedCount,
            dayEmergencyCount = todayEmergencyCount,
            dayIncognitoBlocked = todayIncognitoBlocked,
            completedQuestsRatio = questRatio
        )

        val goalMultiplier = dayResult.breakdown.goalMultiplier
        val impulseXp = totalResistedAllTime * 12
        val todayImpulseXp = todayResistedCount * 12
        val efficiencyBonusXp = if (isScoreRevealed) (dayResult.points * 0.1).roundToInt() else 0
        val todayEarnedXp = ((todayQuestXp + todayImpulseXp + efficiencyBonusXp) * goalMultiplier).roundToInt()
        val totalXp = (todayEarnedXp + pastQuestXp + (impulseXp - todayImpulseXp)).coerceAtLeast(0)

        val level = 1 + (totalXp / XP_PER_LEVEL)
        val xpInLevel = totalXp % XP_PER_LEVEL
        val levelProgress = (xpInLevel.toFloat() / XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)

        val todayCompleted = evaluatedToday.filter { it.status == GorevDurumu.COMPLETED }
        val totalCompletedCount = todayCompleted.size + pastCompletedQuests.size
        val maxMult = (todayCompleted.map { it.quest.difficultyMultiplier } +
            pastCompletedQuests.map { it.difficultyMultiplier }).maxOrNull() ?: 0.0
        val wonRarities = (todayCompleted.map { it.rarity } +
            pastCompletedQuests.map { Nadirlik.fromMultiplier(it.difficultyMultiplier) }).toSet()

        val badges = RozetKatalogu.evaluateAll(
            RozetMetrikleri(
                state = state,
                totalResisted = totalResistedAllTime,
                todayResisted = todayResistedCount,
                totalIncognitoBlocked = totalIncognitoBlocked,
                todayIncognitoBlocked = todayIncognitoBlocked,
                totalXp = totalXp,
                level = level,
                totalQuestsCreated = state.quests.size,
                totalQuestsCompleted = totalCompletedCount,
                todayQuestsCompleted = todayCompleted.size,
                maxCompletedMultiplier = maxMult,
                hasRarityWin = wonRarities,
                efficiencyScore = if (isScoreRevealed) dayResult.points else 0,
                isScoreRevealed = isScoreRevealed,
                todayTotalMinutes = todayTotalMinutes,
                todayUnlocks = todayUnlocks,
                todayEmergencyCount = todayEmergencyCount,
                totalNotes = state.notes.size,
                appSpecificNotes = state.notes.count { it.packageName != null },
                appRulesCount = state.rules.count { it.targetType == KuralHedefTuru.APP },
                webRulesCount = state.rules.count { it.targetType == KuralHedefTuru.WEBSITE || it.targetType == KuralHedefTuru.KEYWORD },
                customModesCount = state.modes.size,
                groupsCount = state.groups.size,
                activeAllPermissions = allPermissionsGranted
            )
        )

        return VerimlilikOzeti(
            level = level,
            totalXp = totalXp,
            levelProgress = levelProgress,
            xpInCurrentLevel = xpInLevel,
            xpPerLevel = XP_PER_LEVEL,
            todayEarnedXp = todayEarnedXp,
            efficiencyScore = dayResult.points,
            isScoreRevealed = isScoreRevealed,
            minutesUntilReveal = minutesUntilReveal,
            efficiencyLabel = dayResult.label,
            breakdown = dayResult.breakdown,
            evaluatedTodayQuests = evaluatedToday,
            badges = badges
        )
    }
}
