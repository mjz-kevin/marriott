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
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.Text.ColorType
import com.marriott.mrt.bonvoy_components.composables.Text.Size
import com.marriott.mrt.bonvoy_components.composables.Text.Type
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ConsentType

internal data class ConsentAgreementComposeItem(
    override val consentType: ConsentType,
    @param:StringRes val consentResId: Int,
    val isAgreeAll: Boolean = false,
    override val isChecked: Boolean = false,
    override val showErrorColor: Boolean = false,
) : ConsentCheckBoxComposeItem {

    override fun key(index: Int): Any = consentType.ordinal + consentResId + isAgreeAll.hashCode()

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
                Text(
                    text = consentResId,
                    type = consentAgreementTextType(isAgreeAll = isAgreeAll),
                    textSize = consentAgreementTextSize(isAgreeAll = isAgreeAll),
                    colorType = consentAgreementColorType(
                        consentType = consentType,
                        isAgreeAll = isAgreeAll,
                    ),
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
                            isAgreeAll = isAgreeAll,
                        )
                    )
                },
            )
        }
    }
}

private fun consentAgreementTextType(isAgreeAll: Boolean) =
    if (isAgreeAll) Type.SUB_TITLE else Type.BODY

private fun consentAgreementTextSize(isAgreeAll: Boolean) =
    if (isAgreeAll) Size.SMALL else Size.X_SMALL

private fun consentAgreementColorType(
    consentType: ConsentType,
    isAgreeAll: Boolean,
) = when {
    isAgreeAll -> ColorType.DEFAULT
    consentType == ConsentType.CHINA_CONSENT -> ColorType.ALTERNATE
    else -> ColorType.DEFAULT
}

@MrtPreview
@Composable
private fun ConsentAgreementComposeItemPreview() {
    BonvoyTheme {
        ConsentAgreementComposeItem(
            consentType = ConsentType.CHINA_CONSENT,
            consentResId = R.string.CN_CONSENT_CROSS_BORDER_TERMS_TEXT,
        ).Content {}
    }
}
