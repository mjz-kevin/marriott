package com.marriott.mrt.v10.core.networking.graphql_services.core

import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.repositories.kill_switch.KillSwitchRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.observeKillSwitch
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * This OKHttp [Interceptor] is used by all DSAP eAPI and GQL requests to check for 500 error codes.
 * When a 500 is received, this Interceptor will use [KillSwitchRepository] to refresh the kill
 * switch status. If it's turned on, CoreViewModel, and anything else observing
 * KillSwitchModel, will receive the update. CoreViewModel will navigate the user to
 * KillSwitchActivity
 */
class KillSwitchInterceptor @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val killSwitchRepository: KillSwitchRepository
) :
        Interceptor {

    /**
     * Flag that tracks when a kill switch check is in progress. This prevents duplicate requests
     * if multiple 500's come through back-to-back.
     */
    private var isCheckingKillSwitch = false

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        // If any request fails with a 500 code that isn't the Kill Switch request, trigger the
        // Kill Switch request to check if it's turned on
        if (!isCheckingKillSwitch &&
                response.code == HttpResponseStatus.ERROR_INTERNAL_SERVER_ERROR
        ) {
            if (!request.url.toString().equals(AppConfig.KILL_SWITCH_ENDPOINT, true)) {
                applicationScope.launch {
                    isCheckingKillSwitch = true
                    killSwitchRepository.killSwitch()
                            .observeKillSwitch()
                            .filterTerminalValues()
                            .first()
                    isCheckingKillSwitch = false
                }
            }
        }

        return response
    }
}
