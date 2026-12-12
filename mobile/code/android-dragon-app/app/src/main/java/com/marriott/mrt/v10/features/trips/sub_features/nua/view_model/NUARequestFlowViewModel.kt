package com.marriott.mrt.v10.features.trips.sub_features.nua.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SNARequestScreen
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SNARequestScreen.PROPERTY_TIMER_SNA_REQUEST
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.room_details.RoomDetailsRepository
import com.marriott.mrt.v10.core.repositories.room_details.observeRoomTypeDetails
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUACurrentRoomItem
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUARequestBaseItem
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUARequestInfoItem
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUAUpgradeItem
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NUARequestFlowViewModel @Inject constructor(
        private val nuaRepository: NUARepository,
        private val applicationScope: CoroutineScope,
        private val roomDetailsRepo: RoomDetailsRepository,
        private val propertyRepo: PropertyRepository,
        private val tripsRepo: TripsRepository
) : MarriottBaseViewModel<NUARequestFlowState, NUARequestFlowEvent>(),
    NUARequestBaseItem.NUARequestActions,
    NUARequestInfoItem.NUAInfoAction {

    private var tripId: String? = null
    private var isEdit: Boolean = false
    private var propertyCode: String? = null
    private var propertyPhotos: PropertyMediaModel? = null
    private var defaultPropertyImage: String? = null

    override fun buildInitialState() = NUARequestFlowState()

    override fun viewUpgradeRoomDetails(roomTypeId: String) {
        sendEvent(NUARequestFlowEvent.NavigateToRoomDetails(propertyCode.orEmpty(), roomTypeId))
    }

    override fun viewCurrentRoomDetails() {
        sendEvent(NUARequestFlowEvent.NavigateToTripRoomDetails(tripId.orEmpty()))
    }

    override fun nuaInfo() {
        sendEvent(NUARequestFlowEvent.NavigateNUAInfo)
    }

    /**
     * Back pressed selected from UI
     */
    fun onBackPressed() {
        sendEvent(NUARequestFlowEvent.BackPressed)
    }

    /**
     * Submit action called from UI
     */
    fun onSubmitPressed() {
        val selectedOptions = currentState.upgradeItems.filterIsInstance<NUAUpgradeItem>().filter {
            it.isSelected.value == true
        }

        val editedOptions = currentState.upgradeItems.filterIsInstance<NUAUpgradeItem>().filter {
            it.initialIsSelected != (it.isSelected.value ?: false)
        }

        if (selectedOptions.isEmpty()) {
            //they must have at least one selection
            sendEvent(NUARequestFlowEvent.Error(R.string.SNA_REQUEST_OPTIONS_ERROR))
        } else if (isEdit && editedOptions.isEmpty()) {
            //this is an edit and they made no changes.
            sendEvent(NUARequestFlowEvent.Error(R.string.SNA_REQUEST_OPTIONS_EDIT_ERROR))
        } else {
            //Submission ready
            submitSNARequest(selectedOptions.map { it.roomTypeId })
        }
    }

    /**
     * Called from the Fragment once args are received from Fragment.
     */
    fun setNUATripInfo(tripId: String, isEdit: Boolean) {
        if (this.tripId == null) {
            this.tripId = tripId
            this.isEdit = isEdit
            loadNUAOptions()
        }
    }

    private fun loadNUAOptions() = viewModelScope.launch {
        val nuaOptions = nuaRepository.getNUAStatusFromDao(tripId.orEmpty())?.upgradeOptions
                ?: emptyList()

        if (nuaOptions.isEmpty()) {
            //Should never happen.
            onBackPressed()
        }

        val headerTitle = if (isEdit) {
            R.string.SNA_STATUS_BUTTON_PENDING
        } else {
            R.string.SNA_REQUEST_HEADER
        }

        val infoTitle = if (isEdit) {
            R.string.SNA_REQUEST_OPTIONS_HEADER_EDIT
        } else {
            R.string.SNA_REQUEST_OPTIONS_HEADER
        }

        val itemList = mutableListOf<GenericItem>().apply {
            add(NUACurrentRoomItem(nuaRequestAction = this@NUARequestFlowViewModel))
            add(
                    NUARequestInfoItem(
                            nuaInfoTitle = infoTitle,
                            nuaAction = this@NUARequestFlowViewModel
                    )
            )
        }

        nuaOptions.forEach { upgradeOption ->
            itemList.add(
                    NUAUpgradeItem(
                            roomTypeId = upgradeOption.roomId,
                            nuaRequestAction = this@NUARequestFlowViewModel,
                            initialIsSelected = upgradeOption.previouslyRequested
                    )
            )
        }

        //Update State with correct number of items but without images and text, we will need to load these.
        updateState {
            copy(
                    headerTitle = headerTitle,
                    upgradeItems = itemList
            )
        }

        //load property info needed for current and upgrade items
        loadPropertyInfo()

        launch {
            //asynchronously load current trip info.
            loadCurrentTripInfo()
        }

        nuaOptions.forEach {
            launch {
                loadUpgradeItem(it.roomId)
            }
        }
    }

    private suspend fun loadPropertyInfo() {
        val activeTrips = tripsRepo.getTrips(
                status = TripStatus.ACTIVE
        ).observeTrips().filterTerminalValues().first().value()

        activeTrips?.getTripById(tripId.orEmpty())?.let {
            propertyCode = it.propertyCode
        }

        //get property info
        defaultPropertyImage = propertyCode?.let {
            propertyRepo.getPropertyInformation(propertyCode = it)
                    .observeProperty()
                    .filterTerminalValues()
                    .first()
                    .value()?.getPrimaryImage()?.imageUrl
        }

        //get property photos.
        propertyPhotos = propertyCode?.let {
            propertyRepo.getMedia(propertyCode = it)
                    .observeProperty()
                    .filterTerminalValues()
                    .first()
                    .value()
        }
    }

    private suspend fun loadCurrentTripInfo() {
        val tripDetails = tripsRepo.getTripDetails(
                tripId.orEmpty()
        ).observeTrips().filterTerminalValues().first().value()

        val details = tripDetails?.roomDetails?.getRoomNameAndDescription().orEmpty()

        currentState.upgradeItems.filterIsInstance<NUACurrentRoomItem>().firstOrNull()?.let {
            it.setImageUrl(findRoomImage(tripDetails?.roomDetails?.roomType.orEmpty()))
            it.setRoomDetails(details)
        }
    }

    private suspend fun loadUpgradeItem(roomType: String) {
        currentState.upgradeItems.filterIsInstance<NUAUpgradeItem>().firstOrNull {
            it.roomTypeId == roomType
        }?.let { upgradeItem ->
            upgradeItem.setImageUrl(findRoomImage(roomType))

            val description = roomDetailsRepo.getRoomTypeDetails(propertyCode.orEmpty(), roomType)
                    .observeRoomTypeDetails()
                    .filterTerminalValues()
                    .first()
                    .value()?.getRoomDescription().orEmpty()

            upgradeItem.setRoomDetails(description)
        }
    }

    private fun submitSNARequest(selectedUpgrades: List<String>) = viewModelScope.launch {
        updateState { copy(isLoading = true) }
        viewModelScope.launch {
            CrashReporter.startTransaction(SNARequestScreen.TRANSACTION)
            CrashReporter.startTransactionTimerProperty(
                    SNARequestScreen.TRANSACTION,
                    PROPERTY_TIMER_SNA_REQUEST
            )
            val submitResponse = nuaRepository.submitNUARequest(
                    tripId = tripId.orEmpty(),
                    propertyId = propertyCode.orEmpty(),
                    selectedUpgrades = selectedUpgrades,
                    isUpdateRequest = isEdit
            )
            CrashReporter.endTransactionTimerProperty(
                    SNARequestScreen.TRANSACTION,
                    PROPERTY_TIMER_SNA_REQUEST
            )
            if (submitResponse.isSuccess) {
                getSNAStatus()
                sendEvent(NUARequestFlowEvent.Success)
                CrashReporter.endTransaction(SNARequestScreen.TRANSACTION)
            } else {
                sendEvent(NUARequestFlowEvent.Error(R.string.SNA_REQUEST_ERROR))
                CrashReporter.failTransaction(
                        SNARequestScreen.TRANSACTION,
                        submitResponse.getApiError()?.message
                )
            }
            updateState {
                copy(isLoading = false)
            }
        }
    }

    private fun findRoomImage(roomType: String) =
            propertyPhotos?.findImageByRoomType(roomType)?.imageUrl
                    ?: defaultPropertyImage.orEmpty()

    private fun getSNAStatus() = applicationScope.launch {
        val tripId = tripId ?: return@launch
        nuaRepository.getTripNUAStatus(
                tripId
        ).forceUpdate()
    }

}
