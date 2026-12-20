package com.freetime.app.arayuz.ekranlar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.arayuz.bilesenler.BolumBasligi
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.tema.CubukYuksek
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.TehlikeKapsayici
import com.freetime.app.arayuz.tema.TehlikeYumusak
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.veri.AralikKullanimRaporu
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.veri.SaatlikKullanimNoktasi
import com.freetime.app.veri.UygulamaKullanimIstatistigi
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.VerimlilikMotoru
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.roundToInt

private data class GunlukTrendVerisi(
    val date: LocalDate,
    val totalMinutes: Int,
    val dailyGoalMinutes: Int,
    val metGoal: Boolean
)

private data class AnalizVeriPaketi(
    val last30Days: List<GunlukTrendVerisi>,
    val thisWeekTotalMin: Int,
    val lastWeekTotalMin: Int,
    val weeklyChangePercent: Int?,
    val fourWeekAvgMin: List<Int>,
    val currentStreak: Int,
    val longestStreak: Int,
    val weeklyUsage: AralikKullanimRaporu
)

@Composable
fun AnalizEkrani(
    state: UygulamaDurumu,
    refreshTick: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val configuredGoalMin = state.userGoals.dailyScreenGoalMinutes.coerceAtLeast(20)

    var trendData by remember { mutableStateOf<AnalizVeriPaketi?>(null) }
    var selectedHour by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(refreshTick, configuredGoalMin) {
        trendData = withContext(Dispatchers.IO) {
            val today = LocalDate.now()
            val dailyTotalsMap = KullanimIstatistikYardimcisi.getDailyTotalMinutesMap(
                context = context,
                startDate = today.minusDays(36),
                endDate = today
            )
            val rawDays = (36 downTo 0).map { offset ->
                val d = today.minusDays(offset.toLong())
                d to (dailyTotalsMap[d] ?: 0)
            }
            val days = rawDays.drop(7).mapIndexed { index, (date, mins) ->
                val previousWeekAvg = rawDays.subList(index, index + 7).sumOf { it.second } / 7.0
                val goalMinutes = VerimlilikMotoru.resolveDailyScreenGoalMinutes(
                    state.userGoals,
                    previousWeekAvg
                )
                GunlukTrendVerisi(date, mins, goalMinutes, mins in 1..goalMinutes)
            }
            val weeklyUsage = KullanimIstatistikYardimcisi.getUsageReportForRange(
                context,
                today.minusDays(7),
                today.minusDays(1)
            )

            // Honest streak (NO streak freeze): count backwards from yesterday, include today if under goal
            var currentStreak = 0
            val yesterdayIdx = days.lastIndex - 1
            for (i in yesterdayIdx downTo 0) {
                if (days[i].metGoal) currentStreak++ else break
            }
            if (days.last().totalMinutes <= days.last().dailyGoalMinutes &&
                (days.last().totalMinutes > 0 || currentStreak > 0)
            ) {
                currentStreak++
            }

            var longest = 0
            var running = 0
            for (d in days) {
                if (d.metGoal) {
                    running++
                    if (running > longest) longest = running
                } else {
                    running = 0
                }
            }
            if (currentStreak > longest) longest = currentStreak

            val thisWeek = days.takeLast(7).sumOf { it.totalMinutes }
            val lastWeek = days.dropLast(7).takeLast(7).sumOf { it.totalMinutes }
            val changePct = if (lastWeek >= 15) {
                (((thisWeek - lastWeek).toDouble() / lastWeek.toDouble()) * 100.0).roundToInt()
            } else null

            // 4-week daily averages (from oldest week to newest week)
            val weeks = (0..3).map { w ->
                val slice = days.drop(2 + w * 7).take(7)
                if (slice.isEmpty()) 0 else (slice.sumOf { it.totalMinutes } / slice.size)
            }

            AnalizVeriPaketi(
                last30Days = days,
                thisWeekTotalMin = thisWeek,
                lastWeekTotalMin = lastWeek,
                weeklyChangePercent = changePct,
                fourWeekAvgMin = weeks,
                currentStreak = currentStreak,
                longestStreak = longest,
                weeklyUsage = weeklyUsage
            )
        }
    }

    val currentGoalMin = trendData?.last30Days?.lastOrNull()?.dailyGoalMinutes ?: configuredGoalMin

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
                    Text("Analiz", style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                    Text("Haftalık kullanım, yoğun saatler ve trendler", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                }
            }
        }

        // 1) GERÇEK SERİ (Streak - NO freeze)
        item {
            BolumBasligi("GERÇEK DİSİPLİN SERİSİ", modifier = Modifier.padding(start = 4.dp))
        }
        item {
            val data = trendData
            CamKart(highlighted = true, cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                if (data == null) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OrmanVurgu, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IkonRozeti(
                                icon = Icons.Outlined.LocalFireDepartment,
                                tint = OrmanVurgu,
                                background = OrmanKapsayici,
                                size = 44.dp
                            )
                            Column {
                                Text(
                                    text = "${data.currentStreak} Günlük Seri",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MetinAna
                                )
                                Text(
                                    text = "Hedef: son 7 gün ortalamasının altı • Seri dondurma yok",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 12.sp,
                                    color = MetinIkincil
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("EN UZUN", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MetinSoluk)
                            Text("${data.longestStreak} gün", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OrmanVurgu)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    YumusakAyirici()
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Son 14 Gün Hedef Takibi", fontSize = 12.sp, color = MetinIkincil)
                    Spacer(modifier = Modifier.height(8.dp))
                    val last14 = data.last30Days.takeLast(14)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        last14.forEach { d ->
                            val dotColor = when {
                                d.totalMinutes == 0 -> YuzeyKartiYukseltilmis
                                d.metGoal -> OrmanVurgu
                                else -> TehlikeYumusak.copy(alpha = 0.75f)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${d.date.dayOfMonth}",
                                    fontSize = 9.sp,
                                    color = MetinSoluk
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

                    // 4-Week Monthly Daily Average Trend
                    Text("Aylık Trend (Son 4 Hafta Günlük Ortalama)", fontSize = 12.sp, color = MetinIkincil)
                    Spacer(modifier = Modifier.height(10.dp))
                    val maxWeekAvg = (data.fourWeekAvgMin.maxOrNull() ?: 60).coerceAtLeast(currentGoalMin).coerceAtLeast(30)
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
                            val barColor = if (avgMin <= currentGoalMin) OrmanVurgu else CubukYuksek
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

        // Weekly usage comes from UsageStats, not blocked-attempt events.
        item {
            BolumBasligi("HAFTALIK KULLANIM ANALİZİ", modifier = Modifier.padding(start = 4.dp))
        }
        item {
            CamKart(cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                val data = trendData
                if (data == null) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = OrmanVurgu, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    }
                } else {
                    val weekly = data.weeklyUsage
                    val weeklyMinutes = (weekly.totalMillis / 60_000L).toInt()
                    Text(
                        text = "Son 7 tamamlanmış gün • Toplam ${formatMinShort(weeklyMinutes)} • Günlük ort. ${formatMinShort(weeklyMinutes / 7)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MetinIkincil
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Saatlere göre günlük ortalama kullanım",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MetinAna
                    )
                    if (weekly.hourlyPoints.none { it.minutes > 0f }) {
                        Text(
                            text = "Bu hafta için saatlik olay kaydı yok; tahmini grafik üretilmedi.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = MetinIkincil,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    } else {
                        if (!weekly.hourlyDataAvailable) {
                            val statsTotal = weekly.usageStatsTotalMillis?.let {
                                KullanimIstatistikYardimcisi.formatDuration(it)
                            }
                            Text(
                                text = buildString {
                                    append("Grafik kaydedilmiş gerçek olayları gösterir; bazı saatler eksik olabilir.")
                                    if (statsTotal != null) {
                                        append(
                                            " Android toplamı: $statsTotal • olay kayıtları: " +
                                                KullanimIstatistikYardimcisi.formatDuration(weekly.eventTotalMillis) + "."
                                        )
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MetinIkincil,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        SaatlikKullanimGrafigi(
                            points = weekly.hourlyPoints,
                            selectedHour = selectedHour,
                            onSelectHour = { hour -> selectedHour = if (selectedHour == hour) null else hour }
                        )

                        selectedHour?.let { hour ->
                            val appsAtHour = weekly.appsByHour[hour].orEmpty().take(3)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "%02d:00 saatinde günlük ortalama".format(hour),
                                style = MaterialTheme.typography.labelLarge,
                                color = MetinAna
                            )
                            if (appsAtHour.isEmpty()) {
                                Text("Bu saat için uygulama dağılımı yok.", fontSize = 12.sp, color = MetinIkincil)
                            } else {
                                appsAtHour.forEach { app ->
                                    key(app.packageName) {
                                        HaftalikUygulamaSatiri(app)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    YumusakAyirici()
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "En çok zaman ayırdığın uygulamalar",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MetinAna
                    )
                    val topApps = weekly.apps.take(5)
                    if (topApps.isEmpty()) {
                        Text(
                            text = "Bu 7 günlük aralıkta uygulama kullanım kaydı yok.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = MetinIkincil,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            topApps.forEachIndexed { index, app ->
                                key(app.packageName) {
                                    HaftalikUygulamaSatiri(app)
                                }
                                if (index < topApps.lastIndex) YumusakAyirici()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HaftalikUygulamaSatiri(app: UygulamaKullanimIstatistigi) {
    val context = LocalContext.current
    val icon by produceState<ImageBitmap?>(
        initialValue = KullanimIstatistikYardimcisi.getCachedIcon(app.packageName),
        key1 = app.packageName
    ) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                KullanimIstatistikYardimcisi.loadAppIconImageBitmap(context, app.packageName, 76)
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) {
            Image(
                bitmap = icon!!,
                contentDescription = app.appName,
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp))
            )
        } else {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(YuzeyKartiYukseltilmis),
                contentAlignment = Alignment.Center
            ) {
                Text(app.appName.take(1).uppercase(), color = OrmanVurgu, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.appName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MetinAna,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.labelSmall,
                color = MetinSoluk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = KullanimIstatistikYardimcisi.formatDuration(app.totalMillis),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MetinIkincil
        )
    }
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
