package com.marriott.mrt.v10.features.search.sub_features.special_rates

import androidx.lifecycle.SavedStateHandle
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.HIGH_PRIORITY
import com.marriott.mrt.v10.core.persistence.models.booking.LOW_PRIORITY
import com.marriott.mrt.v10.core.persistence.models.booking.MEDIUM_PRIORITY
import com.marriott.mrt.v10.core.persistence.models.booking.RateTypeModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.ratetype.observeRateType
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesAnalytics
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesEvents
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesState
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesTileItem
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.runs
import kotlinx.coroutines.flow.flowOf
import org.apache.commons.lang3.RandomStringUtils
import org.junit.Test

class SpecialRatesViewModelTest : MarriottBaseViewModelTest<SpecialRatesState, SpecialRatesEvents, SpecialRatesViewModel>() {

    private val rateTypeRepository: RateTypeRepository = mockk()
    private val bookingRepository: BookingRepository = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: SpecialRatesAnalytics = mockk(relaxed = true)
    private val configModel: ConfigModel = FakeModels.configModel()
    private val mrtModelState: MRTModelState<RateTypeModel> = mockk(relaxed = true)

    private val rateTypeModelState: MRTModelState<RateTypeModel> = mockk()
    private var savedStateHandle: SavedStateHandle = SavedStateHandle()

    override fun viewModelProvider(): SpecialRatesViewModel = SpecialRatesViewModel(
            rateTypeRepository = rateTypeRepository,
            bookingRepository = bookingRepository,
            contentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
            configRepository = configRepository,
            analytics = analytics,
            savedStateHandle = savedStateHandle,
    )

    private val standardRate = defaultData<RateTypeModel>().copy(
            code = RateTypeCode.CODE_STANDARD,
            displayName = "Lowest Regular Rate",
            displayPriority = HIGH_PRIORITY,
    )
    private val pointsRate = defaultData<RateTypeModel>().copy(
            code = RateTypeCode.CODE_POINTS,
            displayName = "Marriott Bonvoy Points",
            displayPriority = HIGH_PRIORITY,
    )

    private val defaultRateCodes: MutableList<RateTypeModel> = mutableListOf(
            standardRate,
            pointsRate,
            defaultData<RateTypeModel>().copy(
                    code = RateTypeCode.CODE_AAA,
                    displayName = "AAA / CAA"
            ),
            defaultData<RateTypeModel>().copy(
                    code = RateTypeCode.CODE_GOV,
                    displayName = "Government & Military"
            ),
            defaultData<RateTypeModel>().copy(
                    code = RateTypeCode.CODE_SENIOR,
                    displayName = "Senior Discount"
            ),
    )

    private val userSearchedRates: MutableList<RateTypeModel> = defaultRateCodes.apply {
        add(
                index = 2,
                element = defaultData<RateTypeModel>().copy(
                        code = "MMF",
                        displayName = "Explore Friends Rate (MMF)"
                )
        )
        add(
                index = 2,
                element = defaultData<RateTypeModel>().copy(
                        code = RateTypeCode.CODE_POINTS_SAVERS,
                        displayName = "PointSavers Reward"
                )
        )
    }

