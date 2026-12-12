package com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.reservation.createCombinedPet
import com.marriott.mrt.v10.core.persistence.models.reservation.petList
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPCardItem
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPCardSelectionCallback
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPDetailedCardItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * View model for the non room products page.
 */
@HiltViewModel
class CustomizeYourStayViewModel @Inject constructor(
        val bookingRepository: BookingRepository,
        val productsRepository: ProductsRepository,
        val contentResolver: MRTContentResolver,
        val cartsRepository: CartsRepository,
        private val configRepository: ConfigRepository
) : MarriottBaseViewModel<CustomizeYourStayState, CustomizeYourStayEvents>(),
    NRPCardSelectionCallback {

    init {
        loadNRPS()
    }

    override fun buildInitialState() = CustomizeYourStayState(
            nrpCardList = emptyList()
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
        updateState {
            copy(
                    isAnyProductSelected = selectedNRPCardList.isNotEmpty(),
                    shouldEnableButton = !hasMutualExclusion,
                    messageDisplay = contentResolver.getString(
                            if (hasMutualExclusion) {
                                R.string.NON_ROOM_PRODUCT_MUTUAL_EXCLUSION_TEXT
                            } else {
                                R.string.NON_ROOM_PRODUCTS_EXCLUDE_TAXES_TEXT
                            }
                    ),
                    // TODO: APP-32069 ERROR HANDLING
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
     * Navigate user to the review reservation screen after the user's NRP selections
     * are updated in the booking model.
     */
    fun goToReviewReservation() {
        // Get the NRPs that that user selected
        val selections = getAllSelectedNRPs()

        // save selections and persist BM before moving on to Review Reservation
        viewModelScope.launch {
            updateState { copy(isLoading = true) }
            bookingRepository.updateReservation { copy(nonRoomProducts = selections) }

            val bookingModel = bookingRepository.booking().first()

            // Check to see if cart exists
            val cart = cartsRepository.getExistingCart()
            if (cart != null) {
                // If same selections, then don't update
                if (hasSameReservationNRPs(bookingModel)) {
                    sendEvent(CustomizeYourStayEvents.NavigateUp)
                    return@launch
                }
                val cartResponse = cartsRepository.updateCartNonRoomProducts(bookingModel)
                if (cartResponse is LoadingState.Error) {
                    updateState { copy(isLoading = false) }
                    return@launch
                }
            }
            bookingRepository.saveToDisk(bookingModel)
            if (cart == null) {
                sendEvent(CustomizeYourStayEvents.NavigateToReviewReservation)
            } else {
                // we came from ReviewRes, so navigate back instead of forward
                sendEvent(CustomizeYourStayEvents.NavigateUp)
            }
        }
    }

    fun onBackClicked() {
        sendEvent(CustomizeYourStayEvents.NavigateUp)
    }

    /**
     * Grabs all NRPs that are associated with the ACRS hotel
     */
    private fun loadNRPS() {
        viewModelScope.launch {
            val booking: BookingModel = bookingRepository.booking().first()
            val productId = booking.roomRate.getRateProductId().orEmpty()
            val propertyCode = booking.propertyCode.orEmpty()
            val availableNRPs: List<NonRoomProduct> = productsRepository.getProductExtras(
                    productId,
                    propertyCode
            ).observeProducts().filterTerminalValues().first().value()?.nonRoomProducts.orEmpty()
            // TODO: - 36615 put in error handling

            val newProductList = (currentState.nrpCardList union fillCards(booking, availableNRPs)).toList()

            val selectedNRPCardList: List<NRPCardItem> = newProductList.filter { it.isSelected }

            val total: Int = selectedNRPCardList.sumOf {
                it.nonRoomProduct.nonRoomProductRate.fee?.originValue.getOrDefault().toInt()
            }
            val currency =
                    selectedNRPCardList.getOrNull(0)?.nonRoomProduct?.nonRoomProductRate?.fee?.originCurrency
            val hasMutualExclusion: Boolean = NonRoomProductTypeEnum.hasIncompatibleNRPs(
                    selectedNRPCardList.map { it.nonRoomProduct }
            )
            updateState {
                copy(
                        nrpCardList = newProductList,
                        shouldEnableButton = !hasMutualExclusion,
                        messageDisplay = contentResolver.getString(
                                if (hasMutualExclusion) {
                                    R.string.NON_ROOM_PRODUCT_MUTUAL_EXCLUSION_TEXT
                                } else {
                                    R.string.NON_ROOM_PRODUCTS_EXCLUDE_TAXES_TEXT
                                }
                        ),
                        productCosts = "$total ${currency}",
                        isAnyProductSelected = newProductList.any { it.isSelected },
                        availableNRPs = availableNRPs
                )
            }

            // Modify edge case - display warning if previously selected NRPs are no-longer available
            if (!stillAvailableNRPs(
                        booking
                ) && previousNRPsFromModify(booking)?.isNotEmpty().getOrDefault()
            ) {
                showWarning()
            }
        }
    }

    /**
     * Fills the NRPCardItems with the available NRPs
     */
    private fun fillCards(
            booking: BookingModel,
            nrpList: List<NonRoomProduct>
    ): List<NRPCardItem> {
        val petNRPCardItem = getCombinedPets(booking, nrpList)

        val nonPetNRPs = NonRoomProductTypeEnum.getNonPetNRPs()

        val nonPetNRPList = nrpList.filter { nrp ->
            NonRoomProductTypeEnum.getByInventoryTypeCode(
                    nrp.inventoryTypeCode
            ) in nonPetNRPs
        }

        val mainNRPList = nonPetNRPList.mapNotNull { nonRoomProduct ->
            val nrpType = NonRoomProductTypeEnum.getByInventoryTypeCode(
                    nonRoomProduct.inventoryTypeCode
            )
            nrpType?.let {
                val selected = shouldShowSelected(it, nonRoomProduct, bookingModel = booking)
                NRPCardItem(
                        nonRoomProduct = nonRoomProduct,
                        actionCallback = this@CustomizeYourStayViewModel,
                        isSelected = selected,
                        buttonTextRes = if (selected) R.string.GENERAL_REMOVE_BUTTON else R.string.GENERAL_ADD_BUTTON,
                        strokeColorRes = if (selected) R.color.action_border else R.color.card_border_default,
                        borderWidthRes = if (selected) R.dimen.border_width_medium else R.dimen.border_width_thin,
                        cardElevationRes = if (selected) R.dimen.shadow_none else R.dimen.shadow_02,
                        nonRoomProductType = it,
                        brandCode = booking.search.property?.brandCode,
                        contentResolver = contentResolver,
                        section = availableOrPrevious(bookingModel = booking, nonRoomProduct)
                )
            }
        }

        // if pets exist, combine with main list, otherwise just show main list
        val availableNRPList = mutableListOf<NRPCardItem>().apply {
            petNRPCardItem?.let { add(it) }
            addAll(mainNRPList)
        }

        return availableNRPList.sortedBy {
            when (it.section) {
                contentResolver.getString(
                        R.string.NON_ROOM_PRODUCTS_PREVIOUSLY_ADDED
                ) -> 0

                else -> 1
            }
        }
    }

    /**
     * Combine the PET NRPs into one card
     * Note: pass along the original, separate, un-combined NRPs in order to
     * display their individual fees
     */
    private fun getCombinedPets(
            booking: BookingModel,
            nrpList: List<NonRoomProduct>
    ): NRPDetailedCardItem? {
        val petNRPs = nrpList.petList()

        val petData = createCombinedPet(petNRPs = petNRPs)
        return petData?.let {
            val nrpType = NonRoomProductTypeEnum.getByInventoryTypeCode(
                    petData.inventoryTypeCode
            )
            nrpType?.let {
                NRPDetailedCardItem(
                        nonRoomProduct = petData,
                        actionCallback = this@CustomizeYourStayViewModel,
                        isSelected = shouldShowSelected(it, petData, bookingModel = booking),
                        nonRoomProductType = it,
                        brandCode = booking.search.property?.brandCode,
                        contentResolver = contentResolver,
                        section = availableOrPrevious(bookingModel = booking, petData),
                        originalNRPs = petNRPs
                )
            }
        }
    }

    /**
     * Determines if the NRP was previously selected either from navigation or
     * from the original booking in a modify flow.
     * Uses Inventory Type Code instead of Id to account for type of NRP as opposed to a specific unique value.
     */
    private fun wasPreviouslySelected(bookingModel: BookingModel, nrpTypeCode: String): Boolean =
            previouslySelectedNRPs(bookingModel).any { it.inventoryTypeCode == nrpTypeCode } ||
                    previousNRPsFromModify(
                            bookingModel
                    )?.any { it.inventoryTypeCode == nrpTypeCode } == true

    /**
     * Gets the NRPs that were previously selected in the booking process
     * Note: this is not used for modifying a booking, but for navigation in the original order
     */
    private fun previouslySelectedNRPs(booking: BookingModel) =
            booking.reservation.nonRoomProducts

    /**
     * Gets all the user selected NRPs
     */
    private fun getSelectedNRPs(): List<NRPCardItem> =
            currentState.nrpCardList.filter { it.isSelected }

    /**
     * Determines if the NRP should show the selected state
     */
    private fun shouldShowSelected(
            nrpType: NonRoomProductTypeEnum,
            nonRoomProduct: NonRoomProduct,
            bookingModel: BookingModel
    ): Boolean {
        val searchingWithPets = bookingModel.staging.isSearchingWithPets
        val bookingWithPets = bookingModel.reservation.isBookingWithPets()

        val shouldPrefillPetNRP: Boolean =
                nrpType == NonRoomProductTypeEnum.PET && previouslySelectedNRPs(
                        bookingModel
                ).isEmpty() && searchingWithPets && !bookingWithPets
        return shouldPrefillPetNRP || wasPreviouslySelected(
                bookingModel, nonRoomProduct.inventoryTypeCode
        )
    }

    /**
     * Checks to see if the selected NRPs have changed
     */
    private fun hasSameReservationNRPs(bookingModel: BookingModel): Boolean =
            previouslySelectedNRPs(bookingModel) == getSelectedNRPs().map { it.nonRoomProduct }

    // MODIFY FLOW

    /**
     * Determines if the NRP was previously selected in the original booking
     * for a modify flow
     */
    private fun wasPreviouslySelectedFromModify(
            bookingModel: BookingModel,
            nrpType: String?
    ): Boolean =
            previousNRPsFromModify(bookingModel)?.any { it.inventoryTypeCode == nrpType } == true

    /**
     * Gets the NRPs that were previously selected in the original booking
     * for a modify flow
     */
    private fun previousNRPsFromModify(booking: BookingModel) =
            booking.reservation.confirmation?.oldNonRoomProducts

    /**
     * Sets the section name for each NRP to either "Available Add On" or
     * in the case of a Modify flow: "Previously Added"
     */
    private fun availableOrPrevious(
            bookingModel: BookingModel,
            nonRoomProduct: NonRoomProduct
    ): String =
            if (bookingModel.reservation.isExistingReservation() && wasPreviouslySelectedFromModify(
                        bookingModel, nonRoomProduct.inventoryTypeCode
                )
            ) {
                contentResolver.getString(
                        R.string.NON_ROOM_PRODUCTS_PREVIOUSLY_ADDED
                )
            } else {
                contentResolver.getString(
                        R.string.NON_ROOM_PRODUCTS_AVAILABLE_ADD_ONS
                )
            }

    /**
     * Determines if previously selected NRPs are still available for selection
     */
    private fun stillAvailableNRPs(booking: BookingModel): Boolean {
        val previousCodes = previouslySelectedNRPs(booking).map { it.inventoryTypeCode }.toSet()
        val availableCodes = currentState.availableNRPs.map { it.inventoryTypeCode }.toSet()
        return previousCodes.all { it in availableCodes }
    }

    /**
     * Display warning message if selected NRPs are no-longer available
     */
    private fun showWarning() =
            sendEvent(
                    CustomizeYourStayEvents.DisplayWarningMessage(
                            contentResolver.getString(R.string.NON_ROOM_PRODUCT_WARNING_MESSAGE)
                    )
            )
}
