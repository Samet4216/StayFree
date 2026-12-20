package com.freetime.app.arayuz.ekranlar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Language
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.ui.input.pointer.pointerInput
import com.freetime.app.veri.GunlukNot
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.veri.UygulamaKullanimIstatistigi
import com.freetime.app.veri.EngelKurali
import com.freetime.app.veri.OzelMesaj
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.SaatlikKullanimNoktasi
import com.freetime.app.veri.KuralDegerlendirici
import com.freetime.app.veri.KuralModu
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.veri.VerimlilikMotoru
import com.freetime.app.servis.IzinYardimcisi
import com.freetime.app.servis.IzinDurumu
import com.freetime.app.arayuz.bilesenler.YesilAnahtar
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.CanliNokta
import com.freetime.app.arayuz.bilesenler.HapEtiket
import com.freetime.app.arayuz.bilesenler.IkincilButon
import com.freetime.app.arayuz.bilesenler.AnaVurguButonu
import com.freetime.app.arayuz.bilesenler.BolumBasligi
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.bilesenler.kullanimCubuguRengi
import com.freetime.app.arayuz.tema.ArkaPlanKoyu
import com.freetime.app.arayuz.tema.HafifAyirici
import com.freetime.app.arayuz.tema.Zumrut
import com.freetime.app.arayuz.tema.ZumrutKapsayici
import com.freetime.app.arayuz.tema.InceCerceve
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import com.freetime.app.arayuz.tema.UyariKehribar
import com.freetime.app.arayuz.tema.UyariKapsayici
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

private sealed class DateRangeSelection {
    data class SingleDay(val date: LocalDate) : DateRangeSelection()
    data class LastNDays(val days: Int) : DateRangeSelection()
    data class CustomRange(val start: LocalDate, val end: LocalDate) : DateRangeSelection()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnaEkran(
    state: UygulamaDurumu,
    permissionStatus: IzinDurumu,
    refreshTick: Int,
    todayResisted: Int,
    onOpenDrawer: () -> Unit,
    onOpenGoalSetup: () -> Unit,
    onAddDailyNote: (GunlukNot) -> Unit,
    onSaveAppRule: (
        packageName: String,
        displayName: String,
        mode: KuralModu,
        dailyMinutes: Int,
        scheduleStartMin: Int,
        scheduleEndMin: Int,
        customMessageId: String?
    ) -> Unit,
    onDeleteAppRule: (String) -> Unit,
    onToggleIncognito: (Boolean) -> Unit,
    onToggleShorts: (Boolean) -> Unit,
    onToggleReels: (Boolean) -> Unit,
    onToggleExplore: (Boolean) -> Unit,
    onToggleFbReels: (Boolean) -> Unit,
    onToggleSnapSpotlight: (Boolean) -> Unit,
    onToggleXForYou: (Boolean) -> Unit,
    onAddCustomMessage: (OzelMesaj) -> Unit
) {
    val context = LocalContext.current
    val today = remember(refreshTick) { LocalDate.now() }

    var selection by remember { mutableStateOf<DateRangeSelection>(DateRangeSelection.SingleDay(today)) }
    var showDatePresetSheet by remember { mutableStateOf(false) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showHourlyGraph by remember { mutableStateOf(true) }
    var selectedHour by remember { mutableStateOf<Int?>(null) }
    var selectedAppForSheet by remember { mutableStateOf<UygulamaKullanimIstatistigi?>(null) }

    val (startDate, endDate) = when (val s = selection) {
        is DateRangeSelection.SingleDay -> s.date to s.date
        is DateRangeSelection.LastNDays -> today.minusDays((s.days - 1).toLong()) to today
        is DateRangeSelection.CustomRange -> s.start to s.end
    }

    val headerLabel = when (val s = selection) {
        is DateRangeSelection.SingleDay -> KullanimIstatistikYardimcisi.formatTurkishDateHeader(s.date, today)
        is DateRangeSelection.LastNDays -> "Son ${s.days} Gün"
        is DateRangeSelection.CustomRange ->
            "${s.start.dayOfMonth}.${s.start.monthValue} – ${s.end.dayOfMonth}.${s.end.monthValue}.${s.end.year}"
    }

    val canStepForward = when (val s = selection) {
        is DateRangeSelection.SingleDay -> s.date.isBefore(today)
        else -> false
    }

    // Async off-main-thread loading so switching dates or opening Özet NEVER lags!
    var report by remember {
        mutableStateOf(
            com.freetime.app.veri.AralikKullanimRaporu(
                totalMillis = 0L,
                apps = emptyList(),
                hourlyPoints = (0..23).map { SaatlikKullanimNoktasi(it, 0f) },
                unlockCount = 0
            )
        )
    }
    var isLoadingReport by remember { mutableStateOf(true) }
    var past7DayAvgTotalMinutes by remember { mutableStateOf(0.0) }

    LaunchedEffect(startDate, endDate, refreshTick) {
        isLoadingReport = true
        selectedHour = null
        val loaded = withContext(Dispatchers.IO) {
            KullanimIstatistikYardimcisi.getUsageReportForRange(context, startDate, endDate)
        }
        report = loaded
        isLoadingReport = false
    }

    LaunchedEffect(today, refreshTick) {
        past7DayAvgTotalMinutes = withContext(Dispatchers.IO) {
            KullanimIstatistikYardimcisi.getPast7DayAvgTotalMinutes(context)
        }
    }

    val trackedWebsites = remember(state.websiteUsage, startDate, endDate) {
        val grouped = mutableMapOf<String, Long>()
        val sIso = startDate.toString()
        val eIso = endDate.toString()
        for (entry in state.websiteUsage) {
            if (entry.dateIso >= sIso && entry.dateIso <= eIso) {
                grouped[entry.domain] = (grouped[entry.domain] ?: 0L) + entry.totalMillis
            }
        }
        grouped.entries
            .filter { it.value >= 1_000L }
            .map { (domain, ms) ->
                UygulamaKullanimIstatistigi(
                    packageName = domain,
                    appName = domain,
                    totalMillis = ms,
                    launchCount = 0,
                    isWebsite = true
                )
            }
            .sortedByDescending { it.totalMillis }
    }

    val websiteRules = remember(state.rules) {
        state.rules.filter { it.targetType == KuralHedefTuru.WEBSITE }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp)
    ) {
        // Symmetrical Minimal Top Bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(YuzeyKarti)
                ) {
                    Icon(Icons.Outlined.Menu, contentDescription = "Menü", tint = MetinAna, modifier = Modifier.size(20.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            selection = when (val s = selection) {
                                is DateRangeSelection.SingleDay -> DateRangeSelection.SingleDay(s.date.minusDays(1))
                                else -> DateRangeSelection.SingleDay(today.minusDays(1))
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Outlined.ChevronLeft, contentDescription = "Önceki gün", tint = MetinIkincil)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(YuzeyKarti)
                            .clickable { showDatePresetSheet = true }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = headerLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MetinAna
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Tarih aralığı seç",
                            tint = MetinIkincil,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        enabled = canStepForward,
                        onClick = {
                            val s = selection
                            if (s is DateRangeSelection.SingleDay && s.date.isBefore(today)) {
                                selection = DateRangeSelection.SingleDay(s.date.plusDays(1))
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Sonraki gün",
                            tint = if (canStepForward) MetinIkincil else MetinSoluk.copy(alpha = 0.25f)
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(38.dp)
                ) {
                    CanliNokta(
                        color = if (permissionStatus.allCoreGranted) Zumrut else UyariKehribar,
                        size = 7.dp
                    )
                }
            }
        }

        // Open Editorial Screen Time Hero (Zero Box Clutter!)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        BolumBasligi("EKRAN SÜRESİ")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = KullanimIstatistikYardimcisi.formatDuration(report.totalMillis),
                            fontSize = 44.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-1.5).sp,
                            color = MetinAna
                        )
                    }

