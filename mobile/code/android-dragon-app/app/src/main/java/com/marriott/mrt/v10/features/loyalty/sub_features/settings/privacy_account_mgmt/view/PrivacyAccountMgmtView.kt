package com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view

import android.content.res.Configuration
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model.PrivacyAccountMgmtViewModel

@Composable
fun PrivacyAccountMgmtView(viewModel: PrivacyAccountMgmtViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    PrivacyAccountMgmtViewContent(
            isUsMember = state.isUsMember, isCnMainland = state.isChineseMainland,
            showPrivacyBadge = state.isShowRedDotOnPrivacyCenterItem,
            onUpClicked = { viewModel.onBackClicked() },
            onPrivacyRightsClicked = { viewModel.onClickYourPrivacyRights() },
            onCnDataPrivacySummaryClicked = { viewModel.onClickDataCnPrivacySummary() },
            onDataPrivacyCenterClicked = { viewModel.onClickDataPrivacyCenter() },
            onTermsConditionsClicked = { viewModel.onClickTermsAndConditions() },
            onLicensingClicked = { viewModel.onClickOpenSourceLicensing() },
            onCCPAClicked = { viewModel.onClickCCPA() },
            onCancelDeleteClicked = { viewModel.onClickCancelOrDeleteAccount() },
            onCnPersonalizedRecommendationClicked = { viewModel.onClickCnPersonalizedRecommendation() })
}

@Composable
fun PrivacyAccountMgmtViewContent(
        isUsMember: Boolean,
        isCnMainland: Boolean,
        showPrivacyBadge: Boolean,
        onUpClicked: () -> Unit,
        onPrivacyRightsClicked: () -> Unit,
        onCnDataPrivacySummaryClicked: () -> Unit,
        onDataPrivacyCenterClicked: () -> Unit,
        onTermsConditionsClicked: () -> Unit,
        onLicensingClicked: () -> Unit,
        onCCPAClicked: () -> Unit,
        onCancelDeleteClicked: () -> Unit,
        onCnPersonalizedRecommendationClicked: () -> Unit
) {

    CollapsibleHeaderLayout(
            title = stringResource(R.string.SETTINGS_PAGE_PRIVACY_AND_ACCOUNT_MGMT),
            onLeftIconClicked = onUpClicked,
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .background(colors.contentBackground)
        ) {
            Column(
                    Modifier
                            .fillMaxSize()
                            .background(colors.contentBackground)
                            .padding(horizontal = generalDimens.space_xlarge)
            ) {
                if (isUsMember) {
                    ListLink(
                            header1 = stringResource(R.string.YOUR_PRIVACY_CHOICES),
                            autosizeText = false,
                            header1MaxLines = 2,
                            horizontalDivider = true,
                            onClick = onPrivacyRightsClicked
                    )
                }
                if (isCnMainland) {
                    ListLink(
                            header1 = stringResource(
                                    R.string.SETTINGS_PAGE_ABSTRACT_OF_CHINESE_MAINLAND_PRIVACY_STATEMENT
                            ),
                            autosizeText = false,
                            header1MaxLines = 2,
                            horizontalDivider = true,
                            onClick = onCnDataPrivacySummaryClicked
                    )
                }
                ListLink(
                        header1 = stringResource(R.string.SETTINGS_PAGE_PRIVACY_POLICY),
                        autosizeText = false,
                        header1MaxLines = 2,
                        horizontalDivider = true,
                        showMarker = showPrivacyBadge,
                        onClick = onDataPrivacyCenterClicked
                )
                ListLink(
                        header1 = stringResource(R.string.SETTINGS_PAGE_TERMS_AND_CONDITIONS),
                        autosizeText = false,
                        header1MaxLines = 2,
                        horizontalDivider = true,
                        onClick = onTermsConditionsClicked
                )
                ListLink(
                        header1 = stringResource(R.string.SETTINGS_PAGE_PRIVACY_OPEN_SOURCE),
                        autosizeText = false,
                        header1MaxLines = 2,
                        horizontalDivider = true,
                        onClick = onLicensingClicked
                )
                if (isUsMember) {
                    ListLink(
                            header1 = stringResource(
                                    R.string.JOIN_NOW_CALIFORNIA_NOTICE_FINANCIAL_INCENTIVES
                            ),
                            autosizeText = false,
                            header1MaxLines = 2,
                            horizontalDivider = true,
                            onClick = onCCPAClicked
                    )
                }
                ListLink(
                        header1 = stringResource(
                                R.string.CANCEL_DELETE_ACCOUNT_TITLE
                        ),
                        autosizeText = false,
                        header1MaxLines = 2,
                        horizontalDivider = isCnMainland,
                        onClick = onCancelDeleteClicked
                )
                if (isCnMainland) {
                    ListLink(
                            header1 = stringResource(
                                    R.string.SETTINGS_PERSONALIZED_RECOMMENDATION
                            ),
                            autosizeText = false,
                            header1MaxLines = 2,
                            horizontalDivider = false,
                            onClick = onCnPersonalizedRecommendationClicked
                    )
                }
            }
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PrivacyAccountMgmtViewPreview() {
    BonvoyTheme {
        PrivacyAccountMgmtViewContent(true, true, true, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }

}