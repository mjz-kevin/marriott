package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderBase
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val ROOM_NAME_WIDTH_FRACTION = 0.84f
private const val ROOM_DETAIL_WIDTH_FRACTION = 0.28f

@Composable
fun OnePageRoomRateListSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
            .padding(top = generalDimens.space_large)
    ) {
        repeat(2) {
            Card(
                type = Card.Type.TYPE_1,
                modifier = Modifier.padding(bottom = generalDimens.space_large)
            ) {
                SkeletonLoader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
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
                    HorizontalDivider(
                        thickness = generalDimens.divider_height,
                        color = BonvoyTheme.colors.divider
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        SkeletonLoaderBase(
                            modifier = Modifier.size(width = 78.dp, height = 24.dp),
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
private fun RoomListSkeletonPreview() {
    BonvoyTheme {
        OnePageRoomRateListSkeleton()
    }
}
