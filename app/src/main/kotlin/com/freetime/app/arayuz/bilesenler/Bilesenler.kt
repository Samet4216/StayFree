package com.freetime.app.arayuz.bilesenler

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.arayuz.tema.ButonUstuYazi
import com.freetime.app.arayuz.tema.CubukDusuk
import com.freetime.app.arayuz.tema.CubukKritik
import com.freetime.app.arayuz.tema.CubukOrta
import com.freetime.app.arayuz.tema.CubukYuksek
import com.freetime.app.arayuz.tema.DekorIkincil
import com.freetime.app.arayuz.tema.DekorRengi
import com.freetime.app.arayuz.tema.HafifAyirici
import com.freetime.app.arayuz.tema.InceCerceve
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.OrmanAnaRenk
import com.freetime.app.arayuz.tema.OrmanCerceve
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.OrmanYuzey
import com.freetime.app.arayuz.tema.TemaDurumu
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.veri.UygulamaTemasi

/**
 * Full-screen subtle decorative layer tailored to the active theme:
 * - DARK (Hacker): cyber matrix dot grid, top neon scan aura, HUD corner brackets.
 * - SAFE (Pembe): soft rose watercolor corner glow, delicate 4-point sparkles & petal arcs.
 */
@Composable
fun TemaArkaPlanDekoru(modifier: Modifier = Modifier) {
    val theme = TemaDurumu.aktifTema
    val primaryDecor = DekorRengi
    val secondaryDecor = DekorIkincil

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        if (theme == UygulamaTemasi.DARK) {
            // Top subtle cyber green radial glow
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(primaryDecor.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.05f),
                    radius = w * 0.75f
                )
            )
            // Matrix dot grid in upper band
            val step = 28.dp.toPx()
            val dotRadius = 1.1.dp.toPx()
            var y = 24.dp.toPx()
            while (y < h * 0.28f) {
                var x = 18.dp.toPx()
                val fade = (1f - (y / (h * 0.28f))).coerceIn(0f, 1f)
                while (x < w - 12.dp.toPx()) {
                    drawCircle(
                        color = primaryDecor.copy(alpha = 0.11f * fade),
                        radius = dotRadius,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }
            // Subtle cyber HUD corner brackets at top-left & top-right
            val pad = 12.dp.toPx()
            val arm = 18.dp.toPx()
            val stroke = 1.2.dp.toPx()
            val bracketColor = primaryDecor.copy(alpha = 0.28f)
            // Top-left
            drawLine(bracketColor, Offset(pad, pad), Offset(pad + arm, pad), stroke, StrokeCap.Square)
            drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + arm), stroke, StrokeCap.Square)
            // Top-right
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad - arm, pad), stroke, StrokeCap.Square)
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad, pad + arm), stroke, StrokeCap.Square)
            // Subtle horizontal scanline accent near top
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, secondaryDecor.copy(alpha = 0.16f), Color.Transparent)
                ),
                start = Offset(0f, h * 0.16f),
                end = Offset(w, h * 0.16f),
                strokeWidth = 0.8.dp.toPx()
            )
        } else {
            // SAFE (Pembe) soft blossom corner auras
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(primaryDecor.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.04f),
                    radius = w * 0.65f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryDecor.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(w * 0.08f, h * 0.88f),
                    radius = w * 0.6f
                )
            )
            // Delicate petal arc in top-right
            val arcPath = Path().apply {
                moveTo(w * 0.68f, 0f)
                quadraticTo(w * 0.78f, h * 0.09f, w, h * 0.07f)
            }
            drawPath(
                path = arcPath,
                color = primaryDecor.copy(alpha = 0.22f),
                style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
            )
            val arcPath2 = Path().apply {
                moveTo(w * 0.76f, 0f)
                quadraticTo(w * 0.84f, h * 0.06f, w, h * 0.045f)
            }
            drawPath(
                path = arcPath2,
                color = secondaryDecor.copy(alpha = 0.30f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
            )
            // Delicate 4-point sparkles
            drawSparkle(Offset(w * 0.87f, h * 0.055f), 7.dp.toPx(), primaryDecor.copy(alpha = 0.42f))
            drawSparkle(Offset(w * 0.93f, h * 0.095f), 4.5.dp.toPx(), secondaryDecor.copy(alpha = 0.55f))
            drawSparkle(Offset(w * 0.10f, h * 0.12f), 5.dp.toPx(), primaryDecor.copy(alpha = 0.28f))
            drawSparkle(Offset(w * 0.12f, h * 0.84f), 6.dp.toPx(), primaryDecor.copy(alpha = 0.30f))
        }
    }
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}

/**
 * Clean, calm card surface with subtle theme-specific ornaments.
 */
