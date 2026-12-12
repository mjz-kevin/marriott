package com.marriott.mrt.v10.core.repositories.cms

import com.google.gson.GsonBuilder
import com.google.gson.ToNumberPolicy
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.networking.graphql_services.services.CmsGQLService
import com.marriott.mrt.v10.features.discovery.loyalty.model.Audience
import com.marriott.mrt.v10.features.discovery.loyalty.model.CncmsData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CmsBuilder @Inject constructor(
    private val cmsGQLService: CmsGQLService,
) {
    private val TAG by lazy { CmsBuilder::class.simpleName }

    suspend fun fetchLoyaltySubTab(
        slug: String,
        audience: Audience?,
        previewSecret: String?,
    ): Either<CncmsData, ApiError> = withContext(Dispatchers.IO) {
        val searchResponse = cmsGQLService.fetchLoyaltySubTab(slug, convert(audience), previewSecret)
        if (searchResponse is Either.Success) {
            try {
                val data = searchResponse.value.response?.cncms?.toCncmsData()
                if (data == null) {
                    Either.Failure(ApiError("Failed to fetch loyalty sub tab data: empty"))
                } else {
                    Either.Success(data)
                }
            } catch (e: Exception) {
                TLogger.e(TAG, e.message, e)
                Either.Failure(ApiError("Failed to fetch loyalty sub tab data: ${e.message}"))
            }
        } else {
            val reason = (searchResponse as? Either.Failure)?.reason ?: ""
            Either.Failure(ApiError("Failed to fetch loyalty sub tab data: $reason"))
        }
    }

    private fun convert(audience: Audience?): LinkedHashMap<String, Any?>? {
        if (audience == null) return null
        val gson = GsonBuilder().setObjectToNumberStrategy(ToNumberPolicy.LONG_OR_DOUBLE).create()
        val jsonString = gson.toJson(audience)
        val type = object : TypeToken<LinkedHashMap<String, Any?>?>() {}.type
        return gson.fromJson(jsonString, type)
    }
}
