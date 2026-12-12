package com.marriott.mrt.v10.core.repositories.booking

import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Builder for creating a [BookingModel] populated with the correct default values.
 */
class BookingModelBuilder @Inject constructor(
        private val rateTypeRepository: RateTypeRepository,
        private val filterRepository: FilterRepository,
        private val bookingSharedPrefsRepository: BookingSharedPrefsRepository
) {

    /**
     * Initializes the [BookingModel] with the default values for rateNameCodes and [SearchModel.filters].
     */
    suspend fun initializeBookingModel(): BookingModel {
        val userFiltersModel = filterRepository.getUserFiltersFlow().first()
        val travelerDetailsModel = bookingSharedPrefsRepository.getTravelerDetailsModel()
                ?: TravelerDetailsModel(isSearchingWithPets = userFiltersModel.isPetFilterOn())
        return BookingModel(
                search = SearchModel(
                        rateNameCodes = rateTypeRepository.getDefaultRates().map { Pair(it.displayName, it.code) },
                        travelerDetails = travelerDetailsModel,
                        filters = userFiltersModel,
                        includeTaxesAndFees = bookingSharedPrefsRepository.getTaxesAndFeesSetting(),
                        currencyCode = bookingSharedPrefsRepository.getUserPreferredCurrency(),
                )
        ).addDefaultModelData()
    }
}
