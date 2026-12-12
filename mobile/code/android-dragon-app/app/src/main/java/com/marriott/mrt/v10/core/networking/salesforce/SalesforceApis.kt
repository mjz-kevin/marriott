package com.marriott.mrt.v10.core.networking.salesforce

import com.marriott.mrt.v10.core.networking.salesforce.response.CreateSalesforceChatMessageResponse
import com.marriott.mrt.v10.core.networking.salesforce.response.SalesforceChatMessagesResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.QueryMap

/**
 * Created by pchau561 on 6/7/17.
 */
internal interface SalesforceApis {

    companion object {

        const val QUERY_PARAM_CASE_NUMBER: String = "CaseNumber"
        const val QUERY_PARAM_LIMIT: String = "Limit"
        const val QUERY_PARAM_TIME_STAMP: String = "TimeStamp"
        const val QUERY_PARAM_TYPE: String = "Type"
        const val CHAT_LIMIT = 100
    }

    /**
     * Get chat messages for a particular service request id.
     *
     * @param queryParams
     * a set of optional and non-optional query params that can limit the number of
     * messages, the time range since, or the time range until.
     *
     * @return GetChatMessagesResponse - Response object containing the chat messages list
     */
    @GET("/services/apexrest/v1.0/chatmessages")
    suspend fun getSalesforceChatMessages(
            @QueryMap queryParams: Map<String, String>
    ): SalesforceChatMessagesResponse

    /**
     * Create a chat message.
     *
     * @param communityID
     * the communityID for the environment. [com.marriott.mrt.core.config.AppConstants]
     * @param elementID
     * the serviceRequestId generated from the creation of a 1.AES service request.
     * @param bodyParams
     * the body params for the message.
     *
     * @return CreateChatMessageResponse - Response object containing a list of chat sequences for
     * successfully created chat messages
     */
    @POST(
            "/services/data/v36.0/connect/communities/{communityID}/chatter/feed-elements/{elementID}/capabilities/comments/items"
    )
    suspend fun createSalesforceChatMessage(
            @Path("communityID") communityID: String,
            @Path("elementID") elementID: String,
            @Body bodyParams: SalesforceRequestBodyParams
    ): CreateSalesforceChatMessageResponse
}
