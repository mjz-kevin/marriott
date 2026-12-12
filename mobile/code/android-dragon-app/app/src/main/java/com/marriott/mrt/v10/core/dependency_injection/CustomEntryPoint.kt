package com.marriott.mrt.v10.core.dependency_injection

import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.network.NetworkTaskExecutor
import com.marriott.mrt.core.network.SalesforceTokenRefreshAuthenticator
import com.marriott.mrt.core.network.request.DSAPNetworkRequest
import com.marriott.mrt.core.network.request.DSAPV1NetworkRequest
import com.marriott.mrt.core.network.request.MPGNetworkRequest
import com.marriott.mrt.core.network.services.carts.post.request.PostCartsRequest
import com.marriott.mrt.core.network.services.consumers.request.ConsumersRequest
import com.marriott.mrt.core.network.services.rate_types.common.models.rate_collections.request.RateCollectionRequest
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest
import com.marriott.mrt.v10.core.glide.MarriottGlideModule
import dagger.hilt.EntryPoint
import dagger.hilt.EntryPoints
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Here to allow field injecting into classes that are not covered out of the box.
 *
 * This should largely NOT BE USED. Very rare occasions require this. It primarily exists
 * to support legacy Field Injection into legacy API requests and GlideModule.
 */
@SuppressWarnings("kotlin:S1874")
@InstallIn(SingletonComponent::class)
@EntryPoint
interface CustomEntryPoint {

    companion object {
        /**
         * Used to support non-android entry points that need custom injections
         */
        fun component(): CustomEntryPoint {
            return EntryPoints.get(MainApplication.getInstance(), CustomEntryPoint::class.java)
        }
    }

    fun inject(marriottGlideModule: MarriottGlideModule): MarriottGlideModule

    /*
    Legacy Requests, these should be deleted as they are removed from the app.
     */
    fun inject(rateCollectionRequest: RateCollectionRequest): RateCollectionRequest
    fun inject(dsapNetworkRequest: DSAPNetworkRequest): DSAPNetworkRequest
    fun inject(dsapV1NetworkRequest: DSAPV1NetworkRequest): DSAPV1NetworkRequest
    fun inject(dsapV3NetworkRequest: DSAPV3NetworkRequest): DSAPV3NetworkRequest
    fun inject(authenticator: SalesforceTokenRefreshAuthenticator): SalesforceTokenRefreshAuthenticator
    fun inject(mpgNetworkRequest: MPGNetworkRequest): MPGNetworkRequest
    fun inject(postCartsRequest: PostCartsRequest): PostCartsRequest
    fun inject(networkTaskExecutor: NetworkTaskExecutor): NetworkTaskExecutor
    fun inject(consumersRequest: ConsumersRequest): ConsumersRequest

}
