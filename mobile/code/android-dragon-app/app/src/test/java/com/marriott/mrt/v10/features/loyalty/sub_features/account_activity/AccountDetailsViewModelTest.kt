package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.folio.FolioModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.folio.FolioRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountActivityAddressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountActivityHotelBillItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailWishlistAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsState
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AccountDetailsViewModelTest :
    MarriottBaseViewModelTest<AccountDetailsState, AccountDetailsEvents, AccountDetailsViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val folioRepository: FolioRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> =
            mockk(relaxed = true)
    private val analytics: AccountDetailsAnalytics = mockk(relaxed = true)
    private val wishlistAnalytics: AccountDetailWishlistAnalytics = mockk(relaxed = true)
    private val wishListRepository: WishlistRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private lateinit var displayedDateFormat: SimpleDateFormat
    private val date = Date(0L)

    override fun viewModelProvider(): AccountDetailsViewModel = AccountDetailsViewModel(
            userRepository = userRepository,
            propertyRepository = propertyRepository,
            folioRepository = folioRepository,
            dateResolver = dateResolver,
            mrtContentResolver = mrtContentResolver,
            bookingRepository = bookingRepository,
            analytics = analytics,
            wishlistAnalytics = wishlistAnalytics,
            wishlistRepository = wishListRepository,
            featureFlagRepository = featureFlagRepository
    )

    @Test
    fun `given viewModel is initialized when building initial state then initial state check`() {
        //given
        setupAccountDetailsData()
        //when
        setupViewModel()
        //then
        val viewState = viewModel.buildInitialState()
        viewState.title isEqualTo null
        viewState.propertyId isEqualTo null
        viewState.propertyIsFavourite isEqualTo null
        viewState.hotelBillList isEqualTo  null
    }

    @Test
    fun `given viewModel initialized when events called then verify basic events`() {
        //given
        setupAccountDetailsData()
        setupFolioData()
        setupViewModel()
        setAccountActivityItemData()
        //when
        viewModel.onHotelBillClicked(
                AccountActivityHotelBillItem("id", "", "", "propertyId")
        )
        viewModel.navigateBack()
        viewModel.onStayAgainClicked()
        //then
        verifyEvents(
                AccountDetailsEvents.OnHotelBillClicked("id", "propertyId"),
                AccountDetailsEvents.NavigateBack,
                AccountDetailsEvents.OnStayAgainClicked("propertyId")
        )
    }

    @Test
    fun `given viewModel initialized when location called then verify onLocationClicked event`() {
        //given
        setupAccountDetailsData()
        setupViewModel()
        //when
        viewModel.onLocationClicked(
                AccountActivityAddressItem(
                        "address",
                        0.0,
                        0.0,
                        "",
                        "",
                        "",
                        ""
                )
        )
        //then
        verifyEvent(
                AccountDetailsEvents.OnLocationClicked(0.0, 0.0, "", "address", "")
        )
    }

    @Test
    fun `given viewModel initialized when phone number clicked then verify OnPhoneNumberClicked event`() {
        //given
        setupAccountDetailsData()
        setupViewModel()
        //when
        viewModel.onPhoneNumberClicked("123123")
        //then
        verifyEvent(
                AccountDetailsEvents.OnPhoneNumberClicked("123123")
        )
    }

    @Test
    fun `given viewModel initialized when setAccountActivityDetails with wishlist flag true then verify Account Activity Details`() {
        //given
        setupAccountDetailsData()
        setupFolioData()
        setupViewModel()
        //when
        setAccountActivityItemData()
        //then
        currentState.title isEqualTo "name"
        currentState.propertyId isEqualTo "propertyId"
        currentState.hotelBillList!!.isEmpty() isEqualTo false
    }

    @Test
    fun `given viewModel initialized when setAccountActivityDetails with empty folio then verify Account Activity Details`() {
        //given
        setupAccountDetailsData()
        coEvery {
            folioRepository.getFolios(
                    rewardsNumber = "15", startDate = "2024-10-29", endDate = "2024-10-29",
                    propertyId = "propertyId"
            )
        } returns LoadingState.Success(emptyList())
        setupViewModel()
        //when
        setAccountActivityItemData()
        //then
        currentState.title isEqualTo "name"
        currentState.propertyId isEqualTo "propertyId"
        currentState.hotelBillList!!.isEmpty() isEqualTo true
    }

    @Test
    fun `given viewModel initialized when setAccountActivityDetails with wishlist flag false then verify Account Activity Details`() {
        //given
        setupAccountDetailsData(false)
        setupViewModel()
        setupFolioData()
        //when
        setAccountActivityItemData()
        //then
        currentState.title isEqualTo "name"
        currentState.propertyId isEqualTo "propertyId"
        currentState.hotelBillList!!.isEmpty() isEqualTo false
    }

    @Test
    fun `given setAccountActivityDetails when onFavouriteClicked then verify DisplayConfirmationMessage event not called`() {
        //given
        setupAccountDetailsData()
        setupWishlistData()
        val action: WishListInfoActionImpl = mockk()
        coEvery {
            action.addPropertyToWishlist(
                    "propertyId"
            )
        } returns WishListActionResult.Complete(
                "complete"
        )
        //when
        setupViewModel()
        viewModel.onFavoriteClicked()
        //then
        verify { wishlistAnalytics.propertyHeartClicked() }
        verifyEvent(
                AccountDetailsEvents.DisplayConfirmationMessage("complete", ""),
                exactly = 0
        )
    }

    @Test
    fun `given setAccountActivityDetails when onFavouriteClicked with WishListMode VIEW then verify LaunchBottomSheet event`() {
        //given
        setupAccountDetailsData()
        setupWishlistData()
        val action: WishListInfoActionImpl = mockk()
        coEvery {
            action.addPropertyToWishlist(
                    "propertyId"
            )
        } returns WishListActionResult.LaunchBottomSheet(
                WishListMode.VIEW
        )
        setupFolioData()
        setupViewModel()
        setAccountActivityItemData()
        //when
        viewModel.onFavoriteClicked()
        //then
        verify { wishlistAnalytics.propertyHeartClicked() }
        verifyEvent(AccountDetailsEvents.NavigateToCreateWishList("propertyId"))
    }

    @Test
    fun `given setAccountActivityDetails when onFavouriteClicked with WishListMode EDIT then verify LaunchBottomSheet event`() {
        //given
        setupAccountDetailsData()
        setupWishlistData()
        val action: WishListInfoActionImpl = mockk()
        coEvery {
            action.addPropertyToWishlist(
                    "propertyId"
            )
        } returns WishListActionResult.LaunchBottomSheet(
                WishListMode.EDIT
        )
        setupFolioData()
        //when
        setupViewModel()
        setAccountActivityItemData()
        viewModel.onFavoriteClicked()
        //then
        verify { wishlistAnalytics.propertyHeartClicked() }
        verifyEvent(AccountDetailsEvents.NavigateToCreateWishList("propertyId"))
    }

    @Test
    fun `given setAccountActivityDetails when collectWishListStatus called then verify favoriteIconStatus state`() {
        //given
        setupAccountDetailsData()
        setupWishlistData()
        val action: WishListInfoActionImpl = mockk()
        coEvery {
            action.addPropertyToWishlist(
                    "propertyId"
            )
        } returns WishListActionResult.LaunchBottomSheet(
                WishListMode.VIEW
        )
        setupFolioData()
//        val capturedCallback = slot<suspend (isInWishList: Boolean) -> Unit>()
//        coEvery {
//            action.collectWishListStatus(
//                    coroutineScope = any(), propertyId = "propertyId", capture(capturedCallback)
//            )
//        }
        //when
        setupViewModel()
        setAccountActivityItemData()
        //then
        currentState.title isEqualTo "name"
        currentState.propertyId isEqualTo "propertyId"
        currentState.propertyIsFavourite isEqualTo false
    }

    private fun setupUserRewards(userRewardsModel: UserRewardsModel? = null) {
        every { userRewardsModelState.observe() } returns flowOf(
                LoadingState.Success(
                        userRewardsModel ?: defaultData<UserRewardsModel>().copy(
                                rewardsNumber = "15"
                        )
                )
        )
        every { userRepository.rewards } returns userRewardsModelState
    }

    private fun setupFolioData() {
        coEvery {
            folioRepository.getFolios(
                    rewardsNumber = "15", startDate = "2024-10-29", endDate = "2024-10-29",
                    propertyId = "propertyId"
            )
        } returns LoadingState.Success(
                listOf(
                        defaultData<FolioModel>().copy(
                                rewardsNumber = "15", startDate = "2024-10-29",
                                endDate = "2024-10-29", id = "propertyId"
                        )
                )
        )
    }

    private fun setupAccountDetailsData(wishlistFlag: Boolean = true) {
        setupUserRewards()
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_FEATURE
            )
        } returns wishlistFlag
        displayedDateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        every {
            dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_FULL)
        } returns displayedDateFormat
        every {
            dateResolver.genericDateParse("1")
        } returns date
        every {
            propertyRepository.getPropertyInformation(
                    "propertyId"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>().copy(
                        "propertyId",
                        propertyName = "name",
                        brandCode = "code",
                        addressLine1 = "address1",
                        addressCity = "city",
                        addressStateProvinceCode = "state",
                        addressCountryDescription = "country",
                        addressPostalCode = "000000",
                        phones = listOf("3051112222")
                )
        )
    }

    private fun setupWishlistData() {
        every { wishListRepository.getDefaultWishListId() } returns "1"
        val userWishlistModel = defaultData<UserWishlistModel>().copy(
                wishlistList = listOf(
                        UserWishlist(
                                name = "wishlist",
                                startDate = Date(0L),
                                endDate = Date(0L),
                                numRooms = 5,
                                numGuests = 5,
                                properties = listOf("marriott")
                        )
                )
        )
        every { wishListRepository.userWishlist } returns mockCustomerModelStateSuccess(
                userWishlistModel
        )
    }

    private fun setAccountActivityItemData() {
        val data = mockk<AccountActivityItem>(relaxed = true)
        every { data.date } returns "Oct 29 2024"
        every { data.startDate } returns "2024-10-29"
        every { data.endDate } returns "2024-10-29"
        every { data.title } returns "test"
        every { data.propertyId } returns "propertyId"
//        val data = defaultData<AccountActivityItem>().copy(
//                date = ,
//                startDate = "2024-10-29",
//                endDate = ,
//                title = "test",
//                propertyId = "propertyId"
//        )
        viewModel.setAccountActivityDetails(data)
    }
}
