package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventImage
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingImageHeaderItem

@Composable
fun GroupReservationEventImageHeader(
    modifier: Modifier = Modifier,
    item: GroupReservationLandingImageHeaderItem,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(328.dp),
    ) {
        val pagerState = rememberPagerState(pageCount = item.eventImages::size)
        val defaultPrinter = painterResource(R.drawable.group_reservation_event_image_default)

        HorizontalPager(
            modifier = Modifier.fillMaxSize(),
            state = pagerState,
            beyondViewportPageCount = 1,
        ) { page ->
            DynamicImage(
                url = item.eventImages.getOrNull(page)?.link.orEmpty(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                loadingPainter = defaultPrinter,
                errorPainter = defaultPrinter,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (pagerState.pageCount > 1) {
                CarouselIndicator(
                    modifier = Modifier.padding(bottom = generalDimens.space_medium),
                    itemCount = pagerState.pageCount,
                    pagerState = pagerState,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(generalDimens.space_xlarge)
                    .background(
                        color = colors.contentBackground,
                        shape = RoundedCornerShape(
                            topStart = generalDimens.border_radius_demi_xlarge,
                            topEnd = generalDimens.border_radius_demi_xlarge,
                        )
                    )
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupReservationEventImageHeaderPreview() {
    BonvoyTheme {
        GroupReservationEventImageHeader(
            item = mockImageHeaderData(),
        )
    }
}

internal fun mockImageHeaderData() =
    GroupReservationLandingImageHeaderItem(
        eventImages = List(2) {
            GroupReservationEventImage(
                name = "",
                link = "",
            )
        }
    )
