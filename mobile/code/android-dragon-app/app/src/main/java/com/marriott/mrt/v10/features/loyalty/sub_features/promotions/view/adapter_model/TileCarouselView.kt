package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentPropertyTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.StandardCardItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.WishlistPropertyTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import java.util.Locale

@Composable
fun TileCarouselView(
        tile: CarouselBaseTileListItem,
        onNewPromotionDetailsClick: (String) -> Unit,
        onRegisterNewPromotionClick: (id: String, title: String) -> Unit,
        modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState { tile.carouselTileList?.size ?: 0 }

    Column(modifier.fillMaxSize()) {
        if (tile.carouselTileList?.isNotEmpty() == true) {
            if (tile.showHeaderDivider) {
                Divider(
                        Modifier.padding(
                                bottom = generalDimens.space_large,
                                start = generalDimens.space_xlarge, end = generalDimens.space_xlarge
                        )
                )
            }
            if (tile.includeHeader) {
                Row(
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.Start)
                            .padding(
                                vertical = generalDimens.space_large,
                                horizontal = generalDimens.space_xlarge
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                            text = tile.categoryTitleText,
                            type = Text.Type.OVERLINE,
                            textSize = Text.Size.SMALL,
                            maxLines = 2,
                            autoSizeTextConstraint = AutoSizeTextConstraint.Height(11.sp),
                            modifier = Modifier.testTag("categoryTitleText")
                    )

                    if (tile.viewAllVisibility) {
                        TextButton(
                                label = stringResource(id = R.string.VIEW_ALL_TITLE),
                                rightIcon = R.drawable.ic_forward_arrow_10,
                        ) {}
                    }
                }
            }
            Box(Modifier.fillMaxSize()) {
                HorizontalPager(
                        state = pagerState,
                        pageSize = PageSize.Fill,
                        pageSpacing = generalDimens.space_large,
                        modifier = Modifier.applyIf(tile.getCarouselConstraintRatio() != null) {
                            aspectRatio(tile.getCarouselConstraintRatio()!!).testTag("standardPromoScroll")
                        },
                        contentPadding = PaddingValues(
                                horizontal = generalDimens.space_xlarge
                        ),
                        snapPosition = SnapPosition.Start,
                        beyondViewportPageCount = 1
                ) { page ->
                    when (val item = tile.carouselTileList[page]) {
                        is PromotionTileItem ->
                            NewPromotionTileItemView(tile = item, onNewPromotionDetailsClick, {
                                onRegisterNewPromotionClick(it, item.title ?: "")
                            })

                        is StandardCardItem ->
                            StandardCardItemView(item = item)

                        is RecentPropertyTileItem ->
                            RecentPropertyTileItemView(tile = item)

                        is WishlistPropertyTileItem ->
                            WishlistPropertyTileItemView(tile = item)

                        is RecentlyViewedTileItem -> {
                            when (item.type) {
                                RecentViewedRepository.RecentlyViewedType.PROPERTY ->
                                    RecentlyViewedTileItemView(tile = item)

                                RecentViewedRepository.RecentlyViewedType.EVENT ->
                                    RecentlyViewedEventTileItemView(tile = item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
fun TileCarouselViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(20.dp)) {
            TileCarouselView(
                CarouselBaseTileListItem(
                    tileItemType = CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS,
                    laneTitle = "New Promotions",
                    includeHeader = true,
                    showHeaderDivider = true,
                    carouselTileList = listOf(
                        PromotionTileItem(
                            promotionId = "123",
                            title = "Earn 1,000 Bonus Points & 1 Bonus Elite Night Credit Each Night",
                            body = "Bonus Points? Higher Elite Status? 1,000 Times. Yes.",
                            tileDescription = "New Room Promo",
                            imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            itemIndex = 0,
                            totalCards = 1
                        ),
                        PromotionTileItem(
                            promotionId = "123",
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

                        override fun getString(id: Int, locale: Locale): String {
                            return ""
                        }

                        override fun getString(id: Int, vararg formatArgs: Any): String {
                            return ""
                        }

                        override fun getQuantityString(id: Int, quantity: Int): String {
                            return ""
                        }

                        override fun getQuantityString(
                            id: Int, quantity: Int, vararg formatArgs: Any
                        ): String {
                            return "1"
                        }

                        override fun getStringArray(resourceId: Int): Array<String> {
                            return emptyArray()
                        }
                    }
                ),
                {},
                { _, _ -> }
            )
        }
    }
}