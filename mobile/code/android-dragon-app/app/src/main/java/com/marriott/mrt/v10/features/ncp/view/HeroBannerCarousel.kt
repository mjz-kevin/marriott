package com.marriott.mrt.v10.features.ncp.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.IndicatorIcon
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@Composable
fun HeroBannerCarousel(
        imgUrls: List<String>,
        modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        val pageCount = imgUrls.size
        val pagerState = rememberPagerState(initialPage = 0) { pageCount }
        HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = modifier
                        .fillMaxWidth()
                        .aspectRatio(1.0f)
        ) { pageIndex ->
            DynamicImage(
                    url = imgUrls[pageIndex],
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30)
            )
        }
        if (pageCount > 1) {
            CarouselIndicator(
                    itemCount = pageCount,
                    maximumIndicatorCount = 5,
                    pagerState = pagerState,
                    indicatorIcon = remember {
                        {
                            selected ->
                                IndicatorIcon(selected, colors.actionBackground)
                        }
                    },
                    modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = BonvoyTheme.generalDimens.space_large)
            )
        }
    }
}

@Preview
@Composable
fun HeroBannerCarouselPreview() {
    HeroBannerCarousel(
            listOf<String>(
                    "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                    "https://cache.marriott.com/is/image/marriotts7prod/pdt-Beyonce-1x1-674237159602877:Square",
                    "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                    "https://cache.marriott.com/is/image/marriotts7prod/pdt-Beyonce-1x1-674237159602877:Square",
                    "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg"
            ),
            Modifier.fillMaxSize()
    )
}
