package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent

private const val SKELETON_CORNER_RADIUS = 12
private const val SKELETON_TITLE_WIDTH_FRACTION = 0.35f

class RateTypeSectionListSkeletonItem : RateListComposeItem {

    @Composable
    override fun Content(processIntent: (RateListIntent) -> Unit) {
        RateTypeSectionListSkeletonView()
    }
}

@Composable
private fun RateTypeSectionListSkeletonView(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(generalDimens.space_demi_xxlarge),
            cornerRadius = SKELETON_CORNER_RADIUS.dp
        )
        repeat(2) {
            SkeletonLoader(
                modifier = Modifier
                    .fillMaxWidth(SKELETON_TITLE_WIDTH_FRACTION)
                    .padding(top = generalDimens.space_demi_xlarge)
                    .height(generalDimens.space_demi_large),
                cornerRadius = SKELETON_CORNER_RADIUS.dp
            )
            SkeletonLoader(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_large)
                    .height(110.dp),
                cornerRadius = SKELETON_CORNER_RADIUS.dp
            )
        }
    }
}

@MrtPreview
@Composable
private fun RateTypeSectionSkeletonPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            RateTypeSectionListSkeletonView()
        }
    }
}
