package com.freetime.app.arayuz.tema

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.freetime.app.veri.UygulamaTemasi

data class TemaPaleti(
    val isDark: Boolean,
    val arkaPlan: Color,
    val arkaPlanEngel: Color,
    val yuzeyKarti: Color,
    val yuzeyKartiYukseltilmis: Color,
    val yuzeyKartiBasili: Color,
    val altBarYuzeyi: Color,
    val inceCerceve: Color,
    val hafifCerceve: Color,
    val hafifAyirici: Color,
    val anaRenk: Color,
    val koyuRenk: Color,
    val vurguYuzey: Color,
    val kapsayici: Color,
    val cerceve: Color,
    val vurgu: Color,
    val ustuYazi: Color,
    val butonYazi: Color,
    val metinAna: Color,
    val metinIkincil: Color,
    val metinSoluk: Color,
    val dekorRengi: Color,
    val dekorIkincil: Color,
    val cubukDusuk: Color,
    val cubukOrta: Color,
    val cubukYuksek: Color,
    val cubukKritik: Color,
    val tehlikeYumusak: Color,
    val tehlikeKapsayici: Color,
    val uyariKehribar: Color,
    val uyariKapsayici: Color
)

val DarkHackerPaleti = TemaPaleti(
    isDark = true,
    arkaPlan = Color(0xFF030705),
    arkaPlanEngel = Color(0xFF020403),
    yuzeyKarti = Color(0xFF0A120E),
    yuzeyKartiYukseltilmis = Color(0xFF132219),
    yuzeyKartiBasili = Color(0xFF1C3225),
    altBarYuzeyi = Color(0xFF060C09),
    inceCerceve = Color(0xFF1B3A28),
    hafifCerceve = Color(0xFF28583C),
    hafifAyirici = Color(0xFF152C1F),
    anaRenk = Color(0xFF00C853),
    koyuRenk = Color(0xFF00963E),
    vurguYuzey = Color(0xFF0A2013),
    kapsayici = Color(0xFF0E301C),
    cerceve = Color(0xFF21693E),
    vurgu = Color(0xFF00F080),
    ustuYazi = Color(0xFF021409),
    butonYazi = Color(0xFFF0FFF6),
    metinAna = Color(0xFFECF9F1),
    metinIkincil = Color(0xFF8BB09B),
    metinSoluk = Color(0xFF537562),
    dekorRengi = Color(0xFF00F080),
    dekorIkincil = Color(0xFF00D4AA),
    cubukDusuk = Color(0xFF00E676),
    cubukOrta = Color(0xFFD97706),
    cubukYuksek = Color(0xFFEA580C),
    cubukKritik = Color(0xFFEF4444),
    tehlikeYumusak = Color(0xFFEF4444),
    tehlikeKapsayici = Color(0x26EF4444),
    uyariKehribar = Color(0xFFF59E0B),
    uyariKapsayici = Color(0x24F59E0B)
)

val SafePembePaleti = TemaPaleti(
    isDark = false,
    arkaPlan = Color(0xFFFFDCEB),
    arkaPlanEngel = Color(0xFFFFC9E0),
    yuzeyKarti = Color(0xFFFFF2F8),
    yuzeyKartiYukseltilmis = Color(0xFFFFC8E0),
    yuzeyKartiBasili = Color(0xFFFFAAD0),
    altBarYuzeyi = Color(0xFFFFCFE4),
    inceCerceve = Color(0xFFF48FB9),
    hafifCerceve = Color(0xFFEC629C),
    hafifAyirici = Color(0xFFF6A5C7),
    anaRenk = Color(0xFFE11D74),
    koyuRenk = Color(0xFFBE185D),
    vurguYuzey = Color(0xFFFFCBE2),
    kapsayici = Color(0xFFFFB2D4),
    cerceve = Color(0xFFE93D89),
    vurgu = Color(0xFFD61369),
    ustuYazi = Color(0xFFFFFFFF),
    butonYazi = Color(0xFFFFFFFF),
    metinAna = Color(0xFF380920),
    metinIkincil = Color(0xFF7D2450),
    metinSoluk = Color(0xFFA94B78),
    dekorRengi = Color(0xFFE11D74),
    dekorIkincil = Color(0xFFFF5CA8),
    cubukDusuk = Color(0xFFE11D74),
    cubukOrta = Color(0xFFE84A7F),
    cubukYuksek = Color(0xFFD91E5B),
    cubukKritik = Color(0xFF9F1239),
    tehlikeYumusak = Color(0xFFBE123C),
    tehlikeKapsayici = Color(0x26BE123C),
    uyariKehribar = Color(0xFFB45309),
    uyariKapsayici = Color(0x22B45309)
)

