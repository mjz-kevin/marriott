package com.marriott.mrt.v10.features.loyalty.account_hub.support.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun AmbassadorConciergeEmptyHubTileItemView() {
    Card(type = Card.Type.TYPE_2) {
        Column(Modifier.background(colors.contentBackground).padding(generalDimens.space_large)) {
            Text(R.string.AMBASSADOR_CONCIERGE_HEADER_BODY, type = Text.Type.SUB_TITLE, textSize = Text.Size.MEDIUM,
                 modifier = Modifier.testTag("personalAmbassadorTitle")
            )
            Text(R.string.AMBASSADOR_SERVICE_NOT_AVAILABLE_ERROR_BODY, modifier = Modifier.padding(top = generalDimens.space_medium)
                    .testTag("serviceErrorMessage"), type = Text.Type.BODY, textSize = Text.Size.SMALL)
        }
    }
}

@Preview
@Composable
fun AmbassadorConciergeEmptyHubTileItemPreview() {
    BonvoyTheme {
        AmbassadorConciergeEmptyHubTileItemView()
    }
}