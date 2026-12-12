package com.marriott.mrt.v10.features.discovery.inspiration

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderBase
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.ncp.view.VerticalGrid
import com.marriott.mrt.v10.features.ncp.view.shadow

@Composable
fun InspirationSkeletonContent() {
    Column(
            modifier = Modifier
                    .fillMaxSize()
                    .background(color = colors.baseBackground)
                    .verticalScroll(rememberScrollState(), false)
    ) {
        DailyCardSkeleton()
        InspirationalSkeleton()
        DestinationSkeleton()
    }
}

@Composable
private fun DailyCardSkeleton() {
    Box(
            modifier = Modifier
                    .padding(horizontal = generalDimens.space_large)
                    .fillMaxWidth()
                    .aspectRatio(343 / 52f)
    ) {
        SkeletonLoaderBase(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(
                        bottomStart = generalDimens.border_radius_lg,
                        bottomEnd = generalDimens.border_radius_lg,
                )
        )
    }
}

@Composable
private fun InspirationalSkeleton() {
    val cellCount = 4
    VerticalGrid(
            items = (0..cellCount - 1).toList(), columns = 2, contentPadding = generalDimens.space_large,
            horizontalSpacing = generalDimens.space_large, verticalSpacing = generalDimens.space_large
    ) {
        InspirationalCellSkeleton()
    }
}

@Composable
private fun InspirationalCellSkeleton() {
    Box(
            modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(163.5f / 241.5f)
                    .shadow(
                            offsetX = 0.dp, offsetY = 4.dp, blurRadius = 20.dp,
                            borderRadius = generalDimens.border_radius_lg, spread = 0.dp, color = colors.shadow02
                    )
                    .clip(RoundedCornerShape(generalDimens.border_radius_lg))

    ) {
        SkeletonLoader(
                Modifier.fillMaxSize()
        )
        Column(
                verticalArrangement = Arrangement.spacedBy(
                        space = generalDimens.space_small, alignment = Alignment.CenterVertically
                ),
                modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .height(72.dp)
                        .background(colors.baseBackground)
                        .fillMaxWidth()
        ) {
            SkeletonLoaderText(
                    Modifier.padding(horizontal = generalDimens.space_large), size = SkeletonSize.SMALL,
                    length = SkeletonLength.HALF
            )
            SkeletonLoaderText(
                    Modifier.padding(horizontal = generalDimens.space_large), size = SkeletonSize.SMALL,
                    length = SkeletonLength.FULL
            )
            SkeletonLoaderText(
                    Modifier.padding(horizontal = generalDimens.space_large), size = SkeletonSize.SMALL,
                    length = SkeletonLength.FULL
            )
        }
    }
}

@Composable
private fun DestinationSkeleton() {
    Box {
        SkeletonLoader(
                Modifier
                        .fillMaxWidth()
                        .aspectRatio(375f / 415f)
        )
        Column(modifier = Modifier.padding(top = generalDimens.space_xlarge)) {
            Row {
                SkeletonLoaderText(
                        Modifier
                                .weight(2f)
                                .padding(horizontal = generalDimens.space_large), size = SkeletonSize.SMALL,
                        length = SkeletonLength.FULL
                )
                Spacer(modifier = Modifier.weight(1f))
                SkeletonLoaderText(
                        Modifier
                                .weight(1f)
                                .padding(horizontal = generalDimens.space_large), size = SkeletonSize.SMALL,
                        length = SkeletonLength.FULL
                )
            }
            val cellCount = 4
            VerticalGrid(
                    items = (0..cellCount - 1).toList(), columns = 2, contentPadding = generalDimens.space_large,
                    horizontalSpacing = generalDimens.space_large, verticalSpacing = generalDimens.space_large
            ) {
                DestinationCellSkeleton()
            }
        }
    }
}

@Composable
private fun DestinationCellSkeleton() {
    Box(
            modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f / 1f)
                    .shadow(
                            offsetX = 0.dp, offsetY = 4.dp, blurRadius = 20.dp,
                            borderRadius = generalDimens.border_radius_lg, spread = 0.dp, color = colors.shadow02
                    )
                    .clip(RoundedCornerShape(generalDimens.border_radius_lg))
    ) {
        SkeletonLoader(
                Modifier.fillMaxSize()
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO, heightDp = 800)
@Composable
private fun InspirationSkeletonPreview() {
    BonvoyTheme {
        InspirationSkeletonContent()
    }
}