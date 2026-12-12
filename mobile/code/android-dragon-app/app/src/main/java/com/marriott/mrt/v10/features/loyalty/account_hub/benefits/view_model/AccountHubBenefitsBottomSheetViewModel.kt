package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountHubBenefitsBottomSheetViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<AccountHubBenefitsBottomSheetState, AccountHubBenefitBottomSheetViewEvent>() {

    override fun buildInitialState() = AccountHubBenefitsBottomSheetState()

    fun updatePartnerBenefitDetails(benefitItem: AccountHubBenefitsTileItem) {
        val dialogTitle = getTitle(benefitItem)
        updateState {
            copy(
                    title = dialogTitle,
                    item = benefitItem
            )
        }
    }

    fun onCloseClicked() {
        sendEvent(AccountHubBenefitBottomSheetViewEvent.DismissBottomSheet)
    }

    fun onCtaClicked() {
        currentState.item?.ctaLink?.let {
            sendEvent(AccountHubBenefitBottomSheetViewEvent.OnCtaClicked(it))
        }
    }

    fun processIntent(intent: AccountHubBenefitBottomSheetViewIntent) {
        when (intent) {
            is AccountHubBenefitBottomSheetViewIntent.LoadingIntent -> {
                viewModelScope.launch {
                    updateState {
                        copy(
                            isCtaLoading = intent.isLoading
                        )
                    }
                }
            }
        }
    }

    /**
     * Returns the title to display for the bottom sheet.
     *
     * By default, the title is the value from [benefit.title].
     *
     * For specific benefits, the title is changed due
     * to the benefit having additional details to show.
     * These benefits are filtered by the value from [benefit.subTitle].
     *
     * @param benefit the benefit
     * @return the title to display
     */
    fun getTitle(benefit: AccountHubBenefitsTileItem) =
        when (benefit.subTitle) {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_BONUS_POINTS) -> {
                contentResolver.getString(R.string.BENEFITS_BONUS_POINTS_TIER_TITLE)
            }

            contentResolver.getString(R.string.BENEFITS_FULLTEXT_EMIRATES) -> {
                contentResolver.getString(R.string.BENEFITS_TITLE_EMIRATES)
            }

            contentResolver.getString(R.string.BENEFITS_FULLTEXT_ROOM_UPGRADE) -> {
                contentResolver.getString(R.string.BENEFITS_ROOM_UPGRADE_TIER_TITLE)
            }

            contentResolver.getString(R.string.BENEFITS_FULLTEXT_WELCOME_GIFT) -> {
                contentResolver.getString(R.string.BENEFITS_WELCOME_GIFT_TIER_TITLE)
            }

            contentResolver.getString(R.string.BENEFITS_FULLTEXT_HERTZ_PRESIDENTS_CIRCLE),
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_HERTZ_FAST_TRACK),
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_HERTZ_FIVE_STAR) -> {
                contentResolver.getString(R.string.BENEFITS_HERTZ_TIER_TITLE)
            }

            contentResolver.getString(R.string.BENEFITS_FULLTEXT_ANNUAL_CHOICE_BENEFIT) -> {
                contentResolver.getString(
                        R.string.BENEFITS_ANNUAL_CHOICE_BENEFIT_TIER_TITLE
                )
            }

            else -> benefit.title
        }
}
