package com.marriott.mrt.v10.features.web.standard.view_model

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.features.web.PendingSeamlessAuthStore
import com.marriott.mrt.v10.features.web.base.view_model.SeamlessAuthWebViewModel
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinatorFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class StandardWebViewModel @Inject constructor(
    authManager: AuthManager,
    pendingSeamlessAuthStore: PendingSeamlessAuthStore,
    seamlessAuthFlowCoordinatorFactory: SeamlessAuthFlowCoordinatorFactory,
) : SeamlessAuthWebViewModel(
    authManager = authManager,
    pendingSeamlessAuthStore = pendingSeamlessAuthStore,
    seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
) {

    override fun setData(url: String, title: String) {
        consumePendingSeamlessAuthOr(title = title) {
            this.url = url
            this.headers = resolveAuthHeaders(url)
            updateState {
                copy(
                    url = url,
                    headers = headers,
                    title = title.ifEmpty { url },
                    loadingProgress = 0,
                    showLoadingProgress = url.isNotEmpty(),
                )
            }
            applyLoadingAnimation(url)
        }
    }
}
