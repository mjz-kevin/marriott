package com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ClarescoOrderTravelAgentRateCode
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.booking.RateTypeModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.ratetype.observeRateType
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS_SAVERS
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view.SpecialRatesDialogFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.apache.commons.lang3.StringUtils
import javax.inject.Inject

/**
 *
 * ViewModel for Rate Code Options Screen
 */
@HiltViewModel
class SpecialRatesViewModel @Inject constructor(
        private val rateTypeRepository: RateTypeRepository,
        private val bookingRepository: BookingRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver,
        savedStateHandle: SavedStateHandle,
        private val analytics: SpecialRatesAnalytics
) : MarriottBaseViewModel<SpecialRatesState, SpecialRatesEvents>(analytics) {

    private val bookingFlow = bookingRepository.booking()
    private var offerRateCode: Pair<String, String>? = null
    private val selectedRateNames = mutableListOf<String>()
    private var maxSelectableRates = MGPSearchUtils.MAX_SELECTABLE_RATES_DEFAULT

    private val applyChangesToSearch =
            SpecialRatesDialogFragmentArgs.fromSavedStateHandle(savedStateHandle).applyChangesToSearch
    private var shouldApply: Boolean = false

    init {
        viewModelScope.launch {
            /**
             * We decrement by 1 because Search Options allows for 1 additional as Standard can
             * be removed but for Your Search Standard is always sent allowing 1 less than the
             * max number if selectable rates.
             */
            maxSelectableRates = MGPSearchUtils.maximumSelectableRateCodes(configRepository)
            updateState { currentState.copy(maxSelectableRates = this@SpecialRatesViewModel.maxSelectableRates) }
            initializeRateCodes()
        }
    }

    override fun buildInitialState() = SpecialRatesState()

    fun onRateCodeInputChanged(newRate: String) {
        updateState {
            copy(rateCodeInput = newRate, errorMessage = null)
        }
    }

    /**
     * On clicking the delete button, removes the rate code from repo
     */
    fun onSpecialRateDeleteClick(rateName: String) {
        viewModelScope.launch {
            rateTypeRepository.deleteRateCode(rateName)
            // Update the booking model by removing the deleted rateName
            val checkedRateNames = currentRateCheckboxes().filter {
                // get all selected checkboxes, minus the one that's being deleted
                it.isChecked && !it.rateName.equals(rateName, true)
            }.map { it.rateName }.toMutableList()
            val isOfferSelected =
                    offerRateCode?.run { checkedRateNames.contains(first) }.getOrFalse()
            // Since deletion updates booking, can end up with a case where nothing is checked including lowest regular rate
            val addLRR = checkedRateNames.isEmpty() && !isOfferSelected
            if (addLRR) {
                checkedRateNames += contentResolver.getString(
                        R.string.SEARCH_RATE_LOWEST_REGULAR
                )
            }
            val staging = bookingFlow.first().staging
            saveToBookingModel(checkedRateNames, staging, isOfferSelected, applyChangesToSearch)
            var updatedCheckboxes =
                    currentState.rateCheckboxItems.filter { it is SpecialRatesSubHeaderTileItem || (it is SpecialRatesTileItem && it.rateName != rateName) }
            if (addLRR) {
                updatedCheckboxes = updatedCheckboxes.map {
                    if (it is SpecialRatesTileItem && it.rateName == contentResolver.getString(
                                R.string.SEARCH_RATE_LOWEST_REGULAR
                        )
                    ) {
                        it.copy(isChecked = true)
                    } else it
                }
            }
            updateState {
                currentState.copy(
                        rateCheckboxItems = updatedCheckboxes,
                        editTextResId = if (updatedCheckboxes.none { it is SpecialRatesTileItem && it.isUserAddedRateCode }) null else currentState.editTextResId
                )
            }
        }
    }

    fun onSpecialRateItemSelected(item: SpecialRatesTileItem) {
        // If we are in edit mode, return early since the checkboxes are hidden
        if (isInEditMode()) return

        // reset list of all selected rate names
        selectedRateNames.clear()

        // Finds the count of selected special rate codes
        var (selectedRatesCount, usePoints) = currentSelectedCount()

        //Increment/Decrement selectedRatesCount based on the previous state of the special rate
        if (item.rateName.isPointsRateName.not()) {
            if (!item.isChecked) selectedRatesCount++ else selectedRatesCount--
        }

        // Update the checkbox states (enabled, selected, etc)
        val updatedCheckboxes = updateCheckboxStates(
            item = item,
            selectedRatesCount = selectedRatesCount,
            usePoints = usePoints && item.rateName.isPointsRateName.not(),
        )

        updateState {
            copy(
                    selectedRatesSummary = getSelectedRatesSummaryText(),
                    rateCheckboxItems = updatedCheckboxes
            )
        }

        if (selectedRatesCount > maxSelectableRates) {
            showMaxErrorMessage()
        }
    }

    /**
     * On clicking the Edit/Done button, it updates UI and Edit/Done text
     * TODO: future ticket - is this relevant? is RateCodeSubHeaderTileItem used on redesign?
     */
    fun onEditClicked() {
        currentEditState()?.let {
            val updatedEditMode = !isInEditMode()
            val updatedEditText = getEditOrDoneTextResId(updatedEditMode)
            it.setEditTextRes(updatedEditText)
        }
    }

    fun onDialogEditButtonClicked() {
        val updatedEditMode = !isInEditMode()
        getEditOrDoneTextResId(updatedEditMode)?.let {
            updateState { copy(editTextResId = it) }
        }
    }

    /**
     * On click on apply button,
     * If there's any user input rate code left, we apply that along with the currently selected
     * rate codes.
     * Throws an error message if the user has already selected maximum rate codes.
     */
    fun onApplyClicked() {
        val newRateCode = currentState.rateCodeInput
        val isMaxSelected = currentSelectedCount().first >= maxSelectableRates
        when {
            newRateCode.isEmpty() -> applyRateCodes()
            isMaxSelected ->
                sendEvent(
                        SpecialRatesEvents.DisplayErrorMessage(
                                contentResolver.getString(
                                        R.string.MAXIMUM_SELECTED_RATES_ERROR,
                                        maxSelectableRates
                                )
                        )
                )

            else -> {
                shouldApply = true
                processRateCode(newRateCode, false)
            }
        }
    }

    fun onCancelClicked() {
        sendEvent(SpecialRatesEvents.CancelRateOptions)
        analytics.trackCancelButtonClick()
    }

    fun onRememberClicked() {
        updateState { copy(shouldSave = !currentState.shouldSave) }
    }

    fun clearRateCodeEditText() {
        updateState { copy(rateCodeInput = "", rateCodeProcessed = true) }
    }

    fun processRateCode() {
        processRateCode(currentState.rateCodeInput)
    }

    /**
     * Processes the rate code the user manually entered to determine whether or not it's valid.
     * If not then displays the appropriate error message (ex. invalid input) and may offer the
     * ability to retry.
     * Includes special handling for manually entered points rate codes.
     *
     * @param rateCode to process
     * @param retry
     */
    fun processRateCode(rateCode: String, retry: Boolean = true) {
        val errorMessage = when {
            !StringUtils.isAlphanumeric(rateCode) -> {
                contentResolver.getString(
                        R.string.SPECIAL_RATES_ERROR_CODE_BAD_CHARS
                )
            }

            rateCode.equals(ClarescoOrderTravelAgentRateCode.H77.rawValue, true) -> {
                contentResolver.getString(
                        R.string.SPECIAL_RATES_ERROR_CODE_TRAVEL_AGENTS
                )
            }

            rateCode.equals(ClarescoOrderTravelAgentRateCode.YX3.rawValue, true) -> {
                contentResolver.getString(
                        R.string.SPECIAL_RATES_ERROR_CODE_GROUP_PARTNERS
                )
            }

            else -> null
        }

        when {
            errorMessage.isNullOrEmpty().not() -> {
                updateState { copy(errorMessage = errorMessage) }
            }

            RateTypeCode.isInPointsOnlyRedemptionRates(rateCode) -> {
                getPointTileItem()?.let {
                    if (!it.isChecked) {
                        onSpecialRateItemSelected(it)
                    }
                }
                sendEvent(SpecialRatesEvents.RateCodeProcessed())
            }

            else -> {
                updateState { copy(errorMessage = null, isRateCodeLoading = true) }
                processCode(rateCode, retry)
            }
        }
    }

    /**
     * When relevant, displays message to user regarding the special rate they just entered:
     * (A) they entered a deprecated rate code which has been auto-mapped to a new one
     * (B) rate name lookup was a explicit failure from backend - offer retry
     * (C) backend returned explicit failure saying this rate doesn't exist - notify user
     *
     *
     * @param rateCode - string that represents the rate code entered
     * @param retry - allow the user to retry on the snackbar action
     */
    private fun processCode(rateCode: String, retry: Boolean) = viewModelScope.launch {
        // Special case for P17 -> We want to display "PointSavers Reward"
        val rateName = if (CODE_POINTS_SAVERS.equals(rateCode, true)) {
            contentResolver.getString(
                    R.string.POINTSAVERS_REWARD
            )
        } else {
            rateCode.uppercase()
        }
        // Update its visibility in case it's already in the DB
        rateTypeRepository.showRateName(rateName)
        val loadingState = rateTypeRepository.getRateCodeType(rateCode.uppercase())
                .observeRateType().filterTerminalValues().first()

        updateState { copy(isRateCodeLoading = false) }

        // only proceeds if this is an explicit success from backend with a value
        val result: String? = loadingState.successValue()?.code

        when {
            result != null -> {
                // notify the user backend has automatically mapped the deprecated rate code to a new one
                val msg = if (!rateCode.equals(result, ignoreCase = true)) {
                    contentResolver.getString(
                            R.string.SET_CODE_EXPIRATION_MESSAGE,
                            rateCode,
                            loadingState.value()?.code.orEmpty()
                    )
                } else {
                    null
                }
                sendEvent(SpecialRatesEvents.RateCodeProcessed(msg))
            }

            retry -> {
                // rate name lookup failed for some unknown reason - intermittent API outage?
                // this is an explicit failure specified by the backend
                sendEvent(SpecialRatesEvents.DisplayRetryErrorMessage)
            }

            else -> {
                // backend returned explicit failure and says this rate does NOT exist (very edge case)
                // notify the user and do NOT allow them to continue with searching for it
                val errorMsg = contentResolver.getString(
                        R.string.RATE_CODE_UNAVAILABLE_ERROR,
                        rateCode
                )
                sendEvent(SpecialRatesEvents.DisplayErrorMessage(errorMsg, true))
            }
        }
    }

    /**
     * Method collects all the checked rate names.
     * The rate codes are retrieved from the [RateTypeRepository] using the rate names.
     * The result is then inserted to the [BookingRepository] to be viewable on the
     * SearchOptionsFragment.
     *
     * When the shouldSave checkbox is clicked, save the checked rate codes
     * as default in the [RateTypeRepository]
     */
    private fun applyRateCodes() = viewModelScope.launch {
        // needs to be on Main thread because GenericItems
        val checkedRateNames = currentRateCheckboxes().filter { it.isChecked }
                .map { it.rateName }.toList()
        val isOfferSelected = offerRateCode?.run { checkedRateNames.contains(first) }.getOrFalse()
        val staging = bookingFlow.first().staging
        awaitAll(
                async(Dispatchers.IO) {
                    saveToBookingModel(
                            checkedRateNames, staging, isOfferSelected, applyChangesToSearch
                    )
                },
                async(Dispatchers.IO) {
                    // Save default rate codes to RateTypeRepository if "Save for Future Searches" checked.
                    if (currentState.shouldSave && !isOfferSelected) {
                        rateTypeRepository.saveDefaultSetting(checkedRateNames)
                    }
                }
        )

        if (currentState.shouldSave && isOfferSelected) {
            // Offer rate code cannot be saved
            sendEvent(
                    SpecialRatesEvents.DisplayErrorMessage(
                            contentResolver.getString(R.string.SPECIAL_RATES_ERROR_SAVING)
                    )
            )
        } else if (!isOfferSelected && !staging.area.isLocationOrPropertySelected) {
            val isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
            sendEvent(
                    SpecialRatesEvents.NavigateToSearchLocation(
                            isMGPLocationSearchRedesignEnabled
                    )
            )
            analytics.trackRatesButtonClick()
        } else {
            sendEvent(SpecialRatesEvents.ApplyRateOptions)
            analytics.trackRatesButtonClick()
        }
    }

    private suspend fun saveToBookingModel(
            checkedRateNames: List<String>,
            staging: SearchModel,
            isOfferSelected: Boolean,
            shouldSave: Boolean
    ) {
        val rateNameCodes = rateTypeRepository.getRateCodesForName(checkedRateNames).map {
            Pair(it.displayName, it.code)
        }

        val newArea: AreaModel = staging.area.let { currentArea ->
            if (!isOfferSelected) {
                // Clearing selected offer when the user unchecks offer rate code
                // Also turns OFF the Anywhere search ability
                currentArea.copy(
                        offer = null,
                        isAnywhereSearchFlow = false
                )
            } else {
                currentArea
            }
        }

        bookingRepository.updateStaging(shouldSave) {
            copy(
                    rateNameCodes = rateNameCodes,
                    area = newArea,
                    startDate = staging.startDate,
                    endDate = staging.endDate
            )
        }
    }

    /**
     * Fetch the cached rate codes from the [RateTypeRepository].
     * Use the [BookingRepository] to retrieve the current checked rate codes
     * when first loading the page.
     * As the user adds custom rate codes, the flow is updated where logic
     * needs to be performed on all [SpecialRatesTileItem] based on number of
     * checked elements.
     */
    private suspend fun initializeRateCodes() {
        // First check if there are any rate codes in the booking model that are not in the list
        rateTypeRepository.getRateTypes().distinctUntilChanged().collectLatest { codes ->
            val rateTypeModels: List<RateTypeModel> = codes.filter {
                it.isDisplayed
            }
            val staging = bookingFlow.first().staging
            val previousListItems = currentRateCheckboxes()
            val bookingRates: MutableList<String> = getCurrentlySearchedRateCodes(
                    staging,
                    previousListItems
            )
            if (previousListItems.isEmpty()) {
                bookingRates += staging.rateNameCodes.map { it.second }
            }

            val rateCodeHeader = staging.getRateCodeHeaderText()

            val genericItems = generateListItems(
                    rateTypeModels = rateTypeModels,
                    previousListItems = previousListItems,
                    bookingRates = bookingRates
            )

            val combined = currentState.rateCheckboxItems diffUtil genericItems
            updateState {
                copy(
                        selectedRatesSummary = getSelectedRatesSummaryText(),
                        rateCheckboxItems = combined,
                        headerTextRes = rateCodeHeader
                )
            }

            // Handles the scenario when the user has a rate code input,
            // And clicked on the apply button instead of IME_ACTION_DONE.
            if (shouldApply) {
                applyRateCodes()
                shouldApply = false
            }
        }
    }

    /**
     * @return mutable list of currently selected rate codes the user is searching
     *          EXCLUDING points (ex. ["AAA", "S9R"])
     */
    private fun getCurrentlySearchedRateCodes(
            staging: SearchModel,
            previousListItems: List<SpecialRatesTileItem>
    ) = mutableListOf<String>().apply {
        offerRateCode = staging.area.offer?.nameClusterCodePair()
        if (previousListItems.isEmpty()) {
            addAll(
                    staging.getSpecialRates(
                            includePoints = true,
                            isRateName = false
                    )
            )
        }
    }

    /**
     * Maps params to create the generic items (rates) that are shown on the UI.
     */
    private fun generateListItems(
            rateTypeModels: List<RateTypeModel>, // from the RateTypeRepo
            previousListItems: List<SpecialRatesTileItem>, // existing GenericItems from UI
            bookingRates: MutableList<String> // rateCodes from the BookingModel
    ) = mutableListOf<GenericItem>().apply {
        val numSelectedBeforeUpdate: Int = currentSelectedCount().first
        val hasMaxCodesSelected: Boolean =
                numSelectedBeforeUpdate == maxSelectableRates

        val rateTiles: List<SpecialRatesTileItem> = buildRateCheckboxTiles(
                rateTypeModels,
                previousListItems,
                bookingRates,
                hasMaxCodesSelected
        )

        offerRateCode?.let {
            // if user is searching with an offer, add the tiles to the UI
            this += getOfferTileItems(it)
        }

        val offerRateCount = offerRateCode?.let { 1 }.getOrDefault(0)
        val isRateCodeAdded: Boolean = rateTypeModels.size + offerRateCount > previousListItems.size

        this += rateTiles
        rateCheckboxes().forEach {
            if (it.isChecked) {
                selectedRateNames.add(it.rateName)
            }
        }

        // verifies edit ui state, ex : adding a rate code in edit mode
        val updatedResId = getUpdatedMode(rateTiles)

        // Updates edit/done button, hide if no user added rate code is present.
        updateState { copy(editTextResId = updatedResId) }

        // If none of the special rates are selected, by default LRR should be selected.
        if (!isRateCodeAdded && numSelectedBeforeUpdate == 1) {
            updateState {
                currentState.copy(rateCheckboxItems = currentState.rateCheckboxItems.map {
                    if (it is SpecialRatesTileItem
                        && it.rateName == contentResolver.getString(
                                R.string.SEARCH_RATE_LOWEST_REGULAR
                        )
                    ) {
                        it.copy(isChecked = true)
                    } else it
                })
            }
        }
    }

    /**
     * Returns a readable summary of the selected rates as a comma separated list
     * to be displayed on the UI.
     */
    private fun getSelectedRatesSummaryText(): String {
        val specialRates = selectedRateNames.joinToString()
        return specialRates.ifEmpty {
            contentResolver.getString(R.string.ADD_SPECIAL_RATES_LABEL)
        }
    }

    /**
     * Maps params to a list of [SpecialRatesTileItem] items
     */
    private fun buildRateCheckboxTiles(
            rateTypeModels: List<RateTypeModel>, // from the RateTypeRepo
            previousListItems: List<SpecialRatesTileItem>, // existing GenericItems from UI
            bookingRates: MutableList<String>, // rateCodes from the BookingModel
            previouslyMaxed: Boolean
    ): List<SpecialRatesTileItem> = rateTypeModels.mapIndexed { index, rate ->
        // reuse existing GenericItem instead of building new UI
        previousListItems.find { it.rateName == rate.displayName }
                ?: run {
                    // restore checked state
                    val isChecked: Boolean = if (previousListItems.isEmpty()) {
                        bookingRates.contains(rate.code)
                    } else {
                        !previouslyMaxed
                    }

                    val isUserAddedRateCode: Boolean = rate.displayPriority == 1

                    // when if this is a new rate code, build a new GenericItem
                    return@mapIndexed SpecialRatesTileItem(
                        rateName = rate.displayName,
                        isUserAddedRateCode = isUserAddedRateCode,
                        initialIsChecked = isChecked,
                        isChecked = isChecked,
                        isRedesign = true,
                        isUsePoints = RateTypeCode.isInAllRedemptionRates(rate.code),
                    )
                }
    }

    /**
     * Returns a list of tile items to display on UI IF the user is searching with an offer.
     */
    private fun getOfferTileItems(offerRateCode: Pair<String, String>): List<GenericItem> =
            listOf(
                    SpecialRatesSubHeaderTileItem(
                            subHeader = R.string.OFFER_LABEL
                    ),
                    SpecialRatesTileItem(
                            rateName = offerRateCode.first,
                            initialIsChecked = true,
                            isChecked = true,
                            isRedesign = true,
                            isUsePoints = offerRateCode.first.isPointsRateName,
                    ),
                    SpecialRatesSubHeaderTileItem(
                            subHeader = R.string.SPECIAL_RATES_LABEL
                    )
            )

    /**
     * On Modifying rate codes, Changes the UI and Edit/Done text.
     *
     * @return the string resource ID for the "Edit/Done" button
     */
    private fun getUpdatedMode(rateCodeOptions: List<SpecialRatesTileItem>): Int? =
            if (rateCodeOptions.any { it.isUserAddedRateCode }) {
                // While adding a manual rate code to the default one's, set text to Edit.
                currentState.editTextResId ?: getEditOrDoneTextResId(false)
            } else {
                null
            }

    /**
     * Returns string resource ID for the button that activates / exits Edit Mode.
     * Edit Mode is only accessible if there are manually entered rate codes.
     *
     * In edit mode returns "Done".
     * If NOT currently in edit mode, text should be "Edit".
     * if there is NO manually added user rate codes, returns null.
     */
    @StringRes
    private fun getEditOrDoneTextResId(isEditing: Boolean?): Int? = when {
        isEditing == null -> null
        isEditing -> R.string.DONE_BUTTON_TITLE
        else -> R.string.GENERAL_EDIT
    }

    @StringRes
    private fun SearchModel.getRateCodeHeaderText(): Int = if (area.offer != null) {
        R.string.SPECIAL_RATES_AND_OFFER_LABEL
    } else {
        R.string.SPECIAL_RATES_LABEL
    }

    /**
     * This needs to be run on Main
     */
    private fun currentRateCheckboxes(): List<SpecialRatesTileItem> =
            currentState.rateCheckboxItems.rateCheckboxes()

    private fun currentSubheaders(): List<SpecialRatesSubHeaderTileItem> =
            currentState.rateCheckboxItems.subheaders()

    private fun List<GenericItem>.rateCheckboxes(): List<SpecialRatesTileItem> =
            filterIsInstance<SpecialRatesTileItem>()

    private fun List<GenericItem>.subheaders(): List<SpecialRatesSubHeaderTileItem> =
            filterIsInstance<SpecialRatesSubHeaderTileItem>()

    private fun currentSelectedCount(): Pair<Int, Boolean> {
        var usePoints = false

        val count = currentRateCheckboxes().count {
            it.isChecked && (it.rateName.isPointsRateName.apply {
                if (this) usePoints = true
            }.not())
        }

        return count to usePoints
    }

    private fun getPointTileItem(): SpecialRatesTileItem? =
            currentRateCheckboxes().firstOrNull {
                it.rateName.isPointsRateName
            }

    private val String.isPointsRateName
        get() = this == contentResolver.getString(R.string.SEARCH_RATE_POINTS)

    /**
     * @return whether the user is currently in Edit mode or not
     */
    private fun isInEditMode(): Boolean =
            currentState.editTextResId == R.string.DONE_BUTTON_TITLE

    private fun currentEditState(): SpecialRatesSubHeaderTileItem? = currentState.rateCheckboxItems
            .filterIsInstance<SpecialRatesSubHeaderTileItem>().firstOrNull {
                it.isEditable
            }

    /**
     * Show error message if over max rates
     */
    private fun showMaxErrorMessage() =
            sendEvent(
                    SpecialRatesEvents.DisplayErrorMessage(
                            contentResolver.getString(
                                    R.string.MAXIMUM_SELECTED_RATES_ERROR,
                                    maxSelectableRates
                            )
                    )
            )

    /**
     * Update the state of the checkboxes (enabled, selected, etc). Will check/uncheck
     * a checkbox if it was selected, and will enable/disable other checkboxes if the
     * [maxSelectableRates] threshold has been hit.
     *
     * @param item the current [SpecialRatesTileItem]
     * @param selectedRatesCount the current number of selected checkboxes
     */
    private fun updateCheckboxStates(
        item: SpecialRatesTileItem,
        selectedRatesCount: Int,
        usePoints: Boolean,
    ): List<GenericItem> {
        val updatedCheckboxes = mutableListOf<GenericItem>()
        val currentSubheaders = currentSubheaders()
        if (currentSubheaders.size == 2) {
            updatedCheckboxes.add(currentSubheaders.get(0))
        }

        currentRateCheckboxes().forEachIndexed { index, currentItem ->
            var checked = currentItem.isChecked
            when {
                usePoints || selectedRatesCount in (maxSelectableRates downTo 1) -> {
                    //Flip the checkbox value
                    if (currentItem.rateName == item.rateName) {
                        checked = !currentItem.isChecked
                    }
                }

                selectedRatesCount == 0 -> {
                    //If all Rate Codes are deselected, default to LRR
                    checked = currentItem.rateName == contentResolver.getString(
                            R.string.SEARCH_RATE_LOWEST_REGULAR
                    )
                }

                else -> {
                    // do nothing if the user has reached max # selected
                }
            }

            if (checked) {
                selectedRateNames.add(currentItem.rateName)
            }

            updatedCheckboxes.add(currentItem.copy(isChecked = checked))
            if (index == 0 && currentSubheaders().isNotEmpty()) {
                updatedCheckboxes.add(currentSubheaders.get(1))
            }
        }
        return updatedCheckboxes
    }
}
