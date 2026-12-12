package com.marriott.mrt.v10.features.ncp.view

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderCustom
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.SquareButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.ncp.view_model.NativeCampaignViewModel

@Composable
fun NativeCampaignSkeletonView(viewModel: NativeCampaignViewModel, modifier: Modifier = Modifier) {
    NativeCampaignSkeletonContent(
            modifier = modifier,
            onCloseClick = remember { viewModel::onCloseClick }
    )
}

@Composable
fun NativeCampaignSkeletonContent(modifier: Modifier = Modifier, onCloseClick: () -> Unit = {}) {
    Box(
            modifier = modifier.fillMaxSize()
    ) {
        Column(
                modifier = Modifier
                        .fillMaxSize()
                        .background(color = BonvoyTheme.colors.baseBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            SkeletonLoaderCustom(
                    Modifier
                            .fillMaxSize()
                            .aspectRatio(1f)
            )

            Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))

            Column(
                    verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
                    modifier = Modifier
                            .padding(horizontal = generalDimens.space_large)
                            .fillMaxWidth()
            ) {
                SkeletonLoaderText(
                        Modifier.padding(bottom = generalDimens.space_large), size = SkeletonSize.MEDIUM,
                        length = SkeletonLength.FULL
                )
                repeat(2) {
                    SkeletonLoaderText(
                            Modifier.padding(bottom = 4.dp), size = SkeletonSize.SMALL,
                            length = SkeletonLength.FULL
                    )
                }
                SkeletonLoaderText(
                        Modifier.padding(bottom = 4.dp), size = SkeletonSize.SMALL,
                        length = SkeletonLength.HALF
                )
            }

            Spacer(modifier = Modifier.height(generalDimens.space_xlarge))

            //banner items
            Column(
                    verticalArrangement = Arrangement.spacedBy(generalDimens.space_demi_xlarge),
                    modifier = Modifier
                            .padding(horizontal = generalDimens.space_large)
                            .fillMaxWidth()
            ) {
                SkeletonLoaderText(
                        Modifier, size = SkeletonSize.MEDIUM,
                        length = SkeletonLength.QUARTER
                )
                BannerCardSkeleton()
                BannerCardSkeleton()
            }

            //grid
            val cellCount = 4
            VerticalGrid(
                    items = (0..cellCount - 1).toList(),
                    columns = 2,
                    contentPadding = BonvoyTheme.generalDimens.space_large,
                    horizontalSpacing = BonvoyTheme.generalDimens.space_large,
                    verticalSpacing = BonvoyTheme.generalDimens.space_large
            ) {
                GridCellSkeleton()
            }

            Spacer(modifier = Modifier.height(BonvoyTheme.generalDimens.space_xxlarge))
        }
        Row(
                Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = generalDimens.space_large)
                        .padding(top = generalDimens.space_large)
        ) {
            Spacer(Modifier.weight(1f))
            SquareButton(
                    icon = R.drawable.ic_close
            ) {
                onCloseClick()
            }
        }
    }
}

@Composable
private fun BannerCardSkeleton() {
    Box(
            modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(311 / 156f)
    ) {
        SkeletonLoader(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = BonvoyTheme.generalDimens.border_radius_lg
        )

        Column(
                modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(bottom = generalDimens.space_large)
        ) {
            SkeletonLoaderText(
                    Modifier.padding(horizontal = generalDimens.space_demi_xlarge), size = SkeletonSize.MEDIUM,
                    length = SkeletonLength.FULL,
            )
            Spacer(Modifier.height(generalDimens.space_medium))
            SkeletonLoaderText(
                    Modifier.padding(horizontal = generalDimens.space_demi_xlarge), size = SkeletonSize.SMALL,
                    length = SkeletonLength.FULL,
            )
        }
    }
}

@Composable
private fun GridCellSkeleton() {
    Box(
            modifier = Modifier
                    .clip(RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_lg))
                    .fillMaxWidth()
                    .aspectRatio(163.5f / 176f)
    ) {
        SkeletonLoader(
                Modifier
                        .fillMaxSize()
        )
        Column(
                verticalArrangement = Arrangement.spacedBy(
                        generalDimens.space_small, alignment = Alignment.CenterVertically
                ),
                modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .height(56.dp)
                        .background(colors.baseBackground)
                        .fillMaxWidth()
        ) {
            SkeletonLoaderText(
                    Modifier.padding(horizontal = generalDimens.space_demi_xlarge), size = SkeletonSize.SMALL,
                    length = SkeletonLength.FULL
            )
            SkeletonLoaderText(
                    Modifier.padding(horizontal = generalDimens.space_demi_xlarge), size = SkeletonSize.SMALL,
                    length = SkeletonLength.FULL
            )
        }
    }
}

@Preview
@Composable
private fun NativeCampaignSkeletonPreview() {
    BonvoyTheme {
        NativeCampaignSkeletonContent()
    }
}