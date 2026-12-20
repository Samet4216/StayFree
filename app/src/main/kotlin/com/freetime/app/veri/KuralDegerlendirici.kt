package com.freetime.app.veri

import java.time.Instant
import java.time.ZoneId
import java.net.URI
import java.util.Locale

object KuralDegerlendirici {

    data class ContextInput(
        val packageName: String,
        val chromeUrl: String? = null,
        val isIncognito: Boolean = false,
        val inAppFeature: KuralHedefTuru? = null,
        val nowMillis: Long = System.currentTimeMillis(),
        val todayAppUsageMinutes: Map<String, Int> = emptyMap(),
        val currentSessionMinutes: Int = 0
    )

    fun evaluate(input: ContextInput, state: UygulamaDurumu): EngelKarari? {
        val zone = ZoneId.systemDefault()
        val zonedNow = Instant.ofEpochMilli(input.nowMillis).atZone(zone)
        val minuteOfDay = zonedNow.hour * 60 + zonedNow.minute
        val dayBit = 1 shl (zonedNow.dayOfWeek.value - 1)
        val todayDate = zonedNow.toLocalDate()

        val todayEvents = state.events.filter {
            Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() == todayDate
        }

        fun attemptsFor(targetValue: String): Int =
            todayEvents.count { it.targetValue.equals(targetValue, ignoreCase = true) } + 1

        fun hasActiveUnlock(targetKey: String): Boolean =
            state.temporaryUnlocks.any { it.targetKey == targetKey && it.expiresAtMillis > input.nowMillis }

        fun resolveMessage(customMessageId: String?, isIncognito: Boolean = false): String {
            if (customMessageId != null) {
                state.messages.find { it.id == customMessageId }?.let { return it.body }
            }
            if (isIncognito) {
                state.messages.find { it.isIncognitoDefault }?.let { return it.body }
            }
            return state.messages.find { it.isDefault }?.body
                ?: "Şu an sadece sıkıldığın için bakıyorsun. Telefonu bırak ve hedefine dön."
        }

        // 1. Chrome Incognito — highest priority, ZERO emergency unlock
        if (input.isIncognito && state.settings.incognitoBlockEnabled) {
            return EngelKarari(
                targetKey = "INCOGNITO",
                targetType = KuralHedefTuru.INCOGNITO,
                targetValue = "chrome_incognito",
                displayName = "Chrome Gizli Sekme",
                reasonSubtitle = "Gizli sekme koruması aktif • Acil durum kapalı",
                messageBody = resolveMessage(null, isIncognito = true),
                allowEmergencyUnlock = false,
                todayAttempts = attemptsFor("chrome_incognito"),
                todayUsageMinutes = input.todayAppUsageMinutes[input.packageName] ?: 0
            )
        }

        // 2. Chrome Website & Keyword rules (evaluate ALL matching rules so one untriggered rule never shadows another)
        val url = input.chromeUrl?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (url.isNotEmpty()) {
            val todayIso = todayDate.toString()
            val matchingWebRules = state.rules
                .filter { it.enabled && (it.targetType == KuralHedefTuru.WEBSITE || it.targetType == KuralHedefTuru.KEYWORD) }
                .filter { rule ->
                    when (rule.targetType) {
                        KuralHedefTuru.WEBSITE -> matchesWebsite(url, rule.targetValue)
                        KuralHedefTuru.KEYWORD -> matchesKeyword(url, rule.targetValue)
                        else -> false
                    }
                }

            for (matchingWebRule in matchingWebRules) {
                val key = "${matchingWebRule.targetType.name}:${matchingWebRule.targetValue.trim().lowercase(Locale.ROOT)}"
                if (hasActiveUnlock(key)) continue
                val siteUsedMinutes = if (matchingWebRule.targetType == KuralHedefTuru.WEBSITE) {
                    val targetHost = hostOf(matchingWebRule.targetValue)
                    if (targetHost != null) {
                        val ms = state.websiteUsage
                            .filter { it.dateIso == todayIso && (it.domain == targetHost || it.domain.endsWith(".$targetHost")) }
                            .sumOf { it.totalMillis }
                        (ms / 60_000L).toInt()
                    } else {
                        input.todayAppUsageMinutes[input.packageName] ?: 0
                    }
                } else {
                    input.todayAppUsageMinutes[input.packageName] ?: 0
                }
                val triggered = isRuleTriggered(
                    rule = matchingWebRule,
                    usedMinutes = siteUsedMinutes,
                    sessionMinutes = input.currentSessionMinutes,
                    minuteOfDay = minuteOfDay,
                    dayBit = dayBit
                )
                if (triggered != null) {
                    return EngelKarari(
                        targetKey = key,
                        targetType = matchingWebRule.targetType,
                        targetValue = matchingWebRule.targetValue,
                        displayName = matchingWebRule.displayName.ifBlank { matchingWebRule.targetValue },
                        reasonSubtitle = triggered,
                        messageBody = resolveMessage(matchingWebRule.customMessageId),
                        allowEmergencyUnlock = matchingWebRule.allowEmergencyUnlock,
                        todayAttempts = attemptsFor(matchingWebRule.targetValue),
                        todayUsageMinutes = siteUsedMinutes
                    )
                }
            }
        }

        // 3. In-App Feature blocking (YouTube Shorts, Instagram Reels/Explore, Facebook Reels, Snapchat Spotlight, X For You)
        if (input.inAppFeature != null) {
            val enabled = when (input.inAppFeature) {
                KuralHedefTuru.IN_APP_SHORTS -> state.settings.youtubeShortsBlockEnabled
                KuralHedefTuru.IN_APP_REELS -> state.settings.instagramReelsBlockEnabled
                KuralHedefTuru.IN_APP_EXPLORE -> state.settings.instagramExploreBlockEnabled
                KuralHedefTuru.IN_APP_FB_REELS -> state.settings.facebookReelsBlockEnabled
                KuralHedefTuru.IN_APP_SNAP_SPOTLIGHT -> state.settings.snapchatSpotlightBlockEnabled
                KuralHedefTuru.IN_APP_X_FOR_YOU -> state.settings.xForYouBlockEnabled
                else -> false
            }
            if (enabled) {
                val key = "IN_APP:${input.inAppFeature.name}"
                if (!hasActiveUnlock(key)) {
                    val label = when (input.inAppFeature) {
                        KuralHedefTuru.IN_APP_SHORTS -> "YouTube Shorts"
                        KuralHedefTuru.IN_APP_REELS -> "Instagram Reels"
                        KuralHedefTuru.IN_APP_EXPLORE -> "Instagram Keşfet"
                        KuralHedefTuru.IN_APP_FB_REELS -> "Facebook Reels"
                        KuralHedefTuru.IN_APP_SNAP_SPOTLIGHT -> "Snapchat Spotlight"
                        KuralHedefTuru.IN_APP_X_FOR_YOU -> "X (Twitter) Sana Özel"
                        else -> "Uygulama İçi Akış"
                    }
                    val appCustomMsg = state.rules.find {
                        it.targetType == KuralHedefTuru.APP && it.targetValue == input.packageName
                    }?.customMessageId
                    return EngelKarari(
                        targetKey = key,
                        targetType = input.inAppFeature,
                        targetValue = input.inAppFeature.name,
                        displayName = label,
                        reasonSubtitle = "Kısa video / akış engeli aktif",
                        messageBody = resolveMessage(appCustomMsg),
                        allowEmergencyUnlock = true,
                        todayAttempts = attemptsFor(input.inAppFeature.name),
                        todayUsageMinutes = input.todayAppUsageMinutes[input.packageName] ?: 0
                    )
                }
            }
        }

        // 4. Active Custom Modes (Kendi Modlarım)
        val activeModes = state.modes.filter { mode ->
            val timeOk = !mode.scheduleEnabled || isWithinTimeRange(minuteOfDay, mode.scheduleStartMinute, mode.scheduleEndMinute)
            val matchesTarget = mode.packageNames.contains(input.packageName) || (mode.blockWebsites && url.isNotEmpty())
            mode.active && timeOk && matchesTarget
        }
        for (activeMode in activeModes) {
            val isWebBlock = !activeMode.packageNames.contains(input.packageName) && activeMode.blockWebsites && url.isNotEmpty()
            val key = if (isWebBlock) "MODE:${activeMode.id}:WEB" else "MODE:${activeMode.id}:${input.packageName}"
            if (hasActiveUnlock(key)) continue
            val displayName = if (isWebBlock) {
                hostOf(url) ?: "Web Tarayıcı"
            } else {
                state.rules.find { it.targetValue == input.packageName }?.displayName ?: input.packageName
            }
            return EngelKarari(
                targetKey = key,
                targetType = if (isWebBlock) KuralHedefTuru.WEBSITE else KuralHedefTuru.APP,
                targetValue = if (isWebBlock) (hostOf(url) ?: url) else input.packageName,
                displayName = displayName,
                reasonSubtitle = "${activeMode.name} modu aktif",
                messageBody = resolveMessage(activeMode.customMessageId),
                allowEmergencyUnlock = true,
                todayAttempts = attemptsFor(if (isWebBlock) (hostOf(url) ?: url) else input.packageName),
                todayUsageMinutes = input.todayAppUsageMinutes[input.packageName] ?: 0
            )
        }

        // 5. Active Focus Mode (Odak Modu)
        val focus = state.focusSession
        if (focus.active && focus.endsAtMillis > input.nowMillis) {
            val inFocusScope = focus.blockedPackages.contains(input.packageName) ||
                (focus.blockAllTrackedApps && state.rules.any {
                    it.targetType == KuralHedefTuru.APP && it.targetValue == input.packageName
                })
            if (inFocusScope) {
                val key = "FOCUS:${input.packageName}"
                if (!hasActiveUnlock(key)) {
                    val remainingMin = ((focus.endsAtMillis - input.nowMillis) / 60_000L).coerceAtLeast(1)
                    val appName = state.rules.find { it.targetValue == input.packageName }?.displayName ?: input.packageName
                    return EngelKarari(
                        targetKey = key,
                        targetType = KuralHedefTuru.APP,
                        targetValue = input.packageName,
                        displayName = appName,
                        reasonSubtitle = "${focus.name} aktif • $remainingMin dk kaldı",
                        messageBody = resolveMessage(null),
                        allowEmergencyUnlock = true,
                        todayAttempts = attemptsFor(input.packageName),
                        todayUsageMinutes = input.todayAppUsageMinutes[input.packageName] ?: 0
                    )
                }
            }
        }

        // 6. Individual App Rules (evaluate ALL enabled rules for this package)
        val matchingAppRules = state.rules.filter {
            it.enabled && it.targetType == KuralHedefTuru.APP && it.targetValue == input.packageName
        }
        for (appRule in matchingAppRules) {
            val key = "APP:${appRule.targetValue}"
            if (hasActiveUnlock(key)) continue
            val usedMin = input.todayAppUsageMinutes[input.packageName] ?: 0
            val triggered = isRuleTriggered(
                rule = appRule,
                usedMinutes = usedMin,
                sessionMinutes = input.currentSessionMinutes,
                minuteOfDay = minuteOfDay,
                dayBit = dayBit
            )
            if (triggered != null) {
                return EngelKarari(
                    targetKey = key,
                    targetType = KuralHedefTuru.APP,
                    targetValue = appRule.targetValue,
                    displayName = appRule.displayName,
                    reasonSubtitle = triggered,
                    messageBody = resolveMessage(appRule.customMessageId),
                    allowEmergencyUnlock = appRule.allowEmergencyUnlock,
                    todayAttempts = attemptsFor(appRule.targetValue),
                    todayUsageMinutes = usedMin
                )
            }
        }

        // 7. App Group Shared Limits (evaluate ALL matching enabled groups)
        val matchingGroups = state.groups.filter {
            it.enabled && it.packageNames.contains(input.packageName)
        }
        for (matchingGroup in matchingGroups) {
            val key = "GROUP:${matchingGroup.id}"
            if (hasActiveUnlock(key)) continue
            val groupUsedMinutes = matchingGroup.packageNames.sumOf { pkg ->
                input.todayAppUsageMinutes[pkg] ?: 0
            }
            val reason = when (matchingGroup.mode) {
                KuralModu.FULL_BLOCK -> "${matchingGroup.name} grubu engelli"
                KuralModu.DAILY_LIMIT -> if (groupUsedMinutes >= matchingGroup.dailyLimitMinutes) {
                    "${matchingGroup.name} günlük ${matchingGroup.dailyLimitMinutes} dk limiti doldu"
                } else null
                KuralModu.SCHEDULE -> if ((matchingGroup.daysOfWeekMask and dayBit) != 0 &&
                    isWithinTimeRange(minuteOfDay, matchingGroup.scheduleStartMinute, matchingGroup.scheduleEndMinute)
                ) {
                    "${matchingGroup.name} zaman planı aktif (${formatMinute(matchingGroup.scheduleStartMinute)} - ${formatMinute(matchingGroup.scheduleEndMinute)})"
                } else null
                KuralModu.SESSION_LIMIT -> if (input.currentSessionMinutes >= matchingGroup.dailyLimitMinutes) {
                    "${matchingGroup.name} oturum limiti doldu"
                } else null
                KuralModu.ALLOWED_WINDOWS -> null
            }
            if (reason != null) {
                return EngelKarari(
                    targetKey = key,
                    targetType = KuralHedefTuru.APP,
                    targetValue = input.packageName,
                    displayName = matchingGroup.name,
                    reasonSubtitle = reason,
                    messageBody = resolveMessage(matchingGroup.customMessageId),
                    allowEmergencyUnlock = true,
                    todayAttempts = attemptsFor(input.packageName),
                    todayUsageMinutes = groupUsedMinutes
                )
            }
        }

        return null
    }

