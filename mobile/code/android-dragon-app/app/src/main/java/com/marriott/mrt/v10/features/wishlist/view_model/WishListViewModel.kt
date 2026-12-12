package com.marriott.mrt.v10.features.wishlist.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FetchWishlistScreen.TRANSACTION
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.wishlist.WishListAnalytics
import com.marriott.mrt.v10.features.wishlist.adapter.AddToWishlistButtonItemAction
import com.marriott.mrt.v10.features.wishlist.adapter.CreateWishlistButtonItemAction
import com.marriott.mrt.v10.features.wishlist.adapter.CreateWishlistTileItem
import com.marriott.mrt.v10.features.wishlist.adapter.MostLovedPropertyTileActions
import com.marriott.mrt.v10.features.wishlist.adapter.MostLovedPropertyTileItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListRetryActionCallback
import com.marriott.mrt.v10.features.wishlist.adapter.WishListRetryItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListSkeletonItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListTileAction
import com.marriott.mrt.v10.features.wishlist.adapter.WishListType
import com.marriott.mrt.v10.features.wishlist.adapter.WishlistHeaderItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model.CreateWishListViewModel.Companion.DEFAULT_FAVORITES_WISHLIST_NAME
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model.CreateWishListViewModel.Companion.WISHLIST_IMAGE_PREVIEW_SIZE
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WishListViewModel @Inject constructor(
        private val wishlistRepository: WishlistRepository,
        private val propertyRepository: PropertyRepository,
        private val preLoadPropertyRepository: PreLoadPropertyRepository,
        private val bookingRepository: BookingRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val configRepository: ConfigRepository,
        private val brandInfo: BrandInfo,
        private val authManager: AuthManager,
        userRepository: UserRepository,
        private val analytics: WishListAnalytics
) : MarriottBaseViewModel<WishListState, WishListEvent>(analytics),
        WishListTileAction,
        WishListRetryActionCallback,
        MostLovedPropertyTileActions,
        WishListInfoActions by WishListInfoActionImpl(
                wishlistRepository,
                userRepository,
                mrtContentResolver,
                featureFlagRepository
        ),
        CreateWishlistButtonItemAction,
