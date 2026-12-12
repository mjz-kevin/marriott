package com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import javax.inject.Inject

@HiltViewModel
class PetPolicyInfoViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val propertyRepository: PropertyRepository,
        private val configRepository: ConfigRepository
) : MarriottBaseViewModel<PetPolicyInfoViewState, PetPolicyInfoEvents>() {

    private var propertyCode: String? = null

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    override fun buildInitialState(): PetPolicyInfoViewState = PetPolicyInfoViewState(
            petPolicies = emptyList()
    )

    fun initializedPetInfo(propertyCode: String) {
        if (this.propertyCode == null) {
            this.propertyCode = propertyCode

            viewModelScope.launch {
                val propertyPolicyLoadingState = propertyRepository.getPolicyInformation(propertyCode)
                        .observeProperty().filterTerminalValues().first()
                propertyPolicyLoadingState.value()?.let { model ->
                    val list = mutableListOf<BookingFeatureBulletTileItem>()

                    model.petsPolicyDescription?.orNull()?.let {
                        list.add(
                                BookingFeatureBulletTileItem(it)
                        )
                    }

                    model.petsPolicyRefundableFee?.let {
                        val string = contentResolver.getString(R.string.PET_POLICY_REFUNDABLE_FEE, decimalFormatter.format(it))
                        list.add(
                                BookingFeatureBulletTileItem(string)
                        )
                    }

                    model.petsPolicyNonRefundableFee?.let {
                        val string = contentResolver.getString(R.string.PET_POLICY_NON_REFUNDABLE_FEE, decimalFormatter.format(it))
                        list.add(
                                BookingFeatureBulletTileItem(string)
                        )
                    }

                    model.petsPolicyNumberAllowed?.let {
                        val string = contentResolver.getString(R.string.PET_POLICY_NUMBER_ALLOWED, it.toString())
                        list.add(
                                BookingFeatureBulletTileItem(string)
                        )
                    }

                    model.petsPolicyAdditionalFee?.let {
                        val string = contentResolver.getString(R.string.PET_POLICY_ADDITIONAL_PET_FEE, decimalFormatter.format(it))
                        list.add(
                                BookingFeatureBulletTileItem(string)
                        )
                    }

                    model.petsPolicyMaxWeight?.let {
                        val string = contentResolver.getString(R.string.PET_POLICY_MAX_WEIGHT, it.toString())
                        list.add(
                                BookingFeatureBulletTileItem(string)
                        )
                    }

                    updateState {
                        copy(petPolicies = list, isPetPolicyLoaded = true)
                    }

                } ?: sendEvent(PetPolicyInfoEvents.DisplayErrorMessage)
            }
        }
    }

    fun onCloseButtonClicked() = sendEvent(PetPolicyInfoEvents.NavigateBackEvent)

    fun onServiceAnimalTextClick() {
        viewModelScope.launch {
            val url = configRepository.config().first().mobileNativeAppLinks[ConfigModelKeys.KEY_PET_POLICY_URL]
            url?.let {
                sendEvent(PetPolicyInfoEvents.NavigateToWebView(it))
            }
        }
    }
}
