package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.PromotionInfo
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.NewPromotionTileItemView
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionInProgressTileItemView
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionNotInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionNotInProgressTileItemView
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.TileCarouselView
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.StandardCardItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import java.util.Locale

@SuppressWarnings("LongComposableMethod")
@Composable
fun PromotionTileView(
    promotionInfo: PromotionInfo,
    onNewPromotionDetailsClicked: (String) -> Unit,
    onRegisterNewPromotionClicked: (String) -> Unit,
    onRegisteredPromotionDetailsClicked: (String) -> Unit,
    onPromotionNotInProgressButtonDetailCLicked: (String) -> Unit,
    onBookClicked: () -> Unit,
    onViewAllClicked: () -> Unit,
) {
    Column(
        Modifier
            .background(BonvoyTheme.colors.contentBackground)
            .padding(vertical = generalDimens.space_demi_xlarge),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        Row(
            Modifier.padding(horizontal = generalDimens.space_xlarge),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.promotion_offer_icon),
                contentDescription = null,
                modifier = Modifier
                    .padding(end = generalDimens.space_medium)
                    .size(20.dp)
                    .padding(1.dp),
                tint = BonvoyTheme.colors.iconDefault
            )
            Text(
                R.string.ACCOUNT_TAB_REFRESH_PROMOTIONS_AND_OFFERS, Text.Type.SUB_TITLE,
                Text.Size.LARGE, maxLines = 2, modifier = Modifier.testTag("promoOfferTitle")
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                stringResource(R.string.VIEW_MORE_TITLE),
                rightIcon = R.drawable.ic_forward_arrow_10,
                modifier = Modifier.testTag("viewMoreButton")
            ) {
                onViewAllClicked()
            }
        }
        val listState = rememberLazyListState()
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
            flingBehavior = rememberSnapFlingBehavior(listState)
        ) {
            items(promotionInfo.registeredInProgressPromotions ?: emptyList()) {
                RegisteredPromotionInProgressTileItemView(
                    it, onRegisteredPromotionDetailsClicked, onBookClicked,
                    Modifier.fillParentMaxWidth(),
                    showBonusPointsAndNights = false
                )
            }
            items(promotionInfo.registeredNotInProgressPromotions ?: emptyList()) {
                RegisteredPromotionNotInProgressTileItemView(
                    it, onPromotionNotInProgressButtonDetailCLicked,
                    Modifier.fillParentMaxWidth()
                )
            }
        }

        promotionInfo.newPromotions?.let {
            val state = rememberLazyListState()
            LazyRow(
                state = state, flingBehavior = rememberSnapFlingBehavior(lazyListState = state),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = generalDimens.space_xlarge
                ),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
            ) {
                items(it) {
                    NewPromotionTileItemView(
                        it, onNewPromotionDetailsClicked, onRegisterNewPromotionClicked,
                        Modifier
                            .fillParentMaxWidth()
                            .aspectRatio(1f),
                        showNewPromotionBadge = true
                    )
                }
            }
        }
        if (!promotionInfo.activationMboxes.isNullOrEmpty()
            && (!promotionInfo.registeredInProgressPromotions.isNullOrEmpty() ||
                !promotionInfo.registeredNotInProgressPromotions.isNullOrEmpty() ||
                !promotionInfo.newPromotions.isNullOrEmpty())
        ) {
            Divider(Modifier.padding(horizontal = generalDimens.space_xlarge))
        }
        promotionInfo.activationMboxes?.forEach {
            GenericItem(
                item = it,
                onNewPromotionDetailsClicked = onNewPromotionDetailsClicked,
                onRegisterNewPromotionClicked = onRegisterNewPromotionClicked,
                onRegisteredPromotionDetailsClicked = onRegisteredPromotionDetailsClicked,
                onPromotionNotInProgressButtonDetailCLicked = onPromotionNotInProgressButtonDetailCLicked,
                onBookClicked = onBookClicked,
            )
        }
    }
}

