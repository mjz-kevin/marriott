package com.marriott.mrt.v10.features.booking.sub_features.dining_details.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.core.util.LengthUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.ImageViewTileItem
import com.marriott.mrt.v10.features.booking.sub_features.dining_details.adapter.AmenityDetailsTileActions
import com.marriott.mrt.v10.features.booking.sub_features.dining_details.adapter.AmenityDetailsTileItem
import com.marriott.mrt.v10.features.booking.sub_features.dining_details.adapter.OperationHoursTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.DiningActions
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.HotelDiningAnalytics
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.model.property.PropertyDining
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.fullAddress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class DiningDetailsViewModel @Inject constructor(
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val hotelDiningAnalytics: HotelDiningAnalytics
) : MarriottBaseViewModel<DiningDetailsState, DiningDetailsEvents>(hotelDiningAnalytics), AmenityDetailsTileActions {

    private var diningInfo = PropertyDining()
    private var propertyInfo: PropertyInfoModel? = null

    companion object {
        private const val NEW_LINE_DOUBLE = "\n\n"
    }

    override fun buildInitialState(): DiningDetailsState = DiningDetailsState()

    fun initializeDiningDetails(originPageName: String?) {
        hotelDiningAnalytics.trackStateDiningDetails(originPageName)
        viewModelScope.launch {
            val enabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.SHOW_ON_PROPERTY_RESTAURANT_SHARE)
            updateState {
                copy(showOnPropertyRestaurantShare = enabled)
            }
        }
    }

    override fun onAmenityActionClicked(@StringRes title: Int) {
        when (title) {
            R.string.CALL_RESTAURANT_LABEL -> {
                diningInfo.phones.firstOrNull()?.let { phoneNumber ->
                    hotelDiningAnalytics.trackDiningAction(DiningActions.CALL_RESTAURANT)
                    sendEvent(DiningDetailsEvents.NavigateToDialer(phoneNumber))
                }
            }

            R.string.RESTAURANT_VISIT_WEBSITE -> {
                diningInfo.url?.let { url ->
                    hotelDiningAnalytics.trackDiningAction(DiningActions.VISIT_WEBSITE)
                    sendEvent(DiningDetailsEvents.NavigateToWebView(url))
                }
            }

            R.string.STAY_MOBILE_DINING_MAKE_RESERVATION -> {
                diningInfo.reservationURL?.let { reservationURL ->
                    hotelDiningAnalytics.trackDiningAction(DiningActions.MAKE_RESERVATION)
                    sendEvent(DiningDetailsEvents.NavigateToWebView(reservationURL))
                }
            }
        }
    }

    fun getPropertyAmenityInformation(propertyId: String, diningId: String) = viewModelScope.launch {
        val propertyInfoDeferred = async {
            propertyRepository.getPropertyInformation(propertyCode = propertyId)
                    .observeProperty().filterTerminalValues().first().value()
        }

        val diningInfoDeferred = async {
            propertyRepository.getDining(propertyId)
                    .observeProperty()
                    .filterTerminalValues().first().value()
        }

        val propertyInfoModel = propertyInfoDeferred.await()

        val diningInfoModel = diningInfoDeferred.await()?.diningList
                ?.firstOrNull { it.diningId == diningId }

        if (diningInfoModel != null && propertyInfoModel != null) {
            propertyInfo = propertyInfoModel
            diningInfo = diningInfoModel
            buildDiningDetail()
        } else {
            sendEvent(DiningDetailsEvents.DisplayErrorMessage)
        }
    }

    fun onBackClicked() = sendEvent(DiningDetailsEvents.NavigateBack)

    fun onShareClicked() = viewModelScope.launch {
        val title = diningInfo.name.orEmpty()
        val diningDeeplink = ActionableSharingUtils.diningDetailsDeeplink(
                propertyCode = propertyInfo?.propertyCode.orEmpty(),
                diningId = diningInfo.diningId.orEmpty(),
                title = title,
                contentDescription = diningInfo.name.orEmpty(),
                contentImageUrl = diningInfo.images.firstOrNull()?.imageUrl.orEmpty(),
                isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
                )
        )

        if (!diningDeeplink.isNullOrEmpty()) {
            val restaurantInfo = contentResolver.getString(
                    R.string.DINING_SHARE_TEXT_BODY,
                    propertyInfo?.propertyName.orEmpty(),
                    diningInfo.addressCity.orEmpty(),
                    diningInfo.addressStateProvince.orEmpty()
            )

            val address = diningInfo.fullAddress().getOrDefault(propertyInfo?.fullAddress())
            val content = listOfNotNull(restaurantInfo, address, diningDeeplink).joinToString(NEW_LINE_DOUBLE)

            sendEvent(
                    DiningDetailsEvents.ShareDiningDetails(
                            title = title,
                            content = content,
                            pageName = hotelDiningAnalytics.pageName()
                    )
            )
        } else {
            sendEvent(DiningDetailsEvents.DisplayErrorMessage)
        }
        hotelDiningAnalytics.trackDiningAction(DiningActions.SHARE_RESTAURANT)
    }

    private fun buildDiningDetail() {
        val brandCode = propertyInfo?.brandCode ?: return
        val buttonRes = when {
            diningInfo.reservationURL?.isNotBlank() == true -> R.string.STAY_MOBILE_DINING_MAKE_RESERVATION
            diningInfo.url?.isNotBlank() == true -> R.string.RESTAURANT_VISIT_WEBSITE
            diningInfo.phones.isNotEmpty() -> R.string.CALL_RESTAURANT_LABEL
            else -> null
        }

        val restaurantImages = diningInfo.images
        val imageTiles = if (restaurantImages.isEmpty()) {
            listOf(
                    ImageViewTileItem(
                            imageURL = null,
                            contentDescription = contentResolver.getString(R.string.PLACE_HOLDER_DINING_IMAGE_ADA),
                            imageRes = diningInfo.defaultImage
                    )
            )
        } else {
            restaurantImages.map { image ->
                ImageViewTileItem(imageURL = image.imageUrl, contentDescription = image.caption)
            }
        }

        val detailTile = buildDiningDetailTile(brandCode, buttonRes)

        updateState {
            copy(
                    title = diningInfo.name.getOrDefault(),
                    buttonRes = buttonRes,
                    galleryTiles = imageTiles,
                    detailTiles = listOf(detailTile)
            )
        }
    }

    private fun buildDiningDetailTile(brandCode: String, @StringRes buttonRes: Int?): AmenityDetailsTileItem {
        val phoneTextRes = if (diningInfo.phones.isNotEmpty() && buttonRes != R.string.CALL_RESTAURANT_LABEL) {
            R.string.CALL_RESTAURANT_LABEL
        } else {
            null
        }

        val websiteTextRes = if (diningInfo.url?.isNotBlank() == true && buttonRes != R.string.RESTAURANT_VISIT_WEBSITE) {
            R.string.RESTAURANT_VISIT_WEBSITE
        } else {
            null
        }

        val reservationTextRes = if (diningInfo.reservationURL?.isNotBlank() == true && buttonRes != R.string.STAY_MOBILE_DINING_MAKE_RESERVATION) {
            R.string.STAY_MOBILE_DINING_MAKE_RESERVATION
        } else {
            null
        }

        return AmenityDetailsTileItem(
                title = diningInfo.name.getOrDefault(),
                subtitle = buildSubtitle(),
                description = diningInfo.description,
                brandCode = brandCode,
                phoneTextRes = phoneTextRes,
                websiteTextRes = websiteTextRes,
                reservationTextRes = reservationTextRes,
                operationHours = buildOperationHours(),
                action = this@DiningDetailsViewModel
        )
    }

    private fun buildOperationHours(): List<OperationHoursTileItem> {
        var currentHours: List<Pair<Long, Long>>? = null
        val currentDays = mutableListOf<DayOfWeek>()
        val opTiles = mutableListOf<OperationHoursTileItem>()
        if (diningInfo.operationSchedules.isEmpty()) {
            return opTiles
        }
        val operationHours = diningInfo.operationSchedules[0].operatingHours

        operationHours.forEachIndexed { index, opHours ->
            opHours.day?.let { day ->
                when {
                    opHours.hours.isNullOrEmpty() -> {
                        if (currentDays.isNotEmpty()) {
                            opTiles += buildOperationHoursTile(currentDays, currentHours)
                            currentHours = null
                            currentDays.clear()
                        }
                        return@forEachIndexed
                    }

                    currentHours == null -> {
                        currentHours = opHours.hours
                        currentDays += day
                    }

                    currentHours != opHours.hours -> {
                        opTiles += buildOperationHoursTile(currentDays, currentHours)
                        currentHours = opHours.hours
                        currentDays.apply {
                            clear()
                            add(day)
                        }
                    }

                    else -> {
                        currentDays += day
                    }
                }

                if (index == operationHours.lastIndex) {
                    opTiles += buildOperationHoursTile(currentDays, currentHours)
                }
            }
        }

        return opTiles
    }

    private fun buildOperationHoursTile(
        days: List<DayOfWeek>,
        hours: List<Pair<Long, Long>>?
    ): OperationHoursTileItem {
        val startDay = days.first().getDisplayName(TextStyle.SHORT, Locale.getDefault())
        val daysString = if (days.size > 1) {
            val endDay = days.last().getDisplayName(TextStyle.SHORT, Locale.getDefault())
            "$startDay – $endDay"
        } else {
            startDay
        }
        val formattedHours = hours?.map { (openTimeMillis, closeTimeMillis) ->
            "${TripUtils.formatTimeForLocale(openTimeMillis)} – ${TripUtils.formatTimeForLocale(closeTimeMillis)}"
        }

        return OperationHoursTileItem(daysString, formattedHours?.joinToString("\n").orEmpty())
    }

    private fun buildSubtitle(): String {
        val onPropertySubtitle = if (!diningInfo.onProperty && diningInfo.distance != null) {
            val unitRes = if (LengthUtils.isLocaleMetric()) {
                R.string.PROPERTY_RESULTS_KILOMETERS
            } else {
                R.string.PROPERTY_RESULTS_MILES
            }

            "%.1f %s".format(
                    LengthUtils.metersToLocaleDistance(diningInfo.distance.getOrDefault()),
                    contentResolver.getString(unitRes)
            )
        } else {
            contentResolver.getString(R.string.DINING_DETAILS_AT_THIS_HOTEL)
        }

        val subtitleList = listOfNotNull(diningInfo.cuisine, diningInfo.attire, onPropertySubtitle)

        return subtitleList.joinToString(" • ")
    }
}