                    IkincilButon(
                        text = if (showHourlyGraph) "Gizle" else "Saatlik",
                        icon = Icons.AutoMirrored.Outlined.ShowChart,
                        accent = showHourlyGraph,
                        height = 38.dp,
                        onClick = { showHourlyGraph = !showHourlyGraph }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$todayResisted dürtü yendin  •  ${report.unlockCount} ekran açma",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MetinIkincil
                )

                if (selection is DateRangeSelection.SingleDay && (selection as DateRangeSelection.SingleDay).date == today) {
                    val goalMinutes = VerimlilikMotoru.resolveDailyScreenGoalMinutes(
                        state.userGoals,
                        past7DayAvgTotalMinutes
                    )
                    val usesWeeklyBaseline = past7DayAvgTotalMinutes >= 20.0
                    val usedMinutes = (report.totalMillis / 60_000f)
                    val goalFraction = (usedMinutes / goalMinutes.toFloat()).coerceIn(0f, 1f)
                    val goalPct = ((usedMinutes / goalMinutes.toFloat()) * 100f).roundToInt()
                    val goalColor = kullanimCubuguRengi(goalFraction)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${if (usesWeeklyBaseline) "7 günlük ort. hedef" else "Günlük hedef"} " +
                                "(${KullanimIstatistikYardimcisi.formatDuration(goalMinutes * 60_000L)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MetinSoluk
                        )
                        Text(
                            text = "%$goalPct",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = goalColor
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(YuzeyKartiYukseltilmis)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(goalFraction.coerceAtLeast(if (report.totalMillis > 0L) 0.02f else 0f))
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(goalColor)
                        )
                    }
                }

                AnimatedVisibility(visible = showHourlyGraph) {
                    CamKart(
                        cornerRadius = 18.dp,
                        contentPadding = 16.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        when {
                            isLoadingReport -> Text(
                                text = "Kullanım verileri yükleniyor...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MetinIkincil
                            )
                            report.hourlyPoints.none { it.minutes > 0f } -> Text(
                                text = if (report.totalMillis > 0L) {
                                    "Toplam ${KullanimIstatistikYardimcisi.formatDuration(report.totalMillis)} kullanım kaydı var, ancak saatlere dağıtacak olay verisi yok."
                                } else {
                                    "Bu aralıkta kullanım kaydı yok."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MetinIkincil
                            )
                            else -> {
                                if (!report.hourlyDataAvailable) {
                                    val eventTotal = KullanimIstatistikYardimcisi.formatDuration(report.eventTotalMillis)
                                    val statsTotal = report.usageStatsTotalMillis?.let {
                                        KullanimIstatistikYardimcisi.formatDuration(it)
                                    }
                                    Text(
                                        text = buildString {
                                            append("Grafik gerçek olay kayıtlarını gösterir; bazı saatler eksik olabilir.")
                                            if (statsTotal != null) {
                                                append(" Android toplamı: $statsTotal • olay kayıtları: $eventTotal.")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MetinIkincil,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                if (startDate != endDate) {
                                    Text(
                                        text = "Saatlik çubuklar seçilen aralığın günlük ortalamasıdır.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MetinIkincil,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                SaatlikKullanimGrafigi(
                                    points = report.hourlyPoints,
                                    selectedHour = selectedHour,
                                    onSelectHour = { h -> selectedHour = if (selectedHour == h) null else h }
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Single Compact Action Strip (Only 1 item at a time — never stacked banners!)
        if (!permissionStatus.allCoreGranted) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(YuzeyKarti)
                        .clickable {
                            when {
                                !permissionStatus.accessibilityEnabled -> IzinYardimcisi.openAccessibilitySettings(context)
                                !permissionStatus.notificationListenerEnabled -> IzinYardimcisi.openNotificationListenerSettings(context)
                                !permissionStatus.usageStatsGranted -> IzinYardimcisi.openUsageAccessSettings(context)
                                else -> IzinYardimcisi.openOverlaySettings(context)
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = UyariKehribar, modifier = Modifier.size(18.dp))
                        Text(
                            text = "${missingPermissionLabel(permissionStatus)} (${permissionStatus.grantedCount}/4)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinAna
                        )
                    }
                    Text("Aç", style = MaterialTheme.typography.labelLarge, color = Zumrut)
                }
            }
        } else if (!state.userGoals.isConfigured) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(YuzeyKarti)
                        .clickable(onClick = onOpenGoalSetup)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Flag, contentDescription = null, tint = Zumrut, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Verimlilik çarpanı için günlük hedefini gir",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinAna
                        )
                    }
                    Text("Belirle", style = MaterialTheme.typography.labelLarge, color = Zumrut)
                }
            }
        }

        // Per-Hour App Breakdown (shown cleanly when user taps a dot on the Hourly Graph)
        val activeHour = if (showHourlyGraph && report.hourlyPoints.any { it.minutes > 0f }) selectedHour else null
        if (activeHour != null) {
            val hourApps = report.appsByHour[activeHour].orEmpty()
            val nextHour = (activeHour + 1) % 24
            val hourTotalMs = hourApps.sumOf { it.totalMillis }

            item(key = "hourly_breakdown_$activeHour") {
                CamKart(
                    highlighted = true,
                    cornerRadius = 18.dp,
                    contentPadding = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "%02d:00 – %02d:00".format(activeHour, nextHour),
                                style = MaterialTheme.typography.titleMedium,
                                color = Zumrut
                            )
                            Text(
                                text = if (hourApps.isEmpty()) "Bu saat aralığında kullanım yok" else KullanimIstatistikYardimcisi.formatDuration(hourTotalMs),
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = MetinIkincil
                            )
                        }
                        TextButton(onClick = { selectedHour = null }) {
                            Text("Kapat", color = MetinIkincil)
                        }
                    }

                    if (hourApps.isNotEmpty()) {
                        YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                        val safeHourTotal = hourTotalMs.coerceAtLeast(1L)
                        hourApps.forEachIndexed { idx, app ->
                            val frac = (app.totalMillis.toFloat() / safeHourTotal.toFloat()).coerceIn(0f, 1f)
                            val pct = (frac * 100f).roundToInt().coerceIn(0, 100)
                            val activeRule = state.rules.find {
                                it.enabled && it.targetType == KuralHedefTuru.APP && it.targetValue == app.packageName
                            }
                            key(app.packageName) {
                                AppUsageRow(
                                    app = app,
                                    fraction = frac,
                                    percent = pct,
                                    activeRule = activeRule,
                                    onClick = { selectedAppForSheet = app }
                                )
                            }
                            if (idx < hourApps.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Usage List Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BolumBasligi("UYGULAMALAR")
                Text(
                    text = "Ayar için dokun",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetinSoluk
                )
            }
        }

        // Flush Virtualized Grouped App List (ZERO awkward gap between items!)
        if (report.apps.isEmpty()) {
            item {
                CamKart(contentPadding = 18.dp, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isLoadingReport) "Kullanım verileri yükleniyor..." else "Bu tarih aralığında uygulama kullanımı yok.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MetinIkincil
                    )
                }
            }
        } else {
            val totalMs = report.totalMillis.coerceAtLeast(1L)
            val totalCount = report.apps.size
            itemsIndexed(report.apps, key = { _, app -> app.packageName }) { index, app ->
                val fraction = (app.totalMillis.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                val percentInt = (fraction * 100f).roundToInt().coerceIn(0, 100)
                val activeRule = remember(state.rules, app.packageName) {
                    state.rules.find {
                        it.enabled && it.targetType == KuralHedefTuru.APP && it.targetValue == app.packageName
                    }
                }
                val itemShape = when {
                    totalCount == 1 -> RoundedCornerShape(18.dp)
                    index == 0 -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                    index == totalCount - 1 -> RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)
                    else -> RoundedCornerShape(0.dp)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(itemShape)
                        .background(YuzeyKarti)
                ) {
                    AppUsageRow(
                        app = app,
                        fraction = fraction,
                        percent = percentInt,
                        activeRule = activeRule,
                        onClick = { selectedAppForSheet = app }
                    )
                    if (index < totalCount - 1) {
                        YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }

        // Tracked Chrome Websites Section
        if (trackedWebsites.isNotEmpty() || websiteRules.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 4.dp, top = 22.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BolumBasligi("SİTELER (CHROME)")
                    Text("Otomatik takip", style = MaterialTheme.typography.labelSmall, color = MetinSoluk)
                }
            }
            item {
                CamKart(cornerRadius = 22.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                    if (trackedWebsites.isNotEmpty()) {
                        val webTotalMs = trackedWebsites.sumOf { it.totalMillis }.coerceAtLeast(1L)
                        trackedWebsites.forEachIndexed { idx, site ->
                            val frac = (site.totalMillis.toFloat() / webTotalMs.toFloat()).coerceIn(0f, 1f)
                            val pct = (frac * 100f).roundToInt().coerceIn(0, 100)
                            val barColor = kullanimCubuguRengi(frac)
                            val isBlocked = websiteRules.any { it.enabled && it.targetValue.equals(site.appName, ignoreCase = true) }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                IkonRozeti(
                                    icon = Icons.Outlined.Language,
                                    tint = Zumrut,
                                    background = ZumrutKapsayici,
                                    size = 40.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = site.appName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontSize = 15.sp,
                                            color = MetinAna,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isBlocked) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(ZumrutKapsayici)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("Engelli", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Zumrut)
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.5.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(YuzeyKartiYukseltilmis)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(frac.coerceIn(0.04f, 1f))
                                                .height(4.5.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(barColor)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = KullanimIstatistikYardimcisi.formatDuration(site.totalMillis),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MetinAna
                                    )
                                    Text(
                                        text = "%$pct",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = barColor
                                    )
                                }
                            }
                            if (idx < trackedWebsites.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 18.dp))
                            }
                        }
                    } else {
                        websiteRules.forEachIndexed { idx, rule ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                IkonRozeti(
                                    icon = Icons.Outlined.Language,
                                    tint = Zumrut,
                                    background = ZumrutKapsayici,
                                    size = 40.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rule.displayName, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                                    Text(
                                        text = if (rule.enabled) "Chrome'da engelli" else "Pasif",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 12.sp,
                                        color = if (rule.enabled) Zumrut else MetinSoluk
                                    )
                                }
                            }
                            if (idx < websiteRules.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Date Presets Modal Sheet (Bugün / Son 7 / Son 14 / Son 28 / Tarih Seç)
    if (showDatePresetSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDatePresetSheet = false },
            containerColor = YuzeyKarti,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Tarih Aralığı",
                    style = MaterialTheme.typography.titleLarge,
                    color = MetinAna
                )
                Spacer(modifier = Modifier.height(4.dp))
                DatePresetOption("Bugün", selected = selection is DateRangeSelection.SingleDay && (selection as DateRangeSelection.SingleDay).date == today) {
                    selection = DateRangeSelection.SingleDay(today)
                    showDatePresetSheet = false
                }
                DatePresetOption("Son 7 Gün", selected = selection == DateRangeSelection.LastNDays(7)) {
                    selection = DateRangeSelection.LastNDays(7)
                    showDatePresetSheet = false
                }
                DatePresetOption("Son 14 Gün", selected = selection == DateRangeSelection.LastNDays(14)) {
                    selection = DateRangeSelection.LastNDays(14)
                    showDatePresetSheet = false
                }
                DatePresetOption("Son 28 Gün", selected = selection == DateRangeSelection.LastNDays(28)) {
                    selection = DateRangeSelection.LastNDays(28)
                    showDatePresetSheet = false
                }
                YumusakAyirici(modifier = Modifier.padding(vertical = 4.dp))
                AnaVurguButonu(
                    text = "Tarih Seç (Takvim)",
                    icon = Icons.Outlined.CalendarMonth,
                    onClick = {
                        showDatePresetSheet = false
                        showCalendarDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(22.dp))
            }
        }
    }

    // Material 3 DateRangePicker Calendar Dialog
    if (showCalendarDialog) {
        val pickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showCalendarDialog = false },
            colors = DatePickerDefaults.colors(containerColor = YuzeyKarti),
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedStartDateMillis != null && pickerState.selectedEndDateMillis != null,
                    onClick = {
                        val sMs = pickerState.selectedStartDateMillis ?: return@TextButton
                        val eMs = pickerState.selectedEndDateMillis ?: return@TextButton
                        val sDate = Instant.ofEpochMilli(sMs).atZone(ZoneId.of("UTC")).toLocalDate()
                        val eDate = Instant.ofEpochMilli(eMs).atZone(ZoneId.of("UTC")).toLocalDate()
                        selection = if (sDate == eDate) {
                            DateRangeSelection.SingleDay(sDate)
                        } else {
                            DateRangeSelection.CustomRange(sDate, eDate)
                        }
                        showCalendarDialog = false
                    }
                ) {
                    Text("Uygula", color = Zumrut, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCalendarDialog = false }) {
                    Text("İptal", color = MetinIkincil)
                }
            }
        ) {
            DateRangePicker(
                state = pickerState,
                title = {
                    Text(
                        text = "İki Tarih Arası Seç",
                        style = MaterialTheme.typography.titleMedium,
                        color = MetinAna,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                colors = DatePickerDefaults.colors(
                    containerColor = YuzeyKarti,
                    selectedDayContainerColor = Zumrut,
                    selectedDayContentColor = Color(0xFF052016),
                    dayInSelectionRangeContainerColor = ZumrutKapsayici,
                    dayInSelectionRangeContentColor = MetinAna,
                    todayDateBorderColor = Zumrut
                )
            )
        }
    }

    // Per-App Configuration Bottom Sheet
    val tappedApp = selectedAppForSheet
    if (tappedApp != null) {
        AppControlBottomSheet(
            app = tappedApp,
            state = state,
            todayIso = today.toString(),
            onDismiss = { selectedAppForSheet = null },
            onAddDailyNote = onAddDailyNote,
            onSaveRule = { mode, dailyMin, startMin, endMin, msgId ->
                onSaveAppRule(tappedApp.packageName, tappedApp.appName, mode, dailyMin, startMin, endMin, msgId)
                selectedAppForSheet = null
            },
            onRemoveRule = {
                onDeleteAppRule(tappedApp.packageName)
                selectedAppForSheet = null
            },
            onToggleIncognito = onToggleIncognito,
            onToggleShorts = onToggleShorts,
            onToggleReels = onToggleReels,
            onToggleExplore = onToggleExplore,
            onToggleFbReels = onToggleFbReels,
            onToggleSnapSpotlight = onToggleSnapSpotlight,
            onToggleXForYou = onToggleXForYou,
            onAddCustomMessage = onAddCustomMessage
        )
    }
}

