package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

// For the purpose of filling the transparent space of BottomSheet's clipped top/start & top/end corners.
private const val GALLERY_VIEW_EXTENDED_HEIGHT_IN_DP = 32
private const val GRADIENT_CONTENT_HEIGHT = 37 + GALLERY_VIEW_EXTENDED_HEIGHT_IN_DP
private const val GRADIENT_START_COLOR = 0x00000000
private const val GRADIENT_END_COLOR = 0x8C000000

@Composable
fun RateListGalleryView(
    modifier: Modifier = Modifier,
    galleryTileItems: List<RoomGalleryTileComposeItem> = emptyList(),
    currentImageNo: Int? = null,
    innerPadding: PaddingValues = PaddingValues(0.dp),
    processIntent: (RateListIntent) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(
                bottom = (innerPadding.calculateBottomPadding() - GALLERY_VIEW_EXTENDED_HEIGHT_IN_DP.dp)
                    .coerceAtLeast(0.dp)
            )
    ) {
        RateListRoomGalleryCarousel(
            galleryTileItems = galleryTileItems,
            processIntent = processIntent,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            PrimaryButton(
                modifier = Modifier
                    .padding(horizontal = generalDimens.space_xlarge, vertical = generalDimens.space_demi_xlarge)
                    .align(alignment = Alignment.TopStart)
                    .testTag("backButton"),
                iconContentDescription = stringResource(R.string.BUTTON_ADA),
                type = PrimaryButton.Type.SQUARE,
                icon = R.drawable.ic_arrow_back_10
            ) {
                processIntent(RateListIntent.OnBackClicked)
            }

            currentImageNo?.let {
                Box(
                    modifier = Modifier
                        .padding(
                            end = generalDimens.space_demi_xlarge,
                            bottom = generalDimens.space_large + GALLERY_VIEW_EXTENDED_HEIGHT_IN_DP.dp
                        )
                        .align(alignment = Alignment.BottomEnd)
                ) {
                    GalleryImagePagination(
                        current = currentImageNo,
                        max = galleryTileItems.size,
                        modifier = Modifier.align(alignment = Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun RateListRoomGalleryCarousel(
    galleryTileItems: List<RoomGalleryTileComposeItem>,
    processIntent: (RateListIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        val pagerState = rememberPagerState(pageCount = { galleryTileItems.size })
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            DynamicImage(
                url = galleryTileItems[page].imageURL,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        processIntent(RateListIntent.OnGalleryImageClicked(galleryTileItems[page]))
                    },
                contentDescription = galleryTileItems[page].contentDescription(),
                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                errorDrawable = R.drawable.default_image_blank_10,
                contentScale = ContentScale.Crop
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(GRADIENT_CONTENT_HEIGHT.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(GRADIENT_START_COLOR),
                            Color(GRADIENT_END_COLOR)
                        )
                    )
                )
        )

        if (galleryTileItems.size > 1) {
            LaunchedEffect(pagerState.currentPage) {
                processIntent(RateListIntent.OnCurrentImageNoChanged(pagerState.currentPage))
            }
            CarouselIndicator(
                itemCount = galleryTileItems.size,
                maximumIndicatorCount = 5,
                pagerState = pagerState,
                modifier = Modifier
                    .padding(bottom = generalDimens.space_large + GALLERY_VIEW_EXTENDED_HEIGHT_IN_DP.dp)
                    .align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun GalleryImagePagination(
    current: Int,
    max: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .background(
                StaticBonvoyColors.overlay_solid,
                RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m)
            )
            .padding(generalDimens.space_medium)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_photos_10),
            contentDescription = null,
            modifier = Modifier
                .padding(end = BonvoyTheme.generalDimens.space_small)
                .size(12.dp)
                .testTag("imageCountIcon"),
            colorFilter = ColorFilter.tint(BonvoyTheme.colors.defaultTextInverse)
        )
        Text(
            text = "$current/$max",
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.CUSTOM(BonvoyTheme.colors.defaultTextInverse),
            modifier = Modifier.testTag("imageCounter")
        )
    }
}

@MrtPreview
@Composable
private fun RateListGalleryViewPreview() {
    BonvoyTheme {
        RateListGalleryView(
            currentImageNo = 1,
            galleryTileItems = listOf(
                RoomGalleryTileComposeItem(
                    imageURL = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg"
                )
            ),
            innerPadding = PaddingValues(0.dp, 0.dp, 0.dp, 600.dp)
        ) {}
    }
}
