package iq.shaghl.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Bottom bar in the HAKAM style the user picked («نموذج آيفون 3»): a floating
 * liquid-glass capsule. Same visual values as HAKAM's HakamNavBar, tinted with
 * Shaghl's brand blue for the selected state. Real-time blur (Haze) is not
 * wired yet, so the capsule uses the dense translucent fallback tint — the
 * same path HAKAM itself takes on API < 31.
 */
@Immutable
data class ShaghlNavBarStyle(
    // Dec 12 2026: HAKAM's capsule geometry, copied from HakamNavBar.kt
    // (NavBarStyle): 64dp tall, 16dp side margins, 32dp radius, 56x48 lens,
    // 26dp icon, 14dp shadow. Replaces the earlier 68dp / 30dp bar.
    // 4bo: raised from HAKAM's 64dp so icon + label + padding fits with the
    // taller Hagrid line box; the label was being cut at the bar's bottom edge.
    val height: Dp = 68.dp,
    val sideMargin: Dp = 16.dp,
    val bottomMargin: Dp = 8.dp,
    val radius: Dp = 32.dp,
    // 4bq: light theme. The capsule is white glass with a hairline rim instead of
    // HAKAM's dark glass, because the background is now #F2F3F5.
    val glassTint: Color = Color(0xCCFFFFFF),
    val fallbackTint: Color = Color(0xF7FFFFFF),
    val blur: Dp = 28.dp,
    val rimTop: Color = ShaghlColors.Hairline,
    val rimBottom: Color = ShaghlColors.Hairline,
    val shadow: Dp = 6.dp,
    // Dec 12 2026: the selected tab's pill is filled with the yellow accent and
    // the icon and label on top are dark ink. No lens tint, no rim gradient.
    val lens: Color = ShaghlColors.BarSelectedPill,
    val lensRim: Color = ShaghlColors.BarSelectedPill,
    val lensWidth: Dp = 64.dp,
    val lensHeight: Dp = 52.dp,
    val iconSize: Dp = 22.dp,
    val selected: Color = ShaghlColors.BarSelectedContent, // dark ink on the yellow pill
    val unselected: Color = ShaghlColors.BarUnselectedContent,
)

val ShaghlGlassNavBarStyle = ShaghlNavBarStyle()

data class ShaghlTab(
    val label: String,
    val iconOutline: ImageVector,
    val iconFilled: ImageVector,
    /** Unread count badge (red). 0 = hidden, >99 shows "99+". */
    val badgeCount: Int = 0,
    /** Small red dot badge (e.g. pending requests on profile). */
    val badgeDot: Boolean = false,
    /** Per-tab glyph scale (user asked the person icon 5% larger). */
    val iconScale: Float = 1f,
    /** 4bc: bitmap logo tab icon (المنصة). When set, replaces the vector glyph: tinted like the other icons when unselected, brand colors when selected. */
    val iconPainter: androidx.compose.ui.graphics.painter.Painter? = null,
    val iconPainterSelected: androidx.compose.ui.graphics.painter.Painter? = null,
)

