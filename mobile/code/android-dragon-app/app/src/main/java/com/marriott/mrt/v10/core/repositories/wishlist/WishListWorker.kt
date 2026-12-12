package com.marriott.mrt.v10.core.repositories.wishlist

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.endTransaction
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.endTransactionTimerProperty
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.startTransaction
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.startTransactionTimerProperty
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.UpdateWishlistScreen.PROPERTY_UPDATE_WISHLIST
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.UpdateWishlistScreen.TRANSACTION
import com.marriott.mrt.v10.core.persistence.daos.user.UserWishlistDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.features.wishlist.WishListAnalytics
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Worker to be scheduled by the WorkManager to update the wishlist on the back end to match
 * what we have on the device.
 */
@HiltWorker
class WishListWorker @AssistedInject constructor(
        @Assisted val context: Context,
        @Assisted val params: WorkerParameters,
        val wishDao: UserWishlistDao,
        val wishBuilder: GQLWishlistBuilder,
        val authManager: AuthManager,
        val analytics: WishListAnalytics,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val customerId = authManager.customerIdOrEmpty
        val currentWishList = wishDao.wishListFlow(customerId).first()

        if (currentWishList?.pendingChanges != true) {
            //null or false, no need to run
            return Result.success()
        }
        /*We should restart transaction because user can trigger update api call multiple time in
        the same page hence though added start transaction in init block of wishlist page we should add here also.*/
        startTransaction(TRANSACTION)
        startTransactionTimerProperty(TRANSACTION, PROPERTY_UPDATE_WISHLIST)

        val builderResult = wishBuilder.createOrUpdateWishlist(customerId, currentWishList)
        return if (builderResult is Either.Success) {
            //Result has errors so send failTransaction
            if (builderResult.value.first) {
                CrashReporter.failTransaction(
                        tag = TRANSACTION,
                        reason = builderResult.value.second ?: "Unable to update wishlist"
                )

                Result.failure()
            } else {
                val updatedWishList = currentWishList.copy(pendingChanges = false).addDefaultModelData()
                wishDao.insert(updatedWishList)

                //Note the time taken to end transaction
                endTransactionTimerProperty(TRANSACTION, PROPERTY_UPDATE_WISHLIST)
                //End the transaction so that each time user update wishlist it got updated to embrace dashboard
                endTransaction(TRANSACTION)
                Result.success()
            }
        } else {
            (builderResult as? Either.Failure)?.reason.let {
                CrashReporter.failTransaction(
                        tag = TRANSACTION,
                        reason = " ${it?.httpStatus} ${it?.message ?: "Unable to update wishlist"}"
                )
            }

            /* added analytics for tracking if GQL returns error result */
            analytics.trackWishlistApiError()

            Result.failure()
        }
    }
}