    private fun isRuleTriggered(
        rule: EngelKurali,
        usedMinutes: Int,
        sessionMinutes: Int,
        minuteOfDay: Int,
        dayBit: Int
    ): String? {
        if ((rule.daysOfWeekMask and dayBit) == 0) return null
        return when (rule.mode) {
            KuralModu.FULL_BLOCK -> "Tam engel kuralı aktif"
            KuralModu.DAILY_LIMIT -> if (usedMinutes >= rule.dailyLimitMinutes) {
                "Bugün ${rule.dailyLimitMinutes} dk limitin doldu"
            } else null
            KuralModu.SESSION_LIMIT -> if (sessionMinutes >= rule.sessionLimitMinutes) {
                "Tek seferde ${rule.sessionLimitMinutes} dk oturum limitin doldu"
            } else null
            KuralModu.SCHEDULE -> if (isWithinTimeRange(minuteOfDay, rule.scheduleStartMinute, rule.scheduleEndMinute)) {
                "Saat aralığı engeli (${formatMinute(rule.scheduleStartMinute)} - ${formatMinute(rule.scheduleEndMinute)})"
            } else null
            KuralModu.ALLOWED_WINDOWS -> {
                val windows = rule.allowedWindows
                val isOpenNow = windows.any { isWithinTimeRange(minuteOfDay, it.startMinute, it.endMinute) }
                if (isOpenNow) {
                    null
                } else {
                    val nextWindow = findNextAllowedWindow(minuteOfDay, windows)
                    if (nextWindow != null) {
                        "Ödül penceresi kapalı • Açılış: ${formatMinute(nextWindow.startMinute)} - ${formatMinute(nextWindow.endMinute)}"
                    } else {
                        "Sadece belirli saatlerde açık • Şu an kapalı"
                    }
                }
            }
        }
    }

