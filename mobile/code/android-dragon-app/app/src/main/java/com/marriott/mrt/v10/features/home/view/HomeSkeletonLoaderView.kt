package com.marriott.mrt.v10.features.home.view

import androidx.compose.foundation.Image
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderCustom
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun HomeSkeletonLoaderView() {
    Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_demi_xlarge)
    ) {
        Box(
                Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
        ) {
            SkeletonLoaderCustom(Modifier.fillMaxSize())
            Image(
                    painterResource(R.drawable.ic_bonvoy_logo_10),
                    stringResource(R.string.MARRIOTT_BONVOY),
                    Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = BonvoyTheme.generalDimens.space_xlarge)
            )
        }
        Column(
                Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge),
                verticalArrangement = Arrangement.spacedBy(
                        BonvoyTheme.generalDimens.space_demi_xlarge
                )
        ) {
            Row(
                    horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SkeletonLoaderText(
                        Modifier.weight(0.4f),
                        size = SkeletonSize.SMALL
                )
                Spacer(Modifier.weight(0.35f))
                SkeletonLoaderText(
                        Modifier.weight(0.25f),
                        size = SkeletonSize.SMALL
                )
            }
            SkeletonLoader(
                    Modifier
                            .height(108.dp)
                            .fillMaxWidth(),
                    cornerRadius = BonvoyTheme.generalDimens.border_radius_lg
            )
            SkeletonLoaderText(
                    Modifier.fillMaxWidth(0.4f),
                    size = SkeletonSize.MEDIUM
            )
            SkeletonLoader(
                    Modifier
                            .height(311.dp)
                            .fillMaxWidth(),
                    cornerRadius = BonvoyTheme.generalDimens.border_radius_lg
            )
        }
    }
}

@Preview
@Composable
private fun HomeSkeletonLoaderViewPreview() {
    BonvoyTheme {
        HomeSkeletonLoaderView()
    }
}