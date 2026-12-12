package com.marriott.mrt.bonvoy_components.composables

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.RequestToCancelAndDeleteAccountViewModel

@Composable
fun RequestToCancelAndDeleteAccountView(
        viewModel: RequestToCancelAndDeleteAccountViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    RequestToCancelAndDeleteAccountViewContent(
            helpCenterTitle = state.helpCenterTitle
                    ?: R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
            helpCenterEndImage = state.helpCenterEndImageIcon ?: R.drawable.ic_call_10,
            onBackClicked = { viewModel.onBackClicked() },
            onCancelClicked = { viewModel.onCancelAccountClicked() },
            onDeleteClicked = { viewModel.onDeleteAccountClicked() },
            onHelpCenterClicked = { viewModel.onVisitHelpCenterClicked() })
}

@Composable
fun RequestToCancelAndDeleteAccountViewContent(
        @StringRes helpCenterTitle: Int, @DrawableRes helpCenterEndImage: Int,
        onBackClicked: () -> Unit, onCancelClicked: () -> Unit, onDeleteClicked: () -> Unit, onHelpCenterClicked: () -> Unit
) {
    val context = LocalContext.current
    CollapsibleHeaderLayout(
            title = context.getString(R.string.CANCEL_DELETE_ACCOUNT_TITLE),
            onLeftIconClicked = onBackClicked) {

        Column(
                Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .background(colors.baseBackground)
        ) {
            Column(
                    Modifier.fillMaxSize()
                            .background(colors.contentBackground)
                            .padding(horizontal = 32.dp)
            ) {
                ListLink(
                        header1 = context.getString(R.string.CANCEL_ACCOUNT_TITLE),
                        body = context.getString(R.string.CANCEL_ACCOUNT_SUBTITLE),
                        bodyStyle = BonvoyTheme.textStyles.textBodySmall.copy(
                                color = colors.defaultText
                        ),
                        autosizeText = false,
                        horizontalDivider = true,
                        onClick = onCancelClicked
                )
                ListLink(
                        modifier = Modifier.padding(bottom = 16.dp),
                        header1 = context.getString(R.string.DELETE_ACCOUNT_TITLE),
                        body = context.getString(R.string.DELETE_ACCOUNT_SUBTITLE),
                        bodyStyle = BonvoyTheme.textStyles.textBodySmall.copy(
                                color = colors.defaultText
                        ),
                        autosizeText = false,
                        onClick = onDeleteClicked
                )
            }
            Column(Modifier.padding(start = 32.dp, end = 32.dp, top = 20.dp)) {
                Text(
                        modifier = Modifier.padding(top = 24.dp)
                        .testTag("additionalSupportTitle"),
                text = context.getString(R.string.ADDITIONAL_SUPPORT_TITLE)
                                .uppercase(),
                        type = Text.Type.OVERLINE, textSize = Text.Size.MEDIUM
                )
                ListLink(type = ListLink.Type.LARGE,
                         header1 = context.getString(helpCenterTitle),
                         horizontalDivider = true,
                         endImage = {
                             Image(
                                     painterResource(helpCenterEndImage), null,
                                     colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
                             )
                         },
                         onClick = onHelpCenterClicked
                )
            }
        }
    }
}

@Preview
@Composable
fun RequestToCancelAndDeleteAccountScreenPreview() {
    BonvoyTheme {
        RequestToCancelAndDeleteAccountViewContent(R.string.VISIT_HELP_CENTER_TEXT, R.drawable.ic_call_10, {}, {}, {}, {})
    }
}