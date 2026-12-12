package com.marriott.mrt.v10.features.booking.sub_features.room_details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val ROOM_DETAIL_HOTEL_NAME_WIDTH_FRACTION = 0.5f
private const val ROOM_DETAIL_HOTEL_INFO_WIDTH_FRACTION = 0.7f
private const val ROOM_DETAIL_FEATURE_WIDTH_FRACTION = 0.6f
private const val ROOM_DETAIL_SKELETON_COUNT = 7

@Composable
internal fun RoomDetailsSkeletonView() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.contentBackground)
            .padding(top = generalDimens.space_demi_xlarge)
    ) {
        SkeletonLoaderText(
            modifier = Modifier.fillMaxWidth(ROOM_DETAIL_HOTEL_NAME_WIDTH_FRACTION),
            size = SkeletonSize.SMALL,
        )
        SkeletonLoaderText(
            modifier = Modifier
                .padding(top = generalDimens.space_large)
                .fillMaxWidth(ROOM_DETAIL_HOTEL_INFO_WIDTH_FRACTION),
            size = SkeletonSize.SMALL,
        )
        HorizontalDivider(
            modifier = Modifier.padding(top = generalDimens.space_xlarge),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )
        repeat(ROOM_DETAIL_SKELETON_COUNT) {
            SkeletonLoaderText(
                modifier = Modifier
                    .padding(top = generalDimens.space_demi_xlarge)
                    .fillMaxWidth(ROOM_DETAIL_FEATURE_WIDTH_FRACTION),
                size = SkeletonSize.SMALL,
                length = SkeletonLength.HALF,
            )
            if (it != (ROOM_DETAIL_SKELETON_COUNT - 1)) {
                HorizontalDivider(
                    modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
                    thickness = generalDimens.border_width_thin,
                    color = colors.divider,
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun RoomDetailsSkeletonViewPreview() {
    BonvoyTheme {
        RoomDetailsSkeletonView()
    }
}
