package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model

import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.check_in.analytics.CheckInAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.CheckInSharedData
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.check_in_page_one.CheckInPageOneActions
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.check_in_page_one.CheckInPageOneNestedViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckInViewModel @Inject constructor(
        override val userRepo: UserRepository,
        override val contentResolver: MRTContentResolver,
        override val brandInfo: BrandInfo,
        override val tripsContentProvider: TripsContentProvider,
        private val tripsRepo: TripsRepository,
        private val propertyRepo: PropertyRepository,
        private val configRepository: ConfigRepository,
        checkInAnalytics: CheckInAnalytics,
) : MarriottBaseViewModel<CheckInState, CheckInEvents>(checkInAnalytics),
    CheckInPageOneActions,
    CheckInDependencyProvider {

    override val nestedScope: CoroutineScope = viewModelScope

    private val _sharedDataMutableFlow = MutableStateFlow(CheckInSharedData())
    override val sharedDataFlow = _sharedDataMutableFlow.asStateFlow()

    private val userRewards: UserRewardsModel?
        get() = sharedDataFlow.value.userRewardsModel

    private lateinit var checkInPageOneNestedVM: CheckInPageOneNestedViewModel
    private var checkInPageOneItemList: List<GenericItem> = listOf()

    // Convenience accessors for shared data models
    private val trip: Trip?
        get() = sharedDataFlow.value.trip
    private val tripDetailsModel: TripDetailsModel?
        get() = sharedDataFlow.value.tripDetailsModel
    private val propertyInfoModel: PropertyInfoModel?
        get() = sharedDataFlow.value.propertyInfoModel
    private val propertyPoliciesModel: PropertyPoliciesModel?
        get() = sharedDataFlow.value.propertyPoliciesModel
    private val userRewardsModel: UserRewardsModel?
        get() = sharedDataFlow.value.userRewardsModel
    private val configModel: ConfigModel?
        get() = sharedDataFlow.value.configModel

    /**
     * The confirmation number of the trip.
     *
     * This is needed to retrieve the associated [TripDetailsModel]. This is a required property
     * that should only be set during [init] and is provided from the originating page.
     */
    private var tripId: String = ""
    private var sourcePageName = ""
    private var isFromPush: Boolean = false

    override fun buildInitialState(): CheckInState = CheckInState()

    /**
     * Starts the initial loading of this page.
     *
     * @param confirmationNumber: the confirmation number of the trip
     * @param sourcePageName: the page name for the previous page where we opened check in
     * @param isFromPush: true if we opened check in with a push
     */
    fun init(confirmationNumber: String, sourcePageName: String, isFromPush: Boolean) {
        // Prevents unnecessary re-initialization of the VM
        if (tripId == confirmationNumber) return
        this.tripId = confirmationNumber
        this.sourcePageName = sourcePageName
        this.isFromPush = isFromPush
        initNestedViewModels()
        viewModelScope.launch {
            loadUserData()
            loadPropertyData(confirmationNumber)
            loadTripDetails(confirmationNumber)
            loadConfig()
        }
    }

    fun navigateBack() {
        sendEvent(CheckInEvents.NavigateBack)
    }

    private fun loadUserData() = viewModelScope.launch {
        val userRewardsDeferred = async {
            userRepo.rewards.observeUser()
                    .filterSuccessfulValues().first()
        }

        val userInfoDeferred = async {
            userRepo.userInfo.observeUser()
                    .filterSuccessfulValues().first()
        }

        _sharedDataMutableFlow.updateData(
                userRewards = userRewardsDeferred.await(),
                userInfo = userInfoDeferred.await()
        )
    }

    private fun loadTripDetails(confirmationNumber: String) = viewModelScope.launch {
        _sharedDataMutableFlow.updateData(
                tripDetails = tripsRepo.getTripDetails(confirmationNumber = confirmationNumber)
                        .observeTripDetails().filterSuccessfulValues().first()
        )
    }

    private fun loadPropertyData(confirmationNumber: String) = viewModelScope.launch {
        val tripsDeferred = async {
            tripsRepo.getTrips(status = TripStatus.ACTIVE).observeTrips()
                    .filterTerminalValues().first().value(
                            filterExpired = false
                )?.getTripById(confirmationNumber)
        }

        tripsDeferred.await()?.let { trip ->
            propertyRepo.getPropertyInformation(propertyCode = trip.propertyCode)
                    .observeProperty().filterTerminalValues().first().value(
                            filterExpired = false
                    )?.let { propertyInfo ->
                        _sharedDataMutableFlow.updateData(
                                propertyInfo = propertyInfo,
                                trip = trip
                        )
                        updateState {
                            copy(propertyImageUrl = propertyInfo.getInStayPrimaryImage()?.imageUrl)
                        }
                    }
        }
    }

    private suspend fun loadConfig() {
        val config = configRepository.config().first()
        _sharedDataMutableFlow.updateData(
                config = config
        )
    }

    /**
     * Initializes the instances of the check in nested view models
     * Starts collecting changes to the nested view model's view states
     */
    private fun initNestedViewModels() {
        checkInPageOneNestedVM = CheckInPageOneNestedViewModel(
                dependencyProvider = this@CheckInViewModel,
                actions = this@CheckInViewModel
        )
        observeNestedViewStates()
    }

    private fun observeNestedViewStates() = viewModelScope.launch {
        checkInPageOneNestedVM.viewState.asFlow().distinctUntilChanged()
                .collect { checkInPageOneViewState ->
                    checkInPageOneItemList = checkInPageOneViewState.getItems()
                    updateItems(checkInPageOneItemList)
                }
    }

    /**
     * Updates the list of generic items for the check in page's recycler view
     */
    private fun updateItems(items: List<GenericItem>) {
        updateState {
            copy(checkInItemList = items)
        }
    }
}

/**
 * Updates the current [CheckInSharedData] with the latest data
 * @param userRewards: latest user rewards data
 * @param userInfo: latest user info data
 */
private fun MutableStateFlow<CheckInSharedData>.updateData(
        userRewards: UserRewardsModel? = null,
        userInfo: UserInfoModel? = null,
        propertyInfo: PropertyInfoModel? = null,
        tripDetails: TripDetailsModel? = null,
        trip: Trip? = null,
        config: ConfigModel? = null
) {
    val currentData = this.value
    this.value = currentData.copy(
            userRewardsModel = userRewards ?: currentData.userRewardsModel,
            userInfoModel = userInfo ?: currentData.userInfoModel,
            propertyInfoModel = propertyInfo ?: currentData.propertyInfoModel,
            tripDetailsModel = tripDetails ?: currentData.tripDetailsModel,
            trip = trip ?: currentData.trip,
            configModel = config ?: currentData.configModel
    )
}
