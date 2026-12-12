package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador.ambassador_elite_preferences.sub_menu.personal_info.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.AmbassadorPersonalInfoAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.AmbassadorPersonalInfoViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.PersonalInformationEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.PersonalInformationState
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import org.mockito.kotlin.any

class AmbassadorPersonalInfoViewModelTest :
    MarriottBaseViewModelTest<PersonalInformationState, PersonalInformationEvent, AmbassadorPersonalInfoViewModel>() {
    private val analytics: AmbassadorPersonalInfoAnalytics = mockk(relaxed = true)
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository =
            mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    override fun viewModelProvider(): AmbassadorPersonalInfoViewModel =
            AmbassadorPersonalInfoViewModel(
                    analytics,
                    ambassadorPreferencesRepository,
                    contentResolver
            )

    override fun setup() {
        super.setup()
        setupInitialMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given ambassador personal info is loaded, when buildInitialState is called then the initial state values should have default values`() {
        //given
        setupViewModel()
        //when
        val initialState = viewModel.buildInitialState()
        //then
        initialState.occupationList.size isEqualTo 0
        initialState.firstNameErrorMsg isEqualTo null
        initialState.preferredName isEqualTo null
        initialState.partnerNameErrorMsg isEqualTo null
        initialState.partnerName isEqualTo null
        initialState.isSaveButtonLoading isEqualTo false
        initialState.isLoading isEqualTo true
        initialState.isPreferredNameInputValid isEqualTo true
        initialState.additionalInfoChildrenSubText isEqualTo null
        initialState.additionalInfoPetsSubText isEqualTo null
    }

    @Test
    fun `given ambassador personal info is loaded, when firstname entered is less than min characters then current state should reflect name and min char error message`() {
        //given
        setupViewModel()
        //when
        viewModel.onFirstNameChanged("F")
        //then
        currentState.preferredName isEqualTo "F"
        currentState.firstNameErrorMsg isEqualTo R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_PREFERRED_MINIMUM_CHAR_ERROR
        currentState.isPreferredNameInputValid isEqualTo false
    }

    @Test
    fun `given ambassador personal info is loaded, when firstname entered contains numeric then current state should reflect name and english only error`() {
        //given
        setupViewModel()
        //when
        viewModel.onFirstNameChanged("First123")
        //then
        currentState.preferredName isEqualTo "First123"
        currentState.firstNameErrorMsg isEqualTo R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_PREFERRED_ERROR
        currentState.isPreferredNameInputValid isEqualTo false
    }

    @Test
    fun `given ambassador personal info is loaded, when firstname entered is valid then current state should reflect name and input should be valid`() {
        //given
        setupViewModel()
        //when
        viewModel.onFirstNameChanged("FirstName")
        //then
        currentState.preferredName isEqualTo "FirstName"
        currentState.firstNameErrorMsg isEqualTo null
        currentState.isPreferredNameInputValid isEqualTo true
    }

    @Test
    fun `given ambassador personal info is loaded, when partnerName entered is less than min characters then current state should reflect name and min char error message`() {
        //given
        setupViewModel()
        //when
        viewModel.onPartnerNameChanged("P")
        //then
        currentState.partnerName isEqualTo "P"
        currentState.partnerNameErrorMsg isEqualTo R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_PREFERRED_MINIMUM_CHAR_ERROR
        currentState.isPreferredNameInputValid isEqualTo false
    }

    @Test
    fun `given ambassador personal info is loaded, when partnerName entered contains numeric then current state should reflect name and english only error`() {
        //given
        setupViewModel()
        //when
        viewModel.onPartnerNameChanged("Partner123")
        //then
        currentState.partnerName isEqualTo "Partner123"
        currentState.partnerNameErrorMsg isEqualTo R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_PREFERRED_ERROR
        currentState.isPreferredNameInputValid isEqualTo false
    }

    @Test
    fun `given ambassador personal info is loaded, when partnerName entered is valid then current state should reflect name and input should be valid`() {
        //given
        setupViewModel()
        //when
        viewModel.onPartnerNameChanged("PartnerName")
        //then
        currentState.partnerName isEqualTo "PartnerName"
        currentState.partnerNameErrorMsg isEqualTo null
        currentState.isPreferredNameInputValid isEqualTo true
    }

    @Test
    fun `given ambassador personal info is loaded, when user clicks on back, child and pets item then its corresponding event should be triggered`() {
        //given
        setupViewModel()
        //when
        viewModel.onBackClicked()
        viewModel.onChildrenClicked()
        viewModel.onPetsClicked()
        //then
        verifyEvents(
                PersonalInformationEvent.NavigateBackEvent,
                PersonalInformationEvent.NavigateToAmbassadorChildrenFragment(any()),
                PersonalInformationEvent.NavigateToAmbassadorPetsFragment(any())
        )
    }

    @Test
    fun `given ambassador personal info is loaded, when there is no change in input fields and user clicks save then ui changed should be false and navigate to back`() {
        //given
        setupViewModel()
        //when
        val hasUIChanged = viewModel.hasUIChanges()
        viewModel.onSaveClicked()
        //then
        hasUIChanged isEqualTo false
        verifyEvent(PersonalInformationEvent.NavigateBackEvent)
    }

    @Test
    fun `given ambassador personal info is loaded, when there is change in input fields and user clicks save and API is success then ui changed should be true and save is success`() {
        //given
        every {
            ambassadorPreferencesRepository.updateAmbassadorPersonalInfoRequest(any())
        } returns flowOf(LoadingState.Success(Unit))
        setupViewModel()
        //when
        viewModel.onFirstNameChanged("FirstName")
        viewModel.onPartnerNameChanged("PartnerName")
        val hasUIChanged = viewModel.hasUIChanges()
        viewModel.onSaveClicked()
        //then
        hasUIChanged isEqualTo true
        verifyEvent(PersonalInformationEvent.ShowSuccessEvent)
    }

    @Test
    fun `given ambassador personal info is loaded, when Lookup API fails then ui changed should be true and save is success`() {
        //given
        every {
            ambassadorPreferencesRepository.personalInfoLookups.observedAmbassadorService()
        } returns flowOf(LoadingState.Error(error = ApiError(message = "Lookup API Failed")))
        //when
        setupViewModel()
        //then
        verifyEvent(PersonalInformationEvent.DisplayErrorEvent("Lookup API Failed"))
    }

    @Test
    fun `given ambassador personal info is loaded, when there is change in input fields and user clicks save and API is failed then ui changed should be true and error is displayed`() {
        //given
        every {
            ambassadorPreferencesRepository.updateAmbassadorPersonalInfoRequest(any())
        } returns flowOf(LoadingState.Error(error = ApiError(message = "API Error")))
        //when
        setupViewModel()
        viewModel.onFirstNameChanged("FirstName")
        viewModel.onPartnerNameChanged("PartnerName")
        val hasUIChanged = viewModel.hasUIChanges()
        viewModel.onSaveClicked()
        //then
        hasUIChanged isEqualTo true
        verifyEvent(PersonalInformationEvent.DisplayErrorEvent("API Error"))
    }

    @Test
    fun `given ambassador personal info is loaded, when both firstName and partnerName are empty then occupation selection should be zero`() {
        //given
        setupViewModel()
        //when
        viewModel.onFirstNameChanged("")
        viewModel.onPartnerNameChanged("")
        //then
        viewModel.viewState.value?.selectedOccupation isEqualTo 0
    }

    @Test
    fun `given ambassador personal info is loaded, when user enters pet details and call updatePets then additionalInfoPetsSubText should be updated `() {
        //given
        setupViewModel()
        //when
        viewModel.updatePets(
                listOf(
                        AmbassadorPersonalInfoModel.Pet(
                                name = "Pet1",
                                type = AmbassadorPersonalInfoModel.PetType(
                                        code = "CAT",
                                        value = "CAT"
                                ),
                                travelWithPet = AmbassadorPersonalInfoModel.TravelsWithPet(
                                        code = "Y",
                                        value = "YES"
                                )
                        ),
                        AmbassadorPersonalInfoModel.Pet(
                                name = "Pet2",
                                type = AmbassadorPersonalInfoModel.PetType(
                                        code = "DOG",
                                        value = "DOG"
                                ),
                                travelWithPet = AmbassadorPersonalInfoModel.TravelsWithPet(
                                        code = "N",
                                        value = "NO"
                                )
                        )
                )
        )
        //then
        currentState.additionalInfoPetsSubText isEqualTo "Pet1, Pet2"
    }

    @Test
    fun `given ambassador personal info is loaded, when user doesn't provide any pet details and call updatePets then additionalInfoPetsSubText should be updated `() {
        //given
        setupViewModel()
        //when
        viewModel.updatePets(null)
        //then
        currentState.additionalInfoPetsSubText isEqualTo "Tell us about your pets."
    }

    @Test
    fun `given ambassador personal info is loaded, when user enters child details and call updateChildren then additionalInfoPetsSubText should be updated `() {
        //given
        setupViewModel()
        //when
        viewModel.updateChildren(
                listOf(
                        AmbassadorPersonalInfoModel.Children(
                                name = "Child1",
                                age = 10
                        ),
                        AmbassadorPersonalInfoModel.Children(
                                name = "Child2",
                                age = 7
                        )
                )
        )
        //then
        currentState.additionalInfoChildrenSubText isEqualTo "Child1, Child2"
    }

    @Test
    fun `given ambassador personal info is loaded, when user doesn't provide any child details and call updateChildren then additionalInfoChildrenSubText should show message to enter children details`() {
        //given
        setupViewModel()
        //when
        viewModel.updateChildren(null)
        //then
        currentState.additionalInfoChildrenSubText isEqualTo "Tell us about your children."
    }

    @Test
    fun `given ambassador personal info is loaded with occupation value, when checked for the occupationSelection value then the return value should not be 0`() {
        //given
        setupInitialMocks(
                industryOccupation = AmbassadorPersonalInfoModel.IndustryOccupation(
                        code = "IndustryOccupationCode1",
                        value = "IndustryOccupationCode1Value"
                )
        )
        setupViewModel()
        //when
        val selectionValue = viewModel.viewState.value?.selectedOccupation
        val hasUIChanges = viewModel.hasUIChanges()
        //then
        hasUIChanges isEqualTo false
        selectionValue isNotEqualTo 0
    }

    private fun setupInitialMocks(
            industryOccupation: AmbassadorPersonalInfoModel.IndustryOccupation? = null
    ) {
        every {
            ambassadorPreferencesRepository.personalInfoPreference.observedAmbassadorService()
        } returns flowOf(LoadingState.Success(buildAmbassadorPersonalInfoModel(industryOccupation)))

        every {
            ambassadorPreferencesRepository.personalInfoLookups.observedAmbassadorService()
        } returns flowOf(LoadingState.Success(buildAmbassadorPersonalInfoLookupsModel()))

        every {
            contentResolver.getString(
                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_CHILDREN_SUB_TEXT
            )
        } returns "Tell us about your children."

        every {
            contentResolver.getString(
                    R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_PETS_SUB_TITLE
            )
        } returns "Tell us about your pets."
    }

    private fun buildAmbassadorPersonalInfoModel(
            industryOccupation: AmbassadorPersonalInfoModel.IndustryOccupation?
    ) =
            DataDefaults.defaultData<AmbassadorPersonalInfoModel>()
                    .copy(
                            customerId = "id",
                            preferredName = "preferredName",
                            partner = "partner",
                            industryOccupation = industryOccupation,
                            pets = DataDefaults.defaultDataList(size = 1) { _, obj ->
                                obj.copy(
                                        name = "pet1",
                                        type = DataDefaults.defaultData()
                                )
                            },
                            children = DataDefaults.defaultDataList(size = 1) { _, obj ->
                                obj.copy(
                                        name = "childName",
                                        age = 10
                                )
                            }
                    )

    private fun buildAmbassadorPersonalInfoLookupsModel(): AmbassadorPersonalInfoLookUpsModel {
        return DataDefaults.defaultData<AmbassadorPersonalInfoLookUpsModel>().copy(
                label = "label1",
                industryOccupationList = DataDefaults.defaultDataList<AmbassadorPersonalInfoLookUpsModel.IndustryOccupationLookup>(
                        size = 1
                ) { _, obj ->
                    obj.copy(
                            code = "IndustryOccupationCode1",
                            label = "IndustryOccupationLabel1",
                            description = "IndustryOccupationDescription1"
                    )
                },
                petOptions = DataDefaults.defaultDataList<AmbassadorPersonalInfoLookUpsModel.PetOptionsLookup>(
                        size = 1
                ) { _, obj ->
                    obj.copy(
                            code = "PetOptionsCode1",
                            label = "PetOptionsLabel1",
                            description = "PetOptionsDescription1"
                    )
                },
                petTypeList = DataDefaults.defaultDataList<AmbassadorPersonalInfoLookUpsModel.PetTypeLookup>(
                        size = 1
                ) { _, obj ->
                    obj.copy(
                            code = "PetTypeCode1",
                            label = "PetTypeLabel1",
                            description = "PetTypeDescription1"
                    )

                }
        )
    }
}
