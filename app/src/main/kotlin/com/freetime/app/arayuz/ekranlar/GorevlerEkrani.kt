package com.freetime.app.arayuz.ekranlar

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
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
    var pastAvgMap by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
    var pastAvgTotal by remember { mutableStateOf(0.0) }
    var todayUnlocks by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshTick) {
        withContext(Dispatchers.IO) {
            val todayReport = KullanimIstatistikYardimcisi.getUsageReportForRange(context, today, today)
            val usageMap = todayReport.apps.associate { it.packageName to (it.totalMillis / 60_000L).toInt() }
            val avgByPkg = KullanimIstatistikYardimcisi.getPast7DayAvgMinutesByPackage(context)
            val avgTot = KullanimIstatistikYardimcisi.getPast7DayAvgTotalMinutes(context)
            todayUsageMap = usageMap
            todayUnlocks = todayReport.unlockCount
            pastAvgMap = avgByPkg
            pastAvgTotal = avgTot
        }
    }

    val todayTotalMin = remember(todayUsageMap) { todayUsageMap.values.sum() }

    val summary = remember(state, todayUsageMap, todayResisted, todayEmergencies, todayUnlocks, allPermissionsGranted) {
        VerimlilikMotoru.evaluate(
            state = state,
            todayIso = todayIso,
            todayUsageMinutesByPkg = todayUsageMap,
            todayTotalMinutes = todayTotalMin,
            past7DayAvgTotalMinutes = pastAvgTotal,
            todayResistedCount = todayResisted,
            todayEmergencyCount = todayEmergencies,
            todayUnlocks = todayUnlocks,
            allPermissionsGranted = allPermissionsGranted
        )
    }

    var showAddQuestDialog by remember { mutableStateOf(false) }
    var showBadgesPage by remember { mutableStateOf(initialOpenBadges) }
    var showGoalSheet by remember { mutableStateOf(initialOpenGoals) }
    var showMathBreakdown by remember { mutableStateOf(false) }
    var activeSectionTab by remember { mutableIntStateOf(0) } // 0 = Görevlerim, 1 = Günün 5'lisi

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

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IkincilButon(
                        text = if (state.userGoals.isConfigured) "Hedefim" else "Hedef Gir",
                        accent = !state.userGoals.isConfigured,
                        height = 36.dp,
                        onClick = { showGoalSheet = true }
                    )
                    IconButton(
                        onClick = { showAddQuestDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(OrmanKapsayici)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Görev Ekle", tint = OrmanVurgu, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Clean Editorial Efficiency Summary (Single Calm Card — No Double Green Wall!)
        item {
            CamKart(highlighted = false, cornerRadius = 20.dp, contentPadding = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        BolumBasligi("GÜNÜN VERİMİ")
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "%${summary.efficiencyScore}",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-1.2).sp,
                                color = MetinAna
                            )
                            Text(
                                text = "${summary.breakdown.goalMultiplier}x",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OrmanVurgu,
                                modifier = Modifier.padding(bottom = 7.dp)
                            )
                        }
                        Text(
                            text = summary.efficiencyLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinIkincil
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Seviye ${summary.level}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MetinAna
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "+${summary.todayEarnedXp} XP bugün",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrmanVurgu
                        )
                        Text(
                            text = "${summary.xpInCurrentLevel} / ${summary.xpPerLevel} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MetinSoluk
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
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
                            text = if (showMathBreakdown) "Gizle" else "Puan Detayı",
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
                        Spacer(modifier = Modifier.height(2.dp))
                        MathScoreRow(
                            label = "Günlük Ekran Hedefi (${summary.breakdown.dailyGoalMinutes} dk)",
                            score = summary.breakdown.screenGoalScore,
                            max = 35
                        )
                        MathScoreRow(
                            label = "Önceki 7 Gün Trendi (ort. ${summary.breakdown.past7DayAvgMinutes} dk)",
                            score = summary.breakdown.trendScore,
                            max = 20
                        )
                        MathScoreRow(
                            label = "Uygulama Bazlı Kullanım Uyumu",
                            score = summary.breakdown.appUsageScore,
                            max = 25
                        )
                        MathScoreRow(
                            label = "Görevler, Ekran Açma & İrade",
                            score = summary.breakdown.disciplineScore,
                            max = 20
                        )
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

        // Clean Segmented Switcher: Görevlerim | Günün 5'lisi
        item {
            ParcaliSecici(
                options = listOf(
                    "Görevlerim (${summary.evaluatedTodayQuests.size})",
                    "Günün 5'lisi"
                ),
                selectedIndex = activeSectionTab,
                onSelect = { activeSectionTab = it }
            )
        }

        if (activeSectionTab == 0) {
            if (summary.evaluatedTodayQuests.isEmpty()) {
                item {
                    CamKart(contentPadding = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Bugün henüz görev eklemedin. Sağ üstteki '+' butonundan özel görev ekleyebilir veya 'Günün 5'lisi' sekmesinden hazır meydan okuma alabilirsin.",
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
                                onToggleCustom = {
                                    if (item.quest.type == GorevTuru.CUSTOM_TASK) {
                                        onToggleCustomQuest(item.quest.id, !item.quest.manualCompleted)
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
private fun MathScoreRow(label: String, score: Int, max: Int) {
    val ratio = (score.toFloat() / max.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MetinIkincil)
            Text("$score / $max", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = OrmanVurgu)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(YuzeyKartiYukseltilmis)
        ) {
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
                        val name = installedApps.find { it.packageName == pkg }?.appName ?: pkg.substringAfterLast('.')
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
    onToggleCustom: () -> Unit,
    onDelete: () -> Unit
) {
    val isOk = item.status == GorevDurumu.COMPLETED
    val isManual = item.quest.type == GorevTuru.CUSTOM_TASK

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isManual, onClick = onToggleCustom)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = when {
                isOk -> Icons.Outlined.CheckCircle
                isManual -> Icons.Outlined.RadioButtonUnchecked
                else -> Icons.Outlined.Cancel
            },
            contentDescription = null,
            tint = when {
                isOk -> OrmanVurgu
                isManual -> MetinSoluk
                else -> TehlikeYumusak
            },
            modifier = Modifier.size(24.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(item.quest.title, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
            val statusSub = when (item.quest.type) {
                GorevTuru.NO_OPEN -> if (isOk) "Bugün hiç girmedin • Korunuyor" else "Bugün ${item.currentMinutes} dk girdin • Bozuldu"
                GorevTuru.UNDER_LIMIT -> "Bugün ${item.currentMinutes} / ${item.quest.targetMinutes} dk"
                GorevTuru.TOTAL_SCREEN_UNDER -> "Toplam ${item.currentMinutes} / ${item.quest.targetMinutes} dk"
                GorevTuru.CUSTOM_TASK -> if (isOk) "Tamamlandı" else "Tamamlamak için dokun"
            }
            Text(statusSub, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RarityTag(rarity = item.rarity)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(OrmanKapsayici)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${item.quest.difficultyMultiplier}x",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OrmanVurgu
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(YuzeyKartiYukseltilmis)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "+${item.potentialXp} XP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOk) OrmanVurgu else MetinSoluk
                    )
                }
            }
        }

        IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(18.dp))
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
