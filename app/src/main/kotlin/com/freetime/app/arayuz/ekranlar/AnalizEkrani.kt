package com.freetime.app.arayuz.ekranlar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.arayuz.bilesenler.BolumBasligi
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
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
import com.freetime.app.veri.UygulamaDurumu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

private data class GunlukTrendVerisi(
    val date: LocalDate,
    val totalMinutes: Int,
    val metGoal: Boolean
)

private data class BahaneOzeti(
    val reason: String,
    val count: Int,
    val totalMinutes: Int,
    val topApp: String
)

private data class AnalizVeriPaketi(
    val last30Days: List<GunlukTrendVerisi>,
    val thisWeekTotalMin: Int,
    val lastWeekTotalMin: Int,
    val weeklyChangePercent: Int?,
    val fourWeekAvgMin: List<Int>,
    val currentStreak: Int,
    val longestStreak: Int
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

    LaunchedEffect(refreshTick, dailyGoalMin) {
        trendData = withContext(Dispatchers.IO) {
            val today = LocalDate.now()
            val days = (29 downTo 0).map { offset ->
                val d = today.minusDays(offset.toLong())
                val rep = KullanimIstatistikYardimcisi.getUsageReportForRange(context, d, d)
                val mins = (rep.totalMillis / 60_000L).toInt()
                GunlukTrendVerisi(
                    date = d,
                    totalMinutes = mins,
                    metGoal = mins in 1..dailyGoalMin
                )
            }

            // Honest streak (NO streak freeze): count backwards from yesterday, include today if under goal
            var currentStreak = 0
            val yesterdayIdx = days.lastIndex - 1
            for (i in yesterdayIdx downTo 0) {
                if (days[i].metGoal) currentStreak++ else break
            }
            if (days.last().totalMinutes <= dailyGoalMin && (days.last().totalMinutes > 0 || currentStreak > 0)) {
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
                longestStreak = longest
            )
        }
    }

    // Impulse heatmap (24 hours) & Emergency excuses analysis from recorded events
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

    val totalEvents = state.totalBlockEventCount ?: state.events.size
    val totalResisted = state.totalResistedCount
        ?: remember(state.events) { state.events.count { it.actionTaken == EngelAksiyonu.EXITED } }
    val resistRate = if (totalEvents > 0) ((totalResisted * 100.0) / totalEvents).roundToInt() else 100

    val excuseSummaries = remember(state.events) {
        val emergencies = state.events.filter { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED }
        emergencies
            .groupBy { ev ->
                ev.emergencyReason.trim().lowercase().ifBlank { "sebep yazılmadı" }
            }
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
                    Text("Dürtü haritası, bahaneler ve gerçek seri", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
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
                                    text = "Hedef: günde max ${formatMinShort(dailyGoalMin)} • Seri dondurma yok",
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
                                d.totalMinutes <= dailyGoalMin -> OrmanVurgu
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

        // 3) DÜRTÜ ISI HARİTASI (En çok hangi saatte kırılıyorsun?)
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

                // 4 rows x 6 hours = 24-hour heatmap grid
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