    override fun setupViewModel() {
        coEvery { rateTypeRepository.saveDefaultSetting(any()) } just Runs
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN
            )
        } returns true
        coEvery { rateTypeRepository.showRateName(any()) } just Runs
        coEvery { rateTypeRepository.getRateCodeType(any()) } returns mrtModelState
        every { mrtModelState.observeRateType() } returns flowOf(
            LoadingState.Success(
                    defaultData<RateTypeModel>()
            )
        )

        val rateNameCodes: List<(Pair<String, String>)> = mutableListOf(
                standardRate.toNameCodePair(),
                pointsRate.toNameCodePair(),
                Pair("Explore Friends Rate (MMF)", "MMF"),
                Pair("Government & Military", RateTypeCode.CODE_GOV),
        )

        val search = defaultData<SearchModel>().copy(rateNameCodes = rateNameCodes)
        coEvery { bookingRepository.booking() } returns flowOf(
                defaultData<BookingModel>().copy(search = search)
        )

        // the user has some manually entered rates
        coEvery { rateTypeRepository.getRateTypes() } returns flowOf(userSearchedRates)

        // there are 3 default rate codes
        coEvery { rateTypeRepository.getRateCodesForName(any()) } returns listOf(
                defaultData<RateTypeModel>().copy(
                        code = RateTypeCode.CODE_STANDARD, displayName = "Lowest Regular Rate"
                ),
                defaultData<RateTypeModel>().copy(
                        code = RateTypeCode.CODE_POINTS, displayName = "Marriott Bonvoy Points"
                ),
                defaultData<RateTypeModel>().copy(
                        code = RateTypeCode.CODE_AAA, displayName = "AAA / CAA"
                ),
                defaultData<RateTypeModel>().copy(
                        code = RateTypeCode.CODE_GOV, displayName = "Government & Military"
                ),
                defaultData<RateTypeModel>().copy(
                        code = RateTypeCode.CODE_SENIOR, displayName = "Senior Discount"
                ),
        )

        coEvery { configRepository.config() } returns flowOf(configModel)

        coEvery { bookingRepository.updateBooking(any()) } just Runs
        coEvery { bookingRepository.updateStaging(any(), any()) } just Runs

        mockkObject(MainApplication)
        every { MainApplication.instance } returns mockk(relaxed = true)
        super.setupViewModel()
    }

    @Test
    fun `verify initial state`() {
        setupViewModel()

        val initialState = viewModel.buildInitialState()

        R.string.SPECIAL_RATES_LABEL isEqualTo initialState.headerTextRes
        "" isEqualTo initialState.selectedRatesSummary
        null isEqualTo initialState.editTextResId
        "" isEqualTo initialState.rateCodeInput
        false isEqualTo initialState.isRateCodeLoading
        null isEqualTo initialState.errorMessage
        emptyList<GenericItem>() isEqualTo initialState.rateCheckboxItems
        false isEqualTo initialState.shouldSave
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()

        viewModel.onCancelClicked()

        verifyEvent(SpecialRatesEvents.CancelRateOptions)
    }

    /**
     * TODO: APP-28717 - fix these in a follow up unit testing ticket
     *
    @Test
    fun `GIVEN manually enters a special rate, WHEN rate name lookup is successful, THEN send RateCodeProcessed event`() {
    val rateCode = "TST"
    every {
    rateTypeModelState.observeRateType()
    } returns flowOf(
    LoadingState.Success(
    RateTypeModel(rateCode, "Test")
    )
    )

    every { rateTypeRepository.getRateCodeType(any()) } returns rateTypeModelState

    setupViewModel()

    viewModel.processRateCode(rateCode)

    verifyEvent(
    SpecialRatesEvents.RateCodeProcessed(null)
    )
    }

    @Test
    fun `GIVEN there is at least one user manually entered rate code, WHEN user clicks on the Edit button, THEN button changes to Done`() {
    setupViewModel()

    // there is at least one manually entered rate code
    currentState.rateCheckboxes().any { it.isUserAddedRateCode } isEqualTo true

    // NOT in edit mode right now
    currentState.editTextResId isEqualTo R.string.GENERAL_EDIT

    viewModel.onDialogEditButtonClicked()

    // NOW in edit mode
    currentState.editTextResId isEqualTo R.string.DONE_BUTTON_TITLE

    // get out of edit mode
    viewModel.onDialogEditButtonClicked()

    // NOW back in regular mode
    currentState.editTextResId isEqualTo R.string.DONE_BUTTON_TITLE
    }

    @Test
    fun `GIVEN a rate code is deprecated, WHEN user enters an old version of the rate code, THEN display a message informing the user`() {
    val rateCode = "OLD"
    val newCode = "NWC"
    val expMsgString = "We have changed code %s to %s. Please take note for future bookings."
    val formattedMsg = expMsgString.format(rateCode, newCode)

    every {
    contentResolver.getString(
    R.string.SET_CODE_EXPIRATION_MESSAGE, rateCode, newCode
    )
    } returns formattedMsg

    every {
    rateTypeModelState.observeRateType()
    } returns flowOf(
    LoadingState.Success(
    RateTypeModel(newCode, "Test", expiredCode = rateCode)
    )
    )

    every { rateTypeRepository.getRateCodeType(any()) } returns rateTypeModelState

    setupViewModel()

    viewModel.processRateCode(rateCode)

    verifyEvents(SpecialRatesEvents.RateCodeProcessed(formattedMsg))
    }
     */

    @Test
    fun `GIVEN user is on special rates dialog, WHEN user manually enters a special rate, THEN the special rate is accessible in viewState`() {
        val newRate = "abc"

        setupViewModel()
        viewModel.onRateCodeInputChanged(newRate)

        newRate isEqualTo currentState.rateCodeInput
    }

    @Test
    fun `GIVEN user is on special rates dialog, WHEN user manually enters a special rate with invalid characters, THEN an error message is displayed`() {
        val rateCode = "Invalid@Code"
        val expMsgString = "Please enter a corporate or promo code using only alphanumeric characters."
        every {
            contentResolver.getString(R.string.SPECIAL_RATES_ERROR_CODE_BAD_CHARS)
        } returns expMsgString

        setupViewModel()

        viewModel.processRateCode(rateCode)

        expMsgString isEqualTo currentState.errorMessage

    }

    @Test
    fun `GIVEN user is on special rates dialog, WHEN the screen is initializing, THEN restore from the special rates the user has previously browsed`() {
        every { contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR) } returns "standard"

        val codes = listOf(
                RateTypeModel("TST", "Test Code"),
                RateTypeModel("TST2", "Test Code2"),
                RateTypeModel("TST3", "Test Code3"),
                RateTypeModel("standard", "Lowest Regular Rate")
        )

        coEvery { rateTypeRepository.getRateTypes() } returns flowOf(codes)

        setupViewModel()

        val rateListItems = currentState.rateCheckboxItems.filterIsInstance<SpecialRatesTileItem>()
        false isEqualTo rateListItems[3].isDividerVisible

        true isEqualTo rateListItems.any { it.rateName == "Lowest Regular Rate" }
    }

    @Test
    fun `GIVEN user is on special rates dialog, WHEN user taps cancel button, THEN CancelRateOptions event is sent`() {
        setupViewModel()

        viewModel.onCancelClicked()

        verifyEvent(SpecialRatesEvents.CancelRateOptions)

    }

    @Test
    fun `GIVEN user is on special rates dialog, WHEN user deletes special rate, THEN rate's isDisplayed value is toggled in RateTypeRepository`() {
        val rateName = "hh"
        coEvery { rateTypeRepository.deleteRateCode(any()) } just runs
        setupViewModel()

        viewModel.onSpecialRateDeleteClick(rateName)

        coVerify { rateTypeRepository.deleteRateCode(rateName) }

    }

    @Test
    fun `verify on Special Rate Item Selected when selectedRatesCount is 0`() {
        val rateCodeTileItem = mockk<SpecialRatesTileItem>()
        every { rateCodeTileItem.isCodeSelected } returns false
        every { rateCodeTileItem.rateName } returns "hello"
        every { rateCodeTileItem.isChecked } returns false
        setupViewModel()
        viewModel.onSpecialRateItemSelected(rateCodeTileItem)

        false isEqualTo rateCodeTileItem.isCodeSelected
    }

    @Test
    fun `GIVEN user is on special rates dialog, WHEN user selects or unselects special rates, THEN the selected rates summary text is updated`() {
        val defaultListSize = 7
        val defaultRates: List<RateTypeModel> = generateRandomRateTypeModelList(defaultListSize)

        coEvery { rateTypeRepository.getRateTypes() } returns flowOf(defaultRates)

        val search = defaultData<SearchModel>().copy(rateNameCodes = emptyList())
        coEvery { bookingRepository.booking() } returns flowOf(
            defaultData<BookingModel>().copy(search = search)
        )

        setupViewModel()

        // no rates selected right now
        currentState.selectedRatesSummary isEqualTo ""

        // there are 7 checkboxes that are selectable on screen
        val tiles = currentState.rateCheckboxItems.filterIsInstance<SpecialRatesTileItem>()
        tiles.size isEqualTo defaultListSize

        // only one rate matches the summary
        viewModel.onSpecialRateItemSelected(tiles.first())
        println(tiles.first())
        println(defaultRates.first())
        currentState.selectedRatesSummary isEqualTo tiles.first().rateName

        // selecting the max rates updates summary text
        viewModel.onSpecialRateItemSelected(tiles[1])
        viewModel.onSpecialRateItemSelected(tiles[2])

        val max3RateString = tiles.subList(0, 3).joinToString { it.rateName }
        currentState.selectedRatesSummary isEqualTo max3RateString

        // attempting to select a another (exceeding the max) will NOT update the summary text
        viewModel.onSpecialRateItemSelected(tiles[3])
        currentState.selectedRatesSummary isEqualTo max3RateString

        // unselecting a rate removes it from the summary text
        viewModel.onSpecialRateItemSelected(tiles[1])
        viewModel.onSpecialRateItemSelected(tiles[2])
        currentState.selectedRatesSummary isEqualTo max3RateString
    }

