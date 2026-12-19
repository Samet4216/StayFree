package com.freetime.app.veri

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.random.Random

enum class GorevDurumu {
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

data class PuanDagilimi(
    val screenGoalScore: Int,      // 0..35
    val trendScore: Int,           // 0..20
    val appUsageScore: Int,        // 0..25
    val disciplineScore: Int,      // 0..20
    val goalMultiplier: Double,    // 1.0..3.5x
    val past7DayAvgMinutes: Int,
    val dailyGoalMinutes: Int
)

data class VerimlilikOzeti(
    val level: Int,
    val totalXp: Int,
    val levelProgress: Float,
    val xpInCurrentLevel: Int,
    val xpPerLevel: Int,
    val todayEarnedXp: Int,
    val efficiencyScore: Int,
    val efficiencyLabel: String,
    val breakdown: PuanDagilimi,
    val evaluatedTodayQuests: List<DegerlendirilmisGorev>,
    val badges: List<RozetOgesi>
)

object VerimlilikMotoru {

    private const val XP_PER_LEVEL = 250

    fun computeDifficultyMultiplier(pastDailyAvgMinutes: Double): Double {
        val raw = (1.0 + pastDailyAvgMinutes / 30.0).coerceIn(1.0, 4.0)
        return (raw * 10.0).roundToInt() / 10.0
    }

    /**
     * Goal-Driven Efficiency Multiplier (1.0x - 3.5x):
     * Scales with how ambitious the user's daily screen goal is vs their past 7-day average,
     * plus bonuses for per-app minute targets, low unlock target, and zero-incognito goal.
     */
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