@Composable
fun CamKart(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    cornerRadius: Dp = 18.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val theme = TemaDurumu.aktifTema
    val bg = if (highlighted) OrmanYuzey else YuzeyKarti
    val borderCol = if (highlighted) OrmanCerceve else InceCerceve
    val decorCol = DekorRengi

    Column(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(if (highlighted) 0.9.dp else 0.6.dp, borderCol, shape)
            .drawBehind {
                if (highlighted) {
                    val m = 8.dp.toPx()
                    if (theme == UygulamaTemasi.DARK) {
                        // Hacker corner frame ticks
                        val len = 10.dp.toPx()
                        val sw = 1.4.dp.toPx()
                        val c = decorCol.copy(alpha = 0.55f)
                        drawLine(c, Offset(m, m), Offset(m + len, m), sw)
                        drawLine(c, Offset(m, m), Offset(m, m + len), sw)
                        drawLine(c, Offset(size.width - m, m), Offset(size.width - m - len, m), sw)
                        drawLine(c, Offset(size.width - m, m), Offset(size.width - m, m + len), sw)
                        drawLine(c, Offset(m, size.height - m), Offset(m + len, size.height - m), sw)
                        drawLine(c, Offset(m, size.height - m), Offset(m, size.height - m - len), sw)
                        drawLine(c, Offset(size.width - m, size.height - m), Offset(size.width - m - len, size.height - m), sw)
                        drawLine(c, Offset(size.width - m, size.height - m), Offset(size.width - m, size.height - m - len), sw)
                    } else {
                        // Safe pink corner sparkles
                        drawSparkle(Offset(size.width - 14.dp.toPx(), 14.dp.toPx()), 5.5.dp.toPx(), decorCol.copy(alpha = 0.45f))
                        drawSparkle(Offset(size.width - 23.dp.toPx(), 20.dp.toPx()), 3.dp.toPx(), decorCol.copy(alpha = 0.30f))
                    }
                }
            }
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun BolumBasligi(
    text: String,
    modifier: Modifier = Modifier
) {
    val prefix = if (TemaDurumu.aktifTema == UygulamaTemasi.DARK) "// " else "✦ "
    Text(
        text = prefix + text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
        color = MetinSoluk,
        modifier = modifier
    )
}

@Composable
fun ParcaliSecici(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerShape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(YuzeyKarti)
            .border(0.6.dp, InceCerceve, containerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) YuzeyKartiYukseltilmis else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 9.dp, horizontal = 8.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) MetinAna else MetinSoluk
                )
            }
        }
    }
}

@Composable
fun YumusakAyirici(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 0.6.dp,
        color = HafifAyirici
    )
}

@Composable
fun AnaVurguButonu(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp
) {
    val shape = RoundedCornerShape(14.dp)
    val bgColor = if (enabled) OrmanAnaRenk else YuzeyKartiYukseltilmis

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) ButonUstuYazi else MetinIkincil,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (enabled) ButonUstuYazi else MetinIkincil,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun IkincilButon(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Boolean = false,
    height: Dp = 40.dp
) {
    val shape = RoundedCornerShape(12.dp)
    val bgColor = if (accent) OrmanKapsayici else YuzeyKartiYukseltilmis
    val borderColor = if (accent) OrmanCerceve else InceCerceve
    val contentColor = if (accent) OrmanVurgu else MetinAna

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(bgColor)
            .border(0.7.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun HapEtiket(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(if (selected) OrmanKapsayici else YuzeyKartiYukseltilmis)
            .border(0.7.dp, if (selected) OrmanCerceve else InceCerceve, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(
            text = text,
            color = if (selected) OrmanVurgu else MetinIkincil,
            style = MaterialTheme.typography.labelLarge,
            fontSize = 13.sp
        )
    }
}

@Composable
fun YesilAnahtar(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Switch(
        checked = checked,
        onCheckedChange = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCheckedChange(it)
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = ButonUstuYazi,
            checkedTrackColor = OrmanAnaRenk,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = MetinIkincil,
            uncheckedTrackColor = YuzeyKartiYukseltilmis,
            uncheckedBorderColor = Color.Transparent
        )
    )
}

@Composable
fun IkonRozeti(
    icon: ImageVector,
    tint: Color = OrmanVurgu,
    background: Color = OrmanKapsayici,
    size: Dp = 36.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.50f)
        )
    }
}

@Composable
fun CanliNokta(color: Color = OrmanVurgu, size: Dp = 7.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}

fun kullanimCubuguRengi(percent: Float): Color = when {
    percent >= 0.45f -> CubukKritik
    percent >= 0.28f -> CubukYuksek
    percent >= 0.14f -> CubukOrta
    else -> CubukDusuk
}

/**
 * Minimalist dairesel verimlilik puan halkasi (0..1000 Puan).
 */
@Composable
fun PuanHalkasi(
    points: Int,
    maxPoints: Int = 1000,
    revealed: Boolean = true,
    size: Dp = 96.dp,
    strokeWidth: Dp = 7.dp,
    modifier: Modifier = Modifier
) {
    val targetProgress = if (revealed) (points.toFloat() / maxPoints.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) else 0.12f
    val animProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "puan_halkasi"
    )
    val accent = OrmanVurgu
    val track = YuzeyKartiYukseltilmis

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 2.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Arka plan halkasi
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Hafif dis parlama
            if (revealed && animProgress > 0.01f) {
                drawArc(
                    color = accent.copy(alpha = 0.20f),
                    startAngle = -90f,
                    sweepAngle = 360f * animProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 1.9f, cap = StrokeCap.Round)
                )
            }

            // Ana ilerleme yayi
            drawArc(
                color = if (revealed) accent else accent.copy(alpha = 0.45f),
                startAngle = -90f,
                sweepAngle = (360f * animProgress).coerceAtLeast(6f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (revealed) "$points" else "21:00",
                fontSize = if (revealed) 22.sp else 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.6).sp,
                color = MetinAna
            )
            Text(
                text = if (revealed) "PUAN" else "BEKLİYOR",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                color = if (revealed) accent else MetinSoluk
            )
        }
    }
}
