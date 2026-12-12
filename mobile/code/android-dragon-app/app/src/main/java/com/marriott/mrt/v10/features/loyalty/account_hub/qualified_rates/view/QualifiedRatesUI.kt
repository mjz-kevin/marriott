package com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.layouts.CollapsableHeaderScreen
import com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model.QualifiedRatesIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model.QualifiedRatesState

class QualifiedRatesUI : BaseComposeUI<QualifiedRatesState, QualifiedRatesIntent>() {

    @Composable
    override fun BuildUI(
        state: QualifiedRatesState,
        processIntent: (QualifiedRatesIntent) -> Unit
    ) {
        CollapsableHeaderScreen(
            title = stringResource(R.string.QRV_PAGE_TITLE),
            onNavigationClick = { processIntent(QualifiedRatesIntent.NavigateBack) },
            leftIconNavigationResource = R.drawable.ic_arrow_back_10,
            leftNavigationContentDescriptionResource = R.string.BACK_ADA,
            showDivider = false,
            content = { paddingValues ->
                QualifiedRatesScreen(
                    rateDetails = state.qualifiedRates,
                    paddingValues = paddingValues,
                    processIntent = processIntent
                )
            }
        )
    }
}
