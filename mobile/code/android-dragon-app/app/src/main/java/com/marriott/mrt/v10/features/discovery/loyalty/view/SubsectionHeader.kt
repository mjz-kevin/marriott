package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.discovery.loyalty.model.CommonCta
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingSectionBlockSubSection
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent

@Composable
fun SubsectionHeader(
    modifier: Modifier = Modifier,
    subSection: MarketingSectionBlockSubSection,
    pageInfo: PageInfo,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    if (subSection.title.isNullOrEmpty()) {
        return
    }
    LaunchedEffect(Unit) {
        processIntent(
            DiscoverLoyaltyIntent.OnMerchandisingImpression(
                tracking = subSection.trackings?.firstOrNull(),
                subTabPageName = pageInfo.pageName,
                position = 0,
            )
        )
    }
    Row(
        modifier = modifier
            .padding(horizontal = generalDimens.app_margin)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier
                .weight(1f)
                .padding(
                    end = generalDimens.space_small
                ),
            text = subSection.title,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.SMALL
        )
        subSection.cta?.takeIf { it.isValid() }?.let { cta ->
            TextButton(
                label = cta.text.orEmpty(),
                rightIcon = R.drawable.ic_forward_arrow_10,
                action = {
                    subSection.cta.takeIf { cta -> !(cta.target?.isEmpty() ?: false) }?.let { cta ->
                        processIntent(
                            DiscoverLoyaltyIntent.OnMerchandisingClick(
                                tracking = subSection.trackings?.firstOrNull(),
                                subTabPageName = pageInfo.pageName,
                                position = 0,
                                url = cta.target.orEmpty(),
                            )
                        )
                    }
                }
            )
        }
    }
}

private fun CommonCta.isValid() = text?.isNotEmpty() ?: false && target?.isNotEmpty() ?: false

@MrtPreview
@Composable
private fun PreviewSubsectionHeader() {
    BonvoyTheme {
        Column {
            SubsectionHeader(
                subSection = MarketingSectionBlockSubSection(
                    title = "转换积分合作伙伴计划",
                    cta = CommonCta("查看更多", "https://marriott.com.cn"),
                    cardList = null,
                    id = null,
                    trackings = null,
                ),
                pageInfo = PageInfo(
                    showStickySection = false,
                    selectedTabContent = null,
                    bottomSheetModel = null,
                    sections = null,
                    pageName = null,
                ),
                processIntent = {},
            )
            Divider(modifier = Modifier.height(4.dp), isHorizontal = true)
            SubsectionHeader(
                subSection = MarketingSectionBlockSubSection(
                    title = "积分玩法攻略",
                    cta = null,
                    cardList = null,
                    id = null,
                    trackings = null,
                ),
                pageInfo = PageInfo(
                    showStickySection = false,
                    selectedTabContent = null,
                    bottomSheetModel = null,
                    sections = null,
                    pageName = null,
                ),
                processIntent = {},
            )
        }
    }
}
