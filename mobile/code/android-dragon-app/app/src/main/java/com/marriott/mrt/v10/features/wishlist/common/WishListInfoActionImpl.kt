package com.marriott.mrt.v10.features.wishlist.common

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.UpdateWishlistScreen.TRANSACTION
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils.mapPropertyIdsToUppercase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WishListInfoActionImpl(
        private val wishlistRepository: WishlistRepository,
        private val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
) : WishListInfoActions {
    //list of all properties within any wishlist.
    private var propertiesInWishList: List<String> = emptyList()
    private val propertyUpdateHeartIconCallback =
            mutableListOf<Pair<String, suspend (isInWishList: Boolean) -> Unit>>()
    private var wishListJob: Job? = null

    override suspend fun isPropertyWishListed(propertyId: String): Boolean {
        wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues().first().value()
                ?.getSavedProperties()
        //result consumed in the collect on init, called here just to make sure we have the latest.
        return propertyId.isPropertyInWishlistData()
    }

    //TODO("This method to be deleted in a separate story
    // https://marriottcloud.atlassian.net/browse/APP-17234,
    // after adding the WishListInfoActions as constructor param")
    override fun CoroutineScope.collectWishListStatus(
            propertyId: String,
            wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
    ) {
        //Registered items callback to update Heart Icon later point.
        propertyUpdateHeartIconCallback.add(Pair(propertyId, wishListChangeCallback))

        //provide callback with current status
        if (wishListJob?.isActive == true) {
            //already running at time of subscription. Get current results immediate and then listen for more.
            launch {
                wishListChangeCallback(isPropertyWishListed(propertyId))
            }
        }

        //collect for future
        startWishListCollectionJob()
    }

    /**
     * This method to be called when Wishlist collection Job to be run from coroutine where the
     * WishListInfoActions is passed as constructor param
     */
    override suspend fun collectWishListStatus(
            coroutineScope: CoroutineScope,
            propertyId: String,
            wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
    ) {
        coroutineScope.launch {
            //Registered items callback to update Heart Icon later point.
            propertyUpdateHeartIconCallback.add(Pair(propertyId, wishListChangeCallback))

            //provide callback with current status
            if (wishListJob?.isActive == true) {
                //already running at time of subscription. Get current results immediate and then listen for more.
                launch {
                    wishListChangeCallback(isPropertyWishListed(propertyId))
                }
            }

            //collect for future
            startWishListCollectionJob()
        }
    }

    override suspend fun addPropertyToWishlist(propertyId: String): WishListActionResult {
        CrashReporter.startTransaction(tag = TRANSACTION)

        val defaultWishListId = wishlistRepository.getDefaultWishListId()
        val wishData =
                wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues().first()
                        .value()?.let {
                            it.getSavedProperties()
                            it.wishlistList
                        }

        if (WishListUtils.shouldLaunchCreateWishlist(defaultWishListId, wishData, propertyId)) {
            //can stop here. return bottom sheet launch
            val viewMode = if (wishData.isNullOrEmpty()) {
                WishListMode.EDIT
            } else {
                WishListMode.VIEW
            }

            return WishListActionResult.LaunchBottomSheet(viewMode = viewMode)
        }

        // add to wishlist to latest wishlist (previously selected one)

        val wishItems = wishData?.map { userWishlist ->
            val properties = (
                if (defaultWishListId == userWishlist.wishlistId) {
                (userWishlist.properties ?: emptyList()).toMutableList().apply {
                    add(propertyId)
                }
            } else {
                userWishlist.properties.orEmpty()
            }
            )

            WishListItem(
                    title = userWishlist.name,
                    id = userWishlist.wishlistId,
                    propertyIds = mapPropertyIdsToUppercase(properties).orEmpty()
            )
        }

        val updatedTitle = wishItems?.firstOrNull { it.id == defaultWishListId }?.title.orEmpty()
        wishlistRepository.updateWishList(wishlist = wishItems)

        return WishListActionResult.Complete(message = updatedTitle)
    }

    override suspend fun getContextMenuText(propertyId: String): String {
        return if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
            //wishlist is on, use wishlist data.
            if (isPropertyWishListed(propertyId)) {
                contentResolver.getString(R.string.REMOVE_FROM_WISHLIST_TITLE)
            } else {
                contentResolver.getString(R.string.SAVE_TO_WISHLIST_TITLE)
            }
        } else {
            ""
        }
    }

    private fun CoroutineScope.startWishListCollectionJob() {
        if (wishListJob?.isActive == true) {
            return
        }
        wishListJob = launch {
            //collects and maintains a list of all properties currently within a wishlist.
            wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues()
                    .distinctUntilChanged().collect {
                        if (it.isSuccess) {
                            it.value()?.getSavedProperties()
                        }
                        //trigger any property callbacks for registered properties.
                        propertyUpdateHeartIconCallback.forEach { pair ->
                            pair.second.invoke(pair.first.isPropertyInWishlistData())
                        }
                    }
        }
    }

    private fun UserWishlistModel.getSavedProperties() {
        propertiesInWishList = wishlistList?.flatMap {
            it.properties ?: emptyList()
        } ?: emptyList()
    }

    /**
     * Util function so that we don't have to repeat this code.
     */
    private fun String.isPropertyInWishlistData(): Boolean =
            propertiesInWishList.any { it.equals(this, true) }
}

interface WishListInfoActions {
    /**
     * Call to get onDemand access to whether the property is part of any wishlist or not
     */
    suspend fun isPropertyWishListed(propertyId: String): Boolean

    /**
     * This starts a collection of wishlist data and will fire wishListChangeCallback whenever the property
     * is added/removed from a wishlist.
     *
     * Note, this will provide an immediate response based on what is currently known about wishlists
     * and then will respond for every consecutive wishlist update.
     *
     * Only one callback may be provided for each property for each WishListInfoUtils instance.
     */
    fun CoroutineScope.collectWishListStatus(
            propertyId: String,
            wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
    )

    suspend fun collectWishListStatus(
            coroutineScope: CoroutineScope,
        propertyId: String,
            wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
    )

    /**
     * Call to request that the property be added to the default wishlist. Handle result of
     * LaunchBottomSheet appropriately to ensure that bottom sheet is shown if no default wishlist
     */
    suspend fun addPropertyToWishlist(propertyId: String): WishListActionResult

    /**
     * Will provide text for context menu for home, booking home, and trips home when the user
     * is long pressing on a property. If wishlist is enabled, this will be add/remove from wishlist.
     * When wishlist is disabled, this will be add/remove from favorites.
     */
    suspend fun getContextMenuText(propertyId: String): String

}

sealed class WishListActionResult {
    data class Complete(val message: String) : WishListActionResult()
    data class LaunchBottomSheet(val viewMode: WishListMode) : WishListActionResult()
}
