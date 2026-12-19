package com.freetime.app.arayuz.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.freetime.app.veri.UygulamaTemasi

private fun buildDarkColors(palet: TemaPaleti) = darkColorScheme(
    primary = palet.anaRenk,
    onPrimary = palet.butonYazi,
    primaryContainer = palet.kapsayici,
    onPrimaryContainer = palet.vurgu,
    secondary = palet.vurgu,
    onSecondary = palet.arkaPlan,
    background = palet.arkaPlan,
    onBackground = palet.metinAna,
    surface = palet.yuzeyKarti,
    onSurface = palet.metinAna,
    surfaceVariant = palet.yuzeyKartiYukseltilmis,
    onSurfaceVariant = palet.metinIkincil,
    surfaceContainerHigh = palet.yuzeyKartiYukseltilmis,
    surfaceContainerHighest = palet.yuzeyKartiYukseltilmis,
    outline = palet.inceCerceve,
    outlineVariant = palet.hafifAyirici,
    error = palet.tehlikeYumusak,
    errorContainer = palet.tehlikeKapsayici
)

private fun buildSafeLightColors() = lightColorScheme(
    primary = SafePembePaleti.anaRenk,
    onPrimary = SafePembePaleti.butonYazi,
    primaryContainer = SafePembePaleti.kapsayici,
    onPrimaryContainer = SafePembePaleti.vurgu,
    secondary = SafePembePaleti.vurgu,
    onSecondary = SafePembePaleti.ustuYazi,
    background = SafePembePaleti.arkaPlan,
    onBackground = SafePembePaleti.metinAna,
    surface = SafePembePaleti.yuzeyKarti,
    onSurface = SafePembePaleti.metinAna,
    surfaceVariant = SafePembePaleti.yuzeyKartiYukseltilmis,
    onSurfaceVariant = SafePembePaleti.metinIkincil,
    surfaceContainerHigh = SafePembePaleti.yuzeyKartiYukseltilmis,
    surfaceContainerHighest = SafePembePaleti.yuzeyKartiBasili,
    outline = SafePembePaleti.inceCerceve,
    outlineVariant = SafePembePaleti.hafifAyirici,
    error = SafePembePaleti.tehlikeYumusak,
    errorContainer = SafePembePaleti.tehlikeKapsayici
)

@Composable
fun FreeTimeTemasi(
    theme: UygulamaTemasi = UygulamaTemasi.DARK,
    accentTheme: String = "ORMAN",
    darkTheme: Boolean = (theme == UygulamaTemasi.DARK),
    content: @Composable () -> Unit
) {
    val resolved = if (darkTheme) UygulamaTemasi.DARK else UygulamaTemasi.SAFE
    if (TemaDurumu.aktifTema != resolved) {
        TemaDurumu.aktifTema = resolved
    }
    if (TemaDurumu.aktifVurgu != accentTheme) {
        TemaDurumu.aktifVurgu = accentTheme
    }
    val colors = when (resolved) {
        UygulamaTemasi.DARK -> buildDarkColors(TemaDurumu.palet)
        UygulamaTemasi.SAFE -> buildSafeLightColors()
    }
    MaterialTheme(
        colorScheme = colors,
        typography = UygulamaYaziTipleri,
        content = content
    )
}
