package com.freetime.app.veri

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class KuralHedefTuru {
    APP,
    WEBSITE,
    KEYWORD,
    INCOGNITO,
    IN_APP_SHORTS,
    IN_APP_REELS,
    IN_APP_EXPLORE,
    IN_APP_FB_REELS,
    IN_APP_SNAP_SPOTLIGHT,
    IN_APP_X_FOR_YOU
}

@Serializable
enum class UygulamaTemasi {
    DARK,
    SAFE
}

@Serializable
enum class KuralModu {
    FULL_BLOCK,
    DAILY_LIMIT,
    SESSION_LIMIT,
    SCHEDULE,
    ALLOWED_WINDOWS
}

@Serializable
data class IzinPenceresi(
    val startMinute: Int,
    val endMinute: Int
)

@Serializable
enum class EngelAksiyonu {
    EXITED,
    EMERGENCY_UNLOCKED
}

@Serializable
data class OzelMesaj(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val isDefault: Boolean = false,
    val isIncognitoDefault: Boolean = false
)

@Serializable
data class EngelKurali(
    val id: String = UUID.randomUUID().toString(),
    val targetType: KuralHedefTuru,
    val targetValue: String,
    val displayName: String,
    val mode: KuralModu = KuralModu.FULL_BLOCK,
    val dailyLimitMinutes: Int = 20,
    val sessionLimitMinutes: Int = 10,
    val cooldownMinutes: Int = 15,
    val scheduleStartMinute: Int = 23 * 60,
    val scheduleEndMinute: Int = 7 * 60,
    val allowedWindows: List<IzinPenceresi> = listOf(
        IzinPenceresi(12 * 60 + 30, 13 * 60),
        IzinPenceresi(19 * 60, 19 * 60 + 30)
    ),
    val daysOfWeekMask: Int = 0b1111111,
    val enabled: Boolean = true,
    val allowEmergencyUnlock: Boolean = true,
    val customMessageId: String? = null
)

@Serializable
data class OzelMod(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val packageNames: List<String> = emptyList(),
    val blockWebsites: Boolean = false,
    val scheduleEnabled: Boolean = false,
    val scheduleStartMinute: Int = 22 * 60,
    val scheduleEndMinute: Int = 7 * 60,
    val active: Boolean = false,
    val customMessageId: String? = null
)

@Serializable
data class UygulamaGrubu(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val packageNames: List<String> = emptyList(),
    val mode: KuralModu = KuralModu.DAILY_LIMIT,
    val dailyLimitMinutes: Int = 45,
    val scheduleStartMinute: Int = 23 * 60,
    val scheduleEndMinute: Int = 7 * 60,
    val daysOfWeekMask: Int = 0b1111111,
    val enabled: Boolean = true,
    val customMessageId: String? = null
)

@Serializable
data class EngelOlayi(
    val id: String = UUID.randomUUID().toString(),
    val timestampMillis: Long = System.currentTimeMillis(),
    val targetType: KuralHedefTuru,
    val targetValue: String,
    val displayName: String,
    val actionTaken: EngelAksiyonu,
    val emergencyReason: String = "",
    val emergencyDurationMinutes: Int = 0
)

@Serializable
data class GeciciKilitAcma(
    val targetKey: String,
    val expiresAtMillis: Long,
    val reason: String = ""
)

@Serializable
data class OdakOturumu(
    val active: Boolean = false,
    val name: String = "Odak Modu",
    val startedAtMillis: Long = 0L,
    val endsAtMillis: Long = 0L,
    val blockedPackages: List<String> = emptyList(),
    val blockAllTrackedApps: Boolean = true
)