data class VurguSecenegi(
    val id: String,
    val ad: String,
    val renk: Color
)

val VurguSecenekleri = listOf(
    VurguSecenegi("ORMAN", "Orman", Color(0xFF00E676)),
    VurguSecenegi("MAVI", "Okyanus", Color(0xFF38BDF8)),
    VurguSecenegi("KEHRIBAR", "Altın", Color(0xFFF59E0B)),
    VurguSecenegi("LAVANTA", "Lavanta", Color(0xFFA78BFA)),
    VurguSecenegi("MONOKROM", "Saf", Color(0xFFE5E7EB))
)

private fun applyDarkAccent(base: TemaPaleti, accentId: String): TemaPaleti = when (accentId) {
    "MAVI" -> base.copy(
        anaRenk = Color(0xFF0284C7),
        koyuRenk = Color(0xFF0369A1),
        vurguYuzey = Color(0xFF071520),
        kapsayici = Color(0xFF0C2538),
        cerceve = Color(0xFF1A4B6E),
        vurgu = Color(0xFF38BDF8),
        dekorRengi = Color(0xFF38BDF8),
        cubukDusuk = Color(0xFF38BDF8)
    )
    "KEHRIBAR" -> base.copy(
        anaRenk = Color(0xFFD97706),
        koyuRenk = Color(0xFFB45309),
        vurguYuzey = Color(0xFF1B1306),
        kapsayici = Color(0xFF2E2009),
        cerceve = Color(0xFF5C3E11),
        vurgu = Color(0xFFFBBF24),
        dekorRengi = Color(0xFFFBBF24),
        cubukDusuk = Color(0xFFF59E0B)
    )
    "LAVANTA" -> base.copy(
        anaRenk = Color(0xFF7C3AED),
        koyuRenk = Color(0xFF6D28D9),
        vurguYuzey = Color(0xFF140D22),
        kapsayici = Color(0xFF22163B),
        cerceve = Color(0xFF432B73),
        vurgu = Color(0xFFA78BFA),
        dekorRengi = Color(0xFFA78BFA),
        cubukDusuk = Color(0xFFA78BFA)
    )
    "MONOKROM" -> base.copy(
        anaRenk = Color(0xFFD4D4D8),
        koyuRenk = Color(0xFFA1A1AA),
        vurguYuzey = Color(0xFF111113),
        kapsayici = Color(0xFF222226),
        cerceve = Color(0xFF3F3F46),
        vurgu = Color(0xFFF4F4F5),
        butonYazi = Color(0xFF09090B),
        dekorRengi = Color(0xFFE4E4E7),
        cubukDusuk = Color(0xFFE4E4E7)
    )
    else -> base
}

object TemaDurumu {
    var aktifTema by mutableStateOf(UygulamaTemasi.DARK)
    var aktifVurgu by mutableStateOf("ORMAN")
    val palet: TemaPaleti
        get() = when (aktifTema) {
            UygulamaTemasi.DARK -> applyDarkAccent(DarkHackerPaleti, aktifVurgu)
            UygulamaTemasi.SAFE -> SafePembePaleti
        }
}

