package com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view

import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model.ViewTermsWebViewState
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model.ViewTermsWebViewViewModel

@Composable
fun ViewTermsWebViewDialogView(viewModel: ViewTermsWebViewViewModel, frameLayoutId: Int) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    ViewTermsWebViewDialogViewContent(state = state, frameLayoutId = frameLayoutId, onAgreeClicked = viewModel::onAgreeClicked)
}

@Composable
fun ViewTermsWebViewDialogViewContent(state: ViewTermsWebViewState, frameLayoutId: Int, onAgreeClicked: () -> Unit) {
    Column(Modifier.background(colors.contentBackground)) {
        AndroidView(
                modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                factory = { context ->
                    FrameLayout(context).apply {
                        id = frameLayoutId
                    }
                }
        )
        if (state.showButton) {
            Divider()
            PrimaryButton(
                    label = stringResource(id = R.string.I_AGREE),
                    modifier = Modifier
                            .padding(horizontal = generalDimens.space_xlarge, vertical = generalDimens.space_demi_xlarge)
            ) {
                onAgreeClicked()
            }
        }
    }
}