package com.marriott.mrt.v10.features.trips.sub_features.trips_signed_out_state.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SignedOutView
import com.marriott.mrt.v10.features.trips.sub_features.trips_signed_out_state.view_model.TripsSignedOutViewModel

@Composable
fun TripsSignedOutView(viewModel: TripsSignedOutViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    SignedOutView(
            animationRes = R.raw.trips_signed_out,
            titleRes = R.string.SIGNED_OUT_TRIPS_TITLE,
            subtitleRes = if (state.isFirstSignIn) {
                R.string.SIGNED_OUT_TRIPS_SUBTITLE
            } else {
                R.string.SIGNED_OUT_TRIPS_SIGNIN_SUBTITLE
            },
            primaryCtaRes = if (state.isFirstSignIn) {
                R.string.LOGIN_PAGE_JOIN_MARRIOTT_BONVOY
            } else {
                R.string.SIGN_IN_JOIN_SCREEN_MENU_TITLE
            },
            onPrimaryCtaClicked = viewModel::onSignInOrJoinClicked,
            secondaryCtaRes = R.string.SIGN_OUT_TRIPS_FIND_BUTTON_TITLE,
            onSecondaryCtaClicked = viewModel::onLookUpResClicked
    )
}