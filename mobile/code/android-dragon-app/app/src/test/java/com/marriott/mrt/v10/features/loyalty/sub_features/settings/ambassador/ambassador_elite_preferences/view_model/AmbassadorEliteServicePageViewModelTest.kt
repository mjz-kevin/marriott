package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador.ambassador_elite_preferences.view_model

import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.HotelBrand
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServiceAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServicePageEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServicePageState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServicePageViewModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.mockCustomerModelStateError
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateError
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class AmbassadorEliteServicePageViewModelTest :
    MarriottBaseViewModelTest<AmbassadorEliteServicePageState, AmbassadorEliteServicePageEvent, AmbassadorEliteServicePageViewModel>() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: AmbassadorEliteServiceAnalytics = mockk(relaxed = true)
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository =
            mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)

    private val EXPECTED_BRANDS_TOTAL_SIZE = 35

    override fun viewModelProvider() = AmbassadorEliteServicePageViewModel(
            authManager,
            analytics,
            ambassadorPreferencesRepository,
            configRepository
    )

    override fun setup() {
        super.setup()
        mockkStatic(HotelBrand::class)
        mockkStatic(BrandInfo::class)
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        setupAmbassadorServicePreferencesMockData()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized when building the initial state then expect objects correctly updated on state`() {
        //given
        setupViewModel()

        //when
        val ambassadorEliteServicePageState = viewModel.buildInitialState()

        //then
        with(ambassadorEliteServicePageState) {
            this.isSaveButtonLoading isEqualTo false
        }
    }

    @Test
    fun `given viewmodel is initialized when ambassador preferences list is available then expect AmbassadorEliteServiceContactMethodItem`() {
        //given
        setupViewModel()

        //then
        currentState.contactMethodList[0].label
        currentState.contactMethodList[0].label isEqualTo "Email"
        currentState.contactMethodList[0].code isEqualTo "EML"
        currentState.contactMethodList[0].selected isEqualTo false

        currentState.contactMethodList[1].label isEqualTo "Phone"
        currentState.contactMethodList[1].code isEqualTo "PH"
        currentState.contactMethodList[1].selected isEqualTo true

        currentState.contactMethodList[2].label isEqualTo "Both"
        currentState.contactMethodList[2].code isEqualTo "BOTH"
        currentState.contactMethodList[2].selected isEqualTo false

        currentState.contactMethodList[3].label isEqualTo "I prefer not to be contacted"
        currentState.contactMethodList[3].code isEqualTo "NC"
        currentState.contactMethodList[3].selected isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized when ambassador preferences list is available then expect AmbassadorEliteServiceContactTimeItem`() {
        //given
        setupViewModel()

        //then
        currentState.contactTimeList[0].label isEqualTo "Morning"
        currentState.contactTimeList[0].code isEqualTo "MOR"
        currentState.contactTimeList[0].isChecked isEqualTo true

        currentState.contactTimeList[1].label isEqualTo "Afternoon"
        currentState.contactTimeList[1].code isEqualTo "AFT"
        currentState.contactTimeList[1].isChecked isEqualTo true

        currentState.contactTimeList[2].label isEqualTo "Evening"
        currentState.contactTimeList[2].code isEqualTo "EVE"
        currentState.contactTimeList[2].isChecked isEqualTo true
    }

    @Test
    fun `given viewmodel is initialized when ambassador preferences list is available then expect AmbassadorEliteHotelBrandTabItem for Business Travel`() {
        //given
        setupViewModel()

        //then
        currentState.hotelBrandList.size isEqualTo EXPECTED_BRANDS_TOTAL_SIZE
        currentState.hotelBrandList[0].name isEqualTo "AR"
        currentState.hotelBrandList[1].name isEqualTo "AL"
        currentState.selectedBusinessHotelBrandCodeList.isEmpty()
    }

    @Test
    fun `given viewmodel is initialized when ambassador preferences list is available then expect AmbassadorEliteHotelBrandTabItem for Leisure Travel`() {
        //given
        setupViewModel()

        //then
        currentState.hotelBrandList.size isEqualTo EXPECTED_BRANDS_TOTAL_SIZE
        currentState.hotelBrandList[0].name isEqualTo "AR"
        currentState.hotelBrandList[1].name isEqualTo "AL"
        currentState.selectedBusinessHotelBrandCodeList.isEmpty()
    }

    @Test
    fun `given viewmodel is initialized when contact method type is Email and API returns Success response then expect preference items except contact time section`() {
        //given
        setupAmbassadorServicePreferencesMockData(
                ambassadorServiceModel = buildAmbassadorServicePreferencesModel(
                        code = "EML",
                        value = "EMAIL",
                        businessBrands = buildBusinessBrandPreferencesList(isLessThanThree = true),
                        leisureBrands = buildLeisureBrandPreferencesList(isLessThanThree = true)
                )
        )
        setupViewModel()

        //then
        currentState.showContactTimes isEqualTo false

        currentState.contactMethodList[0].label isEqualTo "Email"
        currentState.contactMethodList[0].code isEqualTo "EML"
        currentState.contactMethodList[0].selected isEqualTo true

        currentState.contactMethodList[1].label isEqualTo "Phone"
        currentState.contactMethodList[1].code isEqualTo "PH"
        currentState.contactMethodList[1].selected isEqualTo false

        currentState.contactMethodList[2].label isEqualTo "Both"
        currentState.contactMethodList[2].code isEqualTo "BOTH"
        currentState.contactMethodList[2].selected isEqualTo false

        currentState.contactMethodList[3].label isEqualTo "I prefer not to be contacted"
        currentState.contactMethodList[3].code isEqualTo "NC"
        currentState.contactMethodList[3].selected isEqualTo false

        currentState.hotelBrandList.size isEqualTo EXPECTED_BRANDS_TOTAL_SIZE
        currentState.hotelBrandList[0].name isEqualTo "AR"
        currentState.hotelBrandList[1].name isEqualTo "AL"
        currentState.selectedBusinessHotelBrandCodeList.isEmpty()
    }

    @Test
    fun `given viewmodel is initialized when customerId is empty, contact method type is Email and brands are empty and API returns Success response then expect preference items except contact time section`() {
        //given
        setupAmbassadorServicePreferencesMockData(
                ambassadorServiceModel = buildAmbassadorServicePreferencesModel(
                        customerId = "",
                        code = "EML",
                        value = "EMAIL",
                        businessBrands = emptyList(),
                        leisureBrands = emptyList()
                )
        )
        setupViewModel()

        //then
        currentState.showContactTimes isEqualTo false

        currentState.contactMethodList[0].label isEqualTo "Email"
        currentState.contactMethodList[0].code isEqualTo "EML"
        currentState.contactMethodList[0].selected isEqualTo true

        currentState.contactMethodList[1].label isEqualTo "Phone"
        currentState.contactMethodList[1].code isEqualTo "PH"
        currentState.contactMethodList[1].selected isEqualTo false

        currentState.contactMethodList[2].label isEqualTo "Both"
        currentState.contactMethodList[2].code isEqualTo "BOTH"
        currentState.contactMethodList[2].selected isEqualTo false

        currentState.contactMethodList[3].label isEqualTo "I prefer not to be contacted"
        currentState.contactMethodList[3].code isEqualTo "NC"
        currentState.contactMethodList[3].selected isEqualTo false

        currentState.hotelBrandList.size isEqualTo EXPECTED_BRANDS_TOTAL_SIZE
        currentState.hotelBrandList[0].name isEqualTo "AR"
        currentState.hotelBrandList[1].name isEqualTo "AL"
        currentState.selectedBusinessHotelBrandCodeList.isEmpty()
    }

    @Test
    fun `given viewmodel is initialized when customerId is Null, contact method type is Email and brands are empty and API returns Success response then expect preference items except contact time section`() {
        //given
        setupAmbassadorServicePreferencesMockData(
                ambassadorServiceModel = buildAmbassadorServicePreferencesModel(
                        customerId = null,
                        code = "EML",
                        value = "EMAIL",
                        businessBrands = emptyList(),
                        leisureBrands = emptyList()
                )
        )
        setupViewModel()

        //then
        currentState.showContactTimes isEqualTo false

        currentState.contactMethodList[0].label isEqualTo "Email"
        currentState.contactMethodList[0].code isEqualTo "EML"
        currentState.contactMethodList[0].selected isEqualTo true

        currentState.contactMethodList[1].label isEqualTo "Phone"
        currentState.contactMethodList[1].code isEqualTo "PH"
        currentState.contactMethodList[1].selected isEqualTo false

        currentState.contactMethodList[2].label isEqualTo "Both"
        currentState.contactMethodList[2].code isEqualTo "BOTH"
        currentState.contactMethodList[2].selected isEqualTo false

        currentState.contactMethodList[3].label isEqualTo "I prefer not to be contacted"
        currentState.contactMethodList[3].code isEqualTo "NC"
        currentState.contactMethodList[3].selected isEqualTo false


        currentState.hotelBrandList.size isEqualTo EXPECTED_BRANDS_TOTAL_SIZE
        currentState.hotelBrandList[0].name isEqualTo "AR"
        currentState.hotelBrandList[1].name isEqualTo "AL"
        currentState.selectedBusinessHotelBrandCodeList.isEmpty()
    }

    @Test
    fun `given viewmodel is initialized when Ambassador Service Preferences & Lookups APIs returns Error response then expect error event being triggered`() {
        //given
        setupAmbassadorServicePreferencesMockData(isError = true)
        setupViewModel()

        //then
        verifyEvent(
                AmbassadorEliteServicePageEvent.ShowErrorEvent(
                        "Unable to fetch ambassador service lookups"
                )
        )
    }

    @Test
    fun `given viewmodel initialized when selecting all preferences and clicked on save button then check preferences successfully saved and expect success event trigger`() {
        //given
        every {
            ambassadorPreferencesRepository.updateAmbassadorServicePreferences(any())
        } returns flowOf(LoadingState.Success(Unit))
        setupViewModel()

        //when
        //Contact Method Selection
        viewModel.onContactMethodItemClicked(currentState.contactMethodList[1])

        //Contact Time Selection
        viewModel.onContactTimeItemClicked(currentState.contactTimeList[1])

        //Brand - Business Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[0], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[3], false)

        //Brand - Leisure Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[0], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[5], true)

        //Save button clicked
        viewModel.onSaveButtonItemClick()

        //then
        currentState.isSaveButtonLoading isEqualTo false
        verifyEvent(AmbassadorEliteServicePageEvent.ShowSuccessEvent)
        verify { analytics.trackSaveButtonClick() }
    }

    @Test
    fun `given viewmodel initialized when already opted method type is Email and newly selected method type is Phone or Both and clicked on save button then expect success event trigger`() {
        //given
        setupAmbassadorServicePreferencesMockData(
                ambassadorServiceModel = buildAmbassadorServicePreferencesModel(
                        code = "EML",
                        value = "EMAIL",
                        businessBrands = buildBusinessBrandPreferencesList(),
                        leisureBrands = buildLeisureBrandPreferencesList()
                )
        )
        every {
            ambassadorPreferencesRepository.updateAmbassadorServicePreferences(any())
        } returns flowOf(LoadingState.Success(Unit))
        setupViewModel()

        //when
        //Contact Method Selection
        viewModel.onContactMethodItemClicked(currentState.contactMethodList[2])

        //Brand - Business Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[0], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[3], false)

        //Brand - Leisure Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[0], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[5], true)

        //Save button clicked
        viewModel.onSaveButtonItemClick()

        //then
        currentState.isSaveButtonLoading isEqualTo false
        verifyEvent(AmbassadorEliteServicePageEvent.ShowSuccessEvent)
        verify { analytics.trackSaveButtonClick() }
    }

    @Test
    fun `given viewmodel initialized when selecting all preferences but contact method type doesn't contains phone and maximum selected brand less than 3 and clicked on save button then expect success event trigger`() {
        //given
        every {
            ambassadorPreferencesRepository.updateAmbassadorServicePreferences(any())
        } returns flowOf(LoadingState.Success(Unit))
        setupViewModel()

        //when
        /**
         * If user doesn't select the method type either Phone or Both then Contact time section would become invisible
         * and RV items position will be changed, hence contact time section preferences won't be available there in preferencesList
         */
        //Contact Method Selection
        viewModel.onContactMethodItemClicked(currentState.contactMethodList[0])

        //Brand - Business Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[5], false)

        //Brand - Leisure Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[3], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[5], true)

        //Save button clicked
        viewModel.onSaveButtonItemClick()

        //then
        currentState.isSaveButtonLoading isEqualTo false
        verifyEvent(AmbassadorEliteServicePageEvent.ShowSuccessEvent)
        verify { analytics.trackSaveButtonClick() }
    }

    @Test
    fun `given viewmodel initialized when selecting all preferences and clicked on save button and API thrown error response then expect error event trigger`() {
        //given
        every {
            ambassadorPreferencesRepository.updateAmbassadorServicePreferences(any())
        } returns flowOf(
                LoadingState.Error(error = ApiError(message = "Trouble to saving the preferences"))
        )
        setupViewModel()

        //when


        //Contact Method Selection
        //Contact Method Selection
        viewModel.onContactMethodItemClicked(currentState.contactMethodList[1])

        //Contact Time Selection
        viewModel.onContactTimeItemClicked(currentState.contactTimeList[1])

        //Brand - Business Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[0], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[3], false)

        //Brand - Leisure Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[0], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[5], true)


        //Save button clicked
        viewModel.onSaveButtonItemClick()

        //then
        currentState.isSaveButtonLoading isEqualTo false
        verifyEvent(
                AmbassadorEliteServicePageEvent.ShowErrorEvent("Trouble to saving the preferences")
        )
        verify { analytics.trackSaveButtonClick() }
    }

    @Test
    fun `given viewmodel initialized when selecting all preferences and clicked on back button then expect ConfirmDialogEvent event trigger`() {
        //given
        setupViewModel()

        //when
        //Contact Method Selection
        viewModel.onContactMethodItemClicked(currentState.contactMethodList[2])

        //Contact Time Selection
        viewModel.onContactTimeItemClicked(currentState.contactTimeList[1])

        //Brand - Business Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[0], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], false)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[3], false)

        //Brand - Leisure Travel
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[0], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[1], true)
        viewModel.onHotelBrandSelected(currentState.hotelBrandList[5], true)


        //Save button clicked
        viewModel.onBackClicked()

        //then
        currentState.showExitConfirmationDialog isEqualTo true
    }

    @Test
    fun `given viewmodel is initialized when user doesn't update any preferences and clicked on save button then expect BackEvent trigger`() {
        //given
        setupViewModel()

        //when
        viewModel.onSaveButtonItemClick()

        //then
        verifyEvent(AmbassadorEliteServicePageEvent.BackEvent)
    }

    @Test
    fun `given viewmodel is initialized when user doesn't update any preferences and clicked on back button then expect BackEvent trigger`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(AmbassadorEliteServicePageEvent.BackEvent)
    }

    private fun setupAmbassadorServicePreferencesMockData(
            isError: Boolean = false,
            ambassadorServiceModel: AmbassadorServiceModel = buildAmbassadorServicePreferencesModel()
    ) {
        every { authManager.customerIdOrEmpty } returns "CustomerId"
        if (isError) {
            every { ambassadorPreferencesRepository.ambassadorServiceLookUps } returns mockModelStateError(
                    apiError = ApiError(message = "Unable to fetch ambassador service lookups")
            )
            every { ambassadorPreferencesRepository.ambassadorServicesPreferences } returns mockCustomerModelStateError(
                    apiError = ApiError(message = "Unable to fetch ambassador service preferences")
            )
        } else {
            every { ambassadorPreferencesRepository.ambassadorServiceLookUps } returns mockModelStateSuccess(
                    buildAmbassadorServiceLookUpsModel()
            )
            every { ambassadorPreferencesRepository.ambassadorServicesPreferences } returns mockCustomerModelStateSuccess(
                    ambassadorServiceModel
            )
        }
        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>().copy(
                        hiddenUIBrandIdentifiers = listOf(
                                "FP", "OX", "XF", "PR"
                        )
                )
        )
    }

    private fun buildAmbassadorServicePreferencesModel(
            customerId: String? = "customerId",
            code: String = "PH",
            value: String = "PHONE",
            businessBrands: List<AmbassadorServiceModel.BusinessBrand> = buildBusinessBrandPreferencesList(),
            leisureBrands: List<AmbassadorServiceModel.LeisureBrand> = buildLeisureBrandPreferencesList()
    ) = defaultData<AmbassadorServiceModel>().copy(
            customerId = customerId.getOrDefault(),
            contactMethod = buildContactMethodOptionPreferenceModel(
                    code = code,
                    value = value
            ),
            contactTimes = buildContactTimeOptionPreferencesList(),
            favoriteBusinessBrands = businessBrands,
            favoriteLeisureBrands = leisureBrands
    )

    private fun buildAmbassadorServiceLookUpsModel() =
            defaultData<AmbassadorServiceLookUpsModel>().copy(
                    label = "AmbassadorServiceLookUp",
                    contactMethodOptions = buildContactMethodOptionsLookupsList(),
                    contactTimeOptions = buildContactTimeOptionsLookupsList()
            )

    private fun buildContactTimeOptionPreferencesList() = listOf(
            buildContactTimeOptionPreferenceModel("MOR", "MORNING"),
            buildContactTimeOptionPreferenceModel("AFT", "AFTERNOON"),
            buildContactTimeOptionPreferenceModel("EVE", "EVENING")
    )

    private fun buildBusinessBrandPreferencesList(isLessThanThree: Boolean = false) =
            if (isLessThanThree) {
                listOf(
                        buildBusinessBrandPreferenceModel("AL", "ALOFT_HOTELS"),
                        buildBusinessBrandPreferenceModel("CY", "COURTYARD")
                )
            } else {
                listOf(
                        buildBusinessBrandPreferenceModel("AL", "ALOFT_HOTELS"),
                        buildBusinessBrandPreferenceModel("CY", "COURTYARD"),
                        buildBusinessBrandPreferenceModel("FI", "FAIRFIELD_INN_SUITES")
                )
            }

    private fun buildLeisureBrandPreferencesList(isLessThanThree: Boolean = false) =
            if (isLessThanThree) {
                listOf(
                        buildLeisureBrandPreferenceModel("CY", "COURTYARD"),
                        buildLeisureBrandPreferenceModel("AK", "AUTOGRAPH_COLLECTION"),
                )
            } else {
                listOf(
                        buildLeisureBrandPreferenceModel("CY", "COURTYARD"),
                        buildLeisureBrandPreferenceModel("AK", "AUTOGRAPH_COLLECTION"),
                        buildLeisureBrandPreferenceModel(
                                "HV",
                                "HOMES_VILLAS_MARRIOTT_INTERNATIONAL"
                        )
                )
            }

    private fun buildContactMethodOptionsLookupsList() = listOf(
            buildContactMethodOptionLookupsModel("EML", "Email", "Email"),
            buildContactMethodOptionLookupsModel("PH", "Phone", "Phone"),
            buildContactMethodOptionLookupsModel("BOTH", "Both", "Both"),
            buildContactMethodOptionLookupsModel(
                    "NC",
                    "I prefer not to be contacted",
                    "I prefer not to be contacted"
            )
    )

    private fun buildContactTimeOptionsLookupsList() = listOf(
            buildContactTimeOptionLookupsModel("MOR", "Morning", "Morning"),
            buildContactTimeOptionLookupsModel("AFT", "Afternoon", "Afternoon"),
            buildContactTimeOptionLookupsModel("EVE", "Evening", "Evening")
    )

    private fun buildContactMethodOptionPreferenceModel(
            code: String,
            value: String
    ) = defaultData<AmbassadorServiceModel.ContactMethod>().copy(
            buildBaseServiceModel(code = code, value = value)
    )

    private fun buildContactTimeOptionPreferenceModel(
            code: String,
            value: String
    ) = defaultData<AmbassadorServiceModel.ContactTime>().copy(
            buildBaseServiceModel(code = code, value = value)
    )

    private fun buildBusinessBrandPreferenceModel(
            code: String,
            value: String
    ) = defaultData<AmbassadorServiceModel.BusinessBrand>().copy(
            buildBaseServiceModel(code = code, value = value)
    )

    private fun buildLeisureBrandPreferenceModel(
            code: String,
            value: String
    ) = defaultData<AmbassadorServiceModel.LeisureBrand>().copy(
            buildBaseServiceModel(code = code, value = value)
    )

    private fun buildContactMethodOptionLookupsModel(
            code: String,
            label: String,
            description: String
    ) = defaultData<AmbassadorServiceLookUpsModel.ContactMethodOptions>().copy(
            buildBaseLookUpsModel(code = code, label = label, description = description)
    )

    private fun buildContactTimeOptionLookupsModel(
            code: String,
            label: String,
            description: String
    ) = defaultData<AmbassadorServiceLookUpsModel.ContactTimeOptions>().copy(
            buildBaseLookUpsModel(code = code, label = label, description = description)
    )

    private fun buildBaseServiceModel(
            code: String,
            value: String
    ) = defaultData<AmbassadorServiceModel.BaseServiceModel>().copy(
            code = code,
            value = value
    )

    private fun buildBaseLookUpsModel(
            code: String,
            label: String,
            description: String
    ) = defaultData<AmbassadorServiceLookUpsModel.BaseLookUpsModel>().copy(
            code = code,
            label = label,
            description = description
    )

}
