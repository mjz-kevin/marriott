package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.check_in_page_one

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.getMemberLevelDescription
import com.marriott.mrt.v10.features.trips.common.extensions.getRoomNameAndDescription
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.CheckInDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.CheckInEvents
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.check_in_page_one.adapter_model.CheckInBookingDetailsItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.check_in_page_one.adapter_model.CheckInBookingDetailsItemActions
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 *  Nested VM that will handle the creation of the generic items we display for page one of check-in
 */
class CheckInPageOneNestedViewModel(
        private val dependencyProvider: CheckInDependencyProvider,
        val actions: CheckInPageOneActions
) : MarriottNestedViewModel<CheckInPageOneState>(actions),
    CheckInDependencyProvider by dependencyProvider,
    CheckInBookingDetailsItemActions {

    private var checkInPageOneData = CheckInPageOneData()
    override fun buildInitialState(): CheckInPageOneState = CheckInPageOneState()

    override fun onPropertyBenefitsClicked() {
        // TODO: Navigation will be handled in a future ticket
    }

    init {
        scope.launch {
            observeSharedData()
        }
    }

    /**
     * Loads the necessary data that we need to build page one of the check-in flow
     */
    private suspend fun observeSharedData() {
        sharedDataFlow.map { dataProvider ->
            CheckInPageOneData(
                    userRewards = dataProvider.userRewardsModel,
                    userInfo = dataProvider.userInfoModel,
                    propertyInfo = dataProvider.propertyInfoModel,
                    tripDetails = dataProvider.tripDetailsModel,
                    trip = dataProvider.trip,
                    config = dataProvider.configModel
            )
        }.distinctUntilChanged().collect { pageOneData ->
            checkInPageOneData = pageOneData
            buildItems()
        }
    }

    /**
     * Builds the list of generic items that we want to display on page one of check in
     */
    private suspend fun buildItems() {
        val userInfo = checkInPageOneData.userInfo
        val userRewards = checkInPageOneData.userRewards
        val propertyInfo = checkInPageOneData.propertyInfo
        val tripDetails = checkInPageOneData.tripDetails
        val config = checkInPageOneData.config
        val trip = checkInPageOneData.trip

        if (tripDetails == null || propertyInfo == null ||
            userInfo == null || userRewards == null ||
            config == null || trip == null
        ) {
            return
        } else {
            postState {
                copy(
                        bookingDetailsItem = buildCheckInBookingDetailsItem(
                                tripDetails = tripDetails,
                                userRewards = userRewards,
                                userInfo = userInfo,
                                propertyInfo = propertyInfo,
                                config = config,
                                trip = trip
                        )
                )
            }
        }
    }

    /**
     * Builds the booking details section for the check-in flow
     */
    private fun buildCheckInBookingDetailsItem(
            tripDetails: TripDetailsModel,
            userRewards: UserRewardsModel,
            userInfo: UserInfoModel,
            propertyInfo: PropertyInfoModel,
            config: ConfigModel,
            trip: Trip
    ): CheckInBookingDetailsItem {
        val firstName = userInfo.givenName
        val confirmationNumberText = contentResolver.getString(
                R.string.CHECK_IN_BOOKING_DETAILS_CONFIRMATION_NUMBER_TEXT,
                trip.confirmationNumber
        )
        val headerText =
                contentResolver.getString(R.string.CHECK_IN_BOOKING_DETAILS_HEADER, firstName)
        return CheckInBookingDetailsItem(
                rewardsLevel = userRewards.getMemberLevelDescription(),
                headerText = headerText,
                propertyInfo = propertyInfo,
                stayDateAndNights = tripsContentProvider.getStayDateAndNightsBulleted(
                        startDate = trip.startDate,
                        endDate = trip.endDate,
                        lengthOfStay = checkInPageOneData.tripDetails?.lengthOfStay.getOrDefault(0),

                        ),
                actions = this,
                confirmationNumber = confirmationNumberText,
                roomDetailsText = tripDetails.getRoomNameAndDescription(),
                guestsText =
                contentResolver.getQuantityString(
                        R.plurals.NUMBER_OF_GUESTS_PLURAL,
                        tripDetails.primaryGuestInfo.numberInParty.getOrDefault(),
                        tripDetails.primaryGuestInfo.numberInParty.getOrDefault()
                ),
                isComplimentaryUpgradeEligible = TripUtils.isComplimentaryUpgradeEligible(
                        tripDetails = tripDetails,
                        userRewards = userRewards,
                        propertyInfo = propertyInfo,
                        configModel = config
                )
        )
    }

    data class CheckInPageOneData(
            val userRewards: UserRewardsModel? = null,
            val userInfo: UserInfoModel? = null,
            val propertyInfo: PropertyInfoModel? = null,
            val tripDetails: TripDetailsModel? = null,
            val trip: Trip? = null,
            val config: ConfigModel? = null
    )
}

interface CheckInPageOneActions : NestedVMProvider<CheckInEvents>