@Serializable
data class UygulamaAyarlari(
    val incognitoBlockEnabled: Boolean = true,
    val youtubeShortsBlockEnabled: Boolean = false,
    val instagramReelsBlockEnabled: Boolean = false,
    val instagramExploreBlockEnabled: Boolean = false,
    val facebookReelsBlockEnabled: Boolean = false,
    val snapchatSpotlightBlockEnabled: Boolean = false,
    val xForYouBlockEnabled: Boolean = false,
    val emergencyWaitSeconds: Int = 15,
    val emergencyDefaultMinutes: Int = 5,
    val emergencyDailyLimit: Int = 3,
    val requireEmergencyReason: Boolean = true,
    val sleepModeEnabled: Boolean = false,
    val sleepStartMinute: Int = 23 * 60,
    val sleepEndMinute: Int = 7 * 60,
    val sleepBlockedPackages: List<String> = emptyList(),
    val warnAt80Percent: Boolean = true,
    val overuseReminderMinutes: Int = 45,
    val darkTheme: Boolean = true,
    val theme: UygulamaTemasi = UygulamaTemasi.DARK,
    val accentTheme: String = "ORMAN",
    val autoDailyBackupEnabled: Boolean = true,
    val lastDailyBackupIso: String = "",
    val opportunityUnitName: String = "sayfa kitap",
    val opportunityUnitsPerHour: Int = 25
)

@Serializable
enum class GorevTuru {
    NO_OPEN,
    UNDER_LIMIT,
    TOTAL_SCREEN_UNDER,
    CUSTOM_TASK
}

