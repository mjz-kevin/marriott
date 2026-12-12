package com.marriott.mrt.v10.features.wishlist.sub_feature.wishlist_signed_out_state_dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun WishlistPromptView(viewModel: WishListPromptViewModel) {
    WishlistPromptViewContent(
            onCloseClick = viewModel::onCloseClicked,
            onJoinClick = viewModel::onJoinMarriottClicked,
            onSignInClick = viewModel::onSignInButtonClicked
    )
}

@Composable
fun WishlistPromptViewContent(
        onCloseClick: () -> Unit, onJoinClick: () -> Unit, onSignInClick: () -> Unit
) {
    BottomSheet(onDismiss = onCloseClick) {
        Column(
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(bottom = generalDimens.space_demi_xlarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                        generalDimens.space_large
                )
        ) {
            Text(
                    text = stringResource(id = R.string.SAVE_TO_THIS_PROPERTY),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.X_LARGE,
                    modifier = Modifier.testTag("bottomSheetTitle")
            )
            Text(
                    text = stringResource(id = R.string.SIGNED_OUT_UPDATE_WISHLIST_SUBTITLE),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 13.dp)
                            .testTag("bottomSheetSubTitle")

            )
            PrimaryButton(
                    label = stringResource(id = R.string.LOGIN_PAGE_JOIN_MARRIOTT_BONVOY),
                    modifier = Modifier.padding(vertical = generalDimens.space_medium)
                            .testTag("joinMarriottButton")
            ) {
                onJoinClick()
            }
            TextButton(
                    label = stringResource(id = R.string.SIGN_IN_HEADER_TEXT),
                    rightIcon = R.drawable.ic_forward_arrow_10,
                    modifier = Modifier.testTag("signInButton")
            ) {
                onSignInClick()
            }
        }
    }
}

@Preview
@Composable
fun WishlistPromptViewPreview() {
    BonvoyTheme {
        Column {
            WishlistPromptViewContent({}, {}, {})
        }
    }
}