package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardStatus
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.CurrencyUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import java.util.Locale

fun List<GiftCardModel>.mapToGiftCardItem(
    mrtDateResolver: MRTDateResolver,
) = map { it.mapToGiftCardItem(mrtDateResolver) }

fun GiftCardModel.mapToGiftCardItem(
    mrtDateResolver: MRTDateResolver,
) = GiftCardItem(
    cardKey = cardKey,
    status = mapStatus(mrtDateResolver),
    balance = formatBalance(
        certificateBalance = certificateBalance,
        cardCurrencyCode = cardCurrency,
    ),
    currency = cardCurrency,
    expirationDate = formatDate(
        expirationDate = certificateExpirationDate,
        mrtDateResolver = mrtDateResolver,
    ),
    serialNumber = serialNumber
)

fun formatDate(
    expirationDate: String?,
    mrtDateResolver: MRTDateResolver,
): String? {
    expirationDate ?: return null

    return mrtDateResolver.changeDateStringFormat(
        inputDateString = expirationDate,
        inputFormatResolver = R.string.API_DEFAULT_FORMAT,
        outputFormatResolver = R.string.GROUP_BOOKING_DATE_WITH_YEAR_WITHOUT_WEEKDAY
    )
}

private fun formatBalance(
    certificateBalance: Double?,
    cardCurrencyCode: String?,
): String? {
    certificateBalance ?: return null

    val formattedBalance = String.format(Locale.US, "%.2f", certificateBalance)
    val currencySymbol = CurrencyUtils.getCurrencySymbol(cardCurrencyCode)

    return "$currencySymbol$formattedBalance"
}

fun GiftCardModel.mapStatus(dateResolver: MRTDateResolver) =
    when {
        isGiftCardReportedAsLost() -> GiftCardItemStatus.ReportedLost
        isGiftCardLocked() -> GiftCardItemStatus.Locked
        cardStatus == GiftCardStatus.EXPIRED -> GiftCardItemStatus.Expired
        cardStatus == GiftCardStatus.ACTIVE ->
            when {
                isGiftCardAlreadyExpired() -> GiftCardItemStatus.Expired
                certificateBalance?.isGreaterThan(0.0) != true -> GiftCardItemStatus.NoBalance
                isExpiringSoon(dateResolver) -> GiftCardItemStatus.ExpiringSoon
                else -> GiftCardItemStatus.Available
            }

        else -> GiftCardItemStatus.Unknown
    }
