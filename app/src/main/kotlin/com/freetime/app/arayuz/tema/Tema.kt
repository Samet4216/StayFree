package com.freetime.app.arayuz.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ForestDarkColors = darkColorScheme(
    primary = OrmanAnaRenk,
    onPrimary = OrmanUstuYazi,
    primaryContainer = OrmanKapsayici,
    onPrimaryContainer = OrmanVurgu,
    secondary = OrmanVurgu,
    onSecondary = ArkaPlanKoyu,
    background = ArkaPlanKoyu,
    onBackground = MetinAna,
    surface = YuzeyKarti,
    onSurface = MetinAna,
    surfaceVariant = YuzeyKartiYukseltilmis,
    onSurfaceVariant = MetinIkincil,
    surfaceContainerHigh = YuzeyKartiYukseltilmis,
    surfaceContainerHighest = YuzeyKartiYukseltilmis,
    outline = InceCerceve,
    outlineVariant = HafifAyirici,
    error = TehlikeYumusak,
    errorContainer = TehlikeKapsayici
)

@Composable
fun FreeTimeTemasi(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ForestDarkColors,
        typography = UygulamaYaziTipleri,
        content = content
    )
}
