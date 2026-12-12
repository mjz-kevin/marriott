package com.marriott.mrt.v10.features.discovery.brand.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCard
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardEvents
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardState
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardStyle
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.features.discovery.brand.DiscoverBrandContent
import com.marriott.mrt.v10.features.discovery.brand.DiscoverBrands
import com.marriott.mrt.v10.features.discovery.brand.view_model.DiscoverBrandEvent
import com.marriott.mrt.v10.features.discovery.brand.view_model.DiscoverBrandViewModel
import com.marriott.mrt.v10.features.discovery.utils.DiscoverConstants
import com.marriott.mrt.v10.features.discovery.utils.ScrollStateObserver
import com.marriott.mrt.v10.features.discovery.view_model.SectionState
import com.marriott.mrt.v10.features.discovery.view_model.rememberSectionState

const val NEXT_CARD_DISPLAY_WIDTH = 32

@Composable
fun BrandPage(
        onDiscoverBrandEvent: (DiscoverBrandEvent) -> Unit,
        sectionState: SectionState = rememberSectionState()
) {
    val viewModel: DiscoverBrandViewModel = viewModel()
    viewModel.observeEvents(LocalLifecycleOwner.current.lifecycle) {
        onDiscoverBrandEvent(it)
    }
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    if (state.isLoading) {
        BrandSkeletonView()
    } else {
        BrandPageContent(
            list = state.discoverBrandContents,
            sectionState = sectionState,
            onMerchandisingClick = viewModel::onMerchandisingClick,
            onMerchandisingImpression = viewModel::onMerchandisingImpression,
            onKnowBrandClick = viewModel::onKnowBrandClick,
            onCategoryClick = viewModel::onCategoryClick,
            onBrandClick = viewModel::onBrandClick,
            onScrollMoved = viewModel::onScrollMoved,
        )
    }
}

