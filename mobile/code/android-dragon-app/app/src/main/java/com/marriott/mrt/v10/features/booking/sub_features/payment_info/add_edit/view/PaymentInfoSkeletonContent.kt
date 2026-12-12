package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState

private val skeletonListItemBottomPadding = 21.dp
private val skeletonCornerRadius = 6.dp

@Composable
internal fun PaymentInfoSkeletonContent(
    state: BookingAddEditPaymentInfoState,
    modifier: Modifier = Modifier,
) {
    // XML: skeleton_views is match_parent height with children constrained to the top.
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = generalDimens.space_xlarge)
            .verticalScroll(rememberScrollState()),
    ) {
        PaymentInfoSkeletonBarPair()
        Column(Modifier.padding(top = generalDimens.space_demi_xlarge)) {
            state.skeletonListItems.forEachIndexed { index, _ ->
                PaymentInfoSkeletonBarPair(
                    modifier = Modifier.padding(bottom = skeletonListItemBottomPadding),
                )
                if (index < state.skeletonListItems.lastIndex) {
                    Divider(height = generalDimens.border_width_medium)
                }
            }
        }
    }
}

@Composable
private fun PaymentInfoSkeletonBarPair(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        SkeletonLoader(
            Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .size(width = 76.dp, height = 8.dp)
                .clip(RoundedCornerShape(skeletonCornerRadius)),
        )
        SkeletonLoader(
            Modifier
                .padding(top = generalDimens.space_large)
                .size(width = 211.dp, height = 8.dp)
                .clip(RoundedCornerShape(skeletonCornerRadius)),
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInfoSkeletonContentPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            PaymentInfoSkeletonContent(
                state = previewSkeletonState(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@MrtPreview
@Composable
private fun PaymentInfoSkeletonBarPairPreview() {
    BonvoyTheme {
        PaymentInfoSkeletonBarPair()
    }
}
