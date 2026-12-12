package com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.replace
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FetchWishlistScreen.TRANSACTION
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListTileAction
import com.marriott.mrt.v10.features.wishlist.adapter.WishListType
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils.mapPropertyIdsToUppercase
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateWishListViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val wishlistRepository: WishlistRepository,
        private val propertyRepository: PropertyRepository,
        authManager: AuthManager,
        userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val analytics: CreateWishlistAnalytics
) : MarriottBaseViewModel<CreateWishListState, CreateWishListEvent>(analytics), WishListTileAction {
    private var propertyCode: String? = null
    private var wishListId: String? = null
    private var newWishListImageUrl: String = ""
    private var propertyInfoList: List<PropertyInfoModel>? = null
    private var selectedWishlistNames: MutableList<String> = ArrayList()

    private var isCreateNewWishList: Boolean = false

    private val wishlistFlow =
            wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues()
                    .filterSignedIn(authManager)

    private val userInfo =
            userRepository.userInfo.observeUser().filterTerminalValues().filterSignedIn(authManager)

    private var maxPropertiesAllowedPerWishList: Int? = null
    private var hasWishListLoaded = false

    companion object {
        private const val WISHLIST_NAME_MINIMUM_LENGTH = 2
        private const val WISHLIST_NAME_MAXIMUM_LENGTH = 50
        private const val WISHLIST_PROPERTY_LIMIT = 35
        const val DEFAULT_FAVORITES_WISHLIST_NAME = "My First Wishlist"
        const val WISHLIST_IMAGE_PREVIEW_SIZE = 3
        const val CREATE_WISHLIST_IMAGE_PREVIEW_SIZE = 1
    }

    init {
        viewModelScope.launch {
            CrashReporter.startTransaction(tag = TRANSACTION)
        }

        viewModelScope.launch {
            val configModel = configRepository.config().first()
            updateState {
                copy(wishlistMaximumCount = configModel.maxWishlistAllowed)
            }
            maxPropertiesAllowedPerWishList = configModel.maxPropertiesAllowedPerWishlist
        }
    }

    /**
     * Text watcher for Wishlist EditText
     */
    val wishlistName = fun(name: String) {
        updateState {
            val errorId = name.validateWishListName()
            copy(
                    wishListNameError = errorId?.let { contentResolver.getString(it) },
                    wishlistName = name
            )
        }
    }

    override fun buildInitialState(): CreateWishListState = CreateWishListState(
            titleId = R.string.WISHLIST_SAVE_TO_TITLE,
            rightButtonTextId = R.string.DONE_BUTTON_TITLE,
            wishListMode = WishListMode.VIEW
    )

    override fun onWishListClicked(wishListItem: WishListItem) {
        updatePropertyInWishList(wishListItem)
    }

    /**
     * This method updates the arguments passed from Fragment to viewModel
     */
    fun updateWishlistDataFromFragment(
            wishListId: String?,
            propertyCode: String,
            wishListMode: WishListMode,
            changeClicked: Boolean,
            isCreateNewWishList: Boolean
    ) {
        this.isCreateNewWishList = isCreateNewWishList
        if (this.wishListId != null || this.propertyCode != null) {
            return // we don't want to fire this twice.
        }
        if (wishListMode == WishListMode.VIEW) {
            analytics.trackEditWishlist()
        }
        this.wishListId = wishListId
        this.propertyCode = propertyCode.uppercase()
        val isRename = wishListMode == WishListMode.RENAME
        if (wishListMode == WishListMode.VIEW) {
            //If User had clicked, "Change" then clear the Default Wishlist
            wishlistRepository.setSessionDefaultWishList(null)
        }
        updateState {
            copy(
                    wishListMode = wishListMode,
                    titleId = if (isRename) R.string.WISHLIST_OPTIONS_RENAME else titleId,
                    rightButtonTextId = if (wishListMode == WishListMode.RENAME || wishListMode == WishListMode.EDIT) R.string.GENERAL_SAVE_BUTTON else rightButtonTextId
            )
        }
        viewModelScope.launch {
            populateWishList(changeClicked, isCreateNewWishList)
        }
    }

    /**
     * This method is the onclick listener for Create New Wishlist.
     * If the wishlist is empty, then right button will be "Create" in Edit Mode.
     * If the wishlist exists, then right button is "Save" in Edit Mode
     * In View Mode of wishlist, "Done" will be the right button
     */
    fun onClickCreateNewWishList() {
        val titleId = R.string.WISHLIST_CREATE_NEW_WISHLIST_TITLE
        val rightButtonTextId = R.string.GENERAL_SAVE_BUTTON

        if (currentState.wishListMode != WishListMode.RENAME) {
            updateState {
                copy(wishListMode = WishListMode.EDIT)
            }
        }
        updateState {
            copy(
                    titleId = titleId,
                    rightButtonTextId = rightButtonTextId,
            )
        }

        analytics.trackCreateWishListClick()
    }

    /**
     * This method is the onClick listener for Save, Create and Done right buttons.
     */
    fun onClickRightButton() {
        when (currentState.rightButtonTextId) {
            R.string.GENERAL_SAVE_BUTTON -> {
                if (currentState.wishListMode != WishListMode.VIEW && currentState.wishListNameError == null) {
                    validateAndSaveWishList()
                }
                analytics.trackSaveWishlistClick()
            }

            R.string.DONE_BUTTON_TITLE -> sendEvent(CreateWishListEvent.NavigateBack)
        }
    }

    /**
     * If the "Create Wishlist" popup is opened by Create Wishlist CTA from Wishlist Landing page, then
     * clicking the back arrow should dismiss the dialog.
     * This method is the onClick Listener for back to the Wishlist Mode as View [WishListMode.VIEW]
     * Back button visibility should gone based on [WishListMode] enum
     */
    fun onBackButtonClicked() {
        if (isCreateNewWishList) {
            sendEvent(CreateWishListEvent.NavigateBack)
            return
        }
        updateState {
            copy(
                    wishListMode = WishListMode.VIEW,
                    rightButtonTextId = R.string.DONE_BUTTON_TITLE
            )
        }
    }

    private suspend fun populateWishList(changeClicked: Boolean, isCreateNewWishList: Boolean) {
        updateState {
            copy(isLoading = true)
        }

        wishlistFlow.collectLatest { wishlistLoadingState ->
            val wishListItems = mutableListOf<WishListItem>()
            val wishLists = wishlistLoadingState.value()?.wishlistList

            if (wishLists.isNullOrEmpty()) {
                wishListItems.addAll(populateEmptyStateWishlist(wishlistLoadingState))
            } else {
                wishListItems.addAll(
                        populateCurrentWishlist(
                                wishLists = wishLists,
                                changeClicked = changeClicked,
                        )
                )
                // If the user clicks '+' icon in Wishlist screen, populate onClickCreateNewWishList()
                if (isCreateNewWishList) {
                    onClickCreateNewWishList()
                }
            }
            hasWishListLoaded = true
            displayWishlist(wishListItems, wishlistLoadingState)
        }
    }

    private suspend fun populateCurrentWishlist(
            wishLists: List<UserWishlist>,
            changeClicked: Boolean,
    ): List<WishListItem> {
        val wishListItems = mutableListOf<WishListItem>()
        //we have wishlists!
        val wishListPreviewItems = mutableListOf<String>()

        //when creating a new wish list, we want to load property info for the selected property
        propertyCode?.let { wishListPreviewItems.add(it) }

        wishLists.forEach { userWishList ->
            val firstProp =
                    userWishList.properties?.take(CREATE_WISHLIST_IMAGE_PREVIEW_SIZE)
                            ?: emptyList()
            wishListPreviewItems.addAll(firstProp)
        }

        //load the property info for the first 3 items in each list
        val distinctList = wishListPreviewItems.distinct()

        // add logs to analyze APP-57873
        CrashReporter.leaveBreadcrumbMessageForPropertyList(
            this.javaClass.simpleName,
            "populateCurrentWishlist>distinctList",
            distinctList
        )

        propertyInfoList =
                propertyRepository.getPropertyInformation(distinctList)
                        .observeProperties(distinctList.size).filterTerminalValues().first()
                        .value()

        //loop through each wish list and build the item and add to list
        wishLists.forEach { userWishList ->
            val properties = mapPropertyIdsToUppercase(userWishList.properties)?.toMutableList()

            //When Change CTA happened in Toast skip respective property being added to Wishlist
            properties?.removeIf {
                changeClicked && it == propertyCode
            }

            val newItem = WishListItem(
                    id = userWishList.wishlistId,
                    title = userWishList.name,
                    propertiesSaved = contentResolver.getString(
                            R.string.WISHLIST_PROPERTIES_SAVED,
                            properties?.size.toString()
                    ),
                    propertyIds = properties.orEmpty(),
                    images = properties?.getWishListImages(),
                    actions = this@CreateWishListViewModel,
                    itemType = WishListType.WISHLIST_TYPE_CREATE_WISHLIST,
                    selected = properties?.contains(propertyCode).getOrFalse(),
                    isMaxAllowedPropertiesSavedPerWishlistReached = isMaxPropertiesPerWishlistLimitReached(
                            properties
                    )
            )

            wishListItems.add(newItem)
        }
        return wishListItems
    }

    private suspend fun populateEmptyStateWishlist(wishlistLoadingState: LoadingState<UserWishlistModel>): List<WishListItem> {
        //if we haven't converted favorites to wishlist yet, check userInfo
        val favoritesListItems = mutableListOf<WishListItem>()
        if (wishlistLoadingState.value()?.shouldConvertFavorites == true) {
            getConvertedFavoriteItem()?.let {
                favoritesListItems.add(it)
            }
        } else {
            //no converted items and we may have errors
            if (wishlistLoadingState.isError) {
                CrashReporter.failTransaction(
                        TRANSACTION,
                        "${wishlistLoadingState.getApiError()?.httpStatus} ${wishlistLoadingState.getApiError()?.message}"
                )
                sendEvent(
                        CreateWishListEvent.DisplayErrorMessage(
                                contentResolver.getString(
                                        R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                )
                        )
                )
            }
            //If wishlist are empty,opening Create New modal instead of Save To
            onClickCreateNewWishList()
        }

        //regardless, load the property info for the property we have if its there.
        propertyCode?.let { propertyCode ->
            propertyRepository.getPropertyInformation(propertyCode).observeProperty()
                    .filterTerminalValues().first().value()?.let {
                        propertyInfoList = listOf(it)
                    }
        }

        return favoritesListItems
    }

    private suspend fun displayWishlist(wishListItems: List<WishListItem>, wishlistLoadingState: LoadingState<UserWishlistModel>) {
        //take built list and display to user
        val defaultName =
                propertyInfoList?.firstOrNull {
                    it.propertyCode.equals(
                            this.propertyCode.orEmpty(),
                            ignoreCase = true
                    )
                }
                        ?.getAutoPopulateWishlistName().orEmpty()

        newWishListImageUrl = propertyInfoList?.firstOrNull {
            it.propertyCode.equals(this.propertyCode.orEmpty(), ignoreCase = true)
        }?.getPrimaryImage()?.imageUrl.orEmpty()

        updateState {
            copy(
                    wishlistName = populateWishlistName(wishListItems, defaultName),
                    newWishlistImageURL = newWishListImageUrl,
                    isLoading = false,
                    wishListItems = wishListItems
            )
        }

        if (currentState.isMaxLimitReached) {
            analytics.trackTooManyWishlists()
        }

        if (wishlistLoadingState.isError) {
            analytics.trackWishlistApiError()
        }
    }

    private suspend fun getConvertedFavoriteItem(): WishListItem? {
        val savedPropertyIds = userInfo.first().value()?.savedPropertyIds
        if (savedPropertyIds?.isNotEmpty() == true) {
            val propertyImageList: MutableList<String> = mutableListOf()

            val propertyCodeList = savedPropertyIds.distinct().take(CREATE_WISHLIST_IMAGE_PREVIEW_SIZE)

            // add logs to analyze APP-57873
            CrashReporter.leaveBreadcrumbMessageForPropertyList(
                this.javaClass.simpleName,
                "getConvertedFavoriteItem>propertyCodeList",
                propertyCodeList
            )

            //load first three favorite prop info
            val favPropertyInfo = propertyRepository.getPropertyInformation(
                propertyCodeList
            ).observeProperties().filterTerminalValues().first().value()

            //add images to list
            favPropertyInfo?.map { propertyInfoModel ->
                propertyInfoModel.getPrimaryImage()?.imageUrl?.let { propertyImageList.add(it) }
            }

            // User has properties in Favorites. Convert it into the Wishlist

            return WishListItem(
                    title = DEFAULT_FAVORITES_WISHLIST_NAME,
                    propertiesSaved = contentResolver.getString(
                            R.string.WISHLIST_PROPERTIES_SAVED,
                            savedPropertyIds.size.toString()
                    ),
                    images = propertyImageList,
                    actions = this@CreateWishListViewModel,
                    itemType = WishListType.WISHLIST_TYPE_CREATE_WISHLIST,
                    selected = savedPropertyIds.contains(propertyCode).getOrFalse(),
                    isMaxAllowedPropertiesSavedPerWishlistReached = isMaxPropertiesPerWishlistLimitReached(
                            savedPropertyIds
                    ),
                    propertyIds = savedPropertyIds.distinct(),
            )
        }
        return null
    }

    private fun populateWishlistName(
            wishListItems: List<WishListItem>,
            defaultName: String
    ): String =
            when (currentState.wishListMode) {
                WishListMode.EDIT -> {
                    currentState.wishlistName.ifEmpty {
                        defaultName
                    }
                }

                WishListMode.RENAME -> {
                    wishListItems.firstOrNull {
                        it.id == wishListId
                    }?.title ?: defaultName
                }

                else -> defaultName
            }

    /**
     * This fun is for checking whether Allowed Properties saved per wishlist reached or not
     */
    private fun isMaxPropertiesPerWishlistLimitReached(properties: List<String>?): Boolean {
        val isWishlistFull = properties?.size.getOrDefault() >= maxPropertiesAllowedPerWishList.getOrDefault(
                WISHLIST_PROPERTY_LIMIT
        )
        if (isWishlistFull) {
            analytics.trackWishlistIsFull()
        }
        return isWishlistFull
    }

    private fun createWishList(wishListItem: WishListItem) {
        val updatedList = currentState.wishListItems.toMutableList().apply {
            add(0, wishListItem)
        }
        updateState {
            copy(
                    wishlistName = wishListItem.title.orEmpty(),
                    titleId = R.string.WISHLIST_SAVE_TO_TITLE,
                    wishListItems = currentState.wishListItems diffUtil updatedList,
                    wishListMode = WishListMode.VIEW,
                    rightButtonTextId = R.string.DONE_BUTTON_TITLE
            )
        }
        wishListItem.title?.let { selectedWishlistNames.add(it) }
    }

    private fun updatePropertyInWishList(wishListItem: WishListItem) {
        val updatedItem = if (wishListItem.selected) {
            analytics.trackRemovePropertyFromWishlistSaveToModal()
            val updatedProperties = wishListItem.propertyIds.toMutableList().apply {
                removeIf { it.equals(propertyCode, true) }
            }

            //remove from previously selected.
            selectedWishlistNames.remove(wishListItem.title)

            //remove property from wishlist and de-select
            wishListItem.copy(
                    selected = false,
                    propertiesSaved = contentResolver.getString(
                            R.string.WISHLIST_PROPERTIES_SAVED,
                            updatedProperties.size.toString()
                    ),
                    propertyIds = updatedProperties,
                    images = updatedProperties.getWishListImages()
            )
        } else {
            analytics.trackAddPropertyToWishlistSaveToModal()
            wishListItem.title?.let { selectedWishlistNames.add(it) }
            val updatedProperties = wishListItem.propertyIds.toMutableList().apply {
                propertyCode?.let { add(it) }
            }

            sendEvent(CreateWishListEvent.PerformHapticFeedback)

            //add property to wishlist and select it
            wishListItem.copy(
                    selected = true,
                    propertiesSaved = contentResolver.getString(
                            R.string.WISHLIST_PROPERTIES_SAVED,
                            updatedProperties.size.toString()
                    ),
                    propertyIds = updatedProperties,
                    images = updatedProperties.getWishListImages()
            )
        }

        updateState {
            copy(
                    titleId = R.string.WISHLIST_SAVE_TO_TITLE,
                    wishListItems = currentState.wishListItems diffUtil currentState.wishListItems.toMutableList()
                            .replace(wishListItem, updatedItem),
                    wishListMode = WishListMode.VIEW,
                    rightButtonTextId = R.string.DONE_BUTTON_TITLE
            )
        }
    }

    /**
     * Takes a list of property codes and returns the urls to use for those based on what is loaded
     * within this ViewModel.
     */
    private fun List<String>.getWishListImages() =
            take(CREATE_WISHLIST_IMAGE_PREVIEW_SIZE).mapNotNull { propertyCode ->
                propertyInfoList?.firstOrNull { it.propertyCode.equals(propertyCode, ignoreCase = true) }
                        ?.getPrimaryImage()?.imageUrl
            }

    /**
     * RenameWishList function first we need to filter the currentState.wishListItems by [wishListId]
     * which is coming from fragment to viewModel as arguments.
     * after that we need to update the current object with reNamed wishList in currentState.wishListItems
     * particular index.
     *
     * finally we need to call [updateRemoteWishlist] to update the re-named wishlist object along with other list
     * in remote server.
     */
    private fun renameWishList() {
        val updatedList: MutableList<WishListItem> = ArrayList()
        currentState.wishListItems.forEach {
            if (it.id == wishListId) {
                updatedList.add(it.copy(title = currentState.wishlistName))
            } else {
                updatedList.add(it)
            }
        }
        updateState {
            copy(wishListItems = currentState.wishListItems diffUtil updatedList)
        }
        viewModelScope.launch { updateRemoteWishlist() }
        analytics.trackRenameSavedWishlist()
    }

    /**
     * Checks to see if the name is in use by another wishlist while excluding those that have
     * the same Id for the WishList.
     */
    private fun isNameTaken(wishListName: String): Boolean =
            currentState.wishListItems.any {
                it.title.equals(wishListName.trim(), true) && it.id != this.wishListId
            }

    /**
     * Called when the fragment is being dismissed.
     */
    suspend fun updateRemoteWishlist() {
        if (!hasWishListLoaded) return
        val updatedList = wishlistRepository.updateWishList(wishlist = currentState.wishListItems)

        if (currentState.wishListMode != WishListMode.RENAME) {
            validateAndSetDefaultWishList(updatedList)
            if (selectedWishlistNames.isNotEmpty()) {
                propertyCode?.let { propertyCode ->
                    sendEvent(
                            CreateWishListEvent.PostSelectedWishlistData(
                                    WishListUtils.SelectedWishListData(
                                            title = selectedWishlistNames.toString().replace(Regex("[\\[\\]]"), ""),
                                            propertyId = propertyCode,
                                            propertyImageUrl = newWishListImageUrl
                                    )
                            )
                    )
                }
            }
            sendEvent((CreateWishListEvent.RemoteUpdateStatus(true)))
        }
    }

    private suspend fun PropertyInfoModel.getAutoPopulateWishlistName(): String {
        val userPrimaryAddressCountryCode =
                userInfo.first().value()?.addresses?.primaryOrFirst()?.countryCode.orEmpty()

        val autoPopulateName = StringBuilder(addressCity.orEmpty())
        when {
            userPrimaryAddressCountryCode == countryCode && addressStateProvinceCode?.isNotEmpty() == true -> {
                //NewYork, NY
                autoPopulateName.append(", $addressStateProvinceCode")
            }

            addressCountryDescription?.isNotEmpty() == true -> {
                //Bengaluru, India
                autoPopulateName.append(", $addressCountryDescription")
            }

            countryCode?.isNotEmpty() == true -> {
                //Corner scenario: when Country code is available and Country Description is empty
                autoPopulateName.append(", $countryCode")
            }
        }

        return autoPopulateName.toString()
    }

    private fun String.validateWishListName(): Int? =
            when {
                this.trim().isEmpty() -> {
                    R.string.WISHLIST_INVALID_NAME
                }

                (
                        this.length < WISHLIST_NAME_MINIMUM_LENGTH || this.length > WISHLIST_NAME_MAXIMUM_LENGTH
                        ) -> {
                    if (this.length > WISHLIST_NAME_MAXIMUM_LENGTH) {
                        analytics.trackWishlistNameLimitExceed()
                    }

                    R.string.WISHLIST_INVALID_NAME
                }

                else -> null
            }

    private fun validateAndSaveWishList() {
        if (isNameTaken(currentState.wishlistName)) {
            updateState {
                copy(wishListNameError = contentResolver.getString(R.string.WISHLIST_EXISTS))
            }
        } else if (currentState.wishlistName.trim().isEmpty()) {
            updateState {
                copy(wishListNameError = contentResolver.getString(R.string.WISHLIST_INVALID_NAME))
            }
        } else {
            if (currentState.wishListMode == WishListMode.RENAME) {
                /**
                 * If user re-named the wishlist then we should call API to update the wishlist in
                 * Remote server by calling this function [renameWishList]
                 */
                renameWishList()
            } else {
                // User has selected Create New Wishlist and entered a valid name.
                // Add new item to the list.
                val propertiesList = if (propertyCode?.isNotEmpty() == true) {
                    listOf(propertyCode.toString())
                } else {
                    emptyList()
                }
                createWishList(
                        WishListItem(
                                title = currentState.wishlistName,
                                propertyIds = propertiesList,
                                propertiesSaved = contentResolver.getString(
                                        R.string.WISHLIST_PROPERTIES_SAVED,
                                        propertiesList.size.toString()
                                ),
                                images = propertiesList.getWishListImages(),
                                actions = this,
                                itemType = WishListType.WISHLIST_TYPE_CREATE_WISHLIST,
                                selected = propertiesList.contains(propertyCode),
                        )
                )
            }
            sendEvent(CreateWishListEvent.WishListSaved)
            if (currentState.wishListMode == WishListMode.RENAME) {
                sendEvent(CreateWishListEvent.DismissDialog)
            } else {
                sendEvent(CreateWishListEvent.NavigateBack)
            }
        }
    }

    private fun validateAndSetDefaultWishList(
            updatedList: UserWishlistModel
    ) {
        if (selectedWishlistNames.size > 1) {
            // If User has selected multiple wishlists, then disable/clear the default Wishlist
            wishlistRepository.setSessionDefaultWishList(null)
        } else {
            updatedList.wishlistList?.firstOrNull {
                it.name.equals(selectedWishlistNames.firstOrNull(), true)
            }?.let {
                if (it.properties?.isNotEmpty() == true) {
                    wishlistRepository.setSessionDefaultWishList(it.wishlistId)
                }
            }
        }
    }
}
