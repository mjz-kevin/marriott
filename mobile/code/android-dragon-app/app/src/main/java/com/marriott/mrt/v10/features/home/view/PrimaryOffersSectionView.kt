package com.marriott.mrt.v10.features.home.view

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PageSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.InfiniteHorizontalPager
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.StandardCardItemView
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.StandardCardItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import java.util.Locale

@Composable
fun PrimaryOffersSectionView(
        tile: CarouselBaseTileListItem,
        modifier: Modifier = Modifier
) {
    // CNAPP-1660 filter duplicate contents based on 3 attributes according to page:
    // https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/1505919196/Android+-+Mbox
    val items = remember(tile.carouselTileList) {
        tile.carouselTileList?.mapNotNull { it as? StandardCardItem }
                ?.distinctBy { it.headlineText + it.imageUrl + it.destinationUrl } ?: emptyList()
    }
    Column(modifier
                   .fillMaxWidth()
                   .padding(bottom = BonvoyTheme.generalDimens.space_large)) {
        if (items.isNotEmpty()) {
            if (tile.showHeaderDivider) {
                Divider(
                        Modifier.padding(
                                bottom = BonvoyTheme.generalDimens.space_large,
                                start = BonvoyTheme.generalDimens.space_xlarge,
                                end = BonvoyTheme.generalDimens.space_xlarge
                        )
                )
            }
            if (tile.includeHeader) {
                Row(
                        Modifier
                                .fillMaxWidth()
                                .align(Alignment.Start)
                                .padding(
                                        vertical = BonvoyTheme.generalDimens.space_large,
                                        horizontal = BonvoyTheme.generalDimens.space_xlarge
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
                    )
                }
            }
            Column(
                    Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(
                    BonvoyTheme.generalDimens.space_large
            )
            ) {
                if (items.size == 1) {
                    StandardCardItemView(
                            item = items.first(),
                            Modifier
                                    .fillMaxWidth()
                                    .applyIf(tile.getCarouselConstraintRatio() != null) {
                                        aspectRatio(tile.getCarouselConstraintRatio()!!)
                                    }
                                    .padding(
                                            horizontal = BonvoyTheme.generalDimens.space_xlarge
                                    )
                    )
                } else {
                    PrimaryOfferCarouselView(items.take(12), tile.getCarouselConstraintRatio())
                }
            }
        }
    }
}

// If pager 1 has more than 5 items, only show 3 items and show the rest in a second row
private const val PAGER_1_MAX_ITEMS = 5
private const val PAGER_1_REDUCED_ITEMS = 3

@Composable
private fun PrimaryOfferCarouselView(
        items: List<StandardCardItem>,
        aspectRatio: Float?
) {
    val pager1Items = remember(items) {
        items.take(
                if (items.size > PAGER_1_MAX_ITEMS) {
                    PAGER_1_REDUCED_ITEMS
                } else {
                    items.size
                }
        )
    }

    InfiniteHorizontalPager(
            actualSize = pager1Items.size,
            pageSize = PageSize.Fill,
            pageSpacing = BonvoyTheme.generalDimens.space_large,
            modifier = Modifier.applyIf(aspectRatio != null) {
                aspectRatio(aspectRatio!!).testTag(
                        "standardPromoScroll"
                )
            },
            contentPadding = PaddingValues(
                    horizontal = BonvoyTheme.generalDimens.space_xlarge
            ),
            snapPosition = SnapPosition.Start,
    ) { index ->
        val item = pager1Items[index]
        StandardCardItemView(item)
    }

    LazyRow(
            contentPadding = PaddingValues(horizontal = BonvoyTheme.generalDimens.space_xlarge),
            horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large),

    ) {
        items(items.drop(pager1Items.size)) {
            SmallCardItemView(it, Modifier.size(171.dp, 239.dp))
        }
    }
}

@Composable
private fun SmallCardItemView(item: StandardCardItem, modifier: Modifier = Modifier) {
    Card(
            type = Card.Type.TYPE_4,
            modifier = modifier.fillMaxSize(),
            onClick = {
                item.getItemActionCallback().onItemClicked()
            }
    ) {
        Box(Modifier.fillMaxSize()) {
            item.imageUrl?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    DynamicImage(
                            url = it,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .blur(25.dp)
                    )
                    Box(
                            Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .background(BonvoyTheme.colors.overlayBlur)
                    )
                } else {
                    Box(
                            Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .background(StaticBonvoyColors.card_background_dark)
                    )
                }
                DynamicImage(
                        url = it,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .aspectRatio(1f)
                )
            }
            if (item.getOfferTagText() != 0) {
                val iconResId = item.getOfferTagIcon()
                LabelOverlay(
                        text = stringResource(item.getOfferTagText()),
                        iconStart = if (iconResId != 0 && iconResId != Int.MIN_VALUE) painterResource(
                                id = iconResId
                        ) else null,
                        modifier = Modifier.padding(6.dp)
                )
            }
            Box(
                    Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(68.dp)
                            .padding(BonvoyTheme.generalDimens.card_margin_default)
            ) {
                Text(
                        text = item.headlineText,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.SMALL,
                        maxLines = 2,
                        colorType = Text.ColorType.CUSTOM(
                                StaticBonvoyColors.default_text_dark
                        ),
                        modifier = Modifier
                                .align(Alignment.TopStart)
                                .fillMaxWidth()
                                .testTag("standardPromoTitle")
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun SmallCardItemPreview() {
    BonvoyTheme {
        Box(Modifier.height(235.dp)) {
            SmallCardItemView(createMockItem(0))
        }
    }
}

@MrtPreview
@Composable
private fun MaxAmount_PrimaryOffersCarouselViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(20.dp)) {
            PrimaryOffersSectionView(
                    CarouselBaseTileListItem(
                            tileItemType = CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS,
                            laneTitle = "New Promotions",
                            includeHeader = true,
                            showHeaderDivider = true,
                            carouselTileList = List(15) {
                                createMockItem(it)
                            },
                            contentResolver = MockContentResolver
                    )
            )
        }
    }
}

@MrtPreview
@Composable
private fun TwoToFive_PrimaryOffersCarouselViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(20.dp)) {
            PrimaryOffersSectionView(
                    CarouselBaseTileListItem(
                            tileItemType = CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS,
                            laneTitle = "New Promotions",
                            includeHeader = true,
                            showHeaderDivider = true,
                            carouselTileList = List(4) {
                                createMockItem(it)
                            },
                            contentResolver = MockContentResolver
                    )
            )
        }
    }
}

@MrtPreview
@Composable
private fun Single_PrimaryOffersCarouselViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(20.dp)) {
            PrimaryOffersSectionView(
                    CarouselBaseTileListItem(
                            tileItemType = CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS,
                            laneTitle = "New Promotions",
                            includeHeader = true,
                            showHeaderDivider = true,
                            carouselTileList = List(1) {
                                createMockItem(it)
                            },
                            contentResolver = MockContentResolver
                    )
            )
        }
    }
}

private fun createMockItem(index: Int): StandardCardItem {
    return StandardCardItem(
            "Android_HomeMarriottPromo1_Dev",
            "Last Chance to see the COWBOY CARTER TOUR",
            "",
            "https://cache.marriott.com/is/image/marriotts7prod/pdt-Beyonce-1x1-674237159602877:Square",
            "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            null,
            index,
            11,
            ", Last Chance to see the COWBOY CARTER TOUR, ",
            false,
            "",
            "loyalty",
            "Some offer",
            false,
            analytics = null,
            event = { _ -> }
    )
}

private object MockContentResolver : MRTContentResolver {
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