    fun dailyRandomChallenges(todayIso: String): List<GorevSablonu> {
        val epochDay = runCatching { LocalDate.parse(todayIso).toEpochDay() }.getOrDefault(1L)
        val rng = Random(epochDay * 31337L + 97L)

        val commonPool = listOf(
            GorevSablonu("Sabah ilk 30 dk telefona dokunma", "Güne zihnini dağıtmadan başla", GorevTuru.CUSTOM_TASK, 30, 50, 1.0, Nadirlik.SIRADAN),
            GorevSablonu("1 saat kesintisiz derin çalışma", "Telefonu başka odaya bırak", GorevTuru.CUSTOM_TASK, 60, 55, 1.2, Nadirlik.SIRADAN),
            GorevSablonu("Bugün kendine 1 farkındalık notu yaz", "Sol menüden veya uygulama içinden not ekle", GorevTuru.CUSTOM_TASK, 0, 45, 1.1, Nadirlik.SIRADAN),
            GorevSablonu("Yemek yerken ekrana bakma", "En az 1 öğünü tamamen ekransız geçir", GorevTuru.CUSTOM_TASK, 0, 50, 1.1, Nadirlik.SIRADAN),
            GorevSablonu("20 sayfa kitap oku", "Kaydırmak yerine okuma alışkanlığı kazan", GorevTuru.CUSTOM_TASK, 0, 55, 1.2, Nadirlik.SIRADAN),
            GorevSablonu("Toplam ekran süresi max 3 saat", "Günlük ekran süreni 180 dk altında tut", GorevTuru.TOTAL_SCREEN_UNDER, 180, 65, 1.2, Nadirlik.SIRADAN),
            GorevSablonu("15 dk yürüyüşe telefonsuz çık", "Kısa bir zihin sıfırlaması yap", GorevTuru.CUSTOM_TASK, 15, 50, 1.1, Nadirlik.SIRADAN)
        )

        val rarePool = listOf(
            GorevSablonu("Toplam ekran süresi max 2 saat", "Günlük toplam süreni 120 dk altında tut", GorevTuru.TOTAL_SCREEN_UNDER, 120, 80, 1.6, Nadirlik.NADIR),
            GorevSablonu("Gece 23:00 sonrası ekransız uyku", "Yatmadan önce telefonu bırak", GorevTuru.CUSTOM_TASK, 0, 70, 1.5, Nadirlik.NADIR),
            GorevSablonu("Bugün hiç kısa video (Shorts/Reels) izleme", "Kısa video akışlarından tamamen uzak dur", GorevTuru.CUSTOM_TASK, 0, 75, 1.6, Nadirlik.NADIR),
            GorevSablonu("2 saatlik Pomodoro odak bloğu", "Telefonsuz 2 derin çalışma seansı tamamla", GorevTuru.CUSTOM_TASK, 120, 75, 1.7, Nadirlik.NADIR),
            GorevSablonu("Yatakta telefon kullanma", "Sabah ve gece yatakta ekran açma", GorevTuru.CUSTOM_TASK, 0, 70, 1.5, Nadirlik.NADIR),
            GorevSablonu("Toplam ekran süresi max 150 dk", "Ortalama kullanımını aşağı çek", GorevTuru.TOTAL_SCREEN_UNDER, 150, 75, 1.5, Nadirlik.NADIR)
        )

        val epicPool = listOf(
            GorevSablonu("Toplam ekran süresi max 90 dk", "Yüksek odak günü hedefi", GorevTuru.TOTAL_SCREEN_UNDER, 90, 90, 2.1, Nadirlik.DESTANSI),
            GorevSablonu("Hiç acil durum kullanmadan günü bitir", "Zayıf anda kendine verdiğin sözü tut", GorevTuru.CUSTOM_TASK, 0, 85, 2.2, Nadirlik.DESTANSI),
            GorevSablonu("Tüm gün sosyal medyadan uzak dur", "Tek bir kaydırma bile yapmadan günü kapat", GorevTuru.CUSTOM_TASK, 0, 90, 2.3, Nadirlik.DESTANSI),
            GorevSablonu("Akşam 20:00'den sonra sıfır ekran", "Akşamını tamamen gerçek hayata ayır", GorevTuru.CUSTOM_TASK, 0, 85, 2.1, Nadirlik.DESTANSI),
            GorevSablonu("3 saat kesintisiz üretim", "Sadece kendi hedefine odaklan", GorevTuru.CUSTOM_TASK, 180, 90, 2.2, Nadirlik.DESTANSI)
        )

        val legendaryPool = listOf(
            GorevSablonu("Süper Minimalist: Max 60 dk ekran", "Tüm gün toplam 1 saatin altında kal", GorevTuru.TOTAL_SCREEN_UNDER, 60, 95, 2.8, Nadirlik.EFSANEVI),
            GorevSablonu("Efsanevi Odak: Max 45 dk ekran", "Sadece zorunlu işler için telefonu aç", GorevTuru.TOTAL_SCREEN_UNDER, 45, 95, 3.1, Nadirlik.EFSANEVI),
            GorevSablonu("Tam Gün Dopamin Diyeti", "Oyun, sosyal medya ve video olmadan gün boyu odak", GorevTuru.CUSTOM_TASK, 0, 95, 2.9, Nadirlik.EFSANEVI)
        )

        val mythicPool = listOf(
            GorevSablonu("Mitik Dijital Detoks: Max 30 dk ekran", "Gerçek irade sınavı — tüm gün sadece 30 dk", GorevTuru.TOTAL_SCREEN_UNDER, 30, 100, 3.8, Nadirlik.MITIK),
            GorevSablonu("Zincirleri Kır: Max 20 dk ekran", "Telefonu tamamen araç haline getir", GorevTuru.TOTAL_SCREEN_UNDER, 20, 100, 4.0, Nadirlik.MITIK),
            GorevSablonu("Mitik Monastik Gün", "0 acil durum, 0 gizli sekme, max 40 dk ekran", GorevTuru.TOTAL_SCREEN_UNDER, 40, 100, 3.6, Nadirlik.MITIK)
        )

        return listOf(
            commonPool[rng.nextInt(commonPool.size)],
            rarePool[rng.nextInt(rarePool.size)],
            epicPool[rng.nextInt(epicPool.size)],
            legendaryPool[rng.nextInt(legendaryPool.size)],
            mythicPool[rng.nextInt(mythicPool.size)]
        )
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
        allPermissionsGranted: Boolean = false
    ): VerimlilikOzeti {
        val goals = state.userGoals
        val goalMultiplier = computeGoalMultiplier(goals, past7DayAvgTotalMinutes)

        val todayQuests = state.quests.filter { it.dateIso == todayIso }
        val pastQuests = state.quests.filter { it.dateIso != todayIso }

        val evaluatedToday = todayQuests.map { quest ->
            val potentialXp = (quest.baseXp * quest.difficultyMultiplier).roundToInt()
            val rarity = Nadirlik.fromMultiplier(quest.difficultyMultiplier)
            val (status, currentMin) = when (quest.type) {
                GorevTuru.NO_OPEN -> {
                    val used = todayUsageMinutesByPkg[quest.packageName] ?: 0
                    val ok = used == 0
                    (if (ok) GorevDurumu.COMPLETED else GorevDurumu.FAILED) to used
                }
                GorevTuru.UNDER_LIMIT -> {
                    val used = todayUsageMinutesByPkg[quest.packageName] ?: 0
                    val ok = used <= quest.targetMinutes
                    (if (ok) GorevDurumu.COMPLETED else GorevDurumu.FAILED) to used
                }
                GorevTuru.TOTAL_SCREEN_UNDER -> {
                    val ok = todayTotalMinutes <= quest.targetMinutes
                    (if (ok) GorevDurumu.COMPLETED else GorevDurumu.FAILED) to todayTotalMinutes
                }
                GorevTuru.CUSTOM_TASK -> {
                    (if (quest.manualCompleted) GorevDurumu.COMPLETED else GorevDurumu.FAILED) to 0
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
        val pastCompletedQuests = pastQuests.filter { it.type != GorevTuru.CUSTOM_TASK || it.manualCompleted }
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

        // =========================================================================
        // 4-Component Mathematical Daily Efficiency Score (0..100)
        // =========================================================================

        // 1) Daily Screen Goal Adherence (0..35 pts)
        val goalMin = goals.dailyScreenGoalMinutes.coerceAtLeast(15).toDouble()
        val screenGoalScore = if (todayTotalMinutes <= goalMin) {
            35
        } else {
            val overshoot = (todayTotalMinutes - goalMin) / goalMin.coerceAtLeast(30.0)
            (35.0 * exp(-1.35 * overshoot)).roundToInt().coerceIn(0, 35)
        }

        // 2) 7-Day Historical Trend Score (0..20 pts)
        val trendScore = if (past7DayAvgTotalMinutes >= 15.0) {
            val ratio = todayTotalMinutes.toDouble() / past7DayAvgTotalMinutes
            // <= 0.65 of 7-day avg -> 20 pts; == 1.0 -> 13 pts; >= 1.6 -> 0 pts
            val norm = ((1.6 - ratio) / 0.95).coerceIn(0.0, 1.0)
            (20.0 * norm).roundToInt().coerceIn(0, 20)
        } else {
            // No historical baseline yet: align cleanly with screen goal
            ((screenGoalScore / 35.0) * 20.0).roundToInt().coerceIn(0, 20)
        }

        // 3) Per-App Usage & Goal Compliance Score (0..25 pts)
        val combinedAppTargets = mutableMapOf<String, Int>()
        combinedAppTargets.putAll(goals.appMinuteGoals)
        state.rules.filter { it.enabled && it.targetType == KuralHedefTuru.APP }.forEach { r ->
            when (r.mode) {
                KuralModu.FULL_BLOCK -> combinedAppTargets[r.targetValue] = 0
                KuralModu.DAILY_LIMIT -> combinedAppTargets.putIfAbsent(r.targetValue, r.dailyLimitMinutes)
                else -> Unit
            }
        }

        val appUsageScore = if (combinedAppTargets.isNotEmpty()) {
            val perAppScores = combinedAppTargets.map { (pkg, limitMin) ->
                val used = todayUsageMinutesByPkg[pkg] ?: 0
                when {
                    limitMin <= 0 -> if (used == 0) 1.0 else exp(-0.15 * used)
                    used <= limitMin -> 1.0
                    else -> exp(-1.5 * (used - limitMin).toDouble() / limitMin.coerceAtLeast(10).toDouble())
                }
            }
            (25.0 * perAppScores.average()).roundToInt().coerceIn(0, 25)
        } else {
            // Check healthy distribution: penalize if one single app dominates >60% of heavy usage
            val maxAppMin = todayUsageMinutesByPkg.values.maxOrNull() ?: 0
            val dominance = if (todayTotalMinutes >= 30) maxAppMin.toDouble() / todayTotalMinutes.toDouble() else 0.3
            val health = (1.15 - dominance * 0.5).coerceIn(0.55, 1.0)
            (25.0 * health).roundToInt().coerceIn(0, 25)
        }

        // 4) Quests, Unlocks & Impulse Discipline Score (0..20 pts)
        val totalPotentialQuestXp = evaluatedToday.sumOf { it.potentialXp }
        val questPts = if (totalPotentialQuestXp > 0) {
            10.0 * (todayQuestXp.toDouble() / totalPotentialQuestXp.toDouble())
        } else 7.5

        val unlockPts = if (todayUnlocks <= goals.maxDailyUnlocksGoal) {
            5.0
        } else {
            val over = (todayUnlocks - goals.maxDailyUnlocksGoal).toDouble() / goals.maxDailyUnlocksGoal.coerceAtLeast(15).toDouble()
            (5.0 * exp(-1.2 * over)).coerceIn(0.0, 5.0)
        }

        val incognitoPenalty = if (goals.zeroIncognitoGoal && todayIncognitoBlocked > 0) 1.5 * todayIncognitoBlocked else 0.0
        val emergencyPenalty = 1.2 * todayEmergencyCount
        val resistanceBonus = (todayResistedCount * 0.6).coerceAtMost(2.5)
        val willpowerPts = (4.0 + resistanceBonus - emergencyPenalty - incognitoPenalty).coerceIn(0.0, 5.0)

        val disciplineScore = (questPts + unlockPts + willpowerPts).roundToInt().coerceIn(0, 20)

        val efficiencyScore = (screenGoalScore + trendScore + appUsageScore + disciplineScore).coerceIn(0, 100)
        val efficiencyLabel = when {
            efficiencyScore >= 85 -> "Üst Düzey Verim"
            efficiencyScore >= 70 -> "Güçlü Odak"
            efficiencyScore >= 50 -> "Dengeli Gün"
            else -> "Toparlanma Zamanı"
        }

        // Goal-Multiplied XP calculation
        val impulseXp = totalResistedAllTime * 12
        val todayImpulseXp = todayResistedCount * 12
        val efficiencyBonusXp = (efficiencyScore * 0.5).roundToInt()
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
                efficiencyScore = efficiencyScore,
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

        val breakdown = PuanDagilimi(
            screenGoalScore = screenGoalScore,
            trendScore = trendScore,
            appUsageScore = appUsageScore,
            disciplineScore = disciplineScore,
            goalMultiplier = goalMultiplier,
            past7DayAvgMinutes = past7DayAvgTotalMinutes.roundToInt(),
            dailyGoalMinutes = goals.dailyScreenGoalMinutes
        )

        return VerimlilikOzeti(
            level = level,
            totalXp = totalXp,
            levelProgress = levelProgress,
            xpInCurrentLevel = xpInLevel,
            xpPerLevel = XP_PER_LEVEL,
            todayEarnedXp = todayEarnedXp,
            efficiencyScore = efficiencyScore,
            efficiencyLabel = efficiencyLabel,
            breakdown = breakdown,
            evaluatedTodayQuests = evaluatedToday,
            badges = badges
        )
    }
}
