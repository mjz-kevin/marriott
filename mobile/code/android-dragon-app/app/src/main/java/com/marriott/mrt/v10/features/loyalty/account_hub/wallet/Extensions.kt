package com.marriott.mrt.v10.features.loyalty.account_hub.wallet

import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItemStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun List<UserPaymentMethodModel>.toWalletRewardsItemStatus(): WalletRewardsItemStatus? {
    val expiringCount = count(UserPaymentMethodModel::isExpiring)
    return if (expiringCount > 0) {
        WalletRewardsItemStatus.ExpiringSoon(expiringCount)
    } else {
        null
    }
}

fun Triple<Boolean, Int, Int>?.mapToWalletRewardsItem() =
    if (this == null) {
        WalletRewardsItem()
    } else {
        val (newAwards, expiringAwards, currentAwards) = this

        WalletRewardsItem(
            total = currentAwards.toString(),
            status = when {
                newAwards -> WalletRewardsItemStatus.New
                expiringAwards > 0 -> WalletRewardsItemStatus.ExpiringSoon(expiringAwards)
                else -> null
            },
        )
    }

/**
 * Orders gift cards for the wallet carousel:
 * - Promotional cards (with an expiration date) are listed soonest-expiring first.
 * - General cards (without an expiration date) are listed newest-added first.
 *
 * Promotional cards appear before general cards. Wallet add order follows the API list
 * position: a lower index means the card was added more recently.
 */
fun List<GiftCardModel>.sortedForWalletCarousel(
    dateResolver: MRTDateResolver,
): List<GiftCardModel> {
    val (promotionalCards, generalCards) = partition { !it.certificateExpirationDate.isNullOrBlank() }

    return promotionalCards.sortedWith(
        compareBy<GiftCardModel> {
            dateResolver.genericDateParse(it.certificateExpirationDate.orEmpty())?.time ?: Long.MAX_VALUE
        }
            .thenBy(this::indexOf),
    ) + generalCards.sortedBy(this::indexOf)
}

fun Flow<Pair<List<GiftCardModel>, Int>>.mapToWalletRewardsItemFlow(
    dateResolver: MRTDateResolver,
) = map { (giftCards, newGiftCardsCount) ->
    val status = if (newGiftCardsCount > 0) {
        WalletRewardsItemStatus.New
    } else {
        val expiringCount = giftCards.count {
            it.isExpiringSoon(dateResolver)
        }

        if (expiringCount > 0) {
            WalletRewardsItemStatus.ExpiringSoon(expiringCount)
        } else {
            null
        }
    }

    WalletRewardsItem(
        total = giftCards.size.toString(),
        status = status,
    )
}
