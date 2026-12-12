package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationIntentLambda

internal data class PaymentInformationTileItem(
    val id: String,
    @param:DrawableRes val typeIconResId: Int,
    val cardType: String,
    val cardNumber: String,
    val cardLabel: String?,
    val isPreferred: Boolean = false,
    val isExpired: Boolean = false,
    val expireDate: String? = null,
    val expiringDate: String? = null,
) : PaymentInformationItem {

    override fun key(index: Int): Any = id

    @Composable
    override fun Content(processIntent: PaymentInformationIntentLambda) {
        PaymentInformationItemViewContent(
            id = id,
            typeIconResId = typeIconResId,
            cardType = cardType,
            cardNumber = cardNumber,
            cardLabel = cardLabel,
            isPreferred = isPreferred,
            isExpired = isExpired,
            expireDate = expireDate,
            expiringDate = expiringDate,
            processIntent = processIntent,
        )
    }
}

@Composable
private fun PaymentInformationItemViewContent(
    id: String,
    @DrawableRes typeIconResId: Int,
    cardType: String,
    cardNumber: String,
    cardLabel: String?,
    isPreferred: Boolean = false,
    isExpired: Boolean = false,
    expireDate: String? = null, // only show when card not expired + not expiring
    expiringDate: String? = null, // only use when card is expiring
    processIntent: PaymentInformationIntentLambda,
) {
    Box(
        Modifier
            .background(colors.contentBackground)
            .fillMaxWidth()
            .clickable {
                processIntent(PaymentInformationIntent.OnCardClick(id))
            }
            .padding(bottom = generalDimens.space_large),
    ) {
        Row {
            Image(
                painter = painterResource(id = typeIconResId),
                contentDescription = cardType,
                modifier = Modifier
                    .padding(top = generalDimens.space_large)
                    .testTag("cardTypeImage"),
            )
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = generalDimens.space_medium),
            ) {
                Row {
                    Text(
                        text = cardNumber,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        modifier = Modifier
                            .padding(top = 14.dp)
                            .weight(1f)
                            .testTag("cardNumber"),
                    )
                    if (isPreferred) {
                        Text(
                            text = stringResource(id = R.string.MANAGE_PAYMENT_PREFERRED_CARD_TITLE),
                            type = Text.Type.LABEL,
                            textSize = Text.Size.X_SMALL,
                            modifier = Modifier
                                .padding(top = generalDimens.space_large)
                                .testTag("primaryCardLabel"),
                        )
                    }
                }

                cardLabel?.let {
                    Text(
                        text = cardLabel,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        modifier = Modifier
                            .padding(top = generalDimens.space_small)
                            .testTag("cardTypeLabel"),
                    )
                }
                expireDate?.let {
                    Text(
                        text = expireDate,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        modifier = Modifier
                            .padding(top = generalDimens.space_medium)
                            .testTag("expireDate"),
                    )
                }
                expiringDate?.let { expDate ->
                    PaymentInformationExpiringDateWarning(expDate = expDate)
                }
                if (isExpired) {
                    PaymentInformationExpiredWarning()
                }
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow_10),
                contentDescription = "",
                modifier = Modifier.padding(top = generalDimens.space_demi_large),
                tint = colors.iconDefault,
            )
        }
    }
}

@Composable
private fun PaymentInformationExpiringDateWarning(expDate: String) {
    Row(Modifier.padding(top = generalDimens.space_medium)) {
        Icon(
            painter = painterResource(R.drawable.ic_alert),
            contentDescription = null,
            modifier = Modifier
                .padding(end = 4.dp)
                .size(16.dp)
                .testTag("expireWarningIcon"),
            tint = colors.errorText,
        )
        Text(
            text = stringResource(
                id = R.string.CREDIT_CARD_WARNING_CARD_EXPIRING,
                expDate,
            ),
            type = Text.Type.ERROR,
            textSize = Text.Size.X_SMALL,
            modifier = Modifier.testTag("cardExpireSoonWarningWithDate"),
        )
    }
}

@Composable
private fun PaymentInformationExpiredWarning() {
    Text(
        text = stringResource(id = R.string.CREDIT_CARD_ERROR_CARD_EXPIRED),
        type = Text.Type.ERROR,
        textSize = Text.Size.X_SMALL,
        modifier = Modifier.padding(top = generalDimens.space_medium),
    )
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PaymentInformationItemViewPreview() {
    BonvoyTheme {
        Column {
            PaymentInformationItemViewContent(
                id = "1",
                typeIconResId = R.drawable.ic_card_art_visa_10,
                cardType = "Visa",
                cardNumber = "****** 1234",
                cardLabel = "Personal",
                isPreferred = true,
                expireDate = "12/26",
                processIntent = {},
            )
            PaymentInformationItemViewContent(
                id = "2",
                typeIconResId = R.drawable.ic_card_art_visa_10,
                cardType = "Visa",
                cardNumber = "****** 5678",
                cardLabel = "Work",
                expiringDate = "12/24",
                processIntent = {},
            )
            PaymentInformationItemViewContent(
                id = "3",
                typeIconResId = R.drawable.ic_card_art_visa_10,
                cardType = "Visa",
                cardNumber = "****** 9101",
                cardLabel = "Secret",
                isExpired = true,
                processIntent = {},
            )
        }
    }
}
