package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PageSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ImagePagination
import com.marriott.mrt.bonvoy_components.composables.InfiniteHorizontalPager
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsRating
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

@SuppressWarnings(
    "LongComposableMethod",
    "LongParameterList",
)
@Composable
fun HotelDetailsHeroView(
    isLuxury: Boolean,
    hotelName: String?,
    @DrawableRes brandLogo: Int?,
    @StringRes brandTier: Int?,
    openingDate: String?,
    roomRenovation: String?,
    galleryItems: List<RoomGalleryTileComposeItem>,
    rating: HotelDetailsRating?,
    onImageClicked: () -> Unit
) {
    if (galleryItems.isEmpty()) return

    val paddingXLarge = BonvoyTheme.generalDimens.space_xlarge
    val paddingLarge = BonvoyTheme.generalDimens.space_large
    val currentImage = remember { mutableIntStateOf(0) }

    ConstraintLayout(Modifier) {
        val (imageCarouselRef, gradientRef, hotelNameRef, hotelLogoRef, ratingAndCarouselIndicatorContainerRef) = createRefs()
        val bottomBarrier =
                createTopBarrier(hotelNameRef, ratingAndCarouselIndicatorContainerRef)

        InfiniteHorizontalPager(
                actualSize = galleryItems.size,
                pageSize = PageSize.Fill,
                pageSpacing = BonvoyTheme.generalDimens.space_large,
                modifier = Modifier.constrainAs(imageCarouselRef) {
                    width = Dimension.matchParent
                    height = Dimension.matchParent
                },
                snapPosition = SnapPosition.Start,
                beyondViewportPageCount = 2,
                onPagerChanged = {
                    currentImage.intValue = it
                }
        ) { page ->
            val image = galleryItems[page]
            DynamicImage(
                    image.imageURL,
                    contentDescription = image.contentDescription(),
                    modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onImageClicked),
                    contentScale = ContentScale.Crop,
                    errorDrawable = R.drawable.default_image_blank_10,
                    loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30)
            )
        }
        Box(
                Modifier
                        .constrainAs(gradientRef) {
                            top.linkTo(hotelLogoRef.top)
                            bottom.linkTo(parent.bottom)
                            width = Dimension.matchParent
                            height = Dimension.fillToConstraints
                        }
                        .background(
                                Brush.linearGradient(
                                        listOf(Color.Transparent, Color.Black),
                                        Offset(0f, 0f),
                                        Offset(0f, Float.POSITIVE_INFINITY)
                                )
                        ))
        brandLogo?.let {
            Image(
                    painterResource(it),
                    null,
                    colorFilter = ColorFilter.tint(StaticBonvoyColors.action_background_inverse),
                    modifier = Modifier.constrainAs(hotelLogoRef) {
                        bottom.linkTo(bottomBarrier, paddingLarge)
                        start.linkTo(parent.start, paddingXLarge)
                        height = Dimension.value(52.dp)
                        width = Dimension.ratio("2:1")
                    }.testTag("hotelNameLogo")
            )
        }

        if (hotelName != null && isLuxury) {
            Text(
                    text = hotelName,
                    type = Text.Type.TITLE,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.CUSTOM(colors.defaultTextInverse),
                    modifier = Modifier.constrainAs(hotelNameRef) {
                        bottom.linkTo(ratingAndCarouselIndicatorContainerRef.top, paddingLarge)
                        start.linkTo(parent.start, paddingXLarge)
                        width = Dimension.percent(0.7f)
                        height = Dimension.wrapContent
                    },
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
            )
        } else {
            Box(Modifier.constrainAs(hotelNameRef) {
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
            })
        }
        Row(
                Modifier
                    .constrainAs(ratingAndCarouselIndicatorContainerRef) {
                        bottom.linkTo(parent.bottom, paddingXLarge)
                        width = Dimension.matchParent
                        height = Dimension.wrapContent
                    }
                    .padding(horizontal = paddingXLarge),
                verticalAlignment = Alignment.CenterVertically
        ) {
            takeIf { rating != null || brandTier != null || openingDate != null || roomRenovation != null }?.let {
                HotelDetailsBriefInfoView(
                    rating = rating,
                    brandTier = brandTier,
                    openingDate = openingDate,
                    roomRenovation = roomRenovation,
                    modifier = Modifier.weight(1f)
                )
            } ?: Spacer(modifier = Modifier.weight(1f))
            ImagePagination(currentImage.intValue + 1, galleryItems.size)
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsHeroViewPreview_Luxury() {
    BonvoyTheme {
        HotelDetailsHeroView(
            isLuxury = true,
            hotelName = "Le Meridian Piccadilly",
            R.drawable.ic_brand_ritz_10,
            brandTier = R.string.BRANDS_LUXURY_LABEL,
            openingDate = "2025-07-02",
            roomRenovation = null,
            galleryItems = listOf(
                    RoomGalleryTileComposeItem(""),
                    RoomGalleryTileComposeItem("")
            ),
            rating = HotelDetailsRating(4.8f),
            onImageClicked = {}
        )
    }
}

@MrtPreview
@Composable
private fun HotelDetailsHeroViewPreview() {
    BonvoyTheme {
        HotelDetailsHeroView(
            isLuxury = false,
            hotelName = "Moxy NYC Downtown",
            brandLogo = R.drawable.ic_brand_moxy_10,
            brandTier = R.string.BRANDS_LUXURY_LABEL,
            openingDate = "2025-07-02",
            roomRenovation = null,
            galleryItems = listOf(
                    RoomGalleryTileComposeItem(""),
                    RoomGalleryTileComposeItem(""),
                ),
            rating = null,
            onImageClicked = {}
        )
    }
}