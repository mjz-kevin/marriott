package com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.Switch
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel.SecurityHubViewModel

@Composable
fun SecurityHubView(
        viewModel: SecurityHubViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    SecurityHubViewContent(
            mfaEnabled = state.isMFAEnabled,
            showMfa = state.showMFASwitch,
            touchIdEnabled = state.touchIdEnabled,
            showTouchId = state.isBiometricEnabled,
            onBackClicked = { viewModel.onClickBack() },
            onEnhancedSecurityToggled = { on -> viewModel.onEnableSecurityCheckedChanged(on) },
            onTouchIdToggled = { on -> viewModel.onTouchIdCheckedChanged(on) }
    )
}

@Composable
fun SecurityHubViewContent(
        mfaEnabled: Boolean,
        showMfa: Boolean,
        touchIdEnabled: Boolean,
        showTouchId: Boolean,
        onBackClicked: () -> Unit,
        onEnhancedSecurityToggled: (Boolean) -> Unit,
        onTouchIdToggled: (Boolean) -> Unit
) {
    val context = LocalContext.current
    CollapsibleHeaderLayout(
            title = context.getString(R.string.SECURITY_LABEL),
            onLeftIconClicked = onBackClicked
    ) {

        Column(
                Modifier
                        .background(colors.contentBackground)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 32.dp)
        ) {
            Column(
                    Modifier
                            .fillMaxSize()
                            .background(colors.contentBackground)
            ) {
                // TODO - If this view is used for global, add back in password change option
                if (showMfa) {
                    ListLink(
                            header1 = context.getString(R.string.ENHANCED_SECURITY_TITLE),
                            body = context.getString(R.string.SECURITY_PREFERENCES_SUBTITLE_LABEL),
                            bodyStyle = BonvoyTheme.textStyles.textBodySmall.copy(
                                    color = colors.defaultText
                            ),
                            autosizeText = false,
                            innerPadding = PaddingValues(top = generalDimens.space_demi_large),
                            horizontalDivider = true,
                            endImage = {
                                Switch(
                                        checked = mfaEnabled,
                                        onCheckedChange = onEnhancedSecurityToggled,
                                        modifier = Modifier.testTag("enhancedSwitch")

                                )
                            },
                            onClick = { onEnhancedSecurityToggled(mfaEnabled) }
                    )
                }
                if (showTouchId) {
                    ListLink(
                            header1 = context.getString(R.string.ENABLE_BIOMETRICS),
                            autosizeText = false,
                            endImage = {
                                Switch(
                                        checked = touchIdEnabled,
                                        onCheckedChange = onTouchIdToggled,
                                        modifier = Modifier.testTag("biometricsSwitch")
                                )
                            },
                            onClick = { onTouchIdToggled(touchIdEnabled) }
                    )
                }
            }
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SecurityHubViewContentPreview() {
    BonvoyTheme {
        SecurityHubViewContent(true, true,false, true, {}, {}, {})
    }
}