package com.marriott.mrt.v10.features.booking.sub_features.fee_details.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view.adapter_items.FeeDetailsInfoItem
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model.FeeDetailsState
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model.FeeDetailsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view.BookingFeatureBulletItemView

@Composable
fun FeeDetailsView(viewModel: FeeDetailsViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    FeeDetailsViewContent(state = state, viewModel::onCloseButtonClicked)
}

@Composable
fun FeeDetailsViewContent(state: FeeDetailsState, onCloseClick: () -> Unit) {
    BottomSheet(
            title = stringResource(id = R.string.OFFER_DETAILS_SCREEN_DETAILS_HEADING),
            onDismiss = onCloseClick
    ) {
        Column(
                Modifier
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(
                                top = generalDimens.space_medium,
                                bottom = generalDimens.space_demi_xlarge
                        ),
                horizontalAlignment = Alignment.Start
        ) {
            state.feeDetails?.forEach { item ->
                FeeDetailsItemView(item)
            } ?: FeeDetailsSkeletonView()

        }
    }
}

@Composable
fun FeeDetailsItemView(item: FeeDetailsInfoItem) {
    Column(
            Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = item.contentDescription
                    }) {
        item.title?.let {
            Text(
                    text = item.title,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                    modifier = Modifier.padding(top = generalDimens.space_demi_xlarge)
            )
        }
        item.description?.let {
            Text(
                    text = item.description,
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.padding(top = generalDimens.space_medium)
            )
        }
        Spacer(modifier = Modifier.height(generalDimens.space_medium))
        item.bullets.forEach { bullet ->
            BookingFeatureBulletItemView(bullet)
        }
    }
}

@Composable
fun FeeDetailsSkeletonView() {
    SkeletonLoader(
            modifier = Modifier
                    .padding(top = generalDimens.space_demi_xlarge)
                    .size(142.dp, generalDimens.space_large)
                    .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
    )
    repeat(3) {
        SkeletonLoader(
                modifier = Modifier
                        .padding(top = generalDimens.space_medium)
                        .fillMaxWidth()
                        .height(generalDimens.space_medium)
                        .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
        )
    }
}

@Preview
@Composable
fun FeeDetailsViewPreview() {
    BonvoyTheme {
        Column {
            FeeDetailsViewContent(state = FeeDetailsState(), {})
        }
    }
}