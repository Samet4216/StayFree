package com.freetime.app.arayuz.ekranlar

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.arayuz.bilesenler.AnaVurguButonu
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.HapEtiket
import com.freetime.app.arayuz.bilesenler.IkincilButon
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.tema.InceCerceve
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.OrmanCerceve
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.veri.SonraBakNotu
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.YukluUygulamaBilgisi
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun SonraBakEkrani(
    state: UygulamaDurumu,
    installedApps: List<YukluUygulamaBilgisi>,
    onBack: () -> Unit,
    onAddLaterNote: (SonraBakNotu) -> Unit,
    onMarkLaterNote: (String, Boolean?) -> Unit,
    onDeleteLaterNote: (String) -> Unit
) {
    val today = remember { LocalDate.now() }
    var selectedDate by remember { mutableStateOf(today) }
    var showAddDialog by remember { mutableStateOf(false) }

    val selectedIso = selectedDate.toString()
    val dayItems = remember(state.laterBox, selectedIso) {
        state.laterBox
            .filter { it.dateIso == selectedIso }
            .sortedByDescending { it.createdAtMillis }
    }
    val skippedCount = dayItems.count { it.neededLater == false }
    val reviewedCount = dayItems.count { it.neededLater != null }
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val canStepForward = selectedDate.isBefore(today)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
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
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(YuzeyKarti)
                            .border(0.7.dp, InceCerceve, CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri", tint = MetinAna)
                    }
                    Column {
                        Text("Sonra Bak", style = MaterialTheme.typography.headlineSmall, color = MetinAna)
                        Text("Dürtüyü park et, akşam 21:00'de incele", style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MetinIkincil)
                    }
                }
                IkincilButon(
                    text = "Park Et",
                    icon = Icons.Outlined.Add,
                    accent = true,
                    height = 38.dp,
                    onClick = { showAddDialog = true }
                )
            }
        }

        // Date Switcher (< Bugün >)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(YuzeyKarti)
                    .border(0.6.dp, InceCerceve, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { selectedDate = selectedDate.minusDays(1) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Önceki gün", tint = MetinAna)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = KullanimIstatistikYardimcisi.formatTurkishDateHeader(selectedDate, today),
                        style = MaterialTheme.typography.titleMedium,
                        color = MetinAna
                    )
                    Text(
                        text = "${dayItems.size} mesaj • Akşam 21:00 hatırlatması aktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = MetinSoluk
                    )
                }

                IconButton(
                    enabled = canStepForward,
                    onClick = { if (canStepForward) selectedDate = selectedDate.plusDays(1) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = "Sonraki gün",
                        tint = if (canStepForward) MetinAna else MetinSoluk.copy(alpha = 0.25f)
                    )
                }
            }
        }

        // Summary strip if there are items on selected day
        if (dayItems.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CamKart(cornerRadius = 16.dp, contentPadding = 12.dp, modifier = Modifier.weight(1f)) {
                        Text("PARK EDİLEN", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MetinSoluk)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("${dayItems.size} mesaj", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MetinAna)
                    }
                    CamKart(highlighted = skippedCount > 0, cornerRadius = 16.dp, contentPadding = 12.dp, modifier = Modifier.weight(1f)) {
                        Text("GEREK KALMADI", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MetinSoluk)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (reviewedCount > 0) "$skippedCount / $reviewedCount dürtü söndü" else "Akşam kontrol et",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = OrmanVurgu
                        )
                    }
                }
            }
        }

        if (dayItems.isEmpty()) {
            item {
                CamKart(contentPadding = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        IkonRozeti(icon = Icons.Outlined.Inbox, tint = OrmanVurgu, background = OrmanKapsayici, size = 44.dp)
                        Column {
                            Text(
                                text = if (selectedDate == today) "Bugün park edilmiş mesaj yok" else "Bu günde mesaj yok",
                                style = MaterialTheme.typography.titleMedium,
                                color = MetinAna
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Bir uygulamaya refleksle girmek yerine neye bakmak istediğini buraya yaz. Akşam 21:00'de bildirimle birlikte hepsini tek seferde kontrol edebilirsin.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MetinIkincil
                            )
                        }
                    }
                }
            }
        } else {
            item {
                CamKart(cornerRadius = 20.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                    dayItems.forEachIndexed { idx, note ->
                        val timeStr = Instant.ofEpochMilli(note.createdAtMillis)
                            .atZone(ZoneId.systemDefault())
                            .format(timeFmt)

                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(OrmanKapsayici)
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = note.appName?.ifBlank { "Genel" } ?: "Genel",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = OrmanVurgu
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MetinSoluk, modifier = Modifier.size(13.dp))
                                        Text(timeStr, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MetinIkincil)
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteLaterNote(note.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MetinSoluk, modifier = Modifier.size(18.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MetinAna
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HapEtiket(
                                    text = if (note.neededLater == false) "Gerek Kalmadı ✓" else "Gerek Kalmadı",
                                    selected = note.neededLater == false,
                                    onClick = { onMarkLaterNote(note.id, if (note.neededLater == false) null else false) },
                                    modifier = Modifier.weight(1f)
                                )
                                HapEtiket(
                                    text = if (note.neededLater == true) "Baktım ✓" else "Baktım",
                                    selected = note.neededLater == true,
                                    onClick = { onMarkLaterNote(note.id, if (note.neededLater == true) null else true) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (idx < dayItems.lastIndex) {
                            YumusakAyirici(modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddLaterNoteDialog(
            selectedDate = selectedDate,
            installedApps = installedApps,
            onDismiss = { showAddDialog = false },
            onSave = {
                onAddLaterNote(it)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddLaterNoteDialog(
    selectedDate: LocalDate,
    installedApps: List<YukluUygulamaBilgisi>,
    onDismiss: () -> Unit,
    onSave: (SonraBakNotu) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var pickedApp by remember { mutableStateOf<YukluUygulamaBilgisi?>(null) }

    val filteredApps = remember(installedApps, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) installedApps.take(25)
        else installedApps.filter { it.appName.lowercase().contains(q) }.take(25)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = YuzeyKarti,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Sonra Bak'a Park Et", color = MetinAna) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("Neye bakmak istiyordun? (Örn: YouTube'da X videosu)", color = MetinSoluk) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "İlgili uygulama: ${pickedApp?.appName ?: "Genel (isteğe bağlı)"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = OrmanVurgu
                )
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Uygulama ara...", color = MetinSoluk) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = MetinSoluk, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                    item {
                        val isGenel = pickedApp == null
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isGenel) OrmanKapsayici else YuzeyKartiYukseltilmis)
                                .clickable { pickedApp = null }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Genel (Uygulamasız)", fontSize = 13.sp, color = if (isGenel) OrmanVurgu else MetinAna)
                            if (isGenel) Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = OrmanVurgu, modifier = Modifier.size(16.dp))
                        }
                    }
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isSel = pickedApp?.packageName == app.packageName
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) OrmanKapsayici else YuzeyKarti)
                                .clickable { pickedApp = app }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.appName, fontSize = 13.sp, color = if (isSel) OrmanVurgu else MetinAna)
                            if (isSel) Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = OrmanVurgu, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            AnaVurguButonu(
                text = "Park Et",
                enabled = content.trim().isNotEmpty(),
                height = 42.dp,
                onClick = {
                    onSave(
                        SonraBakNotu(
                            dateIso = selectedDate.toString(),
                            appPackage = pickedApp?.packageName,
                            appName = pickedApp?.appName,
                            content = content.trim()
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
