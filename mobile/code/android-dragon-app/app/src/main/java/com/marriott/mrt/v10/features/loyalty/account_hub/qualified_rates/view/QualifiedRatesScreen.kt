package com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model.QualifiedRateData
import com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model.QualifiedRatesIntent
import com.marriott.mrt.v10.features.loyalty.common.ui.LoyaltyListItem

@Composable
internal fun QualifiedRatesScreen(
    rateDetails: List<QualifiedRateData>,
    paddingValues: PaddingValues,
    processIntent: (QualifiedRatesIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colors.contentBackground)
            .padding(
                top = paddingValues.calculateTopPadding(),
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge
            )
            .verticalScroll(
                enabled = true,
                state = rememberScrollState()
            ),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        QrvSubtitle()

        Spacer(modifier = Modifier.height(generalDimens.space_medium))

        rateDetails.forEachIndexed { index, rateDetail ->
            LoyaltyListItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                header = null,
                title = rateDetail.rateName,
                subtitle = if (rateDetail.manageRateConfigKey != null) {
                    { QualifiedRateValidationSubtitle() }
                } else {
                    null
                },
                startIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_qrv_badge_10),
                        tint = colors.iconDefault,
                        contentDescription = null
                    )
                },
                endIcon = null,
                isDividerVisible = index != rateDetails.size - 1,
                onClick = if (rateDetail.manageRateConfigKey != null) {
                    {
                        processIntent(
                            QualifiedRatesIntent.NavigateToWeb(rateDetail.manageRateConfigKey)
                        )
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Composable
private fun QrvSubtitle() {
    Text(
        modifier = Modifier
            .wrapContentHeight()
            .fillMaxWidth(),
        text = stringResource(R.string.QRV_PAGE_SUBTITLE),
        style = textStyles.textBodyMedium,
        textAlign = TextAlign.Start
    )
}

@Composable
private fun QualifiedRateValidationSubtitle() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Text(
            text = stringResource(R.string.QRV_MANAGE),
            style = textStyles.textButtonSmall
        )
        Spacer(modifier = Modifier.size(generalDimens.space_small))
        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward_10),
            contentDescription = null,
            modifier = Modifier.size(generalDimens.space_large),
            tint = colors.iconDefault
        )
    }
}

@Preview
@Composable
private fun Preview() {
    BonvoyTheme {
        QualifiedRatesScreen(
            rateDetails = listOf(
                QualifiedRateData(
                    "Explore Friends Rate",
                    ""
                ),
                QualifiedRateData(
                    "Explore More Rate",
                    ""
                ),
                QualifiedRateData(
                    "Explore Rate",
                    ""
                )
            ),
            paddingValues = PaddingValues()
        ) {}
    }
}

@Preview(uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun DarkModePreview() {
    BonvoyTheme {
        QualifiedRatesScreen(
            rateDetails = listOf(
                QualifiedRateData(
                    "Explore Friends Rate",
                    null
                ),
                QualifiedRateData(
                    "Explore More Rate",
                    null
                ),
                QualifiedRateData(
                    "Explore Rate",
                    null
                ),
                QualifiedRateData(
                    "Corporate",
                    ""
                )
            ),
            paddingValues = PaddingValues()
        ) {}
    }
}
