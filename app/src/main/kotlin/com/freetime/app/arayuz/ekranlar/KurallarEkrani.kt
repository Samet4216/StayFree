package com.freetime.app.arayuz.ekranlar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.veri.UygulamaGrubu
import com.freetime.app.veri.EngelKurali
import com.freetime.app.veri.OzelMod
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.YukluUygulamaBilgisi
import com.freetime.app.veri.KuralDegerlendirici
import com.freetime.app.veri.KuralModu
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.arayuz.bilesenler.YesilAnahtar
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.HapEtiket
import com.freetime.app.arayuz.bilesenler.AnaVurguButonu
import com.freetime.app.arayuz.bilesenler.BolumBasligi
import com.freetime.app.arayuz.bilesenler.ParcaliSecici
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.tema.Zumrut
import com.freetime.app.arayuz.tema.ZumrutUstuYazi
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil

@Composable
fun KurallarEkrani(
    state: UygulamaDurumu,
    installedApps: List<YukluUygulamaBilgisi>,
    onOpenDrawer: () -> Unit,
    onToggleIncognito: (Boolean) -> Unit,
    onAddMode: (OzelMod) -> Unit,
    onToggleMode: (String, Boolean) -> Unit,
    onDeleteMode: (String) -> Unit,
    onAddRule: (EngelKurali) -> Unit,
    onToggleRule: (String, Boolean) -> Unit,
    onDeleteRule: (String) -> Unit,
    onAddGroup: (UygulamaGrubu) -> Unit,
    onToggleGroup: (String, Boolean) -> Unit,
    onDeleteGroup: (String) -> Unit
) {
    var activeSegment by remember { mutableIntStateOf(0) } // 0=Modlar, 1=Siteler, 2=Gruplar
    var showAddModeDialog by remember { mutableStateOf(false) }
    var showAddWebDialog by remember { mutableStateOf(false) }
    var showAddGroupDialog by remember { mutableStateOf(false) }

    val webRules = state.rules.filter { it.targetType == KuralHedefTuru.WEBSITE || it.targetType == KuralHedefTuru.KEYWORD }
    val appRules = state.rules.filter { it.targetType == KuralHedefTuru.APP }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Minimal Consistent Header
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
                    Text("Kurallar", style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                }

                IconButton(
                    onClick = {
                        when (activeSegment) {
                            0 -> showAddModeDialog = true
                            1 -> showAddWebDialog = true
                            else -> showAddGroupDialog = true
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OrmanKapsayici)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Ekle", tint = OrmanVurgu, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Clean Featured Chrome Incognito Switch Row
        item {
            CamKart(
                highlighted = false,
                cornerRadius = 18.dp,
                contentPadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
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
                        Icon(Icons.Outlined.PrivacyTip, contentDescription = null, tint = OrmanVurgu, modifier = Modifier.size(22.dp))
                        Column {
                            Text("Chrome Gizli Sekme Engeli", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                            Text("Otomatik kapat • Acil durum yok", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                        }
                    }
                    YesilAnahtar(
                        checked = state.settings.incognitoBlockEnabled,
                        onCheckedChange = onToggleIncognito
                    )
                }
            }
        }

        // Clean Segmented Switcher (eliminates multi-section visual clutter!)
        item {
            ParcaliSecici(
                options = listOf("Modlar", "Siteler", "Gruplar"),
                selectedIndex = activeSegment,
                onSelect = { activeSegment = it }
            )
        }

        // Segment 0: Custom Modes + Active App Rules
        if (activeSegment == 0) {
            item {
                CamKart(cornerRadius = 18.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                    state.modes.forEachIndexed { idx, mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.name, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                                val sub = buildString {
                                    if (mode.packageNames.isNotEmpty()) append("${mode.packageNames.size} uygulama")
                                    else append(mode.description.ifBlank { "Uygulama seçilmedi" })
                                    if (mode.scheduleEnabled) {
                                        append(" • ${KuralDegerlendirici.formatMinute(mode.scheduleStartMinute)}-${KuralDegerlendirici.formatMinute(mode.scheduleEndMinute)}")
                                    }
                                }
                                Text(sub, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                YesilAnahtar(checked = mode.active, onCheckedChange = { onToggleMode(mode.id, it) })
                                IconButton(onClick = { onDeleteMode(mode.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        if (idx < state.modes.lastIndex) {
                            YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }

            if (appRules.isNotEmpty()) {
                item {
                    BolumBasligi("AKTİF UYGULAMA KURALLARI (${appRules.size})", modifier = Modifier.padding(start = 4.dp, top = 4.dp))
                }
                item {
                    CamKart(cornerRadius = 18.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                        appRules.forEachIndexed { idx, rule ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rule.displayName, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                                    Text(
                                        text = when (rule.mode) {
                                            KuralModu.FULL_BLOCK -> "Tam engel"
                                            KuralModu.DAILY_LIMIT -> "Günlük ${rule.dailyLimitMinutes} dk"
                                            KuralModu.SESSION_LIMIT -> "Oturum max ${rule.sessionLimitMinutes} dk"
                                            KuralModu.SCHEDULE -> "${KuralDegerlendirici.formatMinute(rule.scheduleStartMinute)} - ${KuralDegerlendirici.formatMinute(rule.scheduleEndMinute)}"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 12.sp,
                                        color = MetinIkincil
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    YesilAnahtar(checked = rule.enabled, onCheckedChange = { onToggleRule(rule.id, it) })
                                    IconButton(onClick = { onDeleteRule(rule.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            if (idx < appRules.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Segment 1: Chrome Websites & Keywords
        if (activeSegment == 1) {
            if (webRules.isEmpty()) {
                item {
                    CamKart(contentPadding = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Yasaklı site (örn. x.com) veya arama kelimesi eklemek için sağ üstteki '+' butonuna dokun.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinIkincil
                        )
                    }
                }
            } else {
                item {
                    CamKart(cornerRadius = 18.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                        webRules.forEachIndexed { idx, rule ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rule.displayName, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                                    Text(
                                        text = if (rule.targetType == KuralHedefTuru.KEYWORD) "Kelime engeli" else "Site engeli",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 12.sp,
                                        color = MetinIkincil
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    YesilAnahtar(checked = rule.enabled, onCheckedChange = { onToggleRule(rule.id, it) })
                                    IconButton(onClick = { onDeleteRule(rule.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            if (idx < webRules.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Segment 2: App Groups
        if (activeSegment == 2) {
            if (state.groups.isEmpty()) {
                item {
                    CamKart(contentPadding = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Birden fazla uygulamaya ortak günlük süre limiti koymak için sağ üstteki '+' ile grup oluştur.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MetinIkincil
                        )
                    }
                }
            } else {
                item {
                    CamKart(cornerRadius = 18.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                        state.groups.forEachIndexed { idx, group ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(group.name, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                                    Text(
                                        text = "${group.packageNames.size} uygulama • Ortak ${group.dailyLimitMinutes} dk/gün",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 12.sp,
                                        color = MetinIkincil
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    YesilAnahtar(checked = group.enabled, onCheckedChange = { onToggleGroup(group.id, it) })
                                    IconButton(onClick = { onDeleteGroup(group.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            if (idx < state.groups.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddModeDialog) {
        AddCustomModeDialog(
            installedApps = installedApps,
            onDismiss = { showAddModeDialog = false },
            onSave = {
                onAddMode(it)
                showAddModeDialog = false
            }
        )
    }

    if (showAddWebDialog) {
        AddWebRuleDialog(
            onDismiss = { showAddWebDialog = false },
            onSave = {
                onAddRule(it)
                showAddWebDialog = false
            }
        )
    }

    if (showAddGroupDialog) {
        AddAppGroupDialog(
            installedApps = installedApps,
            onDismiss = { showAddGroupDialog = false },
            onSave = {
                onAddGroup(it)
                showAddGroupDialog = false
            }
        )
    }
}

@Composable
private fun AddCustomModeDialog(
    installedApps: List<YukluUygulamaBilgisi>,
    onDismiss: () -> Unit,
    onSave: (OzelMod) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val selectedPackages = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Yeni Mod Oluştur", color = MetinAna) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Örn: Ders Modu", color = MetinSoluk) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Engellenecek uygulamalar:", style = MaterialTheme.typography.labelLarge, color = MetinIkincil)
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        val checked = selectedPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedPackages.remove(app.packageName)
                                    else selectedPackages.add(app.packageName)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) selectedPackages.add(app.packageName)
                                    else selectedPackages.remove(app.packageName)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Zumrut, checkmarkColor = ZumrutUstuYazi)
                            )
                            Text(app.appName, style = MaterialTheme.typography.bodyMedium, color = MetinAna)
                        }
                    }
                }
            }
        },
        confirmButton = {
            AnaVurguButonu(
                text = "Oluştur",
                enabled = name.isNotBlank() && selectedPackages.isNotEmpty(),
                height = 42.dp,
                onClick = {
                    onSave(OzelMod(name = name.trim(), packageNames = selectedPackages.toList(), active = true))
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = MetinIkincil) }
        }
    )
}

@Composable
private fun AddWebRuleDialog(
    onDismiss: () -> Unit,
    onSave: (EngelKurali) -> Unit
) {
    var target by remember { mutableStateOf("") }
    var isKeyword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Chrome Site / Kelime Ekle", color = MetinAna) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HapEtiket("Site", selected = !isKeyword, onClick = { isKeyword = false })
                    HapEtiket("Kelime", selected = isKeyword, onClick = { isKeyword = true })
                }
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    placeholder = { Text(if (isKeyword) "Örn: shorts, kumar" else "Örn: x.com, reddit.com", color = MetinSoluk) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            AnaVurguButonu(
                text = "Kaydet",
                enabled = target.trim().isNotEmpty(),
                height = 42.dp,
                onClick = {
                    val clean = target.trim().lowercase()
                        .removePrefix("https://")
                        .removePrefix("http://")
                        .removePrefix("www.")
                    onSave(
                        EngelKurali(
                            targetType = if (isKeyword) KuralHedefTuru.KEYWORD else KuralHedefTuru.WEBSITE,
                            targetValue = clean,
                            displayName = clean,
                            mode = KuralModu.FULL_BLOCK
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
private fun AddAppGroupDialog(
    installedApps: List<YukluUygulamaBilgisi>,
    onDismiss: () -> Unit,
    onSave: (UygulamaGrubu) -> Unit
) {
    var groupName by remember { mutableStateOf("Sosyal Medya") }
    var dailyLimit by remember { mutableStateOf("45") }
    val selectedPackages = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Uygulama Grubu", color = MetinAna) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Grup Adı") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dailyLimit,
                    onValueChange = { dailyLimit = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Ortak Günlük Limit (dk)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        val checked = selectedPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedPackages.remove(app.packageName)
                                    else selectedPackages.add(app.packageName)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) selectedPackages.add(app.packageName)
                                    else selectedPackages.remove(app.packageName)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Zumrut, checkmarkColor = ZumrutUstuYazi)
                            )
                            Text(app.appName, style = MaterialTheme.typography.bodyMedium, color = MetinAna)
                        }
                    }
                }
            }
        },
        confirmButton = {
            AnaVurguButonu(
                text = "Oluştur",
                enabled = groupName.isNotBlank() && selectedPackages.isNotEmpty(),
                height = 42.dp,
                onClick = {
                    onSave(
                        UygulamaGrubu(
                            name = groupName.trim(),
                            packageNames = selectedPackages.toList(),
                            mode = KuralModu.DAILY_LIMIT,
                            dailyLimitMinutes = dailyLimit.toIntOrNull()?.coerceAtLeast(1) ?: 45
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
