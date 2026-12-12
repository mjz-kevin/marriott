package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderBase
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val ROOM_CAROUSEL_RATIO = 1.77f
private const val ROOM_NAME_WIDTH_FRACTION = 0.84f
private const val ROOM_DETAIL_WIDTH_FRACTION = 0.28f
private const val ROOM_RATE_INFO_WIDTH_FRACTION = 0.56f

@Composable
fun RoomRateListHeroSkeleton(modifier: Modifier = Modifier) {
    SkeletonLoader(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    )
}

@Composable
fun RoomRateListHeaderSkeleton(modifier: Modifier = Modifier) {
    SkeletonLoader(
        modifier = modifier
            .padding(generalDimens.space_large)
            .fillMaxWidth()
            .height(53.dp),
        cornerRadius = generalDimens.border_radius_card_default
    )
}

@Composable
fun RoomRateListSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
            .padding(top = generalDimens.space_demi_xlarge)
    ) {
        repeat(2) {
            Card(
                type = Card.Type.TYPE_1,
                modifier = Modifier.padding(bottom = generalDimens.space_large)
            ) {
                SkeletonLoader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ROOM_CAROUSEL_RATIO)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(generalDimens.card_margin_default),
                    verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)) {
                        SkeletonLoaderText(modifier = Modifier.fillMaxWidth(ROOM_NAME_WIDTH_FRACTION))
                        SkeletonLoaderText(modifier = Modifier.fillMaxWidth(ROOM_DETAIL_WIDTH_FRACTION))
                    }
                    Divider()
                    SkeletonLoaderText(
                        modifier = Modifier.fillMaxWidth(ROOM_DETAIL_WIDTH_FRACTION),
                        size = SkeletonSize.SMALL
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)) {
                            SkeletonLoaderText(modifier = Modifier.fillMaxWidth(ROOM_RATE_INFO_WIDTH_FRACTION))
                            SkeletonLoaderText(
                                modifier = Modifier.fillMaxWidth(ROOM_RATE_INFO_WIDTH_FRACTION),
                                size = SkeletonSize.SMALL
                            )
                        }
                        SkeletonLoaderBase(
                            modifier = Modifier.size(width = 58.dp, height = 32.dp),
                            shape = CircleShape
                        )
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun RoomListHeroSkeletonPreview() {
    BonvoyTheme {
        RoomRateListHeroSkeleton()
    }
}

@MrtPreview
@Composable
private fun RoomListHeaderSkeletonPreview() {
    BonvoyTheme {
        RoomRateListHeaderSkeleton()
    }
}

@MrtPreview
@Composable
private fun RoomListSkeletonPreview() {
    BonvoyTheme {
        RoomRateListSkeleton()
    }
}
