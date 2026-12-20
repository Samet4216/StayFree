package com.freetime.app.veri

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.serialization.Serializable
import kotlin.math.exp
import kotlin.math.pow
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
) {
    val penaltyXp: Int
        get() = if (status == GorevDurumu.FAILED) (potentialXp * 0.20).roundToInt() else 0
}

data class GorevSablonu(
    val title: String,
    val subtitle: String,
    val type: GorevTuru,
    val targetMinutes: Int,
    val baseXp: Int,
    val multiplier: Double,
    val rarity: Nadirlik
)

@Serializable
data class CokBakilanUygulamaOzeti(
    val packageName: String,
    val appName: String,
    val pastAvgMinutes: Int,
    val todayMinutes: Int,
    val reductionPercent: Int // positive = azaltti, negative = artti
)

@Serializable
data class OdulCezaKalemi(
    val title: String,
    val detail: String,
    val pointsDelta: Int // > 0 odul, < 0 gizli bagimlilik cezasi
)

/**
 * 5-sutunlu 1000 puanlik davranissal verimlilik mimarisi (v3):
 * 250 (Ekran Ozgurlugu) + 150 (Gece Korumasi) + 150 (Gunduz En Aktif Saat Azaltmasi)
 * + 250 (Refleks & Mikro-Kontrol) + 200 (Aliskanlik, Kural & Gorev) = 1000 Puan
 * + gercekci agir ekran / ani sicrama / tane hesabi Reels-Shorts cezalari.
 */
@Serializable
data class PuanDagilimi(
    val screenFreedomScore: Int,     // 0..250 (Daha az ekran baktikca hizlanan odul egrisi)
    val impulseControlScore: Int,    // 0..250 (Refleks ekran acma + mikro-giris dongulerini kirma)
    val circadianScore: Int,         // 0..150 (00:00-06:00 gece korumasi)
    val peakDayHourScore: Int = 0,   // 0..150 (Gunduz 06:00-23:59 en aktif saatin azaltilmasi)
    val habitBreakScore: Int = 0,    // Geriye uyumluluk (disciplineScore icinde birlestirildi)
    val disciplineScore: Int,        // 0..200 (Aliskanlik kirma + kural uyumu + bireysel gorevler)
    val netModifierPoints: Int,      // Odul (+) ve Gizli Bagimlilik Cezalari (-) net toplami
    val modifiers: List<OdulCezaKalemi> = emptyList(),
    val goalMultiplier: Double,      // 1.0..3.5x
    val past7DayAvgMinutes: Int,
    val dailyGoalMinutes: Int,
    val topWatchedApps: List<CokBakilanUygulamaOzeti> = emptyList()
)

@Serializable
data class GunVerimlilikSonucu(
    val points: Int,                 // 0..1000 Puan
    val label: String,
    val breakdown: PuanDagilimi
)

