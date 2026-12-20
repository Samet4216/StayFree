package com.freetime.app.arayuz.ekranlar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.animation.AnimatedVisibility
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
import com.freetime.app.arayuz.tema.OrmanCerceve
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
    onToggleShorts: (Boolean) -> Unit,
    onToggleReels: (Boolean) -> Unit,
    onToggleExplore: (Boolean) -> Unit,
    onToggleFbReels: (Boolean) -> Unit,
    onToggleSnapSpotlight: (Boolean) -> Unit,
    onToggleXForYou: (Boolean) -> Unit,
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
    var editingMode by remember { mutableStateOf<OzelMod?>(null) }
    var showAddWebDialog by remember { mutableStateOf(false) }
    var showAddGroupDialog by remember { mutableStateOf(false) }
    var editingGroup by remember { mutableStateOf<UygulamaGrubu?>(null) }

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
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(OrmanKapsayici)
                        .border(0.7.dp, OrmanCerceve, RoundedCornerShape(12.dp))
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

        // Expandable In-App Feed & Short-Video Blockers Card (all 6 platforms)
        item {
            var feedsExpanded by remember { mutableStateOf(false) }
            val activeFeedsCount = listOf(
                state.settings.youtubeShortsBlockEnabled,
                state.settings.instagramReelsBlockEnabled,
                state.settings.instagramExploreBlockEnabled,
                state.settings.facebookReelsBlockEnabled,
                state.settings.snapchatSpotlightBlockEnabled,
                state.settings.xForYouBlockEnabled
            ).count { it }

            CamKart(
                highlighted = activeFeedsCount > 0,
                cornerRadius = 18.dp,
                contentPadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { feedsExpanded = !feedsExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.SlowMotionVideo, contentDescription = null, tint = OrmanVurgu, modifier = Modifier.size(22.dp))
                        Column {
                            Text("Akış & Kısa Video Engelleri", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                            Text(
                                text = if (activeFeedsCount > 0) "$activeFeedsCount / 6 koruma aktif" else "Shorts, Reels, Spotlight, X Sana Özel",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = if (activeFeedsCount > 0) OrmanVurgu else MetinIkincil
                            )
                        }
                    }
                    Icon(
                        imageVector = if (feedsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = MetinIkincil
                    )
                }

                AnimatedVisibility(visible = feedsExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        YumusakAyirici()
                        FeedRuleRow("YouTube Shorts", "Normal videolar açık, Shorts engelli", state.settings.youtubeShortsBlockEnabled, onToggleShorts)
                        YumusakAyirici()
                        FeedRuleRow("Instagram Reels", "Reels akışına girince geri çıkar", state.settings.instagramReelsBlockEnabled, onToggleReels)
                        YumusakAyirici()
                        FeedRuleRow("Instagram Keşfet", "Keşfet akışını engelle", state.settings.instagramExploreBlockEnabled, onToggleExplore)
                        YumusakAyirici()
                        FeedRuleRow("Facebook Reels", "Facebook kısa video akışını engelle", state.settings.facebookReelsBlockEnabled, onToggleFbReels)
                        YumusakAyirici()
                        FeedRuleRow("Snapchat Spotlight", "Spotlight akışını otomatik engelle", state.settings.snapchatSpotlightBlockEnabled, onToggleSnapSpotlight)
                        YumusakAyirici()
                        FeedRuleRow("X (Twitter) \"Sana Özel\"", "Algoritmik Sana Özel akışını engelle", state.settings.xForYouBlockEnabled, onToggleXForYou)
                    }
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
                                .clickable { editingMode = mode }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.name, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, color = MetinAna)
                                val hasApps = mode.packageNames.isNotEmpty()
                                val sub = buildString {
                                    if (hasApps) append("${mode.packageNames.size} uygulama seçili")
                                    else append("Uygulama seçmek için dokun")
                                    if (mode.scheduleEnabled) {
                                        append(" • ${KuralDegerlendirici.formatMinute(mode.scheduleStartMinute)}-${KuralDegerlendirici.formatMinute(mode.scheduleEndMinute)}")
                                    }
                                }
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 12.sp,
                                    color = if (hasApps) MetinIkincil else OrmanVurgu
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                YesilAnahtar(checked = mode.active, onCheckedChange = { onToggleMode(mode.id, it) })
                                IconButton(onClick = { editingMode = mode }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", tint = MetinIkincil, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteMode(mode.id) }, modifier = Modifier.size(34.dp)) {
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
                                            KuralModu.ALLOWED_WINDOWS -> "Ödül Penceresi (${rule.allowedWindows.size} aralık)"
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
                                    .clickable { editingGroup = group }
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    YesilAnahtar(checked = group.enabled, onCheckedChange = { onToggleGroup(group.id, it) })
                                    IconButton(onClick = { editingGroup = group }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", tint = MetinIkincil, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteGroup(group.id) }, modifier = Modifier.size(34.dp)) {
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

    if (showAddModeDialog || editingMode != null) {
        AddCustomModeDialog(
            existing = editingMode,
            installedApps = installedApps,
            onDismiss = {
                showAddModeDialog = false
                editingMode = null
            },
            onSave = {
                onAddMode(it)
                showAddModeDialog = false
                editingMode = null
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

    if (showAddGroupDialog || editingGroup != null) {
        AddAppGroupDialog(
            existing = editingGroup,
            installedApps = installedApps,
            onDismiss = {
                showAddGroupDialog = false
                editingGroup = null
            },
            onSave = {
                onAddGroup(it)
                showAddGroupDialog = false
                editingGroup = null
            }
        )
    }
}

@Composable
private fun AddCustomModeDialog(
    existing: OzelMod?,
    installedApps: List<YukluUygulamaBilgisi>,
    onDismiss: () -> Unit,
    onSave: (OzelMod) -> Unit
) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var searchQuery by remember { mutableStateOf("") }
    var scheduleEnabled by remember(existing?.id) { mutableStateOf(existing?.scheduleEnabled ?: false) }
    val selectedPackages = remember(existing?.id) {
        mutableStateListOf<String>().apply {
            if (existing != null) addAll(existing.packageNames)
        }
    }
    val filteredApps = remember(installedApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) installedApps
        else installedApps.filter { it.appName.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        shape = RoundedCornerShape(22.dp),
        title = { Text(if (existing == null) "Yeni Mod Oluştur" else "Modu Düzenle", color = MetinAna) },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saat aralığı (23:00-07:00)", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                    YesilAnahtar(checked = scheduleEnabled, onCheckedChange = { scheduleEnabled = it })
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Uygulama ara...", color = MetinSoluk) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = MetinSoluk, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Engellenecek uygulamalar (${selectedPackages.size} seçili):",
                    style = MaterialTheme.typography.labelLarge,
                    color = MetinIkincil
                )
                LazyColumn(modifier = Modifier.heightIn(max = 210.dp)) {
                    items(filteredApps, key = { it.packageName }) { app ->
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
                text = if (existing == null) "Oluştur" else "Kaydet",
                enabled = name.isNotBlank() && selectedPackages.isNotEmpty(),
                height = 42.dp,
                onClick = {
                    val saved = if (existing != null) {
                        existing.copy(
                            name = name.trim(),
                            packageNames = selectedPackages.toList(),
                            scheduleEnabled = scheduleEnabled
                        )
                    } else {
                        OzelMod(
                            name = name.trim(),
                            packageNames = selectedPackages.toList(),
                            scheduleEnabled = scheduleEnabled,
                            active = true
                        )
                    }
                    onSave(saved)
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
    existing: UygulamaGrubu?,
    installedApps: List<YukluUygulamaBilgisi>,
    onDismiss: () -> Unit,
    onSave: (UygulamaGrubu) -> Unit
) {
    var groupName by remember(existing?.id) { mutableStateOf(existing?.name ?: "Sosyal Medya") }
    var dailyLimit by remember(existing?.id) { mutableStateOf((existing?.dailyLimitMinutes ?: 45).toString()) }
    var searchQuery by remember { mutableStateOf("") }
    val selectedPackages = remember(existing?.id) {
        mutableStateListOf<String>().apply {
            if (existing != null) addAll(existing.packageNames)
        }
    }
    val filteredApps = remember(installedApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) installedApps
        else installedApps.filter { it.appName.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        shape = RoundedCornerShape(22.dp),
        title = { Text(if (existing == null) "Uygulama Grubu" else "Grubu Düzenle", color = MetinAna) },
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
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Uygulama ara...", color = MetinSoluk) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = MetinSoluk, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.heightIn(max = 190.dp)) {
                    items(filteredApps, key = { it.packageName }) { app ->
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
                text = if (existing == null) "Oluştur" else "Kaydet",
                enabled = groupName.isNotBlank() && selectedPackages.isNotEmpty(),
                height = 42.dp,
                onClick = {
                    val limit = dailyLimit.toIntOrNull()?.coerceAtLeast(1) ?: 45
                    val saved = if (existing != null) {
                        existing.copy(
                            name = groupName.trim(),
                            packageNames = selectedPackages.toList(),
                            dailyLimitMinutes = limit
                        )
                    } else {
                        UygulamaGrubu(
                            name = groupName.trim(),
                            packageNames = selectedPackages.toList(),
                            mode = KuralModu.DAILY_LIMIT,
                            dailyLimitMinutes = limit
                        )
                    }
                    onSave(saved)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = MetinIkincil) }
        }
    )
}

@Composable
private fun FeedRuleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontSize = 14.sp, color = MetinAna)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
        }
        YesilAnahtar(checked = checked, onCheckedChange = onCheckedChange)
    }
}