@Serializable
data class GunlukNot(
    val id: String = UUID.randomUUID().toString(),
    val dateIso: String, // YYYY-MM-DD
    val packageName: String? = null,
    val appName: String? = null,
    val content: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class GunlukGorev(
    val id: String = UUID.randomUUID().toString(),
    val dateIso: String, // YYYY-MM-DD
    val type: GorevTuru,
    val title: String,
    val packageName: String? = null,
    val appName: String? = null,
    val targetMinutes: Int = 0,
    val baseXp: Int = 60,
    val difficultyMultiplier: Double = 1.0,
    val pastAvgMinutes: Int = 0,
    val manualCompleted: Boolean = false,
    val manualAnswer: Boolean? = null, // null = bekleniyor, true = yaptim, false = yapamadim
    val outcomeCompleted: Boolean? = null
)

@Serializable
data class WebSiteKullanimKaydi(
    val dateIso: String,
    val domain: String,
    val totalMillis: Long
)

@Serializable
data class SaatlikUygulamaKaydi(
    val packageName: String,
    val appName: String,
    val totalMillis: Long
)

@Serializable
data class GunlukSaatlikKullanimKaydi(
    val dateIso: String, // YYYY-MM-DD
    val totalMillis: Long,
    val hourlyMillis: List<Long> = List(24) { 0L },
    val appsByHour: Map<Int, List<SaatlikUygulamaKaydi>> = emptyMap(),
    val unlockCount: Int = 0,
    val recordedAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class HaftalikUygulamaOzeti(
    val packageName: String,
    val appName: String,
    val totalMinutes: Int
)

@Serializable
data class HaftalikRaporKaydi(
    val weekStartIso: String, // Pazartesi YYYY-MM-DD
    val weekEndIso: String,   // Pazar YYYY-MM-DD
    val totalMinutes: Int,
    val dailyAvgMinutes: Int,
    val topApps: List<HaftalikUygulamaOzeti> = emptyList(),
    val recordedAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class SonraBakNotu(
    val id: String = UUID.randomUUID().toString(),
    val dateIso: String, // YYYY-MM-DD
    val createdAtMillis: Long = System.currentTimeMillis(),
    val appPackage: String? = null,
    val appName: String? = null,
    val content: String,
    val neededLater: Boolean? = null // null = bekleniyor, true = bakildi, false = gerek kalmadi
)

@Serializable
data class KullaniciHedefleri(
    val isConfigured: Boolean = false,
    val dailyScreenGoalMinutes: Int = 120,
    val maxDailyUnlocksGoal: Int = 35,
    val zeroIncognitoGoal: Boolean = true,
    val focusPurpose: String = "",
    val appMinuteGoals: Map<String, Int> = emptyMap()
)

@Serializable
data class UygulamaDurumu(
    val userGoals: KullaniciHedefleri = KullaniciHedefleri(),
    val rules: List<EngelKurali> = emptyList(),
    val modes: List<OzelMod> = defaultModes(),
    val groups: List<UygulamaGrubu> = emptyList(),
    val messages: List<OzelMesaj> = defaultMessages(),
    val notes: List<GunlukNot> = emptyList(),
    val laterBox: List<SonraBakNotu> = emptyList(),
    val quests: List<GunlukGorev> = emptyList(),
    val websiteUsage: List<WebSiteKullanimKaydi> = emptyList(),
    val events: List<EngelOlayi> = emptyList(),
    val totalResistedCount: Int? = null,
    val totalEmergencyCount: Int? = null,
    val totalBlockEventCount: Int? = null,
    val totalIncognitoBlockedCount: Int? = null,
    val dailyScoreSnapshots: List<GunlukPuanKaydi> = emptyList(),
    val dailyHourlySnapshots: List<GunlukSaatlikKullanimKaydi> = emptyList(),
    val weeklyReports: List<HaftalikRaporKaydi> = emptyList(),
    val unlockedBadgeIds: Set<String> = emptySet(),
    val temporaryUnlocks: List<GeciciKilitAcma> = emptyList(),
    val focusSession: OdakOturumu = OdakOturumu(),
    val settings: UygulamaAyarlari = UygulamaAyarlari()
) {
    companion object {
        const val DEFAULT_GENERAL_MSG_ID = "msg_default_general"
        const val DEFAULT_INCOGNITO_MSG_ID = "msg_default_incognito"

        fun defaultMessages(): List<OzelMesaj> = listOf(
            OzelMesaj(
                id = DEFAULT_GENERAL_MSG_ID,
                title = "Genel Mesajım",
                body = "Şu an sadece sıkıldığın için bakıyorsun. Telefonu bırak, nefes al ve hedefine dön.",
                isDefault = true
            ),
            OzelMesaj(
                id = DEFAULT_INCOGNITO_MSG_ID,
                title = "Gizli Sekme Mesajım",
                body = "Gizli sekme açmak istediğin an kendini en çok kandırdığın andır. Kapat ve uzaklaş.",
                isIncognitoDefault = true
            )
        )

        fun defaultModes(): List<OzelMod> = listOf(
            OzelMod(
                id = "mode_focus_default",
                name = "Derin Odak",
                description = "Ders veya iş sırasında dikkat dağıtıcıları susturur",
                packageNames = emptyList(),
                active = false
            ),
            OzelMod(
                id = "mode_sleep_default",
                name = "Gece Modu",
                description = "23:00 - 07:00 arası ekranı sakinleştirir",
                scheduleEnabled = true,
                scheduleStartMinute = 23 * 60,
                scheduleEndMinute = 7 * 60,
                active = false
            )
        )
    }
}

data class YukluUygulamaBilgisi(
    val packageName: String,
    val appName: String
)

data class GunlukKullanim(
    val dayLabel: String,
    val totalMillis: Long,
    val isToday: Boolean
)

data class UygulamaKullanimIstatistigi(
    val packageName: String,
    val appName: String,
    val totalMillis: Long,
    val launchCount: Int,
    val isWebsite: Boolean = false
)

data class SaatlikKullanimNoktasi(
    val hour: Int, // 0..23
    val minutes: Float
)

data class AralikKullanimRaporu(
    val totalMillis: Long,
    val apps: List<UygulamaKullanimIstatistigi>,
    val hourlyPoints: List<SaatlikKullanimNoktasi>,
    val appsByHour: Map<Int, List<UygulamaKullanimIstatistigi>> = emptyMap(),
    val totalHourlyMillis: List<Long> = List(24) { 0L },
    val totalAppsByHour: Map<Int, List<UygulamaKullanimIstatistigi>> = emptyMap(),
    val unlockCount: Int,
    val hourlyDataAvailable: Boolean = false,
    val eventTotalMillis: Long = 0L,
    val usageStatsTotalMillis: Long? = null
)

data class EngelKarari(
    val targetKey: String,
    val targetType: KuralHedefTuru,
    val targetValue: String,
    val displayName: String,
    val reasonSubtitle: String,
    val messageBody: String,
    val allowEmergencyUnlock: Boolean,
    val todayAttempts: Int,
    val todayUsageMinutes: Int
)
