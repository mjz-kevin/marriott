package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewState

@Composable
fun EnableNotificationNudgeView(viewModel: EnableNotificationViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    EnableNotificationNudgeViewContent(
            state = state, onCloseClick = viewModel::onCloseClicked,
            onOffersToggled = viewModel::onOffersToggleClicked,
            onRegisterClicked = viewModel::registerToPushNotifications
    )
}

@Composable
fun EnableNotificationNudgeViewContent(
        state: EnableNotificationViewState, onCloseClick: (Boolean) -> Unit,
        onOffersToggled: () -> Unit,
        onRegisterClicked: () -> Unit
) {
    BottomSheet(onDismiss = { onCloseClick(false) }) {
        Column(
                modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = generalDimens.space_xlarge),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                    painter = painterResource(id = R.drawable.ic_stay_in_the_know_wo_circle_10),
                    contentDescription = null,
                    modifier = Modifier.testTag("notificationImage")
            )
            Text(
                    text = stringResource(id = R.string.ENABLE_NOTIFICATION_STAY_TITLE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.X_LARGE,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp).testTag("notificationTitle")
            )
            Text(
                    text = stringResource(id = R.string.ENABLE_NOTIFICATION_STAY_SUB_TITLE),
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = generalDimens.space_demi_xlarge, bottom = generalDimens.space_large)
                            .testTag("notificationSubTitle")
            )
        }
        Divider()
        Checkbox(
                label = stringResource(id = R.string.ENABLE_NOTIFICATION_GET_NEWS_AND_OFFERS_TITLE),
                checked = state.isOffersSwitchEnabled,
                textStyle = textStyles.textSubTitleMedium,
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = generalDimens.space_medium, bottom = 45.dp)
                        .fillMaxWidth()
                        .testTag("notificationCheckBox")
        ) {
            onOffersToggled()
        }
        PrimaryButton(
                label = stringResource(id = state.buttonTextResId),
                modifier = Modifier.padding(horizontal = generalDimens.space_xlarge).padding(bottom = 40.dp)
                        .testTag("notificationCTA")
        ) {
            onRegisterClicked()
        }
    }
}

@Preview
@Composable
fun EnableNotificationNudgeViewPreview() {
    BonvoyTheme {
        Column {
            EnableNotificationNudgeViewContent(state = EnableNotificationViewState(), {}, {}, {})
        }
    }
}