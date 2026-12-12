package com.marriott.mrt.v10.features.booking.sub_features.offer_details_terms.view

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
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.ui.common.views.AnnotatedText
import com.marriott.mrt.v10.features.booking.sub_features.offer_details_terms.view_model.OfferDetailsTermsState
import com.marriott.mrt.v10.features.booking.sub_features.offer_details_terms.view_model.OfferDetailsTermsViewModel

@Composable
fun OfferDetailsTermsView(viewModel: OfferDetailsTermsViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    OfferDetailsTermsViewContent(state = state, onCloseClick = viewModel::onBackClicked)
}

@Composable
fun OfferDetailsTermsViewContent(state: OfferDetailsTermsState, onCloseClick: () -> Unit) {
    BottomSheet(
            title = stringResource(id = R.string.OFFER_DETAILS_SCREEN_TERMS_AND_CONDITIONS_HEADING),
            onDismiss = onCloseClick
    ) {
        state.terms?.let {
            AnnotatedText(
                    html = state.terms,
                    style = R.style.Text_Body_Medium,
                    modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(generalDimens.space_xlarge)
            )
        }
    }
}

@Preview
@Composable
fun OfferDetailsTermsViewPreview() {
    BonvoyTheme {
        Column {
            OfferDetailsTermsViewContent(state = OfferDetailsTermsState(), {})
        }
    }
}