@Composable
private fun AppUsageRow(
    app: UygulamaKullanimIstatistigi,
    fraction: Float,
    percent: Int,
    activeRule: EngelKurali?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    // Async cached icon decoding off the Main Thread (zero scroll jank!)
    val iconBitmap by produceState<ImageBitmap?>(
        initialValue = KullanimIstatistikYardimcisi.getCachedIcon(app.packageName),
        key1 = app.packageName
    ) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                KullanimIstatistikYardimcisi.loadAppIconImageBitmap(context, app.packageName)
            }
        }
    }
    val barColor = kullanimCubuguRengi(fraction)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Real App Icon
        val bmp = iconBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = app.appName,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(YuzeyKartiYukseltilmis)
            ) {
                Text(
                    text = app.appName.take(1).uppercase(),
                    color = Zumrut,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }

        // Center: Name + Dynamic Color Length Bar
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 15.sp,
                    color = MetinAna,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (activeRule != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ZumrutKapsayici)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = when (activeRule.mode) {
                                KuralModu.FULL_BLOCK -> "Engelli"
                                KuralModu.DAILY_LIMIT -> "${activeRule.dailyLimitMinutes}dk"
                                KuralModu.SCHEDULE -> "Saatli"
                                KuralModu.SESSION_LIMIT -> "Oturum"
                                KuralModu.ALLOWED_WINDOWS -> "Pencere"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Zumrut
                        )
                    }
                }
            }

            // Length Bar whose width & color adapt to total time share
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(YuzeyKartiYukseltilmis)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                        .height(4.5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(barColor)
                )
            }
        }

        // Right: Duration (e.g., 4s 32dk) & Percentage (%38)
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = KullanimIstatistikYardimcisi.formatDuration(app.totalMillis),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MetinAna
            )
            Text(
                text = "%$percent",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = barColor
            )
        }
    }
}

