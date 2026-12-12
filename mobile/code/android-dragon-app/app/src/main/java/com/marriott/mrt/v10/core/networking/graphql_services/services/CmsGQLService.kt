package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.AndroidChinaLoyaltySubTabQuery
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

class CmsGQLService @Inject constructor(
    @Named(NetworkEndpointModule.CMS_ENDPOINT) private val cmsEndPoint: GQLEndpoint,
) {
    suspend fun fetchLoyaltySubTab(slug: String, audience: LinkedHashMap<String, Any?>?, previewSecret: String?):
        Either<GQLResponse<AndroidChinaLoyaltySubTabQuery.Data>, GQLError> =
        cmsEndPoint.query(
            queryToExecute = AndroidChinaLoyaltySubTabQuery(
                slug = slug,
                audience = audience.toOptional(),
                previewSecret = previewSecret.nullIfEmpty().toOptional(),
            )
        )
}
