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

        // 2. Chrome Website & Keyword rules
        val url = input.chromeUrl?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (url.isNotEmpty()) {
            val matchingWebRule = state.rules
                .filter { it.enabled && (it.targetType == KuralHedefTuru.WEBSITE || it.targetType == KuralHedefTuru.KEYWORD) }
                .firstOrNull { rule ->
                    when (rule.targetType) {
                        KuralHedefTuru.WEBSITE -> matchesWebsite(url, rule.targetValue)
                        KuralHedefTuru.KEYWORD -> matchesKeyword(url, rule.targetValue)
                        else -> false
                    }
                }

            if (matchingWebRule != null) {
                val key = "${matchingWebRule.targetType.name}:${matchingWebRule.targetValue.lowercase()}"
                if (!hasActiveUnlock(key)) {
                    val triggered = isRuleTriggered(
                        rule = matchingWebRule,
                        usedMinutes = input.todayAppUsageMinutes[input.packageName] ?: 0,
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
                            todayUsageMinutes = input.todayAppUsageMinutes[input.packageName] ?: 0
                        )
                    }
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
        val activeMode = state.modes.firstOrNull { mode ->
            val timeOk = !mode.scheduleEnabled || isWithinTimeRange(minuteOfDay, mode.scheduleStartMinute, mode.scheduleEndMinute)
            mode.active && timeOk && mode.packageNames.contains(input.packageName)
        }
        if (activeMode != null) {
            val key = "MODE:${activeMode.id}:${input.packageName}"
            if (!hasActiveUnlock(key)) {
                val appName = state.rules.find { it.targetValue == input.packageName }?.displayName ?: input.packageName
                return EngelKarari(
                    targetKey = key,
                    targetType = KuralHedefTuru.APP,
                    targetValue = input.packageName,
                    displayName = appName,
                    reasonSubtitle = "${activeMode.name} modu aktif",
                    messageBody = resolveMessage(activeMode.customMessageId),
                    allowEmergencyUnlock = true,
                    todayAttempts = attemptsFor(input.packageName),
                    todayUsageMinutes = input.todayAppUsageMinutes[input.packageName] ?: 0
                )
            }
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

        // 6. Individual App Rules
        val appRule = state.rules.firstOrNull {
            it.enabled && it.targetType == KuralHedefTuru.APP && it.targetValue == input.packageName
        }
        if (appRule != null) {
            val key = "APP:${appRule.targetValue}"
            if (!hasActiveUnlock(key)) {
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
        }

        // 7. App Group Shared Limits
        val matchingGroup = state.groups.firstOrNull {
            it.enabled && it.packageNames.contains(input.packageName)
        }
        if (matchingGroup != null) {
            val key = "GROUP:${matchingGroup.id}"
            if (!hasActiveUnlock(key)) {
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
                    KuralModu.SESSION_LIMIT -> null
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
        }
    }

    private fun matchesWebsite(url: String, targetValue: String): Boolean {
        fun hostOf(value: String): String? {
            val normalized = value.trim().lowercase(Locale.ROOT)
            if (normalized.isEmpty()) return null
            val uri = runCatching {
                URI(if (normalized.contains("://")) normalized else "https://$normalized")
            }.getOrNull()
            return uri?.host?.lowercase(Locale.ROOT)?.removePrefix("www.")
        }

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
