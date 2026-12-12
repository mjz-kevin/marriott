package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPreferenceModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRequestInclude
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.common.RoomPreferences
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.utils.RoomSubPreferencesModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesTileItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesViewModel
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class SettingsRoomPreferencesViewModelTest :
    MarriottBaseViewModelTest<SettingsRoomPreferencesState, SettingsRoomPreferencesEvents, SettingsRoomPreferencesViewModel>() {

    private val userInfoRepository: UserRepository = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: SettingsRoomPreferencesAnalytics = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    override fun viewModelProvider() = SettingsRoomPreferencesViewModel(
            userInfoRepository,
        lookupsRepository,
        contentResolver,
        analytics
    )

    override fun setup() {
        super.setup()
        mockkObject(LookupsRequestInclude)
        mockkStatic(RoomPreferences::class)
        mockkStatic(RoomPreferenceCategory::class)
        setupUserInfoMock()
        setupLookupModelMock()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized when building initial state then expect default initial state objects`() {
        //given
        setupViewModel()

        //when
        val settingsRoomPreferencesInitialState = viewModel.buildInitialState()

        //then
        with(settingsRoomPreferencesInitialState) {
            this.sectionList.isEmpty() isEqualTo true
            this.isPreferenceSaving isEqualTo false
            this.shouldEnableButton isEqualTo false
        }
    }

    @Test
    fun `given viewmodel is initialized when room preferences variant - 1 then expect preferences tile items built correctly`() {
        //given
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT1)
        )
        setupViewModel()

        //then
        val featherItem = currentState.sectionList[0].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        featherItem.checked isEqualTo true

        val accessibilityItem = currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        accessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        accessibilityItem.body isEqualTo "Mobility Accessible Room, Tub"

        val roomLocationItem = currentState.sectionList[0].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomLocationItem.labelResId isEqualTo RoomPreferenceCategory.FLOOR.titleRes
        roomLocationItem.body isEqualTo "High floor"

        val roomTypeItem = currentState.sectionList[0].items[3] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomTypeItem.labelResId isEqualTo RoomPreferenceCategory.SMOKING.titleRes
        roomTypeItem.body isEqualTo "Smoking room"

        val extraTowelsItem = currentState.sectionList[1].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        extraTowelsItem.checked isEqualTo true
        extraTowelsItem.iconResId isEqualTo RoomPreferences.EXTRA_TOWELS.iconResId
        extraTowelsItem.labelResId isEqualTo RoomPreferences.EXTRA_TOWELS.textResId

        val refrigeratorItem = currentState.sectionList[1].items[1] as SettingsRoomPreferencesTileItem.BooleanTileItem
        refrigeratorItem.checked isEqualTo true
        refrigeratorItem.iconResId isEqualTo RoomPreferences.REFRIGERATOR.iconResId
        refrigeratorItem.labelResId isEqualTo RoomPreferences.REFRIGERATOR.textResId

        val pillowItem = currentState.sectionList[1].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        pillowItem.labelResId isEqualTo RoomPreferenceCategory.PILLOW.titleRes
        pillowItem.body isEqualTo "Foam pillows"
    }

    @Test
    fun `given viewmodel is initialized when room preferences variant - 2 then expect preferences tile items built correctly`() {
        //given
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT2)
        )
        setupViewModel()

        //then
        val featherItem = currentState.sectionList[0].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        featherItem.checked isEqualTo false

        val accessibilityItem = currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        accessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        accessibilityItem.body isEqualTo "No preference"

        val roomLocationItem = currentState.sectionList[0].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomLocationItem.labelResId isEqualTo RoomPreferenceCategory.FLOOR.titleRes
        roomLocationItem.body isEqualTo "Low floor"

        val roomTypeItem = currentState.sectionList[0].items[3] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomTypeItem.labelResId isEqualTo RoomPreferenceCategory.SMOKING.titleRes
        roomTypeItem.body isEqualTo "Non-Smoking room"

        val extraTowelsItem = currentState.sectionList[1].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        extraTowelsItem.checked isEqualTo true
        extraTowelsItem.iconResId isEqualTo RoomPreferences.EXTRA_TOWELS.iconResId
        extraTowelsItem.labelResId isEqualTo RoomPreferences.EXTRA_TOWELS.textResId

        val refrigeratorItem = currentState.sectionList[1].items[1] as SettingsRoomPreferencesTileItem.BooleanTileItem
        refrigeratorItem.checked isEqualTo true
        refrigeratorItem.iconResId isEqualTo RoomPreferences.REFRIGERATOR.iconResId
        refrigeratorItem.labelResId isEqualTo RoomPreferences.REFRIGERATOR.textResId

        val pillowItem = currentState.sectionList[1].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        pillowItem.labelResId isEqualTo RoomPreferenceCategory.PILLOW.titleRes
        pillowItem.body isEqualTo "Extra foam pillows"
    }

    @Test
    fun `given viewmodel is initialized when room preferences variant - 3 then expect preferences tile items built correctly`() {
        //given
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT3)
        )
        setupViewModel()

        //then
        val featherItem = currentState.sectionList[0].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        featherItem.checked isEqualTo false

        val accessibilityItem = currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        accessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        accessibilityItem.body isEqualTo "No preference"

        val roomLocationItem = currentState.sectionList[0].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomLocationItem.labelResId isEqualTo RoomPreferenceCategory.FLOOR.titleRes
        roomLocationItem.body isEqualTo "No preference"

        val roomTypeItem = currentState.sectionList[0].items[3] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomTypeItem.labelResId isEqualTo RoomPreferenceCategory.SMOKING.titleRes
        roomTypeItem.body isEqualTo "No preference"

        val extraTowelsItem = currentState.sectionList[1].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        extraTowelsItem.checked isEqualTo true
        extraTowelsItem.iconResId isEqualTo RoomPreferences.EXTRA_TOWELS.iconResId
        extraTowelsItem.labelResId isEqualTo RoomPreferences.EXTRA_TOWELS.textResId

        val refrigeratorItem = currentState.sectionList[1].items[1] as SettingsRoomPreferencesTileItem.BooleanTileItem
        refrigeratorItem.checked isEqualTo true
        refrigeratorItem.iconResId isEqualTo RoomPreferences.REFRIGERATOR.iconResId
        refrigeratorItem.labelResId isEqualTo RoomPreferences.REFRIGERATOR.textResId

        val pillowItem = currentState.sectionList[1].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        pillowItem.labelResId isEqualTo RoomPreferenceCategory.PILLOW.titleRes
        pillowItem.body isEqualTo "Extra feather pillows"
    }

    @Test
    fun `given viewmodel is initialized when room preferences variant - 4 then expect preferences tile items built correctly`() {
        //given
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT4)
        )
        setupViewModel()

        //then
        val featherItem = currentState.sectionList[0].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        featherItem.checked isEqualTo false

        val accessibilityItem = currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        accessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        accessibilityItem.body isEqualTo "No preference"

        val roomLocationItem = currentState.sectionList[0].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomLocationItem.labelResId isEqualTo RoomPreferenceCategory.FLOOR.titleRes
        roomLocationItem.body isEqualTo "No preference"

        val roomTypeItem = currentState.sectionList[0].items[3] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomTypeItem.labelResId isEqualTo RoomPreferenceCategory.SMOKING.titleRes
        roomTypeItem.body isEqualTo "Smoking room"

        val extraTowelsItem = currentState.sectionList[1].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        extraTowelsItem.checked isEqualTo true
        extraTowelsItem.iconResId isEqualTo RoomPreferences.EXTRA_TOWELS.iconResId
        extraTowelsItem.labelResId isEqualTo RoomPreferences.EXTRA_TOWELS.textResId

        val refrigeratorItem = currentState.sectionList[1].items[1] as SettingsRoomPreferencesTileItem.BooleanTileItem
        refrigeratorItem.checked isEqualTo true
        refrigeratorItem.iconResId isEqualTo RoomPreferences.REFRIGERATOR.iconResId
        refrigeratorItem.labelResId isEqualTo RoomPreferences.REFRIGERATOR.textResId

        val pillowItem = currentState.sectionList[1].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        pillowItem.labelResId isEqualTo RoomPreferenceCategory.PILLOW.titleRes
        pillowItem.body isEqualTo "Foam pillows"
    }

    @Test
    fun `given viewmodel is initialized when room preferences variant - 5 then expect preferences tile items built correctly`() {
        //given
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT5)
        )
        setupViewModel()

        //then
        val featherItem = currentState.sectionList[0].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        featherItem.checked isEqualTo false

        val accessibilityItem = currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        accessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        accessibilityItem.body isEqualTo "No preference"

        val roomLocationItem = currentState.sectionList[0].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomLocationItem.labelResId isEqualTo RoomPreferenceCategory.FLOOR.titleRes
        roomLocationItem.body isEqualTo "No preference"

        val roomTypeItem = currentState.sectionList[0].items[3] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomTypeItem.labelResId isEqualTo RoomPreferenceCategory.SMOKING.titleRes
        roomTypeItem.body isEqualTo "No preference"

        val extraTowelsItem = currentState.sectionList[1].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        extraTowelsItem.checked isEqualTo false
        extraTowelsItem.iconResId isEqualTo RoomPreferences.EXTRA_TOWELS.iconResId
        extraTowelsItem.labelResId isEqualTo RoomPreferences.EXTRA_TOWELS.textResId

        val refrigeratorItem = currentState.sectionList[1].items[1] as SettingsRoomPreferencesTileItem.BooleanTileItem
        refrigeratorItem.checked isEqualTo false
        refrigeratorItem.iconResId isEqualTo RoomPreferences.REFRIGERATOR.iconResId
        refrigeratorItem.labelResId isEqualTo RoomPreferences.REFRIGERATOR.textResId

        val pillowItem = currentState.sectionList[1].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        pillowItem.labelResId isEqualTo RoomPreferenceCategory.PILLOW.titleRes
        pillowItem.body isEqualTo "No preference"
    }

    @Test
    fun `given viewmodel is initialized when room preferences is empty then expect preferences tile items built correctly`() {
        //given
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        setupViewModel()

        //then
        val featherItem = currentState.sectionList[0].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        featherItem.checked isEqualTo false

        val accessibilityItem = currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        accessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        accessibilityItem.body isEqualTo "No preference"

        val roomLocationItem = currentState.sectionList[0].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomLocationItem.labelResId isEqualTo RoomPreferenceCategory.FLOOR.titleRes
        roomLocationItem.body isEqualTo "No preference"

        val roomTypeItem = currentState.sectionList[0].items[3] as SettingsRoomPreferencesTileItem.PickerTileItem
        roomTypeItem.labelResId isEqualTo RoomPreferenceCategory.SMOKING.titleRes
        roomTypeItem.body isEqualTo "No preference"

        val extraTowelsItem = currentState.sectionList[1].items[0] as SettingsRoomPreferencesTileItem.BooleanTileItem
        extraTowelsItem.checked isEqualTo false
        extraTowelsItem.iconResId isEqualTo RoomPreferences.EXTRA_TOWELS.iconResId
        extraTowelsItem.labelResId isEqualTo RoomPreferences.EXTRA_TOWELS.textResId

        val refrigeratorItem = currentState.sectionList[1].items[1] as SettingsRoomPreferencesTileItem.BooleanTileItem
        refrigeratorItem.checked isEqualTo false
        refrigeratorItem.iconResId isEqualTo RoomPreferences.REFRIGERATOR.iconResId
        refrigeratorItem.labelResId isEqualTo RoomPreferences.REFRIGERATOR.textResId

        val pillowItem = currentState.sectionList[1].items[2] as SettingsRoomPreferencesTileItem.PickerTileItem
        pillowItem.labelResId isEqualTo RoomPreferenceCategory.PILLOW.titleRes
        pillowItem.body isEqualTo "No preference"
    }

    @Test
    fun `given viewmodel is initialized and user room preferences is available when requesting for update sub preferences state then expect body correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT4)
        )
        setupViewModel()

        //Before update the sub preference state
        val preUpdateAccessibilityItem =
                currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        preUpdateAccessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        preUpdateAccessibilityItem.body isEqualTo "No preference"

        //when
        viewModel.updateSubPrefState(RoomPreferenceCategory.ACCESSIBILITY.titleRes, "A5")

        //then
        val postUpdateAccessibilityItem =
                currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        postUpdateAccessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        postUpdateAccessibilityItem.body isEqualTo "Mobility Accessible Room, Tub"
    }

    @Test
    fun `given viewmodel is initialized and user room preferences is available when requesting for update sub preferences state and selectedAddOnId = {null} then expect body correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT4)
        )
        setupViewModel()

        //Before update the sub preference state
        val preUpdateAccessibilityItem =
                currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        preUpdateAccessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        preUpdateAccessibilityItem.body isEqualTo "No preference"

        //when
        viewModel.updateSubPrefState(RoomPreferenceCategory.ACCESSIBILITY.titleRes, null)

        //then
        val postUpdateAccessibilityItem =
                currentState.sectionList[0].items[1] as SettingsRoomPreferencesTileItem.PickerTileItem
        postUpdateAccessibilityItem.labelResId isEqualTo RoomPreferenceCategory.ACCESSIBILITY.titleRes
        postUpdateAccessibilityItem.body isEqualTo "No preference"
    }

    @Test
    fun `given viewmodel is initialized when picker tile item clicked for requesting the labelResId and bodyText where room preference category = {ACCESSIBILITY} then expect to trigger EditRoomPreference event`() {
        //given
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT1)
        )
        setupViewModel()

        //when
        viewModel.onTileClicked(currentState.sectionList[0].items[1])

        //then
        verifyEvent(
                SettingsRoomPreferencesEvents.NavigateEditRoomPreference(
                        titleRes = RoomPreferenceCategory.ACCESSIBILITY.titleRes,
                        selectedId = "A5",
                        addOns = mutableListOf(
                                RoomSubPreferencesModel(
                                        "A5",
                                    "Wheelchair-accessible room",
                                        "Mobility Accessible Room, Tub",
                                    "accessibility"
                                )
                        )
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when picker tile item clicked for requesting the labelResId and bodyText where room preference category should be any except ACCESSIBILITY then expect to trigger EditRoomPreference event`() {
        //given
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT1)
        )
        setupViewModel()

        //when
        viewModel.onTileClicked(viewModel.viewState.value!!.sectionList[0].items[2])

        //then
        verifyEvent(
                SettingsRoomPreferencesEvents.NavigateEditRoomPreference(
                        titleRes = RoomPreferenceCategory.FLOOR.titleRes,
                        selectedId = "H1",
                        addOns = mutableListOf(
                                RoomSubPreferencesModel(
                                        "H1",
                                    "High floor",
                                        "High floor",
                                    "floor"
                                ),
                                RoomSubPreferencesModel(
                                        "L2",
                                    "Low floor",
                                        "Low floor",
                                    "floor"
                                ),
                                RoomSubPreferencesModel(
                                        "N1",
                                    "Near elevator",
                                        "Near elevator",
                                    "floor"
                                ),
                                RoomSubPreferencesModel(
                                        "NP",
                                    "No preference",
                                        "No preference",
                                    "floor"
                                )
                        )
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when clicked on back button then expect event for back navigation`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(SettingsRoomPreferencesEvents.NavigateBack)
    }

    @Test
    fun `given viewmodel is initialized when clicked on save preference button then expect LoadingState as loading and isPreferenceSaving is correctly updated in currentState`() {
        //given
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT1)
        )
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_EXTRA_TOWELS
            )
        } returns "Extra towels"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_REFRIGERATOR
            )
        } returns "Refrigerator"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM
            )
        } returns "Feather-free room"
        every { authManager.customerIdOrEmpty } returns "customerId"
        coEvery { userInfoRepository.updateRoomPreferences(any()) } returns flowOf(
                LoadingState.Loading(Unit)
        )
        setupViewModel()

        //when
        viewModel.savePreferences()

        //then
        currentState.isPreferenceSaving isEqualTo true
    }

    @Test
    fun `given viewmodel is initialized when clicked on save preference button then expect Success API response and respective success event trigger`() {
        //given
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT1)
        )
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_EXTRA_TOWELS
            )
        } returns "Extra towels"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_REFRIGERATOR
            )
        } returns "Refrigerator"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM
            )
        } returns "Feather-free room"
        every {
            contentResolver.getString(
                    R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT
            )
        } returns "Profile updated."
        every {
            contentResolver.getString(
                    R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT
            )
        } returns "Your changes have been saved."
        every { authManager.customerIdOrEmpty } returns "customerId"
        coEvery { userInfoRepository.updateRoomPreferences(any()) } returns flowOf(
                LoadingState.Success(Unit)
        )
        setupViewModel()

        //when
        viewModel.savePreferences()

        //then
        currentState.isPreferenceSaving isEqualTo false
        verifyEvent(
                SettingsRoomPreferencesEvents.SavingSuccess(
                        "Profile updated.\nYour changes have been saved."
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when clicked on save preference button then expect Failure API response and respective saving error event trigger`() {
        //given
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(UserPreferencesVariant.VARIANT1)
        )
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE
            )
        } returns "No preference"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_EXTRA_TOWELS
            )
        } returns "Extra towels"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_REFRIGERATOR
            )
        } returns "Refrigerator"
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM
            )
        } returns "Feather-free room"
        every { authManager.customerIdOrEmpty } returns "customerId"
        coEvery { userInfoRepository.updateRoomPreferences(any()) } returns flowOf(
                LoadingState.Error(error = ApiError(message = "error to saving the preferences"))
        )
        setupViewModel()

        //when
        viewModel.savePreferences()

        //then
        currentState.isPreferenceSaving isEqualTo false
        verifyEvent(SettingsRoomPreferencesEvents.SavingError("error to saving the preferences"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on save preference button then expect saving error event trigger`() {
        //given
        setupUserInfoMock(
                roomPreferences = buildUserRoomPreferences(
                        UserPreferencesVariant.VARIANT1,
                    isExtraFeatherPillow = true
                )
        )
        every {
            contentResolver.getString(
                    R.string.ROOM_FEATHER_FREE_ROOM_OPTION_ERROR
            )
        } returns "Extra feather pillow and Feather free room cannot co-exist"
        setupViewModel()

        //when
        viewModel.savePreferences()

        //then
        verifyEvent(
                SettingsRoomPreferencesEvents.SavingError(
                        "Extra feather pillow and Feather free room cannot co-exist"
                )
        )
    }

    private fun setupUserInfoMock(
            userInfoModel: UserInfoModel? = null,
            roomPreferences: List<UserPreferenceModel> = buildUserRoomPreferences(
                    UserPreferencesVariant.DEFAULT
            )
    ) {
        every { userInfoRepository.userInfo } returns mockCustomerModelStateSuccess(
                userInfoModel ?: defaultData<UserInfoModel>().copy(
                        customerId = "customerId",
                        roomPreferences = roomPreferences
                )
        )
    }

    private fun setupLookupModelMock() {
        every { lookupsRepository.accessibilityTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        typeId = LookupsRequestInclude.ACCESSIBILITY,
                        dataItemList = buildAccessibilityDataItems(),
                        label = "Accessibility"
                )
        )
        every { lookupsRepository.roomLocation } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        typeId = LookupsRequestInclude.ROOM_ATTRIBUTE_LOCATION,
                        dataItemList = buildRoomLocationDataItems(),
                        label = "Location Types"
                )
        )
        every { lookupsRepository.roomTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        typeId = LookupsRequestInclude.ROOM_ATTRIBUTE_SMOKING,
                        dataItemList = buildRoomTypeDataItems(),
                        label = "Smoking Types"
                )
        )
        every { lookupsRepository.pillowTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        typeId = LookupsRequestInclude.PILLOW_TYPES,
                        dataItemList = buildPillowTypeDataItems(),
                        label = "Pillow Types"
                )
        )
    }

    private fun buildUserRoomPreferences(
            variant: UserPreferencesVariant,
        isExtraFeatherPillow: Boolean = false
    ) = when (variant) {
        UserPreferencesVariant.VARIANT1 -> {
            listOf(
                    buildPreferenceDataItem("B5", "Feather-free Room", "feather"),
                    buildPreferenceDataItem("E6", "Extra towels", "toiletry"),
                    buildPreferenceDataItem("R4", "Refrigerator", "amenity"),
                    buildPreferenceDataItem("H1", "High floor", "floor"),
                    buildPreferenceDataItem("S7", "Smoking room", "smoking"),
                    buildPreferenceDataItem(
                            if (isExtraFeatherPillow) "V9" else "F2",
                            if (isExtraFeatherPillow) "Extra feather pillows" else "Foam pillows",
                            "pillow"
                    ),
                    buildPreferenceDataItem("A5", "Mobility Accessible Room, Tub", "accessibility"),
            )
        }

        UserPreferencesVariant.VARIANT2 -> {
            listOf(
                    buildPreferenceDataItem("E6", "Extra towels", "toiletry"),
                    buildPreferenceDataItem("R4", "Refrigerator", "amenity"),
                    buildPreferenceDataItem("L2", "Low floor", "floor"),
                    buildPreferenceDataItem("N3", "Non-Smoking room", "smoking"),
                    buildPreferenceDataItem("Y2", "Extra foam pillows", "pillow"),
            )
        }

        UserPreferencesVariant.VARIANT3 -> {
            listOf(
                    buildPreferenceDataItem("E6", "Extra towels", "toiletry"),
                    buildPreferenceDataItem("R4", "Refrigerator", "amenity"),
                    buildPreferenceDataItem("NP", "No preference", "floor"),
                    buildPreferenceDataItem("NP", "No preference", "smoking"),
                    buildPreferenceDataItem("V9", "Extra feather pillows", "pillow"),
            )
        }

        UserPreferencesVariant.VARIANT4 -> {
            listOf(
                    buildPreferenceDataItem("E6", "Extra towels", "toiletry"),
                    buildPreferenceDataItem("R4", "Refrigerator", "amenity"),
                    buildPreferenceDataItem("S7", "Smoking room", "smoking"),
                    buildPreferenceDataItem("F2", "Foam pillows", "pillow"),
            )
        }

        UserPreferencesVariant.VARIANT5 -> {
            listOf(
                    buildPreferenceDataItem("NP", "No preference", "smoking"),
                    buildPreferenceDataItem("NP", "No preference", "pillow"),
            )
        }

        UserPreferencesVariant.DEFAULT -> {
            emptyList()
        }
    }

    private fun buildAccessibilityDataItems() = listOf(
            buildLookupDataItem(
                    "A5",
                "Wheelchair-accessible room",
                "Mobility Accessible Room, Tub"
            ),
    )

    private fun buildRoomLocationDataItems() = listOf(
            buildLookupDataItem("H1", "High floor", "High floor"),
            buildLookupDataItem("L2", "Low floor", "Low floor"),
            buildLookupDataItem("N1", "Near elevator", "Near elevator"),
            buildLookupDataItem("NP", "No preference", "No preference"),
    )

    private fun buildRoomTypeDataItems() = listOf(
            buildLookupDataItem("N3", "Non-smoking", "Non-smoking"),
            buildLookupDataItem("S7", "Smoking", "Smoking"),
            buildLookupDataItem("NP", "No preference", "No preference"),
    )

    private fun buildPillowTypeDataItems() = listOf(
            buildLookupDataItem("F2", "Foam pillows", "Foam pillows"),
            buildLookupDataItem("Y2", "Extra foam pillows", "Extra foam pillows"),
            buildLookupDataItem("V9", "Extra feather pillows", "Extra feather pillows"),
            buildLookupDataItem("NP", "No preference (feather pillows standard)", "No preference"),
    )

    private fun buildPreferenceDataItem(id: String, description: String, categoryCode: String) =
            defaultData<UserPreferenceModel>().copy(
                    id = id,
                    description = description,
                    categoryCode = categoryCode
            )

    private fun buildLookupDataItem(code: String, label: String, description: String) =
            defaultData<DataItem>().copy(
                    code = code,
                    label = label,
                    description = description
            )

    private enum class UserPreferencesVariant {
        VARIANT1,
        VARIANT2,
        VARIANT3,
        VARIANT4,
        VARIANT5,
        DEFAULT
    }
}
