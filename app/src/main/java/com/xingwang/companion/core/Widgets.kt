package com.xingwang.companion.core

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SkinText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalSkinPalette.current.textPrimary,
    size: Int = 15,
    weight: FontWeight = FontWeight.Normal,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign? = null,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = size.sp,
            fontWeight = weight,
            lineHeight = (size + 6).sp,
            textAlign = align ?: TextAlign.Start,
        ),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun SkinCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalSkinPalette.current
    val shape = RoundedCornerShape(palette.cardRadius)
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    )
                } else Modifier
            )
            .padding(padding),
        content = content,
    )
}

@Composable
fun SkinButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
) {
    val palette = LocalSkinPalette.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(palette.controlHeight)
            .clip(RoundedCornerShape(palette.buttonRadius))
            .background(
                when {
                    !enabled -> palette.surfaceAlt
                    filled -> palette.primary
                    else -> palette.chipBg
                }
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SkinText(
            text = text,
            color = when {
                !enabled -> palette.textTertiary
                filled -> palette.onPrimary
                else -> palette.primary
            },
            size = 15,
            weight = FontWeight.Medium,
        )
    }
}

@Composable
fun SkinChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSkinPalette.current
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(palette.buttonRadius))
            .background(if (selected) palette.chipBg else palette.surfaceAlt)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        SkinText(
            text = text,
            size = 13,
            weight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) palette.primary else palette.textSecondary,
        )
    }
}

@Composable
fun TopBar(
    title: String,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val palette = LocalSkinPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.topBar)
            .padding(horizontal = palette.pagePadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            SkinText(text = title, size = 20, weight = FontWeight.SemiBold)
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                SkinText(text = subtitle, size = 12, color = palette.textSecondary)
            }
        }
        actions()
    }
}

@Composable
fun TabBar(
    tabs: List<Pair<String, String>>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalSkinPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.tabBar)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, (icon, label) ->
            val active = index == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = { onSelect(index) })
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SkinText(
                    text = icon,
                    size = 18,
                    color = if (active) palette.primary else palette.textTertiary,
                )
                Spacer(Modifier.height(2.dp))
                SkinText(
                    text = label,
                    size = 11,
                    weight = if (active) FontWeight.Medium else FontWeight.Normal,
                    color = if (active) palette.primary else palette.textTertiary,
                )
            }
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalSkinPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            SkinText(text = title, size = 15, weight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                SkinText(text = subtitle, size = 12, color = palette.textSecondary, maxLines = 2)
            }
        }
        if (!value.isNullOrBlank()) {
            Spacer(Modifier.width(12.dp))
            SkinText(
                text = value,
                size = 13,
                color = palette.textSecondary,
                maxLines = 1,
                modifier = Modifier.width(150.dp),
                align = TextAlign.End,
            )
        }
        if (onClick != null) {
            Spacer(Modifier.width(6.dp))
            SkinText(text = "›", size = 16, color = palette.textTertiary)
        }
    }
}

@Composable
fun DividerLine(inset: Dp = 16.dp) {
    val palette = LocalSkinPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = inset)
            .height(1.dp)
            .background(palette.divider)
    )
}

@Composable
fun SectionLabel(text: String) {
    val palette = LocalSkinPalette.current
    SkinText(
        text = text,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp, top = 4.dp),
        size = 12,
        color = palette.textTertiary,
        weight = FontWeight.Medium,
    )
}

@Composable
fun EmptyHint(text: String, modifier: Modifier = Modifier) {
    val palette = LocalSkinPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SkinText(text = "◌", size = 34, color = palette.textTertiary)
        Spacer(Modifier.height(10.dp))
        SkinText(
            text = text,
            size = 13,
            color = palette.textSecondary,
            align = TextAlign.Center,
        )
    }
}

@Composable
fun Dot(color: Color, size: Dp = 8.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size))
            .background(color)
    )
}
