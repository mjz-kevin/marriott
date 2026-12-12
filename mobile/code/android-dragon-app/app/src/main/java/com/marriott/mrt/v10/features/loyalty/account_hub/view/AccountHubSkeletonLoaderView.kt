package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun AccountHubSkeletonLoaderView() {
    Column(
        Modifier
            .padding(top = generalDimens.space_large)
            .fillMaxSize()
            .background(colors.contentBackground)
            .verticalScroll(rememberScrollState(), false),
    ) {
        // Arc Tile
        Row(
            Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .padding(horizontal = generalDimens.space_xlarge)
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            SkeletonLoader(
                Modifier.size(generalDimens.space_demi_xlarge),
                cornerRadius = generalDimens.space_demi_xlarge
            )
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = generalDimens.space_medium)
            ) {
                SkeletonLoaderText(Modifier.width(78.dp), SkeletonSize.SMALL)
                SkeletonLoaderText(Modifier.width(156.dp))
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                SkeletonLoader(
                    modifier = Modifier
                        .size(width = 78.dp, height = 12.dp),
                    cornerRadius = generalDimens.space_demi_xlarge,
                )
            }
        }
        HorizontalDivider(
            Modifier.padding(
                vertical = generalDimens.space_demi_xlarge,
                horizontal = generalDimens.space_xlarge,
            ),
            color = colors.divider,
        )

        Box {
            Image(
                painter = painterResource(R.drawable.ic_member_level_arc_skeleton_image_10),
                contentDescription = null,
                modifier = Modifier
                    .height(140.dp)
                    .fillMaxWidth(),
            )

            SkeletonLoader(
                modifier = Modifier
                    .size(72.dp, 60.dp)
                    .align(Alignment.Center),
                cornerRadius = generalDimens.border_radius_m,
            )

            SkeletonLoader(
                modifier = Modifier
                    .size(156.dp, 12.dp)
                    .align(Alignment.BottomCenter),
                cornerRadius = generalDimens.border_radius_sm,
            )
        }
        SkeletonLoader(
            Modifier
                .padding(
                    top = generalDimens.space_xlarge,
                    bottom = generalDimens.space_demi_xlarge,
                )
                .padding(horizontal = generalDimens.space_xlarge)
                .fillMaxWidth()
                .height(48.dp),
            cornerRadius = generalDimens.space_demi_xlarge
        )
        SkeletonLoader(
            Modifier
                .fillMaxWidth()
                .height(generalDimens.space_medium),
        )

        AccountHubWalletSkeleton()

        SkeletonLoader(
            Modifier
                .fillMaxWidth()
                .height(generalDimens.space_medium),
        )

        SkeletonLoader(
            Modifier
                .padding(
                    vertical = generalDimens.space_demi_xlarge,
                    horizontal = generalDimens.space_xlarge,
                )
                .fillMaxWidth()
                .aspectRatio(1f),
            cornerRadius = generalDimens.border_radius_lg,
        )
    }
}

@Preview
@Composable
private fun AccountHubSkeletonLoaderViewPreview() {
    BonvoyTheme {
        AccountHubSkeletonLoaderView()
    }
}