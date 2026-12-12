package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.Text.Size
import com.marriott.mrt.bonvoy_components.composables.Text.Type
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ConsentType

data class ConsentBodyComposeItem(
    override val consentType: ConsentType,
    @param:StringRes val description: Int? = null,
) : ConsentItem {

    override fun key(index: Int): Any = consentType.ordinal + (description ?: 0)

    @Composable
    override fun Content(processIntent: (ReviewReservationConsentIntent) -> Unit) {
        description?.let { descriptionRes ->
            Text(
                text = descriptionRes,
                type = Type.BODY,
                textSize = Size.X_SMALL,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(
                        top = generalDimens.space_large,
                        bottom = generalDimens.space_medium,
                    ),
            )
        }
    }
}

@MrtPreview
@Composable
private fun ConsentBodyComposeItemPreview() {
    BonvoyTheme {
        ConsentBodyComposeItem(
            consentType = ConsentType.CHINA_CONSENT,
            description = R.string.CN_CONSENT_REQUIRED_RESERVATION_TEXT,
        ).Content {}
    }
}
