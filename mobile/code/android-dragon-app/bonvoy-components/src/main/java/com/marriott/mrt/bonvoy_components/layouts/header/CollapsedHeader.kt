@file:OptIn(ExperimentalMaterial3Api::class)

package com.marriott.mrt.bonvoy_components.layouts.header

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.marriott.mrt.bonvoy_components.layouts.CollapsableHeaderScreen
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles

/**
 * The collapsed header for a [CollapsableHeaderScreen].  This composable displays a `TopAppBar`
 * that animates its bottom padding and title alpha based on the scroll position.
 *
 * @param title The title text to display in the header.
 * @param onNavigationBackClick Callback function invoked when the navigation icon is clicked.
 * @param headerOffsetPx The current vertical offset of the header, in pixels.  This value
 *                       should be negative when the header is being collapsed (scrolling down).
 * @param maxOffset The maximum (negative) offset that `headerOffsetPx` can reach.  This represents
 *                  the fully collapsed state.
 * @param leftNavigationIconResource The drawable resource ID for the navigation icon (e.g., a back arrow).
 * @param leftNavigationContentDescriptionResource The string resource ID for the content description of
 *                                               the navigation icon (for accessibility).
 */
@Composable
fun CollapsedHeader(
    title: String,
    onNavigationBackClick: () -> Unit,
    headerOffsetPx: Float,
    maxOffset: Float,
    @DrawableRes
    leftNavigationIconResource: Int,
    @StringRes
    leftNavigationContentDescriptionResource: Int? = null,
    showDivider: Boolean = true,
    removeBottomPadding: Boolean = false,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    // 0.0 = fully expanded, 1.0 = fully collapsed.
    val collapseProgress = if (maxOffset == 0f) 0f else -headerOffsetPx / -maxOffset

    // Animate the bottom padding from 20.dp (expanded) to 0.dp (collapsed)
    val bottomPadding =
        if (removeBottomPadding) LocalBonvoyGeneralDimens.current.space_none else LocalBonvoyGeneralDimens.current.shadow_01
    val animatedBottomPadding by animateDpAsState(
        targetValue = lerp(
            bottomPadding,
            LocalBonvoyGeneralDimens.current.space_none,
            collapseProgress
        ),
        label = ""
    )

    Column(modifier = Modifier.background(color = LocalBonvoyColors.current.headerBackground)) {
        TopAppBar(
            modifier = Modifier
                .padding(
                    start = LocalBonvoyGeneralDimens.current.space_large,
                    end = LocalBonvoyGeneralDimens.current.space_large,
                    top = 0.dp,
                    bottom = animatedBottomPadding,
                ),
            windowInsets = windowInsets,
            title = {
                Text(
                    text = title,
                    modifier = Modifier.alpha(collapseProgress),
                    style = LocalBonvoyTextStyles.current.textBodyMedium,
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = onNavigationBackClick
                ) {
                    Icon(
                        painter = painterResource(leftNavigationIconResource),
                        contentDescription = leftNavigationContentDescriptionResource?.let {
                            stringResource(
                                it
                            )
                        }
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = LocalBonvoyColors.current.headerBackground,
                titleContentColor = LocalBonvoyColors.current.defaultText,
                navigationIconContentColor = LocalBonvoyColors.current.iconDefault
            )
        )

        // Do Not show the border unless scrolling has started
        if (collapseProgress > 0.0 && showDivider) {
            Box(
                modifier = Modifier
                    .height(1.dp)
                    .fillMaxWidth()
                    .background(color = LocalBonvoyColors.current.divider)
            )
        }
    }
}
