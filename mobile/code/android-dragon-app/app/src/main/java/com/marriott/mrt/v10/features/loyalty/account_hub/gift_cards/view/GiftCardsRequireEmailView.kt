package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.dashedRoundBorder
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun GiftCardsRequireEmailView(
    onSetupEmailClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .background(color = colors.contentBackground)
            .padding(top = generalDimens.space_large)
            .padding(horizontal = generalDimens.space_xlarge)
            .dashedRoundBorder(dashColor = colors.borderDefault)
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_xlarge, bottom = generalDimens.space_large)
            .padding(horizontal = generalDimens.space_large),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            modifier = Modifier.wrapContentSize(),
            painter = painterResource(R.drawable.ic_mail_10),
            contentDescription = null,
            tint = colors.iconDefault,
        )
        Spacer(Modifier.height(generalDimens.space_large))

        Text(
            text = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_REQUIRE_EMAIL_TITLE),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
        Spacer(Modifier.height(generalDimens.space_medium))

        Text(
            text = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_REQUIRE_EMAIL_MESSAGE),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            maxLines = 3
        )
        Spacer(Modifier.height(generalDimens.space_large))

        PrimaryButton(
            type = PrimaryButton.Type.SMALL,
            label = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_SETUP_EMAIL),
            modifier = Modifier
        ) {
            onSetupEmailClick()
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardsRequireEmailPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            GiftCardsRequireEmailView {}
        }
    }
}
