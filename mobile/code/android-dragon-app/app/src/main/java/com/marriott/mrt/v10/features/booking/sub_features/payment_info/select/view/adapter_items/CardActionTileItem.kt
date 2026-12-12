package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntentLambda

internal class CardActionTileItem : SelectPaymentInfoItem {

    @Composable
    override fun Content(processIntent: SelectPaymentInfoIntentLambda) {
        Card(
            type = Card.Type.TYPE_2,
            onClick = { processIntent(SelectPaymentInfoIntent.OnAddCardClick) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = generalDimens.space_demi_xlarge,
                ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_button_plus_10),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colorResource(id = R.color.icon_default)),
                    modifier = Modifier.padding(20.dp),
                )
                Text(
                    text = stringResource(id = R.string.MANAGE_PAYMENT_ADD_ANOTHER_CARD_TITLE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                )
            }
        }
    }
}
