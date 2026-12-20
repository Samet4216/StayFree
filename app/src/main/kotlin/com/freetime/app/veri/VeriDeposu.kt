package com.freetime.app.veri

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.util.concurrent.Executors

class VeriDeposu private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val stateFile = File(appContext.filesDir, "freetime_state.json")
    private val diskWriter = Executors.newSingleThreadExecutor()
    private val compactJson = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val prettyJson = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val lock = Any()
    private var writesBlocked = false
    var persistenceWarning: String? = null
        private set
    private val _state = MutableStateFlow(loadFromDisk())
    val state: StateFlow<UygulamaDurumu> = _state.asStateFlow()

    val currentState: UygulamaDurumu
        get() = _state.value

    private fun loadFromDisk(): UygulamaDurumu {
        var warning: String? = null
        return try {
            if (stateFile.exists()) {
                val raw = stateFile.readText()
                val loaded = compactJson.decodeFromString<UygulamaDurumu>(raw)
                ensureDefaults(loaded)
            } else {
                UygulamaDurumu()
            }
        } catch (error: Exception) {
            val backupFile = File(appContext.filesDir, "freetime_state.corrupt-${System.currentTimeMillis()}.json")
            try {
                if (stateFile.exists()) stateFile.copyTo(backupFile, overwrite = false)
                warning = "Kayıt dosyası okunamadı. Özgün dosya ${backupFile.name} adıyla korundu."
                Log.e("VeriDeposu", "State file could not be decoded; preserved at ${backupFile.absolutePath}", error)
            } catch (backupError: Exception) {
                writesBlocked = true
                warning = "Kayıt dosyası okunamadı ve yedeklenemedi. Üzerine yazma engellendi."
                Log.e("VeriDeposu", "State file could not be preserved; writes are blocked", backupError)
            }
            UygulamaDurumu()
        }.also {
            persistenceWarning = warning
        }
    }

    private fun ensureDefaults(state: UygulamaDurumu): UygulamaDurumu {
        var msgs = state.messages
        if (msgs.none { it.isDefault }) {
            msgs = listOf(UygulamaDurumu.defaultMessages().first()) + msgs
        }
        if (msgs.none { it.isIncognitoDefault }) {
            msgs = msgs + UygulamaDurumu.defaultMessages()[1]
        }
        val freshSnapshots = state.dailyScoreSnapshots.filter {
            it.scoringVersion >= VerimlilikMotoru.CURRENT_SCORING_VERSION
        }
        return state.copy(
            messages = msgs,
            dailyScoreSnapshots = freshSnapshots,
            totalResistedCount = state.totalResistedCount
                ?: state.events.count { it.actionTaken == EngelAksiyonu.EXITED },
            totalEmergencyCount = state.totalEmergencyCount
                ?: state.events.count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED },
            totalBlockEventCount = state.totalBlockEventCount ?: state.events.size,
            totalIncognitoBlockedCount = state.totalIncognitoBlockedCount
                ?: state.events.count { it.targetType == KuralHedefTuru.INCOGNITO }
        )
    }

    fun update(transform: (UygulamaDurumu) -> UygulamaDurumu) {
        val next = synchronized(lock) {
            val updated = ensureDefaults(transform(_state.value))
            _state.value = updated
            updated
        }
        // Async off-main-thread atomic write so UI never stutters!
        diskWriter.execute { saveToDisk(next) }
    }

    private fun saveToDisk(state: UygulamaDurumu) {
        if (writesBlocked) return
        try {
            val encoded = compactJson.encodeToString(state)
            val tmp = File(appContext.filesDir, "freetime_state.tmp")
            tmp.writeText(encoded)
            if (!tmp.renameTo(stateFile)) {
                stateFile.writeText(encoded)
                tmp.delete()
            }
        } catch (error: Exception) {
            Log.e("VeriDeposu", "Failed to persist state file", error)
        }
    }

    fun exportJson(): String = prettyJson.encodeToString(_state.value)

    fun importJson(rawJson: String): Boolean {
        if (writesBlocked || rawJson.length > 2_000_000) return false
        return try {
            val parsed = compactJson.decodeFromString<UygulamaDurumu>(rawJson)
            update { parsed }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun recordWebsiteUsage(dateIso: String, rawDomain: String, deltaMillis: Long) {
        val domain = rawDomain.trim().lowercase(Locale.ROOT)
        if (domain.isBlank() || deltaMillis < 1_000L) return
        val clampedDelta = deltaMillis.coerceAtMost(10 * 60_000L)
        update { st ->
            val existing = st.websiteUsage.find { it.dateIso == dateIso && it.domain == domain }
            val nextList = if (existing != null) {
                st.websiteUsage.map {
                    if (it.dateIso == dateIso && it.domain == domain) {
                        it.copy(totalMillis = it.totalMillis + clampedDelta)
                    } else it
                }
            } else {
                (listOf(WebSiteKullanimKaydi(dateIso, domain, clampedDelta)) + st.websiteUsage).take(2000)
            }
            st.copy(websiteUsage = nextList)
        }
    }

    fun getWebsiteUsageForRange(startIso: String, endIso: String): List<UygulamaKullanimIstatistigi> {
        val grouped = mutableMapOf<String, Long>()
        for (entry in _state.value.websiteUsage) {
            if (entry.dateIso >= startIso && entry.dateIso <= endIso) {
                grouped[entry.domain] = (grouped[entry.domain] ?: 0L) + entry.totalMillis
            }
        }
        return grouped.entries
            .filter { it.value >= 1_000L }
            .map { (domain, ms) ->
                UygulamaKullanimIstatistigi(
                    packageName = domain,
                    appName = domain,
                    totalMillis = ms,
                    launchCount = 0,
                    isWebsite = true
                )
            }
            .sortedByDescending { it.totalMillis }
    }

    fun addOrUpdateRule(rule: EngelKurali) {
        update { st ->
            val exists = st.rules.any { it.id == rule.id }
            val updated = if (exists) {
                st.rules.map { if (it.id == rule.id) rule else it }
            } else {
                listOf(rule) + st.rules
            }
            st.copy(rules = updated)
        }
    }

    fun upsertAppRule(
        packageName: String,
        displayName: String,
        mode: KuralModu,
        dailyLimitMinutes: Int,
        scheduleStartMinute: Int,
        scheduleEndMinute: Int,
        customMessageId: String?,
        enabled: Boolean = true,
        allowedWindows: List<IzinPenceresi>? = null
    ) {
        update { st ->
            val existing = st.rules.find { it.targetType == KuralHedefTuru.APP && it.targetValue == packageName }
            val baseRule = existing ?: EngelKurali(
                targetType = KuralHedefTuru.APP,
                targetValue = packageName,
                displayName = displayName
            )
            val rule = baseRule.copy(
                displayName = displayName,
                mode = mode,
                dailyLimitMinutes = dailyLimitMinutes,
                scheduleStartMinute = scheduleStartMinute,
                scheduleEndMinute = scheduleEndMinute,
                allowedWindows = allowedWindows ?: baseRule.allowedWindows,
                customMessageId = customMessageId,
                enabled = enabled
            )
            val nextRules = if (existing != null) {
                st.rules.map { if (it.id == existing.id) rule else it }
            } else {
                listOf(rule) + st.rules
            }
            st.copy(rules = nextRules)
        }
    }

    fun deleteAppRuleByPackage(packageName: String) {
        update { st ->
            st.copy(rules = st.rules.filterNot { it.targetType == KuralHedefTuru.APP && it.targetValue == packageName })
        }
    }

    fun toggleRule(ruleId: String, enabled: Boolean) {
        update { st ->
            st.copy(rules = st.rules.map { if (it.id == ruleId) it.copy(enabled = enabled) else it })
        }
    }

    fun deleteRule(ruleId: String) {
        update { st ->
            st.copy(rules = st.rules.filterNot { it.id == ruleId })
        }
    }

    fun addOrUpdateMode(mode: OzelMod) {
        update { st ->
            val exists = st.modes.any { it.id == mode.id }
            val updated = if (exists) {
                st.modes.map { if (it.id == mode.id) mode else it }
            } else {
                listOf(mode) + st.modes
            }
            st.copy(modes = updated)
        }
    }

    fun toggleMode(modeId: String, active: Boolean) {
        update { st ->
            st.copy(modes = st.modes.map { if (it.id == modeId) it.copy(active = active) else it })
        }
    }

    fun deleteMode(modeId: String) {
        update { st ->
            st.copy(modes = st.modes.filterNot { it.id == modeId })
        }
    }

    fun addNote(note: GunlukNot) {
        update { st ->
            st.copy(notes = listOf(note) + st.notes)
        }
    }

    fun deleteNote(noteId: String) {
        update { st ->
            st.copy(notes = st.notes.filterNot { it.id == noteId })
        }
    }

    fun addLaterBoxNote(note: SonraBakNotu) {
        update { st ->
            st.copy(laterBox = (listOf(note) + st.laterBox).take(1000))
        }
    }

    fun markLaterBoxNote(noteId: String, neededLater: Boolean?) {
        update { st ->
            st.copy(
                laterBox = st.laterBox.map {
                    if (it.id == noteId) it.copy(neededLater = neededLater) else it
                }
            )
        }
    }

    fun deleteLaterBoxNote(noteId: String) {
        update { st ->
            st.copy(laterBox = st.laterBox.filterNot { it.id == noteId })
        }
    }

    fun addQuest(quest: GunlukGorev) {
        update { st ->
            st.copy(quests = listOf(quest) + st.quests)
        }
    }

    fun toggleCustomQuest(questId: String, completed: Boolean) {
        update { st ->
            st.copy(
                quests = st.quests.map {
                    if (it.id == questId) {
                        it.copy(
                            manualCompleted = completed,
                            manualAnswer = completed,
                            outcomeCompleted = completed
                        )
                    } else it
                }
            )
        }
    }

    fun deleteQuest(questId: String) {
        update { st ->
            st.copy(quests = st.quests.filterNot { it.id == questId })
        }
    }

    fun addOrUpdateGroup(group: UygulamaGrubu) {
        update { st ->
            val exists = st.groups.any { it.id == group.id }
            val updated = if (exists) {
                st.groups.map { if (it.id == group.id) group else it }
            } else {
                listOf(group) + st.groups
            }
            st.copy(groups = updated)
        }
    }

    fun toggleGroup(groupId: String, enabled: Boolean) {
        update { st ->
            st.copy(groups = st.groups.map { if (it.id == groupId) it.copy(enabled = enabled) else it })
        }
    }

    fun deleteGroup(groupId: String) {
        update { st ->
            st.copy(groups = st.groups.filterNot { it.id == groupId })
        }
    }

    fun addOrUpdateMessage(message: OzelMesaj) {
        update { st ->
            val exists = st.messages.any { it.id == message.id }
            val updated = if (exists) {
                st.messages.map { if (it.id == message.id) message else it }
            } else {
                st.messages + message
            }
            st.copy(messages = updated)
        }
    }

    fun deleteMessage(messageId: String) {
        update { st ->
            val target = st.messages.find { it.id == messageId } ?: return@update st
            if (target.isDefault || target.isIncognitoDefault) return@update st
            st.copy(
                messages = st.messages.filterNot { it.id == messageId },
                rules = st.rules.map { if (it.customMessageId == messageId) it.copy(customMessageId = null) else it },
                groups = st.groups.map { if (it.customMessageId == messageId) it.copy(customMessageId = null) else it },
                modes = st.modes.map { if (it.customMessageId == messageId) it.copy(customMessageId = null) else it }
            )
        }
    }

    fun updateSettings(transform: (UygulamaAyarlari) -> UygulamaAyarlari) {
        update { st -> st.copy(settings = transform(st.settings)) }
    }

    fun saveUserGoals(goals: KullaniciHedefleri) {
        update { st -> st.copy(userGoals = goals.copy(isConfigured = true)) }
    }

    fun startFocusSession(durationMinutes: Int, name: String = "Odak Modu") {
        val now = System.currentTimeMillis()
        val ends = now + durationMinutes * 60_000L
        update { st ->
            st.copy(
                focusSession = OdakOturumu(
                    active = true,
                    name = name,
                    startedAtMillis = now,
                    endsAtMillis = ends,
                    blockedPackages = st.rules
                        .filter { it.targetType == KuralHedefTuru.APP }
                        .map { it.targetValue },
                    blockAllTrackedApps = true
                )
            )
        }
    }

    fun stopFocusSession() {
        update { st -> st.copy(focusSession = OdakOturumu(active = false)) }
    }

    fun recordBlockEvent(event: EngelOlayi) {
        update { st ->
            val nextEvents = (listOf(event) + st.events).take(1000)
            st.copy(
                events = nextEvents,
                totalResistedCount = (st.totalResistedCount ?: st.events.count {
                    it.actionTaken == EngelAksiyonu.EXITED
                }) + if (event.actionTaken == EngelAksiyonu.EXITED) 1 else 0,
                totalEmergencyCount = (st.totalEmergencyCount ?: st.events.count {
                    it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED
                }) + if (event.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED) 1 else 0,
                totalBlockEventCount = (st.totalBlockEventCount ?: st.events.size) + 1,
                totalIncognitoBlockedCount = (st.totalIncognitoBlockedCount ?: st.events.count {
                    it.targetType == KuralHedefTuru.INCOGNITO
                }) + if (event.targetType == KuralHedefTuru.INCOGNITO) 1 else 0
            )
        }
    }

    fun finalizeDailyQuests(
        dateIso: String,
        usageByPackage: Map<String, Int>,
        totalMinutes: Int,
        launchesByPackage: Map<String, Int> = emptyMap()
    ) {
        if (currentState.quests.none { it.dateIso == dateIso && it.outcomeCompleted == null }) return
        update { st ->
            st.copy(quests = st.quests.map { quest ->
                if (quest.dateIso != dateIso || quest.outcomeCompleted != null) return@map quest
                val completed = when (quest.type) {
                    GorevTuru.NO_OPEN -> (usageByPackage[quest.packageName] ?: 0) == 0 &&
                        (launchesByPackage[quest.packageName] ?: 0) == 0
                    GorevTuru.UNDER_LIMIT -> (usageByPackage[quest.packageName] ?: 0) <= quest.targetMinutes
                    GorevTuru.TOTAL_SCREEN_UNDER -> totalMinutes <= quest.targetMinutes
                    GorevTuru.CUSTOM_TASK -> quest.manualAnswer == true || quest.manualCompleted
                }
                quest.copy(outcomeCompleted = completed)
            })
        }
    }

    fun saveDailyScoreSnapshotIfAbsent(dateIso: String, result: GunVerimlilikSonucu): GunVerimlilikSonucu {
        currentState.dailyScoreSnapshots
            .firstOrNull { it.dateIso == dateIso && it.scoringVersion >= VerimlilikMotoru.CURRENT_SCORING_VERSION }
            ?.let { return it.result }
        var canonicalResult = result
        update { st ->
            val existing = st.dailyScoreSnapshots.firstOrNull {
                it.dateIso == dateIso && it.scoringVersion >= VerimlilikMotoru.CURRENT_SCORING_VERSION
            }
            if (existing != null) {
                canonicalResult = existing.result
                st
            } else {
                val cleaned = st.dailyScoreSnapshots.filterNot { it.dateIso == dateIso }
                st.copy(
                    dailyScoreSnapshots = cleaned + GunlukPuanKaydi(
                        dateIso = dateIso,
                        result = result,
                        scoringVersion = VerimlilikMotoru.CURRENT_SCORING_VERSION
                    )
                )
            }
        }
        return canonicalResult
    }

    fun saveDailyHourlySnapshot(snapshot: GunlukSaatlikKullanimKaydi) {
        val newHourlySum = snapshot.hourlyMillis.sum()
        if (newHourlySum <= 0L) return
        val existing = currentState.dailyHourlySnapshots.firstOrNull { it.dateIso == snapshot.dateIso }
        if (existing != null && newHourlySum <= existing.hourlyMillis.sum() && snapshot.unlockCount <= existing.unlockCount) {
            return
        }
        update { st ->
            val prev = st.dailyHourlySnapshots.firstOrNull { it.dateIso == snapshot.dateIso }
            if (prev != null && newHourlySum <= prev.hourlyMillis.sum() && snapshot.unlockCount <= prev.unlockCount) {
                st
            } else {
                val merged = (listOf(snapshot) + st.dailyHourlySnapshots.filterNot { it.dateIso == snapshot.dateIso })
                    .sortedByDescending { it.dateIso }
                    .take(180)
                st.copy(dailyHourlySnapshots = merged)
            }
        }
    }

    fun getDailyHourlySnapshot(dateIso: String): GunlukSaatlikKullanimKaydi? {
        return _state.value.dailyHourlySnapshots.firstOrNull { it.dateIso == dateIso }
    }

    fun getDailyHourlySnapshotsInRange(startDate: LocalDate, endDate: LocalDate): Map<String, GunlukSaatlikKullanimKaydi> {
        val startIso = startDate.toString()
        val endIso = endDate.toString()
        return _state.value.dailyHourlySnapshots
            .filter { it.dateIso >= startIso && it.dateIso <= endIso }
            .associateBy { it.dateIso }
    }

    fun recordUnlockedBadges(badgeIds: Collection<String>) {
        if (badgeIds.isEmpty()) return
        val current = currentState.unlockedBadgeIds
        val newlyUnlocked = badgeIds.filterNot { it in current }
        if (newlyUnlocked.isEmpty()) return
        update { st ->
            st.copy(unlockedBadgeIds = st.unlockedBadgeIds + newlyUnlocked)
        }
    }

    fun saveWeeklyReport(report: HaftalikRaporKaydi) {
        if (report.totalMinutes <= 0) return
        val existing = currentState.weeklyReports.firstOrNull { it.weekStartIso == report.weekStartIso }
        if (existing != null && existing.totalMinutes == report.totalMinutes && existing.topApps.size == report.topApps.size) {
            return
        }
        update { st ->
            val merged = (listOf(report) + st.weeklyReports.filterNot { it.weekStartIso == report.weekStartIso })
                .sortedByDescending { it.weekStartIso }
                .take(26)
            st.copy(weeklyReports = merged)
        }
    }

    fun grantTemporaryUnlock(
        targetKey: String,
        targetType: KuralHedefTuru,
        targetValue: String,
        displayName: String,
        durationMinutes: Int,
        reason: String
    ) {
        val now = System.currentTimeMillis()
        val expiresAt = now + durationMinutes * 60_000L
        update { st ->
            val activeUnlocks = st.temporaryUnlocks
                .filter { it.expiresAtMillis > now && it.targetKey != targetKey } +
                GeciciKilitAcma(targetKey = targetKey, expiresAtMillis = expiresAt, reason = reason)
            val event = EngelOlayi(
                timestampMillis = now,
                targetType = targetType,
                targetValue = targetValue,
                displayName = displayName,
                actionTaken = EngelAksiyonu.EMERGENCY_UNLOCKED,
                emergencyReason = reason,
                emergencyDurationMinutes = durationMinutes
            )
            st.copy(
                temporaryUnlocks = activeUnlocks,
                events = (listOf(event) + st.events).take(1000),
                totalEmergencyCount = (st.totalEmergencyCount ?: st.events.count {
                    it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED
                }) + 1,
                totalBlockEventCount = (st.totalBlockEventCount ?: st.events.size) + 1,
                totalIncognitoBlockedCount = (st.totalIncognitoBlockedCount ?: st.events.count {
                    it.targetType == KuralHedefTuru.INCOGNITO
                }) + if (targetType == KuralHedefTuru.INCOGNITO) 1 else 0
            )
        }
    }

    fun getTodayEvents(nowMillis: Long = System.currentTimeMillis()): List<EngelOlayi> {
        val today = Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return _state.value.events.filter { ev ->
            val date = Instant.ofEpochMilli(ev.timestampMillis).atZone(ZoneId.systemDefault()).toLocalDate()
            date == today
        }
    }

    fun getTodayEmergencyCount(nowMillis: Long = System.currentTimeMillis()): Int {
        return getTodayEvents(nowMillis).count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED }
    }

    fun getTodayResistedCount(nowMillis: Long = System.currentTimeMillis()): Int {
        return getTodayEvents(nowMillis).count { it.actionTaken == EngelAksiyonu.EXITED }
    }

    companion object {
        @Volatile
        private var instance: VeriDeposu? = null

        fun getInstance(context: Context): VeriDeposu {
            return instance ?: synchronized(this) {
                instance ?: VeriDeposu(context).also { instance = it }
            }
        }
    }
}
