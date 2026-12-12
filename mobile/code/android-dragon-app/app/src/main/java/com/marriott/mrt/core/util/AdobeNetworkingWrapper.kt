package com.marriott.mrt.core.util

import com.adobe.marketing.mobile.services.NetworkCallback
import com.adobe.marketing.mobile.services.NetworkRequest
import com.adobe.marketing.mobile.services.Networking
import com.marriott.mrt.MainApplication
import com.marriott.mrt.network.monitoring.sdk_adapters.AdobeNetworkInterceptor
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository

/**
 * Used to wrap Adobe Networking calls for Target. This gives us a chance to add headers or
 * do other types of modifications to the request before it goes out.
 *
 * For Builds that have no Debug menu enabled OR no overriding preferences set, this is ignored.
 */
class AdobeNetworkingWrapper(
        private val originalNetworking: Networking,
        private val debugRepository: DebugRepository,
        private val callInterceptor: AdobeNetworkInterceptor = AdobeNetworkInterceptor(
                MainApplication.instance.networkMonitoringOkHttpClient
        )
) : Networking {

    override fun connectAsync(networkRequest: NetworkRequest?, networkCallback: NetworkCallback?) {
        val selectedIPAddress = debugRepository.getDEMParameterPreference(
                SharedPreferenceConstants.DebugPrefs.Keys.DEM_IP_OVERRIDE
        )
        if (selectedIPAddress.isNullOrEmpty().not()) {
            networkRequest?.headers?.put("X-Forwarded-For", selectedIPAddress!!)
        }

        if (debugRepository.isDeviceMonitoringEnabled && networkRequest != null) {
            callInterceptor.executeRequest(networkRequest, networkCallback)
            return
        }

        originalNetworking.connectAsync(networkRequest, networkCallback)
    }

}
