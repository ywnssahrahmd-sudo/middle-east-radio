package iq.shaghl.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ShaghlTab(
    val label: String,
    val iconOutline: ImageVector,
    val iconFilled: ImageVector,
    /** Unread count badge (red). 0 = hidden, >99 shows "99+". */
    val badgeCount: Int = 0,
    /** Small red dot badge (e.g. pending requests on profile). */
    val badgeDot: Boolean = false,
)

/**
 * Bottom bar exactly as shipped in v62: flat 62dp bar on surface color with a
 * 0.5dp top divider, five tabs, no elevation. The selected tab's icon AND
 * label sit inside one static rounded pill (secondaryContainer, radius 12,
 * width = screen/5 - 4, about 54dp tall, starting 6dp above the icon). No
 * sliding or fading animation — that variant was rejected. Light 12ms/26
 * haptic on every tap. Tapping the selected tab asks the caller to reset it.
 */
@Composable
fun ShaghlBottomBar(
    tabs: List<ShaghlTab>,
    selectedIndex: Int,
    onTabSelected: (index: Int, isReselect: Boolean) -> Unit,
) {
    val haptics = rememberShaghlHaptics()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val pillWidth = (screenWidthDp / tabs.size - 4).dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.lightTap()
                                onTabSelected(index, selected)
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    // Static pill behind selected icon + label.
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .width(pillWidth)
                                .height(54.dp)
                                .offset(y = (-2).dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box {
                            Icon(
                                imageVector = if (selected) tab.iconFilled else tab.iconOutline,
                                contentDescription = tab.label,
                                tint = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(23.dp),
                            )
                            when {
                                tab.badgeCount > 0 -> Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 8.dp, y = (-4).dp)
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
                                        .offset(x = 2.dp, y = (-1).dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(ShaghlColors.BadgeRed),
                                )
                            }
                        }
                        Text(
                            text = tab.label,
                            style = ShaghlTypography.BottomBarLabel,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
