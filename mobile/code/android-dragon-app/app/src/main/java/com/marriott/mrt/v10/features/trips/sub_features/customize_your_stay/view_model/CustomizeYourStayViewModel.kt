package com.marriott.mrt.v10.features.trips.sub_features.customize_your_stay.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.reservation.createCombinedPet
import com.marriott.mrt.v10.core.persistence.models.reservation.petList
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPCardItem
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPCardSelectionCallback
import com.marriott.mrt.v10.features.trips.common.extensions.getSupportedNRPs
import com.marriott.mrt.v10.features.trips.common.usecases.ModifyTripNonRoomProductsUseCase
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomizeYourStayViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val contentResolver: MRTContentResolver,
        private val configRepository: ConfigRepository,
        private val modifyTripUseCase: ModifyTripNonRoomProductsUseCase
) : MarriottBaseViewModel<CustomizeYourStayState, CustomizeYourStayEvents>(),
    NRPCardSelectionCallback {

    private var tripDetailsModel: TripDetailsModel? = null
    private var tripId: String = ""
    private var propertyCode: String = ""
    private var initialSelectedNRPs = setOf<NonRoomProduct>()

    fun init(confirmationNumber: String, propertyCode: String, brandCode: String) {
        if (tripId == confirmationNumber) return
        tripId = confirmationNumber
        this.propertyCode = propertyCode
        loadNRPS(brandCode)
    }

    override fun buildInitialState() = CustomizeYourStayState(
            nrpCardList = listOf(
                    SkeletonLoaderItem(
                            screenLayoutId = R.layout.commerce_customize_your_stay_non_room_product_skeleton_layout_10
                    ),
                    SkeletonLoaderItem(
                            screenLayoutId = R.layout.commerce_customize_your_stay_non_room_product_skeleton_layout_10
                    ),
                    SkeletonLoaderItem(
                            screenLayoutId = R.layout.commerce_customize_your_stay_non_room_product_skeleton_layout_10
                    )
            )
    )

    /**
     * Gets called when user clicks add / remove
     */
    override fun onNRPCardSelectionItemClick(nonRoomProduct: NonRoomProduct) {
        val selectedNRPCardList: List<NRPCardItem> = getSelectedNRPs()

        val total: Int = selectedNRPCardList.sumOf {
            it.nonRoomProduct.getNrpRate()?.originValue.getOrDefault().toInt()
        }

        val hasMutualExclusion: Boolean = NonRoomProductTypeEnum.hasIncompatibleNRPs(
                selectedNRPCardList.map { it.nonRoomProduct }
        )

        val initialNrpTypeCodes = filterPetNrps(initialSelectedNRPs)
        val selectedNrpTypeCodes = filterPetNrps(getAllSelectedNRPs().toSet())

        val nrpRemoved = initialNrpTypeCodes - selectedNrpTypeCodes
        val nrpAdded = selectedNrpTypeCodes - initialNrpTypeCodes

        val isNrpRemoved = nrpRemoved.isNotEmpty()
        val isNrpAdded = nrpAdded.isNotEmpty()
        val isNrpRemovedAndOrAdded = (isNrpRemoved && isNrpAdded) || isNrpAdded

        updateState {
            copy(
                    isAnyProductSelected = selectedNrpTypeCodes != initialNrpTypeCodes,
                    showSaveChangesCTA = isNrpRemoved && !isNrpAdded,
                    showAddToStayCTA = isNrpRemovedAndOrAdded,
                    shouldEnableButton = !hasMutualExclusion,
                    messageDisplay = contentResolver.getString(
                            if (hasMutualExclusion) {
                                R.string.NON_ROOM_PRODUCT_MUTUAL_EXCLUSION_TEXT
                            } else {
                                R.string.NON_ROOM_PRODUCTS_EXCLUDE_TAXES_TEXT
                            }
                    ),
                    productCosts = "$total ${nonRoomProduct.getNrpRate()?.originCurrency.orEmpty()}"
            )
        }
    }

    /**
     * Called when user clicks the hyperlink
     */
    override fun onPetLinkClicked() {
        viewModelScope.launch {
            val configModel = configRepository.config().first()
            val url = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_PET_POLICY_MARRIOTT_URL,
                    contentResolver = contentResolver
            )
            sendEvent(CustomizeYourStayEvents.NavigateToWebView(url))
        }
    }

    /**
     * Navigate user back to the screen that presented this dialog after the user's NRP selections
     * are updated in the booking model.
     */
    fun onAddToStayClicked() = viewModelScope.launch {
        val tripDetails = tripDetailsModel ?: return@launch
        updateState {
            copy(
                    isLoading = true
            )
        }
        // Get the NRPs that that user selected
        val selectedNRPs = getAllSelectedNRPs()
        val result = modifyTripUseCase.invoke(
                tripId = tripId,
                propertyCode = propertyCode,
                nonRoomProducts = selectedNRPs,
                uxlMigrationStatus = tripDetails.uxlMigrationStatus.orEmpty(),
                orderRevisionNumber = tripDetails.orderRevisionNumber.getOrDefault(1),
                reservationRevisionNumber = tripDetails.reservationRevisionNumber
                        .getOrDefault(1)
        )

        when (result) {
            is Either.Success -> {
                onBackClicked()
                sendEvent(
                        CustomizeYourStayEvents.DisplayToast(
                                message = createModifyNrpString(selectedNRPs),
                                persistToast = true
                        )
                )
            }

            is Either.Failure -> {
                updateState {
                    copy(
                            isLoading = false
                    )
                }
                sendEvent(
                        CustomizeYourStayEvents.DisplayToast(
                                contentResolver.getString(
                                        R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                ),
                                true
                        )
                )
                CrashReporter.logWarning(
                        title = "ModifyTripNRP",
                        message = "Code: ${result.reason.code} Message: ${result.reason.message.orEmpty()}"
                )
            }
        }
    }

    fun onBackClicked() = sendEvent(CustomizeYourStayEvents.NavigateUp)

    /**
     * Grabs all NRPs that are associated with the ACRS hotel
     */
    private fun loadNRPS(brandCode: String) = viewModelScope.launch {
        val tripDetailsModelState = tripsRepository.getTripDetails(tripId)
        tripDetailsModelState.observeTripDetails().filterTerminalValues().first().let { ls ->
            if (ls.isSuccess) {
                tripDetailsModel = ls.value()
                val nrpList = tripDetailsModel?.getSupportedNRPs().orEmpty()
                initialSelectedNRPs = tripDetailsModel?.nonRoomProductsSelected.orEmpty().toSet()
                val nrpChoices = buildNRPCardItems(nrpList, brandCode)

                updateState {
                    copy(
                            nrpCardList = currentState.nrpCardList diffUtil nrpChoices,
                            availableNRPs = nrpList
                    )
                }
            } else {
                sendEvent(
                        CustomizeYourStayEvents.DisplayToast(
                                contentResolver.getString(
                                        R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                ),
                                true
                        )
                )
            }
        }
    }

    /**
     * Fills the NRPCardItems with the available NRPs
     */
    private fun buildNRPCardItems(
            nrpList: List<NonRoomProduct>,
            brandCode: String
    ): List<NRPCardItem> {
        val petNRPCardItem = getCombinedPets(nrpList, brandCode)

        val nonPetNRPs = NonRoomProductTypeEnum.getNonPetNRPs()

        val nonPetNRPList = nrpList.filter { nrp ->
            NonRoomProductTypeEnum.getByInventoryTypeCode(
                    nrp.inventoryTypeCode
            ) in nonPetNRPs
        }

        val mainNRPList = nonPetNRPList.mapNotNull { nonRoomProduct ->
            NonRoomProductTypeEnum.getByInventoryTypeCode(
                    nonRoomProduct.inventoryTypeCode
            )?.let { nrpType ->
                NRPCardItem(
                        nonRoomProduct = nonRoomProduct,
                        actionCallback = this@CustomizeYourStayViewModel,
                        isSelected = wasPreviouslySelected(nrpType.inventoryTypeCode),
                        nonRoomProductType = nrpType,
                        brandCode = brandCode,
                        contentResolver = contentResolver,
                        section = null // TODO: Trips team to update section logic according to Modify or leave as is
                )
            }
        }

        // if pets exist, combine with main list, otherwise just show main list
        val availableNRPList = mutableListOf<NRPCardItem>().apply {
            petNRPCardItem?.let { add(it) }
            addAll(mainNRPList)
        }

        return availableNRPList
    }

    /**
     * Combine the PET NRPs into one card
     */
    private fun getCombinedPets(
            nrpList: List<NonRoomProduct>,
            brandCode: String
    ): NRPCardItem? {
        val petNRPs = nrpList.petList()

        val petData = createCombinedPet(petNRPs = petNRPs)
        return petData?.let {
            val nrpType = NonRoomProductTypeEnum.getByInventoryTypeCode(
                    petData.inventoryTypeCode
            )
            nrpType?.let {
                NRPCardItem(
                        nonRoomProduct = petData,
                        actionCallback = this@CustomizeYourStayViewModel,
                        isSelected = wasPreviouslySelected(it.inventoryTypeCode),
                        nonRoomProductType = it,
                        brandCode = brandCode,
                        contentResolver = contentResolver,
                        section = null // TODO: Trips team to update section logic according to Modify or leave as is
                )
            }
        }
    }

    /**
     * Helper function to get all the user nrp selections and also
     * grab the multiple pet nrps if selected
     * Note:  Since we are combining the 2 PET NRPs into one card,
     * we need to send both to Review Res for processing
     *
     * selectedPets - Since there are 2 possible pet types and we are
     * only showing one on the screen, this will grab the one that
     * we are showing in the ui that has the combined price
     */
    private fun getAllSelectedNRPs(): List<NonRoomProduct> {
        val selections = getSelectedNRPs()
        // Holds the possible pet enums
        val petNRPs = NonRoomProductTypeEnum.getPetNRPs()
        // Grabs the card item that contains the pet NRP
        val selectedPets = selections.filter { selection ->
            NonRoomProductTypeEnum.getByInventoryTypeCode(
                    selection.nonRoomProduct.inventoryTypeCode
            ) in petNRPs
        }

        return if (selectedPets.isEmpty()) {
            selections.map { it.nonRoomProduct }
        } else {
            mutableListOf<NonRoomProduct>().apply {
                addAll(currentState.availableNRPs.petList())
                if (selections.count() > selectedPets.count()) {
                    val filteredList = selections.filter { !selectedPets.contains(it) }
                    addAll(filteredList.map { it.nonRoomProduct })
                }
            }
        }
    }

    /**
     * Determines if the NRP was previously selected
     */
    private fun wasPreviouslySelected(inventoryTypeCode: String): Boolean =
            tripDetailsModel?.nonRoomProductsSelected?.any {
                it.inventoryTypeCode.equals(
                        inventoryTypeCode,
                        true
                )
            }.getOrFalse()

    /**
     * Gets all the user selected NRPs
     */
    private fun getSelectedNRPs(): List<NRPCardItem> = currentState.nrpCardList
            .mapNotNull { cardItem ->
                (cardItem as? NRPCardItem)?.takeIf { it.isSelected }
            }

    /**
     * Creates modify NRP string to display on toast message
     *
     * @param selectedNrps The NRPs a user has selected to add to their trip
     */
    private fun createModifyNrpString(
            selectedNrps: List<NonRoomProduct>,
    ): String {
        val initialNrpTypeCodes =
                filterPetNrps(initialSelectedNRPs)
        val selectedNrpTypeCodes =
                filterPetNrps(selectedNrps.toSet())

        val removedNrps = initialNrpTypeCodes - selectedNrpTypeCodes
        val addedNrps = selectedNrpTypeCodes - initialNrpTypeCodes

        val removedCount = removedNrps.size
        val addedCount = addedNrps.size

        return when {
            removedCount == 1 && addedCount == 0 -> {
                val removedNrpTypeCode = removedNrps.first()
                val removedNrpTitle = getTitleForTypeCode(removedNrpTypeCode)
                contentResolver.getString(R.string.CYS_NRP_REMOVED_FROM_STAY, removedNrpTitle)
            }

            removedCount > 1 && addedCount == 0 -> {
                contentResolver.getString(R.string.CYS_NRP_MANY_REMOVED_FROM_STAY, removedCount)
            }

            addedCount == 1 && removedCount == 0 -> {
                val addedNrpTypeCode = addedNrps.first()
                val addedNrpTitle = getTitleForTypeCode(addedNrpTypeCode)
                contentResolver.getString(R.string.CYS_NRP_ADDED_FROM_STAY, addedNrpTitle)
            }

            addedCount > 1 && removedCount == 0 -> {
                contentResolver.getString(R.string.CYS_NRP_MANY_ADDED_FROM_STAY, addedCount)
            }

            addedCount > 0 && removedCount > 0 -> {
                contentResolver.getString(R.string.CYS_NRP_SUCCESSFULLY_MODIFIED)
            }

            else -> {
                "" // No changes
            }
        }
    }

    /**
     * Helper function to get titles for NRPs
     *
     * @param typeCode The inventoryTypeCode used to retrieve and NRPs title
     */
    private fun getTitleForTypeCode(typeCode: String): String {
        val titleResId = NonRoomProductTypeEnum.getByInventoryTypeCode(typeCode)?.titleResId
        return contentResolver.getString(titleResId.getOrDefault())
    }

    /**
     * Helper function to filter PET NRPs. Returns a set of strings used for set arithmetic.
     *
     * @param nrpSet The set of NRPs to filter duplicate PET NRPs from
     */
    private fun filterPetNrps(nrpSet: Set<NonRoomProduct>): Set<String> {
        return nrpSet.distinctBy { nonRoomProduct ->
            NonRoomProductTypeEnum.getByInventoryTypeCode(
                    nonRoomProduct.inventoryTypeCode
            )?.titleResId
        }.map { it.inventoryTypeCode }.toSet()
    }
}
