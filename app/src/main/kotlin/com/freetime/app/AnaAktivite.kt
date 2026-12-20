package com.freetime.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.freetime.app.veri.VeriDeposu
import com.freetime.app.veri.UygulamaTemasi
import com.freetime.app.veri.YedeklemeYardimcisi
import com.freetime.app.veri.YukluUygulamaBilgisi
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.servis.IzinYardimcisi
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.CanliNokta
import com.freetime.app.arayuz.bilesenler.TemaArkaPlanDekoru
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.ekranlar.AnaEkran
import com.freetime.app.arayuz.ekranlar.AnalizEkrani
import com.freetime.app.arayuz.ekranlar.NotlarEkrani
import com.freetime.app.arayuz.ekranlar.SonraBakEkrani
import com.freetime.app.arayuz.ekranlar.GorevlerEkrani
import com.freetime.app.arayuz.ekranlar.KurallarEkrani
import com.freetime.app.arayuz.ekranlar.AyarlarEkrani
import com.freetime.app.arayuz.tema.ArkaPlanKoyu
import com.freetime.app.arayuz.tema.HafifAyirici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.FreeTimeTemasi
import com.freetime.app.arayuz.tema.AltBarYuzeyi
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private enum class GezinmeSekmesi(val label: String, val subtitle: String, val icon: ImageVector) {
    HOME("Özet", "Günlük ekran süresi ve site analizi", Icons.Outlined.Home),
    QUESTS("Görevler", "XP, verimlilik skoru ve 250 rozet", Icons.Outlined.EmojiEvents),
    RULES("Kurallar", "Modlar, gizli sekme ve site engelleri", Icons.Outlined.Shield),
    SETTINGS("Ayarlar", "Mesajlar, acil durum ve yerel yedek", Icons.Outlined.Settings)
}