    private fun findNextAllowedWindow(currentMinute: Int, windows: List<IzinPenceresi>): IzinPenceresi? {
        if (windows.isEmpty()) return null
        val sorted = windows.sortedBy { it.startMinute }
        return sorted.firstOrNull { it.startMinute > currentMinute } ?: sorted.first()
    }

    private fun hostOf(value: String): String? {
        val normalized = value.trim().lowercase(Locale.ROOT)
        if (normalized.isEmpty()) return null
        val uri = runCatching {
            URI(if (normalized.contains("://")) normalized else "https://$normalized")
        }.getOrNull()
        return uri?.host?.lowercase(Locale.ROOT)?.removePrefix("www.")
    }

    private fun matchesWebsite(url: String, targetValue: String): Boolean {
        val host = hostOf(url) ?: return false
        val targetHost = hostOf(targetValue) ?: return false
        if (targetHost.length < 4 || !targetHost.contains('.')) return false
        return host == targetHost || host.endsWith(".$targetHost")
    }

    private fun matchesKeyword(url: String, targetValue: String): Boolean {
        val keyword = targetValue.trim().lowercase(Locale.ROOT)
        if (keyword.length < 4) return false
        val boundedKeyword = Regex("(?<![\\p{L}\\p{N}])${Regex.escape(keyword)}(?![\\p{L}\\p{N}])")
        return boundedKeyword.containsMatchIn(url)
    }

    fun isWithinTimeRange(currentMinute: Int, startMinute: Int, endMinute: Int): Boolean {
        return if (startMinute <= endMinute) {
            currentMinute in startMinute until endMinute
        } else {
            currentMinute >= startMinute || currentMinute < endMinute
        }
    }

    fun formatMinute(minuteOfDay: Int): String {
        val h = (minuteOfDay / 60).coerceIn(0, 23)
        val m = (minuteOfDay % 60).coerceIn(0, 59)
        return "%02d:%02d".format(h, m)
    }
}
