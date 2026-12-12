package com.marriott.mrt.v10.core.repositories.wishlist

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerWishlistQuery
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.getHttpStatusCode
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FetchWishlistScreen.PROPERTY_FETCH_WISHLIST
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FetchWishlistScreen.TRANSACTION
import com.marriott.mrt.v10.core.networking.graphql_services.services.WishlistGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.gqlToEmbraceProperties
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject

/**
 * Builder class for Wishlist. All network related functions must be defined here.
 * @property wishlistGQLService - API service class that has all queries and mutations defined
 */
class GQLWishlistBuilder @Inject constructor(
        private val wishlistGQLService: WishlistGQLService,
        private val featureFlagRepository: FeatureFlagRepository
) {
    private val wishlistUninitializedCode = "WISHLIST_NOT_INITIALIZED"

    /**
     * Builder function that connects with service class for API
     * @param existingModel - Database model for wishlist
     * @param customerId - alternate customer id
     * @return - WishlistModel or API error in case of API error
     */
    suspend fun build(
            existingModel: UserWishlistModel?,
            customerId: String
    ): Either<UserWishlistModel, ApiError> = withContext(Dispatchers.IO) {
        // We should not proceed if the customerId is empty.. This occurs if ViewModels hit the
        // builder when user is not signed in
        if (customerId.isEmpty() || !featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            CrashReporter.startTransaction(tag = TRANSACTION)
            CrashReporter.startTransactionTimerProperty(
                    transactionTag = TRANSACTION,
                    timePropertyKey = PROPERTY_FETCH_WISHLIST
            )
            when (val wishListData = wishlistGQLService.getCustomerWishlist(customerId, getOverrideHeaderParams())) {
                is Either.Success -> {
                    val errorCode = httpErrorCode(wishListData)
                    //error that is NOT due to empty wishlist
                    if (wishListData.value.hasError) {
                        CrashReporter.failTransaction(
                                tag = TRANSACTION,
                                properties = wishListData.value.toApiError().gqlToEmbraceProperties()
                        )
                        Either.Failure(
                                ApiError(
                                        message = wishListData.value.error?.firstOrNull()?.message,
                                        code = errorCode.toString()
                                )
                        )
                    } else {
                        CrashReporter.endTransaction(tag = TRANSACTION)
                        //only success AND 422 with empty list message
                        CrashReporter.endTransactionTimerProperty(
                                transactionTag = TRANSACTION,
                                timePropertyKey = PROPERTY_FETCH_WISHLIST
                        )
                        Either.Success(
                                mapToUserWishListModelFromQueryResponse(
                                        wishListData.value.response,
                                        httpErrorCode(wishListData),
                                        customerId
                                )
                        )
                    }
                }

                is Either.Failure -> {
                    CrashReporter.failTransaction(
                            tag = TRANSACTION,
                            properties = wishListData.reason.toApiError().gqlToEmbraceProperties()
                    )
                    Either.Failure(wishListData.reason.toApiError())
                }
            }
        }
    }

    private fun httpErrorCode(wishListData: Either.Success<GQLResponse<AndroidCustomerWishlistQuery.Data>>): Int? =
            wishListData.value.error?.firstOrNull()?.let {
                val code = it.getHttpStatusCode().toString()
                if (code == "") {
                    return@let null
                } else {
                    code.toInt()
                }
            }

    private fun mapToUserWishListModelFromQueryResponse(wishlistResponse: AndroidCustomerWishlistQuery.Data?, httpErrorCode: Int?, customerId: String): UserWishlistModel {
        val wishlistUnInitializedResponse = wishlistResponse?.customerWishlist?.responseStatus
        //Checking the code to be double sure if its uninitialized data, ideally code check is not needed
        return if (wishlistUnInitializedResponse != null && wishlistUnInitializedResponse.code == wishlistUninitializedCode) {
            UserWishlistModel(
                    customerId = customerId,
                    httpStatusCode = httpErrorCode.getOrDefault(),
                    shouldConvertFavorites = true
            )
        } else {
            UserWishlistModel(
                    customerId = customerId,
                    httpStatusCode = httpErrorCode.getOrDefault(),
                    wishlistList = wishlistResponse?.customerWishlist?.onWishlistResponse?.wishlists?.mapNotNull { wishlist ->
                        wishlist?.let {
                            UserWishlist(
                                    wishlistId = wishlist.id.getOrDefault(),
                                    name = wishlist.name.getOrDefault(),
                                    startDate = wishlist.startDate as? Date,
                                    endDate = wishlist.endDate as? Date,
                                    numRooms = wishlist.numberOfRooms.getOrDefault(),
                                    numGuests = wishlist.numberOfGuests.getOrDefault(),
                                    properties = wishlist.properties?.map { property -> property?.id.getOrDefault() }
                            )
                        }
                    }
            )
        }
    }

    /**
     * This method creates or updates the wishlist
     * @param customerId - Customer Id
     * @param wishList - UserWishListModel
     * @return WishlistModel or API error in case of API error
     */
    suspend fun createOrUpdateWishlist(
            customerId: String,
            wishList: UserWishlistModel
    ): Either<Pair<Boolean, String?>, ApiError> = withContext(Dispatchers.IO) {
        if (customerId.isEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            when (
                val wishListData = wishlistGQLService.createOrUpdateWishlist(
                        customerId,
                        wishList,
                        getOverrideHeaderParams()
                )
            ) {
                is Either.Success -> {
                    Either.Success(Pair(wishListData.value.hasError, wishListData.value.error?.firstOrNull()?.message))
                }

                is Either.Failure -> {
                    Either.Failure(wishListData.reason.toApiError())
                }
            }
        }
    }

    /**
     * This method will temporarily send Accept-Language header in the GQL request based on the
     * FF MRT_WISHLIST_WILDCARD_SUPPORT. Once UGI, supports other languages for Wishlist, this code
     * can be removed in future.
     */
    private suspend fun getOverrideHeaderParams(): Map<String, String> {
        return if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_WILDCARD_SUPPORT_FEATURE)) {
            mapOf(InterceptorUtils.HeaderKeys.ACCEPT_LANGUAGE to "*")
        } else {
            emptyMap()
        }
    }
}
