package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrand
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view.adapter_items.CustomBrandInfoFeatureItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomBrandInfoViewModel @Inject constructor(
        val configRepository: ConfigRepository,
        val analytics: CustomBrandAnalytics
) : MarriottBaseViewModel<CustomBrandInfoState, CustomBrandInfoEvents>(analytics) {

    override fun buildInitialState() = CustomBrandInfoState()

    // used for analytics tracking to send brand and underlying page name
    private var pageName: String? = null
    private var brandName: String? = null

    /**
     * Dismiss this bottom sheet dialogue
     */
    fun onDismiss() {
        sendEvent(CustomBrandInfoEvents.Dismiss)
    }

    /**
     * Navigate to hotel details
     */
    fun onViewPropertyDetails() {
        analytics.trackPropertyDetailsAction(
                brand = brandName.orEmpty(),
                parentPageName = pageName.orEmpty()
        )

        sendEvent(CustomBrandInfoEvents.NavigateToHotelDetails)
    }

    fun initializeCustomBrandInfo(brandCode: String, page: String, showButton: Boolean) = viewModelScope.launch {
        pageName = page

        val config = configRepository.config().first()
        CustomBrand.getBrandFromCode(brandCode, config)?.let { customBrand ->
            brandName = customBrand.brandName
            analytics.trackState(brand = customBrand.brandName, parentPageName = pageName.orEmpty())

            updateState {
                copy(
                        headerTextResource = customBrand.brandInfo.infoSheetHeaderTextRes,
                        subheaderTextResource = customBrand.brandInfo.infoSheetSubheaderTextRes,
                        brandFeatureItems = customBrand.brandInfo.features.map { customBrandFeature ->
                            CustomBrandInfoFeatureItem(
                                    iconResource = customBrandFeature.iconRes,
                                    textResource = customBrandFeature.textDescriptionRes,
                                    brandCode = brandCode
                            )
                        },
                        isButtonVisible = showButton,
                )
            }
        }
    }
}
