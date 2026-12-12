package com.marriott.mrt.v10.core.repositories.wishlist

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.daos.user.UserWishlistDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicySixHours
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import kotlinx.coroutines.flow.Flow
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generic Policies for WishlistRepository
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicySixHours

/**
 * ViewModels should use this observer unless the need the customer expiry and refresh policies
 */
fun <T : BaseModel> MRTModelState<T>.observeUserWishlist(): Flow<LoadingState<T>> = observe(
        expirePolicy,
        refreshPolicy
)

/**
 * Repo class for Wishlist and function that interact with db and return data to VM must be defined here.
 * @property userWishlistDao - Dao class to execute db operations
 * @property gqlWishlistBuilder - Builder class to perform network operations
 */
@Singleton
class WishlistRepository @Inject constructor(
        private val userWishlistDao: UserWishlistDao,
        private val gqlWishlistBuilder: GQLWishlistBuilder,
        private val mrtModelStateManager: MRTModelStateManager,
        private val authManager: AuthManager,
        private val workManager: WorkManager
) {

    companion object {
        private const val WORKER_ID = "WishList_Worker"
    }

    private var defaultWishListId: String? = null

    val userWishlist: MRTCustomerModelState<UserWishlistModel> by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = userWishlistDao::wishListFlow,
                modelBuilder = { existingModel, customerId ->
                    if (existingModel == null || !existingModel.pendingChanges) {
                        //we are either null or we have no pending changes and this is a scheduled refresh
                        gqlWishlistBuilder.build(existingModel, customerId).also { result ->
                            result.doOnSuccess { data ->
                                data.wishlistList?.submitOccupancyDiagnostics()
                            }
                        }
                    } else {
                        //not null and there is a pending push

                        //schedule a push to the back end. The last one may have failed to run or complete.
                        scheduleWishListPush()
                        Either.Success(
                                existingModel.addDefaultModelData()
                        ) //this updates the date to now since our local is most up to date and we don't want to trigger a loop
                    }
                },
                persist = userWishlistDao::insert,
                cacheKey = "Wishlists"
        )
    }

    /**
     * function to take a list of WishListItems and save them to the disk. Since this is
     * only saving to local, it assumes there are pendingChanges that should be pushed to the back end
     */
    suspend fun updateWishList(wishlist: List<WishListItem>?): UserWishlistModel {
        val localList = wishlist
                .mapToWishListModel(authManager.customerIdOrEmpty, pendingChanges = true)
                .addDefaultModelData()

        userWishlistDao.insert(localList)

        //schedule work manager to save this
        scheduleWishListPush()

        return localList
    }

    /**
     * Tells the WishList Worker to push changes to the back end. The worker will kick off
     * after nearly immediately and run in the background. It will then collect and run updates on any new data.
     * If one is already scheduled/running it will be cancelled and the new one will replace it.
     */
    fun scheduleWishListPush() {
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val wishListRequest = OneTimeWorkRequestBuilder<WishListWorker>()
                .setConstraints(constraints)
                .setInitialDelay(Duration.ZERO)
                .build()

        workManager.beginUniqueWork(
                WORKER_ID,
                ExistingWorkPolicy.REPLACE,
                wishListRequest
        ).enqueue()
    }

    /**
     * Returns the default wishlist id. Null if one hasn't been set.
     */
    fun getDefaultWishListId(): String? {
        return defaultWishListId
    }

    /**
     * Sets the default wishlist id for the session
     */
    fun setSessionDefaultWishList(id: String?) {
        this.defaultWishListId = id
    }

    /**
     * Clearing data from database when user signs out
     */
    suspend fun signOut() {
        userWishlistDao.clearAll()
        defaultWishListId = null
    }

}

/**
 * Used to map a list of WishListItems to a WishListModel that can be used on the device
 */
fun List<WishListItem>?.mapToWishListModel(customerId: String, pendingChanges: Boolean = false): UserWishlistModel {
    return UserWishlistModel(
            customerId = customerId,
            pendingChanges = pendingChanges,
            wishlistList = this.orEmpty().map { wishlist ->
                UserWishlist(
                        wishlistId = wishlist.id.getOrDefault(),
                        name = wishlist.title.getOrDefault(),
                        // Below values will be used in MVP+
                        startDate = null,
                        endDate = null,
                        numRooms = null,
                        numGuests = null,
                        properties = wishlist.propertyIds
                )
            }
    )
}

private fun List<UserWishlist>.submitOccupancyDiagnostics() {
    val totalPropertiesFromAllWishLists = this.sumOf {
        it.properties?.count() ?: 0
    }
    val highestNumOfPropertiesInWishLists = this.maxOfOrNull {
        it.properties?.count() ?: 0
    } ?: 0

    val wishListSize = this.size

    CrashReporter.logInfo(
            message = CrashReporter.CrashReporterConstants.WISHLIST_OCCUPANCY_EVENT,
            properties = getWishlistInfo(
                    wishListSize,
                    highestNumOfPropertiesInWishLists,
                    totalPropertiesFromAllWishLists
            )
    )
}

private fun getWishlistInfo(wishlistCount: Int, maxProperties: Int, totalProperties: Int): Map<String, Any> {
    return mutableMapOf<String, Any>().apply {
        this[CrashReporter.CrashReporterConstants.WISHLIST_FREQ_X_Y] = "$wishlistCount / $maxProperties"
        this[CrashReporter.CrashReporterConstants.WISHLIST_MAX_PROPS] = "$totalProperties"
    }
}
