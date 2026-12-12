package com.marriott.mrt.v10.features.loyalty.account_hub.support.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun AccountHubSupportSubHeaderTileItemView(tileText: String) {
    Text(text = tileText, type = Text.Type.OVERLINE, textSize = Text.Size.MEDIUM)
}

@Preview
@Composable
fun AccountHubSupportSubHeaderTileItemPreview() {
    BonvoyTheme {
        AccountHubSupportSubHeaderTileItemView("Additional Information")
    }
}