//    @Test
    fun `GIVEN user has valid inputs, WHEN user clicks Apply button, THEN changes are saved to BookingModel`() {
        val pointsRateCode = "standard"

        every {
            rateTypeModelState.observeRateType()
        } returns flowOf(
                LoadingState.Success(RateTypeModel(pointsRateCode, "Test"))
        )

        val codes = listOf(
                RateTypeModel("TST", "Test Code"),
                RateTypeModel("TST2", "Test Code2"),
                RateTypeModel("TST3", "Test Code3"),
                RateTypeModel("standard", "Lowest Regular Rate")
        )

        coEvery { rateTypeRepository.getRateTypes() } returns flowOf(codes)

        setupViewModel()

        viewModel.onApplyClicked()

        // TODO: later PR - actually verify the success case
    }

    // TODO: APP-28717 - add unit testing for the error handling validation

    @Test
    fun `GIVEN user is on special rates dialog, WHEN user toggles "Remember" checkbox, THEN it is saved to viewState`() {
        setupViewModel()

        false isEqualTo currentState.shouldSave
        viewModel.onRememberClicked()
        true isEqualTo currentState.shouldSave
        viewModel.onRememberClicked()
        false isEqualTo currentState.shouldSave
    }

    private fun generateRandomRateTypeModelList(
            size: Int
    ): List<RateTypeModel> = mutableListOf<RateTypeModel>().apply {
        repeat(size) { add(generateRateTypeModel()) }
    }

    private fun generateRateTypeModel(
            code: String = RandomStringUtils.randomAlphanumeric(3),
            name: String = RandomStringUtils.randomAlphabetic(10, 20),
            isUserAddedRateCode: Boolean = false
    ): RateTypeModel = defaultData<RateTypeModel>().copy(
            code = code,
            displayName = name,
            displayPriority = if (isUserAddedRateCode) MEDIUM_PRIORITY else LOW_PRIORITY
    )

    private fun SpecialRatesState.rateCheckboxes(): List<SpecialRatesTileItem> =
            rateCheckboxItems.filterIsInstance<SpecialRatesTileItem>()

    private fun SpecialRatesState.selectedRatesSummary(): String =
            rateCheckboxes().mapNotNull {
                if (it.isCodeSelected) it.rateName else null
            }.joinToString()
}
