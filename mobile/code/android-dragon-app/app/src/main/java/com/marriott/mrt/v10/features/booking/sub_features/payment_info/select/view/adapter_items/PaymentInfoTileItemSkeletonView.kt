package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Preview
@Composable
fun PaymentInfoTileItemSkeletonView(hideDivider: Boolean = false) {
BonvoyTheme {

    Box(modifier = Modifier
            .fillMaxWidth()
            .padding(
                    start = generalDimens.space_xlarge, end = generalDimens.space_xlarge,
                    top = generalDimens.space_demi_xlarge
            )) {
        Row {
            SkeletonLoader(Modifier.size(22.dp, 16.dp))
            Column(
                    Modifier
                            .padding(start = generalDimens.space_small)
                            .weight(1f), horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Bottom) {
                SkeletonLoaderText(size = SkeletonSize.MEDIUM, length = SkeletonLength.HALF)
                SkeletonLoaderText(modifier = Modifier.padding(top = generalDimens.space_medium), size = SkeletonSize.SMALL, length = SkeletonLength.THREE_QUARTERS)
                SkeletonLoaderText(modifier = Modifier.padding(top = generalDimens.space_medium), size = SkeletonSize.SMALL, length = SkeletonLength.EIGHTH)
                if (!hideDivider) {
                    Divider(Modifier.padding(top = generalDimens.space_large))
                }
            }
        }
    }
}
}