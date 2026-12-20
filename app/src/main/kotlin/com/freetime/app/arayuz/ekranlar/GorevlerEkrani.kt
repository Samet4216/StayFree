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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import com.freetime.app.arayuz.bilesenler.PuanHalkasi
import com.freetime.app.arayuz.bilesenler.kullanimCubuguRengi
import com.freetime.app.arayuz.tema.InceCerceve
import com.freetime.app.arayuz.tema.UyariKehribar
import com.freetime.app.arayuz.tema.Zumrut
import com.freetime.app.arayuz.tema.ZumrutKapsayici
import com.freetime.app.veri.AralikKullanimRaporu
import com.freetime.app.veri.EngelAksiyonu
import com.freetime.app.veri.GunVerimlilikSonucu
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.veri.UygulamaKullanimIstatistigi
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.veri.RozetKategorisi
import com.freetime.app.veri.RozetOgesi
import com.freetime.app.veri.GunlukGorev
import com.freetime.app.veri.DegerlendirilmisGorev
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.YukluUygulamaBilgisi
import com.freetime.app.veri.VerimlilikMotoru
import com.freetime.app.veri.GorevDurumu
import com.freetime.app.veri.GorevTuru
import com.freetime.app.veri.Nadirlik
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.veri.KullaniciHedefleri
import com.freetime.app.veri.VeriDeposu
import com.freetime.app.arayuz.bilesenler.YesilAnahtar
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.HapEtiket
import com.freetime.app.arayuz.bilesenler.IkincilButon
import com.freetime.app.arayuz.bilesenler.AnaVurguButonu
import com.freetime.app.arayuz.bilesenler.BolumBasligi
import com.freetime.app.arayuz.bilesenler.ParcaliSecici
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.tema.TehlikeYumusak
import com.freetime.app.arayuz.tema.TehlikeKapsayici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.OrmanCerceve
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.OrmanKoyu
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun GorevlerEkrani(
    state: UygulamaDurumu,
    installedApps: List<YukluUygulamaBilgisi>,
    refreshTick: Int,
    todayResisted: Int,
    todayEmergencies: Int,
    allPermissionsGranted: Boolean,
    initialOpenBadges: Boolean = false,
    onConsumeInitialOpenBadges: () -> Unit = {},
    initialOpenGoals: Boolean = false,
    onConsumeInitialOpenGoals: () -> Unit = {},
    onOpenDrawer: () -> Unit,
    onSaveUserGoals: (KullaniciHedefleri) -> Unit,
    onAddQuest: (GunlukGorev) -> Unit,
    onToggleCustomQuest: (String, Boolean) -> Unit,
    onDeleteQuest: (String) -> Unit
) {
    val context = LocalContext.current
    val today = remember(refreshTick) { LocalDate.now() }
    val todayIso = today.toString()

    // Async off-main-thread UsageStats loading (zero lag!)
    var todayUsageMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var todayTotalMin by remember { mutableIntStateOf(0) }
    var todayLaunchesMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var todayHourlyPoints by remember { mutableStateOf<List<com.freetime.app.veri.SaatlikKullanimNoktasi>>(emptyList()) }
    var todayHourlyDataAvailable by remember { mutableStateOf(false) }
    var todayReportLoaded by remember { mutableStateOf(false) }
    var pastAvgMap by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
    var pastAvgTotal by remember { mutableStateOf(0.0) }
    var todayUnlocks by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshTick) {
        val loaded = withContext(Dispatchers.IO) {
            val todayReport = KullanimIstatistikYardimcisi.getUsageReportForRange(context, today, today)
            val past7 = KullanimIstatistikYardimcisi.getPast7DaySummary(context)
            todayReport to past7
        }
        val (todayReport, past7) = loaded
        todayUsageMap = todayReport.apps.associate { it.packageName to (it.totalMillis / 60_000L).toInt() }
        todayTotalMin = (todayReport.totalMillis / 60_000L).toInt()
        todayLaunchesMap = todayReport.apps.associate { it.packageName to it.launchCount }
        todayHourlyPoints = todayReport.hourlyPoints
        todayHourlyDataAvailable = todayReport.hourlyDataAvailable
        todayUnlocks = todayReport.unlockCount
        pastAvgMap = past7.avgMinutesByPackage
        pastAvgTotal = past7.avgTotalMinutes
        todayReportLoaded = true
    }

    val appLabelsByPkg = remember(installedApps) { installedApps.associate { it.packageName to it.appName } }

    val summary = remember(state, todayUsageMap, todayTotalMin, todayLaunchesMap, todayHourlyPoints, todayHourlyDataAvailable, pastAvgMap, pastAvgTotal, todayResisted, todayEmergencies, todayUnlocks, allPermissionsGranted, appLabelsByPkg) {
        VerimlilikMotoru.evaluate(
            state = state,
            todayIso = todayIso,
            todayUsageMinutesByPkg = todayUsageMap,
            todayTotalMinutes = todayTotalMin,
            past7DayAvgTotalMinutes = pastAvgTotal,
            todayResistedCount = todayResisted,
            todayEmergencyCount = todayEmergencies,
            todayUnlocks = todayUnlocks,
            allPermissionsGranted = allPermissionsGranted,
            past7DayAvgByPkg = pastAvgMap,
            appLabelsByPkg = appLabelsByPkg,
            todayHourlyPoints = todayHourlyPoints,
            todayLaunchesByPkg = todayLaunchesMap,
            todayHourlyDataAvailable = todayHourlyDataAvailable
        )
    }

    LaunchedEffect(summary.badges) {
        val unlockedIds = summary.badges.filter { it.unlocked }.map { it.id }
        if (unlockedIds.isNotEmpty()) {
            VeriDeposu.getInstance(context).recordUnlockedBadges(unlockedIds)
        }
    }

    LaunchedEffect(todayIso, summary.isScoreRevealed, todayReportLoaded, allPermissionsGranted) {
        if (summary.isScoreRevealed && todayReportLoaded && allPermissionsGranted) {
            withContext(Dispatchers.IO) {
                val repo = VeriDeposu.getInstance(context)
                repo.finalizeDailyQuests(todayIso, todayUsageMap, todayTotalMin, todayLaunchesMap)
                repo.saveDailyScoreSnapshotIfAbsent(
                    todayIso,
                    GunVerimlilikSonucu(
                        points = summary.efficiencyScore,
                        label = summary.efficiencyLabel,
                        breakdown = summary.breakdown
                    )
                )
            }
        }
    }

    var showAddQuestDialog by remember { mutableStateOf(false) }
    var showBadgesPage by remember { mutableStateOf(initialOpenBadges) }
    var showGoalSheet by remember { mutableStateOf(initialOpenGoals) }
    var showMathBreakdown by remember { mutableStateOf(false) }
    var activeSectionTab by remember { mutableIntStateOf(0) } // 0 = Görevlerim, 1 = Takvim, 2 = Günün 5'lisi
    var selectedCalendarMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedCalendarDate by remember { mutableStateOf<LocalDate?>(null) }
    var dismissedEveningPrompt by remember { mutableStateOf(false) }

    val pendingEveningQuests = remember(summary.evaluatedTodayQuests, summary.isScoreRevealed) {
        if (!summary.isScoreRevealed) emptyList()
        else summary.evaluatedTodayQuests.filter {
            it.quest.type == GorevTuru.CUSTOM_TASK && it.quest.manualAnswer == null && !it.quest.manualCompleted
        }
    }

    LaunchedEffect(initialOpenBadges) {
        if (initialOpenBadges) {
            showBadgesPage = true
            onConsumeInitialOpenBadges()
        }
    }

    LaunchedEffect(initialOpenGoals) {
        if (initialOpenGoals) {
            showGoalSheet = true
            onConsumeInitialOpenGoals()
        }
    }

    if (showBadgesPage) {
        RozetDetayGorunumu(
            badges = summary.badges,
            onBack = { showBadgesPage = false }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clean Minimal Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(YuzeyKarti)
                    ) {
                        Icon(Icons.Outlined.Menu, contentDescription = "Menü", tint = MetinAna, modifier = Modifier.size(20.dp))
                    }
                    Text("Görevler", style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IkincilButon(
                        text = if (state.userGoals.isConfigured) "Hedefim" else "Hedef Gir",
                        accent = !state.userGoals.isConfigured,
                        height = 40.dp,
                        onClick = { showGoalSheet = true }
                    )
                    IconButton(
                        onClick = { showAddQuestDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(OrmanKapsayici)
                            .border(0.7.dp, OrmanCerceve, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Görev Ekle", tint = OrmanVurgu, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Clean Editorial Efficiency Summary (Point-based 0..1000, reveals at 21:00)
        item {
            CamKart(highlighted = false, cornerRadius = 20.dp, contentPadding = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        BolumBasligi("GÜNÜN VERİMİ")
                        Spacer(modifier = Modifier.height(6.dp))
                        val levelColor = seviyeRengi(summary.level)
                        if (summary.isScoreRevealed) {
                            Text(
                                text = summary.efficiencyLabel,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.5).sp,
                                color = MetinAna
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Seviye ${summary.level}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = levelColor
                                )
                                Text(
                                    text = "• +${summary.todayEarnedXp} XP • ${summary.breakdown.goalMultiplier}x",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 12.sp,
                                    color = MetinIkincil
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = OrmanVurgu,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Hesaplanıyor",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.5).sp,
                                    color = MetinAna
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            val remH = summary.minutesUntilReveal / 60
                            val remM = summary.minutesUntilReveal % 60
                            val remStr = if (remH > 0) "${remH}s ${remM}dk kaldı" else "${remM}dk kaldı"
                            Text(
                                text = "21:00'de açıklanacak • $remStr",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = MetinIkincil
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Seviye ${summary.level}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = levelColor
                                )
                                Text(
                                    text = "• ${summary.xpInCurrentLevel}/${summary.xpPerLevel} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MetinSoluk
                                )
                            }
                        }
                    }

                    PuanHalkasi(
                        points = summary.efficiencyScore,
                        revealed = summary.isScoreRevealed,
                        size = 86.dp,
                        strokeWidth = 6.5.dp
                    )
                }

                if (summary.breakdown.topWatchedApps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val topNames = summary.breakdown.topWatchedApps.joinToString(", ") { it.appName }
                    Text(
                        text = "Önceki verilerden takip edilen: $topNames",
                        style = MaterialTheme.typography.labelSmall,
                        color = MetinSoluk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(YuzeyKartiYukseltilmis)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(summary.levelProgress.coerceIn(0.03f, 1f))
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(OrmanVurgu)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val goalStatus = if (state.userGoals.isConfigured) {
                        "Hedef: ${state.userGoals.dailyScreenGoalMinutes} dk/gün"
                    } else {
                        "İlk hedefini belirle"
                    }
                    Text(
                        text = goalStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.userGoals.isConfigured) MetinIkincil else OrmanVurgu,
                        modifier = Modifier.clickable { showGoalSheet = true }
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showMathBreakdown = !showMathBreakdown }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Outlined.Calculate, contentDescription = null, tint = MetinIkincil, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (showMathBreakdown) "Gizle" else "Puan Kriterleri",
                            style = MaterialTheme.typography.labelSmall,
                            color = MetinIkincil
                        )
                    }
                }

                AnimatedVisibility(visible = showMathBreakdown) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 14.dp)
                    ) {
                        YumusakAyirici()
                        if (!summary.isScoreRevealed) {
                            Text(
                                text = "Gün içi tahmini kriterler — kesin puan akşam 21:00'de açıklanır.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MetinSoluk
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        MathScoreRow(
                            label = "Ekran Özgürlüğü & Toplam Süre (ort. ${summary.breakdown.past7DayAvgMinutes} dk)",
                            score = summary.breakdown.screenFreedomScore,
                            max = VerimlilikMotoru.MAX_SCREEN_FREEDOM
                        )
                        MathScoreRow(
                            label = "Gece Koruması (00:00 - 06:00)",
                            score = summary.breakdown.circadianScore,
                            max = VerimlilikMotoru.MAX_CIRCADIAN,
                            available = todayHourlyDataAvailable
                        )
                        MathScoreRow(
                            label = "Telefonsuz Odak Saatleri (Gündüz)",
                            score = summary.breakdown.peakDayHourScore,
                            max = VerimlilikMotoru.MAX_PEAK_DAY_HOUR,
                            available = todayHourlyDataAvailable
                        )
                        MathScoreRow(
                            label = "Refleks & Mikro-Kontrol Disiplini",
                            score = summary.breakdown.impulseControlScore,
                            max = VerimlilikMotoru.MAX_IMPULSE_CONTROL
                        )
                        MathScoreRow(
                            label = "Alışkanlık, Kural & Görev Disiplini",
                            score = summary.breakdown.disciplineScore,
                            max = VerimlilikMotoru.MAX_DISCIPLINE
                        )
                        if (summary.breakdown.modifiers.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            YumusakAyirici()
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ÖDÜLLER & GİZLİ BAĞIMLILIK TESPİTLERİ",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                                color = MetinSoluk
                            )
                            summary.breakdown.modifiers.forEach { mod ->
                                val isPositive = mod.pointsDelta > 0
                                val isNeutral = mod.pointsDelta == 0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mod.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = when {
                                                isPositive -> OrmanVurgu
                                                isNeutral -> MetinIkincil
                                                else -> TehlikeYumusak
                                            }
                                        )
                                        Text(
                                            text = mod.detail,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = MetinIkincil
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            isNeutral -> "Rapor"
                                            isPositive -> "+${mod.pointsDelta}"
                                            else -> "${mod.pointsDelta}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isPositive -> OrmanVurgu
                                            isNeutral -> MetinIkincil
                                            else -> TehlikeYumusak
                                        }
                                    )
                                }
                            }
                        }
                        if (summary.breakdown.topWatchedApps.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            summary.breakdown.topWatchedApps.forEach { app ->
                                val diffText = if (app.reductionPercent >= 0) {
                                    "%${app.reductionPercent} daha az"
                                } else {
                                    "%${-app.reductionPercent} daha fazla"
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "• ${app.appName} (ort. ${app.pastAvgMinutes} dk → ${app.todayMinutes} dk)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MetinIkincil
                                    )
                                    Text(
                                        text = diffText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (app.reductionPercent >= 0) OrmanVurgu else TehlikeYumusak
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compact Rozetlerim Row (Hidden behind tap)
        item {
            val unlockedCount = summary.badges.count { it.unlocked }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(YuzeyKarti)
                    .clickable { showBadgesPage = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = OrmanVurgu, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Rozetlerim", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                        Text("$unlockedCount / ${summary.badges.size} başarım açıldı", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                    }
                }
                Icon(Icons.Outlined.ChevronRight, contentDescription = "Rozetlerim", tint = MetinSoluk)
            }
        }

        // Clean Segmented Switcher: Görevlerim | Takvim | Günün 5'lisi
        item {
            ParcaliSecici(
                options = listOf(
                    "Görevler (${summary.evaluatedTodayQuests.size})",
                    "Takvim",
                    "Günün 5'lisi"
                ),
                selectedIndex = activeSectionTab,
                onSelect = { activeSectionTab = it }
            )
        }

        if (activeSectionTab == 0) {
            if (pendingEveningQuests.isNotEmpty()) {
                item {
                    CamKart(highlighted = true, cornerRadius = 18.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Akşam 21:00 Yoklaması", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                                Text(
                                    text = "${pendingEveningQuests.size} bireysel görevin onayını bekliyor",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 12.sp,
                                    color = MetinIkincil
                                )
                            }
                            IkincilButon(
                                text = "Yanıtla",
                                accent = true,
                                height = 36.dp,
                                onClick = { dismissedEveningPrompt = false }
                            )
                        }
                    }
                }
            }
            if (summary.evaluatedTodayQuests.isEmpty()) {
                item {
                    CamKart(contentPadding = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Bugün henüz görev eklemedin. Sağ üstteki '+' butonundan bireysel görev ekleyebilir veya 'Günün 5'lisi' sekmesinden meydan okuma alabilirsin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinIkincil
                        )
                    }
                }
            } else {
                item {
                    CamKart(cornerRadius = 18.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                        summary.evaluatedTodayQuests.forEachIndexed { idx, item ->
                            QuestRow(
                                item = item,
                                isEveningRevealTime = summary.isScoreRevealed,
                                onAnswerCustom = { done ->
                                    if (item.quest.type == GorevTuru.CUSTOM_TASK) {
                                        onToggleCustomQuest(item.quest.id, done)
                                    }
                                },
                                onDelete = { onDeleteQuest(item.quest.id) }
                            )
                            if (idx < summary.evaluatedTodayQuests.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        } else if (activeSectionTab == 1) {
            item {
                VerimlilikTakvimiKarti(
                    month = selectedCalendarMonth,
                    today = today,
                    state = state,
                    pastAvgTotal = pastAvgTotal,
                    pastAvgMap = pastAvgMap,
                    appLabelsByPkg = appLabelsByPkg,
                    isTodayRevealed = summary.isScoreRevealed,
                    onChangeMonth = { selectedCalendarMonth = it },
                    onSelectDate = { selectedCalendarDate = it }
                )
            }
            item {
                OdakIsiHaritasiKarti(
                    today = today,
                    state = state,
                    pastAvgTotal = pastAvgTotal,
                    pastAvgMap = pastAvgMap,
                    appLabelsByPkg = appLabelsByPkg,
                    isTodayRevealed = summary.isScoreRevealed,
                    onSelectDate = { selectedCalendarDate = it }
                )
            }
        } else {
            val templates = VerimlilikMotoru.dailyRandomChallenges(todayIso)
            item {
                CamKart(cornerRadius = 18.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                    templates.forEachIndexed { idx, tpl ->
                        val alreadyAdded = state.quests.any { it.dateIso == todayIso && it.title == tpl.title }
                        val xp = (tpl.baseXp * tpl.multiplier).roundToInt()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    RarityTag(rarity = tpl.rarity)
                                    val modeTag = if (tpl.type == GorevTuru.CUSTOM_TASK) "21:00 Onaylı" else "Otomatik"
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(YuzeyKartiYukseltilmis)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = modeTag,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MetinIkincil
                                        )
                                    }
                                    Text(
                                        text = "${tpl.multiplier}x • +$xp XP",
                                        fontSize = 11.sp,
                                        color = MetinIkincil
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(tpl.title, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp, color = MetinAna)
                                Text(tpl.subtitle, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinSoluk)
                            }
                            Spacer(modifier = Modifier.size(10.dp))
                            IkincilButon(
                                text = if (alreadyAdded) "Alındı" else "Al",
                                accent = !alreadyAdded,
                                height = 34.dp,
                                onClick = {
                                    if (!alreadyAdded) {
                                        onAddQuest(
                                            GunlukGorev(
                                                dateIso = todayIso,
                                                type = tpl.type,
                                                title = tpl.title,
                                                targetMinutes = tpl.targetMinutes,
                                                baseXp = tpl.baseXp,
                                                difficultyMultiplier = tpl.multiplier
                                            )
                                        )
                                    }
                                }
                            )
                        }
                        if (idx < templates.lastIndex) {
                            YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }
    }

    if (pendingEveningQuests.isNotEmpty() && !dismissedEveningPrompt) {
        val currentQ = pendingEveningQuests.first()
        AlertDialog(
            onDismissRequest = { dismissedEveningPrompt = true },
            containerColor = YuzeyKarti,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Akşam 21:00 Görev Yoklaması", color = MetinAna) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Sabah aldığın bu görevi bugün gerçekleştirdin mi?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MetinIkincil
                    )
                    CamKart(cornerRadius = 14.dp, contentPadding = 14.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = currentQ.quest.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MetinAna
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ödül: +${currentQ.potentialXp} XP • ${currentQ.quest.difficultyMultiplier}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrmanVurgu
                        )
                    }
                    if (pendingEveningQuests.size > 1) {
                        Text(
                            text = "Bekleyen ${pendingEveningQuests.size} görevden 1. soru",
                            style = MaterialTheme.typography.labelSmall,
                            color = MetinSoluk
                        )
                    }
                }
            },
            confirmButton = {
                AnaVurguButonu(
                    text = "Yaptım",
                    height = 42.dp,
                    onClick = { onToggleCustomQuest(currentQ.quest.id, true) }
                )
            },
            dismissButton = {
                TextButton(onClick = { onToggleCustomQuest(currentQ.quest.id, false) }) {
                    Text("Yapamadım", color = TehlikeYumusak)
                }
            }
        )
    }

    val activeCalDate = selectedCalendarDate
    if (activeCalDate != null) {
        GunDetaySheet(
            date = activeCalDate,
            today = today,
            state = state,
            pastAvgTotal = pastAvgTotal,
            pastAvgMap = pastAvgMap,
            appLabelsByPkg = appLabelsByPkg,
            isTodayRevealed = summary.isScoreRevealed,
            onDismiss = { selectedCalendarDate = null }
        )
    }

    if (showAddQuestDialog) {
        AddQuestDialog(
            todayIso = todayIso,
            installedApps = installedApps,
            pastAvgMap = pastAvgMap,
            onDismiss = { showAddQuestDialog = false },
            onSave = {
                onAddQuest(it)
                showAddQuestDialog = false
            }
        )
    }

    if (showGoalSheet) {
        GoalSetupBottomSheet(
            currentGoals = state.userGoals,
            installedApps = installedApps,
            pastAvgTotalMinutes = pastAvgTotal,
            onDismiss = { showGoalSheet = false },
            onSave = { newGoals ->
                onSaveUserGoals(newGoals)
                showGoalSheet = false
            }
        )
    }
}

