package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.BenefitsInfo
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem

@Composable
fun BenefitsTileView(
        benefitsInfo: BenefitsInfo,
        onBenefitsCardClicked: (AccountHubBenefitsTileItem) -> Unit,
        onViewMoreClicked: () -> Unit
) {
    Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
        Row(
                Modifier.padding(
                        vertical = BonvoyTheme.generalDimens.space_demi_xlarge,
                        horizontal = BonvoyTheme.generalDimens.space_xlarge
                )
        ) {
            Text(benefitsInfo.title, Text.Type.SUB_TITLE, Text.Size.LARGE)
            Spacer(Modifier.weight(1f))
            TextButton(
                    stringResource(R.string.VIEW_MORE_TITLE),
                    rightIcon = R.drawable.ic_forward_arrow_10,
                    modifier = Modifier.padding(start = BonvoyTheme.generalDimens.space_small)
            ) {
                onViewMoreClicked()
            }
        }
        AccountHubBenefitsSection(benefitsInfo.accountHubBenefitsTiles) {
            onBenefitsCardClicked(it)
        }
    }
}

@Preview
@Composable
private fun BenefitsTileViewPreview() {
    BonvoyTheme {
        BenefitsTileView(
                benefitsInfo = BenefitsInfo(
                        "Ambassador Elite Benefits",
                        listOf(
                                AccountHubBenefitsTileItem(
                                        R.drawable.ic_alert, "Some Benefit", null, "",
                                        "Some Tooltip", "Click", "", false,
                                        "Silver", emptyList()
                                ),
                                AccountHubBenefitsTileItem(
                                        R.drawable.ic_alert, "Some Other Benefit", null, "",
                                        "Some Other Tooltip", "Click", "", false,
                                        "Silver", emptyList()
                                )
                        )
                ), {}, {}
        )
    }
}