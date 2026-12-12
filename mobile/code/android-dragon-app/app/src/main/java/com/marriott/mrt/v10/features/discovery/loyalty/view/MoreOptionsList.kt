package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AImage
import com.marriott.mrt.bonvoy_components.composables.ImageSource
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.MoreChoicesPage
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent

@Composable
fun MoreOptionsList(
    modifier: Modifier = Modifier,
    more: MoreChoicesPage?,
    pageInfo: PageInfo,
    processIntent: (DiscoverLoyaltyIntent) -> Unit
) {
    if (more == null) {
        return
    }

    Box(
        modifier = modifier
            .background(colors.baseBackground)
            .fillMaxWidth()
            .padding(top = generalDimens.space_large, bottom = generalDimens.space_xlarge)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = generalDimens.app_margin
            )
        ) {
            Text(
                text = more.title.orEmpty(),
                type = Text.Type.OVERLINE,
                textSize = Text.Size.X_SMALL,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = generalDimens.space_large),
                colorType = Text.ColorType.CUSTOM(colors.separatorInverse),
            )

            more.sections?.forEachIndexed { index, item ->
                LaunchedEffect(Unit) {
                    processIntent.invoke(
                        DiscoverLoyaltyIntent.OnMerchandisingImpression(
                            tracking = item.trackings?.firstOrNull(),
                            subTabPageName = pageInfo.pageName,
                            position = index,
                        )
                    )
                }
                ListLink(
                    type = ListLink.Type.SMALL,
                    header1 = item.title,
                    startImage = {
                        AImage(
                            imageSource = ImageSource.parse(item.icon?.url.orEmpty()),
                            contentDescription = item.title,
                            modifier = Modifier
                                .size(24.dp),
                            tint = colors.iconDefault
                        )
                    },
                    innerPadding = PaddingValues(),
                    endImage = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_right_10),
                            contentDescription = null,
                            tint = colors.iconDefault
                        )
                    },
                    horizontalDivider = index < more.sections.lastIndex
                ) {
                    item.target.takeIf { url -> url.isNullOrEmpty().not() }?.let { url ->
                        processIntent(
                            DiscoverLoyaltyIntent.OnMerchandisingClick(
                                tracking = item.trackings?.firstOrNull(),
                                subTabPageName = pageInfo.pageName,
                                position = index,
                                url = url,
                            )
                        )
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
fun MoreOptionsListPreview() {
    val cncms = DiscoverLoyaltyRepository.loadFallbackContent(LocalContext.current)
    BonvoyTheme {
        MoreOptionsList(
            modifier = Modifier.fillMaxWidth(),
            more = cncms?.moreChoicesPage,
            pageInfo = PageInfo(
                showStickySection = false,
                selectedTabContent = null,
                bottomSheetModel = null,
                sections = null,
                pageName = null,
            ),
        ) { }
    }
}