@Suppress("MagicNumber", "LongComposableMethod")
@Composable
fun BrandPageContent(
    list: List<DiscoverBrandContent>?,
    sectionState: SectionState = rememberSectionState(),
    onMerchandisingClick: (Int, DiscoverBrandContent) -> Unit = { _, _ -> },
    onMerchandisingImpression: (Int, DiscoverBrandContent) -> Unit = { _, _ -> },
    onKnowBrandClick: (Brand) -> Unit = {},
    onCategoryClick: (categoryCode: String, brands: List<Brand>) -> Unit = { _, _ -> },
    onBrandClick: (Brand) -> Unit = {},
    onScrollMoved: (scrollMoved: Boolean) -> Unit = {},
) {
    val screenWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val cardWidth = screenWidth - NEXT_CARD_DISPLAY_WIDTH.dp - generalDimens.space_large * 2
    val lazyListState = rememberLazyListState()

    // if list is not null , we have a top promo row, and +1 for the fixed brand overview item
    val headerFixedItemIndex = if (list.isNullOrEmpty()) 1 else 2

    ScrollStateObserver(lazyListState) { scrollMoved ->
        onScrollMoved(scrollMoved)
    }

    if (sectionState.section.isNotEmpty()) {
        LaunchedEffect(sectionState.section) {
            when (sectionState.section) {
                DiscoverConstants.SECTION_TOP -> lazyListState.scrollToItem(0)
                DiscoverConstants.SECTION_LUX -> lazyListState.scrollToItem(headerFixedItemIndex)
                DiscoverConstants.SECTION_PRE -> lazyListState.scrollToItem(headerFixedItemIndex + 1)
                DiscoverConstants.SECTION_SELE -> lazyListState.scrollToItem(headerFixedItemIndex + 2)
                DiscoverConstants.SECTION_MIDSCALE -> lazyListState.scrollToItem(headerFixedItemIndex + 3)
                DiscoverConstants.SECTION_LONGST -> lazyListState.scrollToItem(headerFixedItemIndex + 4)
            }
            sectionState.updateSection()
        }
    }

    LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.baseBackground),
            state = lazyListState
    ) {
        list?.emptyToNull()?.let {
            item {
                Spacer(modifier = Modifier.height(generalDimens.space_large))
                Text(
                        modifier = Modifier.padding(horizontal = generalDimens.space_large),
                        text = stringResource(R.string.BRAND_CAMPAIGNS),
                        type = Text.Type.OVERLINE,
                        textSize = Text.Size.MEDIUM,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.DEFAULT
                )
                Spacer(modifier = Modifier.height(generalDimens.space_large))
                LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = generalDimens.space_large)
                ) {
                    itemsIndexed(list) { index, content ->
                        if (index > 0) {
                            Spacer(modifier = Modifier.width(generalDimens.space_large))
                        }
                        LayeredStandardCard(
                            modifier = Modifier
                                .width(cardWidth)
                                .aspectRatio(311 / 156f),
                            state = LayeredStandardCardState(
                                headlineCopy = content.headline.orEmpty(),
                                bodyCopy = content.body,
                            ),
                            style = LayeredStandardCardStyle(
                                backgroundImage = content.image.orEmpty(),
                            ),
                            events = LayeredStandardCardEvents(
                                onItemClick = { onMerchandisingClick(index, content) },
                                onItemImpression = { onMerchandisingImpression(index, content) },
                            ),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
            }

        }
        item {
            Column(
                    modifier = Modifier
                        .background(colors.cardBackground)
                        .padding(horizontal = generalDimens.space_xlarge, vertical = generalDimens.space_large)
            ) {
                Text(
                        text = stringResource(R.string.BRAND_OVERVIEW),
                        type = Text.Type.OVERLINE,
                        textSize = Text.Size.MEDIUM,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.ALTERNATE
                )
                Spacer(modifier = Modifier.height(generalDimens.space_medium))
                Text(
                        text = stringResource(R.string.BRAND_OVERVIEW_DESCRIPTION),
                        type = Text.Type.BODY,
                        textSize = Text.Size.MEDIUM,
                        colorType = Text.ColorType.DEFAULT
                )
            }
            Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
        }
        item {
            BrandsCarousel(
                    brandList = DiscoverBrands.LUXURY_BRANDS,
                    brandCategory = stringResource(R.string.BRANDS_LUXURY_LABEL),
                    brandCategoryCode = "Lux",
                    showKnowBrandButton = true,
                    onKnowBrandClick = onKnowBrandClick,
                    onCategoryClick = onCategoryClick,
                    onBrandClick = onBrandClick
            )
            Spacer(modifier = Modifier.height(generalDimens.space_large))
        }
        item {
            BrandsCarousel(
                    brandList = DiscoverBrands.PREMIUM_BRANDS,
                    brandCategory = stringResource(R.string.BRANDS_PREMIUM_LABEL),
                    brandCategoryCode = "Prem",
                    showKnowBrandButton = false,
                    onKnowBrandClick = onKnowBrandClick,
                    onCategoryClick = onCategoryClick,
                    onBrandClick = onBrandClick
            )
            Spacer(modifier = Modifier.height(generalDimens.space_large))
        }
        item {
            BrandsCarousel(
                    brandList = DiscoverBrands.SELECT_BRANDS,
                    brandCategory = stringResource(R.string.BRANDS_SELECT_LABEL),
                    brandCategoryCode = "Sele",
                    showKnowBrandButton = false,
                    onKnowBrandClick = onKnowBrandClick,
                    onCategoryClick = onCategoryClick,
                    onBrandClick = onBrandClick
            )
            Spacer(modifier = Modifier.height(generalDimens.space_large))
        }
        item {
            BrandsCarousel(
                brandList = DiscoverBrands.MIDSCALE_BRANDS,
                brandCategory = stringResource(R.string.BRANDS_MIDSCALE_LABEL),
                brandCategoryCode = "Midscale",
                showKnowBrandButton = false,
                onKnowBrandClick = onKnowBrandClick,
                onCategoryClick = onCategoryClick,
                onBrandClick = onBrandClick
            )
            Spacer(modifier = Modifier.height(generalDimens.space_large))
        }
        item {
            BrandsCarousel(
                    brandList = DiscoverBrands.LONG_STAY_BRANDS,
                    brandCategory = stringResource(R.string.BRANDS_LONGER_STAYS_LABEL),
                    brandCategoryCode = "Lonst",
                    showKnowBrandButton = false,
                    onKnowBrandClick = onKnowBrandClick,
                    onCategoryClick = onCategoryClick,
                    onBrandClick = onBrandClick
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, widthDp = 350, heightDp = 900)
@Composable
fun BrandPagePreview() {
    BonvoyTheme {
        val list = listOf(
                DiscoverBrandContent(null, "", "JW万豪邂逅雎晓雯 惬享当下", "", "", ""),
                DiscoverBrandContent(null, "", "与万丽大使领航员马伯庸一起“发现未见”", "30,000 积分起拍", "", "")
        )
        BrandPageContent(list = list)
    }
}