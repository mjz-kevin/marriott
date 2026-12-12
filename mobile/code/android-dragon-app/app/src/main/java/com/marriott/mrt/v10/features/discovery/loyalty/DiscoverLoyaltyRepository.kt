package com.marriott.mrt.v10.features.discovery.loyalty

import android.content.Context
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.readResourceFile
import com.marriott.mrt.core.network.GsonObject
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.cms.CmsBuilder
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.Audience
import com.marriott.mrt.v10.features.discovery.loyalty.model.CncmsData
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiscoverLoyaltyRepository @Inject constructor(
    private val cmsBuilder: CmsBuilder,
    private val featureFlagRepository: FeatureFlagRepository,
    @param:ApplicationContext private val context: Context,
) {
    suspend fun loadContent(
        slug: String,
        audience: Audience?,
        previewSecret: String?,
    ): CncmsData? {
        return if (!featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DISCOVER_LOYALTY_SUB_TAB_CMS)) {
            loadFallbackContent(context)
        } else {
            val loadingState = cmsBuilder.fetchLoyaltySubTab(slug, audience, previewSecret).mapToLoadingState()
            if (loadingState.isSuccess) {
                val data = loadingState.value()
                if (data?.loyaltyPage == null) {
                    loadFallbackContent(context)
                } else {
                    data
                }
            } else {
                loadFallbackContent(context)
            }
        }
    }

    companion object {
        fun loadFallbackContent(context: Context): CncmsData? {
            val json = context.readResourceFile(R.raw.loyalty_sub_tab_content)
            if (json.isNullOrEmpty()) return null

            return GsonObject.fromJson(
                json,
                CncmsData::class.java
            )
        }
    }

}