@Composable
fun ShaghlBottomBar(
    tabs: List<ShaghlTab>,
    selectedIndex: Int,
    onTabSelected: (index: Int, isReselect: Boolean) -> Unit,
    haze: HazeState?,
    style: ShaghlNavBarStyle = ShaghlGlassNavBarStyle,
) {
    val haptics = rememberShaghlHaptics()
    val shape = RoundedCornerShape(style.radius)

    // Dec 12 2026 (user, twice): the labels were cut at the bar's bottom edge.
    // Measure the tallest label with the current font at 11sp and derive the lens
    // and bar heights from that measurement instead of nudging dp values.
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val measuredLabelStyle = ShaghlTypography.BottomBarLabel.copy(
        fontWeight = FontWeight.SemiBold,
        lineHeight = TextUnit.Unspecified,
    )
    val labelLineHeight = remember(measuredLabelStyle, density, tabs.size) {
        val tallestPx = tabs.maxOfOrNull { tab ->
            measurer.measure(
                text = AnnotatedString(tab.label),
                style = measuredLabelStyle,
                maxLines = 1,
                softWrap = false,
            ).size.height
        } ?: 0
        with(density) { tallestPx.toDp() }
    }
    // px -> sp without relying on Dp.toSp(): sp = px / (density * fontScale).
    val labelLineSp = with(density) {
        (labelLineHeight.toPx() / (density.density * density.fontScale)).sp
    }
    val labelStyle = measuredLabelStyle.copy(lineHeight = labelLineSp)
    // Content = icon + 3dp gap + label line box + 2dp breathing room under the label.
    val labelUnderPad = 2.dp
    val lensHeight = style.iconSize + 3.dp + labelLineHeight + labelUnderPad * 2
    // 12dp of lens-to-bar padding keeps the label's baseline well clear of the edge.
    val barHeight = (lensHeight + 12.dp).coerceAtLeast(style.height)
    val glass = if (haze != null) {
        Modifier.hazeEffect(
            state = haze,
            style = HazeStyle(
                backgroundColor = Color(0xFF0A0A0B),
                tints = listOf(HazeTint(style.glassTint)),
                blurRadius = style.blur,
                noiseFactor = 0f,
                fallbackTint = HazeTint(style.fallbackTint),
            ),
        )
    } else Modifier.background(style.fallbackTint)
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = style.sideMargin, end = style.sideMargin, top = 8.dp, bottom = style.bottomMargin)
            .shadow(style.shadow, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .then(glass)
            .border(BorderStroke(0.75.dp, Brush.verticalGradient(listOf(style.rimTop, style.rimBottom))), shape)
            .height(barHeight)
            .padding(horizontal = 8.dp)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, tab ->
            val sel = index == selectedIndex
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                val lensShape = RoundedCornerShape(lensHeight * 0.44f)
                Column(
                    Modifier
                        .size(style.lensWidth, lensHeight)
                        .clip(lensShape)
                        .then(
                            if (sel) Modifier.background(style.lens)
                                .border(BorderStroke(0.75.dp, Brush.verticalGradient(listOf(style.lensRim, Color.Transparent))), lensShape)
                            else Modifier,
                        )
                        .selectable(
                            selected = sel,
                            onClick = {
                                haptics.lightTap()
                                onTabSelected(index, sel)
                            },
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = Color.White),
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val c = if (sel) style.selected else style.unselected
                    Box {
                        if (tab.iconPainter != null) {
                            androidx.compose.foundation.Image(
                                painter = if (sel && tab.iconPainterSelected != null) tab.iconPainterSelected else tab.iconPainter,
                                contentDescription = tab.label,
                                colorFilter = if (sel && tab.iconPainterSelected != null) null else androidx.compose.ui.graphics.ColorFilter.tint(c),
                                modifier = Modifier.size(style.iconSize * tab.iconScale),
                            )
                        } else {
                            Icon(
                                if (sel) tab.iconFilled else tab.iconOutline,
                                contentDescription = tab.label,
                                tint = c,
                                modifier = Modifier.size(style.iconSize * tab.iconScale),
                            )
                        }
                        when {
                            tab.badgeCount > 0 -> Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = 0.dp)
                                    .height(16.dp)
                                    .wrapContentSize()
                                    .clip(CircleShape)
                                    .background(ShaghlColors.BadgeRed)
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (tab.badgeCount > 99) "99+" else tab.badgeCount.toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp,
                                )
                            }
                            tab.badgeDot -> Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 1.dp, y = 1.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ShaghlColors.BadgeRed),
                            )
                        }
                    }
                    Text(
                        tab.label, color = c, maxLines = 1, overflow = TextOverflow.Visible, softWrap = false,
                        style = labelStyle,
                        modifier = Modifier.padding(bottom = labelUnderPad),
                    )
                }
            }
        }
    }
}