@Serializable
data class GunlukPuanKaydi(
    val dateIso: String,
    val result: GunVerimlilikSonucu,
    val scoringVersion: Int = 1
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
    const val CURRENT_SCORING_VERSION = 4

    const val MAX_SCREEN_FREEDOM = 250
    const val MAX_CIRCADIAN = 150
    const val MAX_PEAK_DAY_HOUR = 150
    const val MAX_IMPULSE_CONTROL = 250
    const val MAX_DISCIPLINE = 200
    const val MAX_HABIT_BREAK = 100

    fun isShortFeedTarget(targetType: KuralHedefTuru): Boolean = when (targetType) {
        KuralHedefTuru.IN_APP_SHORTS,
        KuralHedefTuru.IN_APP_REELS,
        KuralHedefTuru.IN_APP_EXPLORE,
        KuralHedefTuru.IN_APP_FB_REELS,
        KuralHedefTuru.IN_APP_SNAP_SPOTLIGHT,
        KuralHedefTuru.IN_APP_X_FOR_YOU -> true
        else -> false
    }

    fun computeDifficultyMultiplier(pastDailyAvgMinutes: Double): Double {
        val raw = (1.0 + pastDailyAvgMinutes / 30.0).coerceIn(1.0, 4.0)
        return (raw * 10.0).roundToInt() / 10.0
    }

    fun resolveDailyScreenGoalMinutes(
        goals: KullaniciHedefleri,
        past7DayAvgTotalMinutes: Double
    ): Int {
        return if (past7DayAvgTotalMinutes >= 20.0) {
            past7DayAvgTotalMinutes.roundToInt().coerceAtLeast(20)
        } else {
            goals.dailyScreenGoalMinutes.coerceAtLeast(20)
        }
    }

    fun persistedQuestCompletionRatio(quests: List<GunlukGorev>): Double? {
        val potentialXp = quests.sumOf { (it.baseXp * it.difficultyMultiplier).roundToInt() }
        if (potentialXp == 0) return null
        val earnedXp = quests.filter {
            it.outcomeCompleted == true ||
                (it.type == GorevTuru.CUSTOM_TASK && (it.manualAnswer == true || it.manualCompleted))
        }.sumOf { (it.baseXp * it.difficultyMultiplier).roundToInt() }
        return earnedXp.toDouble() / potentialXp.toDouble()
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
     * Yeni Nesil 1000 Puanlik Davranissal Bagimlilik Kirici Motor:
     * - 5 temel sutun her zaman 1000 puana tamamlanir (250 + 250 + 200 + 150 + 150).
     * - Daha az telefon baktikca hizlanan (non-lineer) odul egrisi kullanir.
     * - Kullanicinin farkinda olmadigi gizli bagimliliklari (refleks ekran acma, mikro-giris dongusu,
     *   gece kaydirmasi, sabah dopamin kacirmasi, tunel binge, bagimlilik gocu) tespit edip odul/ceza uygular.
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
        completedQuestsRatio: Double? = null,
        dayUnlocks: Int = 0,
        dayHourlyPoints: List<SaatlikKullanimNoktasi> = emptyList(),
        dayLaunchesByPkg: Map<String, Int> = emptyMap(),
        dayHourlyDataAvailable: Boolean = false,
        dayShortFeedAttempts: Int = 0
    ): GunVerimlilikSonucu {
        val goals = state.userGoals
        val goalMultiplier = computeGoalMultiplier(goals, past7DayAvgTotalMinutes)
        val effectiveGoalMinutes = resolveDailyScreenGoalMinutes(goals, past7DayAvgTotalMinutes)
        val hasAnyData = dayTotalMinutes > 0 || dayResistedCount > 0 || dayEmergencyCount > 0 || dayUnlocks > 0 || dayShortFeedAttempts > 0
        val modifiers = mutableListOf<OdulCezaKalemi>()

        if (!hasAnyData) {
            return GunVerimlilikSonucu(
                points = 0,
                label = "Veri Bekleniyor",
                breakdown = PuanDagilimi(
                    screenFreedomScore = 0,
                    impulseControlScore = 0,
                    circadianScore = 0,
                    peakDayHourScore = 0,
                    habitBreakScore = 0,
                    disciplineScore = 0,
                    netModifierPoints = 0,
                    modifiers = emptyList(),
                    goalMultiplier = goalMultiplier,
                    past7DayAvgMinutes = past7DayAvgTotalMinutes.roundToInt(),
                    dailyGoalMinutes = effectiveGoalMinutes,
                    topWatchedApps = emptyList()
                )
            )
        }

        val isHealthyScreenDay = dayTotalMinutes <= effectiveGoalMinutes && dayTotalMinutes < 300

        // =========================================================================
        // 1) EKRAN OZGURLUGU & TOPLAM SURE (0..250 Puan — Gercek 7 Gunluk Ortalamaya Gore Dengeli)
        // =========================================================================
        val realBaseline = effectiveGoalMinutes.coerceAtLeast(30).toDouble()
        val usageRatio = dayTotalMinutes.toDouble() / realBaseline
        val rawScreenScore = when {
            usageRatio <= 0.40 -> MAX_SCREEN_FREEDOM
            usageRatio <= 1.0 -> {
                val savedFrac = ((1.0 - usageRatio) / 0.60).coerceIn(0.0, 1.0)
                val curved = savedFrac.pow(1.15)
                (145.0 + 105.0 * curved).roundToInt()
            }
            else -> {
                // Ortalamayi asinca aninda sifirlanmaz, dengeli sekilde duser (%20 asim ~115p, %50 ~82p, 2x ~46p)
                (145.0 * exp(-1.15 * (usageRatio - 1.0))).roundToInt()
            }
        }.coerceIn(0, MAX_SCREEN_FREEDOM)

        // Uzun sureli gunler (6s+, 8s+, 10s+) sifira dusmez ama yuksek puan da toplayamaz
        val longDayCap = when {
            dayTotalMinutes >= 600 -> 45
            dayTotalMinutes >= 480 -> 90
            dayTotalMinutes >= 360 -> 140
            else -> MAX_SCREEN_FREEDOM
        }
        val screenFreedomScore = rawScreenScore.coerceAtMost(longDayCap)

        // Aliskanliga gore dinamik odul ve cezalar (7 gunluk kisisel ortalamaya gore olceklenir)
        val habitBaseline = if (past7DayAvgTotalMinutes >= 30.0) {
            past7DayAvgTotalMinutes
        } else {
            effectiveGoalMinutes.coerceAtLeast(45).toDouble()
        }
        val habitDiffMin = dayTotalMinutes - habitBaseline
        val habitDiffRatio = habitDiffMin / habitBaseline.coerceAtLeast(30.0)

        if (dayTotalMinutes > 0 && habitDiffRatio <= -0.20 && (-habitDiffMin) >= 20.0) {
            val savedPct = ((-habitDiffRatio) * 100.0).roundToInt().coerceIn(20, 95)
            val habitReward = (((-habitDiffRatio) - 0.10) * 90.0).roundToInt().coerceIn(15, 50)
            modifiers += OdulCezaKalemi(
                title = "Alışkanlık Azaltma Ödülü (-%$savedPct)",
                detail = "7 günlük ortalaman ${habitBaseline.roundToInt()} dk iken bugün $dayTotalMinutes dk (-${(-habitDiffMin).roundToInt()} dk)",
                pointsDelta = +habitReward
            )
        } else if (isHealthyScreenDay && usageRatio <= 0.50 && dayTotalMinutes > 0) {
            modifiers += OdulCezaKalemi(
                title = "Minimalist Ekran Ödülü",
                detail = "Hedefinin yarısından az ekran kullandın",
                pointsDelta = +35
            )
        }

        // Aliskanlik asimina gore dinamik ceza (kendi ortalamasini %25+ ve +30 dk asarsa)
        if (habitDiffRatio >= 0.25 && habitDiffMin >= 30.0) {
            val overPct = (habitDiffRatio * 100.0).roundToInt()
            val habitPenalty = -((habitDiffRatio * 75.0) + (habitDiffMin * 0.15)).roundToInt().coerceIn(15, 95)
            modifiers += OdulCezaKalemi(
                title = "Alışkanlık Aşımı (+%$overPct)",
                detail = "Ortalaman ${habitBaseline.roundToInt()} dk iken bugün $dayTotalMinutes dk (+${habitDiffMin.roundToInt()} dk)",
                pointsDelta = habitPenalty
            )
        } else if (dayTotalMinutes >= 480) {
            val heavyPenalty = if (dayTotalMinutes >= 600) -80 else -45
            modifiers += OdulCezaKalemi(
                title = "Ağır Ekran Yükü (${dayTotalMinutes / 60}+ saat)",
                detail = "Bugün ${dayTotalMinutes / 60}s ${dayTotalMinutes % 60}dk ekran kullanımı",
                pointsDelta = heavyPenalty
            )
        }

        // =========================================================================
        // 2) GIZLI BAGIMLILIK KIRICI: REFLEKS & MIKRO-KONTROL DISIPLINI (0..250 Puan)
        // =========================================================================
        // Kullanicinin farkinda olmadan telefonu surekli acip kapatmasini ve 1-2 dk'lik mikro-girislerini yakalar.
        val unlockGoal = goals.maxDailyUnlocksGoal.coerceAtLeast(10).toDouble()
        val unlockScore = if (dayUnlocks > 0) {
            val uRatio = dayUnlocks.toDouble() / unlockGoal
            when {
                uRatio <= 0.45 -> 150
                uRatio <= 1.0 -> (90.0 + 60.0 * ((1.0 - uRatio) / 0.55)).roundToInt()
                else -> (90.0 * exp(-1.6 * (uRatio - 1.0))).roundToInt()
            }
        } else {
            // Unlock verisi henuz yoksa ekran ozgurlugune orantili dengeli taban
            (150.0 * (screenFreedomScore.toDouble() / MAX_SCREEN_FREEDOM)).roundToInt()
        }.coerceIn(0, 150)

        // Mikro-giris dongusu tespiti: Bir uygulamayi gunde >= 8 kez acip ortalama < 2.2 dk bakmak = refleks kontrol!
        val microLoopApps = dayLaunchesByPkg.entries.mapNotNull { (pkg, launches) ->
            if (launches >= 8) {
                val mins = dayUsageMinutesByPkg[pkg] ?: 0
                val avgMinPerLaunch = mins.toDouble() / launches.toDouble()
                if (avgMinPerLaunch <= 2.3) {
                    Triple(appLabelsByPkg[pkg] ?: pkg, launches, avgMinPerLaunch)
                } else null
            } else null
        }.sortedByDescending { it.second }

        val totalLaunches = dayLaunchesByPkg.values.sum()
        val microControlScore = when {
            dayLaunchesByPkg.isEmpty() -> (100.0 * (screenFreedomScore.toDouble() / MAX_SCREEN_FREEDOM)).roundToInt()
            microLoopApps.isEmpty() && totalLaunches <= 45 -> 100
            microLoopApps.isEmpty() -> (100.0 * exp(-0.012 * (totalLaunches - 45).coerceAtLeast(0))).roundToInt()
            else -> {
                val loopPenalty = microLoopApps.sumOf { (it.second - 6).coerceAtLeast(1) * 5 }
                (90 - loopPenalty).coerceIn(10, 90)
            }
        }.coerceIn(0, 100)

        val impulseControlScore = (unlockScore + microControlScore).coerceIn(0, MAX_IMPULSE_CONTROL)

        if (isHealthyScreenDay && dayUnlocks > 0 && dayUnlocks <= (unlockGoal * 0.55).roundToInt()) {
            modifiers += OdulCezaKalemi(
                title = "Sakin El Refleksi",
                detail = "Günde sadece $dayUnlocks kez ekran açtın",
                pointsDelta = +25
            )
        } else if (dayUnlocks > (unlockGoal * 1.35).roundToInt()) {
            val penalty = (-((dayUnlocks - unlockGoal) * 0.9).roundToInt()).coerceIn(-55, -15)
            modifiers += OdulCezaKalemi(
                title = "Refleks Telefon Kontrolü",
                detail = "$dayUnlocks ekran açma (hedef ${unlockGoal.toInt()}) — farkında olmadan kontrol dürtüsü",
                pointsDelta = penalty
            )
        }

        if (microLoopApps.isNotEmpty()) {
            val topLoop = microLoopApps.first()
            modifiers += OdulCezaKalemi(
                title = "Mikro-Giriş Döngüsü Yakalandı",
                detail = "${topLoop.first} uygulamasını ${topLoop.second} kez kısa kısa açtın",
                pointsDelta = -25
            )
        }

        // =========================================================================
        // 3) GECE KORUMASI (0..150 Puan) + GUNDUZ EN AKTIF SAAT AZALTMASI (0..150 Puan)
        // =========================================================================
        val hasHourlySamples = dayHourlyPoints.any { it.minutes > 0f }
        val hasHourlyContext = dayHourlyDataAvailable || hasHourlySamples

        // 3A) Gece Korumasi (00:00-06:00): 150 puandan baslar, her gece dakikasi -1.5 puan duser
        val nightMinutes = dayHourlyPoints
            .filter { it.hour in 0..5 }
            .sumOf { it.minutes.toDouble() }
        val circadianScore = (MAX_CIRCADIAN - (nightMinutes * 1.5).roundToInt()).coerceIn(0, MAX_CIRCADIAN)

        // 3B) Telefonsuz Kesintisiz Odak (Gunduz 06:00-23:59):
        // En uzun kesintisiz telefonsuz saat blogu (0..90 puan) + toplam ekransiz saat sayisi (0..60 puan) = 150
        val daytimeHours = dayHourlyPoints.filter { it.hour in 6..23 }.sortedBy { it.hour }
        var longestPhoneFreeBlock = 0
        val peakDayHourScore = if (hasHourlyContext && daytimeHours.isNotEmpty()) {
            val cleanHours = daytimeHours.count { it.minutes <= 2f }
            var currentBlock = 0
            for (pt in daytimeHours) {
                if (pt.minutes <= 2f) {
                    currentBlock++
                    if (currentBlock > longestPhoneFreeBlock) longestPhoneFreeBlock = currentBlock
                } else {
                    currentBlock = 0
                }
            }
            val blockPart = when {
                longestPhoneFreeBlock >= 4 -> 90
                longestPhoneFreeBlock == 3 -> 70
                longestPhoneFreeBlock == 2 -> 45
                longestPhoneFreeBlock == 1 -> 20
                else -> 0
            }
            val countPart = ((cleanHours.coerceAtMost(8) / 8.0) * 60.0).roundToInt()
            (blockPart + countPart).coerceIn(0, MAX_PEAK_DAY_HOUR)
        } else {
            (MAX_PEAK_DAY_HOUR * (screenFreedomScore.toDouble() / MAX_SCREEN_FREEDOM)).roundToInt()
        }

        if (hasHourlyContext && daytimeHours.isNotEmpty()) {
            if (isHealthyScreenDay && longestPhoneFreeBlock >= 4) {
                modifiers += OdulCezaKalemi(
                    title = "Kesintisiz Odak Bloğu ($longestPhoneFreeBlock saat)",
                    detail = "Gündüz aralıksız $longestPhoneFreeBlock saat telefonsuz kaldın",
                    pointsDelta = +25
                )
            } else if (longestPhoneFreeBlock == 0 && dayTotalMinutes >= 90) {
                modifiers += OdulCezaKalemi(
                    title = "Kesintisiz Odak Yok",
                    detail = "Gündüz aralıksız 1 saat bile telefonsuz kalamadın",
                    pointsDelta = -25
                )
            }
        }

        val daytimePeakPoint = daytimeHours.maxByOrNull { it.minutes }
        val peakDayMin = daytimePeakPoint?.minutes?.toDouble() ?: 0.0

        if (hasHourlyContext && dayHourlyPoints.isNotEmpty()) {
            val morningMinutes = dayHourlyPoints
                .filter { it.hour in 6..7 }
                .sumOf { it.minutes.toDouble() }
            if (morningMinutes >= 30.0) {
                modifiers += OdulCezaKalemi(
                    title = "Sabah Dopamin Tuzağı",
                    detail = "Sabah 06:00 - 08:00 arası ${morningMinutes.roundToInt()} dk ekran",
                    pointsDelta = -15
                )
            }
            if (daytimePeakPoint != null && peakDayMin >= 45.0) {
                modifiers += OdulCezaKalemi(
                    title = "Tünel Kaydırma (Binge) Blok",
                    detail = "%02d:00 saatinde ${peakDayMin.roundToInt()} dk kesintisiz ekran".format(daytimePeakPoint.hour),
                    pointsDelta = -20
                )
            }
        }

        // =========================================================================
        // 4) ALISKANLIK KIRMA & BAGIMLILIK GOCU TESPITI (0..150 Puan)
        // =========================================================================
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
                appName = appLabelsByPkg[pkg] ?: pkg,
                pastAvgMinutes = avgRounded,
                todayMinutes = todayMin,
                reductionPercent = reductionPct
            )
        }

        val displacedApp = topHistorical.firstOrNull { (pkg, pastAvg) ->
            pastAvg >= 30.0 && (dayUsageMinutesByPkg[pkg] ?: 0) <= pastAvg * 0.5
        }
        val migratedApp = if (displacedApp == null) {
            null
        } else {
            dayUsageMinutesByPkg.entries
                .filter { (pkg, todayMin) ->
                    val pastAvg = past7DayAvgByPkg[pkg] ?: 0.0
                    pkg != displacedApp.key &&
                        isAttentionAppPackage(pkg) &&
                        todayMin >= 25 &&
                        (pastAvg < 10.0 || todayMin >= pastAvg * 1.85)
                }
                .maxByOrNull { it.value }
        }

        val habitBreakBase = if (topHistorical.isNotEmpty()) {
            val scores = topHistorical.map { (pkg, avgMin) ->
                val todayMin = dayUsageMinutesByPkg[pkg] ?: 0
                val ratio = todayMin.toDouble() / avgMin.coerceAtLeast(1.0)
                when {
                    ratio <= 0.35 -> 1.0
                    ratio <= 1.0 -> 0.50 + 0.50 * ((1.0 - ratio) / 0.65).pow(1.2)
                    else -> (0.50 * exp(-1.8 * (ratio - 1.0))).coerceAtLeast(0.0)
                }
            }
            (MAX_HABIT_BREAK * scores.average()).roundToInt().coerceIn(0, MAX_HABIT_BREAK)
        } else {
            (MAX_HABIT_BREAK * (screenFreedomScore.toDouble() / MAX_SCREEN_FREEDOM)).roundToInt()
        }

        val habitBreakScore = if (migratedApp != null && displacedApp != null && past7DayAvgByPkg.isNotEmpty()) {
            val sourceName = appLabelsByPkg[displacedApp.key] ?: displacedApp.key
            val sourceReduction = (displacedApp.value - (dayUsageMinutesByPkg[displacedApp.key] ?: 0))
                .roundToInt()
                .coerceAtLeast(0)
            val destinationName = appLabelsByPkg[migratedApp.key] ?: migratedApp.key
            val destinationIncrease = (migratedApp.value - (past7DayAvgByPkg[migratedApp.key] ?: 0.0))
                .roundToInt()
                .coerceAtLeast(0)
            modifiers += OdulCezaKalemi(
                title = "Kullanım Kayması Raporu",
                detail = "$sourceName ${sourceReduction} dk azaldı • $destinationName ${destinationIncrease} dk arttı",
                pointsDelta = 0
            )
            habitBreakBase
        } else {
            // Cok bakilan aliskanlik uygulamalarinda gercek azalma / artis odul & cezasi
            val heavyHabits = topHistorical.filter { it.value >= 15.0 }
            if (heavyHabits.isNotEmpty() && dayTotalMinutes > 0) {
                val avgPast = heavyHabits.sumOf { it.value }
                val avgToday = heavyHabits.sumOf { (dayUsageMinutesByPkg[it.key] ?: 0).toDouble() }
                val delta = avgToday - avgPast
                val ratio = delta / avgPast.coerceAtLeast(1.0)
                if (ratio <= -0.35 && (-delta) >= 15.0) {
                    val pct = ((-ratio) * 100.0).roundToInt().coerceIn(35, 100)
                    val bonus = ((-ratio) * 45.0).roundToInt().coerceIn(15, 40)
                    modifiers += OdulCezaKalemi(
                        title = "Alışkanlık Kırma Ödülü (-%$pct)",
                        detail = "En çok baktığın uygulamalarda ort. ${avgPast.roundToInt()} dk → ${avgToday.roundToInt()} dk",
                        pointsDelta = +bonus
                    )
                } else if (ratio >= 0.45 && delta >= 20.0) {
                    val pct = (ratio * 100.0).roundToInt()
                    val pen = -(ratio * 40.0).roundToInt().coerceIn(15, 45)
                    modifiers += OdulCezaKalemi(
                        title = "Alışkanlık Nüksü (+%$pct)",
                        detail = "Çok baktığın uygulamalarda ort. ${avgPast.roundToInt()} dk → ${avgToday.roundToInt()} dk",
                        pointsDelta = pen
                    )
                }
            }
            habitBreakBase
        }

        // =========================================================================
        // 5) KURAL, DURTU & GOREV DISIPLINI (0..150 Puan)
        // =========================================================================
        // Gorev olmasa bile kural uyumu + temiz disiplinle tam 150/150 alinabilir (900'de takilma biter!)
        val blockedTargets = mutableMapOf<String, Int>()
        blockedTargets.putAll(goals.appMinuteGoals)
        state.rules.filter { it.enabled && it.targetType == KuralHedefTuru.APP }.forEach { r ->
            when (r.mode) {
                KuralModu.FULL_BLOCK -> blockedTargets[r.targetValue] = 0
                KuralModu.DAILY_LIMIT -> blockedTargets.putIfAbsent(r.targetValue, r.dailyLimitMinutes)
                else -> Unit
            }
        }

        val ruleComplianceRatio = if (blockedTargets.isNotEmpty()) {
            blockedTargets.map { (pkg, limitMin) ->
                val used = dayUsageMinutesByPkg[pkg] ?: 0
                when {
                    limitMin <= 0 -> if (used == 0) 1.0 else exp(-0.22 * used)
                    used <= limitMin -> 1.0
                    else -> exp(-1.6 * (used - limitMin).toDouble() / limitMin.coerceAtLeast(10).toDouble())
                }
            }.average()
        } else {
            if (dayEmergencyCount == 0 && dayIncognitoBlocked == 0) 1.0 else 0.6
        }

        val resistanceBoost = (dayResistedCount * 12).coerceAtMost(35)
        val ruleQuestPart = if (completedQuestsRatio != null) {
            val rulePart = (60.0 * ruleComplianceRatio).roundToInt()
            val questPart = (40.0 * completedQuestsRatio.coerceIn(0.0, 1.0)).roundToInt()
            (rulePart + questPart).coerceIn(0, 100)
        } else {
            val rulePart = (85.0 * ruleComplianceRatio).roundToInt()
            (rulePart + (resistanceBoost / 2)).coerceIn(0, 100)
        }
        val disciplineScore = (habitBreakScore + ruleQuestPart).coerceIn(0, MAX_DISCIPLINE)

        // Kisa video / akis (Reels, Shorts, Kesfet, Spotlight, X Sana Ozel) TANE HESABI ceza (-2 puan/adet)
        if (dayShortFeedAttempts > 0) {
            val shortPenalty = -(dayShortFeedAttempts * 2).coerceAtMost(60)
            modifiers += OdulCezaKalemi(
                title = "Kısa Video / Akış İhlali ($dayShortFeedAttempts adet)",
                detail = "Reels/Shorts/Keşfet girişi • adet başı -2 puan",
                pointsDelta = shortPenalty
            )
        }

        if (isHealthyScreenDay && dayEmergencyCount == 0 && dayIncognitoBlocked == 0 && dayShortFeedAttempts == 0) {
            modifiers += OdulCezaKalemi(
                title = "Sıfır Kırılma Disiplini",
                detail = "Acil durum, gizli sekme ve kısa video ihlali yok",
                pointsDelta = +25
            )
        } else {
            if (dayEmergencyCount > 0) {
                modifiers += OdulCezaKalemi(
                    title = "Acil Durum İhlali ($dayEmergencyCount adet)",
                    detail = "$dayEmergencyCount kez kural kilidini açtın • adet başı -30 puan",
                    pointsDelta = -(dayEmergencyCount * 30).coerceAtMost(120)
                )
            }
            if (dayIncognitoBlocked > 0) {
                modifiers += OdulCezaKalemi(
                    title = "Gizli Sekme Denemesi ($dayIncognitoBlocked adet)",
                    detail = "$dayIncognitoBlocked kez gizli sekme engellendi • adet başı -25 puan",
                    pointsDelta = -(dayIncognitoBlocked * 25).coerceAtMost(100)
                )
            }
        }

        val baseSum = screenFreedomScore + impulseControlScore + circadianScore +
            peakDayHourScore + disciplineScore
        val netMod = modifiers.sumOf { it.pointsDelta }.coerceIn(-280, 120)
        val totalPoints = (baseSum + netMod).coerceIn(0, 1000)

        return GunVerimlilikSonucu(
            points = totalPoints,
            label = labelForPoints(totalPoints),
            breakdown = PuanDagilimi(
                screenFreedomScore = screenFreedomScore,
                impulseControlScore = impulseControlScore,
                circadianScore = circadianScore,
                peakDayHourScore = peakDayHourScore,
                habitBreakScore = habitBreakScore,
                disciplineScore = disciplineScore,
                netModifierPoints = netMod,
                modifiers = modifiers.sortedBy { it.pointsDelta },
                goalMultiplier = goalMultiplier,
                past7DayAvgMinutes = past7DayAvgTotalMinutes.roundToInt(),
                dailyGoalMinutes = effectiveGoalMinutes,
                topWatchedApps = topWatchedApps
            )
        )
    }

    fun labelForPoints(points: Int): String = when {
        points >= 750 -> "Süper Gün"
        points >= 500 -> "İyi Gün"
        points >= 250 -> "Orta Gün"
        points > 0 -> "Zorlu Gün"
        else -> "Veri Bekleniyor"
    }

    private fun isAttentionAppPackage(packageName: String): Boolean {
        val normalized = packageName.lowercase(java.util.Locale.ROOT)
        return listOf(
            "instagram",
            "youtube",
            "tiktok",
            "facebook",
            "snapchat",
            "twitter",
            "reddit",
            "pinterest",
            "threads",
            "twitch",
            "netflix"
        ).any { normalized.contains(it) }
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
        todayHourlyPoints: List<SaatlikKullanimNoktasi> = emptyList(),
        todayLaunchesByPkg: Map<String, Int> = emptyMap(),
        todayHourlyDataAvailable: Boolean = false,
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
            val finalizedStatus = if (isScoreRevealed) {
                quest.outcomeCompleted?.let { if (it) GorevDurumu.COMPLETED else GorevDurumu.FAILED }
            } else {
                null
            }
            val (status, currentMin) = when (quest.type) {
                GorevTuru.NO_OPEN -> {
                    val used = todayUsageMinutesByPkg[quest.packageName] ?: 0
                    val launches = todayLaunchesByPkg[quest.packageName] ?: 0
                    val st = finalizedStatus ?: when {
                        used > 0 || launches > 0 -> GorevDurumu.FAILED
                        isScoreRevealed -> GorevDurumu.COMPLETED
                        else -> GorevDurumu.IN_PROGRESS
                    }
                    st to used
                }
                GorevTuru.UNDER_LIMIT -> {
                    val used = todayUsageMinutesByPkg[quest.packageName] ?: 0
                    val st = finalizedStatus ?: when {
                        used > quest.targetMinutes -> GorevDurumu.FAILED
                        isScoreRevealed -> GorevDurumu.COMPLETED
                        else -> GorevDurumu.IN_PROGRESS
                    }
                    st to used
                }
                GorevTuru.TOTAL_SCREEN_UNDER -> {
                    val st = finalizedStatus ?: when {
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
        val todayQuestPenaltyXp = evaluatedToday.sumOf { it.penaltyXp }
        val pastCompletedQuests = pastQuests.filter {
            it.outcomeCompleted == true ||
                (it.type == GorevTuru.CUSTOM_TASK && (it.manualAnswer == true || it.manualCompleted))
        }
        val pastQuestXp = pastCompletedQuests.sumOf { (it.baseXp * it.difficultyMultiplier).roundToInt() }

        val totalResistedAllTime = state.totalResistedCount ?: state.events.count { it.actionTaken == EngelAksiyonu.EXITED }
        val totalIncognitoBlocked = state.totalIncognitoBlockedCount
            ?: state.events.count { it.targetType == KuralHedefTuru.INCOGNITO }
        val todayIncognitoBlocked = state.events.count {
            it.targetType == KuralHedefTuru.INCOGNITO &&
                Instant.ofEpochMilli(it.timestampMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .toString() == todayIso
        }
        val todayShortFeedAttempts = state.events.count {
            isShortFeedTarget(it.targetType) &&
                Instant.ofEpochMilli(it.timestampMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .toString() == todayIso
        }

        val totalPotentialQuestXp = evaluatedToday.sumOf { it.potentialXp }
        val questRatio = if (totalPotentialQuestXp > 0) {
            todayQuestXp.toDouble() / totalPotentialQuestXp.toDouble()
        } else null

        val calculatedDayResult = evaluateDayScore(
            state = state,
            dayUsageMinutesByPkg = todayUsageMinutesByPkg,
            dayTotalMinutes = todayTotalMinutes,
            past7DayAvgTotalMinutes = past7DayAvgTotalMinutes,
            past7DayAvgByPkg = past7DayAvgByPkg,
            appLabelsByPkg = appLabelsByPkg,
            dayResistedCount = todayResistedCount,
            dayEmergencyCount = todayEmergencyCount,
            dayIncognitoBlocked = todayIncognitoBlocked,
            completedQuestsRatio = questRatio,
            dayUnlocks = todayUnlocks,
            dayHourlyPoints = todayHourlyPoints,
            dayLaunchesByPkg = todayLaunchesByPkg,
            dayHourlyDataAvailable = todayHourlyDataAvailable,
            dayShortFeedAttempts = todayShortFeedAttempts
        )
        val dayResult = if (isScoreRevealed) {
            state.dailyScoreSnapshots.firstOrNull { it.dateIso == todayIso }?.result ?: calculatedDayResult
        } else {
            calculatedDayResult
        }

        val goalMultiplier = dayResult.breakdown.goalMultiplier
        val impulseXp = totalResistedAllTime * 12
        val todayImpulseXp = todayResistedCount * 12
        val efficiencyBonusXp = if (isScoreRevealed) (dayResult.points * 0.1).roundToInt() else 0
        val pastEfficiencyBonusXp = state.dailyScoreSnapshots
            .filter { it.dateIso != todayIso }
            .sumOf { snap ->
                ((snap.result.points * 0.1).roundToInt() * snap.result.breakdown.goalMultiplier).roundToInt()
            }
        val todayEarnedXp =
            ((todayQuestXp + todayImpulseXp + efficiencyBonusXp) * goalMultiplier).roundToInt() - todayQuestPenaltyXp
        val totalXp = (todayEarnedXp + pastQuestXp + pastEfficiencyBonusXp + (impulseXp - todayImpulseXp)).coerceAtLeast(0)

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
