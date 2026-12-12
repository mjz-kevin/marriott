package com.marriott.mrt.v10.core.networking.salesforce

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule.SALESFORCE_ENDPOINT
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.networking.salesforce.response.CreateSalesforceChatMessageResponse
import com.marriott.mrt.v10.core.networking.salesforce.response.SalesforceChatMessagesResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

/**
 * This class is a wrapper for the Salesforce APIs.
 */

class SalesforceChatApisService @Inject constructor(
        @Named(SALESFORCE_ENDPOINT) val endpoint: RetrofitEndpoint
) {

    /**
     * Method checks for new messages from Salesforce for given [caseId] and [timeStamp].
     */
    suspend fun checkNewMessages(
            caseId: String,
            timeStamp: String
    ): Either<SalesforceChatMessagesResponse, ApiError> = withContext(Dispatchers.IO) {
        executeModelProviderRequest {
            endpoint.service<SalesforceApis>().getSalesforceChatMessages(
                    mapOf(
                            SalesforceApis.QUERY_PARAM_CASE_NUMBER to caseId,
                            SalesforceApis.QUERY_PARAM_TIME_STAMP to timeStamp,
                            SalesforceApis.QUERY_PARAM_LIMIT to SalesforceApis.CHAT_LIMIT.toString()
                    )
            )
        }
    }

    /**
     * Method sends the given [message] to Salesforce for given [feedId].
     */
    suspend fun sendMessage(feedId: String, message: List<String>):
            Either<CreateSalesforceChatMessageResponse, ApiError> = withContext(Dispatchers.IO) {
        executeModelProviderRequest {
            val body = SalesforceRequestBodyParams(
                    segment = SFMessageSegment(
                            segmentList = message.map {
                                ChatMessage(type = "Text", text = it)
                            }
                    )
            )
            endpoint.service<SalesforceApis>().createSalesforceChatMessage(
                    communityID = AppConfig.SALESFORCE_CFRST_COMMUNITY_ID,
                    elementID = feedId,
                    bodyParams = body
            )

        }
    }
}