// Reactive theme-backed color accessors so every screen adapts seamlessly
val ArkaPlanKoyu: Color get() = TemaDurumu.palet.arkaPlan
val ArkaPlanEngel: Color get() = TemaDurumu.palet.arkaPlanEngel
val YuzeyKarti: Color get() = TemaDurumu.palet.yuzeyKarti
val YuzeyKartiYukseltilmis: Color get() = TemaDurumu.palet.yuzeyKartiYukseltilmis
val YuzeyKartiBasili: Color get() = TemaDurumu.palet.yuzeyKartiBasili
val AltBarYuzeyi: Color get() = TemaDurumu.palet.altBarYuzeyi

val InceCerceve: Color get() = TemaDurumu.palet.inceCerceve
val HafifCerceve: Color get() = TemaDurumu.palet.hafifCerceve
val HafifAyirici: Color get() = TemaDurumu.palet.hafifAyirici

val OrmanAnaRenk: Color get() = TemaDurumu.palet.anaRenk
val OrmanKoyu: Color get() = TemaDurumu.palet.koyuRenk
val OrmanYuzey: Color get() = TemaDurumu.palet.vurguYuzey
val OrmanKapsayici: Color get() = TemaDurumu.palet.kapsayici
val OrmanCerceve: Color get() = TemaDurumu.palet.cerceve
val OrmanVurgu: Color get() = TemaDurumu.palet.vurgu
val OrmanUstuYazi: Color get() = TemaDurumu.palet.ustuYazi
val ButonUstuYazi: Color get() = TemaDurumu.palet.butonYazi

// Aliases for clean usage across screens
val Zumrut: Color get() = TemaDurumu.palet.vurgu
val ZumrutKoyu: Color get() = TemaDurumu.palet.anaRenk
val ZumrutUstuYazi: Color get() = TemaDurumu.palet.ustuYazi
val ZumrutKapsayici: Color get() = TemaDurumu.palet.kapsayici
val ZumrutCerceve: Color get() = TemaDurumu.palet.cerceve

val CubukDusuk: Color get() = TemaDurumu.palet.cubukDusuk
val CubukOrta: Color get() = TemaDurumu.palet.cubukOrta
val CubukYuksek: Color get() = TemaDurumu.palet.cubukYuksek
val CubukKritik: Color get() = TemaDurumu.palet.cubukKritik

val MetinAna: Color get() = TemaDurumu.palet.metinAna
val MetinIkincil: Color get() = TemaDurumu.palet.metinIkincil
val MetinSoluk: Color get() = TemaDurumu.palet.metinSoluk

val TehlikeYumusak: Color get() = TemaDurumu.palet.tehlikeYumusak
val TehlikeKapsayici: Color get() = TemaDurumu.palet.tehlikeKapsayici
val UyariKehribar: Color get() = TemaDurumu.palet.uyariKehribar
val UyariKapsayici: Color get() = TemaDurumu.palet.uyariKapsayici

val DekorRengi: Color get() = TemaDurumu.palet.dekorRengi
val DekorIkincil: Color get() = TemaDurumu.palet.dekorIkincil

// 5-Tier Nadirlik Palette
val NadirlikSiradan = Color(0xFF9CA3AF)
val NadirlikSiradanArkaPlan = Color(0x1F9CA3AF)
val NadirlikNadir: Color get() = if (TemaDurumu.palet.isDark) Color(0xFF00E676) else Color(0xFF16A34A)
val NadirlikNadirArkaPlan: Color get() = if (TemaDurumu.palet.isDark) Color(0x1F00E676) else Color(0x1C16A34A)
val NadirlikDestansi = Color(0xFF9333EA)
val NadirlikDestansiArkaPlan = Color(0x1F9333EA)
val NadirlikEfsanevi = Color(0xFFD97706)
val NadirlikEfsaneviArkaPlan = Color(0x1FD97706)
val NadirlikMitik = Color(0xFFE11D48)
val NadirlikMitikArkaPlan = Color(0x24E11D48)
