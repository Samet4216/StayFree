package com.freetime.app.veri

import androidx.compose.ui.graphics.Color
import com.freetime.app.arayuz.tema.NadirlikSiradan
import com.freetime.app.arayuz.tema.NadirlikSiradanArkaPlan
import com.freetime.app.arayuz.tema.NadirlikDestansi
import com.freetime.app.arayuz.tema.NadirlikDestansiArkaPlan
import com.freetime.app.arayuz.tema.NadirlikEfsanevi
import com.freetime.app.arayuz.tema.NadirlikEfsaneviArkaPlan
import com.freetime.app.arayuz.tema.NadirlikMitik
import com.freetime.app.arayuz.tema.NadirlikMitikArkaPlan
import com.freetime.app.arayuz.tema.NadirlikNadir
import com.freetime.app.arayuz.tema.NadirlikNadirArkaPlan

enum class Nadirlik(
    val label: String,
    val color: Color,
    val bgColor: Color
) {
    SIRADAN("Sıradan", NadirlikSiradan, NadirlikSiradanArkaPlan),
    NADIR("Nadir", NadirlikNadir, NadirlikNadirArkaPlan),
    DESTANSI("Destansı", NadirlikDestansi, NadirlikDestansiArkaPlan),
    EFSANEVI("Efsanevi", NadirlikEfsanevi, NadirlikEfsaneviArkaPlan),
    MITIK("Mitik", NadirlikMitik, NadirlikMitikArkaPlan);

    companion object {
        fun fromMultiplier(multiplier: Double): Nadirlik = when {
            multiplier >= 3.4 -> MITIK
            multiplier >= 2.6 -> EFSANEVI
            multiplier >= 1.9 -> DESTANSI
            multiplier >= 1.4 -> NADIR
            else -> SIRADAN
        }
    }
}

enum class RozetKategorisi(val label: String) {
    ALL("Tümü"),
    IRADE("İrade"),
    GIZLI_SEKME("Gizli Sekme"),
    SEVIYE("Seviye & XP"),
    GOREVLER("Görevler"),
    VERIMLILIK("Verimlilik"),
    NOTLAR("Notlar"),
    KURALLAR("Kurallar"),
    MESAJLAR("Mesajlar"),
    DISIPLIN("Disiplin"),
    OZEL("Özel")
}

data class RozetOgesi(
    val id: String,
    val title: String,
    val description: String,
    val category: RozetKategorisi,
    val rarity: Nadirlik,
    val current: Int,
    val target: Int,
    val unlocked: Boolean
)

data class RozetMetrikleri(
    val state: UygulamaDurumu,
    val totalResisted: Int,
    val todayResisted: Int,
    val totalIncognitoBlocked: Int,
    val todayIncognitoBlocked: Int,
    val totalXp: Int,
    val level: Int,
    val totalQuestsCreated: Int,
    val totalQuestsCompleted: Int,
    val todayQuestsCompleted: Int,
    val maxCompletedMultiplier: Double,
    val hasRarityWin: Set<Nadirlik>,
    val efficiencyScore: Int,
    val isScoreRevealed: Boolean = false,
    val todayTotalMinutes: Int,
    val todayUnlocks: Int,
    val todayEmergencyCount: Int,
    val totalNotes: Int,
    val appSpecificNotes: Int,
    val appRulesCount: Int,
    val webRulesCount: Int,
    val customModesCount: Int,
    val groupsCount: Int,
    val activeAllPermissions: Boolean
)

object RozetKatalogu {

    private fun make(
        id: String,
        title: String,
        desc: String,
        cat: RozetKategorisi,
        rarity: Nadirlik,
        current: Int,
        target: Int,
        persistedUnlockedIds: Set<String> = emptySet()
    ): RozetOgesi {
        val safeTarget = target.coerceAtLeast(1)
        val wasPersisted = id in persistedUnlockedIds
        val effectiveUnlocked = wasPersisted || current >= safeTarget
        val clamped = if (effectiveUnlocked) safeTarget else current.coerceIn(0, safeTarget)
        return RozetOgesi(
            id = id,
            title = title,
            description = desc,
            category = cat,
            rarity = rarity,
            current = clamped,
            target = safeTarget,
            unlocked = effectiveUnlocked
        )
    }

