package com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model.adapter_model.WebsiteOverrideActions
import com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model.adapter_model.WebsiteOverrideItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel for WebsiteOverridesFragment that exposes our list of overrides along with the
 * functionality to add, edit, and delete overrides.
 */
@HiltViewModel
class WebsiteOverridesViewModel @Inject constructor(
        private val debugRepository: DebugRepository
) : MarriottBaseViewModel<WebsiteOverridesState, WebsiteOverridesEvents>(), WebsiteOverrideActions {

    init {
        populateWebsiteOverrideItems()
    }

    override fun buildInitialState() = WebsiteOverridesState()

    override fun onWebsiteOverrideSelected(item: WebsiteOverrideItem?) {
        sendEvent(WebsiteOverridesEvents.NavigateToCreateWebsiteOverride(item?.originalUrl, item?.overrideUrl))
    }

    fun handleDeepLink(deepLinkUrl: String) {
        val existingOverrideDetails = debugRepository.getWebsiteOverrideDetails(deepLinkUrl)
        if (existingOverrideDetails == null) {
            // no existing override found - show option to create new override
            sendEvent(
                    WebsiteOverridesEvents.NavigateToCreateWebsiteOverride(
                            deepLinkUrl,
                            null
                    )
            )
        } else {
            // found existing override - show option to edit it
            sendEvent(
                    WebsiteOverridesEvents.NavigateToCreateWebsiteOverride(
                            existingOverrideDetails.second,
                            existingOverrideDetails.third
                    )
            )
        }
    }

    fun createWebsiteOverride(initialOriginalUrl: String?, originalUrl: String, overrideUrl: String) {
        debugRepository.createWebsiteOverride(initialOriginalUrl, originalUrl, overrideUrl)
        populateWebsiteOverrideItems()
    }

    fun deleteWebsiteOverride(initialOriginalUrl: String) {
        debugRepository.deleteWebsiteOverride(initialOriginalUrl)
        populateWebsiteOverrideItems()
    }

    fun navigateBack() {
        sendEvent(WebsiteOverridesEvents.NavigateBack)
    }

    private fun populateWebsiteOverrideItems() {
        val urlOverridesMap = debugRepository.getWebsiteOverrides()
        updateState {
            copy(
                    websiteOverrideItems = urlOverridesMap.map {
                        WebsiteOverrideItem(it.key, it.value, this@WebsiteOverridesViewModel)
                    }
            )
        }
    }

}
