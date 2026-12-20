package com.freetime.app.arayuz.bilesenler

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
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
            // Dual cyber emerald + deep teal-mint radial glows
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(primaryDecor.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.04f),
                    radius = w * 0.82f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryDecor.copy(alpha = 0.11f), Color.Transparent),
                    center = Offset(w * 0.10f, h * 0.88f),
                    radius = w * 0.72f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(primaryDecor.copy(alpha = 0.06f), Color.Transparent),
                    center = Offset(w * 0.08f, h * 0.32f),
                    radius = w * 0.45f
                )
            )

            // Crisp matrix dot grid in upper band
            val step = 26.dp.toPx()
            val dotRadius = 1.15.dp.toPx()
            var y = 22.dp.toPx()
            while (y < h * 0.30f) {
                var x = 18.dp.toPx()
                val fade = (1f - (y / (h * 0.30f))).coerceIn(0f, 1f)
                while (x < w - 12.dp.toPx()) {
                    drawCircle(
                        color = primaryDecor.copy(alpha = 0.15f * fade),
                        radius = dotRadius,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }

            // Modern circuit trace lines with glowing terminal nodes (top-right & bottom-left)
            val traceColor = secondaryDecor.copy(alpha = 0.24f)
            val traceStroke = 1.1.dp.toPx()
            val topTrace = Path().apply {
                moveTo(w * 0.64f, 0f)
                lineTo(w * 0.64f, h * 0.045f)
                lineTo(w * 0.76f, h * 0.075f)
                lineTo(w * 0.92f, h * 0.075f)
            }
            drawPath(topTrace, traceColor, style = Stroke(traceStroke, cap = StrokeCap.Round))
            drawCircle(primaryDecor.copy(alpha = 0.55f), 2.5.dp.toPx(), Offset(w * 0.92f, h * 0.075f))
            drawCircle(secondaryDecor.copy(alpha = 0.45f), 2.dp.toPx(), Offset(w * 0.76f, h * 0.075f))

            val bottomTrace = Path().apply {
                moveTo(0f, h * 0.84f)
                lineTo(w * 0.14f, h * 0.84f)
                lineTo(w * 0.22f, h * 0.90f)
                lineTo(w * 0.22f, h)
            }
            drawPath(bottomTrace, traceColor, style = Stroke(traceStroke, cap = StrokeCap.Round))
            drawCircle(primaryDecor.copy(alpha = 0.45f), 2.3.dp.toPx(), Offset(w * 0.14f, h * 0.84f))

            // 4-corner cyber HUD brackets
            val pad = 12.dp.toPx()
            val arm = 20.dp.toPx()
            val stroke = 1.3.dp.toPx()
            val bracketColor = primaryDecor.copy(alpha = 0.36f)
            // Top-left
            drawLine(bracketColor, Offset(pad, pad), Offset(pad + arm, pad), stroke, StrokeCap.Square)
            drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + arm), stroke, StrokeCap.Square)
            // Top-right
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad - arm, pad), stroke, StrokeCap.Square)
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad, pad + arm), stroke, StrokeCap.Square)
            // Bottom-left
            drawLine(bracketColor.copy(alpha = 0.24f), Offset(pad, h - pad), Offset(pad + arm, h - pad), stroke, StrokeCap.Square)
            drawLine(bracketColor.copy(alpha = 0.24f), Offset(pad, h - pad), Offset(pad, h - pad - arm), stroke, StrokeCap.Square)
            // Bottom-right
            drawLine(bracketColor.copy(alpha = 0.24f), Offset(w - pad, h - pad), Offset(w - pad - arm, h - pad), stroke, StrokeCap.Square)
            drawLine(bracketColor.copy(alpha = 0.24f), Offset(w - pad, h - pad), Offset(w - pad, h - pad - arm), stroke, StrokeCap.Square)

            // Side telemetry micro-ticks
            for (i in 0..4) {
                val ty = h * (0.28f + i * 0.045f)
                val tickLen = if (i % 2 == 0) 7.dp.toPx() else 4.dp.toPx()
                drawLine(primaryDecor.copy(alpha = 0.20f), Offset(4.dp.toPx(), ty), Offset(4.dp.toPx() + tickLen, ty), 1.dp.toPx())
                drawLine(secondaryDecor.copy(alpha = 0.20f), Offset(w - 4.dp.toPx(), ty), Offset(w - 4.dp.toPx() - tickLen, ty), 1.dp.toPx())
            }

            // Crisp dual horizontal scanline shimmer near top
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, primaryDecor.copy(alpha = 0.24f), secondaryDecor.copy(alpha = 0.28f), Color.Transparent)
                ),
                start = Offset(0f, h * 0.16f),
                end = Offset(w, h * 0.16f),
                strokeWidth = 1.dp.toPx()
            )
        } else {
            // SAFE (Canlı Pembe): lush rose-magenta auras, cherry blossoms, pearl mist, silk ribbons, hearts & sparkles
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryDecor.copy(alpha = 0.36f), Color.Transparent),
                    center = Offset(w * 0.90f, h * 0.04f),
                    radius = w * 0.78f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(primaryDecor.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.08f, h * 0.86f),
                    radius = w * 0.72f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryDecor.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(w * 0.14f, h * 0.14f),
                    radius = w * 0.48f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryDecor.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(w * 0.90f, h * 0.52f),
                    radius = w * 0.45f
                )
            )

            // Vibrant pearl polka-dot mist in upper band
            val step = 28.dp.toPx()
            var y = 24.dp.toPx()
            var rowIdx = 0
            while (y < h * 0.28f) {
                val xOffset = if (rowIdx % 2 == 0) 0f else step * 0.5f
                var x = 16.dp.toPx() + xOffset
                val fade = (1f - (y / (h * 0.28f))).coerceIn(0f, 1f)
                while (x < w - 12.dp.toPx()) {
                    val dotColor = if ((rowIdx + (x / step).toInt()) % 3 == 0) primaryDecor else secondaryDecor
                    drawCircle(
                        color = dotColor.copy(alpha = 0.22f * fade),
                        radius = 1.9.dp.toPx(),
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
                rowIdx++
            }

            // Lush silk ribbon arcs in top-right & bottom-left
            val arcPath = Path().apply {
                moveTo(w * 0.56f, 0f)
                quadraticTo(w * 0.73f, h * 0.11f, w, h * 0.082f)
            }
            drawPath(
                path = arcPath,
                color = primaryDecor.copy(alpha = 0.34f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
            val arcPath2 = Path().apply {
                moveTo(w * 0.67f, 0f)
                quadraticTo(w * 0.81f, h * 0.075f, w, h * 0.052f)
            }
            drawPath(
                path = arcPath2,
                color = secondaryDecor.copy(alpha = 0.50f),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )
            val bottomArc = Path().apply {
                moveTo(0f, h * 0.83f)
                quadraticTo(w * 0.20f, h * 0.88f, w * 0.34f, h)
            }
            drawPath(
                path = bottomArc,
                color = primaryDecor.copy(alpha = 0.28f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Vibrant blush shimmer line
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, secondaryDecor.copy(alpha = 0.42f), primaryDecor.copy(alpha = 0.28f), Color.Transparent)
                ),
                start = Offset(0f, h * 0.155f),
                end = Offset(w, h * 0.155f),
                strokeWidth = 1.1.dp.toPx()
            )

            // 5-petal sakura blossoms at corners & mid-edge
            drawSakuraBlossom(Offset(w * 0.88f, h * 0.055f), 14.dp.toPx(), primaryDecor.copy(alpha = 0.28f))
            drawSakuraBlossom(Offset(w * 0.10f, h * 0.88f), 17.dp.toPx(), primaryDecor.copy(alpha = 0.24f))
            drawSakuraBlossom(Offset(w * 0.92f, h * 0.48f), 11.dp.toPx(), secondaryDecor.copy(alpha = 0.34f))

            // Crisp 4-point sparkles & rose hearts
            drawSparkle(Offset(w * 0.77f, h * 0.048f), 8.dp.toPx(), primaryDecor.copy(alpha = 0.55f))
            drawSparkle(Offset(w * 0.94f, h * 0.105f), 5.5.dp.toPx(), secondaryDecor.copy(alpha = 0.72f))
            drawSparkle(Offset(w * 0.10f, h * 0.115f), 6.5.dp.toPx(), primaryDecor.copy(alpha = 0.44f))
            drawSparkle(Offset(w * 0.17f, h * 0.145f), 4.dp.toPx(), secondaryDecor.copy(alpha = 0.58f))
            drawSparkle(Offset(w * 0.22f, h * 0.84f), 7.dp.toPx(), primaryDecor.copy(alpha = 0.45f))
            drawSparkle(Offset(w * 0.85f, h * 0.79f), 6.dp.toPx(), secondaryDecor.copy(alpha = 0.56f))
            drawSoftHeart(Offset(w * 0.80f, h * 0.095f), 6.dp.toPx(), primaryDecor.copy(alpha = 0.40f))
            drawSoftHeart(Offset(w * 0.07f, h * 0.065f), 5.dp.toPx(), secondaryDecor.copy(alpha = 0.55f))
            drawSoftHeart(Offset(w * 0.15f, h * 0.80f), 5.5.dp.toPx(), primaryDecor.copy(alpha = 0.34f))
        }
    }
}

