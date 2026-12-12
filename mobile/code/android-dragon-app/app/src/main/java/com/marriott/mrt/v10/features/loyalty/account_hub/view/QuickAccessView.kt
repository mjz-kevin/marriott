package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.extensions.isNumeric
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.QuickAccessItem

@Composable
fun QuickAccessView(
        items: List<QuickAccessItem>, rewardLevel: String?, onItemClicked: (QuickAccessItem) -> Unit
) {
    LazyRow(
            contentPadding = PaddingValues(horizontal = BonvoyTheme.generalDimens.space_xlarge),
            horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
    ) {
        items(items) {
            QuickAccessItemView(it, rewardLevel, onClick = onItemClicked)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun QuickAccessItemView(
        item: QuickAccessItem,
        rewardLevel: String?,
        modifier: Modifier = Modifier,
        onClick: (QuickAccessItem) -> Unit
) {
    Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                    .width(BonvoyTheme.generalDimens.space_xxlarge)
                    .semantics { testTagsAsResourceId = true }
                    .testTag("quickAccessButton")
    ) {
        Box(
                Modifier
                        .padding(bottom = 8.dp)
                        .defaultMinSize(BonvoyTheme.generalDimens.space_xxlarge)
                        .height(BonvoyTheme.generalDimens.space_xxlarge)
                        .width(IntrinsicSize.Min)) {
            Card(
                    Card.Type.TYPE_5, onClick = { onClick(item) }
            ) {
                Box(Modifier.fillMaxSize().testTag("quickAccessViewButton"), contentAlignment = Alignment.Center) {
                    Icon(
                            painterResource(item.iconRes),
                            null,
                            tint = rewardLevel.findRewardLevelComposeColorByCode(),
                            modifier = Modifier.size(24.dp)
                    )
                }
            }
            item.badge?.let {
                if (it.isNumeric()) {
                    Box(
                            Modifier
                                    .align(Alignment.TopEnd)
                                    .background(
                                            BonvoyTheme.colors.overlaySolid,
                                            RoundedCornerShape(50)
                                    )
                                    .size(BonvoyTheme.generalDimens.space_demi_xlarge)
                    ) {
                        Text(
                                it, Text.Type.BODY,
                                Text.Size.X_SMALL,
                                colorType = Text.ColorType.INVERSE,
                                maxLines = 1,
                                modifier = Modifier.align(Alignment.Center),
                                textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Text(
                            it, Text.Type.BODY,
                            Text.Size.X_SMALL,
                            colorType = Text.ColorType.INVERSE,
                            maxLines = 2,
                            modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(start = BonvoyTheme.generalDimens.space_medium)
                                    .offset(x = BonvoyTheme.generalDimens.space_small, y = (-2).dp)
                                    .background(
                                            StaticBonvoyColors.accent_10.copy(alpha = 0.8f),
                                            RoundedCornerShape(
                                                    topStart = BonvoyTheme.generalDimens.border_radius_m,
                                                    topEnd = BonvoyTheme.generalDimens.border_radius_m,
                                                    bottomStart = 0.dp,
                                                    bottomEnd = BonvoyTheme.generalDimens.border_radius_m
                                            )
                                    )
                                    .padding(
                                            horizontal = BonvoyTheme.generalDimens.space_small
                                    ),
                            textAlign = TextAlign.Center
                    )
                }
            }
        }
        Text(
                text = item.title,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(locale = "zh")
@Composable
private fun QuickAccessViewPreview_ZH() {
    BonvoyTheme {
        QuickAccessView(
                listOf(
                        QuickAccessItem(
                                QuickAccessItem.Type.ACCOUNT_ACTIVITY, R.drawable.ic_wallet,
                                "账户活动"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_REWARDS, R.drawable.ic_my_account_promotion_achieved_10,
                                "我的礼赏"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_REWARDS, R.drawable.ic_my_account_promotion_achieved_10,
                                "我的礼赏", "新"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_REWARDS, R.drawable.ic_my_account_promotion_achieved_10,
                                "我的礼赏", "9"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_REWARDS, R.drawable.ic_my_account_promotion_achieved_10,
                                "我的礼赏", "即将过期"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_TRIPS, R.drawable.ic_nav_trips_off_10,
                                "我的行程"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.WISHLIST, R.drawable.ic_heart_outlined_wishlist_10,
                                "我的收藏"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.CUSTOMER_SUPPORT, R.drawable.ic_customer_support,
                                "客户支持"
                        )
                ),
                "SLR"
        ) { }
    }
}
@Preview
@Composable
private fun QuickAccessViewPreview() {
    BonvoyTheme {
        QuickAccessView(
                listOf(
                        QuickAccessItem(
                                QuickAccessItem.Type.ACCOUNT_ACTIVITY, R.drawable.ic_wallet,
                                "Account Activity"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_REWARDS, R.drawable.ic_my_account_promotion_achieved_10,
                                "My Rewards"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_REWARDS, R.drawable.ic_my_account_promotion_achieved_10,
                                "My Rewards", "New"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_REWARDS, R.drawable.ic_my_account_promotion_achieved_10,
                                "My Rewards", "9"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_REWARDS, R.drawable.ic_my_account_promotion_achieved_10,
                                "My Rewards", "Expiring Soon"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.MY_TRIPS, R.drawable.ic_nav_trips_off_10,
                                "My Trips"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.WISHLIST, R.drawable.ic_heart_outlined_wishlist_10,
                                "Wishlist"
                        ),
                        QuickAccessItem(
                                QuickAccessItem.Type.CUSTOMER_SUPPORT, R.drawable.ic_customer_support,
                                "Customer Support"
                        )
                ),
                "SLR"
        ) { }
    }
}