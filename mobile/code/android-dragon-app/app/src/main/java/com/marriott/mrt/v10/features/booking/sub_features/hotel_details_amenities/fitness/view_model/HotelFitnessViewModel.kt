package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.PropertyFitness
import com.marriott.mrt.v10.model.property.PropertySwimming
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HotelFitnessViewModel @Inject constructor(
        bookingRepository: BookingRepository,
        tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        analytics: HotelFitnessAnalytics
) :
        AmenitiesViewModel<HotelFitnessState>(
                propertyRepository,
                bookingRepository,
                tripsRepository,
                analytics = analytics
        ) {

    private var fitnessLocations = listOf<PropertyFitness>()
    private var swimmingLocations = listOf<PropertySwimming>()

    companion object {
        private val TAG: String by lazy { HotelFitnessViewModel::class.java.simpleName }
    }

    override fun buildInitialState() = HotelFitnessState()

    fun onAmenityActionClicked(@StringRes title: Int, name: String) {
        val fitness = fitnessLocations.first { name == it.name }

        when (title) {
            R.string.CALL_FITNESS_CENTER -> sendEvent(HotelAmenitiesEvents.NavigateToDialer(fitness.phones.first()))
            R.string.RESTAURANT_VISIT_WEBSITE -> sendEvent(
                    HotelAmenitiesEvents.NavigateToWebView(fitness.url.getOrDefault())
            )
        }
    }

    /**
     * Sets up property information based on the propertyId, specifically the swimming and fitness
     * locations. The fitness info includes off-site locations whereas swimming is filtered to only
     * include on-sight
     *
     * @param propertyId
     * @param brandCode
     */
    override suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String) = withContext(
            Dispatchers.Main
    ) {
        val fitnessJob = async {
            propertyRepository.getFitness(propertyId).observeProperty()
                    .filterTerminalValues().first()
        }
        val swimmingJob = async {
            propertyRepository.getSwimming(propertyId).observeProperty()
                    .filterTerminalValues().first()
        }

        val fitnessLoadingState = fitnessJob.await()
        val swimmingLoadingState = swimmingJob.await()

        if (fitnessLoadingState.isSuccess) {
            fitnessLocations = fitnessLoadingState.value()?.fitnessList
                    ?.sortedWith(
                            compareByDescending<PropertyFitness> { it.onProperty }
                                    .thenBy { it.distanceValue }
                    ).orEmpty()
            swimmingLocations = swimmingLoadingState.value()?.swimmingList.orEmpty()
            buildSwimmingAndFitnessTiles(brandCode)
        } else {
            sendEvent(HotelAmenitiesEvents.DisplayErrorMessage)
        }
    }

    /**
     * Builds Swimming and Fitness tiles from their respective daos. Combines both fitness and
     * swimming into one ordered list to copy. Uses sortOrder to list on-sight fitness centers
     * then swimming centers (already filtered to on-sight), followed lastly by off-sight fitness
     *
     * @param brandCode the property code of which to retrieve swimming and fitness info
     */
    private fun buildSwimmingAndFitnessTiles(brandCode: String) {
        val fitnessAmenities = fitnessLocations.groupBy { it.onProperty }.mapValues { (_, spaList) ->
            spaList.map { fitness ->
                val formattedDescription = fitness.description
                        ?.split(",")?.joinToString("\n") { it.trim() }

                HotelAmenitiesCardTileItem(
                        title = fitness.name.getOrDefault(),
                        subtitle = fitness.distanceDescription,
                        brandCode = brandCode,
                        infoHeader = R.string.FITNESS_LANDING_FEATURES_TITLE,
                        info = formattedDescription,
                        secondaryInfoHeader = R.string.FITNESS_LANDING_SERVICES_TITLE,
                        secondaryInfo = fitness.services,
                        hours = fitness.operationHours,
                        phoneTextRes = if (fitness.phones.isNotEmpty()) R.string.CALL_FITNESS_CENTER else null,
                        websiteTextRes = if (fitness.url?.isNotBlank() == true) R.string.RESTAURANT_VISIT_WEBSITE else null
                )
            }
        }

        val swimmingAmenities = swimmingLocations.filter { it.onProperty && it.detailsList.isNotEmpty() }.map {
            val formattedFeatures = it.detailsList.joinToString("\n")

            HotelAmenitiesCardTileItem(
                    title = it.name.getOrDefault(),
                    brandCode = brandCode,
                    infoHeader = R.string.FITNESS_LANDING_FEATURES_TITLE,
                    info = formattedFeatures,
                    secondaryInfoHeader = R.string.FITNESS_LANDING_SERVICES_TITLE,
                    hours = it.operationHours,
                    phoneTextRes = if (it.phones.isNotEmpty()) R.string.CALL_FITNESS_CENTER else null
            )
        }

        val onPropertyAmenities = ((fitnessAmenities[true] ?: emptyList()) + swimmingAmenities)
        val offPropertyAmenities = fitnessAmenities[false] ?: emptyList()
        val finalMap = mapOf(
                R.string.HOTEL_INFO_DINING_AT_THIS_HOTEL to onPropertyAmenities,
                R.string.HOTEL_INFO_DINING_NEARBY to offPropertyAmenities
        )

        updateState {
            copy(headerToTileItemMap = finalMap)
        }
    }
}
