package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val ROOM_NAME_WIDTH_FRACTION = 0.65f
private const val ROOM_DETAIL_WIDTH_FRACTION = 0.28f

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

@SuppressWarnings("MagicNumber")
@Composable
fun RoomListSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
            .padding(top = generalDimens.space_large)
    ) {
        repeat(3) {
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
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.divider)
                    SkeletonLoaderBase(
                        modifier = Modifier
                            .size(width = 58.dp, height = 32.dp)
                            .align(alignment = Alignment.End),
                        shape = CircleShape
                    )
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun RoomListSkeletonPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            RoomListHeaderSkeleton()
            RoomListSkeleton()
        }
    }
}
