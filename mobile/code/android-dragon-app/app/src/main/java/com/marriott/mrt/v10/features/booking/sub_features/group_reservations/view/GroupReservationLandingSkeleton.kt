package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val HEADER_TEXT_LINES = 3

@Composable
internal fun GroupReservationLandingSkeleton() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(bottom = generalDimens.space_medium),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(328.dp)
            ) {
                SkeletonLoader(modifier = Modifier.fillMaxSize())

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
                        .align(Alignment.BottomCenter),
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .background(color = colors.contentBackground)
                    .padding(horizontal = generalDimens.space_xlarge)
                    .fillMaxWidth(),
            ) {
                SkeletonLoaderText(
                    size = SkeletonSize.LARGE,
                    length = SkeletonLength.HALF,
                )

                SkeletonLoaderText(
                    modifier = Modifier
                        .padding(top = generalDimens.space_medium)
                        .padding(bottom = generalDimens.space_large),
                    size = SkeletonSize.MEDIUM,
                    length = SkeletonLength.THREE_QUARTERS,
                )

                repeat(HEADER_TEXT_LINES) {
                    SkeletonLoaderText(
                        modifier = Modifier.padding(bottom = generalDimens.space_medium),
                        size = SkeletonSize.SMALL,
                        length = SkeletonLength.FULL,
                    )
                }

                Row(
                    modifier = Modifier
                        .padding(top = generalDimens.space_medium)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    repeat(2) {
                        SkeletonLoaderText(
                            size = SkeletonSize.MEDIUM,
                            length = SkeletonLength.QUARTER,
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
                    color = colors.skeletonBackground,
                )
            }
        }

        item {
            DateTitleSkeletonItem()
        }

        items(2) {
            HotelSkeletonItem()
        }

        item {
            Spacer(modifier = Modifier.height(generalDimens.space_medium))
        }

        item {
            DateTitleSkeletonItem()
        }

        item {
            HotelSkeletonItem()
        }
    }
}

@Composable
private fun DateTitleSkeletonItem() {
    SkeletonLoaderText(
        modifier = Modifier
            .background(color = colors.contentBackground)
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(
                top = generalDimens.space_demi_xlarge,
                bottom = generalDimens.space_large,
            ),
        size = SkeletonSize.MEDIUM,
        length = SkeletonLength.FULL,
    )
}

@Composable
private fun HotelSkeletonItem() {
    Column(
        Modifier
            .padding(bottom = generalDimens.space_large)
            .fillMaxWidth()
            .shadow02()
            .background(color = colors.cardBackground),
    ) {
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = generalDimens.space_large),
        ) {
            Column {
                repeat(2) {
                    SkeletonLoaderText(
                        modifier = Modifier.padding(bottom = generalDimens.space_demi_large),
                        size = SkeletonSize.MEDIUM,
                        length = SkeletonLength.THREE_QUARTERS,
                    )
                }
            }

            SkeletonLoader(
                Modifier
                    .padding(start = generalDimens.space_large)
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(size = generalDimens.border_radius_xs)),
            )
        }
    }
}

@MrtPreview
@Composable
private fun SkeletonGroupReservationLandingSkeletonPreview() {
    BonvoyTheme {
        Box(modifier = Modifier.background(color = colors.contentBackground)) {
            GroupReservationLandingSkeleton()
        }
    }
}