    /**
     * Generates exactly 250 unique achievements (25 per category x 10 categories)
     * across 5 rarity tiers (Sıradan, Nadir, Destansı, Efsanevi, Mitik).
     */
    fun evaluateAll(m: RozetMetrikleri): List<RozetOgesi> {
        val persisted = m.state.unlockedBadgeIds
        val list = mutableListOf<RozetOgesi>()

        // =========================================================================
        // 1. İRADE & DÜRTÜ YENME (25 Rozet)
        // =========================================================================
        val willTiers = listOf(
            Triple(1, "İlk Kıvılcım", Nadirlik.SIRADAN),
            Triple(2, "İkinci Adım", Nadirlik.SIRADAN),
            Triple(3, "Duraksama", Nadirlik.SIRADAN),
            Triple(5, "İrade Kalkanı", Nadirlik.SIRADAN),
            Triple(8, "Geri Çekiliş", Nadirlik.SIRADAN),
            Triple(10, "Onluk Karar", Nadirlik.NADIR),
            Triple(15, "Sakin Refleks", Nadirlik.NADIR),
            Triple(20, "Zihin Freni", Nadirlik.NADIR),
            Triple(25, "Kaya Gibi", Nadirlik.NADIR),
            Triple(35, "Dürtü Söndürücü", Nadirlik.NADIR),
            Triple(50, "Zihin Kalesi", Nadirlik.DESTANSI),
            Triple(75, "Sarsılmaz Duvar", Nadirlik.DESTANSI),
            Triple(100, "Yüzüncü Zafer", Nadirlik.DESTANSI),
            Triple(150, "Çelik Sinir", Nadirlik.DESTANSI),
            Triple(200, "Kırılmaz Zincir", Nadirlik.DESTANSI),
            Triple(250, "İrade Şampiyonu", Nadirlik.EFSANEVI),
            Triple(350, "Sükûnet Ustası", Nadirlik.EFSANEVI),
            Triple(500, "Beş Yüz Zafer", Nadirlik.EFSANEVI),
            Triple(750, "Zihin Hükümdarı", Nadirlik.EFSANEVI),
            Triple(1000, "Binlik Efsane", Nadirlik.MITIK),
            Triple(1500, "Dürtü Avcısı", Nadirlik.MITIK),
            Triple(2000, "Özgür Zihin", Nadirlik.MITIK),
            Triple(3000, "İrade Tanrısı", Nadirlik.MITIK)
        )
        willTiers.forEachIndexed { i, (target, title, rar) ->
            list += make("will_${i + 1}", title, "Toplam $target dürtüyü yenip geri dön", RozetKategorisi.IRADE, rar, m.totalResisted, target)
        }
        list += make("will_day_5", "Günlük Direnç", "Tek bir günde 5 dürtüyü yen", RozetKategorisi.IRADE, Nadirlik.NADIR, m.todayResisted, 5)
        list += make("will_day_15", "Sarsılmaz Gün", "Tek bir günde 15 dürtüyü yen", RozetKategorisi.IRADE, Nadirlik.EFSANEVI, m.todayResisted, 15)

        // =========================================================================
        // 2. GİZLİ SEKME & ZİNCİR KIRMA (25 Rozet)
        // =========================================================================
        val incOn = if (m.state.settings.incognitoBlockEnabled) 1 else 0
        val defaultIncBody = UygulamaDurumu.defaultMessages()[1].body
        val customIncMsg = if (m.state.messages.find { it.isIncognitoDefault }?.body != defaultIncBody) 1 else 0
        val incLongMsg = if ((m.state.messages.find { it.isIncognitoDefault }?.body?.length ?: 0) >= 80) 1 else 0

        list += make("inc_on", "Gölge Nöbetçisi", "Gizli sekme koruması açıkken ilk izni aktif et", RozetKategorisi.GIZLI_SEKME, Nadirlik.SIRADAN, if (incOn == 1 && m.activeAllPermissions) 1 else 0, 1)
        list += make("inc_msg", "Kendi Uyarın", "Gizli sekme mesajını kendine göre yaz", RozetKategorisi.GIZLI_SEKME, Nadirlik.SIRADAN, customIncMsg, 1)
        list += make("inc_long_msg", "Derin Hatırlatma", "Gizli sekme için 80+ karakterlik mesaj yaz", RozetKategorisi.GIZLI_SEKME, Nadirlik.NADIR, if (customIncMsg == 1 && incLongMsg == 1) 1 else 0, 1)
        list += make("inc_clean_day", "Tertemiz Zihin", "Akşam 21:00'de 0 acil durumla günü bitir", RozetKategorisi.GIZLI_SEKME, Nadirlik.NADIR, if (incOn == 1 && m.isScoreRevealed && m.todayTotalMinutes > 0 && m.todayEmergencyCount == 0) 1 else 0, 1)
        list += make("inc_zero_today", "Gölgesiz Gün", "Akşam 21:00'de 0 gizli sekme ile günü bitir", RozetKategorisi.GIZLI_SEKME, Nadirlik.SIRADAN, if (incOn == 1 && m.isScoreRevealed && m.todayTotalMinutes > 0 && m.todayIncognitoBlocked == 0) 1 else 0, 1)

        val incCounts = listOf(
            Triple(1, "İlk Kapı Kapandı", Nadirlik.SIRADAN),
            Triple(2, "İkinci Kilit", Nadirlik.SIRADAN),
            Triple(3, "Üçlü Engel", Nadirlik.SIRADAN),
            Triple(5, "Karanlık Kalkanı", Nadirlik.NADIR),
            Triple(8, "Gölge Kesici", Nadirlik.NADIR),
            Triple(10, "Gölge Avcısı", Nadirlik.NADIR),
            Triple(15, "Sekme Söndürücü", Nadirlik.NADIR),
            Triple(20, "Karanlığı Aş", Nadirlik.DESTANSI),
            Triple(25, "Görünmezlik Kıran", Nadirlik.DESTANSI),
            Triple(35, "Gizli Kalkan", Nadirlik.DESTANSI),
            Triple(50, "Gece Muhafızı", Nadirlik.DESTANSI),
            Triple(75, "Işık Kulesi", Nadirlik.EFSANEVI),
            Triple(100, "Yüzüncü Kilit", Nadirlik.EFSANEVI),
            Triple(150, "Zincir Kıran", Nadirlik.EFSANEVI),
            Triple(200, "Sıfır Gölgeler", Nadirlik.EFSANEVI),
            Triple(300, "Aydınlık Zihin", Nadirlik.MITIK),
            Triple(500, "Mutlak Özgürlük", Nadirlik.MITIK),
            Triple(750, "Gölge Fatihi", Nadirlik.MITIK),
            Triple(1000, "Işık Efsanesi", Nadirlik.MITIK)
        )
        incCounts.forEachIndexed { i, (target, title, rar) ->
            list += make("inc_c_${i + 1}", title, "$target gizli sekme girişimini otomatik kapat", RozetKategorisi.GIZLI_SEKME, rar, m.totalIncognitoBlocked, target)
        }
        list += make("inc_today_3", "Gece Direnişi", "Aynı günde 3 gizli sekme dürtüsünü atlat", RozetKategorisi.GIZLI_SEKME, Nadirlik.DESTANSI, m.todayIncognitoBlocked, 3)

        // =========================================================================
        // 3. SEVİYE & XP YOLCULUĞU (25 Rozet)
        // =========================================================================
        val lvlTiers = listOf(
            Triple(2, "Başlangıç Çırağı", Nadirlik.SIRADAN),
            Triple(3, "Odak Yolcusu", Nadirlik.SIRADAN),
            Triple(4, "İstikrarlı Adım", Nadirlik.SIRADAN),
            Triple(5, "Zaman Bekçisi", Nadirlik.SIRADAN),
            Triple(6, "Sakin Ritim", Nadirlik.NADIR),
            Triple(8, "Disiplin Mimarı", Nadirlik.NADIR),
            Triple(10, "Çift Hane", Nadirlik.NADIR),
            Triple(12, "Odak Kaptanı", Nadirlik.NADIR),
            Triple(15, "Usta Stratejist", Nadirlik.DESTANSI),
            Triple(18, "Derin Bilinç", Nadirlik.DESTANSI),
            Triple(20, "Denge Lordu", Nadirlik.DESTANSI),
            Triple(25, "Çeyrek Asır", Nadirlik.EFSANEVI),
            Triple(30, "Büyük Üstat", Nadirlik.EFSANEVI),
            Triple(40, "Zaman Bükücü", Nadirlik.EFSANEVI),
            Triple(50, "Ölümsüz Odak", Nadirlik.MITIK),
            Triple(75, "Efsanevi Bilge", Nadirlik.MITIK),
            Triple(100, "Yüzüncü Seviye", Nadirlik.MITIK)
        )
        lvlTiers.forEach { (lvl, title, rar) ->
            list += make("lvl_$lvl", title, "Seviye $lvl barajına ulaş", RozetKategorisi.SEVIYE, rar, m.level, lvl)
        }
        val xpTiers = listOf(
            Triple(100, "İlk Yüzlük XP", Nadirlik.SIRADAN),
            Triple(250, "İlk Seviye Atlama", Nadirlik.SIRADAN),
            Triple(500, "500 XP Denge", Nadirlik.NADIR),
            Triple(1000, "1.000 XP Kilidi", Nadirlik.NADIR),
            Triple(2500, "2.500 XP Ustalık", Nadirlik.DESTANSI),
            Triple(5000, "5.000 XP Zirve", Nadirlik.EFSANEVI),
            Triple(10000, "10.000 XP Efsane", Nadirlik.MITIK),
            Triple(25000, "25.000 XP Mitik", Nadirlik.MITIK)
        )
        xpTiers.forEach { (xp, title, rar) ->
            list += make("xp_$xp", title, "Toplam $xp XP biriktir", RozetKategorisi.SEVIYE, rar, m.totalXp, xp)
        }

        // =========================================================================
        // 4. GÖREVLER & ENDER ZORLUKLAR (25 Rozet)
        // =========================================================================
        list += make("q_cr_1", "İlk Söz", "İlk görevini oluştur", RozetKategorisi.GOREVLER, Nadirlik.SIRADAN, m.totalQuestsCreated, 1)
        list += make("q_cr_5", "Planlı Zihin", "Toplam 5 görev oluştur", RozetKategorisi.GOREVLER, Nadirlik.SIRADAN, m.totalQuestsCreated, 5)
        list += make("q_cr_15", "Görev Tasarımcısı", "Toplam 15 görev oluştur", RozetKategorisi.GOREVLER, Nadirlik.NADIR, m.totalQuestsCreated, 15)
        list += make("q_cr_40", "Hedef Koleksiyoncusu", "Toplam 40 görev oluştur", RozetKategorisi.GOREVLER, Nadirlik.DESTANSI, m.totalQuestsCreated, 40)
        list += make("q_cr_100", "Yüz Hedef", "Toplam 100 görev oluştur", RozetKategorisi.GOREVLER, Nadirlik.EFSANEVI, m.totalQuestsCreated, 100)

        val qDoneTiers = listOf(
            Triple(1, "Sözünün Eri", Nadirlik.SIRADAN),
            Triple(2, "İkili Başarı", Nadirlik.SIRADAN),
            Triple(3, "Üçte Üç", Nadirlik.SIRADAN),
            Triple(5, "Beşli Seri", Nadirlik.NADIR),
            Triple(10, "Onluk Disiplin", Nadirlik.NADIR),
            Triple(15, "Kararlı Adımlar", Nadirlik.NADIR),
            Triple(25, "Görev Avcısı", Nadirlik.DESTANSI),
            Triple(40, "Sarsılmaz Söz", Nadirlik.DESTANSI),
            Triple(50, "Yarım Yüz", Nadirlik.DESTANSI),
            Triple(75, "Görev Ustası", Nadirlik.EFSANEVI),
            Triple(100, "Yüz Görev Efsanesi", Nadirlik.EFSANEVI),
            Triple(200, "İki Yüz Zafer", Nadirlik.MITIK),
            Triple(365, "Bir Yılın Disiplini", Nadirlik.MITIK)
        )
        qDoneTiers.forEach { (cnt, title, rar) ->
            list += make("q_done_$cnt", title, "Toplam $cnt görevi başarıyla tamamla", RozetKategorisi.GOREVLER, rar, m.totalQuestsCompleted, cnt)
        }
        list += make("q_rar_common", "Sıradan Başlangıç", "Sıradan bir görevi tamamla", RozetKategorisi.GOREVLER, Nadirlik.SIRADAN, if (Nadirlik.SIRADAN in m.hasRarityWin) 1 else 0, 1)
        list += make("q_rar_rare", "Nadir Zafer", "Nadir (1.4x+) bir görevi başar", RozetKategorisi.GOREVLER, Nadirlik.NADIR, if (Nadirlik.NADIR in m.hasRarityWin || m.maxCompletedMultiplier >= 1.4) 1 else 0, 1)
        list += make("q_rar_epic", "Destansı Mücadele", "Destansı (1.9x+) bir görevi başar", RozetKategorisi.GOREVLER, Nadirlik.DESTANSI, if (Nadirlik.DESTANSI in m.hasRarityWin || m.maxCompletedMultiplier >= 1.9) 1 else 0, 1)
        list += make("q_rar_legend", "Efsanevi Meydan Okuma", "Efsanevi (2.6x+) bir görevi başar", RozetKategorisi.GOREVLER, Nadirlik.EFSANEVI, if (Nadirlik.EFSANEVI in m.hasRarityWin || m.maxCompletedMultiplier >= 2.6) 1 else 0, 1)
        list += make("q_rar_mythic", "Mitik Fatih", "Mitik (3.4x+) bir görevi başar", RozetKategorisi.GOREVLER, Nadirlik.MITIK, if (Nadirlik.MITIK in m.hasRarityWin || m.maxCompletedMultiplier >= 3.4) 1 else 0, 1)
        list += make("q_day_3", "Üçlü Günlük Combo", "Tek günde 3 görevi birden koru", RozetKategorisi.GOREVLER, Nadirlik.DESTANSI, m.todayQuestsCompleted, 3)
        list += make("q_day_5", "Tam Beşli Gün", "Tek günde 5 görevi birden koru", RozetKategorisi.GOREVLER, Nadirlik.EFSANEVI, m.todayQuestsCompleted, 5)

        // =========================================================================
        // 5. VERİMLİLİK & EKRAN DİSİPLİNİ (25 Rozet)
        // =========================================================================
        val effTiers = listOf(
            Triple(500, "Dengeli Başlangıç", Nadirlik.SIRADAN),
            Triple(550, "Isınma Turu", Nadirlik.SIRADAN),
            Triple(600, "Yukarı İvme", Nadirlik.SIRADAN),
            Triple(650, "Odak Çizgisi", Nadirlik.NADIR),
            Triple(700, "Güçlü Tempo", Nadirlik.NADIR),
            Triple(750, "Yedi Yüz Elli Barajı", Nadirlik.NADIR),
            Triple(800, "Lazer Odak", Nadirlik.DESTANSI),
            Triple(850, "Keskin Zihin", Nadirlik.DESTANSI),
            Triple(900, "Dokuz Yüzlük Gün", Nadirlik.EFSANEVI),
            Triple(930, "Zirve Verim", Nadirlik.EFSANEVI),
            Triple(960, "Mükemmel Denge", Nadirlik.MITIK),
            Triple(990, "Kusursuz Gün", Nadirlik.MITIK)
        )
        val bestHistoricalScore = m.state.dailyScoreSnapshots.maxOfOrNull { it.result.points } ?: 0
        val revealedPoints = maxOf(
            if (m.isScoreRevealed && m.todayTotalMinutes > 0) m.efficiencyScore else 0,
            bestHistoricalScore
        )
        effTiers.forEach { (score, title, rar) ->
            list += make("eff_$score", title, "21:00 değerlendirmesinde $score+ puana ulaş", RozetKategorisi.VERIMLILIK, rar, revealedPoints, score, persisted)
        }
        val screenCaps = listOf(
            Triple(300, "5 Saat Altı", Nadirlik.SIRADAN),
            Triple(240, "4 Saat Sınırı", Nadirlik.SIRADAN),
            Triple(180, "3 Saat Dengesi", Nadirlik.SIRADAN),
            Triple(150, "2.5 Saat Sınırı", Nadirlik.NADIR),
            Triple(120, "2 Saatlik Özgürlük", Nadirlik.NADIR),
            Triple(90, "90 Dakika Kuralı", Nadirlik.DESTANSI),
            Triple(60, "1 Saat Minimalist", Nadirlik.DESTANSI),
            Triple(45, "45 Dakika Ustası", Nadirlik.EFSANEVI),
            Triple(30, "Dijital Keşiş", Nadirlik.EFSANEVI),
            Triple(15, "Ultra Detoks", Nadirlik.MITIK)
        )
        screenCaps.forEach { (cap, title, rar) ->
            list += make("scr_$cap", title, "21:00'e kadar ekran süreni $cap dk altında tut", RozetKategorisi.VERIMLILIK, rar, if (m.isScoreRevealed && m.todayTotalMinutes in 1..cap) 1 else 0, 1)
        }
        list += make("unl_40", "Az Bakış", "21:00'e kadar 40'tan az ekran açma", RozetKategorisi.VERIMLILIK, Nadirlik.SIRADAN, if (m.isScoreRevealed && m.todayUnlocks in 1..39) 1 else 0, 1)
        list += make("unl_20", "Sakin Eller", "21:00'e kadar 20'den az ekran açma", RozetKategorisi.VERIMLILIK, Nadirlik.NADIR, if (m.isScoreRevealed && m.todayUnlocks in 1..19) 1 else 0, 1)
        list += make("unl_10", "Zen Telefon", "21:00'e kadar 10'dan az ekran açma", RozetKategorisi.VERIMLILIK, Nadirlik.DESTANSI, if (m.isScoreRevealed && m.todayUnlocks in 1..9) 1 else 0, 1)

        // =========================================================================
        // 6. FARKINDALIK & NOTLAR (25 Rozet)
        // =========================================================================
        val noteTiers = listOf(
            Triple(1, "İlk Satır", Nadirlik.SIRADAN),
            Triple(2, "İkinci Not", Nadirlik.SIRADAN),
            Triple(3, "İç Ses", Nadirlik.SIRADAN),
            Triple(5, "Farkındalık Günlüğü", Nadirlik.SIRADAN),
            Triple(8, "Düşünce Kıvılcımı", Nadirlik.NADIR),
            Triple(10, "Kendini Tanı", Nadirlik.NADIR),
            Triple(15, "Yansıma Defteri", Nadirlik.NADIR),
            Triple(20, "Öz Disiplin Yazarı", Nadirlik.NADIR),
            Triple(30, "Aylık Günlük", Nadirlik.DESTANSI),
            Triple(40, "Düşünce Arşivi", Nadirlik.DESTANSI),
            Triple(50, "Bilge Günlük", Nadirlik.DESTANSI),
            Triple(65, "Zihin Kayıtları", Nadirlik.EFSANEVI),
            Triple(80, "Derin Gözlemci", Nadirlik.EFSANEVI),
            Triple(100, "Yüz Sayfalık Bilgelik", Nadirlik.EFSANEVI),
            Triple(150, "Farkındalık Ustası", Nadirlik.MITIK),
            Triple(200, "Büyük Yazar", Nadirlik.MITIK),
            Triple(365, "Yıllık Öz Farkındalık", Nadirlik.MITIK)
        )
        noteTiers.forEach { (cnt, title, rar) ->
            list += make("note_$cnt", title, "Toplam $cnt hatırlatıcı not yaz", RozetKategorisi.NOTLAR, rar, m.totalNotes, cnt)
        }
        val appNoteTiers = listOf(
            Triple(1, "Uygulama Aynası", Nadirlik.SIRADAN),
            Triple(3, "Hedefli Farkındalık", Nadirlik.SIRADAN),
            Triple(5, "Alışkanlık Analisti", Nadirlik.NADIR),
            Triple(10, "Kök Sebep Avcısı", Nadirlik.NADIR),
            Triple(20, "Davranış Uzmanı", Nadirlik.DESTANSI),
            Triple(35, "Zihin Dedektifi", Nadirlik.EFSANEVI),
            Triple(50, "Kendinin Koçu", Nadirlik.EFSANEVI),
            Triple(100, "Öz Gözlem Efsanesi", Nadirlik.MITIK)
        )
        appNoteTiers.forEach { (cnt, title, rar) ->
            list += make("anote_$cnt", title, "Uygulama detayından $cnt özel not ekle", RozetKategorisi.NOTLAR, rar, m.appSpecificNotes, cnt)
        }

        // =========================================================================
        // 7. KURAL & SİSTEM MİMARI (25 Rozet)
        // =========================================================================
        val shortsOn = if (m.state.settings.youtubeShortsBlockEnabled) 1 else 0
        val reelsOn = if (m.state.settings.instagramReelsBlockEnabled) 1 else 0
        val exploreOn = if (m.state.settings.instagramExploreBlockEnabled) 1 else 0
        val schedCount = m.state.rules.count { it.mode == KuralModu.SCHEDULE }
        val dailyLimCount = m.state.rules.count { it.mode == KuralModu.DAILY_LIMIT }
        val fullBlkCount = m.state.rules.count { it.mode == KuralModu.FULL_BLOCK }
        val kwCount = m.state.rules.count { it.targetType == KuralHedefTuru.KEYWORD }

        list += make("r_app_1", "İlk Sınır", "İlk uygulama kuralını oluştur", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, m.appRulesCount, 1)
        list += make("r_app_2", "Çifte Koruma", "2 uygulamaya kural koy", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, m.appRulesCount, 2)
        list += make("r_app_3", "Üçlü Kalkan", "3 uygulamaya kural koy", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, m.appRulesCount, 3)
        list += make("r_app_5", "Sınır Mimarı", "5 uygulamaya kural koy", RozetKategorisi.KURALLAR, Nadirlik.NADIR, m.appRulesCount, 5)
        list += make("r_app_8", "Sekizli Kale", "8 uygulamaya kural koy", RozetKategorisi.KURALLAR, Nadirlik.DESTANSI, m.appRulesCount, 8)
        list += make("r_app_12", "Tam Kontrol", "12 uygulamaya kural koy", RozetKategorisi.KURALLAR, Nadirlik.EFSANEVI, m.appRulesCount, 12)
        list += make("r_app_20", "Mutlak Sınır", "20 uygulamaya kural koy", RozetKategorisi.KURALLAR, Nadirlik.MITIK, m.appRulesCount, 20)

        list += make("r_web_1", "Web Filtresi", "İlk yasaklı site veya kelimeyi ekle", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, m.webRulesCount, 1)
        list += make("r_web_3", "Üçlü Web Kalkanı", "3 yasaklı site/kelime ekle", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, m.webRulesCount, 3)
        list += make("r_web_5", "Temiz Tarayıcı", "5 yasaklı site/kelime ekle", RozetKategorisi.KURALLAR, Nadirlik.NADIR, m.webRulesCount, 5)
        list += make("r_web_10", "Berrak İnternet", "10 yasaklı site/kelime ekle", RozetKategorisi.KURALLAR, Nadirlik.DESTANSI, m.webRulesCount, 10)
        list += make("r_web_20", "Sıfır Dikkat Dağıtıcı", "20 yasaklı site/kelime ekle", RozetKategorisi.KURALLAR, Nadirlik.EFSANEVI, m.webRulesCount, 20)
        list += make("r_kw_1", "Kelime Avcısı", "İlk yasaklı arama kelimesini ekle", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, kwCount, 1)
        list += make("r_kw_5", "Arama Kalkanı", "5 yasaklı arama kelimesi ekle", RozetKategorisi.KURALLAR, Nadirlik.NADIR, kwCount, 5)

        list += make("r_shorts", "Shorts Kesici", "YouTube Shorts engelini aç", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, shortsOn, 1)
        list += make("r_reels", "Reels Durdurucu", "Instagram Reels engelini aç", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, reelsOn, 1)
        list += make("r_explore", "Keşfet Kapalı", "Instagram Keşfet engelini aç", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, exploreOn, 1)
        list += make("r_dopamine", "Kısa Video Panzeri", "Shorts, Reels ve Keşfet'in 3'ünü birden aç", RozetKategorisi.KURALLAR, Nadirlik.DESTANSI, shortsOn + reelsOn + exploreOn, 3)

        list += make("r_grp_1", "İlk Grup", "İlk ortak limitli uygulama grubunu oluştur", RozetKategorisi.KURALLAR, Nadirlik.NADIR, m.groupsCount, 1)
        list += make("r_grp_3", "Grup Stratejisti", "3 uygulama grubu oluştur", RozetKategorisi.KURALLAR, Nadirlik.DESTANSI, m.groupsCount, 3)
        list += make("r_mode_3", "Mod Ustası", "3 özel mod oluştur", RozetKategorisi.KURALLAR, Nadirlik.NADIR, m.customModesCount, 3)
        list += make("r_mode_5", "Mod Koleksiyonu", "5 özel mod oluştur", RozetKategorisi.KURALLAR, Nadirlik.DESTANSI, m.customModesCount, 5)
        list += make("r_sched_1", "Saatli Disiplin", "Saat aralığı kuralı oluştur", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, schedCount, 1)
        list += make("r_dlim_1", "Dakika Ölçer", "Günlük dakika limiti kuralı oluştur", RozetKategorisi.KURALLAR, Nadirlik.SIRADAN, dailyLimCount, 1)
        list += make("r_full_3", "Sert Duvar", "3 uygulamaya tam engel koy", RozetKategorisi.KURALLAR, Nadirlik.NADIR, fullBlkCount, 3)

        // =========================================================================
        // 8. KENDİNE MESAJLAR (25 Rozet)
        // =========================================================================
        val defaultGenBody = UygulamaDurumu.defaultMessages()[0].body
        val customGenMsg = if (m.state.messages.find { it.isDefault }?.body != defaultGenBody) 1 else 0
        val extraMsgs = m.state.messages.count { !it.isDefault && !it.isIncognitoDefault }
        val totalMsgs = m.state.messages.size
        val boundRules = m.state.rules.count { it.customMessageId != null }

        list += make("m_gen", "Kendi Sesin", "Genel uyarı mesajını özelleştir", RozetKategorisi.MESAJLAR, Nadirlik.SIRADAN, customGenMsg, 1)
        list += make("m_both", "Çift Ses", "Hem genel hem gizli sekme mesajını özelleştir", RozetKategorisi.MESAJLAR, Nadirlik.NADIR, customGenMsg + customIncMsg, 2)
        list += make("m_ex_1", "İlk Özel Mesaj", "1 özel uyarı mesajı ekle", RozetKategorisi.MESAJLAR, Nadirlik.SIRADAN, extraMsgs, 1)
        list += make("m_ex_2", "İki Farklı Bakış", "2 özel uyarı mesajı ekle", RozetKategorisi.MESAJLAR, Nadirlik.SIRADAN, extraMsgs, 2)
        list += make("m_ex_3", "Üçlü Hatırlatıcı", "3 özel uyarı mesajı ekle", RozetKategorisi.MESAJLAR, Nadirlik.NADIR, extraMsgs, 3)
        list += make("m_ex_5", "Mentor Kütüphanesi", "5 özel uyarı mesajı ekle", RozetKategorisi.MESAJLAR, Nadirlik.NADIR, extraMsgs, 5)
        list += make("m_ex_8", "Söz Koleksiyonu", "8 özel uyarı mesajı ekle", RozetKategorisi.MESAJLAR, Nadirlik.DESTANSI, extraMsgs, 8)
        list += make("m_ex_10", "Bilge Kütüphane", "10 özel uyarı mesajı ekle", RozetKategorisi.MESAJLAR, Nadirlik.DESTANSI, extraMsgs, 10)
        list += make("m_ex_15", "Kişisel Manifesto", "15 özel uyarı mesajı ekle", RozetKategorisi.MESAJLAR, Nadirlik.EFSANEVI, extraMsgs, 15)
        list += make("m_ex_25", "İçsel Rehber", "25 özel uyarı mesajı ekle", RozetKategorisi.MESAJLAR, Nadirlik.MITIK, extraMsgs, 25)

        val userAuthoredMaxLen = m.state.messages
            .filter { (!it.isDefault && !it.isIncognitoDefault) || (it.isDefault && customGenMsg == 1) || (it.isIncognitoDefault && customIncMsg == 1) }
            .maxOfOrNull { it.body.length } ?: 0
        list += make("m_len_50", "Net Cümle", "50+ karakterlik kendi uyarı mesajını yaz", RozetKategorisi.MESAJLAR, Nadirlik.SIRADAN, userAuthoredMaxLen, 50)
        list += make("m_len_100", "Gelecekten Mektup", "100+ karakterlik derin bir mesaj yaz", RozetKategorisi.MESAJLAR, Nadirlik.NADIR, userAuthoredMaxLen, 100)
        list += make("m_len_180", "Uzun Yüzleşme", "180+ karakterlik güçlü bir mesaj yaz", RozetKategorisi.MESAJLAR, Nadirlik.DESTANSI, userAuthoredMaxLen, 180)
        list += make("m_len_250", "Manifesto", "250+ karakterlik kapsamlı bir mesaj yaz", RozetKategorisi.MESAJLAR, Nadirlik.EFSANEVI, userAuthoredMaxLen, 250)

        list += make("m_bind_1", "Nokta Atışı", "1 kurala özel mesaj bağla", RozetKategorisi.MESAJLAR, Nadirlik.SIRADAN, boundRules, 1)
        list += make("m_bind_2", "İkili Hedef", "2 kurala özel mesaj bağla", RozetKategorisi.MESAJLAR, Nadirlik.SIRADAN, boundRules, 2)
        list += make("m_bind_3", "Kişiselleştirilmiş Zırh", "3 kurala özel mesaj bağla", RozetKategorisi.MESAJLAR, Nadirlik.NADIR, boundRules, 3)
        list += make("m_bind_5", "Beşli Hatırlatıcı", "5 kurala özel mesaj bağla", RozetKategorisi.MESAJLAR, Nadirlik.DESTANSI, boundRules, 5)
        list += make("m_bind_10", "Tam Kişiselleştirme", "10 kurala özel mesaj bağla", RozetKategorisi.MESAJLAR, Nadirlik.EFSANEVI, boundRules, 10)

        list += make("m_tot_4", "Dört Mesaj", "Toplam 4 mesaja ulaş", RozetKategorisi.MESAJLAR, Nadirlik.SIRADAN, totalMsgs, 4)
        list += make("m_tot_7", "Yedi Bilgelik", "Toplam 7 mesaja ulaş", RozetKategorisi.MESAJLAR, Nadirlik.NADIR, totalMsgs, 7)
        list += make("m_tot_12", "On İki Hatırlatma", "Toplam 12 mesaja ulaş", RozetKategorisi.MESAJLAR, Nadirlik.DESTANSI, totalMsgs, 12)
        list += make("m_tot_20", "Yirmi İlke", "Toplam 20 mesaja ulaş", RozetKategorisi.MESAJLAR, Nadirlik.EFSANEVI, totalMsgs, 20)
        list += make("m_tot_30", "Otuz Öğüt", "Toplam 30 mesaja ulaş", RozetKategorisi.MESAJLAR, Nadirlik.MITIK, totalMsgs, 30)
        list += make("m_mode_msg", "Mod Mesajı", "En az 1 aktif mod + özel mesaj kullan", RozetKategorisi.MESAJLAR, Nadirlik.NADIR, if (m.state.modes.any { it.active } && extraMsgs > 0) 1 else 0, 1)

        // =========================================================================
        // 9. DİSİPLİN & ACİL DURUM KONTROLÜ (25 Rozet)
        // =========================================================================
        val s = m.state.settings
        val activeModes = m.state.modes.count { it.active }
        val totalEvents = m.state.totalBlockEventCount ?: m.state.events.size
        val totalEmergenciesAll = m.state.totalEmergencyCount
            ?: m.state.events.count { it.actionTaken == EngelAksiyonu.EMERGENCY_UNLOCKED }

        list += make("d_zero", "Sıfır Kaçış", "En az 1 görevle 21:00'e kadar acil durum kullanma", RozetKategorisi.DISIPLIN, Nadirlik.NADIR, if (m.isScoreRevealed && m.todayEmergencyCount == 0 && m.totalQuestsCreated > 0) 1 else 0, 1)
        list += make("d_wait_15", "On Beş Saniye", "15+ sn bekleme ile ilk engeli atlat", RozetKategorisi.DISIPLIN, Nadirlik.SIRADAN, if (s.emergencyWaitSeconds >= 15 && totalEvents >= 1) 1 else 0, 1)
        list += make("d_wait_30", "Sabır Taşı", "Acil durum beklemesini 30 sn yap", RozetKategorisi.DISIPLIN, Nadirlik.NADIR, if (s.emergencyWaitSeconds >= 30) 1 else 0, 1)
        list += make("d_lim_2", "Sıkı Limit", "Günlük acil durum hakkını 2 veya altına indir", RozetKategorisi.DISIPLIN, Nadirlik.NADIR, if (s.emergencyDailyLimit <= 2) 1 else 0, 1)
        list += make("d_lim_1", "Tek Kurşun", "Günlük acil durum hakkını 1'e indir", RozetKategorisi.DISIPLIN, Nadirlik.DESTANSI, if (s.emergencyDailyLimit <= 1) 1 else 0, 1)
        list += make("d_reason", "Bahane Yok", "Sebep zorunluluğu açıkken ilk engeli atlat", RozetKategorisi.DISIPLIN, Nadirlik.SIRADAN, if (s.requireEmergencyReason && totalEvents >= 1) 1 else 0, 1)
        list += make("d_dur_2", "Kısa Mola", "Varsayılan acil durum süresini 2 dk yap", RozetKategorisi.DISIPLIN, Nadirlik.NADIR, if (s.emergencyDefaultMinutes <= 2) 1 else 0, 1)
        list += make("d_hardcore", "Demir Ayarlar", "30 sn bekleme + 1 hak + 2 dk + sebep zorunlu", RozetKategorisi.DISIPLIN, Nadirlik.EFSANEVI, if (s.emergencyWaitSeconds >= 30 && s.emergencyDailyLimit <= 1 && s.emergencyDefaultMinutes <= 2 && s.requireEmergencyReason) 1 else 0, 1)

        list += make("d_mode_1", "Mod Başlatıcı", "1 özel modunu aktif et", RozetKategorisi.DISIPLIN, Nadirlik.SIRADAN, activeModes, 1)
        list += make("d_mode_2", "Çift Mod", "2 modu aynı anda aktif et", RozetKategorisi.DISIPLIN, Nadirlik.NADIR, activeModes, 2)
        list += make("d_mode_3", "Üçlü Kalkan Modu", "3 modu aynı anda aktif et", RozetKategorisi.DISIPLIN, Nadirlik.DESTANSI, activeModes, 3)

        list += make("d_ev_1", "İlk Karşılaşma", "Engel ekranıyla 1 kez karşılaş", RozetKategorisi.DISIPLIN, Nadirlik.SIRADAN, totalEvents, 1)
        list += make("d_ev_10", "On Farkındalık", "Engel ekranıyla 10 kez karşılaş", RozetKategorisi.DISIPLIN, Nadirlik.SIRADAN, totalEvents, 10)
        list += make("d_ev_50", "Elli Farkındalık", "Engel ekranıyla 50 kez karşılaş", RozetKategorisi.DISIPLIN, Nadirlik.NADIR, totalEvents, 50)
        list += make("d_ev_150", "Yüz Elli An", "Engel ekranıyla 150 kez karşılaş", RozetKategorisi.DISIPLIN, Nadirlik.DESTANSI, totalEvents, 150)
        list += make("d_ev_500", "Beş Yüz An", "Engel ekranıyla 500 kez karşılaş", RozetKategorisi.DISIPLIN, Nadirlik.EFSANEVI, totalEvents, 500)

        list += make("d_ratio_80", "Yüzde Seksen İrade", "10+ engelde %80+ vazgeçme oranı", RozetKategorisi.DISIPLIN, Nadirlik.NADIR, if (totalEvents >= 10 && m.totalResisted * 100 / totalEvents >= 80) 1 else 0, 1)
        list += make("d_ratio_90", "Yüzde Doksan İrade", "20+ engelde %90+ vazgeçme oranı", RozetKategorisi.DISIPLIN, Nadirlik.DESTANSI, if (totalEvents >= 20 && m.totalResisted * 100 / totalEvents >= 90) 1 else 0, 1)
        list += make("d_ratio_95", "Kusursuz İrade", "50+ engelde %95+ vazgeçme oranı", RozetKategorisi.DISIPLIN, Nadirlik.EFSANEVI, if (totalEvents >= 50 && m.totalResisted * 100 / totalEvents >= 95) 1 else 0, 1)
        list += make("d_no_em_ever", "Hiç Taviz Yok", "10+ dürtü yenip toplamda 0 acil durum kullan", RozetKategorisi.DISIPLIN, Nadirlik.EFSANEVI, if (m.totalResisted >= 10 && totalEmergenciesAll == 0) 1 else 0, 1)
        list += make("d_no_em_50", "Tavizsiz Efsane", "50+ dürtü yenip toplamda 0 acil durum kullan", RozetKategorisi.DISIPLIN, Nadirlik.MITIK, if (m.totalResisted >= 50 && totalEmergenciesAll == 0) 1 else 0, 1)
        list += make("d_today_1", "Bugünün İlk Zaferi", "Bugün en az 1 dürtüyü yen", RozetKategorisi.DISIPLIN, Nadirlik.SIRADAN, m.todayResisted, 1)
        list += make("d_today_3", "Günlük Üçlü", "Bugün 3 dürtüyü yen", RozetKategorisi.DISIPLIN, Nadirlik.NADIR, m.todayResisted, 3)
        list += make("d_today_10", "Fırtına Kalkanı", "Bugün 10 dürtüyü yen", RozetKategorisi.DISIPLIN, Nadirlik.DESTANSI, m.todayResisted, 10)
        list += make("d_today_25", "Yenilmez Gün", "Bugün 25 dürtüyü yen", RozetKategorisi.DISIPLIN, Nadirlik.MITIK, m.todayResisted, 25)

        // =========================================================================
        // 10. GİZLİLİK, ÖZGÜRLÜK & META KOLEKSİYON (25 Rozet)
        // =========================================================================
        val webDomainsTracked = m.state.websiteUsage.map { it.domain }.distinct().size
        list += make("sp_offline", "Veri Egemenliği", "İlk dürtünü yen veya ilk görevini tamamla", RozetKategorisi.OZEL, Nadirlik.SIRADAN, if (m.totalResisted >= 1 || m.totalQuestsCompleted >= 1) 1 else 0, 1)
        list += make("sp_freedom", "Zincirler Kırıldı", "İlk uygulama kuralını oluşturup yola çık", RozetKategorisi.OZEL, Nadirlik.SIRADAN, if (m.appRulesCount >= 1) 1 else 0, 1)
        list += make("sp_perms", "Tam Donanım", "4 temel sistem izninin tamamını aç", RozetKategorisi.OZEL, Nadirlik.NADIR, if (m.activeAllPermissions) 1 else 0, 1)
        list += make("sp_web_1", "Web Gözlemcisi", "Chrome'da ilk site kullanım kaydını topla", RozetKategorisi.OZEL, Nadirlik.SIRADAN, webDomainsTracked, 1)
        list += make("sp_web_5", "Beş Alan Adı", "Chrome'da 5 farklı site kullanımını takip et", RozetKategorisi.OZEL, Nadirlik.SIRADAN, webDomainsTracked, 5)
        list += make("sp_web_15", "Web Haritacısı", "Chrome'da 15 farklı site kullanımını takip et", RozetKategorisi.OZEL, Nadirlik.NADIR, webDomainsTracked, 15)
        list += make("sp_web_30", "Dijital Pusula", "Chrome'da 30 farklı site kullanımını takip et", RozetKategorisi.OZEL, Nadirlik.DESTANSI, webDomainsTracked, 30)
        list += make("sp_full_setup", "Hazır Kale", "İzinler tam + gizli sekme açık + 1 kural + 1 görev", RozetKategorisi.OZEL, Nadirlik.NADIR, if (m.activeAllPermissions && incOn == 1 && m.appRulesCount >= 1 && m.totalQuestsCreated >= 1) 1 else 0, 1)
        list += make("sp_minimal", "Dijital Denge", "En az 1 kural + 1 not + 1 görev + 700+ verim puanı", RozetKategorisi.OZEL, Nadirlik.DESTANSI, if (m.appRulesCount >= 1 && m.totalNotes >= 1 && m.totalQuestsCreated >= 1 && revealedPoints >= 700) 1 else 0, 1, persisted)
        list += make("sp_all_cats", "Çok Yönlü", "En az 6 farklı kategoriden rozet aç", RozetKategorisi.OZEL, Nadirlik.DESTANSI, list.filter { it.unlocked }.map { it.category }.distinct().size, 6, persisted)

        // Apply persisted unlocks to all base badges before computing meta collector achievements
        for (i in list.indices) {
            val b = list[i]
            if (!b.unlocked && b.id in persisted) {
                list[i] = b.copy(current = b.target, unlocked = true)
            }
        }

        // Meta collector achievements (15 meta tiers -> total = 250!).
        // Incrementally counts unlocked meta tiers too so meta_245 is mathematically reachable.
        var runningUnlocked = list.count { it.unlocked }
        val metaTiers = listOf(
            Triple(5, "İlk Beşli", Nadirlik.SIRADAN),
            Triple(10, "Rozet Avcısı", Nadirlik.SIRADAN),
            Triple(15, "Yükselen Koleksiyon", Nadirlik.SIRADAN),
            Triple(25, "Çeyrek Yüzlük", Nadirlik.NADIR),
            Triple(40, "Kırk Başarım", Nadirlik.NADIR),
            Triple(60, "Altmışlık Koleksiyon", Nadirlik.NADIR),
            Triple(80, "Seksenlik Zirve", Nadirlik.DESTANSI),
            Triple(100, "Yüz Rozet Kulübü", Nadirlik.DESTANSI),
            Triple(125, "Yarı Yol Efsanesi", Nadirlik.DESTANSI),
            Triple(150, "Yüz Elli Zafer", Nadirlik.EFSANEVI),
            Triple(175, "Büyük Koleksiyoncu", Nadirlik.EFSANEVI),
            Triple(200, "İki Yüzlük Üstat", Nadirlik.EFSANEVI),
            Triple(220, "Zirveye Ramak", Nadirlik.MITIK),
            Triple(235, "Mitik Koleksiyon", Nadirlik.MITIK),
            Triple(245, "FreeTime Ölümsüzü", Nadirlik.MITIK)
        )
        metaTiers.forEach { (cnt, title, rar) ->
            val badge = make("meta_$cnt", title, "Toplam $cnt rozet kilidini aç", RozetKategorisi.OZEL, rar, runningUnlocked, cnt, persisted)
            list += badge
            if (badge.unlocked) runningUnlocked++
        }

        return list
    }
}
