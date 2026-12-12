package com.marriott.mrt.bonvoy_components.layouts.header

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.marriott.mrt.bonvoy_components.layouts.CollapsableHeaderScreen
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles

/**
 * The expanded header for a [CollapsableHeaderScreen]. This composable displays a large title
 * that fades out as the user scrolls down, collapsing the header.
 *
 * @param title The title text to display.
 * @param headerOffsetPx The current vertical offset of the header, in pixels. This value should
 *                       be negative when the header is being collapsed (scrolling down).
 * @param minContentScrollRange The height of the header when fully expanded, in Dp.  This usually
 *                              corresponds to the desired maximum height of the expanded header.
 */
private const val HEADER_VISIBILITY_THRESHOLD = 0.05f

@Composable
fun ExpandedHeader(
        title: String,
        headerOffsetPx: Float,
        minContentScrollRange: Dp,
) {
    val offsetDp = with(LocalDensity.current) { headerOffsetPx.toDp() }

    val minContentScrollPx = with(LocalDensity.current) { minContentScrollRange.toPx() }

    val collapseProgress = (-headerOffsetPx / minContentScrollPx).coerceIn(0f, 1f)

    val visibilityThreshold = HEADER_VISIBILITY_THRESHOLD
    val isVisible = collapseProgress < visibilityThreshold

    AnimatedVisibility(
            modifier = Modifier
                    .zIndex(-1f)
                    .offset(y = offsetDp),
            visible = isVisible,
            enter = expandVertically(
                    expandFrom = Alignment.Top,
                    animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                    )
            ),
            exit = shrinkVertically(
                    shrinkTowards = Alignment.Top,
                    animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                    )
            )
    ) {
        Text(
                textAlign = TextAlign.Left,
                text = title,
                modifier = Modifier
                        .fillMaxWidth()
                        .background(LocalBonvoyColors.current.headerBackground)
                        .padding(
                                start = LocalBonvoyGeneralDimens.current.space_xlarge,
                                end = LocalBonvoyGeneralDimens.current.space_xlarge,
                                bottom = LocalBonvoyGeneralDimens.current.space_large
                        ),
                style = LocalBonvoyTextStyles.current.textTitleSmall,
        )
    }
}
