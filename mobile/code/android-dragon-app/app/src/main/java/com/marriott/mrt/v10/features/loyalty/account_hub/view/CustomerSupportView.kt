package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun CustomerSupportView(customerSupportNo: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .clickable(onClick = onClick)
            .padding(bottom = generalDimens.space_medium)
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge, vertical = generalDimens.space_medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(width = 40.dp, height = 45.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_customer_support_10),
                contentDescription = null,
                modifier = Modifier
                    .size(generalDimens.space_demi_xlarge)
                    .align(alignment = Alignment.TopStart),
                tint = BonvoyTheme.colors.iconDefault
            )
        }

        Column(Modifier.weight(1f)) {
            Text(
                text = R.string.ACCOUNT_HUB_QUICK_CUSTOMER_SUPPORT,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                colorType = Text.ColorType.DEFAULT,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(generalDimens.space_small))

            Text(
                text = customerSupportNo,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(Modifier.size(width = 40.dp, height = 45.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right_10),
                contentDescription = null,
                modifier = Modifier
                    .size(generalDimens.space_demi_xlarge)
                    .align(alignment = Alignment.TopEnd),
                tint = BonvoyTheme.colors.iconDefault
            )
        }
    }
}

@MrtPreview
@Composable
private fun CustomerSupportPreview() {
    BonvoyTheme {
        Column {
            CustomerSupportView(customerSupportNo = "400 111 222") {}
        }
    }
}
