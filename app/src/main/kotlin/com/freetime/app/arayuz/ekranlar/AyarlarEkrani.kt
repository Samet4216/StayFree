package com.freetime.app.arayuz.ekranlar

import android.Manifest
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Menu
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.veri.UygulamaAyarlari
import com.freetime.app.veri.UygulamaTemasi
import com.freetime.app.veri.EngelKarari
import com.freetime.app.veri.OzelMesaj
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.veri.VeriDeposu
import com.freetime.app.veri.YedeklemeYardimcisi
import com.freetime.app.arayuz.tema.DarkHackerPaleti
import com.freetime.app.arayuz.tema.SafePembePaleti
import com.freetime.app.arayuz.tema.VurguSecenekleri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.freetime.app.servis.IzinYardimcisi
import com.freetime.app.servis.IzinDurumu
import com.freetime.app.arayuz.engel.EngelEkraniAktivitesi
import com.freetime.app.arayuz.bilesenler.YesilAnahtar
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.CanliNokta
import com.freetime.app.arayuz.bilesenler.HapEtiket
import com.freetime.app.arayuz.bilesenler.IkincilButon
import com.freetime.app.arayuz.bilesenler.AnaVurguButonu
import com.freetime.app.arayuz.bilesenler.BolumBasligi
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.tema.Zumrut
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil

