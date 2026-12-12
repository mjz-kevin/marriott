package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelCardTileItem

@Composable
fun SearchResultsCarouselView(
    pagerState: PagerState,
    resultsCarouselItems: List<SearchResultsHotelCardTileItem>,
    onHotelInfoCardClick: (SearchResultsHotelCardTileItem) -> Unit,
    onCardViewRateClick: (SearchResultsHotelCardTileItem) -> Unit,
    onCardFavoriteClick: (SearchResultsHotelCardTileItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val screenWidthDpValue = LocalConfiguration.current.screenWidthDp
    val paddingSpaceXlargeValue = BonvoyTheme.generalDimens.space_xlarge.value
    val paddingSpaceLargeValue = BonvoyTheme.generalDimens.space_large.value
    val rightCardPeekWidthDpValue = BonvoyTheme.generalDimens.space_large.value
    val cardWidth =
            screenWidthDpValue - paddingSpaceXlargeValue - paddingSpaceLargeValue - rightCardPeekWidthDpValue
    val endContentPaddingValue = screenWidthDpValue - cardWidth - paddingSpaceXlargeValue

    if (resultsCarouselItems.isNotEmpty()) {
        HorizontalPager(
                contentPadding = PaddingValues(
                        start = BonvoyTheme.generalDimens.space_xlarge,
                        end = endContentPaddingValue.dp
                ),
                pageSpacing = BonvoyTheme.generalDimens.space_large,
                state = pagerState,
                beyondViewportPageCount = 2,
                key = { index ->
                    resultsCarouselItems.getOrElse(index) {
                        logWarning(
                            index = index,
                            size = resultsCarouselItems.size,
                        )
                        null
                    }?.propertyCode ?: index
                },
                modifier = modifier.fillMaxWidth(),
        ) { index ->
            val item = resultsCarouselItems.getOrElse(index) {
                LaunchedEffect(Unit) {
                    logWarning(
                        index = index,
                        size = resultsCarouselItems.size,
                    )
                }
                null
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                when (item) {
                    is SearchResultsHotelCardTileItem -> {
                        SearchResultsHotelCardTileView(
                                item = item,
                                onHotelInfoCardClick = onHotelInfoCardClick,
                                onCardViewRateClick = onCardViewRateClick,
                                onCardFavoriteClick = onCardFavoriteClick
                        )
                    }
                }
            }
        }
    }
}

private fun logWarning(index: Int, size: Int) {
    CrashReporter.logWarning(
        title = "SearchResultsCarouselView index out of bounds",
        properties = mapOf(
            "index" to index,
            "size" to size,
        )
    )
}

@Preview
@Composable
private fun SearchResultsCarouselViewPreview() {
    BonvoyTheme {
        SearchResultsCarouselView(
                pagerState = rememberPagerState { 63 },
                resultsCarouselItems = (1..63).map {
                    mockSearchResultsHotelCardTileItem
                },
                onHotelInfoCardClick = {},
                onCardViewRateClick = {},
                onCardFavoriteClick = {},
                modifier = Modifier
        )
    }
}