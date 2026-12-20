package com.freetime.app.arayuz.ekranlar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.arayuz.bilesenler.BolumBasligi
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.bilesenler.kullanimCubuguRengi
import com.freetime.app.arayuz.tema.CubukDusuk
import com.freetime.app.arayuz.tema.CubukKritik
import com.freetime.app.arayuz.tema.CubukOrta
import com.freetime.app.arayuz.tema.CubukYuksek
import com.freetime.app.arayuz.tema.InceCerceve
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.OrmanCerceve
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.TehlikeKapsayici
import com.freetime.app.arayuz.tema.TehlikeYumusak
import com.freetime.app.arayuz.tema.UyariKapsayici
import com.freetime.app.arayuz.tema.UyariKehribar
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.veri.EngelAksiyonu
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.UygulamaKullanimIstatistigi
import com.freetime.app.veri.VerimlilikMotoru
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.roundToInt

private data class GunlukTrendVerisi(
    val date: LocalDate,
    val totalMinutes: Int,
    val metGoal: Boolean,
    val score: Int = 0
)

private data class BahaneOzeti(
    val reason: String,
    val count: Int,
    val totalMinutes: Int,
    val topApp: String
)

private data class UygulamaHaftalikDegisim(
    val packageName: String,
    val appName: String,
    val thisWeekMinutes: Int,
    val lastWeekMinutes: Int,
    val deltaMinutes: Int, // < 0 azaldi (azaltilan bagimlilik), > 0 artti (kazanilan/artan bagimlilik)
    val changePercent: Int?
)

private data class HaftalikKarneVerisi(
    val avgScore: Int,
    val bestDayLabel: String,
    val bestDayScore: Int,
    val bestDayMinutes: Int,
    val hardestDayLabel: String,
    val hardestDayScore: Int,
    val savedMinutesVsLastWeek: Int, // > 0 kurtarildi, < 0 artti
    val thisWeekRangeLabel: String,
    val lastWeekRangeLabel: String,
    val reducedAddictions: List<UygulamaHaftalikDegisim>,
    val gainedAddictions: List<UygulamaHaftalikDegisim>,
    val dominantTrapTitle: String?,
    val dominantTrapDays: Int,
    val dominantTrapPenalty: Int
)

private data class AnalizVeriPaketi(
    val last30Days: List<GunlukTrendVerisi>,
    val thisWeekTotalMin: Int,
    val lastWeekTotalMin: Int,
    val weeklyChangePercent: Int?,
    val fourWeekAvgMin: List<Int>,
    val weeklyReportCard: HaftalikKarneVerisi,
    val weeklyHourlyTotalMs: LongArray,
    val weeklyAppsByHour: Map<Int, List<UygulamaKullanimIstatistigi>>
)

