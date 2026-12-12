package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.RoomRateListState

private const val ROOM_LIST_HEADER_LOGO_WIDTH_FRACTION = 0.3f
private const val ROOM_LIST_HEADER_LOGO_CONTAINER_ASPECT_RATIO = 3f / 2f

@Composable
fun RoomRateListHeroView(
    modifier: Modifier = Modifier,
    state: RoomRateListState = RoomRateListState(),
    innerPadding: PaddingValues = PaddingValues(0.dp),
    onHeroAnchorBottomMeasured: (Float) -> Unit = {},
    onHotelClick: () -> Unit,
    onBackClick: () -> Unit,
    onCustomBrandsHeaderButtonClick: () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (!state.isPropertyLoading) {
            HeroViewBackground(
                imageUrl = state.hotelImageUrl,
                contentDescription = state.imageCaption,
                onHotelClick = onHotelClick
            )
        } else {
            RoomRateListHeroSkeleton()
        }

        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            val (backButton, logoContainer, brandHeader) = createRefs()
            if (!state.isPropertyLoading) {
                BrandLogo(
                    modifier = Modifier.constrainAs(logoContainer) {
                        top.linkTo(backButton.top)
                        bottom.linkTo(backButton.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    },
                    brandLogo = state.brandLogo,
                    brandName = state.brandName
                )
                val brandHeaderScrollState = rememberScrollState()
                var hasReportedHeroAnchor by remember(
                    state.isPropertyLoading,
                    state.hotelName,
                    state.customBrandHeaderInfo,
                ) { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .constrainAs(brandHeader) {
                            top.linkTo(logoContainer.bottom)
                            bottom.linkTo(parent.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            height = Dimension.fillToConstraints
                        }
                        .verticalScroll(brandHeaderScrollState)
                ) {
                    RoomRateListBrandHeader(
                        modifier = Modifier.onGloballyPositioned { coordinates ->
                            if (!hasReportedHeroAnchor && brandHeaderScrollState.value == 0) {
                                onHeroAnchorBottomMeasured(coordinates.boundsInRoot().bottom)
                                hasReportedHeroAnchor = true
                            }
                        },
                        state = state,
                        onHotelClick = onHotelClick,
                        onCustomBrandsHeaderButtonClick = onCustomBrandsHeaderButtonClick
                    )
                }
            }
            PrimaryButton(
                modifier = Modifier
                    .padding(horizontal = generalDimens.space_xlarge, vertical = generalDimens.space_demi_xlarge)
                    .constrainAs(backButton) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                    }
                    .testTag("backButton"),
                iconContentDescription = stringResource(R.string.BUTTON_ADA),
                type = PrimaryButton.Type.SQUARE,
                icon = R.drawable.ic_arrow_back_10,
            ) {
                onBackClick()
            }
        }
    }
}

@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    brandLogo: Int? = null,
    brandName: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth(ROOM_LIST_HEADER_LOGO_WIDTH_FRACTION)
            .aspectRatio(ROOM_LIST_HEADER_LOGO_CONTAINER_ASPECT_RATIO),
        contentAlignment = Alignment.Center
    ) {
        brandLogo?.let {
            Image(
                painter = painterResource(id = it),
                contentDescription = brandName,
                colorFilter = ColorFilter.tint(StaticBonvoyColors.action_background_inverse),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 56.dp)
                    .testTag("hotelLogo")
            )
        }
    }
}

@Composable
fun HeroViewBackground(
    imageUrl: String? = null,
    contentDescription: String? = null,
    onHotelClick: () -> Unit
) {
    DynamicImage(
        url = imageUrl ?: "",
        contentDescription = contentDescription,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable {
                onHotelClick()
            },
        contentScale = ContentScale.Crop,
        errorDrawable = R.drawable.default_image_blank_10,
        loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(StaticBonvoyColors.overlay_solid)
    )
}

@Preview(name = "Dark Mode", showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun RoomListHeroViewPreview() {
    BonvoyTheme {
        Column {
            RoomRateListHeroView(
                state = RoomRateListState(
                    hotelName = "上海国际旅游度假区万怡酒店",
                    brandLogo = R.drawable.ic_brand_marriott_10
                ),
                onHotelClick = {},
                onBackClick = {},
                onCustomBrandsHeaderButtonClick = {}
            )
            Divider(height = 16.dp)

            RoomRateListHeroView(
                state = RoomRateListState(
                    isPropertyLoading = false,
                    hotelName = "上海国际旅游度假区万怡酒店",
                    customBrandHeaderInfo = CustomBrandHeaderInfo(
                        customBrandDescription = "崭新住宿方式，精彩体验尽享",
                        customBrandButtonText = "出行须知"
                    ),
                    brandLogo = R.drawable.ic_brand_marriott_10
                ),
                onHotelClick = {},
                onBackClick = {},
                onCustomBrandsHeaderButtonClick = {}
            )
        }
    }
}
