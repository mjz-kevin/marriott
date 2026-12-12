package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ConsentType

data class ConsentDividerComposeItem(
    override val consentType: ConsentType,
) : ConsentItem {

    override fun key(index: Int): Any = consentType.ordinal + "divider".hashCode()

    @Composable
    override fun Content(processIntent: (ReviewReservationConsentIntent) -> Unit) {
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = 10.dp,
                ),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )
    }
}

@MrtPreview
@Composable
private fun ConsentDividerComposeItemPreview() {
    BonvoyTheme {
        ConsentDividerComposeItem(
            consentType = ConsentType.CHINA_CONSENT,
        ).Content {}
    }
}
