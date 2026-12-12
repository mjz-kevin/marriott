package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model.MarketingPushNotificationNudgeState
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model.MarketingPushNotificationNudgeViewModel

@Composable
fun MarketingPushNotificationNudgeView(viewModel: MarketingPushNotificationNudgeViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    MarketingPushNotificationNudgeViewContent(
            state = state, onCloseClick = viewModel::onCloseClicked,
            onRegisterClick = viewModel::registerToPushNotification
    )
}

@Composable
fun MarketingPushNotificationNudgeViewContent(
        state: MarketingPushNotificationNudgeState, onCloseClick: () -> Unit,
        onRegisterClick: () -> Unit
) {
    BottomSheet(onDismiss = onCloseClick) {
        Column(
                Modifier.padding(horizontal = generalDimens.space_xlarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
        ) {
            Image(
                    painter = painterResource(id = R.drawable.ic_promotion_nudge_10),
                    contentDescription = null,
                    modifier = Modifier
                            .size(112.dp, 100.dp)
            )
            Text(
                    text = stringResource(id = R.string.PROMOTION_NUDGE_TITLE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.X_LARGE,
                    textAlign = TextAlign.Center
            )
            Text(
                    text = stringResource(id = R.string.PROMOTION_NUDGE_DESCRIPTION),
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center
            )
            PrimaryButton(
                    label = stringResource(id = R.string.PROMOTION_NUDGE_ALLOW_NOTIFICATION),
                    loadingText = stringResource(id = R.string.PROMOTION_NUDGE_ALLOW_NOTIFICATION),
                    isLoading = state.isAllowNotificationButtonLoading,
                    modifier = Modifier.padding(top = generalDimens.space_large, bottom = generalDimens.space_demi_xlarge)
            ) {
                onRegisterClick()
            }
        }
    }
}

@Preview
@Composable
fun MarketingPushNotificationNudgeViewPreview() {
    BonvoyTheme {
        Column {
            MarketingPushNotificationNudgeViewContent(
                    state = MarketingPushNotificationNudgeState(), {}, {})
        }
    }
}