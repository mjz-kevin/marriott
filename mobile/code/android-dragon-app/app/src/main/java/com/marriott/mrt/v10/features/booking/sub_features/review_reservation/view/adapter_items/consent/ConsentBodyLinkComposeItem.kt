package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ConsentType

internal data class ConsentBodyLinkComposeItem(
    override val consentType: ConsentType,
    @param:StringRes val consentResId: Int,
    val linkList: List<ConsentHyperlink> = emptyList(),
) : ConsentItem {

    override fun key(index: Int): Any = consentType.ordinal + consentResId

    @Composable
    override fun Content(processIntent: (ReviewReservationConsentIntent) -> Unit) {
        ConsentHyperlinkText(
            contentResId = consentResId,
            linkList = linkList,
            onLinkClicked = { url ->
                processIntent(ReviewReservationConsentIntent.OnConsentUrlClicked(url))
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(top = generalDimens.space_large),
        )
    }
}

@MrtPreview
@Composable
private fun ConsentBodyLinkComposeItemPreview() {
    BonvoyTheme {
        ConsentBodyLinkComposeItem(
            consentType = ConsentType.CHINA_CONSENT,
            consentResId = R.string.CN_CONSENT_DATA_USAGE_TERMS_TEXT,
            linkList = emptyList(),
        ).Content {}
    }
}
