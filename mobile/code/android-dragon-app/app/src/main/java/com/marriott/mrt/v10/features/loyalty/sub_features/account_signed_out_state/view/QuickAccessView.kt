package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.SignedOutQuickAccessItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.initQuickAccessItems

private const val BUTTON_SIZE = 76

@Composable
fun QuickAccessView(
    items: List<SignedOutQuickAccessItem>,
    processIntent: (MyAccountSignedOutIntent) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
    ) {
        items(items) {
            QuickAccessItemView(
                item = it,
                processIntent = processIntent,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun QuickAccessItemView(
    item: SignedOutQuickAccessItem,
    processIntent: (MyAccountSignedOutIntent) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(BUTTON_SIZE.dp),
    ) {
        Card(
            modifier = Modifier
                .padding(bottom = generalDimens.space_medium)
                .size(BUTTON_SIZE.dp),
            type = Card.Type.TYPE_5,
            onClick = {
                processIntent(MyAccountSignedOutIntent.OnQuickAccessItemClicked(item.type))
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("quickAccessViewButton"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(item.iconRes),
                    contentDescription = null,
                    tint = colors.defaultText,
                )
            }
        }
        Text(
            text = item.title,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@MrtPreview
@Composable
private fun QuickAccessViewPreview() {
    BonvoyTheme {
        QuickAccessView(
            items = initQuickAccessItems(),
            processIntent = {},
        )
    }
}