@Composable
private fun GenericItem(
        item: GenericItem,
        onNewPromotionDetailsClicked: (String) -> Unit,
        onRegisterNewPromotionClicked: (String) -> Unit,
        onRegisteredPromotionDetailsClicked: (String) -> Unit,
        onPromotionNotInProgressButtonDetailCLicked: (String) -> Unit,
        onBookClicked: () -> Unit,
) {
    when (item) {
        is CarouselBaseTileListItem -> TileCarouselView(
            tile = item, onNewPromotionDetailsClicked, { id, _ ->
            onRegisterNewPromotionClicked(id)
        }
        )

        is RegisteredPromotionInProgressItem -> RegisteredPromotionInProgressTileItemView(
            tile = item, onRegisteredPromotionDetailsClicked, onBookClicked
        )

        is RegisteredPromotionNotInProgressItem -> RegisteredPromotionNotInProgressTileItemView(
            tile = item, onPromotionNotInProgressButtonDetailCLicked
        )
    }
}

@SuppressWarnings("LongComposableMethod", "NoTrailingSpaces")
@MrtPreview
@Composable
private fun PromotionTileViewPreview() {
    val contentResolver = object : MRTContentResolver {
        override fun getString(id: Int): String {
            return ""
        }

        override fun getString(
            id: Int, locale: Locale
        ): String {
            return ""
        }

        override fun getString(
            id: Int, vararg formatArgs: Any
        ): String {
            return ""
        }

        override fun getQuantityString(
            id: Int, quantity: Int
        ): String {
            return ""
        }

        override fun getQuantityString(
            id: Int, quantity: Int,
            vararg formatArgs: Any
        ): String {
            return "1"
        }

        override fun getStringArray(
            resourceId: Int
        ): Array<String> {
            return emptyArray()
        }
    }
    BonvoyTheme {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            PromotionTileView(
                promotionInfo = PromotionInfo(
                    newPromotions = listOf(
                        PromotionTileItem(
                            promotionId = "123",
                            title = "Earn 1,000 Bonus Points & 1 Bonus Elite Night Credit Each Night",
                            body = "Bonus Points? Higher Elite Status? 1,000 Times. Yes.",
                            tileDescription = "New Room Promo",
                            imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            itemIndex = 0,
                            totalCards = 1
                        )
                    ),
                    registeredInProgressPromotions = listOf(
                        RegisteredPromotionInProgressItem(
                            promotionId = "123",
                            promotionImageUrl = "",
                            promotionHeader = "Unlock More: Get 2,000 bonus points, then get even more.",
                            promotionPointsEarned = "4000",
                            maxHurdle = 100,
                            hurdleAchieved = 50,
                            promotionNoOfStay = "1 of 2 Stays",
                            promotionButtonDetail = "Book a Stay",
                            endDate = "Earn until 12/31/19",
                            rewardLevelType = SILVER_LIFETIME_MEMBER,
                            hurdleAchievedString = "4000",
                            isNightsPromotion = true,
                            isTasteOfGoldPromotion = false,
                            promotionPointsEarnedTitle = R.string.BONUS_POINTS_EARNED,
                            isGlobalPromotion = true,
                            isLastItem = false,
                            hurdleProgress = 50,
                            progressDrawable = R.drawable.ic_promotion_background_drawable_10,
                            promotionBody = null
                        )
                    ),
                    registeredNotInProgressPromotions = listOf(
                        RegisteredPromotionNotInProgressItem(
                            promotionId = "123",
                            promotionImageUrl = "",
                            promotionHeader = "Unlock More: Get 2,000 bonus points, then get even more.",
                            promotionPointsEarned = "4000",
                            endDate = "Earn until 12/31/19",
                            hurdleAchievedString = "4000",
                            isTasteOfGoldPromotion = false,
                            promotionPointsEarnedTitle = R.string.BONUS_POINTS_EARNED,
                            isGlobalPromotion = true,
                            isLastItem = false
                        )
                    ),
                    activationMboxes = listOf(
                        CarouselBaseTileListItem(
                            tileItemType = CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS,
                            laneTitle = "New Promotions",
                            includeHeader = false,
                            showHeaderDivider = false,
                            carouselTileList = listOf(
                                StandardCardItem(
                                    "blah", "headline", "body", "", "", "",
                                    0, 3, "desc",
                                    true,
                                    "", "",
                                    "memberExclusive",
                                    false, 2, null, {}
                                )
                            ),
                            contentResolver = contentResolver
                        )
                    ),
                ),
                onNewPromotionDetailsClicked = {},
                onRegisterNewPromotionClicked = {},
                onRegisteredPromotionDetailsClicked = {},
                onPromotionNotInProgressButtonDetailCLicked = {},
                onBookClicked = {},
                onViewAllClicked = {},
            )
        }
    }
}
