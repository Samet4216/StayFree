package com.freetime.app.arayuz.ekranlar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.veri.UygulamaAyarlari
import com.freetime.app.veri.EngelKarari
import com.freetime.app.veri.OzelMesaj
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.KuralHedefTuru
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
    onOpenDrawer: () -> Unit,
    onUpdateSettings: ((UygulamaAyarlari) -> UygulamaAyarlari) -> Unit,
    onSaveMessage: (OzelMesaj) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean
) {
    val context = LocalContext.current
    val settings = state.settings
    var editingMessage by remember { mutableStateOf<OzelMesaj?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var showSideloadHelp by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 15, 30).forEach { sec ->
                            HapEtiket(
                                text = "$sec sn",
                                selected = settings.emergencyWaitSeconds == sec,
                                onClick = { onUpdateSettings { it.copy(emergencyWaitSeconds = sec) } }
                            )
                        }
                    }

                    Text("Geçici izin süresi", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 5, 10).forEach { min ->
                            HapEtiket(
                                text = "$min dk",
                                selected = settings.emergencyDefaultMinutes == min,
                                onClick = { onUpdateSettings { it.copy(emergencyDefaultMinutes = min) } }
                            )
                        }
                    }

                    Text("Günlük acil durum hakkı", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2, 3, 5).forEach { count ->
                            HapEtiket(
                                text = "$count hak",
                                selected = settings.emergencyDailyLimit == count,
                                onClick = { onUpdateSettings { it.copy(emergencyDailyLimit = count) } }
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

        // Local Backup Section
        item {
            BolumBasligi("YEREL YEDEK", modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IkincilButon(
                    text = "Dışa Aktar",
                    icon = Icons.Outlined.ContentCopy,
                    accent = false,
                    onClick = {
                        val json = onExportJson()
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("FreeTime Backup JSON", json))
                        Toast.makeText(context, "Yerel JSON yedeği panoya kopyalandı", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                )
                IkincilButon(
                    text = "İçe Aktar",
                    icon = Icons.Outlined.FileUpload,
                    accent = false,
                    onClick = { showImportDialog = true },
                    modifier = Modifier.weight(1f)
                )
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

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = YuzeyKarti,
            shape = RoundedCornerShape(22.dp),
            title = { Text("JSON Yedeği Geri Yükle", color = MetinAna) },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    placeholder = { Text("{\"userGoals\": ...}", color = MetinSoluk) },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                AnaVurguButonu(
                    text = "Geri Yükle",
                    enabled = jsonInput.trim().startsWith("{"),
                    height = 42.dp,
                    onClick = {
                        val ok = onImportJson(jsonInput.trim())
                        Toast.makeText(
                            context,
                            if (ok) "Yedek geri yüklendi" else "Geçersiz JSON yedeği",
                            Toast.LENGTH_SHORT
                        ).show()
                        if (ok) showImportDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("İptal", color = MetinIkincil) }
            }
        )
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
