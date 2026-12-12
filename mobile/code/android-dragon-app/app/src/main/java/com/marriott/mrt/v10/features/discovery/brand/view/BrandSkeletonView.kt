package com.marriott.mrt.v10.features.discovery.brand.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.InfiniteLazyRow
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.ncp.view.shadow

@Composable
fun BrandSkeletonView() {
    Column(
            modifier = Modifier
                    .fillMaxSize()
                    .background(color = colors.baseBackground)
    ) {
        MerchandisingSkeleton()
        AboutBrandsSkeleton()
        BrandCarouselSkeleton(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MerchandisingSkeleton() {
    val screenWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val cardWidth = screenWidth - NEXT_CARD_DISPLAY_WIDTH.dp - generalDimens.space_large * 2

    Column(
            modifier = Modifier
                    .padding(top = generalDimens.space_large, bottom = generalDimens.space_xlarge)
                    .padding(horizontal = generalDimens.space_large)
                    .fillMaxWidth()
    ) {
        SkeletonLoaderText(
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.QUARTER
        )
        Spacer(modifier = Modifier.height(generalDimens.space_large))
        LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
                userScrollEnabled = false
        ) {
            items(2) {
                MerchandisingCellSkeleton(
                        modifier = Modifier
                                .width(cardWidth)
                                .aspectRatio(311 / 156f),
                )
            }
        }
    }
}

@Composable
private fun MerchandisingCellSkeleton(modifier: Modifier) {
    Box(
            modifier = modifier
                    .clip(RoundedCornerShape(generalDimens.border_radius_lg)),
            contentAlignment = Alignment.BottomStart
    ) {
        SkeletonLoader(modifier.fillMaxSize())
        Column(
                modifier = Modifier.padding(generalDimens.space_large),
                verticalArrangement = Arrangement.spacedBy(generalDimens.space_small)
        ) {
            SkeletonLoaderText(
                    size = SkeletonSize.LARGE,
                    length = SkeletonLength.HALF
            )
            SkeletonLoaderText(
                    size = SkeletonSize.SMALL,
                    length = SkeletonLength.FULL
            )
        }
    }
}

@Composable
private fun AboutBrandsSkeleton() {
    Column(
            verticalArrangement = Arrangement.spacedBy(
                    space = generalDimens.space_medium, alignment = Alignment.CenterVertically
            ),
            modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cardBackground)
                    .padding(horizontal = generalDimens.space_xlarge, vertical = generalDimens.space_large)
    ) {
        SkeletonLoaderText(
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.HALF
        )
        SkeletonLoaderText(
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.FULL
        )
        SkeletonLoaderText(
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.FULL
        )
    }
}

@Composable
private fun BrandCarouselSkeleton(modifier: Modifier) {
    val screenWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val contentPadding = PaddingValues(horizontal = (screenWidth - BOTTOM_LOGO_WIDTH.dp) / 2)
    Box(
            modifier = modifier
                    .fillMaxSize()
                    .padding(top = 20.dp),
            contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // label
            Row(
                    modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(horizontal = generalDimens.space_xlarge),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonLoaderText(
                        size = SkeletonSize.MEDIUM,
                        length = SkeletonLength.EIGHTH
                )
                Spacer(modifier = Modifier.weight(1f))
                SkeletonLoaderText(
                        size = SkeletonSize.MEDIUM,
                        length = SkeletonLength.HALF
                )
            }
            // brand logo list
            InfiniteLazyRow(
                    modifier = Modifier.height(60.dp),
                    actualSize = 5,
                    userScrollEnabled = false,
                    horizontalArrangement = Arrangement.spacedBy(BOTTOM_HORIZONTAL_PADDING.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    contentPadding = contentPadding
            ) {
                SkeletonLoader(
                        Modifier
                                .width(BOTTOM_LOGO_WIDTH.dp)
                                .height(BOTTOM_LOGO_HEIGHT.dp)
                )
            }
            // large image area of brand
            Box(
                    modifier = Modifier
                            .fillMaxSize(),
                    contentAlignment = Alignment.BottomStart
            ) {
                SkeletonLoader(
                        Modifier.fillMaxSize()
                )
                Column(
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(generalDimens.space_large),
                        verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
                ) {
                    SkeletonLoaderText(
                            modifier = Modifier.padding(end = generalDimens.space_xlarge),
                            size = SkeletonSize.LARGE,
                            length = SkeletonLength.HALF
                    )
                    SkeletonLoaderText(
                            modifier = Modifier.padding(end = generalDimens.space_xlarge),
                            size = SkeletonSize.MEDIUM,
                            length = SkeletonLength.FULL
                    )
                    SkeletonLoaderText(
                            modifier = Modifier.padding(end = generalDimens.space_xlarge),
                            size = SkeletonSize.MEDIUM,
                            length = SkeletonLength.FULL
                    )
                }
            }
        }
        // center brand logo
        Box(
                modifier = Modifier
                        .padding(top = 52.dp)
                        .width(CENTER_CARD_WIDTH.dp)
                        .height(CENTER_CARD_HEIGHT.dp)
                        .shadow(
                                offsetX = 0.dp,
                                offsetY = 4.dp,
                                blurRadius = 20.dp,
                                borderRadius = generalDimens.border_radius_m,
                                spread = 0.dp,
                                color = colors.shadow02
                        )
                        .clip(RoundedCornerShape(generalDimens.border_radius_m))
                        .background(color = colors.cardBackground),
                contentAlignment = Alignment.Center
        ) {
            SkeletonLoader(
                    Modifier
                            .width(CENTER_LOGO_WIDTH.dp)
                            .height(CENTER_LOGO_HEIGHT.dp)
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun BrandSkeletonViewPreview() {
    BonvoyTheme {
        BrandSkeletonView()
    }
}