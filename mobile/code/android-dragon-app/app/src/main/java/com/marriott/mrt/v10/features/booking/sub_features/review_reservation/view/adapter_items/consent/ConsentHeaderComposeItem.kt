package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.Text.ColorType
import com.marriott.mrt.bonvoy_components.composables.Text.Size
import com.marriott.mrt.bonvoy_components.composables.Text.Type
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ConsentType

data class ConsentHeaderComposeItem(
    @param:StringRes val requiredConsentsTitle: Int,
    override val consentType: ConsentType,
) : ConsentItem {

    override fun key(index: Int): Any = requiredConsentsTitle

    @Composable
    override fun Content(processIntent: (ReviewReservationConsentIntent) -> Unit) {
        Text(
            text = requiredConsentsTitle,
            type = Type.BODY,
            textSize = Size.X_SMALL,
            colorType = ColorType.ALTERNATE,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(
                    top = generalDimens.space_large,
                    bottom = 10.dp,
                ),
        )
    }
}

@MrtPreview
@Composable
private fun ConsentHeaderComposeItemPreview() {
    BonvoyTheme {
        ConsentHeaderComposeItem(
            requiredConsentsTitle = R.string.CN_REQUIRED_CONSENTS_TITLE,
            consentType = ConsentType.CHINA_CONSENT,
        ).Content {}
    }
}
