package com.freetime.app.arayuz.bilesenler

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.arayuz.tema.CubukKritik
import com.freetime.app.arayuz.tema.CubukYuksek
import com.freetime.app.arayuz.tema.CubukDusuk
import com.freetime.app.arayuz.tema.CubukOrta
import com.freetime.app.arayuz.tema.HafifAyirici
import com.freetime.app.arayuz.tema.OrmanVurgu
import com.freetime.app.arayuz.tema.OrmanCerceve
import com.freetime.app.arayuz.tema.OrmanKapsayici
import com.freetime.app.arayuz.tema.OrmanAnaRenk
import com.freetime.app.arayuz.tema.OrmanYuzey
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.YuzeyKartiYukseltilmis
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil

/**
 * Clean, calm borderless card surface on pure black canvas.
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
    val bg = if (highlighted) OrmanYuzey else YuzeyKarti

    Column(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .then(
                if (highlighted) Modifier.border(0.6.dp, OrmanCerceve, shape)
                else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun BolumBasligi(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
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
                    tint = if (enabled) Color(0xFFF0FDF4) else MetinIkincil,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color(0xFFF0FDF4) else MetinIkincil,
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
    val contentColor = if (accent) OrmanVurgu else MetinAna

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp)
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
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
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
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color(0xFFF0FDF4),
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
