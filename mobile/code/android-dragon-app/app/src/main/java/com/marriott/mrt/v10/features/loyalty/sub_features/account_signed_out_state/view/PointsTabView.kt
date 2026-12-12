package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.InfiniteHorizontalPager
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCard
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardEvents
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardState
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardStyle
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.RedeemEarnContent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.RedeemEarnItems

private const val IMAGE_RATIO = 311f / 184

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointsTabView(
    redeemEarnItems: RedeemEarnItems,
    processIntent: (MyAccountSignedOutIntent) -> Unit,
) {
    val redeems = redeemEarnItems.redeems ?: return
    val earns = redeemEarnItems.earns ?: return

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabPageTitles = listOf(R.string.ACCOUNT_POINTS_REDEEM, R.string.ACCOUNT_POINTS_EARN)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_demi_xlarge),
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier
                .padding(top = generalDimens.space_large)
                .padding(horizontal = generalDimens.space_xlarge),
            containerColor = Color.Transparent,
            edgePadding = 0.dp,
            divider = {},
            indicator = { tabPositions ->
                Box(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[selectedTabIndex])
                        .fillMaxWidth()
                        .height(3.dp)
                        .padding(end = generalDimens.space_demi_xlarge)
                        .clip(RoundedCornerShape(topStart = 100.dp, topEnd = 100.dp))
                        .background(colors.iconDecorative),
                )
            }
        ) {
            CompositionLocalProvider(LocalRippleConfiguration provides null) {
                tabPageTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = {
                            selectedTabIndex = index
                        },
                        modifier = Modifier
                            .wrapContentWidth()
                            .padding(end = generalDimens.space_demi_xlarge),
                        selectedContentColor = Color.Transparent,
                        content = {
                            Box(
                                modifier = Modifier.height(35.dp),
                                contentAlignment = Alignment.TopStart,
                            ) {
                                Text(
                                    text = title,
                                    type = Text.Type.SUB_TITLE,
                                    textSize = Text.Size.MEDIUM,
                                    colorType = if (selectedTabIndex == index) Text.ColorType.DEFAULT else Text.ColorType.ALTERNATE,
                                )
                            }
                        }
                    )
                }
            }
        }
        HorizontalDivider(color = colors.divider)
        if (selectedTabIndex == 0) {
            PointsHorizontalPager(
                items = redeems,
                mbox = TargetMbox.AccountSignout.REDEEM.mbox,
                processIntent = processIntent,
            )
        } else {
            PointsHorizontalPager(
                items = earns,
                mbox = TargetMbox.AccountSignout.EARN.mbox,
                processIntent = processIntent,
            )
        }
    }
}

@Composable
private fun PointsHorizontalPager(
    items: List<RedeemEarnContent>,
    mbox: String,
    processIntent: (MyAccountSignedOutIntent) -> Unit,
) {
    InfiniteHorizontalPager(
        actualSize = items.size,
        pageSize = PageSize.Fill,
        enableInfinite = items.size > 1,
        enableAutoCarousel = items.size > 1,
        pageSpacing = generalDimens.space_large,
        modifier = Modifier
            .padding(top = generalDimens.space_large)
            .height(184.dp),
        contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
        snapPosition = SnapPosition.Start,
    ) { index ->
        val item = items[index]
        LayeredStandardCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(IMAGE_RATIO),
            state = LayeredStandardCardState(
                headlineCopy = item.headlineText.orEmpty(),
                bodyCopy = item.bodyText,
            ),
            style = LayeredStandardCardStyle(
                backgroundImage = item.imageURL.orEmpty(),
            ),
            events = LayeredStandardCardEvents(
                onItemClick = {
                    processIntent(MyAccountSignedOutIntent.OnMerchandisingClick(index, item, mbox))
                },
                onItemImpression = {
                    processIntent(MyAccountSignedOutIntent.OnMerchandisingImpression(index, item, mbox))
                },
            ),
        )
    }
}

@MrtPreview
@Composable
private fun PointsTabViewPreview() {
    val items = listOf(
        RedeemEarnContent(
            tracking = null,
            imageURL = "",
            headlineText = "1用积分轻松兑换住宿、餐饮等礼遇",
            bodyText = "这是body text",
            destinationURL = "",
            offerExpirationDate = "",
        ),
        RedeemEarnContent(
            tracking = null,
            imageURL = "",
            headlineText = "2用积分轻松兑换住宿、餐饮等礼遇",
            bodyText = "这是body text",
            destinationURL = "",
            offerExpirationDate = "",
        ),
        RedeemEarnContent(
            tracking = null,
            imageURL = "",
            headlineText = "3用积分轻松兑换住宿、餐饮等礼遇",
            bodyText = "这是body text",
            destinationURL = "",
            offerExpirationDate = "",
        ),
    )
    BonvoyTheme {
        PointsTabView(
            redeemEarnItems = RedeemEarnItems(
                redeems = items,
                earns = items
            ),
            processIntent = { },
        )
    }
}
