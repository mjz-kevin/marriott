package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ModalBottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticButtonDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletMoreBottomSheetItem

@Composable
internal fun WalletMoreBottomSheet(
    processIntent: (WalletDetailIntent) -> Unit,
    onDismiss: () -> Unit,
) {
    @OptIn(ExperimentalMaterial3Api::class)
    ModalBottomSheet(
        title = stringResource(R.string.MORE_POINTS_ACTION_TITLE),
        onDismiss = onDismiss,
    ) {
        WalletMoreContent(
            processIntent = processIntent,
        )
    }
}

@Composable
private fun WalletMoreContent(
    processIntent: (WalletDetailIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = generalDimens.space_large)
            .navigationBarsPadding(),
    ) {
        WalletMoreBottomSheetItem.entries.forEach { item ->
            ButtonItem(
                item = item,
                processIntent = processIntent,
            )
        }
    }
}

@Composable
private fun ButtonItem(
    item: WalletMoreBottomSheetItem,
    processIntent: (WalletDetailIntent) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                processIntent(WalletDetailIntent.OnMoreButtonSheetItemClick(item))
            }
            .padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_large,
            ),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(StaticButtonDimens.size_button_default_icon),
            painter = painterResource(item.iconRes),
            contentDescription = null,
            tint = colors.iconDefault,
        )

        Text(
            text = stringResource(item.textRes),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
        )
    }
}

@MrtPreview
@Composable
private fun WalletMoreBottomSheetPreview() {
    BonvoyTheme {
        WalletMoreContent(
            processIntent = {},
        )
    }
}
