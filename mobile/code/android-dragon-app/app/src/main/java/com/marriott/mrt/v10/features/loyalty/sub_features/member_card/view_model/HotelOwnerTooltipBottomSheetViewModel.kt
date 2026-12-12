package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AccountScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HotelOwnerTooltipBottomSheetViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
) : MarriottBaseViewModel<HotelOwnerTooltipViewState, HotelOwnerTooltipEvents>() {

    init {
        viewModelScope.launch {

            val userRewardsModelState = userRepository.rewards.observeUser()
                    .addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_USER_REWARDS)
                    .filterSuccessfulValues()

            userRewardsModelState
                    .first()
                    .currentLevelType.getOrDefault()
                    .let {
                        updateState {
                            copy(
                                    bodyText = when {
                                        RewardLevelTypes.isAmbassador(it) -> contentResolver.getString(
                                                R.string.HOTEL_OWNER_BENEFITS_MESSAGE_BODY_AMBASSADOR_TITANIUM,
                                                contentResolver.getString(
                                                        R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
                                                )
                                        )

                                        RewardLevelTypes.isTitanium(it) -> contentResolver.getString(
                                                R.string.HOTEL_OWNER_BENEFITS_MESSAGE_BODY_AMBASSADOR_TITANIUM,
                                                contentResolver.getString(
                                                        R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
                                                )
                                        )

                                        else -> contentResolver.getString(R.string.HOTEL_OWNER_BENEFITS_MESSAGE_BODY)
                                    }
                            )
                        }
                    }
        }
    }

    override fun buildInitialState(): HotelOwnerTooltipViewState = HotelOwnerTooltipViewState()

    fun onClickCrossIcon() {
        sendEvent(HotelOwnerTooltipEvents.DismissHotelOwnerTooltipBottomSheet)
    }
}
