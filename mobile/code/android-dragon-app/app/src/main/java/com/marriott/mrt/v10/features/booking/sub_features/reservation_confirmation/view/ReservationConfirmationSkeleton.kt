package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.MrtScrollablePreview

private const val ACTION_CARD_SKELETON_COUNT = 3
private const val SKELETON_TEXT_WIDTH_MULTIPLIER = 3
private const val ACTION_CARD_SKELETON_HEIGHT_MULTIPLIER = 2

@Composable
private fun skeletonLabelTextWidth() =
    generalDimens.space_demi_xxlarge * SKELETON_TEXT_WIDTH_MULTIPLIER +
        generalDimens.space_demi_large

@Composable
fun ReservationConfirmationSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_xlarge),
    ) {
        ReservationConfirmationHeaderSkeleton()
        ReservationConfirmationHotelInfoSkeleton(
            modifier = Modifier.padding(top = generalDimens.space_xlarge),
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(
                    start = generalDimens.space_xlarge,
                    top = generalDimens.space_xlarge,
                )
                .width(233.dp),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.FULL,
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(
                    start = generalDimens.space_xlarge,
                    top = generalDimens.space_large,
                )
                .width(78.dp),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.FULL,
        )
        Divider(
            modifier = Modifier.padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_xlarge,
            )
        )
        ReservationConfirmationRoomUpgradeCardSkeleton(
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
        )
        Divider(
            modifier = Modifier.padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_large,
            )
        )
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
                .height(134.dp),
            cornerRadius = generalDimens.border_radius_lg,
        )
        ReservationConfirmationActionCardsSkeleton(
            modifier = Modifier.padding(top = generalDimens.space_medium),
        )
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = generalDimens.space_xlarge,
                )
                .height(134.dp),
            cornerRadius = generalDimens.border_radius_lg,
        )
        Divider(
            modifier = Modifier.padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_xlarge,
            )
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(horizontal = generalDimens.space_xlarge)
                .width(233.dp),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.FULL,
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = generalDimens.space_large,
                ),
            size = SkeletonSize.SMALL,
            length = SkeletonLength.FULL,
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(horizontal = generalDimens.space_xlarge)
                .width(233.dp),
            size = SkeletonSize.SMALL,
            length = SkeletonLength.THREE_QUARTERS,
        )
    }
}

@Composable
private fun ReservationConfirmationHeaderSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_xlarge),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SkeletonLoader(
            modifier = Modifier.size(43.dp),
            cornerRadius = generalDimens.border_radius_demi_xlarge,
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(top = generalDimens.space_xlarge)
                .width(233.dp),
            size = SkeletonSize.LARGE,
            length = SkeletonLength.FULL,
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .width(215.dp),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.FULL,
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(top = generalDimens.space_medium)
                .width(skeletonLabelTextWidth()),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.FULL,
        )
    }
}

@Composable
private fun ReservationConfirmationHotelInfoSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
    ) {
        SkeletonLoader(
            modifier = Modifier.size(
                width = 104.dp,
                height = generalDimens.space_xxxlarge + generalDimens.space_small,
            ),
            cornerRadius = generalDimens.border_radius_lg,
        )
        Column(
            modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
        ) {
            SkeletonLoaderText(
                modifier = Modifier.width(skeletonLabelTextWidth()),
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.FULL,
            )
            SkeletonLoaderText(
                size = SkeletonSize.SMALL,
                length = SkeletonLength.FULL,
            )
            SkeletonLoaderText(
                size = SkeletonSize.SMALL,
                length = SkeletonLength.FULL,
            )
            SkeletonLoaderText(
                size = SkeletonSize.SMALL,
                length = SkeletonLength.FULL,
            )
        }
    }
}

@Composable
private fun ReservationConfirmationRoomUpgradeCardSkeleton(modifier: Modifier = Modifier) {
    Card(
        type = Card.Type.TYPE_1,
        modifier = modifier.fillMaxWidth(),
    ) {
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(
                    start = generalDimens.space_demi_xlarge,
                    top = generalDimens.space_demi_xlarge,
                )
                .width(250.dp),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.FULL,
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(
                    start = generalDimens.space_demi_xlarge,
                    top = generalDimens.space_medium,
                    bottom = generalDimens.space_demi_xlarge,
                )
                .width(generalDimens.space_demi_xxlarge + generalDimens.space_xlarge),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.FULL,
        )
        Divider(
            modifier = Modifier.padding(horizontal = generalDimens.space_demi_xlarge),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_demi_xlarge,
                    vertical = generalDimens.space_large,
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SkeletonLoaderText(
                modifier = Modifier.width(110.dp),
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.FULL,
            )
            SkeletonLoader(
                modifier = Modifier
                    .width(106.dp)
                    .height(generalDimens.space_xlarge),
                cornerRadius = generalDimens.border_radius_card_default,
            )
        }
    }
}

@Composable
private fun ReservationConfirmationActionCardsSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
    ) {
        repeat(ACTION_CARD_SKELETON_COUNT) {
            SkeletonLoader(
                modifier = Modifier
                    .weight(1f)
                    .height(generalDimens.space_demi_xxlarge * ACTION_CARD_SKELETON_HEIGHT_MULTIPLIER),
                cornerRadius = generalDimens.border_radius_lg,
            )
        }
    }
}

@MrtPreview
@MrtScrollablePreview
@Composable
private fun ReservationConfirmationSkeletonPreview() {
    BonvoyTheme {
        ReservationConfirmationSkeleton()
    }
}
