package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class GiftCardRedemptionViewModel @Inject constructor(
    @Named(SharedPreferenceConstants.GiftCardPrefs.NAME) private val giftCardPrefs: SharedPreferences,
    private val userRepository: UserRepository
) : MarriottBaseComposeViewModel<GiftCardRedemptionState, GiftCardRedemptionEvent, GiftCardRedemptionIntent>() {

    override fun buildInitialState() = GiftCardRedemptionState()

    override fun processIntent(intent: GiftCardRedemptionIntent) {
        when (intent) {
            is GiftCardRedemptionIntent.OnContinueClick -> {
                saveDontShowAgainPreference()
                sendEvent(GiftCardRedemptionEvent.OnContinueClicked)
            }

            is GiftCardRedemptionIntent.OnDontShowAgainToggled -> {
                updateState {
                    copy(dontShowAgain = intent.checked)
                }
            }
        }
    }

    private fun saveDontShowAgainPreference() {
        if (!currentState.dontShowAgain) return

        viewModelScope.launch {
            userRepository.currentCustomerId()?.let { customerId ->
                giftCardPrefs.edit {
                    putBoolean(
                        SharedPreferenceConstants.GiftCardPrefs.Keys.getRedemptionDontShowAgainKey(customerId),
                        true
                    )
                }
            }
        }
    }
}
