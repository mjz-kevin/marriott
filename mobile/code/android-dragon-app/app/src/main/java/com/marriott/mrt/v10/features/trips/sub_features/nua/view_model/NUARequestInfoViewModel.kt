package com.marriott.mrt.v10.features.trips.sub_features.nua.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NUARequestInfoViewModel @Inject constructor(
        private val featureFlagRepository: FeatureFlagRepository
) :
        MarriottBaseViewModel<NUARequestInfoState, NUARequestFlowEvent>() {

    override fun buildInitialState() = NUARequestInfoState()

    init {
        viewModelScope.launch {
            val isNUAFiveDayWindowEnabled: Boolean = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW
            )
            updateState {
                    copy(
                            header = R.string.NUA_ABOUT_HEADER,
                            bodyOne = if (isNUAFiveDayWindowEnabled) R.string.NUA_ABOUT_BODY_ONE_FIVE_DAYS else R.string.NUA_ABOUT_BODY_ONE,
                            bodyTwo = if (isNUAFiveDayWindowEnabled) R.string.NUA_ABOUT_BODY_TWO_FIVE_DAYS else R.string.NUA_ABOUT_BODY_TWO,
                            bodyThree = R.string.NUA_ABOUT_FOOTER
                    )
            }
        }
    }

    /**
     * Back pressed selected from UI
     */
    fun onBackPressed() {
        sendEvent(NUARequestFlowEvent.BackPressed)
    }
}
