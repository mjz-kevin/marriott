package com.marriott.mrt.v10.features.discovery.brand.view_model

import androidx.lifecycle.viewModelScope
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.DiscoverBrandScreen
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_NONE
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_NOW
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.services.CustomizeDemContentService
import com.marriott.mrt.v10.features.discovery.brand.DiscoverBrandAnalytics
import com.marriott.mrt.v10.features.discovery.brand.DiscoverBrandContent
import com.marriott.mrt.v10.features.discovery.brand.view.Brand
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class DiscoverBrandViewModel @Inject constructor(
    private val customizeDemContentService: CustomizeDemContentService,
    private val analytics: DiscoverBrandAnalytics,
) : MarriottBaseViewModel<DiscoverBrandState, DiscoverBrandEvent>(analytics) {

    override fun buildInitialState() = DiscoverBrandState()

    /** DEFAULT EXPIRY POLICY  **/
    private fun targetExpiryPolicy(): ExpiryPolicy<List<BaseModel>> =
        { models -> expiryCheckCachePolicy(models, CACHE_EXP_NOW) }

    private fun targetRefreshPolicy(): ExpiryPolicy<List<BaseModel>> =
        { models -> expiryCheckCachePolicy(models, CACHE_EXP_NONE) }

    init {
        viewModelScope.launch {
            val targetResponseFlow = customizeDemContentService.fetchCustomizeSourceContent(
                mboxMap = mapOf(
                    TargetMbox.Discover.BRAND.mbox to object :
                        TypeToken<List<DiscoverBrandContent>>() {}.type
                ),
                transactionTag = DiscoverBrandScreen.TRANSACTION,
                hasExpired = targetExpiryPolicy(),
                shouldRefresh = targetRefreshPolicy()
            )
            targetResponseFlow.collect { targetResponse ->
                when (targetResponse) {
                    is LoadingState.Success -> {
                        val brandContents = targetResponse.value.firstOrNull()?.contentList
                        updateState {
                            copy(
                                discoverBrandContents = brandContents as? List<DiscoverBrandContent>,
                                isLoading = false
                            )
                        }
                    }

                    is LoadingState.Error -> {
                        updateState {
                            copy(discoverBrandContents = null, isLoading = false)
                        }
                    }

                    is LoadingState.Loading -> Unit
                }
            }
        }
    }

    fun onMerchandisingClick(index: Int, brandContent: DiscoverBrandContent) {
        analytics.trackDEMTileClick(
            TargetMbox.Discover.BRAND.mbox,
            brandContent.tracking,
            index + 1
        )
        sendNavigatingToWebEvent(brandContent.destination.orEmpty(), brandContent.headline.orEmpty(), true)
    }

    fun onMerchandisingImpression(index: Int, brandContent: DiscoverBrandContent) {
        analytics.trackDEMTileImpression(
            TargetMbox.Discover.BRAND.mbox,
            brandContent.tracking,
            index + 1
        )
    }

    fun onKnowBrandClick(brand: Brand) {
        analytics.trackGetToKnowMore(brand.codeForTracking)
        sendNavigatingToWebEvent(brand.website.orEmpty(), brand.name, false)
    }

    fun onCategoryClick(categoryCode: String, brands: List<Brand>) {
        analytics.trackSearchNearby(categoryCode)
        // some brands use same 2 letters code, so need distinct
        val brandsString = brands.distinctBy { it.code }.joinToString(separator = ",") { it.code }
        sendEvent(DiscoverBrandEvent.NearbySearch(brandsString))
    }

    fun onBrandClick(brand: Brand) {
        analytics.trackSearchNearby(brand.codeForTracking)
        sendEvent(DiscoverBrandEvent.NearbySearch(brand.code))
    }

    fun onScrollMoved(scrollMoved: Boolean) {
        sendEvent(DiscoverBrandEvent.ScrollMoved(scrollMoved))
    }

    private fun sendNavigatingToWebEvent(url: String, title: String = "", enableJsBridge: Boolean) {
        url.nullIfEmpty()?.let {
            val decodedUrl = DeepLinkUtils.decodeUrl(it).trim()
            sendEvent(
                DiscoverBrandEvent.NavigateToWeb(
                    url = decodedUrl,
                    title = title,
                    enableJsBridge = enableJsBridge,
                )
            )
        }
    }
}