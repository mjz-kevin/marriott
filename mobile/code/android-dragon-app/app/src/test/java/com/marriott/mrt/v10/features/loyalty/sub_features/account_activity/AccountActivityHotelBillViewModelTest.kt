package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity

import android.content.Context
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.folio.Accommodations
import com.marriott.mrt.v10.core.persistence.models.folio.Amount
import com.marriott.mrt.v10.core.persistence.models.folio.FolioModel
import com.marriott.mrt.v10.core.persistence.models.folio.Items
import com.marriott.mrt.v10.core.persistence.models.folio.Splits
import com.marriott.mrt.v10.core.persistence.models.folio.TripsBasicInformation
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.folio.FolioRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model.AccountActivityHotelBillEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model.AccountActivityHotelBillViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model.AccountActivityHotelBillViewState
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model.HotelBillPDFGenerator
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test

class AccountActivityHotelBillViewModelTest :
        MarriottBaseViewModelTest<AccountActivityHotelBillViewState, AccountActivityHotelBillEvents, AccountActivityHotelBillViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val folioRepository: FolioRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val configModel: ConfigModel = FakeModels.configModel()
    private val hotelBillPDFGenerator: HotelBillPDFGenerator = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)

    override fun viewModelProvider(): AccountActivityHotelBillViewModel = AccountActivityHotelBillViewModel(
            userRepository = userRepository,
            context = context,
            propertyRepository = propertyRepository,
            folioRepository = folioRepository,
            dateResolver = mrtDateResolver,
            contentResolver = mrtContentResolver,
            configRepository = configRepository,
            hotelBillPDFGenerator = hotelBillPDFGenerator,
            brandInfo = brandInfo
    )

    @Before
    fun setUp() {
        mockkObject(MainApplication)
        val mockedApp = mockk<MainApplication>(relaxed = true)
        every { MainApplication.instance } returns mockedApp
        every { configRepository.config() } returns flowOf(configModel)
    }

    @After
    override fun tearDown() {
        unmockkStatic(MainApplication::class)
        super.tearDown()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state check`() {
        //given
        setupModelState()
        //when
        setupViewModel()
        //then
        currentState.title isEqualTo ""
        currentState.checkInDate isEqualTo ""
        currentState.checkOutDate isEqualTo ""
        currentState.roomNumber isEqualTo ""
        currentState.guestNumber isEqualTo ""
        currentState.memberNumber isEqualTo ""
        currentState.groupNumber isEqualTo ""
        currentState.brandCode isEqualTo null
        currentState.checkInDateContentDescription isEqualTo ""
        currentState.checkOutDateContentDescription isEqualTo ""
        currentState.roomNumberContentDescription isEqualTo ""
        currentState.guestNumberContentDescription isEqualTo ""
        currentState.memberNumberContentDescription isEqualTo ""
        currentState.groupNumberContentDescription isEqualTo ""
        currentState.showReferenceNumber isEqualTo false
        currentState.currencySymbol isEqualTo ""
        currentState.totalBalance isEqualTo null
        currentState.totalCharges isEqualTo null
        currentState.hotelBillList.isEmpty() isEqualTo true
        currentState.propertyInfoModel isEqualTo null
        currentState.folioModel isEqualTo null
    }

    @Test
    fun `given viewModel is initialized when back pressed then event shall be NavigateBack`() {
        //given
        setupModelState()
        setupViewModel()
        //when
        viewModel.navigateBack()
        //then
        verifyEvents(AccountActivityHotelBillEvents.NavigateBack)
    }

    @Test
    fun `given viewModel initialized and data loaded when location called then verify onLocationClicked event`() {
        //given
        setupModelState()
        setupViewModel()
        setupUserInfoModel()
        setupPropertyInfoData()
        setupFolioData()
        //when
        viewModel.setAccountActivityHotelBillDetails(
                "2024-10-29",
                "2024-10-29",
                folioId = "folioId",
                propertyId = "propertyId"
        )
        viewModel.onLocationClicked()
        //then
        verifyEvents(
                AccountActivityHotelBillEvents.OnLocationClicked(0.0, 0.0, "propertyName", "address1\ncity, country", "1")
        )
    }

    @Test
    fun `given viewModel initialized when onPhoneNumberClicked then verify OnPhoneNumberClicked event`() {
        //given
        setupModelState()
        setupViewModel()
        //when
        viewModel.onPhoneNumberClicked()
        //then
        verifyEvent(
                AccountActivityHotelBillEvents.OnPhoneNumberClicked("")
        )
    }

    @Test
    fun `given viewModel initialized when onPrivacyRowClicked then verify NavigateToWebView event`() {
        //given
        setupModelState()
        setupViewModel()
        //when
        viewModel.onPrivacyRowClicked()
        //then
        verifyEvents(
                AccountActivityHotelBillEvents.NavigateToWebView("")
        )
        coVerify { configRepository.config() }
    }

    @Test
    fun `given viewModel initialized when onShareClicked then verify OnShareClicked event`() {
        //given
        setupModelState()
        setupUserInfoModel()
        setupPropertyInfoData()
        setupFolioData()
        every {
            mrtContentResolver.getString(
                    R.string.STAY_FOLIO_TEXT_HOTEL_BILL
            )
        } returns "Hotel Bill"
        val nativeAppLink = "https://Marriott"
        val configModel = defaultData<ConfigModel>().copy(
                primaryKey = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL
        )
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        every { configModel.getFullMobileNativeAppLink(any(), any()) } returns nativeAppLink

        setupViewModel()
        //when
        viewModel.setAccountActivityHotelBillDetails(
                "2024-10-29",
                "2024-10-29",
                folioId = "folioId",
                propertyId = "propertyId"
        )
        viewModel.onShareClicked()
        //then
        coVerify { configRepository.config() }
        verifyEvent(
                AccountActivityHotelBillEvents.OnShareClicked("")
        )
    }

    @Test
    fun `given viewModel initialized when setAccountActivityHotelBillDetails then verify current state build correctly`() {
        //given
        setupModelState()
        setupUserInfoModel()
        setupPropertyInfoData()
        setupFolioData()
        setupViewModel()
        //when
        viewModel.setAccountActivityHotelBillDetails(
                "2024-10-29",
                "2024-10-29",
                folioId = "folioId",
                propertyId = "propertyId"
        )
        //then
        coVerify { propertyRepository.getPropertyInformation("propertyId") }
        currentState.brandCode isEqualTo "code"
        currentState.title isEqualTo "propertyName"
        currentState.roomNumber isEqualTo "123"
        currentState.groupNumber isEqualTo "12345678"
    }

    private fun setupUserRewards(userRewardsModel: UserRewardsModel? = null) {
        every { userRewardsModelState.observe() } returns flowOf(
                LoadingState.Success(
                        userRewardsModel ?: defaultData<UserRewardsModel>().copy(
                                rewardsNumber = "12345678"
                        )
                )
        )
        every { userRepository.rewards } returns userRewardsModelState
    }

    private fun setupModelState() {
        setupUserRewards()
        every { propertyModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BNAAV",
                                propertyName = "Bethesda",
                                brandCode = "TST",
                                addressLine1 = "address1",
                                addressCity = "city",
                                addressStateProvinceCode = "state",
                                addressCountryDescription = "country",
                                addressPostalCode = "000000",
                                phones = listOf("3051112222")
                        )
                )
        )
        every { propertyRepository.getPropertyInformation("BNAAV") } returns propertyModelState
    }

    private fun setupPropertyInfoData() {
        every {
            propertyRepository.getPropertyInformation(
                    "propertyId"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>().copy(
                        "propertyId",
                        propertyName = "propertyName",
                        brandCode = "code",
                        addressLine1 = "address1",
                        addressCity = "city",
                        addressStateProvinceCode = "state",
                        addressCountryDescription = "country",
                        addressPostalCode = "000000",
                        phones = listOf("3051112222"),
                        latitude = 0.0,
                        longitude = 0.0,
                        countryCode = "1"
                )
        )
    }

    private fun setupFolioData() {
        every { mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_CREDIT) } returns "Credit"
        val amountModel = setupAmountModel()
        val tripsBasicInformationModel = setupTripsInformationModel()
        val accommodationsModel = setupAccommodationsModel(amountModel)
        val splitsModel = setupSplitsModel(amountModel)
        coEvery {
            folioRepository.getFolios(
                    rewardsNumber = "12345678", startDate = "2024-10-29", endDate = "2024-10-29",
                    propertyId = "propertyId"
            )
        } returns LoadingState.Success(
                listOf(
                        defaultData<FolioModel>().copy(
                                rewardsNumber = "12345678", startDate = "2024-10-29",
                                endDate = "2024-10-29", id = "propertyId",
                                tripsItemBasicInformation = listOf(tripsBasicInformationModel),
                                accommodations = listOf(accommodationsModel),
                                splits = listOf(splitsModel)
                        )
                )
        )
    }

    private fun setupUserInfoModel() {
        val userModel = defaultData<UserInfoModel>().copy(
                customerId = "123456789",
                addresses = listOf(
                        UserAddressModel(
                                addressCode = "addressCode",
                                state = "state",
                                country = "country",
                                addressType = "Work",
                                isMailingAddress = true,
                                isPrimaryAddress = true,
                                addressLine1 = "addressLine1",
                                city = "city"
                        )
                ),
                isNotificationSubscribed = false,
                isSubscribedForOffer = false
        )
        val customerModelStateUserInfoModel = mockk<MRTCustomerModelState<UserInfoModel>>()
        every { userRepository.userInfo } returns customerModelStateUserInfoModel
        every { customerModelStateUserInfoModel.observe(any(), any()) } returns flowOf(
                LoadingState.Success(userModel)
        )
    }

    private fun setupSplitsModel(amountModel: Amount): Splits {
        return defaultData<Splits>().copy(
                totalCharges = amountModel,
                totalCredits = amountModel,
                items = listOf(
                        Items(
                                transactionDate = "2024-10-29",
                                type = "CREDIT",
                                description = "description",
                                reference = "reference",
                                amount = amountModel
                        ),
                        Items(
                                transactionDate = "2024-10-29",
                                type = "CREDIT",
                                description = "description",
                                reference = "reference",
                                amount = amountModel
                        )
                )
        )
    }

    private fun setupAccommodationsModel(amountModel: Amount): Accommodations {
        return defaultData<Accommodations>().copy(
                startDate = "2024-10-29",
                endDate = "2024-10-29",
                roomNumber = "123",
                amount = amountModel
        )
    }

    private fun setupTripsInformationModel(): TripsBasicInformation {
        return defaultData<TripsBasicInformation>().copy(
                id = "id",
                confirmationNumber = "12345678",
                cancellationNumber = "12345678",
                startDate = "2024-10-29",
                endDate = "2024-10-29",
                creationDate = "2024-10-29",
                groupNumber = "12345678"
        )
    }

    private fun setupAmountModel(): Amount {
        return defaultData<Amount>().copy(
                originCurrency = "USD",
                originValue = 11.0,
                originValueDecimalPoint = 1,
                localeCurrency = "localeCurrency",
                localeValue = 11.0,
                localeValueDecimalPoint = 1
        )
    }
}
