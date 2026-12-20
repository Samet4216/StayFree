package com.freetime.app.arayuz.ekranlar

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.arayuz.bilesenler.AnaVurguButonu
import com.freetime.app.arayuz.bilesenler.BolumBasligi
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.CanliNokta
import com.freetime.app.arayuz.bilesenler.HapEtiket
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.IkincilButon
import com.freetime.app.arayuz.bilesenler.YesilAnahtar
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.engel.EngelEkraniAktivitesi
import com.freetime.app.arayuz.tema.DarkHackerPaleti
import com.freetime.app.arayuz.tema.InceCerceve
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.OrmanCerceve
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.SafePembePaleti
import com.freetime.app.arayuz.tema.UyariKehribar
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.arayuz.tema.Zumrut
import com.freetime.app.servis.IzinDurumu
import com.freetime.app.servis.IzinYardimcisi
import com.freetime.app.veri.EngelKarari
import com.freetime.app.veri.EngelKurali
import com.freetime.app.veri.IzinPenceresi
import com.freetime.app.veri.KuralDegerlendirici
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.veri.KuralModu
import com.freetime.app.veri.OzelMesaj
import com.freetime.app.veri.UygulamaAyarlari
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.UygulamaTemasi
import com.freetime.app.veri.VeriDeposu
import com.freetime.app.veri.YedeklemeYardimcisi
import com.freetime.app.veri.YukluUygulamaBilgisi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AyarlarEkrani(
    state: UygulamaDurumu,
    installedApps: List<YukluUygulamaBilgisi>,
    permissionStatus: IzinDurumu,
    onOpenDrawer: () -> Unit,
    onUpdateSettings: ((UygulamaAyarlari) -> UygulamaAyarlari) -> Unit,
    onSaveMessage: (OzelMesaj) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onSaveRule: (EngelKurali) -> Unit,
    onDeleteRule: (String) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = state.settings

    // Accordion section state: only expand what user wants so Settings stays clean & airy!
    var expandedSection by remember { mutableStateOf<String?>(null) }
    var editingMessage by remember { mutableStateOf<OzelMesaj?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var showSideloadHelp by remember { mutableStateOf(false) }
    var isPackaging by remember { mutableStateOf(false) }

    // Reward Window (Sadece Belirli Saatlerde Açık) dialog state
    var editingWindowRule by remember { mutableStateOf<EngelKurali?>(null) }
    var showPickAppForWindow by remember { mutableStateOf(false) }

    val rewardWindowRules = remember(state.rules) {
        state.rules.filter { it.targetType == KuralHedefTuru.APP && it.mode == KuralModu.ALLOWED_WINDOWS }
    }

    val grantedPermCount = listOf(
        permissionStatus.accessibilityEnabled,
        permissionStatus.notificationListenerEnabled,
        permissionStatus.usageStatsGranted,
        permissionStatus.overlayGranted,
        permissionStatus.batteryOptimizationIgnored
    ).count { it }

    val importDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: return@runCatching false
                        val extracted = YedeklemeYardimcisi.extractJsonFromBackup(raw)
                        onImportJson(extracted)
                    }.getOrDefault(false)
                }
                Toast.makeText(
                    context,
                    if (ok) "StayFree paketi başarıyla geri yüklendi" else "Geçersiz StayFree yedek dosyası",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 2.dp)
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
                Column {
                    Text("Ayarlar", style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                    Text("Tema, ödül pencereleri ve kişisel tercihler", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                }
            }
        }

        // 1) GÖRÜNÜM & TEMA (Always visible, crisp 2-card selector)
        item {
            BolumBasligi("GÖRÜNÜM & TEMA", modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemePreviewCard(
                    title = "Dark Tema",
                    subtitle = "Karanlık hacker tonları",
                    tag = "// MATRIX",
                    selected = settings.theme == UygulamaTemasi.DARK,
                    previewBg = DarkHackerPaleti.arkaPlan,
                    previewCard = DarkHackerPaleti.yuzeyKarti,
                    previewAccent = DarkHackerPaleti.vurgu,
                    previewText = DarkHackerPaleti.metinAna,
                    onClick = { onUpdateSettings { it.copy(theme = UygulamaTemasi.DARK, darkTheme = true) } },
                    modifier = Modifier.weight(1f)
                )
                ThemePreviewCard(
                    title = "Safe Tema",
                    subtitle = "Açık pembemsi tonlar",
                    tag = "✦ PASTEL",
                    selected = settings.theme == UygulamaTemasi.SAFE,
                    previewBg = SafePembePaleti.arkaPlan,
                    previewCard = SafePembePaleti.yuzeyKarti,
                    previewAccent = SafePembePaleti.vurgu,
                    previewText = SafePembePaleti.metinAna,
                    onClick = { onUpdateSettings { it.copy(theme = UygulamaTemasi.SAFE, darkTheme = false) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2) KONTROL & DİSİPLİN (Clean Accordion Group)
        item {
            BolumBasligi("KONTROL & DİSİPLİN", modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }

        // 2A) Ödül Pencereleri (Sadece Belirli Saatlerde Açık)
        item {
            AyarlarBolumKarti(
                icon = Icons.Outlined.AccessTime,
                title = "Ödül Pencereleri",
                subtitle = if (rewardWindowRules.isEmpty()) {
                    "Sadece belirlediğin saatlerde açılır"
                } else {
                    "${rewardWindowRules.size} uygulama ödül penceresinde"
                },
                badgeText = if (rewardWindowRules.isNotEmpty()) "${rewardWindowRules.size} Aktif" else null,
                expanded = expandedSection == "windows",
                onToggle = { expandedSection = if (expandedSection == "windows") null else "windows" }
            ) {
                Text(
                    text = "Seçili uygulamalar gün boyu kapalı kalır; sadece izin verdiğin pencerelerde (ör. 12:30-13:00 ve 19:00-19:30) otomatik açılır.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = MetinIkincil
                )

                if (rewardWindowRules.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rewardWindowRules.forEach { rule ->
                            val winText = rule.allowedWindows.joinToString(" • ") {
                                "${KuralDegerlendirici.formatMinute(it.startMinute)}-${KuralDegerlendirici.formatMinute(it.endMinute)}"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(YuzeyKartiYukseltilmis)
                                    .clickable { editingWindowRule = rule }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rule.displayName, style = MaterialTheme.typography.titleSmall, color = MetinAna)
                                    Text(winText.ifBlank { "Saat aralığı ekle" }, fontSize = 12.sp, color = OrmanVurgu)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { editingWindowRule = rule }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", tint = MetinIkincil, modifier = Modifier.size(17.dp))
                                    }
                                    IconButton(onClick = { onDeleteRule(rule.id) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Kaldır", tint = MetinSoluk, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                IkincilButon(
                    text = "Ödül Penceresi Ekle",
                    icon = Icons.Outlined.Add,
                    accent = true,
                    onClick = { showPickAppForWindow = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2C) Kendime Mesajlarım
        item {
            AyarlarBolumKarti(
                icon = Icons.Outlined.ChatBubbleOutline,
                title = "Kendime Mesajlarım",
                subtitle = "${state.messages.size} engel ekranı mesajı kayıtlı",
                expanded = expandedSection == "messages",
                onToggle = { expandedSection = if (expandedSection == "messages") null else "messages" }
            ) {
                state.messages.forEachIndexed { idx, msg ->
                    val isBuiltIn = msg.isDefault || msg.isIncognitoDefault
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = msg.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MetinAna,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        EngelEkraniAktivitesi.launch(
                                            context = context,
                                            decision = EngelKarari(
                                                targetKey = "PREVIEW_${msg.id}",
                                                targetType = if (msg.isIncognitoDefault) KuralHedefTuru.INCOGNITO else KuralHedefTuru.APP,
                                                targetValue = "preview",
                                                displayName = if (msg.isIncognitoDefault) "Chrome Gizli Sekme" else msg.title,
                                                reasonSubtitle = if (msg.isIncognitoDefault) "Gizli sekme koruması • Acil durum yok" else "Engel ekranı önizlemesi",
                                                messageBody = msg.body,
                                                allowEmergencyUnlock = !msg.isIncognitoDefault,
                                                todayAttempts = 1,
                                                todayUsageMinutes = 0
                                            ),
                                            isPreview = true
                                        )
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Outlined.Visibility, contentDescription = "Önizle", tint = MetinIkincil, modifier = Modifier.size(17.dp))
                                }
                                IconButton(
                                    onClick = {
                                        isCreatingNew = false
                                        editingMessage = msg
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", tint = MetinIkincil, modifier = Modifier.size(17.dp))
                                }
                                if (!isBuiltIn) {
                                    IconButton(
                                        onClick = { onDeleteMessage(msg.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                        }
                        Text("\"${msg.body}\"", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                    }
                    if (idx < state.messages.lastIndex) {
                        YumusakAyirici()
                    }
                }
                IkincilButon(
                    text = "Yeni Mesaj Yaz",
                    icon = Icons.Outlined.Add,
                    accent = true,
                    onClick = {
                        isCreatingNew = true
                        editingMessage = OzelMesaj(title = "", body = "")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2D) Acil Durum Kuralları
        item {
            AyarlarBolumKarti(
                icon = Icons.Outlined.LockClock,
                title = "Acil Durum Kuralları",
                subtitle = "${settings.emergencyWaitSeconds} sn bekle • ${settings.emergencyDefaultMinutes} dk izin • ${settings.emergencyDailyLimit} hak",
                expanded = expandedSection == "emergency",
                onToggle = { expandedSection = if (expandedSection == "emergency") null else "emergency" }
            ) {
                Text("Bekleme süresi", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 15, 30).forEach { sec ->
                        HapEtiket(
                            text = "$sec sn",
                            selected = settings.emergencyWaitSeconds == sec,
                            onClick = { onUpdateSettings { it.copy(emergencyWaitSeconds = sec) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("Geçici izin süresi", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 5, 10).forEach { min ->
                        HapEtiket(
                            text = "$min dk",
                            selected = settings.emergencyDefaultMinutes == min,
                            onClick = { onUpdateSettings { it.copy(emergencyDefaultMinutes = min) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("Günlük acil durum hakkı", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3, 5).forEach { count ->
                        HapEtiket(
                            text = "$count hak",
                            selected = settings.emergencyDailyLimit == count,
                            onClick = { onUpdateSettings { it.copy(emergencyDailyLimit = count) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                YumusakAyirici()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sebep yazma zorunluluğu", style = MaterialTheme.typography.bodyLarge, fontSize = 14.sp, color = MetinAna)
                        Text("Açarken kısa neden iste", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                    }
                    YesilAnahtar(
                        checked = settings.requireEmergencyReason,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(requireEmergencyReason = checked) } }
                    )
                }
            }
        }

        // 3) SİSTEM & YEDEKLEME
        item {
            BolumBasligi("SİSTEM & VERİ PAKETİ", modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }

        // 3A) Sistem İzinleri
        item {
            AyarlarBolumKarti(
                icon = Icons.Outlined.Security,
                title = "Sistem İzinleri",
                subtitle = if (grantedPermCount == 5) "Tüm korumalar eksiksiz çalışıyor" else "${5 - grantedPermCount} izin eksik",
                badgeText = "$grantedPermCount/5",
                badgeColor = if (grantedPermCount == 5) OrmanVurgu else UyariKehribar,
                expanded = expandedSection == "permissions",
                onToggle = { expandedSection = if (expandedSection == "permissions") null else "permissions" }
            ) {
                SettingPermissionItem("Erişilebilirlik Servisi", permissionStatus.accessibilityEnabled) {
                    IzinYardimcisi.openAccessibilitySettings(context)
                }
                YumusakAyirici()
                SettingPermissionItem("Bildirim Erişimi (Gizli Sekme)", permissionStatus.notificationListenerEnabled) {
                    IzinYardimcisi.openNotificationListenerSettings(context)
                }
                YumusakAyirici()
                SettingPermissionItem("Kullanım Erişimi", permissionStatus.usageStatsGranted) {
                    IzinYardimcisi.openUsageAccessSettings(context)
                }
                YumusakAyirici()
                SettingPermissionItem("Üstte Gösterme İzni", permissionStatus.overlayGranted) {
                    IzinYardimcisi.openOverlaySettings(context)
                }
                YumusakAyirici()
                SettingPermissionItem("Pil Optimizasyonu Muafiyeti", permissionStatus.batteryOptimizationIgnored) {
                    IzinYardimcisi.openBatteryOptimizationSettings(context)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clickable { showSideloadHelp = !showSideloadHelp }
                        .padding(top = 4.dp)
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = MetinIkincil, modifier = Modifier.size(15.dp))
                    Text(
                        text = if (showSideloadHelp) "Kurulum rehberini gizle" else "Erişilebilirlik kilitli görünüyorsa?",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = MetinIkincil
                    )
                }

                AnimatedVisibility(visible = showSideloadHelp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "1. Uygulama Bilgileri'ni aç\n2. Sağ üst 3 nokta (⋮) → Kısıtlı ayarlara izin ver\n3. Geri dönüp Erişilebilirlik Servisi'ni aç.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = MetinIkincil
                        )
                        IkincilButon(
                            text = "Uygulama Bilgilerini Aç",
                            accent = true,
                            onClick = { IzinYardimcisi.openAppDetailsSettings(context) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 3B) Günlük Veri Paketi (Download/StayFree)
        item {
            AyarlarBolumKarti(
                icon = Icons.Outlined.FolderZip,
                title = "Günlük Veri Paketi",
                subtitle = if (settings.lastDailyBackupIso.isNotBlank()) {
                    "Download/StayFree • Son: ${settings.lastDailyBackupIso}"
                } else {
                    "Download/StayFree klasörüne renkli HTML arşiv"
                },
                badgeText = if (settings.autoDailyBackupEnabled) "Oto" else "Manuel",
                expanded = expandedSection == "backup",
                onToggle = { expandedSection = if (expandedSection == "backup") null else "backup" }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Günlük Otomatik Paketle", style = MaterialTheme.typography.bodyLarge, fontSize = 14.sp, color = MetinAna)
                        Text("Her gün renkli HTML rapor kaydeder", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                    }
                    YesilAnahtar(
                        checked = settings.autoDailyBackupEnabled,
                        onCheckedChange = { en -> onUpdateSettings { it.copy(autoDailyBackupEnabled = en) } }
                    )
                }

                YumusakAyirici()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IkincilButon(
                        text = if (isPackaging) "Paketle..." else "Şimdi Paketle",
                        icon = Icons.Outlined.Download,
                        accent = true,
                        onClick = {
                            if (!isPackaging) {
                                isPackaging = true
                                scope.launch {
                                    val repo = VeriDeposu.getInstance(context)
                                    val res = withContext(Dispatchers.IO) {
                                        YedeklemeYardimcisi.saveDailyPackageToDownloads(context, repo)
                                    }
                                    isPackaging = false
                                    if (res.success) {
                                        onUpdateSettings { it.copy(lastDailyBackupIso = java.time.LocalDate.now().toString()) }
                                        Toast.makeText(context, "Kaydedildi: ${res.displayPath}", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Hata: ${res.errorMessage}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    IkincilButon(
                        text = "Paketten Yükle",
                        icon = Icons.Outlined.FileUpload,
                        accent = false,
                        onClick = {
                            importDocumentLauncher.launch(arrayOf("text/html", "application/json", "*/*"))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Subtle Footer
        item {
            val appVersion = remember {
                runCatching {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.8.0"
                }.getOrDefault("1.8.0")
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CanliNokta(color = Zumrut, size = 6.dp)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "%100 Çevrimdışı • İnternet İzni Yok • FreeTime v$appVersion",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetinSoluk
                )
            }
        }
    }

    // Dialog 1: Pick App to create a Reward Window rule
    if (showPickAppForWindow) {
        var searchQuery by remember { mutableStateOf("") }
        val filtered = remember(installedApps, searchQuery) {
            if (searchQuery.isBlank()) installedApps
            else installedApps.filter {
                it.appName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { showPickAppForWindow = false },
            containerColor = YuzeyKarti,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Ödül Penceresi İçin Uygulama Seç", color = MetinAna, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Uygulama ara...", color = MetinSoluk) },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = MetinIkincil) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(YuzeyKartiYukseltilmis)
                                    .clickable {
                                        val existing = state.rules.find {
                                            it.targetType == KuralHedefTuru.APP && it.targetValue == app.packageName
                                        }
                                        val base = existing ?: EngelKurali(
                                            targetType = KuralHedefTuru.APP,
                                            targetValue = app.packageName,
                                            displayName = app.appName
                                        )
                                        showPickAppForWindow = false
                                        editingWindowRule = base.copy(
                                            displayName = app.appName,
                                            mode = KuralModu.ALLOWED_WINDOWS,
                                            enabled = true
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(app.appName, color = MetinAna, fontSize = 14.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPickAppForWindow = false }) { Text("Kapat", color = MetinIkincil) }
            }
        )
    }

    // Dialog 2: Edit Allowed Windows for a selected App
    val windowRule = editingWindowRule
    if (windowRule != null) {
        val windows = remember(windowRule.id) {
            mutableStateListOf<IzinPenceresi>().apply { addAll(windowRule.allowedWindows) }
        }
        var newStartHour by remember { mutableIntStateOf(12) }
        var newStartMin by remember { mutableIntStateOf(30) }
        var newDurationMin by remember { mutableIntStateOf(30) }

        AlertDialog(
            onDismissRequest = { editingWindowRule = null },
            containerColor = YuzeyKarti,
            shape = RoundedCornerShape(22.dp),
            title = { Text("${windowRule.displayName} • Ödül Pencereleri", color = MetinAna, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Sadece aşağıdaki saatlerde açık kalır, geri kalan tüm gün engellidir:",
                        fontSize = 12.sp,
                        color = MetinIkincil
                    )
                    if (windows.isEmpty()) {
                        Text("Henüz pencere eklenmedi (tüm gün kapalı).", fontSize = 12.sp, color = UyariKehribar)
                    } else {
                        windows.forEachIndexed { idx, w ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(YuzeyKartiYukseltilmis)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${KuralDegerlendirici.formatMinute(w.startMinute)} - ${KuralDegerlendirici.formatMinute(w.endMinute)}",
                                    fontWeight = FontWeight.SemiBold,
                                    color = OrmanVurgu,
                                    fontSize = 14.sp
                                )
                                IconButton(onClick = { windows.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    YumusakAyirici()
                    Text("Yeni Pencere Ekle", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MetinAna)

                    // Quick Hour & Minute Steppers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Başlangıç:", fontSize = 12.sp, color = MetinIkincil)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            HapEtiket("-1s", selected = false, onClick = { newStartHour = (newStartHour + 23) % 24 })
                            Text(
                                text = "%02d:%02d".format(newStartHour, newStartMin),
                                fontWeight = FontWeight.Bold,
                                color = MetinAna,
                                fontSize = 14.sp
                            )
                            HapEtiket("+1s", selected = false, onClick = { newStartHour = (newStartHour + 1) % 24 })
                            HapEtiket(":00/:30", selected = newStartMin == 30, onClick = { newStartMin = if (newStartMin == 0) 30 else 0 })
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(15, 30, 45, 60).forEach { dur ->
                            HapEtiket(
                                text = "$dur dk",
                                selected = newDurationMin == dur,
                                onClick = { newDurationMin = dur },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    IkincilButon(
                        text = "Pencereyi Listeye Ekle",
                        icon = Icons.Outlined.Add,
                        accent = false,
                        onClick = {
                            val start = newStartHour * 60 + newStartMin
                            val end = (start + newDurationMin) % (24 * 60)
                            windows.add(IzinPenceresi(start, end))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                AnaVurguButonu(
                    text = "Kaydet",
                    enabled = windows.isNotEmpty(),
                    height = 42.dp,
                    onClick = {
                        onSaveRule(
                            windowRule.copy(
                                mode = KuralModu.ALLOWED_WINDOWS,
                                allowedWindows = windows.toList(),
                                enabled = true
                            )
                        )
                        editingWindowRule = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { editingWindowRule = null }) { Text("İptal", color = MetinIkincil) }
            }
        )
    }

    // Dialog 3: Message Editor
    val currentEdit = editingMessage
    if (currentEdit != null) {
        var titleText by remember(currentEdit.id) { mutableStateOf(currentEdit.title) }
        var bodyText by remember(currentEdit.id) { mutableStateOf(currentEdit.body) }
        val lockTitle = currentEdit.isDefault || currentEdit.isIncognitoDefault

        AlertDialog(
            onDismissRequest = { editingMessage = null },
            containerColor = YuzeyKarti,
            shape = RoundedCornerShape(22.dp),
            title = { Text(if (isCreatingNew) "Yeni Mesaj Yaz" else "Mesajı Düzenle", color = MetinAna) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        label = { Text("Başlık") },
                        enabled = !lockTitle,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bodyText,
                        onValueChange = { bodyText = it },
                        label = { Text("Kendine Mesajın") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                AnaVurguButonu(
                    text = "Kaydet",
                    enabled = titleText.isNotBlank() && bodyText.isNotBlank(),
                    height = 42.dp,
                    onClick = {
                        onSaveMessage(currentEdit.copy(title = titleText.trim(), body = bodyText.trim()))
                        editingMessage = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { editingMessage = null }) { Text("İptal", color = MetinIkincil) }
            }
        )
    }
}

@Composable
private fun AyarlarBolumKarti(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeColor: Color = OrmanVurgu,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    CamKart(
        highlighted = expanded,
        cornerRadius = 18.dp,
        contentPadding = 15.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                IkonRozeti(
                    icon = icon,
                    tint = if (expanded) OrmanVurgu else MetinIkincil,
                    background = if (expanded) OrmanKapsayici else YuzeyKartiYukseltilmis,
                    size = 38.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeColor.copy(alpha = 0.14f))
                            .border(0.6.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(badgeText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = badgeColor)
                    }
                }
                val chevronRot by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    label = "settings_chevron"
                )
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = MetinSoluk,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRot)
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier.padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}

@Composable
private fun SettingPermissionItem(
    label: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, fontSize = 14.sp, color = MetinAna, modifier = Modifier.weight(1f))
        Text(
            text = if (granted) "Aktif" else "Aç",
            style = MaterialTheme.typography.labelLarge,
            color = if (granted) OrmanVurgu else MetinIkincil
        )
    }
}

@Composable
private fun ThemePreviewCard(
    title: String,
    subtitle: String,
    tag: String,
    selected: Boolean,
    previewBg: Color,
    previewCard: Color,
    previewAccent: Color,
    previewText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(previewBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) previewAccent else previewAccent.copy(alpha = 0.25f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tag,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = previewAccent
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (selected) previewAccent else previewAccent.copy(alpha = 0.2f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(previewCard)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(previewAccent)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(previewText.copy(alpha = 0.25f))
            )
        }

        Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = previewText
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = previewText.copy(alpha = 0.65f)
            )
        }
    }
}
