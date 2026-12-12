package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.extension.negativeHorizontalPadding
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun HotelDetailsSkeletonView() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        SkeletonLoader(
                Modifier
                        .fillMaxWidth()
                        .height(432.dp)
        )
        Column(Modifier.padding(BonvoyTheme.generalDimens.space_xlarge)) {
            SkeletonLoaderText(size = SkeletonSize.SMALL)
            SkeletonLoaderText(
                    Modifier.padding(top = BonvoyTheme.generalDimens.space_medium),
                    size = SkeletonSize.SMALL
            )
            SkeletonLoaderText(
                    Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
                    size = SkeletonSize.SMALL,
                    length = SkeletonLength.HALF
            )
            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_large)
                            .fillMaxWidth(0.3f),
                    size = SkeletonSize.SMALL,
            )
            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                            .fillMaxWidth(0.3f),
                    size = SkeletonSize.SMALL,
            )
            SkeletonLoader(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                            .fillMaxWidth()
                            .height(108.dp)
            )
            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_xlarge)
                            .fillMaxWidth(0.437f),
                    size = SkeletonSize.SMALL,
            )
            SkeletonLoaderText(
                    Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
                    size = SkeletonSize.SMALL,
                    length = SkeletonLength.HALF
            )
            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_demi_large)
                            .fillMaxWidth(0.35f),
                    size = SkeletonSize.SMALL,
            )
            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_demi_large)
                            .fillMaxWidth(0.2f),
                    size = SkeletonSize.SMALL,
            )
            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_demi_large)
                            .fillMaxWidth(0.384f),
                    size = SkeletonSize.SMALL,
            )
            Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge))
            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                            .width(107.dp),
                    size = SkeletonSize.SMALL,
            )
            LazyRow(
                    Modifier
                            .fillMaxWidth()
                            .negativeHorizontalPadding(BonvoyTheme.generalDimens.space_xlarge)
                            .padding(top = BonvoyTheme.generalDimens.space_large),
                    horizontalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_large
                    ),
                    contentPadding = PaddingValues(
                            horizontal = BonvoyTheme.generalDimens.space_xlarge
                    )
            ) {
                items(4) {
                    Column(Modifier.width(84.dp)) {
                        SkeletonLoader(Modifier.size(84.dp, 84.dp))
                        SkeletonLoaderText(
                                Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
                                size = SkeletonSize.SMALL,
                        )
                    }
                }
            }
            Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_xlarge))
            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                            .fillMaxWidth(0.437f),
                    size = SkeletonSize.SMALL,
            )

            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                            .fillMaxWidth(0.55f),
                    size = SkeletonSize.SMALL,
            )

            SkeletonLoaderText(
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_medium)
                            .fillMaxWidth(0.35f),
                    size = SkeletonSize.SMALL,
            )
            Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge))
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsSkeletonViewPreview() {
    BonvoyTheme {
        HotelDetailsSkeletonView()
    }
}