private fun DrawScope.drawSakuraBlossom(center: Offset, radius: Float, color: Color) {
    val petalOffset = radius * 0.54f
    val petalRadius = radius * 0.44f
    for (i in 0 until 5) {
        val angle = Math.toRadians(i * 72.0 - 90.0)
        val px = center.x + (kotlin.math.cos(angle) * petalOffset).toFloat()
        val py = center.y + (kotlin.math.sin(angle) * petalOffset).toFloat()
        drawCircle(color = color, radius = petalRadius, center = Offset(px, py))
    }
    drawCircle(color = color.copy(alpha = (color.alpha * 1.7f).coerceAtMost(0.85f)), radius = radius * 0.22f, center = center)
}

private fun DrawScope.drawSoftHeart(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        val x = center.x
        val y = center.y
        moveTo(x, y + size * 0.75f)
        cubicTo(x - size * 1.1f, y + size * 0.1f, x - size * 1.0f, y - size * 0.85f, x, y - size * 0.25f)
        cubicTo(x + size * 1.0f, y - size * 0.85f, x + size * 1.1f, y + size * 0.1f, x, y + size * 0.75f)
        close()
    }
    drawPath(path = path, color = color)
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
            .border(
                width = if (highlighted) 1.1.dp else if (theme == UygulamaTemasi.SAFE) 0.9.dp else 0.6.dp,
                color = borderCol,
                shape = shape
            )
            .drawBehind {
                if (highlighted) {
                    val m = 8.dp.toPx()
                    if (theme == UygulamaTemasi.DARK) {
                        // Modern cyber-glass top neon shimmer + crisp HUD corner frame ticks
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, decorCol.copy(alpha = 0.65f), Color.Transparent)
                            ),
                            start = Offset(20.dp.toPx(), 1.dp.toPx()),
                            end = Offset(size.width - 20.dp.toPx(), 1.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx()
                        )
                        val len = 11.dp.toPx()
                        val sw = 1.5.dp.toPx()
                        val c = decorCol.copy(alpha = 0.65f)
                        drawLine(c, Offset(m, m), Offset(m + len, m), sw)
                        drawLine(c, Offset(m, m), Offset(m, m + len), sw)
                        drawLine(c, Offset(size.width - m, m), Offset(size.width - m - len, m), sw)
                        drawLine(c, Offset(size.width - m, m), Offset(size.width - m, m + len), sw)
                        drawLine(c, Offset(m, size.height - m), Offset(m + len, size.height - m), sw)
                        drawLine(c, Offset(m, size.height - m), Offset(m, size.height - m - len), sw)
                        drawLine(c, Offset(size.width - m, size.height - m), Offset(size.width - m - len, size.height - m), sw)
                        drawLine(c, Offset(size.width - m, size.height - m), Offset(size.width - m, size.height - m - len), sw)
                    } else {
                        // Safe pink rich corner blossom + sparkles + heart + curved ribbon flourish
                        drawSakuraBlossom(Offset(size.width - 17.dp.toPx(), 17.dp.toPx()), 10.dp.toPx(), decorCol.copy(alpha = 0.24f))
                        drawSparkle(Offset(size.width - 33.dp.toPx(), 14.dp.toPx()), 5.5.dp.toPx(), decorCol.copy(alpha = 0.58f))
                        drawSparkle(Offset(size.width - 14.dp.toPx(), 33.dp.toPx()), 3.8.dp.toPx(), decorCol.copy(alpha = 0.45f))
                        drawSoftHeart(Offset(15.dp.toPx(), size.height - 14.dp.toPx()), 4.5.dp.toPx(), decorCol.copy(alpha = 0.38f))
                        val cornerArc = Path().apply {
                            moveTo(0f, size.height - 24.dp.toPx())
                            quadraticTo(16.dp.toPx(), size.height - 16.dp.toPx(), 26.dp.toPx(), size.height)
                        }
                        drawPath(cornerArc, decorCol.copy(alpha = 0.34f), style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round))
                    }
                } else if (theme == UygulamaTemasi.DARK) {
                    // Subtle cyber-glass top rim glow & micro corner node on regular Dark cards
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, decorCol.copy(alpha = 0.22f), Color.Transparent)
                        ),
                        start = Offset(24.dp.toPx(), 0.8.dp.toPx()),
                        end = Offset(size.width - 24.dp.toPx(), 0.8.dp.toPx()),
                        strokeWidth = 0.9.dp.toPx()
                    )
                    drawCircle(decorCol.copy(alpha = 0.28f), 1.6.dp.toPx(), Offset(size.width - 10.dp.toPx(), 10.dp.toPx()))
                } else if (theme == UygulamaTemasi.SAFE) {
                    // Subtle sparkle & corner accent on regular Safe Pink cards too
                    drawSparkle(Offset(size.width - 12.dp.toPx(), 12.dp.toPx()), 4.dp.toPx(), decorCol.copy(alpha = 0.32f))
                    drawSoftHeart(Offset(12.dp.toPx(), size.height - 11.dp.toPx()), 3.dp.toPx(), decorCol.copy(alpha = 0.20f))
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
    val isDark = TemaDurumu.aktifTema == UygulamaTemasi.DARK
    val prefix = if (isDark) "// " else "✿ "
    Text(
        text = prefix + text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
        color = if (isDark) MetinSoluk else OrmanVurgu,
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
            val tabBg by animateColorAsState(
                targetValue = if (selected) YuzeyKartiYukseltilmis else Color.Transparent,
                animationSpec = tween(220),
                label = "tab_bg"
            )
            val tabText by animateColorAsState(
                targetValue = if (selected) MetinAna else MetinSoluk,
                animationSpec = tween(220),
                label = "tab_text"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tabBg)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 9.dp, horizontal = 8.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = tabText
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
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f),
        label = "btn_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .height(height)
            .clip(shape)
            .background(bgColor)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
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
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f),
        label = "sec_btn_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .height(height)
            .clip(shape)
            .background(bgColor)
            .border(0.8.dp, borderColor, shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp)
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
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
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
    val bg by animateColorAsState(
        targetValue = if (selected) OrmanKapsayici else YuzeyKartiYukseltilmis,
        animationSpec = tween(200),
        label = "hap_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) OrmanCerceve else InceCerceve,
        animationSpec = tween(200),
        label = "hap_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) OrmanVurgu else MetinIkincil,
        animationSpec = tween(200),
        label = "hap_text"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(0.7.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(
            text = text,
            color = textColor,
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
