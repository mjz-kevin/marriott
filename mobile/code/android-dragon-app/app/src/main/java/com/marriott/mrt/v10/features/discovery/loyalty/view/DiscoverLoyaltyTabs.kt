package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import kotlin.math.max

@Composable
fun DiscoverLoyaltyTabs(
    modifier: Modifier = Modifier,
    tabTitles: List<String>,
    selectedTabIndex: Int,
    levelType: String?,
    onTabSelected: (Int) -> Unit
) {
    val spaceDemiXlarge = BonvoyTheme.generalDimens.space_demi_xlarge
    Box(
        modifier = modifier
            .fillMaxWidth()
            .layout { measure, constraint ->
                val placeable = measure.measure(constraint)
                layout(
                    placeable.width,
                    max(0, placeable.height - spaceDemiXlarge.roundToPx())
                ) {
                    placeable.place(0, -spaceDemiXlarge.roundToPx())
                }
            }
            .clip(
                shape = RoundedCornerShape(
                    topStart = spaceDemiXlarge,
                    topEnd = spaceDemiXlarge,
                )
            )
            .background(color = BonvoyTheme.colors.cardBackground)
            .padding(
                start = BonvoyTheme.generalDimens.space_demi_large + BonvoyTheme.generalDimens.space_medium,
                top = BonvoyTheme.generalDimens.space_small,
            )
    ) {
        ScrollingTabRow(
            selectedTabIndex = selectedTabIndex,
            tabs = tabTitles,
            isTextColorTypeFixed = true,
            onTabSelected = onTabSelected,
            indicatorColor = levelType.findRewardLevelComposeColorByCode(),
        )
    }
}

@Preview
@Composable
fun DiscoverLoyaltyTabsPreview() {
    BonvoyTheme {
        DiscoverLoyaltyTabs(
            tabTitles = listOf("会员日", "兑换积分", "赚取积分"),
            selectedTabIndex = 0,
            levelType = "MRD",
            onTabSelected = { _ -> }
        )
    }
}
