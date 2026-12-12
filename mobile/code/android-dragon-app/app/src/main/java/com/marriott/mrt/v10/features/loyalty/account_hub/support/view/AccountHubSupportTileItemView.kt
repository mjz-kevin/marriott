package com.marriott.mrt.v10.features.loyalty.account_hub.support.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportTileItem

@Composable
fun AccountHubSupportTileItemView(
        item: AccountHubSupportTileItem,
        onSupportTileItemClicked: (AccountHubSupportTileItem) -> Unit
) {
    AccountHubSupportTileItemViewContent(stringResource(item.tileText), item.bodyPhoneNumber, item.endIcon) {
        onSupportTileItemClicked(item)
    }
}

@Composable
fun AccountHubSupportTileItemViewContent(tileText: String,
                                  bodyPhoneNumber: String? = null,
                                  @DrawableRes endIcon: Int,
                                  onClick: () -> Unit) {
    ListLink(
            header1 = tileText,
            body = if (bodyPhoneNumber.isNullOrBlank()) null else bodyPhoneNumber,
            endImage = { Icon(painterResource(id = endIcon), "", tint = colors.iconDefault) },
            onClick = onClick,
            innerPadding = PaddingValues(vertical = BonvoyTheme.generalDimens.space_large)
    )
}

@Preview
@Composable
fun AccountHubSupportTileItemPreview() {
    BonvoyTheme {
        AccountHubSupportTileItemViewContent(tileText = "Visit Help Center", endIcon = R.drawable.ic_arrow_right_10, onClick = {})
    }
}