@Composable
private fun MathScoreRow(label: String, score: Int, max: Int, available: Boolean = true) {
    val targetRatio = if (available) {
        (score.toFloat() / max.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val ratio by androidx.compose.animation.core.animateFloatAsState(
        targetValue = targetRatio,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 550),
        label = "math_bar_ratio"
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MetinIkincil)
            Text(
                text = if (available) "$score / $max" else "Veri yok",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (available) OrmanVurgu else MetinSoluk
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(YuzeyKartiYukseltilmis)
        ) {
            if (available && ratio > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio.coerceIn(0.03f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(OrmanVurgu)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalSetupBottomSheet(
    currentGoals: KullaniciHedefleri,
    installedApps: List<YukluUygulamaBilgisi>,
    pastAvgTotalMinutes: Double,
    onDismiss: () -> Unit,
    onSave: (KullaniciHedefleri) -> Unit
) {
    var dailyGoalMin by remember { mutableIntStateOf(currentGoals.dailyScreenGoalMinutes) }
    var maxUnlocks by remember { mutableIntStateOf(currentGoals.maxDailyUnlocksGoal) }
    var zeroIncognito by remember { mutableStateOf(currentGoals.zeroIncognitoGoal) }
    var purpose by remember { mutableStateOf(currentGoals.focusPurpose) }
    var appTargets by remember { mutableStateOf(currentGoals.appMinuteGoals) }
    var showPickApp by remember { mutableStateOf(false) }

    val draftGoals = KullaniciHedefleri(
        isConfigured = true,
        dailyScreenGoalMinutes = dailyGoalMin,
        maxDailyUnlocksGoal = maxUnlocks,
        zeroIncognitoGoal = zeroIncognito,
        focusPurpose = purpose.trim(),
        appMinuteGoals = appTargets
    )
    val liveMultiplier = VerimlilikMotoru.computeGoalMultiplier(draftGoals, pastAvgTotalMinutes)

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Günlük Hedeflerim", style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(OrmanKapsayici)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Çarpan: ${liveMultiplier}x",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OrmanVurgu
                    )
                }
            }

            if (pastAvgTotalMinutes >= 10.0) {
                Text(
                    text = "Son 7 gün ortalaman: ${pastAvgTotalMinutes.roundToInt()} dk/gün — hedefin ne kadar iddialıysa verimlilik çarpanın o kadar artar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MetinIkincil
                )
            }

            Text("Günlük Toplam Ekran Süresi Hedefin", style = MaterialTheme.typography.labelLarge, color = MetinIkincil)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(45, 60, 90, 120, 150, 180, 240)) { min ->
                    HapEtiket("$min dk", selected = dailyGoalMin == min, onClick = { dailyGoalMin = min })
                }
            }

            Text("Günlük En Fazla Ekran Açma Hedefin", style = MaterialTheme.typography.labelLarge, color = MetinIkincil)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20, 35, 50, 75).forEach { count ->
                    HapEtiket("$count kez", selected = maxUnlocks == count, onClick = { maxUnlocks = count })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sıfır Gizli Sekme Hedefi", style = MaterialTheme.typography.bodyLarge, color = MetinAna)
                    Text("Hedef çarpanına +0.1x ekler", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                }
                YesilAnahtar(checked = zeroIncognito, onCheckedChange = { zeroIncognito = it })
            }

            // Per-app target goals (+0.12x each!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Uygulama Hedefleri (${appTargets.size})", style = MaterialTheme.typography.labelLarge, color = MetinIkincil)
                TextButton(onClick = { showPickApp = !showPickApp }) {
                    Text(if (showPickApp) "Listeyi Kapat" else "+ Uygulama Ekle", color = OrmanVurgu)
                }
            }

            if (appTargets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    appTargets.forEach { (pkg, limit) ->
                        val name = installedApps.find { it.packageName == pkg }?.appName ?: pkg
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(YuzeyKartiYukseltilmis)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$name • max $limit dk", style = MaterialTheme.typography.bodyMedium, color = MetinAna)
                            TextButton(onClick = { appTargets = appTargets - pkg }) {
                                Text("Kaldır", color = MetinSoluk, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showPickApp) {
                LazyColumn(modifier = Modifier.heightIn(max = 170.dp)) {
                    items(installedApps.take(30), key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    appTargets = appTargets + (app.packageName to 20)
                                    showPickApp = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(app.appName, style = MaterialTheme.typography.bodyMedium, color = MetinAna)
                            Text("20 dk ekle", style = MaterialTheme.typography.labelSmall, color = OrmanVurgu)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = { Text("Ana hedefin (isteğe bağlı)") },
                placeholder = { Text("Örn: Ders çalışmak, odaklanmak", color = MetinSoluk) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            AnaVurguButonu(
                text = "Hedefleri Kaydet (${liveMultiplier}x Çarpan)",
                onClick = { onSave(draftGoals) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
private fun RarityTag(rarity: Nadirlik) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(rarity.bgColor)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = rarity.label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = rarity.color
        )
    }
}

@Composable
private fun QuestRow(
    item: DegerlendirilmisGorev,
    isEveningRevealTime: Boolean,
    onAnswerCustom: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val isOk = item.status == GorevDurumu.COMPLETED
    val isInProgress = item.status == GorevDurumu.IN_PROGRESS
    val isManual = item.quest.type == GorevTuru.CUSTOM_TASK
    val awaitingEveningAnswer = isManual && isInProgress && isEveningRevealTime

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = when {
                    isOk -> Icons.Outlined.CheckCircle
                    isInProgress -> Icons.Outlined.Schedule
                    else -> Icons.Outlined.Cancel
                },
                contentDescription = null,
                tint = when {
                    isOk -> OrmanVurgu
                    isInProgress -> UyariKehribar
                    else -> TehlikeYumusak
                },
                modifier = Modifier.size(24.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(item.quest.title, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                val statusSub = when (item.quest.type) {
                    GorevTuru.NO_OPEN -> when (item.status) {
                        GorevDurumu.COMPLETED -> "Otomatik onaylandı • Bugün hiç girmedin"
                        GorevDurumu.IN_PROGRESS -> "Otomatik takip • 21:00'de kesinleşir"
                        GorevDurumu.FAILED -> "Otomatik tespit • Bugün ${item.currentMinutes} dk girdin"
                    }
                    GorevTuru.UNDER_LIMIT -> when (item.status) {
                        GorevDurumu.COMPLETED -> "Otomatik onaylandı (${item.currentMinutes} / ${item.quest.targetMinutes} dk)"
                        GorevDurumu.IN_PROGRESS -> "Otomatik takip (${item.currentMinutes} / ${item.quest.targetMinutes} dk) • 21:00"
                        GorevDurumu.FAILED -> "Limit aşıldı (${item.currentMinutes} / ${item.quest.targetMinutes} dk)"
                    }
                    GorevTuru.TOTAL_SCREEN_UNDER -> when (item.status) {
                        GorevDurumu.COMPLETED -> "Otomatik onaylandı (${item.currentMinutes} / ${item.quest.targetMinutes} dk)"
                        GorevDurumu.IN_PROGRESS -> "Otomatik takip (${item.currentMinutes} / ${item.quest.targetMinutes} dk) • 21:00"
                        GorevDurumu.FAILED -> "Limit aşıldı (${item.currentMinutes} / ${item.quest.targetMinutes} dk)"
                    }
                    GorevTuru.CUSTOM_TASK -> when (item.status) {
                        GorevDurumu.COMPLETED -> "Yaptım olarak onaylandı"
                        GorevDurumu.FAILED -> "Yapılamadı olarak işaretlendi"
                        GorevDurumu.IN_PROGRESS -> if (isEveningRevealTime) {
                            "Akşam yoklaması açık — bugün yaptın mı?"
                        } else {
                            "Akşam 21:00'de yapıp yapmadığın sorulacak"
                        }
                    }
                }
                Text(
                    text = if (item.status == GorevDurumu.FAILED) {
                        "$statusSub • -${item.penaltyXp} XP ceza"
                    } else {
                        statusSub
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = if (item.status == GorevDurumu.FAILED) TehlikeYumusak else MetinIkincil
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RarityTag(rarity = item.rarity)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(YuzeyKartiYukseltilmis)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isManual) "21:00 Onaylı" else "Otomatik",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MetinIkincil
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (item.status == GorevDurumu.FAILED) TehlikeKapsayici else OrmanKapsayici)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = when (item.status) {
                                GorevDurumu.COMPLETED -> "+${item.potentialXp} XP"
                                GorevDurumu.IN_PROGRESS -> "${item.potentialXp} XP"
                                GorevDurumu.FAILED -> "-${item.penaltyXp} XP"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = when (item.status) {
                                GorevDurumu.COMPLETED -> OrmanVurgu
                                GorevDurumu.IN_PROGRESS -> MetinSoluk
                                GorevDurumu.FAILED -> TehlikeYumusak
                            }
                        )
                    }
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(18.dp))
            }
        }

        if (awaitingEveningAnswer) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IkincilButon(
                    text = "Yaptım",
                    accent = true,
                    height = 36.dp,
                    onClick = { onAnswerCustom(true) },
                    modifier = Modifier.weight(1f)
                )
                IkincilButon(
                    text = "Yapamadım",
                    accent = false,
                    height = 36.dp,
                    onClick = { onAnswerCustom(false) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun RozetDetayGorunumu(
    badges: List<RozetOgesi>,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(RozetKategorisi.ALL) }
    var selectedRarity by remember { mutableStateOf<Nadirlik?>(null) }

    val filteredBadges = remember(badges, selectedCategory, selectedRarity) {
        badges.filter { b ->
            val catOk = selectedCategory == RozetKategorisi.ALL || b.category == selectedCategory
            val rarOk = selectedRarity == null || b.rarity == selectedRarity
            catOk && rarOk
        }.sortedByDescending { it.unlocked }
    }

    val unlockedCount = remember(badges) { badges.count { it.unlocked } }
    val badgePairs = remember(filteredBadges) { filteredBadges.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(YuzeyKarti)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri", tint = MetinAna)
                }
                Column {
                    Text("Rozetlerim", style = MaterialTheme.typography.headlineMedium, color = MetinAna)
                    Text("$unlockedCount / ${badges.size} başarım açıldı", style = MaterialTheme.typography.bodyMedium, color = OrmanVurgu)
                }
            }
        }

        // Overall 100-Badge Progress Bar
        item {
            CamKart(cornerRadius = 18.dp, contentPadding = 14.dp, modifier = Modifier.fillMaxWidth()) {
                val pct = (unlockedCount.toFloat() / badges.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Koleksiyon İlerlemesi", style = MaterialTheme.typography.labelLarge, color = MetinIkincil)
                    Text("%${(pct * 100).roundToInt()}", style = MaterialTheme.typography.labelLarge, color = OrmanVurgu)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(YuzeyKartiYukseltilmis)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(pct.coerceIn(0.02f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Brush.horizontalGradient(listOf(OrmanKoyu, OrmanVurgu)))
                    )
                }
            }
        }

        // Category Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RozetKategorisi.entries) { cat ->
                    HapEtiket(
                        text = cat.label,
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat }
                    )
                }
            }
        }

        // Nadirlik Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    HapEtiket(
                        text = "Tüm Enderlikler",
                        selected = selectedRarity == null,
                        onClick = { selectedRarity = null }
                    )
                }
                items(Nadirlik.entries) { rar ->
                    HapEtiket(
                        text = rar.label,
                        selected = selectedRarity == rar,
                        onClick = { selectedRarity = if (selectedRarity == rar) null else rar }
                    )
                }
            }
        }

        items(badgePairs, key = { pair -> pair.joinToString("_") { it.id } }) { rowBadges ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowBadges.forEach { badge ->
                    BadgeCard(badge = badge, modifier = Modifier.weight(1f))
                }
                if (rowBadges.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(badge: RozetOgesi, modifier: Modifier = Modifier) {
    val progressRatio = (badge.current.toFloat() / badge.target.toFloat()).coerceIn(0f, 1f)
    CamKart(
        highlighted = badge.unlocked,
        cornerRadius = 18.dp,
        contentPadding = 14.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IkonRozeti(
                icon = if (badge.unlocked) Icons.Outlined.EmojiEvents else Icons.Outlined.Lock,
                tint = if (badge.unlocked) badge.rarity.color else MetinSoluk,
                background = if (badge.unlocked) badge.rarity.bgColor else YuzeyKartiYukseltilmis,
                size = 32.dp
            )
            RarityTag(rarity = badge.rarity)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = badge.title,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (badge.unlocked) MetinAna else MetinIkincil
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = badge.description,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = MetinSoluk
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(YuzeyKartiYukseltilmis)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressRatio)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (badge.unlocked) badge.rarity.color else MetinSoluk)
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "${badge.current}/${badge.target}",
                fontSize = 10.sp,
                color = if (badge.unlocked) badge.rarity.color else MetinSoluk
            )
        }
    }
}

