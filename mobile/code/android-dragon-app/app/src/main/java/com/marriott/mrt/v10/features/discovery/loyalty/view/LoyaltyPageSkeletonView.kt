package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderCustom
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val LOYALTY_HERO_RATIO = 5f / 4f
private const val MOCKED_TAB_COUNT = 5
private const val MOCKED_ITEM_COUNT = 2

@Composable
fun LoyaltyPageSkeletonView() {
    val spaceDemiXlarge = generalDimens.space_demi_xlarge
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SkeletonLoaderCustom(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(LOYALTY_HERO_RATIO)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(BonvoyTheme.generalDimens.space_xlarge)
            ) {
                SkeletonLoaderText(size = SkeletonSize.LARGE, length = SkeletonLength.FULL)
                Spacer(modifier = Modifier.height(BonvoyTheme.generalDimens.space_medium))
                SkeletonLoaderText(size = SkeletonSize.MEDIUM, length = SkeletonLength.HALF)
                Spacer(modifier = Modifier.height(BonvoyTheme.generalDimens.space_medium))
                SkeletonLoaderText(size = SkeletonSize.MEDIUM, length = SkeletonLength.HALF)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .offset(y = -spaceDemiXlarge)
                .clip(
                    RoundedCornerShape(
                        topStart = BonvoyTheme.generalDimens.space_xlarge,
                        topEnd = BonvoyTheme.generalDimens.space_xlarge
                    )
                )
                .background(BonvoyTheme.colors.cardBackground)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = BonvoyTheme.generalDimens.space_xlarge,
                        vertical = BonvoyTheme.generalDimens.space_large
                    ),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                repeat(MOCKED_TAB_COUNT) {
                    SkeletonLoaderText(
                        modifier = Modifier
                            .padding(vertical = BonvoyTheme.generalDimens.space_small)
                            .width(60.dp),
                        size = SkeletonSize.MEDIUM
                    )
                }
            }

            SkeletonLoader(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
            )

            Column(
                modifier = Modifier
                    .padding(BonvoyTheme.generalDimens.space_large)
            ) {
                SkeletonLoaderText(
                    modifier = Modifier
                        .width(78.dp),
                    size = SkeletonSize.MEDIUM
                )
                Spacer(modifier = Modifier.height(BonvoyTheme.generalDimens.space_medium))
                SkeletonLoaderText(
                    modifier = Modifier
                        .width(311.dp),
                    size = SkeletonSize.MEDIUM
                )
            }

            repeat(MOCKED_ITEM_COUNT) {
                Row(
                    modifier = Modifier
                        .padding(top = BonvoyTheme.generalDimens.space_xlarge)
                        .horizontalScroll(rememberScrollState(), false)
                ) {
                    repeat(MOCKED_ITEM_COUNT) {
                        SkeletonLoader(
                            modifier = Modifier
                                .padding(start = BonvoyTheme.generalDimens.space_large)
                                .size(311.dp),
                            cornerRadius = BonvoyTheme.generalDimens.space_large
                        )
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
fun LoyaltyPageSkeletonViewPreview() {
    BonvoyTheme {
        LoyaltyPageSkeletonView()
    }
}
