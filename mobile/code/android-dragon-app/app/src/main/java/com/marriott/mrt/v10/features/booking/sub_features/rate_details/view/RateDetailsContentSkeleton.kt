package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val SKELETON_HEADLINE_WIDTH_FRACTION = 0.5f
private const val SKELETON_LINE_WIDTH_FRACTION = 0.7f

@Composable
fun RateDetailsContentSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_xlarge),
    ) {
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth(SKELETON_HEADLINE_WIDTH_FRACTION)
                .height(10.dp),
            cornerRadius = generalDimens.border_radius_card_default,
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = generalDimens.space_large)
                .fillMaxWidth(SKELETON_LINE_WIDTH_FRACTION)
                .height(generalDimens.space_medium),
            cornerRadius = generalDimens.border_radius_card_default,
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = generalDimens.space_large)
                .fillMaxWidth(SKELETON_LINE_WIDTH_FRACTION)
                .height(20.dp),
            cornerRadius = generalDimens.border_radius_card_default,
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 48.dp)
                .fillMaxWidth(SKELETON_LINE_WIDTH_FRACTION)
                .height(generalDimens.space_large),
            cornerRadius = generalDimens.border_radius_card_default,
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = generalDimens.space_medium)
                .fillMaxWidth(SKELETON_LINE_WIDTH_FRACTION)
                .height(10.dp),
            cornerRadius = generalDimens.border_radius_card_default,
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 48.dp)
                .fillMaxWidth(SKELETON_LINE_WIDTH_FRACTION)
                .height(generalDimens.space_large),
            cornerRadius = generalDimens.border_radius_card_default,
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = generalDimens.space_medium)
                .fillMaxWidth()
                .height(10.dp),
            cornerRadius = generalDimens.border_radius_card_default,
        )
    }
}

@MrtPreview
@Composable
private fun RateDetailsContentSkeletonPreview() {
    BonvoyTheme {
        RateDetailsContentSkeleton(
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
        )
    }
}
