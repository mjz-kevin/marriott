package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.composables.AImage
import com.marriott.mrt.bonvoy_components.composables.ImageSource
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingSectionBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.Media
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent

@Composable
fun SectionHeader(
    section: MarketingSectionBlock,
    pageInfo: PageInfo,
    modifier: Modifier = Modifier,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    LaunchedEffect(Unit) {
        processIntent(
            DiscoverLoyaltyIntent.OnMerchandisingImpression(
                tracking = section.trackings?.firstOrNull(),
                subTabPageName = pageInfo.pageName,
                position = 0,
            )
        )
    }
    Column(
        modifier = modifier.padding(horizontal = generalDimens.app_margin),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AImage(
                imageSource = ImageSource.parse(section.icon?.url.orEmpty()),
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Crop,
                tint = colors.iconDefault,
            )
            Text(
                text = section.title.orEmpty(),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.X_LARGE,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (!section.description.isNullOrEmpty()) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        end = generalDimens.space_small
                    ),
                text = section.description,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL
            )
        }
    }
}

@MrtPreview
@Composable
private fun PreviewSubsectionHeader() {
    BonvoyTheme {
        Column {
            SectionHeader(
                section = MarketingSectionBlock(
                    icon = Media("https://www.marriott.com/hotel.png"),
                    title = "酒店",
                    description = "探索在30余个酒店品牌及超过10,000个全球目的地兑换积分与奖励的方式。",
                    subSections = null,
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

            SectionHeader(
                section = MarketingSectionBlock(
                    icon = Media("https://www.marriott.com/hotel.png"),
                    title = "酒店",
                    description = null,
                    subSections = null,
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
