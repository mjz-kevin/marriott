package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CustomPrimaryButton
import com.marriott.mrt.bonvoy_components.composables.CustomSecondaryButton
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.RawLoyaltyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.headerBackgroundBrush

@Composable
fun AccountHubSignedOutHeader(
    modifier: Modifier = Modifier,
    processIntent: (MyAccountSignedOutIntent) -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .background(brush = remember(RewardsLevels.BASIC::headerBackgroundBrush))
            .statusBarsPadding()
            .padding(bottom = 48.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_demi_xlarge)
                .padding(horizontal = generalDimens.space_xlarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val defaultColor = colors.defaultTextInverse

            MemberBadge(
                Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_demi_xlarge),
            )

            Text(
                modifier = Modifier.padding(top = generalDimens.space_large),
                text = stringResource(R.string.LOGIN_PAGE_JOIN_MARRIOTT_BONVOY),
                type = Text.Type.SUB_TITLE,
                colorType = Text.ColorType.CUSTOM(defaultColor),
                textSize = Text.Size.X_LARGE,
            )

            Text(
                modifier = Modifier.padding(top = generalDimens.space_medium),
                text = stringResource(R.string.ENJOY_DISCOUNTED_ROOM_RATES_AND_EXCLUSIVE_MEMBERSHIP_BENEFITS),
                type = Text.Type.BODY,
                colorType = Text.ColorType.CUSTOM(defaultColor),
                textSize = Text.Size.MEDIUM,
            )

            Row(
                modifier = Modifier
                    .padding(top = generalDimens.space_demi_xlarge)
                    .fillMaxWidth(),
            ) {
                CustomSecondaryButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.SIGNED_OUT_ACCOUNT_LOGIN_OR_ACTIVATE),
                    type = SecondaryButton.Type.MEDIUM,
                    borderColor = colors.actionBorderInverse,
                    borderWidth = generalDimens.border_width_thin,
                    onClick = {
                        processIntent(MyAccountSignedOutIntent.NavigateToSignIn)
                    },
                )

                Spacer(modifier = Modifier.width(generalDimens.space_medium))

                CustomPrimaryButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.DISCOVER_LOGIN_MESSAGE_REGISTER),
                    type = PrimaryButton.Type.MEDIUM,
                    textColor = RawLoyaltyColors.member_solid,
                    backgroundColor = StaticBonvoyColors.base_20,
                    onClick = {
                        processIntent(MyAccountSignedOutIntent.NavigateToJoin)
                    },
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun AccountHubSignedOutHeaderPreview() {
    BonvoyTheme {
        AccountHubSignedOutHeader(
            processIntent = {},
        )
    }
}
