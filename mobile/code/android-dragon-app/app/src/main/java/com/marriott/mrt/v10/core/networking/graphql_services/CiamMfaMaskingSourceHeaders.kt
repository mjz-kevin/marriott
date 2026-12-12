package com.marriott.mrt.v10.core.networking.graphql_services

import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * HTTP headers for CIAM MFA operations that honor [InterceptorUtils.HeaderKeys.ENABLE_MFA_TYPES]
 * (see [FeatureFlagEntry.MRT_MFA_MASKING_SOURCE_CIAM]).
 *
 * Used only on the GraphQL operations that require this header; see CUST-20295.
 */
suspend fun addCiamMfaMaskingSourceHeaders(
    featureFlagRepository: FeatureFlagRepository
): Map<String, String> =
    withContext(Dispatchers.IO) {
        val enableMfaTypes =
            featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_MFA_MASKING_SOURCE_CIAM
            )
        mapOf(
            InterceptorUtils.HeaderKeys.ENABLE_MFA_TYPES to enableMfaTypes.toString()
        )
    }
