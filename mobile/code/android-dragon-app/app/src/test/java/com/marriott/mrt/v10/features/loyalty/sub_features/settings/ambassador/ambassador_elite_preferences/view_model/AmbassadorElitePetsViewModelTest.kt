package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador.ambassador_elite_preferences.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel.PetOptionsLookup
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel.PetTypeLookup
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel.PetType
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel.TravelsWithPet
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.AmbassadorElitePetsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.AmbassadorElitePetsEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.AmbassadorElitePetsState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.AmbassadorElitePetsViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class AmbassadorElitePetsViewModelTest :
    MarriottBaseViewModelTest<AmbassadorElitePetsState, AmbassadorElitePetsEvent, AmbassadorElitePetsViewModel>() {
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: AmbassadorElitePetsAnalytics = mockk(relaxed = true)
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository =
            mockk(relaxed = true)

    override fun viewModelProvider() = AmbassadorElitePetsViewModel(
            mrtContentResolver = mrtContentResolver,
            analytics = analytics,
            ambassadorPreferencesRepository = ambassadorPreferencesRepository

    )

    @Test
    fun `given viewmodel is initialized then initial state built correctly with empty petTypeList`() {
        //given
        setupViewModel()
        //when
        viewModel.buildInitialState()
        //then
        currentState.petTypeList.isEmpty()
        currentState.petTravelWithYouList.isEmpty()
        currentState.isLoading isEqualTo true
        currentState.areAllInputsValid isEqualTo true
        currentState.pets.isEmpty()
    }

    @Test
    fun `given viewModel initialized when onBackClicked called then verify NavigateBack event`() {
        //given
        setupViewModel()
        //when
        viewModel.onBackClicked()
        //then
        verifyEvent(AmbassadorElitePetsEvent.NavigateBack)
    }

    @Test
    fun `given viewModel initialized when initPets called with empty data then verify values`() {
        //given
        setUpAmbassadorPersonalInfoLookUpsWithSuccess()
        setupPersonalInfoPreferenceWithSuccess()
        setupViewModel()
        //when
        viewModel.initPets(emptyList())
        //then
        currentState.pets.isEmpty()
    }

    @Test
    fun `given viewModel initialized when initPets called with data then verify AmbassadorElitePetsHeaderItem and AmbassadorElitePetItem added to pets List`() {
        //given
        setUpAmbassadorPersonalInfoLookUpsWithSuccess()
        setupPersonalInfoPreferenceWithSuccess()
        setupViewModel()
        every {
            mrtContentResolver.getString(
                    R.string.AMBASSADOR_ELITE_PREFERENCES_PET_NAME_HINT, 1
            )
        } returns "Pet 1 Name"
        every {
            mrtContentResolver.getString(
                    R.string.AMBASSADOR_ELITE_PREFERENCES_PET_TYPE_HINT, 1
            )
        } returns "Pet 1 Type"
        //when
        viewModel.initPets(setupPetsData())
        //then
        val petItem = currentState.pets[0]
        petItem.petName isEqualTo "CAT"
        petItem.petTypeListSelection isEqualTo 0
        petItem.petTravelsWithYouListSelection isEqualTo 0
        currentState.isLoading isEqualTo false
    }

    @Test
    fun `given AmbassadorPersonalInfoLookUpsWithError return error and PersonalInfoPreferenceWithError error when initPets called then verify ApiFailureEvent is triggered`() {
        //given
        setUpAmbassadorPersonalInfoLookUpsWithError()
        setupPersonalInfoPreferenceWithError()
        setupViewModel()
        //when
        viewModel.initPets(setupPetsData())
        //then
        verifyEvent(AmbassadorElitePetsEvent.ApiFailureEvent("Api Failure"))
    }

    @Test
    fun `given viewModel initialized default pets data when onSaveClicked then verify SavePetsEvent with expected data`() {
        //given
        setUpAmbassadorPersonalInfoLookUpsWithSuccess()
        setupPersonalInfoPreferenceWithSuccess()
        setupViewModel()
        //when
        viewModel.initPets(setupPetsData())
        viewModel.onSaveClicked()
        //then
        val expectedData = listOf(
                AmbassadorPersonalInfoModel.Pet(name = "CAT", type = null, travelWithPet = null),
                AmbassadorPersonalInfoModel.Pet(name = "", type = null, travelWithPet = null)
        )
        verifyEvent(AmbassadorElitePetsEvent.SavePetsEvent(expectedData))
    }

    @Test
    fun `given viewModel initialized with default pets data when name is invalid then areAllInputsValid is false`() {
        //given
        setUpAmbassadorPersonalInfoLookUpsWithSuccess()
        setupPersonalInfoPreferenceWithSuccess()
        setupViewModel()
        //when
        viewModel.initPets(setupPetsData())
        viewModel.onPetNameChanged("a", currentState.pets.first())
        //then
        currentState.areAllInputsValid isEqualTo false
    }

    @Test
    fun `given viewModel initialized with default pets data when name is valid then areAllInputsValid is true`() {
        //given
        setUpAmbassadorPersonalInfoLookUpsWithSuccess()
        setupPersonalInfoPreferenceWithSuccess()
        setupViewModel()
        //when
        viewModel.initPets(setupPetsData())
        viewModel.onPetNameChanged("abc", currentState.pets.first())
        //then
        currentState.areAllInputsValid isEqualTo true
    }

    private fun setupPetsData(
            type: PetType = defaultData(),
            travelWithPet: TravelsWithPet = defaultData()
    ) =
            defaultDataList<AmbassadorPersonalInfoModel.Pet>(size = 1) { _, obj ->
                obj.copy(
                        name = "CAT",
                        type = type,
                        travelWithPet = travelWithPet
                )
            }

    private fun setupPersonalInfoPreferenceWithSuccess() {
        every {
            ambassadorPreferencesRepository.personalInfoPreference.observe(any(), any())
        } returns flowOf(LoadingState.Success(buildAmbassadorPersonalInfoModel()))
    }

    private fun setupPersonalInfoPreferenceWithError() {
        val errorModel = defaultData<ApiError>().copy(
                message = "Api Failure"
        )
        every {
            ambassadorPreferencesRepository.personalInfoPreference.observe(any(), any())
        } returns flowOf(LoadingState.Error<AmbassadorPersonalInfoModel>().copy(error = errorModel))
    }

    private fun setUpAmbassadorPersonalInfoLookUpsWithSuccess() {
        every {
            ambassadorPreferencesRepository.personalInfoLookups.observe(any(), any())
        } returns flowOf(LoadingState.Success(buildPersonalInfoLooksUps()))
    }

    private fun setUpAmbassadorPersonalInfoLookUpsWithError() {
        val errorModel = defaultData<ApiError>().copy(
                message = "Api Failure"
        )
        every {
            ambassadorPreferencesRepository.personalInfoLookups.observe(any(), any())
        } returns flowOf(
                LoadingState.Error<AmbassadorPersonalInfoLookUpsModel>().copy(error = errorModel)
        )
    }

    private fun buildPersonalInfoLooksUps() =
            defaultData<AmbassadorPersonalInfoLookUpsModel>().copy(
                    label = "Others",
                    industryOccupationList = defaultData(),
                    petTypeList = listOf(PetTypeLookup("Y", "YES", "null")),
                    petOptions = listOf(PetOptionsLookup("Y", "YES", "null"))
            )

    private fun buildAmbassadorPersonalInfoModel() =
            defaultData<AmbassadorPersonalInfoModel>().copy(
                    customerId = "id",
                    preferredName = "preferredName",
                    partner = "partner",
                    industryOccupation = defaultData(),
                    pets = listOf(
                            defaultData<AmbassadorPersonalInfoModel.Pet>().copy(
                                    name = "DOG",
                                    type = PetType("DOG", "DOG"),
                                    travelWithPet = TravelsWithPet("Y", "YES"),

                                    ),
                            defaultData<AmbassadorPersonalInfoModel.Pet>().copy(
                                    name = "CAT",
                                    type = PetType("CAT", "CAT"),
                                    travelWithPet = TravelsWithPet("Y", "YES"),

                                    )
                    ),
            )

}
