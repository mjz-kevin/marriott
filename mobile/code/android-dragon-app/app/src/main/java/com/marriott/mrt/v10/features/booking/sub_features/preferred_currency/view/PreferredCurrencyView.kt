package com.marriott.mrt.v10.features.booking.sub_features.preferred_currency.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.preferred_currency.view_model.PreferredCurrencyViewModel

@Composable
fun PreferredCurrencyView(viewModel: PreferredCurrencyViewModel) {
    PreferredCurrencyViewContent(onCloseClicked = viewModel::onCloseButtonClicked)
}

@Composable
fun PreferredCurrencyViewContent(onCloseClicked: () -> Unit) {
    BottomSheet(
            title = stringResource(id = R.string.SUMMARY_CHARGES_PREFERRED_CURRENCY),
            onDismiss = onCloseClicked
    ) {
        Text(
                text = stringResource(id = R.string.SUMMARY_CHARGES_PREFERRED_CURRENCY_TOOLTIP),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Start,
                modifier = Modifier
                        .padding(
                                top = generalDimens.space_demi_xlarge,
                                bottom = generalDimens.space_xlarge
                        )
                        .padding(horizontal = generalDimens.space_xlarge)
                        .fillMaxWidth()

        )
    }
}

@Preview
@Composable
fun PreferredCurrencyViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            PreferredCurrencyViewContent({})
        }
    }
}