package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.AmenitiesExpandableItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.ACCESSIBILITY_ATTRIBUTE_CATEGORY
import com.marriott.mrt.v10.model.property.AMENITY_TYPE_CODE
import com.marriott.mrt.v10.model.property.FACILITY_ATTRIBUTE_CODE
import com.marriott.mrt.v10.model.property.GUEST_FACILITIES_ATTRIBUTE_CATEGORY
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import java.text.DecimalFormat
import javax.inject.Inject

@HiltViewModel
class HotelAmenitiesViewModel @Inject constructor(
        bookingRepository: BookingRepository,
        tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver,
        analytics: HotelAmenitiesAnalytics
) :
    AmenitiesViewModel<HotelAmenitiesState>(
            propertyRepository,
            bookingRepository,
            tripsRepository,
            analytics
    ) {

    private var amenities = listOf<PropertyAmenitiesModel>()

    override fun buildInitialState() = HotelAmenitiesState()

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    fun onRetryClicked() {
        updateState {
            buildInitialState()
        }
        // Retry property info
        getSelectedProperty(propertyCode, errorHandler = { showRetryErrorMessage() })
    }

    override suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String) {
        val loadingState = propertyRepository.getAmenitiesInformation(propertyId)
                .observeProperties().filterTerminalValues().first()
        val propertyPolicyLoadingState = propertyRepository.getPolicyInformation(propertyId)
                .observeProperty().filterTerminalValues().first()

        propertyPolicyLoadingState.takeIf { it.isSuccess }?.value()?.let {
            amenities += it.getPetAmenities(propertyId)
        }

        if (loadingState.isSuccess) {
            amenities += loadingState.value()?.filter {
                it.attributeCategory != ACCESSIBILITY_ATTRIBUTE_CATEGORY &&
                        it.attributeCode != FACILITY_ATTRIBUTE_CODE
            }?.map {
                if (it.amenityHeader == AMENITY_TYPE_CODE) {
                    it.copy(amenityHeader = contentResolver.getString(R.string.OTHER))
                } else {
                    it
                }
            } as List<PropertyAmenitiesModel>

            // add max guest limit message in guest facility if maxNumberInRooms is available
            propertyInfo?.maxNumberInRooms?.let {
                amenities += getMaxOccupancyAmenity(propertyId, it)
            }

            amenities = amenities.sortedWith(
                    compareBy<PropertyAmenitiesModel> { it.amenityHeader }
                            .thenBy { it.description }
            )

            buildAmenitiesTiles()
        } else {
            sendEvent(HotelAmenitiesEvents.DisplayErrorMessage)
        }
    }

    fun initializeHotelAmenities(confirmationNumber: String?, propertyCode: String?) {
        getSelectedProperty(
                selectedPropertyCode = propertyCode,
                confirmationNumber = confirmationNumber,
                errorHandler = { showRetryErrorMessage() }
        )
    }

    /**
     * Build the attraction tiles and updates the state
     */
    private fun buildAmenitiesTiles() {
        val items = amenities.groupBy { rowHeader(it) }.map { (header, amenities) ->
            AmenitiesExpandableItem(header, amenities.mapNotNull { amenity ->
                amenity.description?.let { AmenitiesExpandableItem.Item.BulletItem(it.trim()) }
            })
        }

        updateState {
            copy(showRetryErrorMessage = false, expandableItems = items)
        }
    }

    private fun rowHeader(amenity: PropertyAmenitiesModel): String =
            if (amenity.fee.isNullOrBlank()) {
                amenity.amenityHeader
            } else {
                "${amenity.amenityHeader} (${
                    contentResolver.getString(
                            R.string.FEE_LABEL
                    )
                } ${amenity.fee})"
            }

    private fun PropertyPoliciesModel.getPetAmenities(
            propertyId: String
    ): List<PropertyAmenitiesModel> {
        val petAmenity = PropertyAmenitiesModel(
                propertyCode = propertyId,
                attributeCode = contentResolver.getString(R.string.PETS_POLICY),
                amenityHeader = contentResolver.getString(R.string.PETS_POLICY)
        )

        val description = if (!petsAllowed) {
            contentResolver.getString(R.string.PETS_POLICY_NO_PETS)
        } else {
            // shouldn't happen but just in case
            contentResolver.getString(R.string.HOTEL_AMENITIES_RETRY_MESSAGE)
        }

        return listOf(
                petAmenity.copy(description = petsPolicyDescription ?: description),
                petAmenity.copy(
                        description = petsPolicyRefundableFee?.let {
                            contentResolver.getString(
                                    R.string.PET_POLICY_REFUNDABLE_FEE,
                                    decimalFormatter.format(it)
                            )
                        }
                ),
                petAmenity.copy(
                        description = petsPolicyNonRefundableFee?.let {
                            contentResolver.getString(
                                    R.string.PET_POLICY_NON_REFUNDABLE_FEE,
                                    decimalFormatter.format(it)
                            )
                        }
                ),
                petAmenity.copy(
                        description = petsPolicyNumberAllowed?.let {
                            contentResolver.getString(
                                    R.string.PET_POLICY_NUMBER_ALLOWED,
                                    it.toString()
                            )
                        }
                ),
                petAmenity.copy(
                        description = petsPolicyAdditionalFee?.let {
                            contentResolver.getString(
                                    R.string.PET_POLICY_ADDITIONAL_PET_FEE,
                                    decimalFormatter.format(it)
                            )
                        }
                ),
                petAmenity.copy(
                        description = petsPolicyMaxWeight?.let {
                            contentResolver.getString(R.string.PET_POLICY_MAX_WEIGHT, it.toString())
                        }
                )
        )
    }

    /**
     *  Function to add max occupancy message in guest facilities section if it exists
     *  otherwise create and return guest facility section with max occupancy message
     */
    private fun getMaxOccupancyAmenity(
            propertyId: String,
            maxNumberInRooms: Int
    ): PropertyAmenitiesModel {
        val description = contentResolver.getString(
                R.string.PROPERTY_DETAILS_AMENITIES_MAX_OCCUPANCY_DESCRIPTION,
                maxNumberInRooms
        )
        return amenities.firstOrNull {
            it.attributeCategory == GUEST_FACILITIES_ATTRIBUTE_CATEGORY
        }?.copy(description = description)
                ?: PropertyAmenitiesModel(
                        propertyCode = propertyId,
                        attributeCode = contentResolver.getString(
                                R.string.PROPERTY_DETAILS_AMENITIES_GUEST_FACILITY
                        ),
                        amenityHeader = contentResolver.getString(
                                R.string.PROPERTY_DETAILS_AMENITIES_GUEST_FACILITY
                        ),
                        description = description
                )
    }

    private fun showRetryErrorMessage() {
        updateState {
            copy(
                    showRetryErrorMessage = true
            )
        }
    }

}
