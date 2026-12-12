package com.marriott.mrt.v10.features.common.location

import android.content.Context
import androidx.annotation.IntegerRes
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.openApplicationSettings
import com.marriott.mrt.core.extensions.openLocationServices
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.location.Location
import com.marriott.mrt.v10.core.location.LocationManager
import com.marriott.mrt.v10.core.location.LocationNoPermissions
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.util.CityUtils
import com.marriott.mrt.v10.core.util.CityUtils.Companion.transformChinaCityProperty
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationService @Inject constructor(
        private val locationManager: LocationManager,
        private val preLoadPropertyRepository: PreLoadPropertyRepository,
        private val dateResolver: MRTDateResolver,
        private val searchResultsUtils: SearchResultsUtils,
) {
    private var hasRejectedPermission = false
    private var cityList: List<PreLoadPropertyModel> = emptyList()

    suspend fun getChinaCityList(): List<PreLoadPropertyModel> {
        if (cityList.isNotEmpty()) {
            return cityList
        }

        val countryCodes = listOf(
                CityUtils.CHINA_COUNTRY_CODE,
                CityUtils.HONG_KONG_COUNTRY_CODE,
                CityUtils.MACAO_COUNTRY_CODE,
                CityUtils.TAIWAN_COUNTRY_CODE
        )

        cityList = preLoadPropertyRepository.getCityListByCountryCodes(countryCodes)
                .mapNotNull { filterCityData(it) }
                .distinctBy { it.chinaCityName }
                .sortedBy { it.city }
        return cityList
    }

    private fun filterCityData(propertyModel: PreLoadPropertyModel) =
            if (propertyModel.chinaCityName.isNotEmpty() &&
                propertyModel.openDate?.isNotEmpty() == true &&
                dateResolver.genericDateParse(propertyModel.openDate)?.isInFuture() == false
            ) {
                propertyModel.transformChinaCityProperty()
            } else {
                null
            }


    fun observeRationaleDialogResult(fragment: MarriottBaseComposeFragment<*>, agreeRationale:() -> Unit) =
            fragment.findNavController().getNavigationResult<ActionDialogResult?>(
                    ActionDialogFragment.ACTION_DIALOG_RESULT
            )?.observe(fragment.viewLifecycleOwner) { dialogResult ->
                dialogResult?.let { result ->
                    if (result.positivePressed == true &&
                        searchResultsUtils.isLocationPermissionRequestResult(result.titleRes)
                    ) {
                        // If users clicked the button "Enable Now", show loading dialog
                        agreeRationale()
                    }
                    fragment.findNavController().setNavigationResult(
                            ActionDialogFragment.ACTION_DIALOG_RESULT,
                            null
                    )
                }
            }

    suspend fun requestCurrentLocation(): Location {
        return locationManager.requestCurrentLocation().apply {
            if (this is LocationNoPermissions) {
                hasRejectedPermission = true
            }
        }
    }
    fun needsLocationPermissions() = locationManager.needsLocationPermissions()

    fun showLocationRationaleDialog(
            fragment: MarriottBaseComposeFragment<*>,
            @IntegerRes title: Int,
            @IntegerRes content: Int,
            @IntegerRes buttonDescription: Int
    ) {
        ActionDialogFragmentArgs(
                iconRes = R.drawable.ic_location_10,
                titleRes = title,
                subtitleRes = content,
                buttonRes = buttonDescription,
                brandCode = ""
        ).let {
            fragment.findNavController().navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_components_10,
                    resId = R.id.actionDialogFragment,
                    args = it.toBundle(),
            )
        }
    }
}

 fun Context.displayPermissionError() {
    simpleDialog(
            title = R.string.SEARCH_LOCATION_REQUEST_ACCESS,
            body = R.string.SEARCH_LOCATION_REQUEST_ACCESS_BODY,
            positive = R.string.GO_TO_SETTINGS,
            negative = R.string.GENERAL_DISMISS_BUTTON
    ) {
        if (it == DialogSelection.Positive) {
            // navigate the user to their app settings to grant permission there.
            openApplicationSettings()
        }
    }
}

fun Context.displayLocationDisabledError() {
    simpleDialog(
            title = null,
            body = R.string.SEARCH_LOCATION_SERVICES_DISABLED,
            positive = R.string.GO_TO_SETTINGS,
            negative = R.string.GENERAL_DISMISS_BUTTON
    ) {
        if (it == DialogSelection.Positive) {
            // navigate the user to their location settings to turn on GPS.
            openLocationServices()
        }
    }
}