@Composable
private fun AddQuestDialog(
    todayIso: String,
    installedApps: List<YukluUygulamaBilgisi>,
    pastAvgMap: Map<String, Double>,
    onDismiss: () -> Unit,
    onSave: (GunlukGorev) -> Unit
) {
    var questType by remember { mutableStateOf(GorevTuru.NO_OPEN) }
    var selectedApp by remember { mutableStateOf<YukluUygulamaBilgisi?>(null) }
    var targetMinutes by remember { mutableIntStateOf(30) }
    var customTitle by remember { mutableStateOf("") }
    var appQuery by remember { mutableStateOf("") }

    val filteredApps = remember(appQuery, installedApps) {
        if (appQuery.isBlank()) installedApps
        else installedApps.filter { it.appName.contains(appQuery, ignoreCase = true) }
    }

    val pastAvgMin = selectedApp?.let { pastAvgMap[it.packageName] ?: 0.0 } ?: 0.0
    val multiplier = when (questType) {
        GorevTuru.NO_OPEN, GorevTuru.UNDER_LIMIT -> VerimlilikMotoru.computeDifficultyMultiplier(pastAvgMin)
        GorevTuru.TOTAL_SCREEN_UNDER -> when {
            targetMinutes <= 45 -> 3.5
            targetMinutes <= 60 -> 2.8
            targetMinutes <= 90 -> 2.1
            else -> 1.5
        }
        GorevTuru.CUSTOM_TASK -> 1.0
    }
    val rarity = Nadirlik.fromMultiplier(multiplier)
    val baseXp = VerimlilikMotoru.computeBaseXp(questType, targetMinutes, pastAvgMin.roundToInt())
    val previewXp = (baseXp * multiplier).roundToInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Bugüne Görev Ekle", color = MetinAna) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(
                        listOf(
                            GorevTuru.NO_OPEN to "Hiç Girme",
                            GorevTuru.UNDER_LIMIT to "Dakika Limiti",
                            GorevTuru.TOTAL_SCREEN_UNDER to "Toplam Ekran",
                            GorevTuru.CUSTOM_TASK to "Kişisel"
                        )
                    ) { (type, lbl) ->
                        HapEtiket(lbl, selected = questType == type, onClick = { questType = type })
                    }
                }

                if (questType == GorevTuru.NO_OPEN || questType == GorevTuru.UNDER_LIMIT) {
                    if (selectedApp == null) {
                        OutlinedTextField(
                            value = appQuery,
                            onValueChange = { appQuery = it },
                            placeholder = { Text("Uygulama seç...", color = MetinSoluk) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyColumn(modifier = Modifier.heightIn(max = 180.dp)) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                val avg = (pastAvgMap[app.packageName] ?: 0.0).roundToInt()
                                val mult = VerimlilikMotoru.computeDifficultyMultiplier(avg.toDouble())
                                val appRarity = Nadirlik.fromMultiplier(mult)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedApp = app }
                                        .padding(vertical = 9.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(app.appName, style = MaterialTheme.typography.bodyMedium, color = MetinAna)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        RarityTag(rarity = appRarity)
                                        Text("${mult}x", style = MaterialTheme.typography.labelSmall, color = OrmanVurgu)
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Seçilen: ${selectedApp!!.appName} (Geçmiş ort: ${pastAvgMin.roundToInt()} dk/gün)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrmanVurgu
                        )
                        if (questType == GorevTuru.UNDER_LIMIT) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf(10, 15, 20, 30, 45, 60)) { min ->
                                    HapEtiket("$min dk", selected = targetMinutes == min, onClick = { targetMinutes = min })
                                }
                            }
                        }
                    }
                } else if (questType == GorevTuru.TOTAL_SCREEN_UNDER) {
                    Text("Bugün toplam ekran süren en fazla kaç dk olsun?", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(30, 45, 60, 90, 120, 180)) { min ->
                            HapEtiket("$min dk", selected = targetMinutes == min, onClick = { targetMinutes = min })
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        placeholder = { Text("Örn: 2 saat kesintisiz ders çalış", color = MetinSoluk) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Live Nadirlik + Multiplier + XP Preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(rarity.bgColor)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RarityTag(rarity = rarity)
                    Text(
                        text = "${multiplier}x  •  +$previewXp XP",
                        style = MaterialTheme.typography.labelLarge,
                        color = rarity.color
                    )
                }
            }
        },
        confirmButton = {
            val canSave = when (questType) {
                GorevTuru.NO_OPEN, GorevTuru.UNDER_LIMIT -> selectedApp != null
                GorevTuru.TOTAL_SCREEN_UNDER -> true
                GorevTuru.CUSTOM_TASK -> customTitle.trim().isNotEmpty()
            }
            AnaVurguButonu(
                text = "Görevi Başlat",
                enabled = canSave,
                height = 42.dp,
                onClick = {
                    val title = when (questType) {
                        GorevTuru.NO_OPEN -> "Bugün ${selectedApp!!.appName} açma"
                        GorevTuru.UNDER_LIMIT -> "${selectedApp!!.appName} max $targetMinutes dk"
                        GorevTuru.TOTAL_SCREEN_UNDER -> "Toplam ekran süresi max $targetMinutes dk"
                        GorevTuru.CUSTOM_TASK -> customTitle.trim()
                    }
                    onSave(
                        GunlukGorev(
                            dateIso = todayIso,
                            type = questType,
                            title = title,
                            packageName = selectedApp?.packageName,
                            appName = selectedApp?.appName,
                            targetMinutes = targetMinutes,
                            baseXp = baseXp,
                            difficultyMultiplier = multiplier,
                            pastAvgMinutes = pastAvgMin.roundToInt()
                        )
                    )
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = MetinIkincil) }
        }
    )
}