@Composable
fun AnalizEkrani(
    state: UygulamaDurumu,
    refreshTick: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dailyGoalMin = state.userGoals.dailyScreenGoalMinutes.coerceAtLeast(15)

    var trendData by remember { mutableStateOf<AnalizVeriPaketi?>(null) }
    var selectedWeekOffset by remember { mutableIntStateOf(0) } // 0=Bu Hafta, 1=Geçen Hafta, 2=2 Hf Önce, 3=3 Hf Önce
    var selectedWeeklyHour by remember { mutableStateOf<Int?>(null) }
    var showArchivedWeeks by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(refreshTick, selectedWeekOffset, dailyGoalMin, state.events.size, state.rules.size) {
        selectedWeeklyHour = null
        trendData = withContext(Dispatchers.IO) {
            val today = LocalDate.now()
            val zone = ZoneId.systemDefault()
            val past7Summary = KullanimIstatistikYardimcisi.getPast7DaySummary(context)
            val pastAvgTotal = past7Summary.avgTotalMinutes
            val pastAvgByPkg = past7Summary.avgMinutesByPackage

            val weekStartOff = selectedWeekOffset * 7
            val weekEndOff = weekStartOff + 6
            val prevWeekStartOff = weekStartOff + 7
            val prevWeekEndOff = weekStartOff + 13
            val maxLookback = maxOf(29, prevWeekEndOff)

            val trapCounts = mutableMapOf<String, Pair<Int, Int>>() // title -> (days, totalPenalty)
            val weeklyHourTotals = LongArray(24)
            val weeklyHourAppTotals = Array(24) { mutableMapOf<String, Pair<String, Long>>() } // pkg -> (appName, totalMs)
            val thisWeekAppMs = mutableMapOf<String, Long>()
            val lastWeekAppMs = mutableMapOf<String, Long>()
            val appNameByPkg = mutableMapOf<String, String>()

            val days = (maxLookback downTo 0).map { offset ->
                val d = today.minusDays(offset.toLong())
                val rep = KullanimIstatistikYardimcisi.getUsageReportForRange(context, d, d)
                val mins = (rep.totalMillis / 60_000L).toInt()
                var dayScore = 0

                if (offset in weekStartOff..weekEndOff) {
                    rep.apps.forEach { app ->
                        thisWeekAppMs[app.packageName] = (thisWeekAppMs[app.packageName] ?: 0L) + app.totalMillis
                        appNameByPkg[app.packageName] = app.appName
                    }
                } else if (offset in prevWeekStartOff..prevWeekEndOff) {
                    rep.apps.forEach { app ->
                        lastWeekAppMs[app.packageName] = (lastWeekAppMs[app.packageName] ?: 0L) + app.totalMillis
                        appNameByPkg.putIfAbsent(app.packageName, app.appName)
                    }
                }

                // Compute full behavioral score & aggregate 7-day hourly totals for the selected week
                if (offset in weekStartOff..weekEndOff) {
                    for (h in 0..23) {
                        val hApps = rep.appsByHour[h].orEmpty()
                        for (app in hApps) {
                            weeklyHourTotals[h] += app.totalMillis
                            val prev = weeklyHourAppTotals[h][app.packageName]
                            weeklyHourAppTotals[h][app.packageName] = app.appName to ((prev?.second ?: 0L) + app.totalMillis)
                        }
                    }
                    val dayEvents = state.events.filter {
                        Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() == d
                    }
                    val usageMap = rep.apps.associate { it.packageName to (it.totalMillis / 60_000L).toInt() }
                    val launchMap = rep.apps.associate { it.packageName to it.launchCount }
                    val res = VerimlilikMotoru.evaluateDayScore(
                        state = state,
                        dayUsageMinutesByPkg = usageMap,
                        dayTotalMinutes = mins,
                        past7DayAvgTotalMinutes = pastAvgTotal,
                        past7DayAvgByPkg = pastAvgByPkg,
                        dayResistedCount = dayEvents.count { it.actionTaken == EngelAksiyonu.EXITED },
                        dayEmergencyCount = dayEvents.count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED },
                        dayIncognitoBlocked = dayEvents.count { it.targetType == KuralHedefTuru.INCOGNITO },
                        dayUnlocks = rep.unlockCount,
                        dayHourlyPoints = rep.hourlyPoints,
                        dayLaunchesByPkg = launchMap,
                        dayHourlyDataAvailable = rep.hourlyDataAvailable,
                        dayShortFeedAttempts = dayEvents.count { VerimlilikMotoru.isShortFeedTarget(it.targetType) }
                    )
                    dayScore = res.points
                    res.breakdown.modifiers
                        .filter { it.pointsDelta < 0 }
                        .forEach { mod ->
                            val prev = trapCounts[mod.title] ?: (0 to 0)
                            trapCounts[mod.title] = (prev.first + 1) to (prev.second + mod.pointsDelta)
                        }
                }

                GunlukTrendVerisi(
                    date = d,
                    totalMinutes = mins,
                    metGoal = mins in 1..dailyGoalMin,
                    score = dayScore
                )
            }

            val thisWeekDays = days.dropLast(weekStartOff).takeLast(7)
            val lastWeekDays = days.dropLast(prevWeekStartOff).takeLast(7)
            val thisWeekActiveDays = thisWeekDays.count { it.totalMinutes > 0 }.coerceAtLeast(1)
            val lastWeekActiveDays = lastWeekDays.count { it.totalMinutes > 0 }.coerceAtLeast(1)
            val thisWeek = thisWeekDays.sumOf { it.totalMinutes }
            val lastWeek = lastWeekDays.sumOf { it.totalMinutes }
            val thisWeekDailyAvg = (thisWeek.toDouble() / thisWeekActiveDays).roundToInt()
            val lastWeekDailyAvg = if (lastWeek > 0) (lastWeek.toDouble() / lastWeekActiveDays).roundToInt() else 0
            val savedVsLastWeek = (lastWeekDailyAvg - thisWeekDailyAvg) * 7 // fair weekly equivalent based on daily averages
            val changePct = if (lastWeekDailyAvg >= 10) {
                (((thisWeekDailyAvg - lastWeekDailyAvg).toDouble() / lastWeekDailyAvg.toDouble()) * 100.0).roundToInt()
            } else null

            val scoredWeekDays = thisWeekDays.filter { it.score > 0 }
            val avgWeekScore = if (scoredWeekDays.isNotEmpty()) scoredWeekDays.map { it.score }.average().roundToInt() else 0
            val bestDay = scoredWeekDays.maxByOrNull { it.score }
            val hardestDay = scoredWeekDays.minByOrNull { it.score }
            val topTrap = trapCounts.entries.maxByOrNull { it.value.first * 1000 + abs(it.value.second) }

            // Bagimlilik karari TOPLAM sureye gore degil, GUNLUK ORTALAMA sureye gore verilir!
            // Esik: en az 20 dk/gun ortalama ve en az 5 dk/gun ortalama degisim.
            val allComparedPkgs = thisWeekAppMs.keys + lastWeekAppMs.keys
            val appChanges = allComparedPkgs.mapNotNull { pkg ->
                val thisAvgMin = ((thisWeekAppMs[pkg] ?: 0L) / 60_000.0 / thisWeekActiveDays).roundToInt()
                val lastAvgMin = ((lastWeekAppMs[pkg] ?: 0L) / 60_000.0 / lastWeekActiveDays).roundToInt()
                val deltaAvg = thisAvgMin - lastAvgMin
                if (abs(deltaAvg) < 5) return@mapNotNull null
                val pctChange = if (lastAvgMin >= 5) {
                    ((deltaAvg.toDouble() / lastAvgMin.toDouble()) * 100.0).roundToInt()
                } else null
                UygulamaHaftalikDegisim(
                    packageName = pkg,
                    appName = appNameByPkg[pkg] ?: pkg,
                    thisWeekMinutes = thisAvgMin,
                    lastWeekMinutes = lastAvgMin,
                    deltaMinutes = deltaAvg,
                    changePercent = pctChange
                )
            }
            val reducedAddictions = appChanges
                .filter { it.deltaMinutes <= -5 && it.lastWeekMinutes >= 20 }
                .sortedBy { it.deltaMinutes }
                .take(5)
            val gainedAddictions = appChanges
                .filter { it.deltaMinutes >= 5 && it.thisWeekMinutes >= 20 }
                .sortedByDescending { it.deltaMinutes }
                .take(5)

            val thisWeekStart = thisWeekDays.first().date
            val thisWeekEnd = thisWeekDays.last().date
            val lastWeekStart = lastWeekDays.first().date
            val lastWeekEnd = lastWeekDays.last().date

            val reportCard = HaftalikKarneVerisi(
                avgScore = avgWeekScore,
                bestDayLabel = bestDay?.date?.dayOfWeek?.toTurkishName() ?: "-",
                bestDayScore = bestDay?.score ?: 0,
                bestDayMinutes = bestDay?.totalMinutes ?: 0,
                hardestDayLabel = hardestDay?.date?.dayOfWeek?.toTurkishName() ?: "-",
                hardestDayScore = hardestDay?.score ?: 0,
                savedMinutesVsLastWeek = savedVsLastWeek,
                thisWeekRangeLabel = "${thisWeekStart.dayOfMonth}.${thisWeekStart.monthValue} – ${thisWeekEnd.dayOfMonth}.${thisWeekEnd.monthValue}",
                lastWeekRangeLabel = "${lastWeekStart.dayOfMonth}.${lastWeekStart.monthValue} – ${lastWeekEnd.dayOfMonth}.${lastWeekEnd.monthValue}",
                reducedAddictions = reducedAddictions,
                gainedAddictions = gainedAddictions,
                dominantTrapTitle = topTrap?.key,
                dominantTrapDays = topTrap?.value?.first ?: 0,
                dominantTrapPenalty = topTrap?.value?.second ?: 0
            )

            val weeks = (0..3).map { w ->
                val slice = days.drop(2 + w * 7).take(7)
                if (slice.isEmpty()) 0 else (slice.sumOf { it.totalMinutes } / slice.size)
            }

            val weeklyAppsByHour = (0..23).associateWith { h ->
                weeklyHourAppTotals[h].entries
                    .filter { it.value.second >= 1_000L }
                    .map { (pkg, pair) ->
                        UygulamaKullanimIstatistigi(
                            packageName = pkg,
                            appName = pair.first,
                            totalMillis = pair.second,
                            launchCount = 0
                        )
                    }
                    .sortedByDescending { it.totalMillis }
            }

            AnalizVeriPaketi(
                last30Days = days,
                thisWeekTotalMin = thisWeek,
                lastWeekTotalMin = lastWeek,
                weeklyChangePercent = changePct,
                fourWeekAvgMin = weeks,
                weeklyReportCard = reportCard,
                weeklyHourlyTotalMs = weeklyHourTotals,
                weeklyAppsByHour = weeklyAppsByHour
            )
        }
    }

    // Impulse heatmap (24 hours) & Emergency excuses analysis
    val zone = remember { ZoneId.systemDefault() }
    val hourlyCounts = remember(state.events) {
        IntArray(24).apply {
            state.events.forEach { ev ->
                val hr = Instant.ofEpochMilli(ev.timestampMillis).atZone(zone).hour
                this[hr]++
            }
        }
    }
    val maxHourCount = remember(hourlyCounts) { hourlyCounts.maxOrNull()?.coerceAtLeast(1) ?: 1 }
    val peakHour = remember(hourlyCounts) {
        var bestH = -1
        var bestC = 0
        for (h in 0..23) {
            if (hourlyCounts[h] > bestC) {
                bestC = hourlyCounts[h]
                bestH = h
            }
        }
        bestH to bestC
    }

    val totalEvents = state.events.size
    val totalResisted = remember(state.events) { state.events.count { it.actionTaken == EngelAksiyonu.EXITED } }
    val resistRate = if (totalEvents > 0) ((totalResisted * 100.0) / totalEvents).roundToInt() else 100

    val excuseSummaries = remember(state.events) {
        val emergencies = state.events.filter { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED }
        emergencies
            .groupBy { ev -> ev.emergencyReason.trim().lowercase().ifBlank { "sebep yazılmadı" } }
            .map { (_, list) ->
                val displayReason = list.first().emergencyReason.trim().ifBlank { "Sebep yazılmadı" }
                val topApp = list.groupingBy { it.displayName }.eachCount().maxByOrNull { it.value }?.key ?: ""
                BahaneOzeti(
                    reason = displayReason,
                    count = list.size,
                    totalMinutes = list.sumOf { it.emergencyDurationMinutes },
                    topApp = topApp
                )
            }
            .sortedByDescending { it.count }
            .take(8)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(YuzeyKarti)
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Geri",
                        tint = MetinAna,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text("Analiz & Trendler", style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                    Text("Haftanın karnesi, kazanılan hayat ve dürtü haritası", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                }
            }
        }

        // Hafta Seçici (< Bu Hafta / Geçen Hafta / Önceki Haftalar >)
        item {
            val weekTitle = when (selectedWeekOffset) {
                0 -> "Bu Hafta"
                1 -> "Geçen Hafta"
                else -> "$selectedWeekOffset Hafta Önce"
            }
            val weekSub = trendData?.weeklyReportCard?.thisWeekRangeLabel ?: "Yükleniyor..."
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(YuzeyKarti)
                    .border(0.6.dp, InceCerceve, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    enabled = selectedWeekOffset < 3,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedWeekOffset = (selectedWeekOffset + 1).coerceAtMost(3)
                    },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Outlined.ChevronLeft,
                        contentDescription = "Önceki hafta",
                        tint = if (selectedWeekOffset < 3) MetinAna else MetinSoluk.copy(alpha = 0.25f)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(weekTitle, style = MaterialTheme.typography.titleMedium, color = MetinAna)
                    Text(weekSub, style = MaterialTheme.typography.labelSmall, color = OrmanVurgu)
                }
                IconButton(
                    enabled = selectedWeekOffset > 0,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedWeekOffset = (selectedWeekOffset - 1).coerceAtLeast(0)
                    },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = "Sonraki hafta",
                        tint = if (selectedWeekOffset > 0) MetinAna else MetinSoluk.copy(alpha = 0.25f)
                    )
                }
            }
        }

        // 0) HAFTANIN KARNESİ & KAZANILAN HAYAT (FIRSAT MALİYETİ)
        item {
            BolumBasligi("HAFTANIN KARNESİ & KAZANILAN HAYAT", modifier = Modifier.padding(start = 4.dp))
        }
        item {
            val data = trendData
            CamKart(highlighted = true, cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                if (data == null) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OrmanVurgu, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    }
                } else {
                    val card = data.weeklyReportCard
                    val gradeColor = when {
                        card.avgScore >= 750 -> Color(0xFF38BDF8)
                        card.avgScore >= 500 -> OrmanVurgu
                        card.avgScore >= 250 -> UyariKehribar
                        else -> TehlikeYumusak
                    }
                    val gradeLabel = VerimlilikMotoru.labelForPoints(card.avgScore)

                    // Top Karne Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IkonRozeti(icon = Icons.Outlined.EmojiEvents, tint = gradeColor, background = gradeColor.copy(alpha = 0.14f), size = 42.dp)
                            Column {
                                Text("Haftalık Karne", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                                Text("7 günlük ortalama: ${card.avgScore} / 1000 Puan", fontSize = 12.sp, color = MetinIkincil)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(gradeColor.copy(alpha = 0.16f))
                                .border(0.7.dp, gradeColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(gradeLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = gradeColor)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    YumusakAyirici()
                    Spacer(modifier = Modifier.height(12.dp))

                    // Kazanılan Hayat & İki Hafta Karşılaştırması (Bu Hafta vs Önceki Hafta)
                    val hasLastWeek = data.lastWeekTotalMin >= 15
                    val deltaMin = card.savedMinutesVsLastWeek
                    val absDeltaMin = abs(deltaMin)
                    val isSaved = hasLastWeek && deltaMin >= 0

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSaved) OrmanKapsayici else YuzeyKartiYukseltilmis)
                            .border(0.7.dp, if (isSaved) OrmanCerceve else InceCerceve, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (isSaved) OrmanVurgu else TehlikeYumusak,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = when {
                                        !hasLastWeek -> "Kazanılan Hayat Karşılaştırması"
                                        isSaved -> "+${formatMinShort(deltaMin)} Kazanılan Hayat"
                                        else -> "${formatMinShort(absDeltaMin)} Fazla Ekran Süresi"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSaved) OrmanVurgu else TehlikeYumusak
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(YuzeyKarti)
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text("Bu Hafta (${card.thisWeekRangeLabel})", fontSize = 10.sp, color = MetinSoluk, maxLines = 1)
                                Text(formatMinShort(data.thisWeekTotalMin), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MetinAna)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(YuzeyKarti)
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text("Önceki Hafta (${card.lastWeekRangeLabel})", fontSize = 10.sp, color = MetinSoluk, maxLines = 1)
                                Text(
                                    text = if (hasLastWeek) formatMinShort(data.lastWeekTotalMin) else "Veri yok",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MetinIkincil
                                )
                            }
                        }

                        if (hasLastWeek) {
                            val dailyDiffMin = absDeltaMin / 7
                            val monthlyProjMin = absDeltaMin * 4
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(YuzeyKarti)
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Text("Günlük Ortalama Fark", fontSize = 10.sp, color = MetinSoluk, maxLines = 1)
                                    Text(
                                        text = "${if (isSaved) "-" else "+"}${formatMinShort(dailyDiffMin)} / gün",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSaved) OrmanVurgu else TehlikeYumusak
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(YuzeyKarti)
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Text("Aylık Projeksiyon", fontSize = 10.sp, color = MetinSoluk, maxLines = 1)
                                    Text(
                                        text = "${if (isSaved) "+" else "-"}${formatMinShort(monthlyProjMin)} / ay",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSaved) OrmanVurgu else TehlikeYumusak
                                    )
                                }
                            }
                        }

                        if (hasLastWeek && (card.reducedAddictions.isNotEmpty() || card.gainedAddictions.isNotEmpty())) {
                            YumusakAyirici()
                            if (card.reducedAddictions.isNotEmpty()) {
                                val totalReducedAvgMin = card.reducedAddictions.sumOf { abs(it.deltaMinutes) }
                                Text(
                                    text = "AZALTILAN BAĞIMLILIKLAR (Ort. -${formatMinShort(totalReducedAvgMin)}/gün)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OrmanVurgu
                                )
                                card.reducedAddictions.forEach { item ->
                                    val pctTxt = item.changePercent?.let { " • -%${abs(it)}" }.orEmpty()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(YuzeyKarti)
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.appName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MetinAna,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Ort. ${formatMinShort(item.lastWeekMinutes)}/gün → ${formatMinShort(item.thisWeekMinutes)}/gün",
                                                fontSize = 10.sp,
                                                color = MetinSoluk
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(OrmanKapsayici)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "-${formatMinShort(abs(item.deltaMinutes))}/gün$pctTxt",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = OrmanVurgu
                                            )
                                        }
                                    }
                                }
                            }
                            if (card.gainedAddictions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                val totalGainedAvgMin = card.gainedAddictions.sumOf { it.deltaMinutes }
                                Text(
                                    text = "ARTAN / YENİ BAĞIMLILIKLAR (Ort. +${formatMinShort(totalGainedAvgMin)}/gün)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TehlikeYumusak
                                )
                                card.gainedAddictions.forEach { item ->
                                    val pctTxt = when {
                                        item.lastWeekMinutes == 0 -> " • Yeni!"
                                        item.changePercent != null -> " • +%${item.changePercent}"
                                        else -> ""
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(YuzeyKarti)
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.appName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MetinAna,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Ort. ${formatMinShort(item.lastWeekMinutes)}/gün → ${formatMinShort(item.thisWeekMinutes)}/gün",
                                                fontSize = 10.sp,
                                                color = MetinSoluk
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(TehlikeKapsayici)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "+${formatMinShort(item.deltaMinutes)}/gün$pctTxt",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TehlikeYumusak
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Her Pazar 23:00'te haftalık özet otomatik kaydedilir ve önceki haftayla kıyaslanır.",
                            fontSize = 11.sp,
                            color = MetinSoluk
                        )

                        if (state.weeklyReports.isNotEmpty()) {
                            Text(
                                text = if (showArchivedWeeks) "Kaydedilmiş haftalık raporları gizle ▲" else "Kaydedilmiş haftalık raporlar (${state.weeklyReports.size}) ▼",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OrmanVurgu,
                                modifier = Modifier
                                    .clickable { showArchivedWeeks = !showArchivedWeeks }
                                    .padding(top = 2.dp)
                            )
                            AnimatedVisibility(visible = showArchivedWeeks) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.weeklyReports.take(8).forEachIndexed { idx, wk ->
                                        val prevWk = state.weeklyReports.getOrNull(idx + 1)
                                        val diffLabel = if (prevWk != null) {
                                            val saved = prevWk.totalMinutes - wk.totalMinutes
                                            if (saved >= 0) " • +${formatMinShort(saved)} kazanıldı"
                                            else " • ${formatMinShort(abs(saved))} fazla"
                                        } else ""
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${wk.weekStartIso} – ${wk.weekEndIso}",
                                                fontSize = 11.sp,
                                                color = MetinIkincil
                                            )
                                            Text(
                                                text = "${formatMinShort(wk.totalMinutes)}$diffLabel",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MetinAna
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // En Temiz Gün & En Zorlu Gün
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(YuzeyKartiYukseltilmis)
                                .padding(10.dp)
                        ) {
                            Text("EN TEMİZ GÜN", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MetinSoluk)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(card.bestDayLabel, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OrmanVurgu)
                            Text("${card.bestDayScore} puan • ${formatMinShort(card.bestDayMinutes)}", fontSize = 11.sp, color = MetinIkincil)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(YuzeyKartiYukseltilmis)
                                .padding(10.dp)
                        ) {
                            Text("EN ZORLU GÜN", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MetinSoluk)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(card.hardestDayLabel, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TehlikeYumusak)
                            Text("${card.hardestDayScore} puan", fontSize = 11.sp, color = MetinIkincil)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // En Baskın Gizli Bağımlılık
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (card.dominantTrapTitle != null) TehlikeKapsayici else OrmanKapsayici)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = if (card.dominantTrapTitle != null) TehlikeYumusak else OrmanVurgu,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "EN BASKIN GİZLİ BAĞIMLILIK",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MetinSoluk
                            )
                            if (card.dominantTrapTitle != null) {
                                Text(
                                    text = "${card.dominantTrapTitle} • ${card.dominantTrapDays} gün (${card.dominantTrapPenalty} puan)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MetinAna
                                )
                            } else {
                                Text(
                                    text = "Bu hafta gizli bağımlılık tuzağı tespit edilmedi!",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OrmanVurgu
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2) HAFTALIK & AYLIK TREND KARŞILAŞTIRMASI
        item {
            BolumBasligi("HAFTALIK & AYLIK TREND", modifier = Modifier.padding(start = 4.dp))
        }
        item {
            val data = trendData
            CamKart(cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                if (data == null) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OrmanVurgu, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    }
                } else {
                    val pct = data.weeklyChangePercent
                    val improved = pct != null && pct <= 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Bu Hafta vs Geçen Hafta", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                            Text(
                                text = "Bu hafta: ${formatMinShort(data.thisWeekTotalMin)} • Geçen: ${formatMinShort(data.lastWeekTotalMin)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = MetinIkincil
                            )
                        }
                        if (pct != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (improved) OrmanKapsayici else TehlikeKapsayici)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (improved) Icons.AutoMirrored.Outlined.TrendingDown else Icons.AutoMirrored.Outlined.TrendingUp,
                                    contentDescription = null,
                                    tint = if (improved) OrmanVurgu else TehlikeYumusak,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${if (pct > 0) "+" else ""}$pct%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (improved) OrmanVurgu else TehlikeYumusak
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Aylık Trend (Son 4 Hafta Günlük Ortalama)", fontSize = 12.sp, color = MetinIkincil)
                    Spacer(modifier = Modifier.height(10.dp))
                    val maxWeekAvg = (data.fourWeekAvgMin.maxOrNull() ?: 60).coerceAtLeast(dailyGoalMin).coerceAtLeast(30)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(108.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val labels = listOf("3 Hf Önce", "2 Hf Önce", "Geçen Hf", "Bu Hafta")
                        data.fourWeekAvgMin.forEachIndexed { idx, avgMin ->
                            val frac = (avgMin.toFloat() / maxWeekAvg.toFloat()).coerceIn(0.08f, 1f)
                            val barColor = if (avgMin <= dailyGoalMin) OrmanVurgu else CubukYuksek
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = formatMinShort(avgMin),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (idx == 3) MetinAna else MetinIkincil
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .height((64f * frac).dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(if (idx == 3) barColor else barColor.copy(alpha = 0.55f))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = labels[idx],
                                    fontSize = 10.sp,
                                    color = MetinSoluk,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2.5) HAFTALIK SAAT ANALİZİ (7 GÜN TOPLAM — SAATE BASINCA UYGULAMA DÖKÜMÜ)
        item {
            BolumBasligi("HAFTALIK SAAT ANALİZİ (7 GÜN TOPLAM)", modifier = Modifier.padding(start = 4.dp))
        }
        item {
            val data = trendData
            CamKart(cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                if (data == null) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OrmanVurgu, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    }
                } else {
                    val maxHrMs = (data.weeklyHourlyTotalMs.maxOrNull() ?: 1L).coerceAtLeast(1L)
                    val peakUsageHour = (0..23).maxByOrNull { data.weeklyHourlyTotalMs[it] } ?: 0
                    val peakUsageMs = data.weeklyHourlyTotalMs[peakUsageHour]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IkonRozeti(icon = Icons.Outlined.Schedule, tint = OrmanVurgu, background = OrmanKapsayici, size = 38.dp)
                            Column {
                                Text("7 Günlük Saatlik Kullanım", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                                val subText = if (peakUsageMs >= 60_000L) {
                                    "En yoğun: %02d:00-%02d:00 (%s) • Saate dokun".format(
                                        peakUsageHour,
                                        (peakUsageHour + 1) % 24,
                                        KullanimIstatistikYardimcisi.formatDuration(peakUsageMs)
                                    )
                                } else {
                                    "O saatte 7 gün toplam hangi uygulamaya baktığını gör"
                                }
                                Text(subText, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (row in 0 until 4) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (col in 0 until 6) {
                                    val hour = row * 6 + col
                                    val ms = data.weeklyHourlyTotalMs[hour]
                                    val intensity = ms.toFloat() / maxHrMs.toFloat()
                                    val isSelected = selectedWeeklyHour == hour
                                    val cellBg = when {
                                        isSelected -> OrmanVurgu.copy(alpha = 0.25f)
                                        ms < 60_000L -> YuzeyKartiYukseltilmis
                                        intensity >= 0.75f -> CubukKritik.copy(alpha = 0.80f)
                                        intensity >= 0.45f -> CubukYuksek.copy(alpha = 0.72f)
                                        intensity >= 0.20f -> CubukOrta.copy(alpha = 0.65f)
                                        else -> CubukDusuk.copy(alpha = 0.42f)
                                    }
                                    val textCol = if (!isSelected && ms >= 60_000L && intensity >= 0.45f) Color.White else MetinAna

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(cellBg)
                                            .border(
                                                width = if (isSelected) 1.5.dp else 0.6.dp,
                                                color = if (isSelected) OrmanVurgu else InceCerceve,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedWeeklyHour = if (selectedWeeklyHour == hour) null else hour
                                            }
                                            .padding(vertical = 8.dp, horizontal = 2.dp)
                                    ) {
                                        Text(
                                            text = "%02d".format(hour),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) OrmanVurgu else textCol
                                        )
                                        Text(
                                            text = if (ms >= 60_000L) KullanimIstatistikYardimcisi.formatDuration(ms) else "·",
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = if (ms >= 60_000L) textCol.copy(alpha = 0.92f) else MetinSoluk
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val activeH = selectedWeeklyHour
                    AnimatedVisibility(visible = activeH != null) {
                        if (activeH != null) {
                            val nextH = (activeH + 1) % 24
                            val hourApps = data.weeklyAppsByHour[activeH].orEmpty()
                            val hourTotalMs = data.weeklyHourlyTotalMs[activeH].coerceAtLeast(1L)

                            Column(modifier = Modifier.padding(top = 14.dp)) {
                                YumusakAyirici()
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "%02d:00 - %02d:00 • 7 Gün Toplam".format(activeH, nextH),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MetinAna
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(OrmanKapsayici)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = KullanimIstatistikYardimcisi.formatDuration(data.weeklyHourlyTotalMs[activeH]),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = OrmanVurgu
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                if (hourApps.isEmpty()) {
                                    Text(
                                        text = "Son 7 günde %02d:00-%02d:00 arasında kayıtlı kullanım yok.".format(activeH, nextH),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 12.sp,
                                        color = MetinSoluk
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        hourApps.forEachIndexed { idx, app ->
                                            HaftalikSaatUygulamaSatiri(app = app, totalMs = hourTotalMs)
                                            if (idx < hourApps.lastIndex) {
                                                YumusakAyirici()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3) DÜRTÜ ISI HARİTASI (24 SAAT)
        item {
            BolumBasligi("DÜRTÜ ISI HARİTASI (24 SAAT)", modifier = Modifier.padding(start = 4.dp))
        }
        item {
            CamKart(cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IkonRozeti(icon = Icons.Outlined.Schedule, tint = OrmanVurgu, background = OrmanKapsayici, size = 38.dp)
                        Column {
                            Text("En Çok Hangi Saatte Kırılıyorsun?", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                            val peakText = if (peakHour.first >= 0 && peakHour.second > 0) {
                                val h = peakHour.first
                                "En zayıf saat: %02d:00 - %02d:00 (%d deneme)".format(h, (h + 1) % 24, peakHour.second)
                            } else {
                                "Henüz engel denemesi kaydı yok"
                            }
                            Text(peakText, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = OrmanVurgu)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("DİRENME", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MetinSoluk)
                        Text("%$resistRate", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OrmanVurgu)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (col in 0 until 6) {
                                val hour = row * 6 + col
                                val count = hourlyCounts[hour]
                                val intensity = count.toFloat() / maxHourCount.toFloat()
                                val cellBg = when {
                                    count == 0 -> YuzeyKartiYukseltilmis
                                    intensity >= 0.75f -> CubukKritik.copy(alpha = 0.85f)
                                    intensity >= 0.45f -> CubukYuksek.copy(alpha = 0.78f)
                                    intensity >= 0.20f -> CubukOrta.copy(alpha = 0.72f)
                                    else -> CubukDusuk.copy(alpha = 0.45f)
                                }
                                val textCol = if (count > 0 && intensity >= 0.45f) Color.White else MetinAna

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellBg)
                                        .border(0.6.dp, InceCerceve, RoundedCornerShape(10.dp))
                                        .padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "%02d".format(hour),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textCol
                                    )
                                    Text(
                                        text = if (count > 0) "$count" else "·",
                                        fontSize = 10.sp,
                                        color = if (count > 0) textCol.copy(alpha = 0.9f) else MetinSoluk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4) ACİL DURUM BAHANELERİ ÖZETİ
        item {
            BolumBasligi("EN SIK ACİL DURUM BAHANELERİN", modifier = Modifier.padding(start = 4.dp))
        }
        item {
            CamKart(cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                if (excuseSummaries.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        IkonRozeti(icon = Icons.Outlined.Psychology, tint = OrmanVurgu, background = OrmanKapsayici, size = 38.dp)
                        Column {
                            Text("Hiç acil durum kilidi açmadın", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                            Text("Kilidi açtığında yazdığın bahaneler burada gruplanır.", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        excuseSummaries.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "\"${item.reason}\"",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MetinAna,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = buildString {
                                        if (item.topApp.isNotBlank()) append("En çok: ${item.topApp} • ")
                                        append("Toplam ${item.totalMinutes} dk izin")
                                    }
                                    Text(sub, fontSize = 12.sp, color = MetinIkincil)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(UyariKapsayici)
                                        .border(0.6.dp, OrmanCerceve, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${item.count}x",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UyariKehribar,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            if (idx < excuseSummaries.lastIndex) {
                                YumusakAyirici()
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DayOfWeek.toTurkishName(): String = when (this) {
    DayOfWeek.MONDAY -> "Pazartesi"
    DayOfWeek.TUESDAY -> "Salı"
    DayOfWeek.WEDNESDAY -> "Çarşamba"
    DayOfWeek.THURSDAY -> "Perşembe"
    DayOfWeek.FRIDAY -> "Cuma"
    DayOfWeek.SATURDAY -> "Cumartesi"
    DayOfWeek.SUNDAY -> "Pazar"
}

private fun formatMinShort(minutes: Int): String {
    if (minutes <= 0) return "0 dk"
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${h}s ${m}dk"
        h > 0 -> "${h}s"
        else -> "${m}dk"
    }
}

@Composable
private fun HaftalikSaatUygulamaSatiri(
    app: UygulamaKullanimIstatistigi,
    totalMs: Long
) {
    val context = LocalContext.current
    val iconBitmap by produceState<ImageBitmap?>(
        initialValue = KullanimIstatistikYardimcisi.getCachedIcon(app.packageName),
        key1 = app.packageName
    ) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                KullanimIstatistikYardimcisi.loadAppIconImageBitmap(context, app.packageName, 72)
            }
        }
    }
    val pct = (app.totalMillis.toFloat() / totalMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val pctInt = (pct * 100f).roundToInt()
    val barColor = kullanimCubuguRengi(pct)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap!!,
                contentDescription = app.appName,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(OrmanKapsayici)
            ) {
                Text(
                    text = app.appName.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = OrmanVurgu
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MetinAna,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${KullanimIstatistikYardimcisi.formatDuration(app.totalMillis)} • %$pctInt",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MetinIkincil
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(YuzeyKartiYukseltilmis)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(pct.coerceAtLeast(0.03f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
        }
    }
}
