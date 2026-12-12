package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewState

@Composable
fun EnableNotificationView(viewModel: EnableNotificationViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    EnableNotificationViewContent(
            state = state,
            onCloseClick = viewModel::onCloseClicked,
            onOffersToggled = viewModel::onOffersToggleClicked,
            onRegisterClicked = viewModel::registerToPushNotifications
    )
}

@Composable
fun EnableNotificationViewContent(
        state: EnableNotificationViewState,
        onCloseClick: (Boolean) -> Unit,
        onOffersToggled: () -> Unit,
        onRegisterClicked: () -> Unit
) {
    Column(
            modifier = Modifier
                    .nestedScroll(rememberNestedScrollInteropConnection())
                    .fillMaxSize()
                    .background(
                            colors.contentBackground, RoundedCornerShape(
                            generalDimens.border_radius_demi_xlarge,
                            generalDimens.border_radius_demi_xlarge
                    )
                    ), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(
                label = stringResource(id = R.string.SKIP_BUTTON_LABEL),
                modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = generalDimens.space_demi_xlarge)
                        .padding(horizontal = generalDimens.space_xlarge)
                        .testTag("skipButton")
        ) {
            onCloseClick(false)
        }
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                    painter = painterResource(id = R.drawable.ic_stay_in_the_know_10),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.testTag("notificationImage")
            )
            Text(
                    text = stringResource(id = R.string.ENABLE_NOTIFICATION_STAY_TITLE),
                    type = Text.Type.TITLE,
                    textSize = Text.Size.SMALL,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 36.dp).padding(horizontal = generalDimens.space_xlarge)
            )
            Text(
                    text = stringResource(id = R.string.ENABLE_NOTIFICATION_STAY_SUB_TITLE),
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                            top = generalDimens.space_demi_xlarge,
                            bottom = 20.dp
                    ).padding(horizontal = generalDimens.space_xlarge)
            )
        }
        Checkbox(
                label = stringResource(id = R.string.ENABLE_NOTIFICATION_GET_OFFERS_TITLE),
                checked = state.isOffersSwitchEnabled,
                textStyle = textStyles.textSubTitleMedium,
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(
                                top = generalDimens.space_medium,
                                bottom = generalDimens.space_xlarge
                        )
                        .fillMaxWidth()
                        .testTag("personalizeOfferCheckBox")
        ) {
            onOffersToggled()
        }
        Divider()
        PrimaryButton(
                label = stringResource(id = state.buttonTextResId),
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = generalDimens.space_large, bottom = generalDimens.space_demi_xlarge)
                        .testTag("turOnNotificationButton")
        ) {
            onRegisterClicked()
        }
    }
}

@Preview
@Composable
fun EnableNotificationViewPreview() {
    BonvoyTheme {
        Column {
            EnableNotificationViewContent(state = EnableNotificationViewState(), {}, {}, {})
        }
    }
}
