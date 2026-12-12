package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.user.UserPreferenceModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.booking.common.ImportantPreferenceType.NP_TYPE
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.ACCESSIBILITY
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.EXTRA_TOWELS
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.FEATHER
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.FLOOR
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.PILLOW
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.REFRIGERATOR
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.SMOKING
import com.marriott.mrt.v10.features.booking.common.RoomPreferences
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.utils.RoomSubPreferencesModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsRoomPreferencesViewModel @Inject constructor(
        private val userInfoRepository: UserRepository,
        private val lookupsRepository: LookupsRepository,
        private val contentResolver: MRTContentResolver,
        analytics: SettingsRoomPreferencesAnalytics
) : MarriottBaseViewModel<SettingsRoomPreferencesState, SettingsRoomPreferencesEvents>(analytics) {

    private val addOns =
            mutableMapOf<RoomPreferenceCategory, MutableList<RoomSubPreferencesModel>>()

    init {

        viewModelScope.launch {

            //Get user preferred preferences
            val userInfoRepoJob = async {
                userInfoRepository.userInfo.observeUser().filterSuccessfulValues()
                        .first()
            }

            //Get Available Accessibility Types
            val accessibilityJob = async {
                lookupsRepository.accessibilityTypes.observeLookup().filterSuccessfulValues()
                        .first()
            }

            //Get Available Room Location Types
            val roomLocationJob = async {
                lookupsRepository.roomLocation.observeLookup().filterSuccessfulValues()
                        .first()
            }

            //Get Available Room Types
            val roomTypeJob = async {
                lookupsRepository.roomTypes.observeLookup().filterSuccessfulValues()
                        .first()
            }

            //Get Available Pillow Types
            val pillowTypesJob = async {
                lookupsRepository.pillowTypes.observeLookup().filterSuccessfulValues()
                        .first()
            }

            val userInfoModel = userInfoRepoJob.await()

            //Create AddOns list
            userInfoModel.roomPreferences.forEach {
                when (it.id) {
                    RoomPreferences.EXTRA_TOWELS.requestCode -> addOns.getOrPut(EXTRA_TOWELS) {
                        mutableListOf()
                    } += RoomSubPreferencesModel(
                            code = it.id,
                            description = it.description,
                            categoryCode = EXTRA_TOWELS.id
                    )

                    RoomPreferences.REFRIGERATOR.requestCode -> addOns.getOrPut(REFRIGERATOR) {
                        mutableListOf()
                    } += RoomSubPreferencesModel(
                            code = it.id,
                            description = it.description,
                            categoryCode = REFRIGERATOR.id
                    )
                }
            }

            val accessibilityTypes = accessibilityJob.await()
            val roomLocationTypes = roomLocationJob.await()
            val roomTypes = roomTypeJob.await()
            val pillowTypes = pillowTypesJob.await()

            accessibilityTypes.dataItemList.buildLinkOutData(
                    ACCESSIBILITY, userInfoModel.roomPreferences
            )
            roomLocationTypes.dataItemList.buildLinkOutData(FLOOR)
            roomTypes.dataItemList.buildLinkOutData(SMOKING)
            pillowTypes.dataItemList.buildLinkOutData(PILLOW)

            updateState {
                copy(
                        sectionList = buildSections(userInfoModel.roomPreferences),
                        shouldEnableButton = true
                )
            }
        }

    }

    fun updateSubPrefState(labelResId: Int, selectedAddOnId: String?) {
        val category = RoomPreferenceCategory.byTitleRes(labelResId) ?: return
        val newDescription =
                addOns[category]?.firstOrNull { it.code == selectedAddOnId }?.description

        updateState {
            copy(
                    sectionList = currentState.sectionList.map { section ->
                        // find the section that contains the item that needs to be updated
                        section.items.filterIsInstance<SettingsRoomPreferencesTileItem.PickerTileItem>()
                                .find { it.labelResId == labelResId }?.let { itemToUpdate ->
                                    section.copy(
                                            items = section.items.map {
                                                // find the item that needs to be udpated and copy it with the new value, use the old items for all other instances
                                                if (it == itemToUpdate) {
                                                    itemToUpdate.copy(
                                                            body = newDescription?.ifEmpty { null }
                                                                    .getOrDefault(
                                                                            contentResolver.getString(
                                                                                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
                                                                            )
                                                                    )
                                                    )
                                                } else it
                                            }
                                    )
                                } ?: section
                    }
            )
        }
    }

    fun onTileClicked(tileItem: SettingsRoomPreferencesTileItem) {
        if (tileItem is SettingsRoomPreferencesTileItem.PickerTileItem) {
            sendEvent(
                    RoomPreferenceCategory.byTitleRes(tileItem.labelResId).let { category ->
                        SettingsRoomPreferencesEvents.NavigateEditRoomPreference(
                                titleRes = tileItem.labelResId,
                                selectedId = getSelectedPreferenceCode(category, tileItem.body),
                                addOns = addOns[category] ?: mutableListOf()
                        )
                    }
            )
            return
        }

        updateState {
            copy(
                    sectionList = currentState.sectionList.map { section ->
                        section.items.find { it == tileItem }?.let { item ->
                            section.copy(
                                    items = section.items.map {
                                        if (it == item) {
                                            when (item) {
                                                is SettingsRoomPreferencesTileItem.BooleanTileItem -> item.copy(
                                                        checked = !item.checked
                                                )
                                                else -> item
                                            }
                                        } else it
                                    }
                            )
                        } ?: section
                    }
            )
        }
    }

    private fun buildSections(
            selected: List<UserPreferenceModel>
    ): List<SettingsRoomPreferencesSection> {
        fun List<UserPreferenceModel>.filterCategory(
                category: RoomPreferenceCategory
        ): List<UserPreferenceModel> {
            return this.filter {
                RoomPreferenceCategory.byCategoryCode(
                        it.categoryCode
                ) == category
            }
        }

        fun List<UserPreferenceModel>.findDescription(category: RoomPreferenceCategory): String {
            return this.filterCategory(category)
                    .firstOrNull { it.description.isNotEmpty() }?.description.getOrDefault(
                            contentResolver.getString(R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE)
                    )
        }

        val roomOptionsSection = SettingsRoomPreferencesSection(
                R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE,
                listOf(
                        SettingsRoomPreferencesTileItem.BooleanTileItem(
                                R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM,
                                selected.filterCategory(FEATHER).isNotEmpty(),
                                R.drawable.ic_feather_free_10,
                                useToggle = true
                        ),
                        SettingsRoomPreferencesTileItem.PickerTileItem(
                                ACCESSIBILITY.titleRes,
                                selected.findDescription(ACCESSIBILITY)
                        ),
                        SettingsRoomPreferencesTileItem.PickerTileItem(
                                FLOOR.titleRes,
                                selected.findDescription(FLOOR)
                        ),
                        SettingsRoomPreferencesTileItem.PickerTileItem(
                                SMOKING.titleRes,
                                selected.findDescription(SMOKING)
                        )
                )
        )
        val otherPreferencesSection = SettingsRoomPreferencesSection(
                R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
                listOf(
                        SettingsRoomPreferencesTileItem.BooleanTileItem(
                                RoomPreferences.EXTRA_TOWELS.textResId,
                                selected.filterCategory(EXTRA_TOWELS).isNotEmpty(),
                                RoomPreferences.EXTRA_TOWELS.iconResId
                        ),
                        SettingsRoomPreferencesTileItem.BooleanTileItem(
                                RoomPreferences.REFRIGERATOR.textResId,
                                selected.filterCategory(REFRIGERATOR).isNotEmpty(),
                                RoomPreferences.REFRIGERATOR.iconResId
                        ),
                        SettingsRoomPreferencesTileItem.PickerTileItem(
                                PILLOW.titleRes,
                                selected.findDescription(PILLOW)
                        )
                )
        )

        return listOf(roomOptionsSection, otherPreferencesSection)
    }

    override fun buildInitialState(): SettingsRoomPreferencesState = SettingsRoomPreferencesState()

    fun onBackClicked() {
        sendEvent(SettingsRoomPreferencesEvents.NavigateBack)
    }

    //Create AddOns list
    private fun List<DataItem>.buildLinkOutData(
            category: RoomPreferenceCategory,
            selectedPreferences: List<UserPreferenceModel>? = null
    ) {
        forEach { dataItem ->
            addOns.getOrPut(category) {
                mutableListOf()
            } += RoomSubPreferencesModel(
                    dataItem.code,
                    dataItem.label,
                    getLinkOutDataItemDescription(
                            dataItem,
                            category,
                            selectedPreferences
                    ),
                    category.id
            )
        }
    }

    /**
     * Catch the edited preferences and update to api. Once finished close the screen.
     */
    fun savePreferences() {
        viewModelScope.launch {
            //Get the edited user room preferences list
            val userPreferenceModelList = mutableListOf<UserPreferenceModel>().apply {
                currentState.sectionList.flatMap { it.items }.forEach { item ->
                    when (item) {
                        is SettingsRoomPreferencesTileItem.PickerTileItem -> {
                            RoomPreferenceCategory.byTitleRes(item.labelResId).let { category ->
                                addOns[category]?.firstOrNull { model ->
                                    model.description.equals(item.body, true) &&
                                            item.body != contentResolver.getString(
                                            R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
                                    )
                                }?.let {
                                    add(
                                            UserPreferenceModel(
                                                    it.code,
                                                    it.description.getOrDefault(),
                                                    it.categoryCode.getOrDefault()
                                            )
                                    )
                                    return@forEach
                                }

                                addOns[category]?.firstOrNull { model ->
                                    item.body.getOrDefault()
                                            .filter { !it.isWhitespace() }.contains(
                                                    model.description.getOrDefault()
                                                            .filter { !it.isWhitespace() }
                                            ) &&
                                            item.body != contentResolver.getString(
                                            R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
                                    )
                                }?.let {
                                    add(
                                            UserPreferenceModel(
                                                    it.code,
                                                    it.description.getOrDefault(),
                                                    it.categoryCode.getOrDefault()
                                            )
                                    )
                                    return@forEach
                                }
                            }
                        }

                        is SettingsRoomPreferencesTileItem.BooleanTileItem -> {
                            if (item.checked) {
                                RoomPreferenceCategory.byTitleRes(item.labelResId)
                                        ?.let { category ->
                                            RoomPreferences.byTextRes(category.titleRes)
                                                    ?.let { pref ->
                                                        add(
                                                                UserPreferenceModel(
                                                                        pref.requestCode,
                                                                        contentResolver.getString(
                                                                                category.titleRes
                                                                        ),
                                                                        category.id.getOrDefault()
                                                                )
                                                        )
                                                    }
                                        }
                            }
                        }
                    }
                }
            }

            val featherItem = currentState.sectionList.flatMap { it.items }
                    .find { it.labelResId == R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM } as? SettingsRoomPreferencesTileItem.BooleanTileItem
            val isExtraFeatherPillow: Boolean = userPreferenceModelList.any {
                it.id == RoomPreferences.EXTRA_FEATHER_PILLOW.requestCode
            }

            if (featherItem?.checked == true && isExtraFeatherPillow) {
                sendEvent(
                        SettingsRoomPreferencesEvents.SavingError(
                                contentResolver.getString(
                                        R.string.ROOM_FEATHER_FREE_ROOM_OPTION_ERROR
                                )
                        )
                )
            } else {
                userInfoRepository.updateRoomPreferences(
                        preferences = userPreferenceModelList
                ).collect {
                    updatePreferenceState(it)
                }
            }
        }
    }

    private fun updatePreferenceState(loadingState: LoadingState<Unit>) {
        when (loadingState) {
            is LoadingState.Loading -> {
                updateState {
                    copy(isPreferenceSaving = true)
                }
            }

            is LoadingState.Success -> {
                updateState {
                    copy(isPreferenceSaving = false)
                }
                sendEvent(
                        SettingsRoomPreferencesEvents.SavingSuccess(
                                contentResolver.getString(
                                        R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT
                                ) + "\n" + contentResolver.getString(
                                        R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT
                                )
                        )
                )
            }

            is LoadingState.Error -> {
                updateState {
                    copy(isPreferenceSaving = false)
                }
                sendEvent(SettingsRoomPreferencesEvents.SavingError(loadingState.error?.message))
            }
        }
    }

    /**
     * Return description content of the User Preference.
     *
     * There are cases where User Preference category code do not exactly match
     * User Room Preference category code. In this case, User Preference category code shall
     * be compared to User Room Preference ID to get the correct description content.
     *
     * @param dataItem the data item
     * @param category the Room Preference category
     * @param selectedPreferences the selected User Preference
     */
    private fun getLinkOutDataItemDescription(
            dataItem: DataItem,
            category: RoomPreferenceCategory,
            selectedPreferences: List<UserPreferenceModel>?
    ): String? {
        return if (category == ACCESSIBILITY) {
            val selectedAddOn = selectedPreferences?.filter { preference ->
                RoomPreferenceCategory.byCategoryCode(preference.categoryCode) == category
            }?.firstOrNull { preference ->
                preference.description.isNotEmpty()
            }
            selectedAddOn?.description ?: dataItem.description
        } else {
            dataItem.description
        }
    }

    /**
     *  Return selected preference code else return NP (No preference).
     *
     *  @param category: User Selected preference category
     *  @param bodyText: body text of selected preference
     */
    private fun getSelectedPreferenceCode(
            category: RoomPreferenceCategory?, bodyText: String
    ): String =
            if (category == ACCESSIBILITY) {
                /**
                 * This logic is required because lookup data and user room preferences data for accessibility
                 * description contents are not matching.
                 */
                addOns[ACCESSIBILITY]?.firstOrNull {
                    bodyText.contains(
                            contentResolver.getString(R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE)
                    ).not()
                }?.code ?: NP_TYPE.code
            } else {
                addOns[category]?.firstOrNull {
                    it.description.equals(bodyText, true)
                }?.code ?: addOns[category]?.firstOrNull { model ->
                    bodyText.filter { !it.isWhitespace() }.contains(
                            model.description.getOrDefault().filter { !it.isWhitespace() }
                    )
                }?.code ?: NP_TYPE.code
            }

}