class AnaAktivite : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        val openLaterBoxInitially = intent?.getBooleanExtra("open_later_box", false) == true
        setContent {
            UygulamaKoku(
                initialOpenLaterBox = openLaterBoxInitially,
                onThemeChanged = { isDark ->
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun UygulamaKoku(
    initialOpenLaterBox: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val repo = remember { VeriDeposu.getInstance(context) }
    val state by repo.state.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showNotesScreen by rememberSaveable { mutableStateOf(false) }
    var showAnalysisScreen by rememberSaveable { mutableStateOf(false) }
    var showLaterBoxScreen by rememberSaveable { mutableStateOf(initialOpenLaterBox) }
    var openBadgesDirectly by remember { mutableStateOf(false) }
    var openGoalsDirectly by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    var permissionStatus by remember { mutableStateOf(IzinYardimcisi.getStatus(context)) }
    var installedApps by remember { mutableStateOf<List<YukluUygulamaBilgisi>>(emptyList()) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var hourlyArchivedOnce by remember { mutableStateOf(false) }

    // Async off-main-thread installed app list loading + daily Download/StayFree packaging + hourly archive
    LaunchedEffect(refreshTick) {
        val apps = withContext(Dispatchers.IO) {
            if (!hourlyArchivedOnce) {
                KullanimIstatistikYardimcisi.archiveRecentHourlyUsage(context, daysBack = 7)
                hourlyArchivedOnce = true
            }
            YedeklemeYardimcisi.runDailyAutoPackageIfNeeded(context, repo)
            KullanimIstatistikYardimcisi.getInstalledLaunchableApps(context)
        }
        installedApps = apps
    }

    val isDarkTheme = state.settings.theme == UygulamaTemasi.DARK
    var showPersistenceWarning by remember { mutableStateOf(repo.persistenceWarning != null) }
    LaunchedEffect(isDarkTheme) {
        onThemeChanged(isDarkTheme)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionStatus = IzinYardimcisi.getStatus(context)
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    FreeTimeTemasi(
        theme = state.settings.theme,
        accentTheme = state.settings.accentTheme
    ) {
        if (showPersistenceWarning) {
            AlertDialog(
                onDismissRequest = { showPersistenceWarning = false },
                title = { Text("Kayıt dosyası okunamadı") },
                text = { Text(repo.persistenceWarning.orEmpty()) },
                confirmButton = {
                    TextButton(onClick = { showPersistenceWarning = false }) {
                        Text("Anladım")
                    }
                }
            )
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ArkaPlanKoyu)
        ) {
            TemaArkaPlanDekoru()

            val screenWidthPx = with(LocalDensity.current) { maxWidth.toPx() }.coerceAtLeast(1f)
            val drawerProgress = remember { Animatable(0f) }

            fun openDrawer() {
                scope.launch {
                    drawerProgress.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.88f))
                }
            }

            fun closeDrawer() {
                scope.launch {
                    drawerProgress.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.9f))
                }
            }

            BackHandler(enabled = drawerProgress.value > 0.1f) {
                closeDrawer()
            }

            BackHandler(enabled = (showNotesScreen || showAnalysisScreen || showLaterBoxScreen) && drawerProgress.value <= 0.1f) {
                showNotesScreen = false
                showAnalysisScreen = false
                showLaterBoxScreen = false
            }

            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    if (!showNotesScreen && !showAnalysisScreen && !showLaterBoxScreen) {
                        AltGezinmeCubugu(
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showNotesScreen) {
                        NotlarEkrani(
                            state = state,
                            onBack = { showNotesScreen = false },
                            onAddNote = { repo.addNote(it) },
                            onDeleteNote = { repo.deleteNote(it) }
                        )
                    } else if (showLaterBoxScreen) {
                        SonraBakEkrani(
                            state = state,
                            installedApps = installedApps,
                            onBack = { showLaterBoxScreen = false },
                            onAddLaterNote = { repo.addLaterBoxNote(it) },
                            onMarkLaterNote = { id, needed -> repo.markLaterBoxNote(id, needed) },
                            onDeleteLaterNote = { repo.deleteLaterBoxNote(it) }
                        )
                    } else if (showAnalysisScreen) {
                        AnalizEkrani(
                            state = state,
                            refreshTick = refreshTick,
                            onBack = { showAnalysisScreen = false }
                        )
                    } else {
                        Crossfade(
                            targetState = GezinmeSekmesi.entries[selectedTab],
                            animationSpec = tween(200),
                            label = "sekme_gecisi"
                        ) { tab ->
                            when (tab) {
                                GezinmeSekmesi.HOME -> AnaEkran(
                                state = state,
                                permissionStatus = permissionStatus,
                                refreshTick = refreshTick,
                                todayResisted = repo.getTodayResistedCount(),
                                onOpenDrawer = { openDrawer() },
                                onOpenGoalSetup = {
                                    selectedTab = GezinmeSekmesi.QUESTS.ordinal
                                    openGoalsDirectly = true
                                },
                                onAddDailyNote = { repo.addNote(it) },
                                onSaveAppRule = { pkg, name, mode, dailyMin, startMin, endMin, msgId ->
                                    repo.upsertAppRule(pkg, name, mode, dailyMin, startMin, endMin, msgId)
                                },
                                onDeleteAppRule = { repo.deleteAppRuleByPackage(it) },
                                onToggleIncognito = { en -> repo.updateSettings { it.copy(incognitoBlockEnabled = en) } },
                                onToggleShorts = { en -> repo.updateSettings { it.copy(youtubeShortsBlockEnabled = en) } },
                                onToggleReels = { en -> repo.updateSettings { it.copy(instagramReelsBlockEnabled = en) } },
                                onToggleExplore = { en -> repo.updateSettings { it.copy(instagramExploreBlockEnabled = en) } },
                                onToggleFbReels = { en -> repo.updateSettings { it.copy(facebookReelsBlockEnabled = en) } },
                                onToggleSnapSpotlight = { en -> repo.updateSettings { it.copy(snapchatSpotlightBlockEnabled = en) } },
                                onToggleXForYou = { en -> repo.updateSettings { it.copy(xForYouBlockEnabled = en) } },
                                onAddCustomMessage = { repo.addOrUpdateMessage(it) }
                            )

                            GezinmeSekmesi.QUESTS -> GorevlerEkrani(
                                state = state,
                                installedApps = installedApps,
                                refreshTick = refreshTick,
                                todayResisted = repo.getTodayResistedCount(),
                                todayEmergencies = repo.getTodayEmergencyCount(),
                                allPermissionsGranted = permissionStatus.allCoreGranted,
                                initialOpenBadges = openBadgesDirectly,
                                onConsumeInitialOpenBadges = { openBadgesDirectly = false },
                                initialOpenGoals = openGoalsDirectly,
                                onConsumeInitialOpenGoals = { openGoalsDirectly = false },
                                onOpenDrawer = { openDrawer() },
                                onSaveUserGoals = { repo.saveUserGoals(it) },
                                onAddQuest = { repo.addQuest(it) },
                                onToggleCustomQuest = { id, done -> repo.toggleCustomQuest(id, done) },
                                onDeleteQuest = { repo.deleteQuest(it) }
                            )

                            GezinmeSekmesi.RULES -> KurallarEkrani(
                                state = state,
                                installedApps = installedApps,
                                onOpenDrawer = { openDrawer() },
                                onToggleIncognito = { en -> repo.updateSettings { it.copy(incognitoBlockEnabled = en) } },
                                onToggleShorts = { en -> repo.updateSettings { it.copy(youtubeShortsBlockEnabled = en) } },
                                onToggleReels = { en -> repo.updateSettings { it.copy(instagramReelsBlockEnabled = en) } },
                                onToggleExplore = { en -> repo.updateSettings { it.copy(instagramExploreBlockEnabled = en) } },
                                onToggleFbReels = { en -> repo.updateSettings { it.copy(facebookReelsBlockEnabled = en) } },
                                onToggleSnapSpotlight = { en -> repo.updateSettings { it.copy(snapchatSpotlightBlockEnabled = en) } },
                                onToggleXForYou = { en -> repo.updateSettings { it.copy(xForYouBlockEnabled = en) } },
                                onAddMode = { repo.addOrUpdateMode(it) },
                                onToggleMode = { id, active -> repo.toggleMode(id, active) },
                                onDeleteMode = { repo.deleteMode(it) },
                                onAddRule = { repo.addOrUpdateRule(it) },
                                onToggleRule = { id, en -> repo.toggleRule(id, en) },
                                onDeleteRule = { repo.deleteRule(it) },
                                onAddGroup = { repo.addOrUpdateGroup(it) },
                                onToggleGroup = { id, en -> repo.toggleGroup(id, en) },
                                onDeleteGroup = { repo.deleteGroup(it) }
                            )

                            GezinmeSekmesi.SETTINGS -> AyarlarEkrani(
                                state = state,
                                installedApps = installedApps,
                                permissionStatus = permissionStatus,
                                onOpenDrawer = { openDrawer() },
                                onUpdateSettings = { repo.updateSettings(it) },
                                onSaveMessage = { repo.addOrUpdateMessage(it) },
                                onDeleteMessage = { repo.deleteMessage(it) },
                                onSaveRule = { repo.addOrUpdateRule(it) },
                                onDeleteRule = { repo.deleteRule(it) },
                                onExportJson = { repo.exportJson() },
                                onImportJson = { repo.importJson(it) }
                            )
                        }
                        }
                    }
                }
            }

            // Left Edge Swipe Trigger (28dp strip)
            if (drawerProgress.value < 0.05f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(28.dp)
                        .align(Alignment.CenterStart)
                        .pointerInput(screenWidthPx) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (drawerProgress.value > 0.22f) openDrawer() else closeDrawer()
                                },
                                onDragCancel = { closeDrawer() },
                                onHorizontalDrag = { _, dragAmount ->
                                    scope.launch {
                                        val next = (drawerProgress.value + dragAmount / screenWidthPx).coerceIn(0f, 1f)
                                        drawerProgress.snapTo(next)
                                    }
                                }
                            )
                        }
                )
            }

            // 100% Full-Screen Modern Command Drawer (swipe left anywhere to close)
            if (drawerProgress.value > 0.001f) {
                val offsetPx = ((drawerProgress.value - 1f) * screenWidthPx).roundToInt()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset { IntOffset(offsetPx, 0) }
                        .background(ArkaPlanKoyu)
                        .pointerInput(screenWidthPx) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (drawerProgress.value < 0.78f) closeDrawer() else openDrawer()
                                },
                                onDragCancel = { openDrawer() },
                                onHorizontalDrag = { _, dragAmount ->
                                    scope.launch {
                                        val next = (drawerProgress.value + dragAmount / screenWidthPx).coerceIn(0f, 1f)
                                        drawerProgress.snapTo(next)
                                    }
                                }
                            )
                        }
                ) {
                    val todayIso = java.time.LocalDate.now().toString()
                    TamEkranMenuIcerigi(
                        notesCount = state.notes.size,
                        todayLaterCount = state.laterBox.count { it.dateIso == todayIso },
                        activeRulesCount = state.rules.count { it.enabled } + state.modes.count { it.active },
                        showNotesSelected = showNotesScreen,
                        showLaterBoxSelected = showLaterBoxScreen,
                        showAnalysisSelected = showAnalysisScreen,
                        selectedTab = selectedTab,
                        onClose = { closeDrawer() },
                        onOpenNotes = {
                            showAnalysisScreen = false
                            showLaterBoxScreen = false
                            showNotesScreen = true
                            closeDrawer()
                        },
                        onOpenLaterBox = {
                            showNotesScreen = false
                            showAnalysisScreen = false
                            showLaterBoxScreen = true
                            closeDrawer()
                        },
                        onOpenAnalysis = {
                            showNotesScreen = false
                            showLaterBoxScreen = false
                            showAnalysisScreen = true
                            closeDrawer()
                        },
                        onOpenBadges = {
                            showNotesScreen = false
                            showLaterBoxScreen = false
                            showAnalysisScreen = false
                            selectedTab = GezinmeSekmesi.QUESTS.ordinal
                            openBadgesDirectly = true
                            closeDrawer()
                        },
                        onSelectTab = { idx ->
                            showNotesScreen = false
                            showLaterBoxScreen = false
                            showAnalysisScreen = false
                            selectedTab = idx
                            closeDrawer()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TamEkranMenuIcerigi(
    notesCount: Int,
    todayLaterCount: Int,
    activeRulesCount: Int,
    showNotesSelected: Boolean,
    showLaterBoxSelected: Boolean,
    showAnalysisSelected: Boolean,
    selectedTab: Int,
    onClose: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenLaterBox: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenBadges: () -> Unit,
    onSelectTab: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Sleek Brand Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "FreeTime",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.8).sp,
                        color = MetinAna
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        CanliNokta(color = OrmanVurgu, size = 6.dp)
                        Text(
                            text = "%100 Çevrimdışı • $activeRulesCount aktif kural",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrmanVurgu
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(YuzeyKarti)
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Kapat", tint = MetinAna)
                }
            }

            // Two Quick-Access Bento Cards: Notlarım & Rozetlerim (100)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CamKart(
                    highlighted = showNotesSelected,
                    cornerRadius = 20.dp,
                    contentPadding = 16.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenNotes)
                ) {
                    IkonRozeti(icon = Icons.Outlined.EditNote, tint = OrmanVurgu, background = OrmanKapsayici, size = 38.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Notlarım", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                    Text(
                        text = if (notesCount > 0) "$notesCount not kayıtlı" else "Hatırlatıcı yaz",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = MetinIkincil
                    )
                }

                CamKart(
                    highlighted = false,
                    cornerRadius = 20.dp,
                    contentPadding = 16.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenBadges)
                ) {
                    IkonRozeti(icon = Icons.Outlined.EmojiEvents, tint = OrmanVurgu, background = OrmanKapsayici, size = 38.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Rozetlerim", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                    Text(
                        text = "250 başarım",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = MetinIkincil
                    )
                }
            }

            // Sonra Bak Kutusu card in Hamburger Menu
            CamKart(
                highlighted = showLaterBoxSelected,
                cornerRadius = 20.dp,
                contentPadding = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenLaterBox)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IkonRozeti(icon = Icons.Outlined.Inbox, tint = OrmanVurgu, background = OrmanKapsayici, size = 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sonra Bak Kutusu", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                        Text(
                            text = if (todayLaterCount > 0) "Bugün $todayLaterCount mesaj park edildi • 21:00" else "Dürtüyü park et, akşam 21:00'de incele",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = MetinIkincil
                        )
                    }
                }
            }

            // Featured analysis card in Hamburger Menu
            CamKart(
                highlighted = showAnalysisSelected,
                cornerRadius = 20.dp,
                contentPadding = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAnalysis)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IkonRozeti(icon = Icons.Outlined.Insights, tint = OrmanVurgu, background = OrmanKapsayici, size = 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Analiz", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                        Text(
                            text = "Haftalık karne, kazanılan hayat, dürtü haritası ve trendler",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = MetinIkincil
                        )
                    }
                }
            }

            Text(
                text = "MENÜ",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = MetinSoluk,
                modifier = Modifier.padding(start = 4.dp)
            )

            // Clean Grouped Navigation List with Subtitles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(YuzeyKarti)
            ) {
                GezinmeSekmesi.entries.forEachIndexed { idx, tab ->
                    val active = !showNotesSelected && !showAnalysisSelected && selectedTab == idx
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTab(idx) }
                            .padding(horizontal = 18.dp, vertical = 15.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            IkonRozeti(
                                icon = tab.icon,
                                tint = if (active) OrmanVurgu else MetinIkincil,
                                background = if (active) OrmanKapsayici else YuzeyKartiYukseltilmis,
                                size = 36.dp
                            )
                            Column {
                                Text(
                                    text = tab.label,
                                    fontSize = 15.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (active) OrmanVurgu else MetinAna
                                )
                                Text(
                                    text = tab.subtitle,
                                    fontSize = 12.sp,
                                    color = MetinSoluk
                                )
                            }
                        }
                        if (active) {
                            CanliNokta(color = OrmanVurgu, size = 7.dp)
                        }
                    }
                    if (idx < GezinmeSekmesi.entries.lastIndex) {
                        YumusakAyirici(modifier = Modifier.padding(horizontal = 18.dp))
                    }
                }
            }
        }

        // Bottom Swipe Hint
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "← Kapatmak için sola kaydır",
                style = MaterialTheme.typography.labelSmall,
                color = MetinSoluk
            )
        }
    }
}

@Composable
private fun AltGezinmeCubugu(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AltBarYuzeyi)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.6.dp)
                .background(HafifAyirici)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GezinmeSekmesi.entries.forEachIndexed { index, tab ->
                val selected = selectedIndex == index
                val interaction = remember { MutableInteractionSource() }
                val indicatorWidth by animateDpAsState(
                    targetValue = if (selected) 26.dp else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
                    label = "nav_ind_w"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.12f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.7f),
                    label = "nav_icon_scale"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) OrmanVurgu else MetinSoluk,
                    label = "nav_icon_tint"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (selected) MetinAna else MetinSoluk,
                    label = "nav_label_color"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = { onSelect(index) }
                        )
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(OrmanVurgu)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = iconTint,
                        modifier = Modifier
                            .size(21.dp)
                            .graphicsLayer(scaleX = iconScale, scaleY = iconScale)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = labelColor
                    )
                }
            }
        }
    }
}
