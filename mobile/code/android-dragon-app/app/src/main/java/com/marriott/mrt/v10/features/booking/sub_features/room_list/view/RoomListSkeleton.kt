package com.marriott.mrt.v10.features.booking.sub_features.room_list.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

private const val ROOM_CARD_CAROUSEL_SKELETON_RATIO = 1.5f
private const val ROOM_CARD_RATE_SKELETON_RADIO = 0.5f

@Composable
fun RoomListHeroSkeleton(modifier: Modifier = Modifier) {
    SkeletonLoader(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    )
}

@Composable
fun RoomListHeaderSkeleton(modifier: Modifier = Modifier) {
    SkeletonLoader(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_large)
            .padding(horizontal = generalDimens.space_large)
            .height(75.dp)
            .padding(bottom = generalDimens.space_medium),
        cornerRadius = generalDimens.border_radius_lg
    )
}

@Composable
fun RoomListSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = generalDimens.space_large)) {
        repeat(2) {
            SkeletonLoader(
                modifier = Modifier
                    .heightIn(min = 218.dp)
                    .padding(top = generalDimens.space_demi_xlarge)
                    .aspectRatio(ROOM_CARD_CAROUSEL_SKELETON_RATIO),
                cornerRadius = generalDimens.border_radius_lg
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_large),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SkeletonLoaderText(
                    modifier = Modifier
                        .fillMaxWidth(ROOM_CARD_RATE_SKELETON_RADIO)
                )
                SkeletonLoaderText(
                    modifier = Modifier
                        .fillMaxWidth(ROOM_CARD_RATE_SKELETON_RADIO)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoomListSkeletonPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            RoomListHeaderSkeleton()
            RoomListSkeleton()
        }
    }
}