@Composable
fun SaatlikKullanimGrafigi(
    points: List<SaatlikKullanimNoktasi>,
    selectedHour: Int?,
    onSelectHour: (Int) -> Unit
) {
    val maxMin = (points.maxOfOrNull { it.minutes } ?: 15f).coerceAtLeast(15f)
    val ceilMax = ((maxMin / 5f).toInt() + 1) * 5
    val peak = points.maxByOrNull { it.minutes }
    val selectedPoint = selectedHour?.let { h -> points.getOrNull(h) }
    val haptic = LocalHapticFeedback.current
    var lastScrubHour by remember { mutableStateOf<Int?>(null) }
    val barReveal = remember { Animatable(0f) }

    LaunchedEffect(points) {
        barReveal.snapTo(0f)
        barReveal.animateTo(1f, animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Saatlik Dağılım",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MetinAna
                )
                Text(
                    text = "Detay için çubuğa dokun veya kaydır",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetinSoluk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val badgeLabel: String
            val badgeValue: String
            when {
                selectedPoint != null -> {
                    badgeLabel = "SAAT"
                    badgeValue = "%02d:00 • %d dk".format(selectedPoint.hour, selectedPoint.minutes.roundToInt())
                }
                peak != null && peak.minutes >= 1f -> {
                    badgeLabel = "ZİRVE"
                    badgeValue = "%02d:00 • %d dk".format(peak.hour, peak.minutes.roundToInt())
                }
                else -> {
                    badgeLabel = "VERİ"
                    badgeValue = "Henüz yok"
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(ZumrutKapsayici, YuzeyKartiYukseltilmis)))
                    .border(1.dp, InceCerceve.copy(alpha = 0.75f), RoundedCornerShape(50))
                    .widthIn(max = 158.dp)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    text = badgeLabel,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MetinSoluk
                )
                Text(
                    text = badgeValue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Zumrut,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(136.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (points.isEmpty()) return@detectTapGestures
                            val chartW = size.width.toFloat().coerceAtLeast(1f)
                            val idx = ((offset.x / chartW) * points.size).toInt().coerceIn(0, points.lastIndex)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectHour(idx)
                        }
                    }
                    .pointerInput(points) {
                        detectHorizontalDragGestures { change, _ ->
                            if (points.isEmpty()) return@detectHorizontalDragGestures
                            val chartW = size.width.toFloat().coerceAtLeast(1f)
                            val idx = ((change.position.x / chartW) * points.size).toInt().coerceIn(0, points.lastIndex)
                            if (idx != lastScrubHour) {
                                lastScrubHour = idx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectHour(idx)
                            }
                        }
                    }
            ) {
                val topPad = 8.dp.toPx()
                val bottomPad = 6.dp.toPx()
                val chartW = size.width
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                // Dashed horizontal reference lines (0%, 50%, 100%)
                for (i in 0..2) {
                    val y = topPad + chartH * (i / 2f)
                    drawLine(
                        color = HafifAyirici,
                        start = Offset(0f, y),
                        end = Offset(chartW, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (i == 2) null else dashEffect
                    )
                }

                if (points.isEmpty()) return@Canvas
                val slotW = chartW / points.size
                val barW = (slotW * 0.56f).coerceIn(4.dp.toPx(), 12.dp.toPx())
                val corner = CornerRadius(barW / 2f, barW / 2f)

                points.forEachIndexed { index, pt ->
                    val left = index * slotW + (slotW - barW) / 2f
                    val isSelected = selectedHour == index

                    // Subtle background track bar for visual rhythm
                    drawRoundRect(
                        color = if (isSelected) Zumrut.copy(alpha = 0.14f) else YuzeyKartiYukseltilmis.copy(alpha = 0.7f),
                        topLeft = Offset(left, topPad),
                        size = Size(barW, chartH),
                        cornerRadius = corner
                    )

                    val norm = (pt.minutes / ceilMax.toFloat()).coerceIn(0f, 1f) * barReveal.value
                    if (pt.minutes >= 0.3f) {
                        val barH = (chartH * norm).coerceAtLeast(6.dp.toPx())
                        val topY = topPad + chartH - barH
                        val topColor = if (isSelected) Zumrut else kullanimCubuguRengi(norm * 0.75f)
                        val bottomColor = topColor.copy(alpha = if (isSelected) 0.95f else 0.55f)

                        if (isSelected) {
                            drawRoundRect(
                                color = Zumrut.copy(alpha = 0.24f),
                                topLeft = Offset(left - 2.dp.toPx(), topY - 2.dp.toPx()),
                                size = Size(barW + 4.dp.toPx(), barH + 2.dp.toPx()),
                                cornerRadius = CornerRadius((barW + 4.dp.toPx()) / 2f, (barW + 4.dp.toPx()) / 2f)
                            )
                        }

                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(topColor, bottomColor),
                                startY = topY,
                                endY = topPad + chartH
                            ),
                            topLeft = Offset(left, topY),
                            size = Size(barW, barH),
                            cornerRadius = corner
                        )
                    } else if (isSelected) {
                        // Highlight marker even when 0m so user sees selected hour clearly
                        drawRoundRect(
                            color = Zumrut.copy(alpha = 0.65f),
                            topLeft = Offset(left, topPad + chartH - 4.dp.toPx()),
                            size = Size(barW, 4.dp.toPx()),
                            cornerRadius = corner
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Clean Y-Axis scale labels
            Column(
                modifier = Modifier.height(136.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("${ceilMax}dk", fontSize = 10.sp, color = MetinSoluk)
                Text("${ceilMax / 2}dk", fontSize = 10.sp, color = MetinSoluk)
                Text("0", fontSize = 10.sp, color = MetinSoluk)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 34.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("00", "06", "12", "18", "23").forEach { lbl ->
                Text("$lbl:00", style = MaterialTheme.typography.labelSmall, color = MetinSoluk)
            }
        }
    }
}

@Composable
private fun DatePresetOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) ZumrutKapsayici else YuzeyKartiYukseltilmis)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) Zumrut else MetinAna
        )
        if (selected) {
            CanliNokta(color = Zumrut, size = 8.dp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppControlBottomSheet(
    app: UygulamaKullanimIstatistigi,
    state: UygulamaDurumu,
    todayIso: String,
    onDismiss: () -> Unit,
    onAddDailyNote: (GunlukNot) -> Unit,
    onSaveRule: (KuralModu, Int, Int, Int, String?) -> Unit,
    onRemoveRule: () -> Unit,
    onToggleIncognito: (Boolean) -> Unit,
    onToggleShorts: (Boolean) -> Unit,
    onToggleReels: (Boolean) -> Unit,
    onToggleExplore: (Boolean) -> Unit,
    onToggleFbReels: (Boolean) -> Unit,
    onToggleSnapSpotlight: (Boolean) -> Unit,
    onToggleXForYou: (Boolean) -> Unit,
    onAddCustomMessage: (OzelMesaj) -> Unit
) {
    val existingRule = remember(state.rules, app.packageName) {
        state.rules.find { it.targetType == KuralHedefTuru.APP && it.targetValue == app.packageName }
    }

    var selectedMode by remember { mutableStateOf(existingRule?.mode ?: KuralModu.DAILY_LIMIT) }
    var dailyMinutes by remember { mutableIntStateOf(existingRule?.dailyLimitMinutes ?: 30) }
    var scheduleStartHour by remember { mutableIntStateOf((existingRule?.scheduleStartMinute ?: (23 * 60)) / 60) }
    var scheduleEndHour by remember { mutableIntStateOf((existingRule?.scheduleEndMinute ?: (7 * 60)) / 60) }
    var selectedMsgId by remember { mutableStateOf(existingRule?.customMessageId) }
    var showNewMsgDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }

    val isInstagram = app.packageName.contains("instagram", ignoreCase = true)
    val isYouTube = app.packageName.contains("youtube", ignoreCase = true)
    val isChrome = app.packageName.contains("chrome", ignoreCase = true)
    val isFacebook = app.packageName.contains("facebook", ignoreCase = true)
    val isSnapchat = app.packageName.contains("snapchat", ignoreCase = true)
    val isTwitterX = app.packageName.contains("twitter", ignoreCase = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(app.appName, style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                    Text(
                        text = "Kullanım: ${KullanimIstatistikYardimcisi.formatDuration(app.totalMillis)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Zumrut
                    )
                }
                if (existingRule != null) {
                    TextButton(onClick = onRemoveRule) {
                        Text("Kuralı Sil", color = MetinSoluk)
                    }
                }
            }

            // Quick Action: Bugüne Not Ekle
            IkincilButon(
                text = "Bugüne Not Ekle (Kendime Hatırlatıcı)",
                icon = Icons.Outlined.EditNote,
                accent = true,
                onClick = { showAddNoteDialog = true },
                modifier = Modifier.fillMaxWidth()
            )

            // Contextual In-App Controls
            if (isInstagram || isYouTube || isChrome || isFacebook || isSnapchat || isTwitterX) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ArkaPlanKoyu)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isInstagram) {
                        InAppToggleRow("Reels Engelle", "Reels akışına girince otomatik geri çıkar", state.settings.instagramReelsBlockEnabled, onToggleReels)
                        YumusakAyirici()
                        InAppToggleRow("Keşfet Engelle", "Keşfet akışını engelle", state.settings.instagramExploreBlockEnabled, onToggleExplore)
                    }
                    if (isYouTube) {
                        InAppToggleRow("YouTube Shorts Engelle", "Normal videolar açık, Shorts engelli", state.settings.youtubeShortsBlockEnabled, onToggleShorts)
                    }
                    if (isFacebook) {
                        InAppToggleRow("Facebook Reels Engelle", "Kısa Reels akışını otomatik engelle", state.settings.facebookReelsBlockEnabled, onToggleFbReels)
                    }
                    if (isSnapchat) {
                        InAppToggleRow("Snapchat Spotlight Engelle", "Spotlight video akışını engelle", state.settings.snapchatSpotlightBlockEnabled, onToggleSnapSpotlight)
                    }
                    if (isTwitterX) {
                        InAppToggleRow("X \"Sana Özel\" Engelle", "Algoritmik Sana Özel sekmesini engelle", state.settings.xForYouBlockEnabled, onToggleXForYou)
                    }
                    if (isChrome) {
                        InAppToggleRow("Gizli Sekme Engeli", "Acil durum kapalı • Anında kapatır", state.settings.incognitoBlockEnabled, onToggleIncognito)
                    }
                }
            }

            // Rule Type Selector
            Text("Kısıtlama Türü", style = MaterialTheme.typography.labelLarge, color = MetinIkincil)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { HapEtiket("Günlük Limit", selected = selectedMode == KuralModu.DAILY_LIMIT, onClick = { selectedMode = KuralModu.DAILY_LIMIT }) }
                item { HapEtiket("Ödül Penceresi", selected = selectedMode == KuralModu.ALLOWED_WINDOWS, onClick = { selectedMode = KuralModu.ALLOWED_WINDOWS }) }
                item { HapEtiket("Saat Aralığı", selected = selectedMode == KuralModu.SCHEDULE, onClick = { selectedMode = KuralModu.SCHEDULE }) }
                item { HapEtiket("Tam Engel", selected = selectedMode == KuralModu.FULL_BLOCK, onClick = { selectedMode = KuralModu.FULL_BLOCK }) }
            }

            if (selectedMode == KuralModu.ALLOWED_WINDOWS) {
                Text(
                    text = "Gün boyu kapalı kalır; sadece belirlenen ödül pencerelerinde (varsayılan 12:30-13:00 ve 19:00-19:30) açılır. Saatleri Ayarlar → Ödül Pencereleri bölümünden özelleştirebilirsin.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = MetinIkincil
                )
            }

            if (selectedMode == KuralModu.DAILY_LIMIT) {
                Text("Günlük kaç dakika bakabilirsin?", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(10, 15, 20, 30, 45, 60, 90, 120)) { min ->
                        HapEtiket(
                            text = "$min dk",
                            selected = dailyMinutes == min,
                            onClick = { dailyMinutes = min }
                        )
                    }
                }
            }

            if (selectedMode == KuralModu.SCHEDULE) {
                Text("Yasaklı Saat Aralığı", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HourStepper(
                        label = "Başlangıç",
                        hour = scheduleStartHour,
                        onChange = { scheduleStartHour = it },
                        modifier = Modifier.weight(1f)
                    )
                    HourStepper(
                        label = "Bitiş",
                        hour = scheduleEndHour,
                        onChange = { scheduleEndHour = it },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Custom Warning Message Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Uyarı Mesajın", style = MaterialTheme.typography.labelLarge, color = MetinIkincil)
                TextButton(onClick = { showNewMsgDialog = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = Zumrut, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Yeni Mesaj", color = Zumrut)
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    HapEtiket(
                        text = "Genel Mesajım",
                        selected = selectedMsgId == null,
                        onClick = { selectedMsgId = null }
                    )
                }
                items(state.messages.filterNot { it.isDefault || it.isIncognitoDefault }) { msg ->
                    HapEtiket(
                        text = msg.title,
                        selected = selectedMsgId == msg.id,
                        onClick = { selectedMsgId = msg.id }
                    )
                }
            }

            AnaVurguButonu(
                text = "Ayarları Kaydet",
                onClick = {
                    onSaveRule(
                        selectedMode,
                        dailyMinutes,
                        scheduleStartHour * 60,
                        scheduleEndHour * 60,
                        selectedMsgId
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showAddNoteDialog) {
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            containerColor = YuzeyKarti,
            shape = RoundedCornerShape(24.dp),
            title = { Text("${app.appName} — Bugüne Not", color = MetinAna) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("Örn: Bugün çok baktım, akşam 9'dan sonra açma!", color = MetinSoluk) },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                AnaVurguButonu(
                    text = "Notu Kaydet",
                    enabled = noteText.trim().isNotEmpty(),
                    height = 42.dp,
                    onClick = {
                        onAddDailyNote(
                            GunlukNot(
                                dateIso = todayIso,
                                packageName = app.packageName,
                                appName = app.appName,
                                content = noteText.trim()
                            )
                        )
                        showAddNoteDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) { Text("İptal", color = MetinIkincil) }
            }
        )
    }

    if (showNewMsgDialog) {
        var title by remember { mutableStateOf("${app.appName} Mesajım") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewMsgDialog = false },
            containerColor = YuzeyKarti,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Bu Uygulama İçin Mesaj Yaz", color = MetinAna) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Başlık") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Kendine notun") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                AnaVurguButonu(
                    text = "Ekle",
                    enabled = title.isNotBlank() && body.isNotBlank(),
                    height = 42.dp,
                    onClick = {
                        val msg = OzelMesaj(title = title.trim(), body = body.trim())
                        onAddCustomMessage(msg)
                        selectedMsgId = msg.id
                        showNewMsgDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showNewMsgDialog = false }) { Text("İptal", color = MetinIkincil) }
            }
        )
    }
}

@Composable
private fun InAppToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
        }
        YesilAnahtar(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun HourStepper(
    label: String,
    hour: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ArkaPlanKoyu)
            .padding(vertical = 10.dp, horizontal = 12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MetinSoluk)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "−",
                fontSize = 20.sp,
                color = Zumrut,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onChange((hour + 23) % 24) }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
            Text(
                text = "%02d:00".format(hour),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MetinAna
            )
            Text(
                text = "+",
                fontSize = 20.sp,
                color = Zumrut,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onChange((hour + 1) % 24) }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

private fun missingPermissionLabel(status: IzinDurumu): String = when {
    !status.accessibilityEnabled -> "Erişilebilirlik servisi gerekli"
    !status.notificationListenerEnabled -> "Gizli sekme için bildirim erişimi gerekli"
    !status.usageStatsGranted -> "Süre takibi için kullanım erişimi gerekli"
    else -> "Engel ekranı için üstte gösterme izni gerekli"
}
