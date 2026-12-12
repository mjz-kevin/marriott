package com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class CreateWishListViewModelTest :
    MarriottBaseViewModelTest<CreateWishListState, CreateWishListEvent, CreateWishListViewModel>() {
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val analytics: CreateWishlistAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): CreateWishListViewModel = CreateWishListViewModel(
            contentResolver,
            wishlistRepository,
            propertyRepository,
            authManager,
            userRepository,
            configRepository,
            analytics
    )

    override fun setup() {
        super.setup()
        setupPropertyMockData()
        setupUserMockData()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given create wishlist is loaded when viewmodel is initialised then the current state should have default values`() {
        //given
        setupViewModel()
        //when
        val initialState = viewModel.buildInitialState()
        //then
        initialState.wishlistName isEqualTo ""
        initialState.wishListNameError isEqualTo null
        initialState.isLoading isEqualTo false
        initialState.wishListItems.size isEqualTo 0
        initialState.wishListMode isEqualTo WishListMode.VIEW
        initialState.titleId isEqualTo R.string.WISHLIST_SAVE_TO_TITLE
        initialState.rightButtonTextId isEqualTo R.string.DONE_BUTTON_TITLE
        initialState.newWishlistImageURL isEqualTo ""
        initialState.wishlistMaximumCount isEqualTo 0
    }

    @Test
    fun `given create wishlist is loaded when viewmodel is initialised and config is fetched then current state should have values fetched from config`() {
        //given
        //when
        setupViewModel()
        //then
        currentState.wishlistMaximumCount isEqualTo 3
    }

    @Test
    fun `given create wishlist is loaded when user enters empty wishlist then current state should display error message`() {
        //given
        //when
        setupViewModel()
        viewModel.wishlistName("")
        //then
        currentState.wishListNameError isEqualTo "Must be between 2 and 50 characters."
    }

    @Test
    fun `given create wishlist is loaded when user enters wishlist name with less than min chars then current state should display error message`() {
        //given
        //when
        setupViewModel()
        viewModel.wishlistName("W")
        //then
        currentState.wishListNameError isEqualTo "Must be between 2 and 50 characters."
    }

    @Test
    fun `given create wishlist is loaded when user enters wishlist name with more than max chars then current state should display error message`() {
        //given
        //when
        setupViewModel()
        viewModel.wishlistName("W12345678901234567890123456789012345678901234567890")
        //then
        currentState.wishListNameError isEqualTo "Must be between 2 and 50 characters."
    }

    @Test
    fun `given create wishlist is loaded when user enters valid wishlist name then current state should not display error message`() {
        //given
        //when
        setupViewModel()
        viewModel.wishlistName("WishlistName")
        //then
        currentState.wishListNameError isEqualTo null
    }

    @Test
    fun `given create wishlist is loaded when user clicks on create new wishlist then wishlist should be deselected`() {
        //given
        //when
        setupViewModel()
        viewModel.onWishListClicked(
                WishListItem(title = "WL1", selected = true, propertyIds = emptyList())
        )
        //then
        currentState.wishListItems.find { it.title == "WL1" } isEqualTo null
    }

    @Test
    fun `given there are no wishlists when user clicks on heart icon from a property then wishlist with country name should be shown`() {
        //given
        every { wishlistRepository.userWishlist.observeUserWishlist() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserWishlistModel>().copy(
                                        wishlistList = emptyList()
                                )
                        )
                )
        //when
        setupViewModel()
        viewModel.updateWishlistDataFromFragment(
                wishListId = null,
                propertyCode = "Prop1",
                wishListMode = WishListMode.EDIT,
                changeClicked = false,
                isCreateNewWishList = false
        )
        //then
        currentState.wishlistName isEqualTo "Prop1City, Prop1Country"
        currentState.titleId isEqualTo R.string.WISHLIST_CREATE_NEW_WISHLIST_TITLE
        currentState.rightButtonTextId isEqualTo R.string.GENERAL_SAVE_BUTTON
        currentState.newWishlistImageURL isNotEqualTo null
        currentState.wishListMode isEqualTo WishListMode.EDIT
    }

    @Test
    fun `given createWishlist screen is loaded with default wishlistName and existing wishlist has the wishlist when user clicks on save then error should be displayed`() {
        //given
        every { wishlistRepository.userWishlist.observeUserWishlist() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserWishlistModel>().copy(
                                        wishlistList = listOf(
                                                defaultData<UserWishlist>().copy(
                                                        name = "Prop1City, Prop1Country"
                                                )
                                        )
                                )
                        )
                )
        //when
        setupViewModel()
        viewModel.updateWishlistDataFromFragment(
                wishListId = null,
                propertyCode = "Prop1City",
                wishListMode = WishListMode.EDIT,
                changeClicked = false,
                isCreateNewWishList = false
        )
        currentState.rightButtonTextId isEqualTo R.string.GENERAL_SAVE_BUTTON
        viewModel.wishlistName("Prop1City, Prop1Country")
        viewModel.onClickRightButton()
        //then
        currentState.wishListNameError isEqualTo "This name already exists."
    }

    @Test
    fun `given createWishlist screen is loaded when user doesn't enter any wishlist name and clicks on save then invalid wishlistName error should be displayed`() {
        //given
        every { wishlistRepository.userWishlist.observeUserWishlist() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserWishlistModel>().copy(
                                        wishlistList = listOf(
                                                defaultData<UserWishlist>().copy(
                                                        name = "Prop1City, Prop1Country"
                                                )
                                        )
                                )
                        )
                )
        //when
        setupViewModel()
        viewModel.updateWishlistDataFromFragment(
                wishListId = null,
                propertyCode = "Prop1City",
                wishListMode = WishListMode.EDIT,
                changeClicked = false,
                isCreateNewWishList = false
        )
        currentState.rightButtonTextId isEqualTo R.string.GENERAL_SAVE_BUTTON
        viewModel.wishlistName("")
        viewModel.onClickRightButton()
        //then
        currentState.wishListNameError isEqualTo "Must be between 2 and 50 characters."
    }

    @Test
    fun `given wishlists exists when user clicks on rename on a wishlist then after save wishlist should be renamed`() {
        //given
        every { wishlistRepository.userWishlist.observeUserWishlist() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserWishlistModel>().copy(
                                        wishlistList = listOf(
                                                defaultData<UserWishlist>().copy(
                                                        wishlistId = "wishlistId1",
                                                        name = "Prop1City, Prop1Country"
                                                )
                                        )
                                )
                        )
                )
        //when
        setupViewModel()
        viewModel.updateWishlistDataFromFragment(
                wishListId = "wishlistId1",
                propertyCode = "Prop1",
                wishListMode = WishListMode.RENAME,
                changeClicked = false,
                isCreateNewWishList = false
        )
        currentState.rightButtonTextId isEqualTo R.string.GENERAL_SAVE_BUTTON
        viewModel.wishlistName("RenamedProp1City, Prop1Country")
        every { wishlistRepository.userWishlist.observeUserWishlist() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserWishlistModel>().copy(
                                        wishlistList = listOf(
                                                defaultData<UserWishlist>().copy(
                                                        name = "RenamedProp1City, Prop1Country"
                                                )
                                        )
                                )
                        )
                )
        viewModel.onClickRightButton()
        //then
        currentState.titleId isEqualTo R.string.WISHLIST_OPTIONS_RENAME
        currentState.wishListItems[0].title isEqualTo "RenamedProp1City, Prop1Country"
    }

    @Test
    fun `given user has saved favorite properties and no wishlists when User clicks on wishlist tab then saved properties should be moved to default favourite wishlist`() {
        //given
        val savedPropertyIds = listOf("Prop1", "Prop2")
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        defaultData<UserInfoModel>().copy(
                                savedPropertyIds = savedPropertyIds,
                        )
                )
        )

        every { wishlistRepository.userWishlist.observeUserWishlist() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserWishlistModel>().copy(
                                        wishlistList = null,
                                        shouldConvertFavorites = true
                                )
                        )
                )

        //when
        setupViewModel()
        viewModel.updateWishlistDataFromFragment(
                wishListId = null,
                propertyCode = "Prop1",
                wishListMode = WishListMode.VIEW,
                changeClicked = false,
                isCreateNewWishList = false
        )
        //then
        currentState.wishListItems[0].propertyIds.toString() isEqualTo "[Prop1, Prop2]"
    }

    @Test
    fun `given create wishlist list dialog is shown when user clicks on back key then Backevent should be triggered`() {
        //given
        setupViewModel()
        //when
        viewModel.updateWishlistDataFromFragment(
                wishListId = null,
                propertyCode = "Prop1",
                wishListMode = WishListMode.EDIT,
                changeClicked = false,
                isCreateNewWishList = true
        )
        viewModel.onBackButtonClicked()
        //then
        verifyEvent(CreateWishListEvent.NavigateBack)
    }

    private fun setupPropertyMockData() {
        every {
            propertyRepository.getPropertyInformation(propertyCode = any())
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = "Prop1",
                        propertyName = "Prop1 PropertyName",
                        addressCity = "Prop1City",
                        addressStateProvinceCode = null,
                        addressCountryDescription = "Prop1Country"
                )
        )

        every {
            propertyRepository.getPropertyInformation(
                    propertyCodeList = any(), sortOrderList = any(), sort = any()
            )
        } returns mockModelStateSuccess(
                buildPropertyInfoModelData()
        )
    }

    private fun buildPropertyInfoModelData() = listOf(
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "Prop1",
                    propertyName = "Prop1 PropertyName",
                    primaryImageModel = defaultData<ImageModel>().copy(
                            imageUrl = "Prop1ImageUrl"
                    )
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "Prop2",
                    propertyName = "Prop2 PropertyName",
                    primaryImageModel = defaultData<ImageModel>().copy(
                            imageUrl = "Prop2ImageUrl"
                    )
            )
    )

    private fun setupUserMockData() {
        coEvery {
            configRepository.config()
        } returns flowOf(
                defaultData<ConfigModel>().copy(
                        maxWishlistAllowed = 3,
                        maxPropertiesAllowedPerWishlist = 5
                )
        )
        every {
            contentResolver.getString(R.string.WISHLIST_INVALID_NAME)
        } returns "Must be between 2 and 50 characters."
        every {
            contentResolver.getString(R.string.WISHLIST_EXISTS)
        } returns "This name already exists."
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(defaultData<UserInfoModel>())
        )

        coEvery {
            wishlistRepository.updateWishList(any())
        } returns defaultData<UserWishlistModel>().copy(
                wishlistList = listOf(
                        defaultData<UserWishlist>().copy(
                                wishlistId = "WL1",
                                name = "WL1Name"
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "WL2",
                                name = "WL2Name"
                        )
                )
        )
        every { authManager.customerIdOrEmpty } returns "signedInUser"
    }
}
