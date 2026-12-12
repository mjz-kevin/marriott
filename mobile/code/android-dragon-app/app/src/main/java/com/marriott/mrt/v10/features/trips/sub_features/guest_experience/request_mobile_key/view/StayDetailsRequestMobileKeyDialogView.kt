package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Switch
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view_model.RequestMobileKeyState
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view_model.RequestMobileKeyViewModel

@Composable
fun StayDetailsRequestMobileKeyDialogView(viewModel: RequestMobileKeyViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    StayDetailsRequestMobileKeyDialogViewContent(
            state, viewModel::goBack, viewModel::viewTermsAndConditions, viewModel::termsAccepted,
            viewModel::requestMobileKey
    )
}

@Composable
private fun StayDetailsRequestMobileKeyDialogViewContent(
        state: RequestMobileKeyState, onClose: () -> Unit,
        onViewTermsClicked: () -> Unit, onAcceptTermsToggled: (accepted: Boolean) -> Unit,
        onRequestMobileKey: () -> Unit
) {
    BottomSheet(onDismiss = onClose) {
        Column(Modifier.padding(BonvoyTheme.generalDimens.space_xlarge)) {
            Text(R.string.MOBILE_KEY_STAY_ALMOST_THERE, Text.Type.TITLE, Text.Size.SMALL)
            state.message?.let {
                Text(
                        it, Text.Type.BODY, Text.Size.MEDIUM,
                        Modifier.padding(top = BonvoyTheme.generalDimens.space_large)
                )
            }
            state.messageTwo?.let {
                Text(
                        it, Text.Type.BODY, Text.Size.MEDIUM,
                        Modifier.padding(top = BonvoyTheme.generalDimens.space_large)
                )
            }
            Divider(Modifier.padding(vertical = BonvoyTheme.generalDimens.space_large))
            Row(Modifier.padding(bottom = 42.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                        R.string.MOBILE_KEY_STAY_ACCEPT_TC, Text.Type.BODY, Text.Size.SMALL,
                        Modifier
                                .weight(1f)
                                .padding(end = BonvoyTheme.generalDimens.space_medium)
                                .clickable { onViewTermsClicked() })
                Switch(state.termsAccepted, onCheckedChange = onAcceptTermsToggled)
            }
            PrimaryButton(label = stringResource(R.string.MOBILE_KEY_REQUEST_MOBILE_KEY)) {
                onRequestMobileKey()
            }
        }
    }
}

@Preview
@Composable
private fun StayDetailsRequestMobileKeyDialogViewContentPreview() {
    BonvoyTheme {
        StayDetailsRequestMobileKeyDialogViewContent(
                RequestMobileKeyState(), {}, {}, {}, {})
    }
}