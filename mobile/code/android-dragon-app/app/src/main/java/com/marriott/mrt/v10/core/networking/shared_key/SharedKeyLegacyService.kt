package com.marriott.mrt.v10.core.networking.shared_key

import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.v10.core.networking.shared_key.request.CreateSharedKeyTokenRequestBodyParams
import com.marriott.mrt.v10.core.networking.shared_key.request.SharedKeyRequestBodyParams
import com.marriott.mrt.v10.core.networking.shared_key.request.SharedMobileKeyUpdateBodyParam
import com.marriott.mrt.v10.core.networking.shared_key.request.UpdateMpgWithSharedKeyTokenRequestBodyParams
import com.marriott.mrt.v10.core.networking.shared_key.response.CreateSharedKeyTokenResponse
import com.marriott.mrt.v10.core.networking.shared_key.response.GetRecipientSharedKeyDetailsResponse
import com.marriott.mrt.v10.core.networking.shared_key.response.GetRecipientSharedKeysResponse
import com.marriott.mrt.v10.core.networking.shared_key.response.RecipientSharedKeyTokenResponse
import com.marriott.mrt.v10.core.networking.shared_key.response.UpdateMpgWithSharedKeyTokenResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Service to handle the shared keys.
 *
 * https://confluence.marriott.com/display/DBU4/Mobile+Key+Share+Technical+Notes
 */
@Deprecated("Use the SharedKeyService in the graphql_services/services package")
interface SharedKeyLegacyService {

    @POST("v2/trips/{tripId}/items/{itemId}")
    fun postSharedKeyStatus(
            @Path("tripId") tripId: String,
            @Path("itemId") itemId: String,
            @Body bodyParams: SharedKeyRequestBodyParams
    ): Call<NetworkResponse>

    @POST("v3/keyshare/token")
    fun createMobileKeyShareToken(
            @Body bodyParams: CreateSharedKeyTokenRequestBodyParams
    ): Call<CreateSharedKeyTokenResponse>

    @POST("v2/trips/{tripId}/items/{itemId}")
    fun updateMpgWithSharedKeyToken(
            @Path("tripId") tripId: String,
            @Path("itemId") itemId: String,
            @Body bodyParams: UpdateMpgWithSharedKeyTokenRequestBodyParams
    ): Call<UpdateMpgWithSharedKeyTokenResponse>

    /**
     * Fetches data indicating whether shared key token is valid or expired (recipient flow).
     *
     * @param deviceId the recipient's device id.
     * @param sharedKeyToken the shared key token.
     */
    @GET("/v3/keyshare/token")
    fun validateSharedKeyToken(
            @Header("deviceId") deviceId: String,
            @Header("sharedKeyToken") sharedKeyToken: String
    ): Call<RecipientSharedKeyTokenResponse>

    /**
     * Fetches shared keys for recipient's device id
     *
     * @param deviceId the recipient's device id.
     */
    @GET("/v3/keyshare/trips")
    fun getRecipientSharedKeys(
            @Header("deviceId") deviceId: String
    ): Call<GetRecipientSharedKeysResponse>

    /**
     * Fetches data for an individual shared key (recipient flow).
     *
     * @param deviceId the recipient's device id.
     * @param rewardsNumber the user's rewards number
     * @param sharedKeyToken the shared key token.
     * @param tripId the trip's confirmation number.
     * @param itemId the trip's item ID.
     */
    @GET("/v3/keyshare/trips/{tripId}/items/{itemId}/stay")
    fun getRecipientSharedKeyDetails(
            @Header("deviceId") deviceId: String,
            @Header("rewardsNumber") rewardsNumber: String,
            @Header("sharedKeyToken") sharedKeyToken: String,
            @Path("tripId") tripId: String,
            @Path("itemId") itemId: String
    ): Call<GetRecipientSharedKeyDetailsResponse>

    /**
     * Update that user's Shared Key state
     *
     * @see [SharedMobileKeyUpdateBodyParam]
     *
     * @param tripId the trip's confirmation number.
     * @param itemId the trip's item ID.
     */
    @Deprecated("Use updateDigitalKeyStatus inside SharedKeyService to accept a shared key invitation with DTT")
    @POST("/v3/keyshare/trips/{tripId}/items/{itemId}")
    fun postUpdateSharedKey(
            @Path("tripId") tripId: String,
            @Path("itemId") itemId: String,
            @Body bodyParams: SharedMobileKeyUpdateBodyParam
    ): Call<Void>

}