@Composable
fun AyarlarEkrani(
    state: UygulamaDurumu,
    permissionStatus: IzinDurumu,
    onRefreshPermissions: () -> Unit = {},
    onOpenDrawer: () -> Unit,
    onUpdateSettings: ((UygulamaAyarlari) -> UygulamaAyarlari) -> Unit,
    onSaveMessage: (OzelMesaj) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onImportJson: (String) -> Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = state.settings
    var editingMessage by remember { mutableStateOf<OzelMesaj?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var showSideloadHelp by remember { mutableStateOf(false) }
    var isPackaging by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onRefreshPermissions()
        if (!granted) {
            IzinYardimcisi.openNotificationSettings(context)
        }
    }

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
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal Consistent Header
        item {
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
                Text("Ayarlar", style = MaterialTheme.typography.headlineSmall, color = MetinAna)
            }
        }

        // Theme Selection Section (Dark Hacker vs Safe Pink)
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
                    onClick = {
                        onUpdateSettings { it.copy(theme = UygulamaTemasi.DARK, darkTheme = true) }
                    },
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
                    onClick = {
                        onUpdateSettings { it.copy(theme = UygulamaTemasi.SAFE, darkTheme = false) }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (settings.theme == UygulamaTemasi.DARK) {
            item {
                CamKart(cornerRadius = 18.dp, contentPadding = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Vurgu Rengi", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VurguSecenekleri.forEach { opt ->
                                val selected = settings.accentTheme == opt.id
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onUpdateSettings { it.copy(accentTheme = opt.id) } }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(opt.renk)
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) MetinAna else Color.Transparent,
                                                shape = CircleShape
                                            )
                                    )
                                    Text(
                                        text = opt.ad,
                                        fontSize = 10.sp,
                                        color = if (selected) MetinAna else MetinSoluk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Messages Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BolumBasligi("MESAJLARIM")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            isCreatingNew = true
                            editingMessage = OzelMesaj(title = "", body = "")
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = OrmanVurgu, modifier = Modifier.size(15.dp))
                    Text("Yeni", style = MaterialTheme.typography.labelSmall, color = OrmanVurgu)
                }
            }
        }

        item {
            CamKart(cornerRadius = 18.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                state.messages.forEachIndexed { idx, msg ->
                    val isBuiltIn = msg.isDefault || msg.isIncognitoDefault
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = msg.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 15.sp,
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
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Outlined.Visibility, contentDescription = "Önizle", tint = MetinIkincil, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        isCreatingNew = false
                                        editingMessage = msg
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", tint = MetinIkincil, modifier = Modifier.size(18.dp))
                                }
                                if (!isBuiltIn) {
                                    IconButton(
                                        onClick = { onDeleteMessage(msg.id) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "\"${msg.body}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinIkincil
                        )
                    }
                    if (idx < state.messages.lastIndex) {
                        YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }

        // Emergency Section
        item {
            BolumBasligi("ACİL DURUM", modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }

        item {
            CamKart(cornerRadius = 18.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Bekleme süresi", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 15, 30).forEach { sec ->
                            HapEtiket(
                                text = "$sec sn",
                                selected = settings.emergencyWaitSeconds == sec,
                                onClick = { onUpdateSettings { it.copy(emergencyWaitSeconds = sec) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("Geçici izin süresi", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2, 5, 10).forEach { min ->
                            HapEtiket(
                                text = "$min dk",
                                selected = settings.emergencyDefaultMinutes == min,
                                onClick = { onUpdateSettings { it.copy(emergencyDefaultMinutes = min) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("Günlük acil durum hakkı", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                            Text("Sebep yazma zorunluluğu", style = MaterialTheme.typography.bodyLarge, color = MetinAna)
                            Text("Açarken kısa neden iste", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                        }
                        YesilAnahtar(
                            checked = settings.requireEmergencyReason,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(requireEmergencyReason = checked) } }
                        )
                    }
                    YumusakAyirici()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("%80 Limit Uyarısı", style = MaterialTheme.typography.bodyLarge, color = MetinAna)
                            Text("Günlük uygulama limitine yaklaşınca bildir", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                        }
                        YesilAnahtar(
                            checked = settings.warnAt80Percent,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(warnAt80Percent = checked) } }
                        )
                    }
                }
            }
        }

        // System Permissions Section
        item {
            BolumBasligi("SİSTEM İZİNLERİ", modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }

        item {
            CamKart(cornerRadius = 18.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        YumusakAyirici()
                        SettingPermissionItem("Bildirim İzni (Uyarılar & 21:00)", permissionStatus.notificationsGranted) {
                            if (permissionStatus.notificationsGranted) {
                                IzinYardimcisi.openNotificationSettings(context)
                            } else {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clickable { showSideloadHelp = !showSideloadHelp }
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = MetinIkincil, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (showSideloadHelp) "Kurulum rehberini gizle" else "Erişilebilirlik kilitli görünüyorsa?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinIkincil
                        )
                    }

                    AnimatedVisibility(visible = showSideloadHelp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "1. Uygulama Bilgileri'ni aç\n2. Sağ üst 3 nokta (⋮) → Kısıtlı ayarlara izin ver\n3. Geri dönüp Erişilebilirlik Servisi'ni aç.",
                                style = MaterialTheme.typography.bodyMedium,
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
        }

        // Local Backup Section (Colored Grouped HTML Packages in Download/StayFree/)
        item {
            BolumBasligi("GÜNLÜK VERİ PAKETİ (DOWNLOAD/STAYFREE)", modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }

        item {
            CamKart(cornerRadius = 18.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Günlük Otomatik Paketle", style = MaterialTheme.typography.bodyLarge, color = MetinAna)
                            val sub = if (settings.lastDailyBackupIso.isNotBlank()) {
                                "Download/StayFree • Son: ${settings.lastDailyBackupIso}"
                            } else {
                                "Download/StayFree klasörüne renkli HTML arşiv"
                            }
                            Text(sub, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                        }
                        YesilAnahtar(
                            checked = settings.autoDailyBackupEnabled,
                            onCheckedChange = { en -> onUpdateSettings { it.copy(autoDailyBackupEnabled = en) } }
                        )
                    }

                    YumusakAyirici()

                    Text(
                        text = "Verilerin gruplanmış ve renklendirilmiş okunabilir HTML raporu olarak telefonunun Download/StayFree klasörüne kaydedilir. Aynı dosyadan tüm verilerini tek tıkla geri yükleyebilirsin.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = MetinIkincil
                    )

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
        }

        // Subtle Classy Offline Footer (dynamic versionName from PackageManager)
        item {
            val appVersion = remember {
                runCatching {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.5.0"
                }.getOrDefault("1.5.0")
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

        // Mini preview bars inside card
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
