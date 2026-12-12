package com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view_model.ReserveRideBottomSheetViewModel
import com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view_model.ReserveRideState

@Composable
fun ReserveRideBottomSheetView(viewModel: ReserveRideBottomSheetViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ReserveRideBottomSheetViewContent(
            state = state,
            onClose = viewModel::onBackPressed,
            onReserveRideClicked = viewModel::onReserveYourRideClicked,
            onLinkAccountClicked = viewModel::onLinkAccountClicked
    )
}

@Composable
private fun ReserveRideBottomSheetViewContent(
        state: ReserveRideState, onClose: () -> Unit, onReserveRideClicked: () -> Unit,
        onLinkAccountClicked: () -> Unit
) {
    BottomSheet(onDismiss = onClose) {
        Column(
                Modifier
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                        .verticalScroll(rememberScrollState())
        ) {
            if (!state.isLoading) {
                ReserveRideHeader(
                    Modifier
                           .padding(top = BonvoyTheme.generalDimens.space_xlarge)
                           .height(IntrinsicSize.Min)
                           .align(Alignment.CenterHorizontally)
                )
                Row {
                    Image(
                            painter = painterResource(R.drawable.ic_ride_share_10),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
                    )
                    Text(
                            text = R.string.UBER_RESERVE_3X_POINTS_HEADER,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.LARGE,
                            modifier = Modifier.padding(start = BonvoyTheme.generalDimens.space_large)
                    )
                }
                Text(
                        text = R.string.UBER_RESERVE_3X_POINTS_SUBTITLE,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_small, start = 36.dp
                        )
                )
                Row(
                        Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                ) {
                    Image(
                            painter = painterResource(R.drawable.ic_shopping_bag_10),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
                    )
                    Text(
                            text = R.string.UBER_RESERVE_UBER_EATS_HEADER,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.LARGE,
                            modifier = Modifier.padding(start = BonvoyTheme.generalDimens.space_demi_large)
                    )
                }
                Text(
                        text = R.string.UBER_RESERVE_UBER_EATS_SUBTITLE,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_small, start = 36.dp,
                                bottom = BonvoyTheme.generalDimens.space_xlarge
                        )
                )
                PrimaryButton(label = stringResource(R.string.UBER_RESERVE_YOUR_RIDE)) {
                    onReserveRideClicked()
                }
                if (state.isAccountLinked) {
                    Row(
                            Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(
                                    top = BonvoyTheme.generalDimens.space_medium,
                                    bottom = BonvoyTheme.generalDimens.space_large
                            )
                    ) {
                        Image(
                                painter = painterResource(R.drawable.ic_check_mark_10),
                                contentDescription = null
                        )
                        Text(
                                text = R.string.UBER_RESERVE_ACCOUNT_LINKED,
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE
                        )
                    }
                } else {
                    TextButton(
                            stringResource(R.string.UBER_RESERVE_LINK_ACCOUNTS),
                            rightIcon = R.drawable.ic_forward_arrow_10,
                            modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(vertical = BonvoyTheme.generalDimens.space_large)
                    ) { onLinkAccountClicked() }
                }
            } else {
                SkeletonLoadingView()
            }
        }
    }
}

@Composable
private fun ColumnScope.SkeletonLoadingView() {
    SkeletonLoader(
            Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = BonvoyTheme.generalDimens.space_xlarge)
                    .size(184.dp, 24.dp)
                    .clip(RoundedCornerShape(50))
    )
    SkeletonLoaderText(
            Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
    )
    SkeletonLoader(
            Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = BonvoyTheme.generalDimens.space_large)
                    .size(223.dp, 12.dp)
                    .clip(RoundedCornerShape(50))
    )
    Divider(Modifier.padding(vertical = BonvoyTheme.generalDimens.space_demi_xlarge))
    Row {
        SkeletonLoader(
                Modifier
                        .size(BonvoyTheme.generalDimens.space_demi_xlarge)
                        .clip(RoundedCornerShape(50))
        )
        Column(
                Modifier.padding(
                        top = 8.dp, start = BonvoyTheme.generalDimens.space_large
                )
        ) {
            SkeletonLoaderText()
            repeat(4) {
                SkeletonLoaderText(
                        Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_medium
                        ), size = SkeletonSize.SMALL
                )
            }
        }
    }
    Row(Modifier.padding(top = BonvoyTheme.generalDimens.space_xlarge)) {
        SkeletonLoader(
                Modifier
                        .size(BonvoyTheme.generalDimens.space_demi_xlarge)
                        .clip(RoundedCornerShape(50))
        )
        Column(
                Modifier.padding(
                        top = 8.dp, start = BonvoyTheme.generalDimens.space_large
                )
        ) {
            SkeletonLoaderText()
            repeat(7) {
                SkeletonLoaderText(
                        Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_medium
                        ), size = SkeletonSize.SMALL
                )
            }
            SkeletonLoaderText(
                    Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_medium
                    ), size = SkeletonSize.SMALL, length = SkeletonLength.QUARTER
            )
        }
    }
    SkeletonLoader(
            Modifier
                    .padding(
                            top = BonvoyTheme.generalDimens.space_xlarge,
                            bottom = BonvoyTheme.generalDimens.space_medium
                    )
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(50))
    )
    SkeletonLoader(
            Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = BonvoyTheme.generalDimens.space_xlarge)
                    .size(156.dp, 12.dp)
                    .clip(RoundedCornerShape(50))
    )
}

@Composable
private fun ReserveRideHeader(modifier: Modifier) {
    Row(
        modifier
    ) {

        Image(painterResource(R.drawable.ic_marriott_bonvoy_logo_10), null)
        Box(
            Modifier
                .padding(horizontal = BonvoyTheme.generalDimens.space_large)
                .width(1.dp)
                .fillMaxHeight()
                .background(BonvoyTheme.colors.divider)
        )
        Image(painterResource(R.drawable.ic_uber_logo_10), null)
    }
    Text(
            text = R.string.UBER_RESERVE_UBER_PARTNERSHIP_HEADER,
            type = Text.Type.BODY,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
            textAlign = TextAlign.Center
    )
    Divider(
            Modifier.padding(vertical = BonvoyTheme.generalDimens.space_demi_xlarge)
    )
}

@Preview
@Composable
private fun ReserveRideBottomSheetViewContentPreview() {
    BonvoyTheme {
        ReserveRideBottomSheetViewContent(
                state = ReserveRideState(isLoading = false),
                onClose = {},
                onReserveRideClicked = {},
                onLinkAccountClicked = {}
        )
    }
}

@Preview
@Composable
private fun ReserveRideBottomSheetViewContentSkeletonPreview() {
    BonvoyTheme {
        ReserveRideBottomSheetViewContent(
                state = ReserveRideState(),
                onClose = {},
                onReserveRideClicked = {},
                onLinkAccountClicked = {}
        )
    }
}