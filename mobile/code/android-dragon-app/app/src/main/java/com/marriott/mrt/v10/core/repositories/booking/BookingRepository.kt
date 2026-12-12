package com.marriott.mrt.v10.core.repositories.booking

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.v10.core.persistence.daos.booking.BookingDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.booking.BookingAnalyticsModel
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.PriceFilterModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.updateRemote
import com.marriott.mrt.v10.features.booking.sub_features.category_search.CategorySearchUtils
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.TopCitiesBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides accessors and modifiers for booking path data
 */
@Singleton
class BookingRepository @Inject constructor(
    private val bookingDao: BookingDao,
    private val bookingModelBuilder: BookingModelBuilder,
    private val bookingDeepLinkBuilder: BookingDeepLinkBuilder,
    private val bookingSharedPrefsRepository: BookingSharedPrefsRepository,
    private val roomRateRepository: RoomRateRepository,
    private val productsRepository: ProductsRepository,
    private val categorySearchUtils: CategorySearchUtils,
    private val topCitiesBuilder: TopCitiesBuilder
) {
    private val bookingStateFlow: MutableStateFlow<BookingModel?> = MutableStateFlow(null)

    /**
     * Model holding analytics data for the modify booking flow
     * */
    private var analyticsModel: BookingAnalyticsModel = BookingAnalyticsModel()
    fun getAnalyticsModel(): BookingAnalyticsModel = analyticsModel

    fun getCurrentBookingModel() = bookingStateFlow.value

    /**
     * Observe the booking model that contains booking path data. This is guaranteed to return a
     * [BookingModel]. If one doesn't exist, this will automatically create an empty one.
     */
    fun booking(): Flow<BookingModel> {
        val flow = bookingStateFlow.map {
            it ?: bookingDao.getBooking()
        }
        return flow.map {
            it ?: bookingModelBuilder.initializeBookingModel()
        }
    }

    /**
     * Returns a fresh [BookingModel] populated with default data.
     */
    suspend fun getFreshBooking(): BookingModel = bookingModelBuilder.initializeBookingModel()

    suspend fun hasBookingCleared(): Boolean = withContext(Dispatchers.IO) {
        bookingDao.getBooking() == null && bookingStateFlow.value == null
    }

    /**
     * Shortcut Function that updates the Booking Model leveraging the provided update function
     * the update function expects a copy of the existing model to be provided.
     *
     * this update will take care of ensuring that the BookingModel being provided to the update
     * function is fully up to date with the latest in the Repo.
     *
     * This function also takes care of ensuring that the reservation Model is reset if specific attributes
     * are changed in some other models.
     */
    suspend fun updateBooking(update: BookingModel.() -> BookingModel) = withContext(
        Dispatchers.IO
    ) {
        val existingModel = booking().first()
        val updatedModel = existingModel.update()
        val hasPropertyCodeChanged =
            existingModel.search.area.property?.propertyCode != updatedModel.search.area.property?.propertyCode

        //check if changes require an update of our reservation model.
        var reservationModel = updatedModel.reservation
        if (existingModel.search.startDate != updatedModel.search.startDate || hasPropertyCodeChanged) {
            reservationModel = reservationModel.resetAccertifyIDs()
        }

        if (
        // user chose a new hotel
            hasPropertyCodeChanged &&
            // we were already in modify booking flow
            updatedModel.reservation.confirmation != null &&
            // confirmation object has NOT changed explicitly
            updatedModel.reservation.confirmation == existingModel.reservation.confirmation
        ) {
            reservationModel = reservationModel.resetConfirmationModel()
        }

        if (existingModel.search.numberOfGuests != updatedModel.search.numberOfGuests ||
            existingModel.search.childAges != updatedModel.search.childAges
        ) {
            reservationModel = reservationModel.resetGuestsId()
        }
        if (existingModel.search.numberOfRooms != updatedModel.search.numberOfRooms ||
            existingModel.roomRate.selectedRate != updatedModel.roomRate.selectedRate
        ) {
            reservationModel = reservationModel.resetAddOns()
        }
        if (existingModel.roomRate.selectedRate != updatedModel.roomRate.selectedRate) {
            reservationModel = reservationModel.resetCart()
        }

        /**
         * If the property has changed then we need to reset the room rate model but
         * there is an edge case where the property has changed because this is a modify
         * we would want to use the `updateMode.roomRate` because that would have the
         * migration status header needed to know if this is for DTT or BAU when modifying
         * a credit card for payment.
         *
         * If the property has changed because a user clicked
         * on the pick up where you left off tile, we do not want to clear the selected room
         * as this prevents successful nav to review reservation.
         */
        val isPickUpWhereYouLeftOffFlow = updatedModel.search.area.isPickUpWhereYouLeftOffFlow
        var roomRateModel = updatedModel.roomRate

        if (hasPropertyCodeChanged && !updatedModel.reservation.isExistingReservation() && !isPickUpWhereYouLeftOffFlow) {
            roomRateModel = roomRateModel.resetRoomRateModel()
        }

        bookingStateFlow.value = updatedModel.copy(
            reservation = reservationModel,
            roomRate = roomRateModel
        )
    }

    /**
     * Function used to saved the booking model periodically to the [BookingDao]
     * as the user navigates through the booking flow. This value will be used
     * in the event the [bookingStateFlow] is removed from memory by the OS.
     *
     * For group booking, do not save it to disk. Since Calendar Modal will check if it the current booking
     * is group event search. E.g., Calendar pops up from Search Hub will mistake it's group event search if
     * we save the group event search model to disk.
     *
     * @param bookingModel - booking used to save to [BookingDao]
     */
    suspend fun saveToDisk(bookingModel: BookingModel) = withContext(Dispatchers.IO) {
        if (bookingModel.staging.isGroupEventSearch) return@withContext
        bookingDao.insert(bookingModel.addDefaultModelData())
    }

    /**
     * Function used to update the user's staged search selections.
     * Will apply these changes to the search if [shouldSave] is true.
     */
    suspend fun updateStaging(
        shouldSave: Boolean = true,
        update: SearchModel.() -> SearchModel
    ) {
        if (shouldSave) {
            updateSearch(update)
        } else {
            updateBooking {
                val newStaging = this.staging.update()
                val oldStaging = this.staging
                val result = categorySearchUtils.syncCategorySearch(newStaging)
                    .syncPetsToggleAndFilter(oldStaging)
                    .syncPriceFiltersAndCurrency(oldStaging)
                    .syncPropertyLarModel(oldStaging)
                copy(staging = result)
            }
        }
    }

    /**
     * Shortcut Function that updates the Search related data leveraging the provided update function
     * the update function expects a copy of the existing model to be provided.
     *
     * this update will take care of ensuring that the BookingModel being provided to the update
     * function is fully up to date with the latest in the Repo.
     */
    suspend fun updateSearch(update: SearchModel.() -> SearchModel) {
        updateBooking {
            val newSearch = this.search.update()
            val oldSearch = this.search
            syncTaxesAndFees(oldSearch, newSearch)
            syncPreferredCurrency(oldSearch, newSearch)
            val result = categorySearchUtils.syncCategorySearch(newSearch)
                .syncPetsToggleAndFilter(oldSearch)
                .syncPriceFiltersAndCurrency(oldSearch)
                .syncPropertyLarModel(oldSearch)
            copy(search = result, staging = result)
        }
    }

    /**
     * Applies the user's staged selections to the search.
     * Updates the Taxes & Fees and Preferred Currency repos, if necessary.
     */
    suspend fun applyStagedChanges() = updateBooking {
        val oldSearch = this.search
        val toSave = this.staging
        if (oldSearch != toSave) {
            syncTaxesAndFees(oldSearch, toSave)
            syncPreferredCurrency(oldSearch, toSave)
            copy(search = toSave)
        } else {
            this
        }
    }

    suspend fun applyStagedChangesWithFiltersMerging() = updateBooking {
        val oldSearch = this.search
        val oldFilters = oldSearch.filters
        val mergedFilters = when {
            oldFilters == null -> staging.filters
            oldFilters.amenities.contains(Amenity.PETS) && !staging.travelerDetails.isSearchingWithPets ->
                oldFilters.copy(amenities = oldFilters.amenities - Amenity.PETS)
            !oldFilters.amenities.contains(Amenity.PETS) && staging.travelerDetails.isSearchingWithPets ->
                oldFilters.copy(amenities = oldFilters.amenities + Amenity.PETS)
            else -> oldFilters
        }
        val toSave = this.staging.copy(filters = mergedFilters)
        if (oldSearch != toSave) {
            syncTaxesAndFees(oldSearch, toSave)
            syncPreferredCurrency(oldSearch, toSave)
            copy(search = toSave)
        } else {
            this
        }
    }

    /**
     * Discards staged selections by resetting to current state of search.
     */
    suspend fun discardStagedChanges() = updateBooking {
        copy(
            staging = search.copy(
                rateNameCodes = emptyList()
            )
        )
    }

    /**
     * Shortcut Function that updates the Area related data leveraging the provided update function
     * the update function expects a copy of the existing model to be provided.
     *
     * this update will take care of ensuring that the BookingModel being provided to the update
     * function is fully up to date with the latest in the Repo.
     */
    suspend fun updateArea(
        shouldSave: Boolean = true,
        shouldClearRecentSearchId: Boolean = false,
        update: AreaModel.() -> AreaModel
    ) {
        updateStaging(shouldSave = shouldSave) {
            copy(
                area = this.area.update(),
                recentSearchId = if (shouldClearRecentSearchId) null else this.recentSearchId
            )
        }
    }

    /**
     * Shortcut Function that updates the Traveler Details related data leveraging the provided update function
     * the update function expects a copy of the existing model to be provided.
     *
     * this update will take care of ensuring that the BookingModel being provided to the update
     * function is fully up to date with the latest in the Repo.
     */
    suspend fun updateTravelerDetails(
        shouldSave: Boolean = true,
        update: TravelerDetailsModel.() -> TravelerDetailsModel
    ) {
        updateStaging(shouldSave = shouldSave) {
            copy(travelerDetails = this.travelerDetails.update())
        }
    }

    /**
     * Shortcut Function that updates the Room Rate related data leveraging the provided update function
     * the update function expects a copy of the existing model to be provided.
     *
     * this update will take care of ensuring that the BookingModel being provided to the update
     * function is fully up to date with the latest in the Repo.
     */
    suspend fun updateRoomRate(update: RoomRateModel.() -> RoomRateModel) {
        updateBooking {
            copy(roomRate = this.roomRate.update())
        }
    }

    /**
     * Shortcut Function that updates Reservation related data leveraging the provided update function
     * the update function expects a copy of the existing model to be provided.
     *
     * this update will take care of ensuring that the BookingModel being provided to the update
     * function is fully up to date with the latest in the Repo.
     */
    suspend fun updateReservation(update: ReservationModel.() -> ReservationModel) {
        updateBooking {
            copy(reservation = this.reservation.update())
        }
    }

    /**
     * Clear the booking path data. This should be called at the start of the booking flow and after
     * the user has finished creating or modifying a reservation. It also clears the cached rooms as we
     * reset the user session data.
     */
    suspend fun clearBooking() = withContext(Dispatchers.IO) {
        bookingStateFlow.value = null
        bookingDao.clearBooking()
        roomRateRepository.clearCaches()
        productsRepository.clearCaches()
        categorySearchUtils.clearDefaultBookingModel()
    }

    /**
     * When call clearBooking(), directly use the new bookingModel to update the bookingStateFlow,
     * to avoid the situation that the bookingModel is null during the copying process after clearing first,
     * because the observers may throw exception when bookingModel is null.
     */
    suspend fun resetBooking(newBookingModel: BookingModel? = null) = withContext(Dispatchers.IO) {
        bookingStateFlow.value = newBookingModel
        bookingDao.clearBooking()
        roomRateRepository.clearCaches()
        productsRepository.clearCaches()
        categorySearchUtils.clearDefaultBookingModel()
    }

    /**
     * Create and persist a BookingModel populated with deep link data.
     */
    fun createDeepLinkBookingModel(
        deepLinkParams: Map<String, String?>
    ): Flow<LoadingState<BookingModel>> =
        updateRemote(
            updateRemote = {
                bookingDeepLinkBuilder.build(
                    deepLinkParams,
                    booking().first()
                )
            },
            updateLocal = {
                updateBooking {
                    copy(
                        bookingPrimaryKey = it.bookingPrimaryKey,
                        search = it.search,
                        staging = it.staging,
                        roomRate = it.roomRate,
                        reservation = it.reservation
                    )
                }
            }
        )

    /**
     * Create and persist a BookingModel populated with data associated
     * to the existing reservation with [confirmationNumber].
     * Clears existing booking if [shouldClearBooking] is set to true and was able to successfully
     * generate a new BookingModel.
     * Populate analyticsModel for the modify booking analytics.
     */
    fun createDeepLinkBookingModelFromTrip(
        confirmationNumber: String,
        shouldClearBooking: Boolean = false
    ): Flow<LoadingState<BookingModel>> =
        updateRemote(
            updateRemote = {
                bookingDeepLinkBuilder.buildFromTrip(
                    booking().first(),
                    confirmationNumber
                )
            },
            updateLocal = {
                if (shouldClearBooking) {
                    clearBooking()
                }
                analyticsModel = bookingDeepLinkBuilder.buildAnalyticsFromTrip()
                updateBooking {
                    copy(
                        bookingPrimaryKey = it.bookingPrimaryKey,
                        search = it.search,
                        staging = it.staging,
                        roomRate = it.roomRate,
                        reservation = it.reservation
                    )
                }
            }
        )

    /**
     * Create and persist a BookingModel populated with data associated
     * to the existing reservation with [confirmationNumber].
     * Always clears the old booking model only AFTER successful generation of a new BookingModel.
     * Builds the BookingModel using JUST TripDetailsModel and data from the POST v3/trips response
     * (instead of waiting on the TripsModel UXL response).
     * Populate analyticsModel for the modify booking analytics.
     */
    fun createDeepLinkBookingModelForRoomUpgrade(
        confirmationNumber: String
    ): Flow<LoadingState<BookingModel>> =
        updateRemote(
            updateRemote = {
                bookingDeepLinkBuilder.buildFromTripDetails(
                    booking().first(),
                    confirmationNumber
                )
            },
            updateLocal = {
                clearBooking()
                analyticsModel = bookingDeepLinkBuilder.buildAnalyticsFromTrip()
                updateBooking {
                    copy(
                        bookingPrimaryKey = it.bookingPrimaryKey,
                        search = it.search,
                        staging = it.staging,
                        roomRate = it.roomRate,
                        reservation = it.reservation
                    )
                }
            }
        )

    /**
     * Create and persist a BookingModel populated with points rate.
     */
    suspend fun createDeepLinkBookingModelWithPointsRates() {
        val booking = bookingDeepLinkBuilder.buildWithPointsRates(booking().first())
        updateBooking {
            copy(
                bookingPrimaryKey = booking.bookingPrimaryKey,
                search = booking.search,
                staging = booking.staging,
                roomRate = booking.roomRate,
                reservation = booking.reservation
            )
        }
    }

    /**
     * Create and persist a fresh BookingModel populated with a selected property.
     */
    suspend fun createDeepLinkBookingModelWithProperty(
        propertyCode: String
    ): LoadingState<BookingModel> {
        bookingDeepLinkBuilder.buildWithProperty(
            propertyCode,
            bookingModelBuilder.initializeBookingModel()
        ).let {
            val result = it.mapToLoadingState()
            result.value()?.let { booking ->
                updateBooking {
                    copy(
                        bookingPrimaryKey = booking.bookingPrimaryKey,
                        search = booking.search,
                        staging = booking.staging,
                        roomRate = booking.roomRate,
                        reservation = booking.reservation
                    )
                }
            }
            return result
        }
    }

    /**
     * Create and persist a fresh [BookingModel] populated with information from a selected property from a group event.
     */
    suspend fun createDeepLinkBookingModelForGroupsReservation(
        eventId: String,
        eventType: GroupsReslinkType,
        propertyCode: String
    ): LoadingState<BookingModel> {
        bookingDeepLinkBuilder.buildWithGroupReservation(
            eventId = eventId,
            eventType = eventType,
            propertyCode = propertyCode,
            bookingModel = bookingModelBuilder.initializeBookingModel()
        ).let {
            val result = it.mapToLoadingState()
            result.value()?.let { booking ->
                updateBooking {
                    copy(
                        search = booking.search,
                        staging = booking.staging
                    )
                }
            }
            return result
        }
    }

    /**
     * Sync taxes and fees data
     *
     * Will check if any changes to includeTaxesAndFess boolean in [SearchModel]
     *
     * if there are changes and if [SearchModel.includeTaxesAndFees] will saved to [bookingSharedPrefsRepository]
     *
     * @param before - previous [SearchModel]
     * @param after - updated [SearchModel]
     */
    private fun syncTaxesAndFees(before: SearchModel, after: SearchModel) {
        if (before.includeTaxesAndFees != after.includeTaxesAndFees) {
            bookingSharedPrefsRepository.setTaxesAndFeesSetting(after.includeTaxesAndFees)
        }
    }

    /**
     * Writes the currency selection to SharedPrefs
     *
     * @param before - previous [SearchModel]
     * @param after - updated [SearchModel]
     */
    private fun syncPreferredCurrency(before: SearchModel, after: SearchModel) {
        if (before.currencyCode != after.currencyCode) {
            bookingSharedPrefsRepository.setUserPreferredCurrency(after.currencyCode?.name)
        }
    }

    /**
     * If any search criteria that would affect the property.larModel have changed then clear it out.
     * These criteria are:
     * A) stay dates
     * B) # rooms
     * C) # guests
     * If a user is searching with points and toggles it off, we do not want to clear out the points data
     * so it can be accessed again if they toggle points back on
     */
    private fun SearchModel.syncPropertyLarModel(before: SearchModel): SearchModel {
        if (this.searchSessionKey() == before.searchSessionKey()) {
            return this // no relevant search criteria to LAR changed, leave as is
        }
        return when {
            this.startDate != before.startDate ||
                this.endDate != before.endDate ||
                this.numberOfRooms != before.numberOfRooms ||
                this.numberOfGuests != before.numberOfGuests -> {
                // reset LAR model if any criteria changed
                val existingHotel = this.area.property?.copy(
                    displayRate = null,
                    displayCurrency = null,
                    larModel = null
                )
                this.copy(area = this.area.copy(property = existingHotel))
            }
            // this condition satisfies if a user is turning points OFF and we have the points data, do NOT clear it out
            else -> this
        }
    }

    /**
     * Keeps the user's selected preferred currency [currencyCode] in sync with
     * the price filters [filters.priceFilters] to ensure valid state.
     *
     * If the user's selected preferred currency is changing, then reset the price filters
     * to the newly selected currency (if known).
     *
     * If the user is de-selecting their preferred currency, then remove any price filters.
     */
    private fun SearchModel.syncPriceFiltersAndCurrency(before: SearchModel): SearchModel {
        val hasPreferredCurrency = this.currencyCode != null
        val currencyMatchesFilters = this.currencyCode == this.filters?.priceFilters?.filterCurrency

        val noCurrencyAndNoPriceFilters = !hasPreferredCurrency && !this.hasPriceFilters
        val currencyMatchesPriceFilters = hasPreferredCurrency && currencyMatchesFilters
        val currencyNotMatchFilters = hasPreferredCurrency && !currencyMatchesFilters
        val selectingNewCurrency = hasPreferredCurrency && before.currencyCode == null
        val filterCurrencyChanging = this.hasPriceFilters && before.hasPriceFilters &&
            this.filters?.priceFilters?.filterCurrency != before.filters?.priceFilters?.filterCurrency

        return when {
            noCurrencyAndNoPriceFilters || currencyMatchesPriceFilters -> {
                // has NO selected currency and price filters don't exist
                // OR has selected preferred currency which DOES match the currency in price filters
                //      --> do nothing
                this
            }

            selectingNewCurrency || currencyNotMatchFilters || filterCurrencyChanging -> {
                // user had NO currency selected but is now selecting a NEW preferred currency
                // OR preferred currency does NOT match the one in filters
                // OR price filter currency changing so numbers need to be reset
                //      --> reset filters for the preferred currency
                this.currencyCode?.let {
                    this.copy(
                        filters = filters?.copy(
                            priceFilters = PriceFilterModel(filterCurrency = it)
                        )
                    )
                } ?: this // should never happen since user has a selected currency
            }

            else -> {
                // no action needed
                // ex. user has NO preferred currency but has price filters - valid if LAR in hotel currency is a single currency
                // We had Deselecting current currency + had price filters as its own use case
                // before BUT since we are not sure if LAR is single currency, so we cannot reset it
                this
            }
        }
    }

    companion object {

        /**
         * Keeps the pets toggle and pets filter in sync.
         *
         * If the user changes the "searching with pets" toggle this adds / removes the filters.
         * If the user adds / remove the pet filter, then updates the toggle accordingly.
         *
         * In the case of a conflict (if BOTH attributes are being changed to non-equivalent values),
         * then this will treat those scenarios as a "change" and will update to the opposite
         * of the current state.
         */
        fun SearchModel.syncPetsToggleAndFilter(before: SearchModel): SearchModel {
            var changed = this

            if (before.isSearchingWithPets != isSearchingWithPets) {
                // if pet toggle changed, update pet filter accordingly
                val amenityList: MutableList<Amenity> =
                    changed.filters?.amenities.orEmpty().toMutableList()
                when {
                    // ADD filter: pet toggle turned ON and filter missing
                    isSearchingWithPets && filters?.isPetFilterOn() == false -> {
                        amenityList.add(Amenity.PETS)
                    }

                    // REMOVE filter: pet toggle turned OFF and filter is there
                    !isSearchingWithPets && filters?.isPetFilterOn() == true -> {
                        amenityList.remove(Amenity.PETS)
                    }
                }
                changed = changed.copy(filters = changed.filters?.copy(amenities = amenityList))

            } else if (before.filters?.isPetFilterOn() != filters?.isPetFilterOn()) {
                // if pet filter changed, update the pet toggle accordingly
                val newFilterOn = filters?.isPetFilterOn()
                if (before.isSearchingWithPets && newFilterOn == false) {
                    // toggle OFF
                    changed = changed.copy(
                        travelerDetails = changed.travelerDetails.copy(
                            isSearchingWithPets = false
                        )
                    )
                } else if (!before.isSearchingWithPets && newFilterOn == true) {
                    // toggle ON
                    changed = changed.copy(
                        travelerDetails = changed.travelerDetails.copy(
                            isSearchingWithPets = true
                        )
                    )
                }
            }

            return changed
        }
    }

    suspend fun fetchTopCities() = withContext(Dispatchers.IO) {
        topCitiesBuilder.getTopCities()
    }
}
