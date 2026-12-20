package com.freetime.app.veri

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class YedekSonucu(
    val success: Boolean,
    val displayPath: String,
    val fileName: String,
    val errorMessage: String? = null
)

object YedeklemeYardimcisi {

    private const val FOLDER_NAME = "StayFree"
    private const val START_TAG = "<script id=\"stayfree-backup-json\" type=\"application/json\">"
    private const val END_TAG = "</script>"

    /**
     * Automatically packages today's colored, grouped HTML report + restore data into
     * Download/StayFree/StayFree_YYYY-MM-DD.html once per day when enabled.
     */
    fun runDailyAutoPackageIfNeeded(context: Context, repo: VeriDeposu) {
        val state = repo.currentState
        if (!state.settings.autoDailyBackupEnabled) return
        val todayIso = LocalDate.now().toString()
        if (state.settings.lastDailyBackupIso == todayIso) return

        val result = saveDailyPackageToDownloads(context, repo)
        if (result.success) {
            repo.updateSettings { it.copy(lastDailyBackupIso = todayIso) }
        }
    }

    /**
     * Generates and saves the colored, grouped HTML daily package into Download/StayFree/.
     */
    fun saveDailyPackageToDownloads(context: Context, repo: VeriDeposu): YedekSonucu {
        val today = LocalDate.now()
        val todayIso = today.toString()
        val fileName = "StayFree_$todayIso.html"

        val state = repo.currentState
        val rawJson = repo.exportJson()
        val todayUsage = runCatching {
            KullanimIstatistikYardimcisi.getUsageReportForRange(context, today, today)
        }.getOrNull()

        val html = buildColoredHtmlPackage(
            todayIso = todayIso,
            state = state,
            todayReport = todayUsage,
            rawJson = rawJson
        )

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveViaMediaStore(context, fileName, html)
            } else {
                saveLegacyFile(context, fileName, html)
            }
        } catch (e: Exception) {
            YedekSonucu(
                success = false,
                displayPath = "Download/$FOLDER_NAME/$fileName",
                fileName = fileName,
                errorMessage = e.localizedMessage ?: "Kaydetme hatası"
            )
        }
    }

    private fun saveViaMediaStore(context: Context, fileName: String, htmlContent: String): YedekSonucu {
        val resolver = context.contentResolver
        val relativePath = "${Environment.DIRECTORY_DOWNLOADS}/$FOLDER_NAME/"
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI

        // Overwrite today's existing package if our app already created it
        val existingUri: Uri? = resolver.query(
            collection,
            arrayOf(MediaStore.Downloads._ID),
            "${MediaStore.Downloads.DISPLAY_NAME} = ? AND ${MediaStore.Downloads.RELATIVE_PATH} = ?",
            arrayOf(fileName, relativePath),
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(0)
                ContentUris.withAppendedId(collection, id)
            } else null
        }

        val targetUri: Uri = existingUri ?: run {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "text/html")
                put(MediaStore.Downloads.RELATIVE_PATH, relativePath)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            resolver.insert(collection, values)
                ?: throw IllegalStateException("MediaStore dosyası oluşturulamadı")
        }

        resolver.openOutputStream(targetUri, "wt")?.use { out ->
            out.write(htmlContent.toByteArray(Charsets.UTF_8))
        } ?: throw IllegalStateException("Dosya yazılamadı")

        if (existingUri == null) {
            val doneValues = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(targetUri, doneValues, null, null)
        }

        return YedekSonucu(
            success = true,
            displayPath = "Download/$FOLDER_NAME/$fileName",
            fileName = fileName
        )
    }

    @Suppress("DEPRECATION")
    private fun saveLegacyFile(context: Context, fileName: String, htmlContent: String): YedekSonucu {
        val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val publicDir = File(downloads, FOLDER_NAME)
        val writtenPublic = runCatching {
            if (publicDir.exists() || publicDir.mkdirs()) {
                File(publicDir, fileName).writeText(htmlContent, Charsets.UTF_8)
                true
            } else false
        }.getOrDefault(false)

        if (writtenPublic) {
            return YedekSonucu(
                success = true,
                displayPath = "Download/$FOLDER_NAME/$fileName",
                fileName = fileName
            )
        }

        val fallbackDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), FOLDER_NAME).apply { mkdirs() }
        val fallbackFile = File(fallbackDir, fileName)
        fallbackFile.writeText(htmlContent, Charsets.UTF_8)
        return YedekSonucu(
            success = true,
            displayPath = fallbackFile.absolutePath,
            fileName = fileName
        )
    }

    /**
     * Extracts restoreable JSON from either a colored StayFree HTML package or a raw JSON file.
     */
    fun extractJsonFromBackup(rawContent: String): String {
        val trimmed = rawContent.trim()
        if (trimmed.startsWith("{")) return trimmed
        val startIdx = trimmed.indexOf(START_TAG)
        if (startIdx >= 0) {
            val jsonStart = startIdx + START_TAG.length
            val endIdx = trimmed.indexOf(END_TAG, jsonStart)
            if (endIdx > jsonStart) {
                return trimmed.substring(jsonStart, endIdx)
                    .replace("<\\/script>", "</script>")
                    .trim()
            }
        }
        return trimmed
    }

    private fun buildColoredHtmlPackage(
        todayIso: String,
        state: UygulamaDurumu,
        todayReport: AralikKullanimRaporu?,
        rawJson: String
    ): String {
        val isSafe = state.settings.theme == UygulamaTemasi.SAFE
        val bg = if (isSafe) "#FFF5F8" else "#050A07"
        val cardBg = if (isSafe) "#FFFFFF" else "#0C1510"
        val border = if (isSafe) "#F3CADB" else "#1A3826"
        val textMain = if (isSafe) "#2D1622" else "#E7F5EC"
        val textSub = if (isSafe) "#7B5466" else "#80A08D"
        val accent = if (isSafe) "#D94B7C" else "#00E676"
        val accentSoft = if (isSafe) "#FDE2EC" else "#0B2917"

        val zone = ZoneId.systemDefault()
        val timeFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        val nowFormatted = Instant.now().atZone(zone).format(timeFmt)

        val todayTotalMin = ((todayReport?.totalMillis ?: 0L) / 60_000L).toInt()
        val todayEvents = state.events.filter {
            Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate().toString() == todayIso
        }
        val resistedCount = todayEvents.count { it.actionTaken == EngelAksiyonu.EXITED }
        val emergencyCount = todayEvents.count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED }
        val activeRulesCount = state.rules.count { it.enabled }

        val safeEmbeddedJson = rawJson.replace(Regex("</script>", RegexOption.IGNORE_CASE), "<\\/script>")

        val sb = StringBuilder(8192)
        sb.append(
            """
            <!DOCTYPE html>
            <html lang="tr">
            <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>StayFree Günlük Paketi — $todayIso</title>
            <style>
              * { box-sizing: border-box; }
              body { margin: 0; padding: 20px 14px 48px; background: $bg; color: $textMain; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; line-height: 1.5; }
              .wrap { max-width: 780px; margin: 0 auto; }
              .hero { background: $cardBg; border: 1px solid $border; border-left: 4px solid $accent; border-radius: 18px; padding: 20px; margin-bottom: 18px; }
              .hero h1 { margin: 0 0 4px; font-size: 22px; color: $accent; }
              .hero p { margin: 0; font-size: 13px; color: $textSub; }
              .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 10px; margin-bottom: 18px; }
              .kpi { background: $cardBg; border: 1px solid $border; border-radius: 14px; padding: 14px; }
              .kpi .lbl { font-size: 11px; text-transform: uppercase; letter-spacing: .8px; color: $textSub; }
              .kpi .val { font-size: 20px; font-weight: 700; margin-top: 4px; }
              .sec { background: $cardBg; border: 1px solid $border; border-radius: 16px; padding: 16px; margin-bottom: 16px; }
              .sec h2 { margin: 0 0 12px; font-size: 15px; display: flex; align-items: center; gap: 8px; }
              .dot { width: 10px; height: 10px; border-radius: 50%; display: inline-block; }
              .row { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-bottom: 1px solid $border; gap: 10px; }
              .row:last-child { border-bottom: none; }
              .sub { font-size: 12px; color: $textSub; }
              .badge { font-size: 11px; font-weight: 600; padding: 3px 9px; border-radius: 999px; white-space: nowrap; }
              .b-green { background: rgba(34,197,94,.16); color: #22C55E; }
              .b-red { background: rgba(239,68,68,.16); color: #EF4444; }
              .b-amber { background: rgba(245,158,11,.16); color: #F59E0B; }
              .b-purple { background: rgba(168,85,247,.16); color: #A855F7; }
              .b-pink { background: $accentSoft; color: $accent; }
              .note-box { background: $bg; border: 1px solid $border; border-radius: 12px; padding: 10px 12px; margin-bottom: 8px; }
              .footer { text-align: center; font-size: 12px; color: $textSub; margin-top: 20px; }
            </style>
            </head>
            <body>
            <div class="wrap">
              <div class="hero">
                <h1>StayFree • Günlük Veri Paketi ($todayIso)</h1>
                <p>Oluşturulma: $nowFormatted • %100 Çevrimdışı Yerel Arşiv • Bu dosyayı Ayarlar &gt; Paketten Geri Yükle ile geri yükleyebilirsin.</p>
              </div>

              <div class="grid">
                <div class="kpi"><div class="lbl">Bugün Ekran</div><div class="val" style="color:$accent">${fmtMin(todayTotalMin)}</div></div>
                <div class="kpi"><div class="lbl">Günlük Hedef</div><div class="val">${fmtMin(state.userGoals.dailyScreenGoalMinutes)}</div></div>
                <div class="kpi"><div class="lbl">Aktif Kurallar</div><div class="val" style="color:#A855F7">$activeRulesCount</div></div>
                <div class="kpi"><div class="lbl">Direnilen Dürtü</div><div class="val" style="color:#22C55E">$resistedCount</div></div>
                <div class="kpi"><div class="lbl">Acil Durum</div><div class="val" style="color:#F59E0B">$emergencyCount</div></div>
                <div class="kpi"><div class="lbl">Kayıtlı Not</div><div class="val">${state.notes.size}</div></div>
              </div>
            """.trimIndent()
        )

        // Group 1: Today's App Usage
        sb.append("<div class=\"sec\"><h2><span class=\"dot\" style=\"background:$accent\"></span>Bugünkü Ekran Süresi (Uygulamalar)</h2>")
        val topApps = todayReport?.apps?.take(12).orEmpty()
        if (topApps.isEmpty()) {
            sb.append("<div class=\"sub\">Bugün için uygulama kullanım verisi bulunamadı.</div>")
        } else {
            topApps.forEach { app ->
                val mins = (app.totalMillis / 60_000L).toInt()
                sb.append("<div class=\"row\"><div><strong>${esc(app.appName)}</strong><div class=\"sub\">${esc(app.packageName)}</div></div><span class=\"badge b-pink\">${fmtMin(mins)}</span></div>")
            }
        }
        sb.append("</div>")

        // Group 2: Rules & Modes
        sb.append("<div class=\"sec\"><h2><span class=\"dot\" style=\"background:#A855F7\"></span>Kurallar, Modlar ve Akış Korumaları</h2>")
        val feedFlags = listOf(
            "Chrome Gizli Sekme" to state.settings.incognitoBlockEnabled,
            "YouTube Shorts" to state.settings.youtubeShortsBlockEnabled,
            "Instagram Reels" to state.settings.instagramReelsBlockEnabled,
            "Instagram Keşfet" to state.settings.instagramExploreBlockEnabled,
            "Facebook Reels" to state.settings.facebookReelsBlockEnabled,
            "Snapchat Spotlight" to state.settings.snapchatSpotlightBlockEnabled,
            "X Sana Özel" to state.settings.xForYouBlockEnabled
        )
        sb.append("<div class=\"row\"><div><strong>Yerleşik Korumalar</strong><div class=\"sub\">${feedFlags.filter { it.second }.joinToString(", ") { it.first }.ifBlank { "Kapalı" }}</div></div><span class=\"badge b-purple\">${feedFlags.count { it.second }} / ${feedFlags.size}</span></div>")
        state.rules.forEach { r ->
            val modeBadge = when (r.mode) {
                KuralModu.FULL_BLOCK -> "<span class=\"badge b-red\">Tam Engel</span>"
                KuralModu.DAILY_LIMIT -> "<span class=\"badge b-amber\">${r.dailyLimitMinutes} dk/gün</span>"
                KuralModu.SESSION_LIMIT -> "<span class=\"badge b-amber\">${r.sessionLimitMinutes} dk oturum</span>"
                KuralModu.SCHEDULE -> "<span class=\"badge b-purple\">${KuralDegerlendirici.formatMinute(r.scheduleStartMinute)}-${KuralDegerlendirici.formatMinute(r.scheduleEndMinute)}</span>"
                KuralModu.ALLOWED_WINDOWS -> {
                    val wins = r.allowedWindows.joinToString(", ") {
                        "${KuralDegerlendirici.formatMinute(it.startMinute)}-${KuralDegerlendirici.formatMinute(it.endMinute)}"
                    }
                    "<span class=\"badge b-green\">Ödül Penceresi: ${esc(wins)}</span>"
                }
            }
            val statusTxt = if (r.enabled) "Aktif" else "Pasif"
            sb.append("<div class=\"row\"><div><strong>${esc(r.displayName)}</strong><div class=\"sub\">${r.targetType.name} • $statusTxt</div></div>$modeBadge</div>")
        }
        sb.append("</div>")

        // Group 3: Impulse & Emergency Events
        sb.append("<div class=\"sec\"><h2><span class=\"dot\" style=\"background:#F59E0B\"></span>Dürtü &amp; Acil Durum Geçmişi (Son 30 Kayıt)</h2>")
        if (state.events.isEmpty()) {
            sb.append("<div class=\"sub\">Henüz engel olayı kaydedilmedi.</div>")
        } else {
            state.events.take(30).forEach { ev ->
                val ts = Instant.ofEpochMilli(ev.timestampMillis).atZone(zone).format(timeFmt)
                val badge = if (ev.actionTaken == EngelAksiyonu.EXITED) {
                    "<span class=\"badge b-green\">Direnildi</span>"
                } else {
                    "<span class=\"badge b-red\">Acil Durum (${ev.emergencyDurationMinutes} dk)</span>"
                }
                val reasonLine = if (ev.emergencyReason.isNotBlank()) " • Bahane: \"${esc(ev.emergencyReason)}\"" else ""
                sb.append("<div class=\"row\"><div><strong>${esc(ev.displayName)}</strong><div class=\"sub\">$ts$reasonLine</div></div>$badge</div>")
            }
        }
        sb.append("</div>")

        // Group 4: Daily Quests
        sb.append("<div class=\"sec\"><h2><span class=\"dot\" style=\"background:#22C55E\"></span>Günlük Görevler</h2>")
        if (state.quests.isEmpty()) {
            sb.append("<div class=\"sub\">Henüz görev eklenmedi.</div>")
        } else {
            state.quests.take(25).forEach { q ->
                val resolvedOutcome = q.outcomeCompleted ?: q.manualAnswer ?: if (q.manualCompleted) true else null
                val badge = when (resolvedOutcome) {
                    true -> "<span class=\"badge b-green\">Tamamlandı</span>"
                    false -> "<span class=\"badge b-red\">Yapılmadı</span>"
                    null -> "<span class=\"badge b-amber\">Takipte</span>"
                }
                sb.append("<div class=\"row\"><div><strong>${esc(q.title)}</strong><div class=\"sub\">${esc(q.dateIso)} • Zorluk ${q.difficultyMultiplier}x</div></div>$badge</div>")
            }
        }
        sb.append("</div>")

        // Group 5: Notes
        sb.append("<div class=\"sec\"><h2><span class=\"dot\" style=\"background:#EC4899\"></span>Notlarım</h2>")
        if (state.notes.isEmpty()) {
            sb.append("<div class=\"sub\">Kayıtlı not yok.</div>")
        } else {
            state.notes.take(40).forEach { n ->
                val appTag = if (!n.appName.isNullOrBlank()) " • ${esc(n.appName)}" else ""
                sb.append("<div class=\"note-box\"><div class=\"sub\">${esc(n.dateIso)}$appTag</div><div>${esc(n.content)}</div></div>")
            }
        }
        sb.append("</div>")

        sb.append(
            """
              <div class="footer">StayFree / FreeTime • Günlük Paket • Download/$FOLDER_NAME/StayFree_$todayIso.html</div>
            </div>
            $START_TAG
            $safeEmbeddedJson
            $END_TAG
            </body>
            </html>
            """.trimIndent()
        )
        return sb.toString()
    }

    private fun fmtMin(min: Int): String {
        if (min <= 0) return "0 dk"
        val h = min / 60
        val m = min % 60
        return when {
            h > 0 && m > 0 -> "${h}s ${m}dk"
            h > 0 -> "${h}s"
            else -> "${m}dk"
        }
    }

    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
