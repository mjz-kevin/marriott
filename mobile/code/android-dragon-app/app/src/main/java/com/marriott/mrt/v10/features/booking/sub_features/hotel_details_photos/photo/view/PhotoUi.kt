package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view

import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.viewinterop.AndroidView
import com.marriott.components.image_zoom.ZoomableImageView
import com.marriott.components.view_extensions.loadGlideImage
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SquareButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.adapter_items.PhotoListItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model.PhotoInfoState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model.PhotoIntent

@Composable
fun BuildUiPhotoScreen(
    state: PhotoInfoState,
    processIntent: (PhotoIntent) -> Unit,
) {
    PhotoViewContent(
        state = state,
        processIntent = processIntent,
    )
}

@Composable
private fun PhotoViewContent(
    state: PhotoInfoState,
    processIntent: (PhotoIntent) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StaticBonvoyColors.neutral_00),
    ) {
        if (state.photoListItems.isNotEmpty()) {
            PhotoPager(
                items = state.photoListItems,
                startPosition = state.startPosition,
                modifier = Modifier.fillMaxSize(),
            )
        }

        SquareButton(
            icon = R.drawable.ic_close_10,
            isInverseMode = true,
            iconContentDescription = stringResource(R.string.CLOSE_ADA),
            onClick = { processIntent(PhotoIntent.OnBackClicked) },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(
                    start = BonvoyTheme.generalDimens.space_xlarge,
                    top = BonvoyTheme.generalDimens.space_xlarge,
                )
                .testTag("photosCloseButton"),
        )
    }
}

@Composable
private fun PhotoPager(
    items: List<PhotoListItem>,
    startPosition: Int,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(
        initialPage = startPosition.coerceIn(0, (items.size - 1).coerceAtLeast(0)),
        pageCount = { items.size },
    )

    HorizontalPager(
        state = pagerState,
        modifier = modifier,
        beyondViewportPageCount = 1,
    ) { page ->
        PhotoPageItem(
            item = items[page],
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun PhotoPageItem(
    item: PhotoListItem,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(StaticBonvoyColors.neutral_00),
    ) {
        ZoomablePhotoImage(
            imageUrl = item.imageUrl,
            contentDescription = item.contentDescription(),
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = BonvoyTheme.generalDimens.space_xlarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(
                    R.string.PHOTO_IMAGE_COUNT_FORMAT,
                    item.currentImageNumber,
                    item.totalImageNumber,
                ),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_dark),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = BonvoyTheme.generalDimens.space_medium),
            )

            if (item.title.isNotEmpty()) {
                Text(
                    text = item.title,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_dark),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ZoomablePhotoImage(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    var hasSize by remember(imageUrl) { mutableStateOf(false) }

    AndroidView(
        modifier = modifier.onSizeChanged { size ->
            hasSize = size.width > 0 && size.height > 0
        },
        factory = { context ->
            ZoomableImageView(context).apply {
                interceptParentTouch = true
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
        },
        update = { imageView ->
            imageView.contentDescription = contentDescription
            if (!hasSize || imageView.tag == imageUrl) return@AndroidView
            imageView.tag = imageUrl
            imageView.loadGlideImage(
                url = imageUrl,
                placeHolderDrawableRes = null,
                errorDrawableRes = null,
                enableLogging = null,
                addBlurEffect = null,
            )
        },
    )
}

@MrtPreview
@Composable
private fun PhotoViewContentPreview() {
    BonvoyTheme {
        PhotoViewContent(
            state = PhotoInfoState(
                photoListItems = listOf(
                    PhotoListItem(
                        imageUrl = "https://example.com/photo.jpg",
                        title = "Queen Bed Room",
                        altText = "",
                        hotelName = "Sheraton London",
                        totalImageNumber = 32,
                        currentImageNumber = 17,
                    ),
                ),
                startPosition = 0,
            ),
            processIntent = {},
        )
    }
}
