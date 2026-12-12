package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils.getYear
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annaul_elite_program.view_model.AnnualEliteProgramAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.AnnualEliteProgramRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class AnnualEliteProgramViewModel @Inject constructor(
        private val mrtContentResolver: MRTContentResolver,
        private val userRepository: UserRepository,
        private val annualEliteProgramAnalytics: AnnualEliteProgramAnalytics,
        private val annualEliteProgramRepository: AnnualEliteProgramRepository,
        private val configRepository: ConfigRepository,
) : MarriottBaseViewModel<AnnualEliteProgramState, AnnualEliteProgramEvent>(annualEliteProgramAnalytics) {

    private var learnMoreUrl: String = ""
    lateinit var creditCardsUrl: String

    override fun buildInitialState(): AnnualEliteProgramState = AnnualEliteProgramState()

    init {
        viewModelScope.launch {
            userRepository.rewards.observeUser().filterTerminalValues().first().let {
                updateState {
                    copy(
                            backgroundDrawable = RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(
                                    it.value()?.currentLevelType
                                            ?: RewardLevelTypes.LevelType.BASIC_MGD_MEMBER
                            ),
                            title = String.format(
                                    mrtContentResolver.getString(
                                            R.string.ANNUAL_ELITE_PROGRAM_HEADER_TITLE,
                                            getNextYear().toString()
                                    )
                            ),
                            description = String.format(
                                    mrtContentResolver.getString(
                                            R.string.ANNUAL_ELITE_PROGRAM_HEADER_DESCRIPTION,
                                            Calendar.getInstance().getYear().toString(),
                                            getNextYear().toString()
                                    )
                            ),
                    )
                }
            }

            onConfigFetch(configRepository.config().first())
        }
    }

    fun storeCurrentDateToSharedPrefs() {
        annualEliteProgramRepository.setLastSeenAnnualEliteProgramNudgeTime()
    }

    fun onCloseClicked() {
        sendEvent(AnnualEliteProgramEvent.DismissDialog)
    }

    fun onPromotionsAndOffersClicked() {
        annualEliteProgramAnalytics.trackPromotionClick()
        sendEvent(AnnualEliteProgramEvent.PromotionAndOffersClicked)
    }

    fun onCreditCardClicked() {
        annualEliteProgramAnalytics.trackCreditCardClick()
        sendEvent(AnnualEliteProgramEvent.CreditCardClicked(creditCardsUrl))
    }

    fun onLearnMoreClicked() {
        annualEliteProgramAnalytics.trackFAQClick()
        sendEvent(AnnualEliteProgramEvent.LearnMoreClicked(learnMoreUrl))
    }

    private fun getNextYear(): Int {
        return LocalDateTime.now().year.plus(1)
    }

    private fun onConfigFetch(model: ConfigModel) {
        learnMoreUrl = model.getGenericMobileNativeAppLink(
                key = ConfigModelKeys.KEY_NIGHTS_DETAIL_BEAR_WITH_US_MESSAGING_LEARN_MORE_URL,
                contentResolver = mrtContentResolver
        )
        creditCardsUrl = model.creditCardsUrl
    }
}