@Composable
private fun VerimlilikTakvimiKarti(
    month: YearMonth,
    today: LocalDate,
    state: UygulamaDurumu,
    pastAvgTotal: Double,
    pastAvgMap: Map<String, Double>,
    appLabelsByPkg: Map<String, String>,
    isTodayRevealed: Boolean,
    onChangeMonth: (YearMonth) -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val context = LocalContext.current
    val repo = remember(context) { VeriDeposu.getInstance(context) }
    var dayScores by remember(month) { mutableStateOf<Map<LocalDate, Int>>(emptyMap()) }
    var loading by remember(month) { mutableStateOf(true) }

    LaunchedEffect(month, state, pastAvgTotal) {
        loading = true
        val computed = withContext(Dispatchers.IO) {
            val map = mutableMapOf<LocalDate, Int>()
            val zone = ZoneId.systemDefault()
            val lastDay = minOf(month.atEndOfMonth(), today)
            var d = month.atDay(1)
            while (!d.isAfter(lastDay)) {
                val savedScore = state.dailyScoreSnapshots.firstOrNull { it.dateIso == d.toString() }
                if (savedScore != null) {
                    map[d] = savedScore.result.points
                    d = d.plusDays(1)
                    continue
                }
                val report = KullanimIstatistikYardimcisi.getUsageReportForRange(context, d, d)
                val dayUsageMin = report.apps.associate { it.packageName to (it.totalMillis / 60_000L).toInt() }
                val totalMin = (report.totalMillis / 60_000L).toInt()
                val dayEvents = state.events.filter {
                    Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() == d
                }
                val resisted = dayEvents.count { it.actionTaken == EngelAksiyonu.EXITED }
                val emergencies = dayEvents.count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED }
                val incog = dayEvents.count { it.targetType == KuralHedefTuru.INCOGNITO }
                if (totalMin > 0 || dayEvents.isNotEmpty()) {
                    val res = VerimlilikMotoru.evaluateDayScore(
                        state = state,
                        dayUsageMinutesByPkg = dayUsageMin,
                        dayTotalMinutes = totalMin,
                        past7DayAvgTotalMinutes = pastAvgTotal,
                        past7DayAvgByPkg = pastAvgMap,
                        appLabelsByPkg = appLabelsByPkg,
                        dayResistedCount = resisted,
                        dayEmergencyCount = emergencies,
                        dayIncognitoBlocked = incog,
                        completedQuestsRatio = VerimlilikMotoru.persistedQuestCompletionRatio(
                            state.quests.filter { it.dateIso == d.toString() }
                        ),
                        dayUnlocks = report.unlockCount,
                        dayHourlyPoints = report.hourlyPoints,
                        dayLaunchesByPkg = report.apps.associate { it.packageName to it.launchCount },
                        dayHourlyDataAvailable = report.hourlyDataAvailable
                    )
                    map[d] = if (d == today && !isTodayRevealed) {
                        res.points
                    } else {
                        repo.saveDailyScoreSnapshotIfAbsent(d.toString(), res).points
                    }
                }
                d = d.plusDays(1)
            }
            map
        }
        dayScores = computed
        loading = false
    }

    val monthNameTr = when (month.monthValue) {
        1 -> "Ocak"
        2 -> "Şubat"
        3 -> "Mart"
        4 -> "Nisan"
        5 -> "Mayıs"
        6 -> "Haziran"
        7 -> "Temmuz"
        8 -> "Ağustos"
        9 -> "Eylül"
        10 -> "Ekim"
        11 -> "Kasım"
        else -> "Aralık"
    }
    val canGoNext = month.isBefore(YearMonth.from(today))

    CamKart(cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onChangeMonth(month.minusMonths(1)) },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(YuzeyKartiYukseltilmis)
            ) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Önceki ay", tint = MetinAna, modifier = Modifier.size(18.dp))
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("$monthNameTr ${month.year}", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                Text(
                    text = if (loading) "Günler yükleniyor..." else "Detay için güne dokun",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetinSoluk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                enabled = canGoNext,
                onClick = { onChangeMonth(month.plusMonths(1)) },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(YuzeyKartiYukseltilmis)
            ) {
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = "Sonraki ay",
                    tint = if (canGoNext) MetinAna else MetinSoluk.copy(alpha = 0.25f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Day-of-week header
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz").forEach { dow ->
                Text(
                    text = dow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MetinSoluk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val firstDayOfWeek = month.atDay(1).dayOfWeek.value // 1=Mon..7=Sun
        val daysInMonth = month.lengthOfMonth()
        val leadingEmpty = firstDayOfWeek - 1
        val totalCells = ((leadingEmpty + daysInMonth + 6) / 7) * 7

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in 0 until (totalCells / 7)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (col in 0 until 7) {
                        val cellIdx = row * 7 + col
                        val dayNum = cellIdx - leadingEmpty + 1
                        if (dayNum !in 1..daysInMonth) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(0.92f))
                        } else {
                            val date = month.atDay(dayNum)
                            val isFuture = date.isAfter(today)
                            val isToday = date == today
                            val score = dayScores[date]
                            val displayScore = if (!isToday || isTodayRevealed) score else null
                            val tierColor = displayScore?.let(::gunPuanRengi) ?: MetinSoluk
                            val cellBg = when {
                                isFuture -> YuzeyKarti
                                displayScore != null -> tierColor.copy(alpha = 0.46f)
                                else -> YuzeyKartiYukseltilmis
                            }
                            val scoreColor = if (displayScore != null) tierColor else MetinSoluk

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.92f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cellBg)
                                    .then(when {
                                        isToday -> Modifier.border(1.2.dp, OrmanVurgu, RoundedCornerShape(10.dp))
                                        displayScore != null -> Modifier.border(
                                            0.75.dp,
                                            tierColor.copy(alpha = 0.9f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        else -> Modifier.border(0.5.dp, InceCerceve, RoundedCornerShape(10.dp))
                                    })
                                    .clickable(enabled = !isFuture) { onSelectDate(date) }
                                    .padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "$dayNum",
                                    fontSize = 12.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isFuture) MetinSoluk.copy(alpha = 0.35f) else MetinAna
                                )
                                Text(
                                    text = when {
                                        isFuture -> ""
                                        isToday && !isTodayRevealed -> "21:00"
                                        displayScore != null -> "$displayScore"
                                        else -> "—"
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isToday && !isTodayRevealed) OrmanVurgu else scoreColor
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TakvimLejant(color = TakvimMavi, label = "750+ Süper")
            TakvimLejant(color = TakvimYesil, label = "500+ İyi")
            TakvimLejant(color = TakvimSari, label = "250+ Orta")
            TakvimLejant(color = TakvimKirmizi, label = "<250 Zorlu")
        }
    }
}

private val TakvimMavi = androidx.compose.ui.graphics.Color(0xFF2F81F7)
private val TakvimYesil = androidx.compose.ui.graphics.Color(0xFF3FB950)
private val TakvimSari = androidx.compose.ui.graphics.Color(0xFFD29922)
private val TakvimKirmizi = androidx.compose.ui.graphics.Color(0xFFF85149)

private fun gunPuanRengi(score: Int): androidx.compose.ui.graphics.Color = when {
    score >= 750 -> TakvimMavi
    score >= 500 -> TakvimYesil
    score >= 250 -> TakvimSari
    else -> TakvimKirmizi
}

@Composable
private fun TakvimLejant(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, fontSize = 11.sp, color = MetinSoluk)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GunDetaySheet(
    date: LocalDate,
    today: LocalDate,
    state: UygulamaDurumu,
    pastAvgTotal: Double,
    pastAvgMap: Map<String, Double>,
    appLabelsByPkg: Map<String, String>,
    isTodayRevealed: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val repo = remember(context) { VeriDeposu.getInstance(context) }
    val isToday = date == today
    val canShowScore = !isToday || isTodayRevealed

    var report by remember(date) { mutableStateOf<AralikKullanimRaporu?>(null) }
    var dayScore by remember(date) { mutableStateOf<GunVerimlilikSonucu?>(null) }
    var selectedHour by remember(date) { mutableStateOf<Int?>(null) }

    LaunchedEffect(date) {
        withContext(Dispatchers.IO) {
            val rep = KullanimIstatistikYardimcisi.getUsageReportForRange(context, date, date)
            val zone = ZoneId.systemDefault()
            val dayEvents = state.events.filter {
                Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() == date
            }
            val dayUsageMin = rep.apps.associate { it.packageName to (it.totalMillis / 60_000L).toInt() }
            val totalMin = (rep.totalMillis / 60_000L).toInt()
            val res = VerimlilikMotoru.evaluateDayScore(
                state = state,
                dayUsageMinutesByPkg = dayUsageMin,
                dayTotalMinutes = totalMin,
                past7DayAvgTotalMinutes = pastAvgTotal,
                past7DayAvgByPkg = pastAvgMap,
                appLabelsByPkg = appLabelsByPkg,
                dayResistedCount = dayEvents.count { it.actionTaken == EngelAksiyonu.EXITED },
                dayEmergencyCount = dayEvents.count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED },
                dayIncognitoBlocked = dayEvents.count { it.targetType == KuralHedefTuru.INCOGNITO },
                completedQuestsRatio = VerimlilikMotoru.persistedQuestCompletionRatio(
                    state.quests.filter { it.dateIso == date.toString() }
                ),
                dayUnlocks = rep.unlockCount,
                dayHourlyPoints = rep.hourlyPoints,
                dayLaunchesByPkg = rep.apps.associate { it.packageName to it.launchCount },
                dayHourlyDataAvailable = rep.hourlyDataAvailable,
                dayShortFeedAttempts = dayEvents.count { VerimlilikMotoru.isShortFeedTarget(it.targetType) }
            )
            report = rep
            dayScore = state.dailyScoreSnapshots.firstOrNull { it.dateIso == date.toString() }
                ?.result ?: if (!isToday || isTodayRevealed) {
                    repo.saveDailyScoreSnapshotIfAbsent(date.toString(), res)
                } else {
                    res
                }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val dateHeader = KullanimIstatistikYardimcisi.formatTurkishDateHeader(date, today)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(dateHeader, style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                    val rep = report
                    if (rep != null) {
                        Text(
                            text = "Toplam ${KullanimIstatistikYardimcisi.formatDuration(rep.totalMillis)} • ${rep.unlockCount} ekran açma",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinIkincil
                        )
                    }
                }
                val sc = dayScore
                if (sc != null) {
                    PuanHalkasi(
                        points = sc.points,
                        revealed = canShowScore,
                        size = 76.dp,
                        strokeWidth = 6.dp
                    )
                }
            }

            val rep = report
            val sc = dayScore
            if (rep == null || sc == null) {
                Text("Günlük veriler yükleniyor...", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
            } else {
                if (canShowScore) {
                    CamKart(cornerRadius = 16.dp, contentPadding = 14.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${sc.label} (${sc.points} / 1000 Puan)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MetinAna
                            )
                            MathScoreRow("Ekran Özgürlüğü & Toplam Süre", sc.breakdown.screenFreedomScore, VerimlilikMotoru.MAX_SCREEN_FREEDOM)
                            MathScoreRow("Gece Koruması (00:00 - 06:00)", sc.breakdown.circadianScore, VerimlilikMotoru.MAX_CIRCADIAN)
                            MathScoreRow("Telefonsuz Odak Saatleri", sc.breakdown.peakDayHourScore, VerimlilikMotoru.MAX_PEAK_DAY_HOUR)
                            MathScoreRow("Refleks & Mikro-Kontrol", sc.breakdown.impulseControlScore, VerimlilikMotoru.MAX_IMPULSE_CONTROL)
                            MathScoreRow("Alışkanlık, Kural & Görev", sc.breakdown.disciplineScore, VerimlilikMotoru.MAX_DISCIPLINE)
                            if (sc.breakdown.modifiers.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                YumusakAyirici()
                                sc.breakdown.modifiers.forEach { mod ->
                                    val pos = mod.pointsDelta > 0
                                    val neutral = mod.pointsDelta == 0
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mod.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = when {
                                                    pos -> OrmanVurgu
                                                    neutral -> MetinIkincil
                                                    else -> TehlikeYumusak
                                                }
                                            )
                                            Text(
                                                text = mod.detail,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                color = MetinIkincil
                                            )
                                        }
                                        Text(
                                            text = when {
                                                neutral -> "Rapor"
                                                pos -> "+${mod.pointsDelta}"
                                                else -> "${mod.pointsDelta}"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                pos -> OrmanVurgu
                                                neutral -> MetinIkincil
                                                else -> TehlikeYumusak
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Ayni Ana Ekrandaki interaktif 24 saatlik grafik!
                CamKart(cornerRadius = 18.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    SaatlikKullanimGrafigi(
                        points = rep.hourlyPoints,
                        selectedHour = selectedHour,
                        onSelectHour = { h -> selectedHour = if (selectedHour == h) null else h }
                    )
                }

                val activeHour = selectedHour
                if (activeHour != null) {
                    val hourApps = rep.appsByHour[activeHour].orEmpty()
                    val nextHour = (activeHour + 1) % 24
                    BolumBasligi("%02d:00 - %02d:00 ARASI KULLANIM".format(activeHour, nextHour))
                    if (hourApps.isEmpty()) {
                        Text("Bu saat aralığında kullanım yok.", style = MaterialTheme.typography.bodyMedium, color = MetinSoluk)
                    } else {
                        val hTotal = hourApps.sumOf { it.totalMillis }.coerceAtLeast(1L)
                        CamKart(cornerRadius = 16.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                            hourApps.forEachIndexed { idx, app ->
                                key(app.packageName) {
                                    TakvimUygulamaSatiri(app = app, totalMs = hTotal)
                                }
                                if (idx < hourApps.lastIndex) {
                                    YumusakAyirici(modifier = Modifier.padding(horizontal = 14.dp))
                                }
                            }
                        }
                    }
                }

                BolumBasligi("GÜNÜN UYGULAMALARI (${rep.apps.size})")
                if (rep.apps.isEmpty()) {
                    Text("Bu gün için kayıtlı uygulama kullanımı yok.", style = MaterialTheme.typography.bodyMedium, color = MetinSoluk)
                } else {
                    val totalSafe = rep.totalMillis.coerceAtLeast(1L)
                    CamKart(cornerRadius = 16.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                        rep.apps.forEachIndexed { idx, app ->
                            key(app.packageName) {
                                TakvimUygulamaSatiri(app = app, totalMs = totalSafe)
                            }
                            if (idx < rep.apps.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 14.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TakvimUygulamaSatiri(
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
                KullanimIstatistikYardimcisi.loadAppIconImageBitmap(context, app.packageName, 76)
            }
        }
    }
    val pct = ((app.totalMillis.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f))
    val pctInt = (pct * 100f).roundToInt()
    val barColor = kullanimCubuguRengi(pct)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap!!,
                contentDescription = app.appName,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(ZumrutKapsayici)
            ) {
                Text(
                    text = app.appName.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = Zumrut
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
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

/**
 * Son 12 haftalik (84 gun) odak isi haritasi (GitHub katki grafigi tarzi).
 */
@Composable
private fun OdakIsiHaritasiKarti(
    today: LocalDate,
    state: UygulamaDurumu,
    pastAvgTotal: Double,
    pastAvgMap: Map<String, Double>,
    appLabelsByPkg: Map<String, String>,
    isTodayRevealed: Boolean,
    onSelectDate: (LocalDate) -> Unit
) {
    val context = LocalContext.current
    val repo = remember(context) { VeriDeposu.getInstance(context) }
    val haptic = LocalHapticFeedback.current
    var heatmapScores by remember { mutableStateOf<Map<LocalDate, Int>>(emptyMap()) }

    LaunchedEffect(today, state, pastAvgTotal) {
        val scores = withContext(Dispatchers.IO) {
            val map = mutableMapOf<LocalDate, Int>()
            val zone = ZoneId.systemDefault()
            // Son 84 gunu tara
            var d = today.minusDays(83)
            while (!d.isAfter(today)) {
                val savedScore = state.dailyScoreSnapshots.firstOrNull { it.dateIso == d.toString() }
                if (savedScore != null) {
                    map[d] = savedScore.result.points
                    d = d.plusDays(1)
                    continue
                }
                val rep = KullanimIstatistikYardimcisi.getUsageReportForRange(context, d, d)
                val totalMin = (rep.totalMillis / 60_000L).toInt()
                val dayEvents = state.events.filter {
                    Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() == d
                }
                if (totalMin > 0 || dayEvents.isNotEmpty()) {
                    val dayUsageMin = rep.apps.associate { it.packageName to (it.totalMillis / 60_000L).toInt() }
                    val res = VerimlilikMotoru.evaluateDayScore(
                        state = state,
                        dayUsageMinutesByPkg = dayUsageMin,
                        dayTotalMinutes = totalMin,
                        past7DayAvgTotalMinutes = pastAvgTotal,
                        past7DayAvgByPkg = pastAvgMap,
                        appLabelsByPkg = appLabelsByPkg,
                        dayResistedCount = dayEvents.count { it.actionTaken == EngelAksiyonu.EXITED },
                        dayEmergencyCount = dayEvents.count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED },
                        dayIncognitoBlocked = dayEvents.count { it.targetType == KuralHedefTuru.INCOGNITO },
                        completedQuestsRatio = VerimlilikMotoru.persistedQuestCompletionRatio(
                            state.quests.filter { it.dateIso == d.toString() }
                        ),
                        dayUnlocks = rep.unlockCount,
                        dayHourlyPoints = rep.hourlyPoints,
                        dayLaunchesByPkg = rep.apps.associate { it.packageName to it.launchCount },
                        dayHourlyDataAvailable = rep.hourlyDataAvailable
                    )
                    map[d] = if (d == today && !isTodayRevealed) {
                        res.points
                    } else {
                        repo.saveDailyScoreSnapshotIfAbsent(d.toString(), res).points
                    }
                }
                d = d.plusDays(1)
            }
            map
        }
        heatmapScores = scores
    }

    // 12 hafta x 7 gun grid (en soldan en saga kronolojik)
    val startMonday = today.minusWeeks(11).minusDays((today.dayOfWeek.value - 1).toLong())

    CamKart(cornerRadius = 20.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
        Column {
            Text("Son 12 Hafta Odak Haritası", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
            Text("Kareye dokunarak o günü incele", style = MaterialTheme.typography.labelSmall, color = MetinSoluk)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (week in 0 until 12) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (dayIdx in 0 until 7) {
                        val date = startMonday.plusDays((week * 7 + dayIdx).toLong())
                        val isFuture = date.isAfter(today)
                        val isToday = date == today
                        val score = heatmapScores[date]
                        val displayScore = if (!isToday || isTodayRevealed) score else null
                        val color = when {
                            isFuture -> YuzeyKarti
                            displayScore == null -> YuzeyKartiYukseltilmis
                            else -> gunPuanRengi(displayScore).copy(alpha = 0.85f)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(3.dp))
                                .background(color)
                                .then(
                                    if (isToday) Modifier.border(0.8.dp, OrmanVurgu, RoundedCornerShape(3.dp))
                                    else Modifier
                                )
                                .clickable(enabled = !isFuture) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectDate(date)
                                }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TakvimLejant(color = TakvimMavi, label = "750+ Süper")
            TakvimLejant(color = TakvimYesil, label = "500+ İyi")
            TakvimLejant(color = TakvimSari, label = "250+ Orta")
            TakvimLejant(color = TakvimKirmizi, label = "<250 Zorlu")
        }
    }
}

private fun seviyeRengi(level: Int): androidx.compose.ui.graphics.Color = when {
    level >= 50 -> androidx.compose.ui.graphics.Color(0xFFF43F5E) // Mitik Yakut
    level >= 35 -> androidx.compose.ui.graphics.Color(0xFFEAB308) // Efsanevi Altin
    level >= 20 -> androidx.compose.ui.graphics.Color(0xFFA78BFA) // Destansi Mor
    level >= 10 -> androidx.compose.ui.graphics.Color(0xFF38BDF8) // Okyanus Mavi
    level >= 5 -> androidx.compose.ui.graphics.Color(0xFF22C55E)  // Zumrut Yesil
    else -> androidx.compose.ui.graphics.Color(0xFF9CA3AF)        // Gumus
}
