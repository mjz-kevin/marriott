package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.PROPERTY_TIMER_GET_CART
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getReservationDataForReviewResMoment
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.ACCESSIBILITY
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.EXTRA_TOWELS
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.FEATHER
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.FLOOR
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.HOUSEKEEPING
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.OTHER
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.PILLOW
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.REFRIGERATOR
import com.marriott.mrt.v10.features.booking.common.RoomPreferences
import com.marriott.mrt.v10.features.booking.common.RoomPreferences.CRIB_OR_PACK_PLAY
import com.marriott.mrt.v10.features.booking.common.RoomPreferences.EARLY_CHECK_IN
import com.marriott.mrt.v10.features.booking.common.RoomPreferences.EXTRA_FEATHER_PILLOW
import com.marriott.mrt.v10.features.booking.common.RoomPreferences.FEATHER_FREE_ROOM
import com.marriott.mrt.v10.features.booking.common.RoomPreferences.REQUEST_UPGRADE
import com.marriott.mrt.v10.features.booking.common.RoomPreferences.ROLLAWAY_BED
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.isHouseKeepingAddOn
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesAllRoomsTileActions
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesAllRoomsTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesRoomTileActions
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesRoomTileItem
import com.marriott.mrt.v10.model.property.HousekeepingType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomPreferencesViewModel @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val productsRepository: ProductsRepository,
    private val cartsRepository: CartsRepository,
    private val contentResolver: MRTContentResolver,
    private val analytics: RoomPreferencesAnalytics,
) : MarriottBaseComposeViewModel<RoomPreferencesState, RoomPreferencesEvents, RoomPreferencesIntent>(
    analytics,
),
    RoomPreferencesAllRoomsTileActions,
    RoomPreferencesRoomTileActions {

    val bookingFlow by lazy { bookingRepository.booking() }
    private var productId: String? = null
    private var propertyId: String? = null

    private var tabSelected = 1
    private var currentRoom = ALL_ROOMS
    private var currentlySelectedAddOns: MutableList<RoomAddOn> = mutableListOf()
    private var housekeepingSelections: MutableList<Boolean> = mutableListOf()

    private var numberOfRooms = 1
    private var numberOfNights = 1
    private var addOns = mutableMapOf<RoomPreferenceCategory, MutableList<RoomAddOn>>()
    private var housekeepingType: HousekeepingType? = null

    private val preferenceCategoryOrder = listOf(
        HOUSEKEEPING,
        FEATHER,
        ACCESSIBILITY,
        FLOOR,
        OTHER,
        EXTRA_TOWELS,
        REFRIGERATOR,
        PILLOW,
    )

    private val housekeepingAcceptResId = R.string.HOUSEKEEPING_PREFERENCE_ACCEPT_ADD_ON_NAME
    private val housekeepingDeclineResId = R.string.HOUSEKEEPING_PREFERENCE_DECLINE_ADD_ON_NAME

    companion object {
        const val ALL_ROOMS = -1
        const val NUM_DAY_ONE = 1
        const val NUM_DAYS_TWO = 2
        const val NUM_DAYS_SEVEN = 7

        private const val UPDATE_CART_ADD_ONS = "updateCartAddOns"
        private val MUTUALLY_EXCLUSIVE_ADD_ONS = listOf(
            Pair(CRIB_OR_PACK_PLAY.requestCode, ROLLAWAY_BED.requestCode),
            Pair(FEATHER_FREE_ROOM.requestCode, EXTRA_FEATHER_PILLOW.requestCode),
        )
    }

    init {
        viewModelScope.launch {
            verifyRequiredFieldsInBookingModel()
            buildRoomAddOns()
        }
    }

    override fun buildInitialState() = RoomPreferencesState()

    override fun processIntent(intent: RoomPreferencesIntent) {
        when (intent) {
            RoomPreferencesIntent.OnBackClicked -> onBackClicked()
            RoomPreferencesIntent.OnSaveClicked -> onSaveClicked()
            is RoomPreferencesIntent.OnPickerClicked -> onPickerTileItemClicked(
                labelResId = intent.labelResId,
                bodyText = intent.bodyText,
            )

            is RoomPreferencesIntent.OnToggleChanged -> onToggleChanged(
                isChecked = intent.isChecked,
                labelResId = intent.labelResId,
            )

            is RoomPreferencesIntent.OnCheckboxClicked -> onCheckboxClicked(
                labelResId = intent.labelResId,
                isChecked = intent.isChecked,
            )

            is RoomPreferencesIntent.OnHousekeepingSelected -> onHousekeepingSelected(intent.labelResId)
        }
    }

    private fun onPickerTileItemClicked(labelResId: Int, bodyText: String) {
        viewModelScope.launch {
            saveSelection()
            RoomPreferenceCategory.byTitleRes(labelResId)?.let { category ->
                sendEvent(
                    RoomPreferencesEvents.NavigateToRoomSubPreferences(
                        titleRes = category.titleRes,
                        addOns = addOns[category] ?: emptyList(),
                        selectedId = addOns[category]?.firstOrNull {
                            it.getAppropriateDescription(contentResolver).equals(bodyText, true)
                        }?.id,
                        disabledId = disableIdForCategory(category),
                        roomNumber = currentRoom,
                    ),
                )
            }
        }
    }

    override fun onRoomTileClicked(roomNumber: Int) {
        viewModelScope.launch {
            saveSelection()
            tabSelected = roomNumber
            currentRoom = roomNumber
            updateSelection()
        }
    }

    override fun onAllRoomsButtonClicked() {
        viewModelScope.launch {
            saveSelection()
            if (currentRoom == ALL_ROOMS) {
                currentRoom = tabSelected
            } else {
                currentRoom = ALL_ROOMS
            }
            updateSelection()
        }
    }

    private fun onCheckboxClicked(labelResId: Int, isChecked: Boolean) {
        val updatedSections = currentState.sections.map { section ->
            section.copy(
                items = section.items.map { item ->
                    if (item is RoomPreferencesUiItem.CheckboxItem && item.labelResId == labelResId) {
                        item.copy(isChecked = isChecked)
                    } else {
                        item
                    }
                },
            )
        }
        updateState { copy(sections = updatedSections) }
        updateCheckboxExclusionStates()
    }

    private fun updateCheckboxExclusionStates() {
        val checkboxItems = currentState.sections
            .flatMap { it.items }
            .filterIsInstance<RoomPreferencesUiItem.CheckboxItem>()

        val checkedAddons = checkboxItems
            .filter { it.isChecked }
            .mapNotNull { tile ->
                addOns[OTHER]?.firstOrNull { addOn ->
                    tile.roomPreference == RoomPreferences.byId(addOn.id)
                }
            }

        val updatedSections = currentState.sections.map { section ->
            section.copy(
                items = section.items.map { item ->
                    if (item is RoomPreferencesUiItem.CheckboxItem) {
                        addOns[OTHER]?.firstOrNull { addOn ->
                            item.roomPreference == RoomPreferences.byId(addOn.id)
                        }?.let { roomAddOn ->
                            item.copy(
                                isChecked = checkedAddons.any { it.id == roomAddOn.id },
                                isEnabled = isCheckboxEnabled(roomAddOn.id, checkedAddons),
                            )
                        } ?: item
                    } else {
                        item
                    }
                },
            )
        }
        updateState { copy(sections = updatedSections) }
    }

    private fun onToggleChanged(isChecked: Boolean, labelResId: Int) {
        val updatedSections = currentState.sections.map { section ->
            section.copy(
                items = section.items.map { item ->
                    if (item is RoomPreferencesUiItem.ToggleItem && item.labelResId == labelResId) {
                        item.copy(isChecked = isChecked)
                    } else {
                        item
                    }
                },
            )
        }
        updateState { copy(sections = updatedSections) }

        if (isChecked && labelResId == FEATHER_FREE_ROOM.textResId) {
            addOns[PILLOW]?.firstOrNull { it.id == EXTRA_FEATHER_PILLOW.requestCode }?.let { addOn ->
                val noPreference = contentResolver.getString(R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE)
                val featherPillowDescription = addOn.getAppropriateDescription(contentResolver)
                val sectionsWithResetPillow = currentState.sections.map { section ->
                    section.copy(
                        items = section.items.map { item ->
                            if (item is RoomPreferencesUiItem.PickerItem &&
                                item.bodyText.equals(featherPillowDescription, true)
                            ) {
                                item.copy(bodyText = noPreference.titleCase())
                            } else {
                                item
                            }
                        },
                    )
                }
                updateState { copy(sections = sectionsWithResetPillow) }
            }
        }
    }

    private fun onHousekeepingSelected(labelResId: Int) {
        val updatedSections = currentState.sections.map { section ->
            section.copy(
                items = section.items.map { item ->
                    if (item is RoomPreferencesUiItem.RadioItem) {
                        item.copy(isSelected = item.labelResId == labelResId)
                    } else {
                        item
                    }
                },
            )
        }
        updateState { copy(sections = updatedSections) }
    }

    fun onSaveClicked() = viewModelScope.launch {
        updateState { copy(isSaveButtonLoading = true) }
        saveSelection()

        val booking = bookingFlow.first()
        val desiredBookingWithAddOns = booking.copy(
            reservation = booking.reservation.getReservationModelWithUpdatedAddOns(),
        )

        if (booking.reservation == desiredBookingWithAddOns.reservation) {
            sendEvent(RoomPreferencesEvents.NavigateBack)
            return@launch
        }

        CrashReporter.startTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            PROPERTY_TIMER_GET_CART,
        )

        val cartResponse = cartsRepository.updateCartAddOns(desiredBookingWithAddOns)

        CrashReporter.endTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            PROPERTY_TIMER_GET_CART,
        )

        if (cartResponse is LoadingState.Success) {
            logInfo(UPDATE_CART_ADD_ONS, "Cart Add-Ons Updated", desiredBookingWithAddOns)
            saveAddOnsToBookingModel()
            updateState { copy(isSaveButtonLoading = false) }
            sendEvent(RoomPreferencesEvents.NavigateBack)
        } else {
            logInfo(UPDATE_CART_ADD_ONS, "Cart Add-Ons Update FAILED", desiredBookingWithAddOns)
            updateState { copy(isSaveButtonLoading = false) }
            sendEvent(RoomPreferencesEvents.NavigateBack)
        }
    }

    fun onBackClicked() {
        sendEvent(RoomPreferencesEvents.NavigateBack)
    }

    private suspend fun buildRoomAddOns() {
        val booking = bookingRepository.booking().first()
        currentlySelectedAddOns = booking.reservation.roomAddOns.toMutableList()
        numberOfRooms = booking.search.numberOfRooms
        numberOfNights = booking.search.getNumberOfStayNights()
        initializeHousekeeping(booking)

        val roomAddOns: List<RoomAddOn> = productsRepository.getProductExtras(
            productId = productId.orEmpty(),
            propertyId = propertyId.orEmpty(),
        ).observeProducts().filterTerminalValues().first().value()?.addOns.orEmpty()

        roomAddOns.forEach { addOn ->
            RoomPreferenceCategory.byCategoryCode(addOn.categoryCode).let {
                if (isHouseKeepingAddOn(addOn.id)) {
                    addOns.getOrPut(HOUSEKEEPING) { mutableListOf() } += addOn.copy(
                        categoryCode = HOUSEKEEPING.id,
                    )
                } else {
                    addOns.getOrPut(it) { mutableListOf() } += addOn
                }
            }
        }

        currentRoom = if (booking.isPreferenceAllRooms()) {
            ALL_ROOMS
        } else {
            tabSelected
        }

        updateState {
            copy(
                roomItems = buildRoomItems(),
                sections = buildSections(
                    selection = currentlySelectedAddOns.emptyToNull()
                        ?: booking.reservation.roomAddOns,
                ),
            )
        }
    }

    private suspend fun verifyRequiredFieldsInBookingModel() {
        val booking = bookingFlow.first()
        productId = booking.roomRate.getRateProductId()?.orNull()
        propertyId = booking.propertyCode?.orNull()

        if (productId == null || propertyId == null) {
            sendEvent(RoomPreferencesEvents.NavigateBack)
        }
    }

    private fun initializeHousekeeping(booking: BookingModel) {
        booking.reservation.housekeeping?.let { housekeeping ->
            analytics.trackHousekeeping(housekeeping.type, booking.search.getNumberOfStayNights())
            housekeepingType = housekeeping.type
            housekeepingSelections = housekeeping.selections.toMutableList()
        }
    }

    private fun ReservationModel.getReservationModelWithUpdatedAddOns(): ReservationModel {
        val currentHousekeeping = this.housekeeping
        val newHousekeeping = housekeepingType?.let {
            currentHousekeeping?.copy(selections = housekeepingSelections)
        } ?: currentHousekeeping
        return copy(
            roomAddOns = currentlySelectedAddOns,
            housekeeping = newHousekeeping,
        )
    }

    private suspend fun saveAddOnsToBookingModel() {
        bookingRepository.updateReservation { getReservationModelWithUpdatedAddOns() }
    }

    fun processAddOnSelection(titleRes: Int?, selectedAddOnId: String?) {
        titleRes?.let { title ->
            RoomPreferenceCategory.byTitleRes(title)?.let { category ->
                updateSelectedAddOns(category, selectedAddOnId)
            }
            updateSelection()
        }
    }

    private fun updateSelectedAddOns(category: RoomPreferenceCategory, selectedAddOnId: String?) {
        currentlySelectedAddOns.removeAll {
            it.categoryCode == category.id && (
                if (currentRoom != ALL_ROOMS) {
                    it.ordinal == currentRoom.toString()
                } else {
                    true
                }
                )
        }
        val newlySelectedAddOn = addOns[category]?.firstOrNull { it.id == selectedAddOnId }
        newlySelectedAddOn?.let { newAddOn ->
            currentlySelectedAddOns.addAll(addOnsForRooms(newAddOn))
        }
    }

    /**
     * Build the All Room / Room Selector, restore previous state
     */
    private fun buildRoomItems(): List<GenericItem> {
        return if (numberOfRooms > 1) {
            val roomItems = mutableListOf<GenericItem>(
                RoomPreferencesAllRoomsTileItem(
                    this@RoomPreferencesViewModel,
                    initialIsDisabled = currentRoom != ALL_ROOMS,
                ),
            )

            if (currentRoom != ALL_ROOMS) {
                tabSelected = currentRoom
            }

            for (i in 1..numberOfRooms) {
                roomItems += RoomPreferencesRoomTileItem(
                    roomNumber = i,
                    initialEnabled = i == currentRoom,
                    initialClickable = currentRoom != ALL_ROOMS,
                    action = this@RoomPreferencesViewModel,
                )
            }
            roomItems
        } else {
            emptyList()
        }
    }

    /**
     * Update the state of the All Room / Room selection view to reflect the current selection.
     */
    private fun updateRoomSelectionTabs() {
        currentState.roomItems.forEach { item ->
            when (item) {
                is RoomPreferencesAllRoomsTileItem -> {
                    item.setDisabled(currentRoom != ALL_ROOMS)
                }

                is RoomPreferencesRoomTileItem -> {
                    item.setClickable(currentRoom != ALL_ROOMS)
                    item.setEnabled(currentRoom != ALL_ROOMS && item.roomNumber == currentRoom)
                }
            }
        }
    }

    private fun buildSections(selection: List<RoomAddOn>): List<RoomPreferencesSection> {
        val sectionMap = linkedMapOf<Int, MutableList<RoomPreferencesUiItem>>()
        preferenceCategoryOrder.forEach { category ->
            buildCategoryItems(category, selection).forEach { item ->
                sectionMap.getOrPut(item.headerResId) { mutableListOf() }.add(item)
            }
        }
        return sectionMap.map { (headerResId, items) ->
            RoomPreferencesSection(headerResId = headerResId, items = items)
        }
    }

    private fun buildCategoryItems(
        category: RoomPreferenceCategory,
        selection: List<RoomAddOn>,
    ): List<RoomPreferencesUiItem> {
        var selectedAddons = selection.filter {
            RoomPreferenceCategory.byCategoryCode(it.categoryCode) == category
        }

        if (currentRoom != ALL_ROOMS) {
            selectedAddons = selectedAddons.filter { it.ordinal == currentRoom.toString() }
        }

        if (category == HOUSEKEEPING) {
            return buildHousekeepingItems()
        }

        return addOns[category]?.let { categoryAddOns ->
            when (category) {
                FEATHER -> buildFeatherItems(category, selectedAddons)
                REFRIGERATOR, EXTRA_TOWELS, OTHER -> buildCheckboxItems(
                    categoryAddOns,
                    category,
                    selectedAddons,
                    selection,
                )

                else -> buildPickerItems(category, categoryAddOns, selectedAddons)
            }
        } ?: emptyList()
    }

    private fun buildHousekeepingItems(): List<RoomPreferencesUiItem> = housekeepingType?.let { type ->
        val secondaryDescription = if (type.isPlanA() && numberOfNights >= NUM_DAYS_SEVEN) {
            R.string.HOUSEKEEPING_WEEKLY_TEXT
        } else {
            null
        }

        val acceptSelected = isHousekeepingAcceptSelected()
        val declineSelected = isHousekeepingDeclineSelected()

        val showShortStay = numberOfNights == NUM_DAY_ONE ||
            (numberOfNights == NUM_DAYS_TWO && type == HousekeepingType.PLAN_A_EVERY_OTHER_DAY)

        if (showShortStay) {
            listOf(
                RoomPreferencesUiItem.ShortStayMessageItem(
                    headerResId = R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
                    messageResId = R.string.HOUSEKEEPING_PREFERENCE_NO_SCHEDULED_SERVICE_BODY,
                ),
            )
        } else {
            val acceptOption = RoomPreferencesUiItem.RadioItem(
                id = "housekeeping_accept",
                headerResId = R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
                labelResId = housekeepingAcceptResId,
                descriptionResId = R.string.HOUSEKEEPING_PREFERENCE_PROVIDE_BODY,
                isSelected = acceptSelected,
                isDividerVisible = false,
                isAcceptOption = true,
            )
            val declineOption = RoomPreferencesUiItem.RadioItem(
                id = "housekeeping_decline",
                headerResId = R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
                labelResId = housekeepingDeclineResId,
                descriptionResId = R.string.HOUSEKEEPING_PREFERENCE_DO_NOT_PROVIDE_BODY,
                secondaryDescriptionResId = secondaryDescription,
                isSelected = declineSelected,
                isDividerVisible = true,
                isAcceptOption = false,
            )

            when (type) {
                HousekeepingType.PLAN_A_DAILY, HousekeepingType.PLAN_A_EVERY_OTHER_DAY -> listOf(
                    acceptOption.copy(
                        descriptionResId = type.preferenceDescription,
                        isSelected = acceptSelected,
                    ),
                    declineOption.copy(isSelected = declineSelected),
                )

                HousekeepingType.PLAN_B -> listOf(
                    declineOption.copy(isDividerVisible = false, isSelected = declineSelected),
                    acceptOption.copy(isDividerVisible = true, isSelected = acceptSelected),
                )
            }
        }
    } ?: emptyList()

    private fun isHousekeepingAcceptSelected(): Boolean {
        return if (currentRoom != ALL_ROOMS) {
            housekeepingSelections.getOrNull(currentRoom - 1) == true
        } else {
            housekeepingSelections.firstOrNull() == true
        }
    }

    private fun isHousekeepingDeclineSelected(): Boolean {
        return if (currentRoom != ALL_ROOMS) {
            housekeepingSelections.getOrNull(currentRoom - 1) != true
        } else {
            housekeepingSelections.firstOrNull() == false
        }
    }

    private fun buildFeatherItems(
        category: RoomPreferenceCategory,
        selectedAddons: List<RoomAddOn>,
    ) = listOf(
        RoomPreferencesUiItem.ToggleItem(
            id = "feather_free_room",
            headerResId = R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE,
            labelResId = category.titleRes,
            iconResId = FEATHER_FREE_ROOM.iconResId,
            isChecked = selectedAddons.isNotEmpty(),
        ),
    )

    private fun buildCheckboxItems(
        categoryAddOns: MutableList<RoomAddOn>,
        category: RoomPreferenceCategory,
        selectedAddons: List<RoomAddOn>,
        selection: List<RoomAddOn>,
    ) = categoryAddOns.mapNotNull { addOn ->
        RoomPreferences.byId(addOn.id)?.takeIf {
            it != EARLY_CHECK_IN && it != REQUEST_UPGRADE
        }?.let { pref ->
            RoomPreferencesUiItem.CheckboxItem(
                id = "checkbox_${addOn.id}",
                headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
                category = category,
                roomPreference = pref,
                labelResId = pref.textResId,
                iconResId = pref.iconResId,
                isChecked = selectedAddons.any { it.id == addOn.id },
                isEnabled = isCheckboxEnabled(addOn.id, selection),
            )
        }
    }

    private fun buildPickerItems(
        category: RoomPreferenceCategory,
        categoryAddOns: MutableList<RoomAddOn>,
        selectedAddons: List<RoomAddOn>,
    ) = listOf(
        RoomPreferencesUiItem.PickerItem(
            id = "picker_${category.id}",
            headerResId = if (category == PILLOW) {
                R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE
            } else {
                R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE
            },
            labelResId = category.titleRes,
            bodyText = categoryAddOns.firstOrNull { it.id == selectedAddons.firstOrNull()?.id }
                ?.getAppropriateDescription(contentResolver).getOrDefault(
                    contentResolver.getString(R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE),
                ).titleCase(),
        ),
    )

    private fun isCheckboxEnabled(id: String, selection: List<RoomAddOn>): Boolean {
        return when (id) {
            ROLLAWAY_BED.requestCode -> selection.none { it.id == CRIB_OR_PACK_PLAY.requestCode }
            CRIB_OR_PACK_PLAY.requestCode -> selection.none { it.id == ROLLAWAY_BED.requestCode }
            else -> true
        }
    }

    private fun disableIdForCategory(category: RoomPreferenceCategory): String? {
        val isFeatherFreeSelected = currentState.sections
            .flatMap { it.items }
            .filterIsInstance<RoomPreferencesUiItem.ToggleItem>()
            .any { it.isChecked && it.iconResId == FEATHER_FREE_ROOM.iconResId }

        return if (category == PILLOW && isFeatherFreeSelected) {
            EXTRA_FEATHER_PILLOW.requestCode
        } else {
            null
        }
    }

    private fun updateSelection() {
        updateRoomSelectionTabs()

        val selectedAddons: List<RoomAddOn> = when {
            currentRoom != ALL_ROOMS -> currentlySelectedAddOns.filter { it.ordinal == currentRoom.toString() }
            numberOfRooms > 1 -> currentlySelectedAddOns.toMutableList()
                .apply { validateAddOnSelection() }

            else -> currentlySelectedAddOns
        }

        updateState {
            copy(sections = buildSections(selection = selectedAddons))
        }
    }

    private fun saveSelection() {
        val selectedAddons = if (currentRoom == ALL_ROOMS) {
            mutableListOf()
        } else {
            currentlySelectedAddOns.filter { it.ordinal != currentRoom.toString() }.toMutableList()
        }

        currentState.sections.flatMap { it.items }.forEach { item ->
            when (item) {
                is RoomPreferencesUiItem.CheckboxItem -> {
                    if (item.isChecked) {
                        addOns[item.category]?.firstOrNull { addOn ->
                            item.roomPreference == RoomPreferences.byId(addOn.id)
                        }?.let { roomAddOn ->
                            selectedAddons.addAll(addOnsForRooms(roomAddOn))
                        }
                    }
                }

                is RoomPreferencesUiItem.PickerItem -> {
                    RoomPreferenceCategory.byTitleRes(item.labelResId)?.let { category ->
                        addOns[category]?.firstOrNull { addOn ->
                            addOn.getAppropriateDescription(contentResolver).equals(item.bodyText, true)
                        }?.let {
                            selectedAddons.addAll(addOnsForRooms(it))
                        }
                    }
                }

                is RoomPreferencesUiItem.ToggleItem -> {
                    if (item.isChecked && item.labelResId == FEATHER_FREE_ROOM.textResId) {
                        addOns[FEATHER]?.firstOrNull()?.let {
                            selectedAddons.addAll(addOnsForRooms(it))
                        }
                    }
                }

                is RoomPreferencesUiItem.RadioItem -> {
                    if (housekeepingType != null && item.isAcceptOption) {
                        val newSelection = item.isSelected
                        if (currentRoom == ALL_ROOMS) {
                            for (i in 1..numberOfRooms) {
                                housekeepingSelections[i - 1] = newSelection
                            }
                        } else {
                            housekeepingSelections[currentRoom - 1] = newSelection
                        }
                    }
                }

                is RoomPreferencesUiItem.ShortStayMessageItem -> Unit
            }
        }

        if (housekeepingType != null) {
            currentlySelectedAddOns.removeAll { isHouseKeepingAddOn(it.id) }
        }
        currentlySelectedAddOns = selectedAddons
    }

    private fun addOnsForRooms(addOn: RoomAddOn): List<RoomAddOn> =
        if (currentRoom == ALL_ROOMS) {
            mutableListOf<RoomAddOn>().apply {
                for (i in 1..numberOfRooms) {
                    this += addOn.copy(ordinal = i.toString())
                }
            }
        } else {
            listOf(addOn.copy(ordinal = currentRoom.toString()))
        }

    private fun MutableList<RoomAddOn>.validateAddOnSelection() {
        MUTUALLY_EXCLUSIVE_ADD_ONS.forEach {
            removeMutuallyExclusiveAddons(it.first, it.second)
        }
    }

    private fun MutableList<RoomAddOn>.removeMutuallyExclusiveAddons(
        firstAddOnId: String,
        secondAddOnId: String,
    ) {
        if (any { it.id == firstAddOnId } && any { it.id == secondAddOnId }) {
            val idToRemove = lastOrNull { it.id == firstAddOnId || it.id == secondAddOnId }?.id
            removeAll { it.id == idToRemove }
        }
    }

    private fun logInfo(
        methodName: String,
        message: String,
        booking: BookingModel,
    ) {
        CrashReporter.logInfo(
            tag = TRANSACTION,
            message = message,
            properties = booking.getReservationDataForReviewResMoment().apply {
                this["className"] = RoomPreferencesViewModel::class.java.simpleName
                this["methodName"] = methodName
                this["errorDescription"] = message
            },
        )
    }
}
