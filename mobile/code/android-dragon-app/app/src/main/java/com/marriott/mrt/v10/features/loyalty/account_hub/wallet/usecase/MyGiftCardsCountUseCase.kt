package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase

import android.content.SharedPreferences
import androidx.core.content.edit
import com.marriott.mrt.core.extensions.getIntFlow
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.giftcards.observeGiftCards
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase.GetGiftCardsUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.utils.GiftCardsUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class MyGiftCardsCountUseCase @Inject constructor(
    getGiftCardsUseCase: GetGiftCardsUseCase,
    authManager: AuthManager,
    @param:Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
    private val sharedPrefs: SharedPreferences,
) {

    private val getGiftCardsUseCaseFlow = getGiftCardsUseCase()

    private val giftCardsFlow =
        @OptIn(ExperimentalCoroutinesApi::class)
        getGiftCardsUseCaseFlow
            .flatMapLatest(MRTCustomerModelState<GiftCardsModel>::observeGiftCards)
            .filterSuccessfulValues()
            .map { GiftCardsUtils.getAvailableGiftCardsExcludingStoredValueAndCancelledCards(it.giftCards) }

    private val sharedPrefsKeyFlow = authManager.customerIdFlow
        .filter(String::isNotBlank)
        .map(SharedPreferenceConstants.LoyaltyPrefs.Keys::getGiftCardsCountDepositKey)

    private val sharedPrefsCountFlow =
        @OptIn(ExperimentalCoroutinesApi::class)
        sharedPrefsKeyFlow.flatMapLatest {
            sharedPrefs.getIntFlow(it, 0)
        }

    private val combinedFlow =
        combine(
            giftCardsFlow,
            sharedPrefsCountFlow,
        ) { giftCards, sharedPrefsCount ->
            giftCards to (giftCards.size - sharedPrefsCount)
        }

    operator fun invoke() = combinedFlow

    suspend fun markGiftCardsAsSeen() {
        val giftCards = giftCardsFlow.firstOrNull() ?: return
        val key = sharedPrefsKeyFlow.firstOrNull() ?: return

        sharedPrefs.edit {
            putInt(key, giftCards.size)
        }
    }

    suspend fun forceUpdate() {
        getGiftCardsUseCaseFlow.firstOrNull()?.forceUpdate()
    }
}
