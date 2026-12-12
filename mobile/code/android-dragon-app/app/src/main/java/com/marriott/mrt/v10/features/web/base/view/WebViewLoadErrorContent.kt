package com.marriott.mrt.v10.features.web.base.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun WebViewLoadErrorContent(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.background(BonvoyTheme.colors.baseBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.WEBVIEW_LOAD_FAILED_HINT),
            type = Text.Type.BODY,
            textSize = Text.Size.MEDIUM,
        )
        PrimaryButton(
            modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
            label = stringResource(R.string.WEBVIEW_RETRY),
            type = PrimaryButton.Type.SMALL,
            inverse = true,
            onClick = onRetryClick,
        )
    }
}
