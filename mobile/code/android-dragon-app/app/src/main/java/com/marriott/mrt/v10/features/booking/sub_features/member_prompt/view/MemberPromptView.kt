package com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model.MemberPromptState
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model.MemberPromptViewModel

@Composable
fun MemberPromptView(viewModel: MemberPromptViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    MemberPromptViewContent(
        state = state,
        onCloseClick = viewModel::onCloseClicked,
        onJoinClick = viewModel::onJoinMarriottClicked,
        onSignInClick = viewModel::onSignInButtonClicked
    )
}

@Composable
fun MemberPromptViewContent(
    state: MemberPromptState,
    onCloseClick: () -> Unit,
    onJoinClick: () -> Unit,
    onSignInClick: () -> Unit
) {
    BottomSheet(onDismiss = onCloseClick, modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = state.title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.X_LARGE,
                modifier = Modifier.testTag("bottomSheetTitle")
            )

            Text(
                text = state.body,
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(vertical = generalDimens.space_large)
                    .testTag("bottomSheetSubTitle")
            )
        }

        if (state.isQrvMemberRate) {
            MemberPromptFooter(
                stringResource(id = R.string.SIGN_IN_HEADER_TEXT),
                stringResource(id = R.string.LOGIN_PAGE_JOIN_MARRIOTT_BONVOY),
                onSignInClick,
                onJoinClick
            )
        } else {
            MemberPromptFooter(
                stringResource(id = R.string.LOGIN_PAGE_JOIN_MARRIOTT_BONVOY),
                stringResource(id = R.string.SIGN_IN_HEADER_TEXT),
                onJoinClick,
                onSignInClick
            )
        }
    }
}

@Composable
private fun MemberPromptFooter(
    primaryText: String,
    tertiaryText: String,
    onPrimaryClick: () -> Unit,
    onTextClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(bottom = generalDimens.space_demi_xlarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Divider(height = 1.dp)
        PrimaryButton(
            label = primaryText,
            modifier = Modifier
                .padding(top = generalDimens.card_margin_default)
                .padding(horizontal = generalDimens.app_margin)
                .testTag("joinMarriottButton")
        ) {
            onPrimaryClick()
        }
        TextButton(
            label = tertiaryText,
            rightIcon = R.drawable.ic_forward_arrow_10,
            modifier = Modifier
                .padding(top = generalDimens.space_medium)
                .padding(horizontal = generalDimens.app_margin)
                .testTag("signInButton")
        ) {
            onTextClick()
        }
    }
}

@Preview(locale = "zh")
@Composable
private fun MemberPromptViewPreview() {
    BonvoyTheme {
        Column(
            Modifier
                .padding(10.dp)
                .background(colors.baseBackground)
        ) {
            MemberPromptViewContent(
                MemberPromptState(
                    "Member Exclusive Rate",
                    "This special rate is only available to eligible Marriott Bonvoy members."
                ), {}, {}, {})
        }
    }
}