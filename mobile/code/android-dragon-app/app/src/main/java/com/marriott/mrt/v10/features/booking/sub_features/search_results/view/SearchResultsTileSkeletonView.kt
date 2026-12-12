package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun SearchResultsTileSkeletonView() {
    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .background(BonvoyTheme.colors.contentBackground)
    ) {
        SkeletonLoader(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp),
                cornerRadius = null,
                showLoading = true
        )
        Row(
                modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(BonvoyTheme.generalDimens.space_large),

                ) {
            Column(
                    modifier = Modifier
                            .wrapContentSize()
                            .padding(
                                    end = BonvoyTheme.generalDimens.space_large
                            ),
            ) {
                SkeletonLoaderText(
                        Modifier.padding(
                                bottom = BonvoyTheme.generalDimens.space_demi_large
                        ),
                        size = SkeletonSize.MEDIUM, length = SkeletonLength.THREE_QUARTERS
                )
                SkeletonLoaderText(
                        size = SkeletonSize.MEDIUM, length = SkeletonLength.THREE_QUARTERS
                )
            }

            SkeletonLoader(
                    Modifier.size(88.dp, 48.dp),
                    cornerRadius = BonvoyTheme.generalDimens.border_radius_xs,
                    showLoading = true
            )
        }
    }
}

@Preview
@Composable
private fun SearchResultsTileSkeletonViewPreview() {
    BonvoyTheme {
        SearchResultsTileSkeletonView()
    }
}
