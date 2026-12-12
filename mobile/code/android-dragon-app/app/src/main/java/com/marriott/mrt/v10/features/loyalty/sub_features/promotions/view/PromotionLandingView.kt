package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.PastPromotionItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.PastPromotionTileItemView
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.PromotionLandingCategoryHeaderItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.PromotionLandingTitleHeaderItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionInProgressTileItemView
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionNotInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionNotInProgressTileItemView
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.TileCarouselView
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model.PromotionsLandingViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model.PromotionsState
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import java.util.Locale

@Composable
fun PromotionLandingView(viewModel: PromotionsLandingViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    PromotionLandingViewContent(
            state = state, viewModel::onBackClicked, viewModel::onNewPromotionDetailsButtonClicked,
            viewModel::onRegisterButtonClicked,
            viewModel::onRegisteredPromotionButtonDetailCLicked,
            viewModel::onPromotionNotInProgressButtonDetailCLicked,
            viewModel::onPastPromotionClicked,
            viewModel::onBookStayClicked
    )
}

@Composable
fun PromotionLandingViewContent(
        state: PromotionsState, onBackClicked: () -> Unit,
        onNewPromotionDetailsClicked: (String) -> Unit,
        onRegisterNewPromotionClicked: (String) -> Unit,
        onRegisteredPromotionDetailsClicked: (String) -> Unit,
        onPromotionNotInProgressButtonDetailCLicked: (String) -> Unit,
        onPastPromotionClicked: (String) -> Unit,
        onBookClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            title = stringResource(id = R.string.PROMOTIONS_AND_OFFERS),
            onLeftIconClicked = onBackClicked
    ) {
        LazyColumn(
                modifier = Modifier
                        .background(colors.contentBackground)
                        .padding(
                                top = generalDimens.space_large
                        ),
                verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
        ) {
            items(state.promotionList) { promo ->
                when (promo) {
                    is CarouselBaseTileListItem -> TileCarouselView(
                            tile = promo, onNewPromotionDetailsClicked, { id, _ ->
                                onRegisterNewPromotionClicked(id)
                    }
                    )

                    is RegisteredPromotionInProgressItem -> RegisteredPromotionInProgressTileItemView(
                            tile = promo,
                            onRegisteredPromotionDetailsClicked, onBookClicked
                    )

                    is RegisteredPromotionNotInProgressItem -> RegisteredPromotionNotInProgressTileItemView(
                            tile = promo, onPromotionNotInProgressButtonDetailCLicked
                    )

                    is PastPromotionItem -> PastPromotionTileItemView(
                            tile = promo, onPastPromotionClicked
                    )

                    is PromotionLandingCategoryHeaderItem -> {
                        Text(
                                text = promo.promotionCategoryHeader, type = Text.Type.OVERLINE,
                                textSize = Text.Size.SMALL, modifier = Modifier.padding(
                                horizontal = generalDimens.space_xlarge
                        )
                        )
                    }

                    is PromotionLandingTitleHeaderItem -> {
                        Text(
                                text = stringResource(id = R.string.PROMOTIONS),
                                type = Text.Type.NUMERIC, textSize = Text.Size.SMALL,
                                modifier = Modifier.padding(
                                        horizontal = generalDimens.space_large
                                )
                        )
                    }
                }
            }
        }
    }
}


@Preview
@Composable
fun PromotionLandingViewPreview() {
    BonvoyTheme {
        PromotionLandingViewContent(
                state = PromotionsState(
                        listOf(CarouselBaseTileListItem(
                                tileItemType = CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS,
                                laneTitle = "New Promotions",
                                includeHeader = true,
                                showHeaderDivider = false,
                                carouselTileList = listOf(
                                        PromotionTileItem(
                                                promotionId = "123",
                                                title = "Brand New Rooms",
                                                body = "Register to always get a new room",
                                                tileDescription = "New Room Promo",
                                                itemIndex = 0,
                                                totalCards = 1
                                        ),
                                        PromotionTileItem(
                                                promotionId = "1234",
                                                title = "Brand Old Rooms",
                                                body = "Register to always get a new room",
                                                tileDescription = "New Room Promo",
                                                itemIndex = 0,
                                                totalCards = 1
                                        )
                                ),
                                contentResolver = object : MRTContentResolver {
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
                                            id: Int, quantity: Int, vararg formatArgs: Any
                                    ): String {
                                        return "1"
                                    }

                                    override fun getStringArray(
                                            resourceId: Int
                                    ): Array<String> {
                                        return emptyArray()
                                    }
                                }
                        ),
                               PromotionLandingCategoryHeaderItem("Current Promotions"),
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
                               ),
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
                        )
                ), {}, {}, {}, {}, {}, {}, {}
        )
    }
}