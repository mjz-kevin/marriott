package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ConsentType

data class ConsentUrlComposeItem(
    override val consentType: ConsentType,
    @param:StringRes val label: Int? = null,
    val url: String? = null,
    val isTermsSubScreen: Boolean = false,
) : ConsentItem {

    override fun key(index: Int): Any = consentType.ordinal + (label ?: 0) + (url?.hashCode() ?: 0)

    @Composable
    override fun Content(processIntent: (ReviewReservationConsentIntent) -> Unit) {
        label?.let { labelRes ->
            ListLink(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(
                        top = generalDimens.space_medium,
                        bottom = generalDimens.space_small,
                    ),
                type = ListLink.Type.SMALL,
                header1 = stringResource(labelRes),
                autosizeText = false,
                onClick = {
                    processIntent(
                        ReviewReservationConsentIntent.OnConsentUrlClicked(
                            url = url,
                            isTermsSubScreen = isTermsSubScreen,
                        )
                    )
                },
            )
        }
    }
}

@MrtPreview
@Composable
private fun ConsentUrlComposeItemPreview() {
    BonvoyTheme {
        ConsentUrlComposeItem(
            consentType = ConsentType.CHINA_CONSENT,
            label = R.string.CN_CONSENT_TERMS_OF_USE_TEXT,
            url = "https://example.com/terms",
        ).Content {}
    }
}
