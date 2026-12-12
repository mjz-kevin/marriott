package com.marriott.mrt.v10.features.booking.sub_features.traveling_with_pets_info.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TravelingWithPetsInfoViewModel @Inject constructor(
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<TravelingWithPetsInfoState, TravelingWithPetsInfoEvents>() {

    override fun buildInitialState() = TravelingWithPetsInfoState()

    fun onBackClicked() {
        sendEvent(TravelingWithPetsInfoEvents.NavigateBack)
    }

    fun onVisitOurSiteClicked() {
        viewModelScope.launch {
            val configModel = configRepository.config().first()
            val url = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_PET_POLICY_MARRIOTT_URL,
                    contentResolver = contentResolver
            )
            sendEvent(TravelingWithPetsInfoEvents.NavigateToWebView(url))
        }
    }

}