AddToWishlistButtonItemAction {

    private val wishlistFlow =
            wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues()
                    .filterSignedIn(authManager)
    private val userInfo =
            userRepository.userInfo.observeUser().filterTerminalValues().filterSignedIn(authManager)

    private val loadingList = listOf(
            WishListSkeletonItem(),
            WishListSkeletonItem(),
            WishListSkeletonItem()
    )

    private val wishlistInfoActions: WishListInfoActions by lazy {
        this@WishListViewModel
    }

    private var mostLovedProperties: List<String> = listOf()

    private var wishLists: List<UserWishlist>? = null
    private var wishlistMaximumCount: Int = 0

    init {
        viewModelScope.launch {
            val configModel = configRepository.config().first()
            mostLovedProperties = configModel.mostLovedProperties
            wishlistMaximumCount = configModel.maxWishlistAllowed
        }

        viewModelScope.launch {
            CrashReporter.startTransaction(tag = TRANSACTION)
            populateWishList()
        }
    }

    override fun buildInitialState(): WishListState = WishListState(
            wishListItems = loadingList
    )

    override fun onWishListClicked(wishListItem: WishListItem) {
        wishListItem.id?.let {
            sendEvent(
                    WishListEvent.NavigateToWishListDetails(
                            wishListId = it,
                            wishListItem.propertyIds,
                            wishListItem.title.orEmpty()
                    )
            )
        }
    }

    override fun onClickCreateWishlist() {
        clearBookingModel()
        goToCreateWishlist()
        analytics.trackCreateWishlistCTAButtonClicked()
    }

    override fun onClickAddToWishlist() {
        clearBookingModel()
        // Checking if the wishlists list reached max limit.
        // If max limit is reached then show limit reached message else
        // open Create wishlist bottom sheet to create new one
        if ((wishLists?.size ?: 0) >= wishlistMaximumCount) {
            sendEvent(WishListEvent.ShowMaxWishlistLimitReachedMessage)
        } else {
            goToCreateWishlist()
        }
        analytics.trackCreateWishlistPlusIconClicked()
    }

    fun onClickBack() {
        sendEvent(WishListEvent.NavigateBack)
    }

    /**
     *  fun to delete wish list and update remaining items to server.
     *  @param wishListId id of selected wishlist.
     */
    fun onDeleteClicked(wishListId: String) {
        val wishListItemsList = currentState.wishListItems.filterIsInstance<WishListItem>()
        val updatedList = wishListItemsList.filterNot { it.id == wishListId }
        viewModelScope.launch {
            wishlistRepository.updateWishList(updatedList)
            analytics.trackDeleteWishlistClick()
        }
    }

    override fun onRetryClicked() {
        wishlistRepository.userWishlist.forceUpdate()
        updateState {
            copy(wishListItems = loadingList)
        }
    }

    /**
     * End Wishlist screen moment when enter leaves page
     */
    fun embraceMomentEndTransaction() {
        viewModelScope.launch {
            /**
             * We have two API call Fetch/Update in this screen, hence we are ending the embrace moment
             * on finish of this screen.
             */
            CrashReporter.endTransaction(tag = TRANSACTION)
        }
    }

    /**
     * Start Wishlist screen moment when user visit page
     */
    fun embraceMomentStartTransaction() {
        viewModelScope.launch {
            CrashReporter.startTransaction(tag = TRANSACTION)
        }
    }

    private fun goToCreateWishlist() {
        sendEvent(WishListEvent.NavigateToCreateWishList("", WishListMode.EDIT, true))
    }

    /**
     * Clear booking model before the user
     * navigates back to booking flow
     */
    private fun clearBookingModel() {
        viewModelScope.launch {
            bookingRepository.clearBooking()
        }
    }

    private suspend fun populateWishList() {
        wishlistFlow.collectLatest { wishlistLoadingState ->
            val wishListItems = mutableListOf<GenericItem>()
            wishLists = wishlistLoadingState.value()?.wishlistList
            wishListItems.add(WishlistHeaderItem(this@WishListViewModel))

            when {
                wishlistLoadingState.isSuccess -> {
                    if (wishLists.isNullOrEmpty()) {
                        checkWishlistAndFavoritePropertiesState(wishListItems, wishlistLoadingState)
                    } else {
                        showWishList(wishListItems)
                    }
                }
                wishlistLoadingState.isError -> {
                    wishListItems.add(WishListRetryItem(actionCallback = this@WishListViewModel))
                    analytics.trackWishlistApiError()
                }
                else -> {
                    // no-op
                }
            }

            //fetch top 10 most loved properties on empty state
            mostLovedProperties.fetchPropertyInformation(wishListItems)
        }
    }

    private suspend fun showWishList(
            wishListItems: MutableList<GenericItem>
    ) {
        //we have wishlists!
        val wishListPreviewItems = mutableListOf<String>()
        wishLists?.forEach { userWishList ->
            val firstThree = userWishList.properties?.take(WISHLIST_IMAGE_PREVIEW_SIZE)
                    ?: emptyList()
            wishListPreviewItems.addAll(firstThree)
        }

        //load the property info for the first 3 items in each list
        var propertyInfoList: List<PropertyInfoModel>? = null
        if (wishListPreviewItems.isNotEmpty()) {
            val distinctList = wishListPreviewItems.distinct()

            // add logs to analyze APP-57873
            CrashReporter.leaveBreadcrumbMessageForPropertyList(
                this.javaClass.simpleName,
                "showWishList>distinctList",
                distinctList
            )

            propertyInfoList =
                    propertyRepository.getPropertyInformation(distinctList)
                            .observeProperties(distinctList.size).filterTerminalValues().first().value()
        }
        //loop through each wish list and build the item and add to list
        wishLists?.forEach { userWishList ->
            val wishListImages =
                    userWishList.properties?.take(WISHLIST_IMAGE_PREVIEW_SIZE)?.mapNotNull { propertyCode ->
                        propertyInfoList?.firstOrNull { it.propertyCode.equals(propertyCode, true) }
                                ?.getPrimaryImage()?.imageUrl
                    }

            val newItem = mapToWishListItem(userWishList, wishListImages)
            wishListItems.add(newItem)
        }
    }
    private suspend fun checkWishlistAndFavoritePropertiesState(
            wishListItems: MutableList<GenericItem>,
            wishlistLoadingState: LoadingState<UserWishlistModel>
    ) {
        val savedPropertyIds = userInfo.first().value()?.savedPropertyIds
        if (wishlistLoadingState.value()?.shouldConvertFavorites == true &&
            savedPropertyIds?.isNotEmpty() == true
        ) {
            getConvertedFavoriteItem(savedPropertyIds)?.let {
                wishListItems.add(it)
            }
        } else {
            /**
             * You are here when wishlist not initialized and UXL throws 422 error
             * send embrace moment for that
             */
            addToBreadCrumb(wishlistLoadingState)
        }
    }

    private fun mapToWishListItem(userWishList: UserWishlist, wishListImages: List<String>?) = WishListItem(
            id = userWishList.wishlistId,
            title = userWishList.name,
            propertiesSaved = mrtContentResolver.getString(
                    R.string.WISHLIST_PROPERTIES_SAVED,
                    userWishList.properties?.size.toString()
            ),
            propertyIds = userWishList.properties.orEmpty(),
            images = wishListImages,
            actions = this@WishListViewModel,
            itemType = WishListType.WISHLIST_TYPE_LANDING_PAGE
    )

    /**
     * checks to see if we should convert favorite items to a wish list or not
     */
    private suspend fun getConvertedFavoriteItem(savedPropertyIds: List<String>?): WishListItem? {
        if (savedPropertyIds?.isNotEmpty() == true) {
            val propertyImageList: MutableList<String> = mutableListOf()
            //load first three favorite prop info
            val propertyCodeList = savedPropertyIds.distinct().take(WISHLIST_IMAGE_PREVIEW_SIZE)

            // add logs to analyze APP-57873
            CrashReporter.leaveBreadcrumbMessageForPropertyList(
                this.javaClass.simpleName,
                "getConvertedFavoriteItem>propertyCodeList",
                propertyCodeList
            )

            val favPropertyInfo = propertyRepository.getPropertyInformation(
                propertyCodeList
            ).observeProperties().filterTerminalValues().first().value()

            //add images to list
            favPropertyInfo?.map { propertyInfoModel ->
                propertyInfoModel.getPrimaryImage()?.imageUrl?.let { propertyImageList.add(it) }
            }
            // User has properties in Favorites. Convert it into the Wishlist
            val wishListItem = WishListItem(
                    title = DEFAULT_FAVORITES_WISHLIST_NAME,
                    propertiesSaved = mrtContentResolver.getString(
                            R.string.WISHLIST_PROPERTIES_SAVED,
                            savedPropertyIds.size.toString()
                    ),
                    images = propertyImageList,
                    itemType = WishListType.WISHLIST_TYPE_LANDING_PAGE,
                    actions = this@WishListViewModel,
                    propertyIds = savedPropertyIds.distinct(),
            )

            //save the item to a wishlist
            createFavoritePropWishList(wishListItem)

            return wishListItem
        }
        return null
    }

    /**
     * Takes the converted item and tries to save it to a wishlist
     */
    private fun createFavoritePropWishList(wishListItem: WishListItem) = viewModelScope.launch {
        wishlistRepository.updateWishList(listOf(wishListItem))
    }

    private fun addToBreadCrumb(wishlistLoadingState: LoadingState<UserWishlistModel>) {
        CrashReporter.leaveBreadCrumb(
                currentClass = WishListViewModel::class.java,
                methodName = "PopulateWishList",
                details = mutableMapOf<String, Any>().apply {
                    this["errorDescription"] =
                            "Got 422 because of UXL throws error when wishlist not initialized"
                    CrashReporter.getErrorInfo(error = wishlistLoadingState.getApiError())
                }.toString()
        )
    }

    private suspend fun List<String>.fetchPropertyInformation(wishListItems: MutableList<GenericItem>) {
        val mostLovedPropertyList: MutableList<GenericItem> = mutableListOf()
        val userWishlists = wishListItems.filterIsInstance<WishListItem>()

        //Creating Create wishlist tile item here if user wishlist is empty
        if (userWishlists.isEmpty()) {
            wishListItems.add(
                    CreateWishlistTileItem(
                    titleRes = R.string.CREATE_YOUR_WISHLIST_TITLE,
                    subTitleRes = R.string.CREATE_YOUR_WISHLIST_SUB_TITLE,
                    action = this@WishListViewModel

            )
            )
        }

        val fetchPreLoadPropertyInfoList = preLoadPropertyRepository.getPropertyInfoFromPreload(this)

        fetchPreLoadPropertyInfoList
                .mapToWishListDetailsItem(CarouselBaseTileListItem.TileItemType.WISHLIST_MOST_LOVED_PROPERTY)
                .let { mostLovedPropertyList.add(it) }
        wishListItems.addAll(mostLovedPropertyList.shuffled())

        updateState {
            copy(
                    wishListItems = currentState.wishListItems diffUtil wishListItems,
            )
        }
    }

    private fun List<PreLoadPropertyModel>.mapToWishListDetailsItem(tileItemType: CarouselBaseTileListItem.TileItemType): GenericItem {
        return CarouselBaseTileListItem(
                tileItemType = tileItemType,
                carouselTileList = this.map { preLoadPropertyModel ->
                    MostLovedPropertyTileItem(
                            propertyName = preLoadPropertyModel.propertyName,
                            imageUrl = preLoadPropertyModel.imageURL,
                            propertyLogoImageRes = brandInfo.getBrandLogoWithoutExclusions(preLoadPropertyModel.brand),
                            propertyCode = preLoadPropertyModel.propertyCode,
                            action = this@WishListViewModel,
                            wishlistInfoActions = wishlistInfoActions
                    )
                },
                contentResolver = mrtContentResolver
        )
    }

    override fun onMostLovedPropertyHeartIconClicked(propertyCode: String?, primaryImageUrl: String?) {
        viewModelScope.launch {
            propertyCode?.let {
                addPropertyToWishlist(it).let { result ->
                    when (result) {
                        is WishListActionResult.LaunchBottomSheet -> sendEvent(
                                WishListEvent.NavigateToCreateWishList(it, result.viewMode, false)
                        )
                        is WishListActionResult.Complete -> sendEvent(
                                WishListEvent.DisplayConfirmationMessage(
                                        result.message,
                                        it,
                                        primaryImageUrl.getOrDefault()
                                )
                        )
                    }
                }
            }
            analytics.trackMostLovedPropertyHeartIconClicked()
        }
    }

    override fun onMostLovedPropertyItemClicked(propertyCode: String?) {
        sendEvent(WishListEvent.NavigateToHotelDetails(propertyCode.orEmpty()))
    }
}
