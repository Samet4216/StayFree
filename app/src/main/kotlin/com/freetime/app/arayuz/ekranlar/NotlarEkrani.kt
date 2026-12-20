package com.freetime.app.arayuz.ekranlar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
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
import com.freetime.app.veri.GunlukNot
import com.freetime.app.veri.UygulamaDurumu
import com.freetime.app.veri.KullanimIstatistikYardimcisi
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.IkonRozeti
import com.freetime.app.arayuz.bilesenler.IkincilButon
import com.freetime.app.arayuz.bilesenler.AnaVurguButonu
import com.freetime.app.arayuz.bilesenler.YumusakAyirici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.InceCerceve
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun NotlarEkrani(
    state: UygulamaDurumu,
    onBack: () -> Unit,
    onAddNote: (GunlukNot) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val today = remember { LocalDate.now() }
    var showAddDialog by remember { mutableStateOf(false) }

    val groupedByDate = remember(state.notes) {
        state.notes
            .sortedByDescending { it.createdAtMillis }
            .groupBy { it.dateIso }
            .toList()
            .sortedByDescending { it.first }
    }

    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                        Text("Notlarım", style = MaterialTheme.typography.headlineMedium, color = MetinAna)
                        Text("Günlere göre kendine hatırlatıcılar", style = MaterialTheme.typography.bodyMedium, color = MetinIkincil)
                    }
                }
                IkincilButon(
                    text = "Not Yaz",
                    icon = Icons.Outlined.Add,
                    accent = true,
                    height = 38.dp,
                    onClick = { showAddDialog = true }
                )
            }
        }

        if (groupedByDate.isEmpty()) {
            item {
                CamKart(contentPadding = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        IkonRozeti(icon = Icons.Outlined.EditNote, tint = OrmanVurgu, background = OrmanKapsayici, size = 44.dp)
                        Column {
                            Text("Henüz not eklemedin", style = MaterialTheme.typography.titleMedium, color = MetinAna)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Özet ekranında çok baktığın bir uygulamanın üstüne dokunup 'Bugüne Not Ekle' diyebilir veya sağ üstten hemen not yazabilirsin.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MetinIkincil
                            )
                        }
                    }
                }
            }
        } else {
            groupedByDate.forEach { (dateIso, dayNotes) ->
                val dateLabel = runCatching {
                    KullanimIstatistikYardimcisi.formatTurkishDateHeader(LocalDate.parse(dateIso), today)
                }.getOrDefault(dateIso)

                item(key = "header_$dateIso") {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = OrmanVurgu,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                item(key = "card_$dateIso") {
                    CamKart(cornerRadius = 22.dp, contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
                        dayNotes.forEachIndexed { idx, note ->
                            val timeStr = Instant.ofEpochMilli(note.createdAtMillis)
                                .atZone(ZoneId.systemDefault())
                                .format(timeFmt)

                            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(OrmanKapsayici)
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = (note.appName ?: "Genel Not") + "  •  $timeStr",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = OrmanVurgu
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteNote(note.id) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = "Sil",
                                            tint = MetinSoluk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MetinAna
                                )
                            }
                            if (idx < dayNotes.lastIndex) {
                                YumusakAyirici(modifier = Modifier.padding(horizontal = 18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = YuzeyKarti,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Bugüne Hatırlatıcı Not", color = MetinAna) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("Kendine neyi hatırlatmak istiyorsun?", color = MetinSoluk) },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                AnaVurguButonu(
                    text = "Kaydet",
                    enabled = noteText.trim().isNotEmpty(),
                    height = 42.dp,
                    onClick = {
                        onAddNote(
                            GunlukNot(
                                dateIso = LocalDate.now().toString(),
                                content = noteText.trim()
                            )
                        )
                        showAddDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("İptal", color = MetinIkincil) }
            }
        )
    }
}
