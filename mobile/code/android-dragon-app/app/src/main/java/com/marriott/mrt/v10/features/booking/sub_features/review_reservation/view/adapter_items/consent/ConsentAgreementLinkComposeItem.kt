package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ConsentType

internal data class ConsentAgreementLinkComposeItem(
    override val consentType: ConsentType,
    @param:StringRes val consentResId: Int,
    val linkList: List<ConsentHyperlink> = emptyList(),
    override val isChecked: Boolean = false,
    override val showErrorColor: Boolean = false,
) : ConsentCheckBoxComposeItem {

    override fun key(index: Int): Any = consentType.ordinal + consentResId + linkList.hashCode()

    @Composable
    override fun Content(processIntent: (ReviewReservationConsentIntent) -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = 2.dp,
                ),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = generalDimens.space_small),
            ) {
                ConsentHyperlinkText(
                    contentResId = consentResId,
                    linkList = linkList,
                    onLinkClicked = { url ->
                        processIntent(ReviewReservationConsentIntent.OnConsentUrlClicked(url))
                    },
                )
            }

            ConsentAgreementCheckbox(
                isChecked = isChecked,
                showsError = showsCheckboxError,
                onClick = {
                    processIntent(
                        ReviewReservationConsentIntent.OnConsentChecked(
                            consentKey = key(index = 0),
                            isChecked = !isChecked,
                        )
                    )
                },
            )
        }
    }
}

@MrtPreview
@Composable
private fun ConsentAgreementLinkComposeItemPreview() {
    BonvoyTheme {
        ConsentAgreementLinkComposeItem(
            consentType = ConsentType.CHINA_CONSENT,
            consentResId = R.string.CN_CONSENT_DATA_USAGE_TERMS_TEXT,
            linkList = listOf(
                ConsentHyperlink(
                    linkTextResId = R.string.CN_CONSENT_TERMS_OF_USE_TEXT,
                    linkUrl = "https://example.com/terms",
                ),
            ),
        ).Content {}
    }
}
