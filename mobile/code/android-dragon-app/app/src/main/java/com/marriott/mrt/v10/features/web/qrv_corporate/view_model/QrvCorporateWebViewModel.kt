package com.marriott.mrt.v10.features.web.qrv_corporate.view_model

import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.features.web.PendingSeamlessAuthStore
import com.marriott.mrt.v10.features.web.base.view_model.SeamlessAuthWebViewModel
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinatorFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QrvCorporateWebViewModel @Inject constructor(
    authManager: AuthManager,
    pendingSeamlessAuthStore: PendingSeamlessAuthStore,
    seamlessAuthFlowCoordinatorFactory: SeamlessAuthFlowCoordinatorFactory,
) : SeamlessAuthWebViewModel(
    authManager = authManager,
    pendingSeamlessAuthStore = pendingSeamlessAuthStore,
    seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
) {

    companion object {
        private const val QRV_REGISTRATION_COMPLETE_QUERY_PARAM = "registrationComplete"
        private const val REGISTRATION_ERROR_CODE = "USER_REGISTRATION_FAILED"
        private const val REGISTRATION_SUCCESS_PARAM_VALUE = "true"
        const val QRV_ERROR_CODE_QUERY_PARAM = "errorCode"
        const val SEAMLESS_AUTH_ERROR_CODE = "SEAMLESS_AUTH_FAILED"
    }

    private val qrvCorporateEventsChannel = Channel<QrvCorporateWebEvents>(capacity = Channel.UNLIMITED)

    private val qrvCorporateEvents: Flow<QrvCorporateWebEvents>
        get() = qrvCorporateEventsChannel.receiveAsFlow()

    override fun setData(url: String, title: String) {
        consumePendingSeamlessAuthOr(title = title) {
            initializeWebContent(url = url, title = title)
        }
    }

    override fun shouldAbortUrlLoad(url: String): Boolean =
        checkRegistrationFailure(url.toUri())

    override fun onWebViewHistoryChanged(url: String, title: String?) {
        val uri = url.toUri()
        val registrationState = uri.getQueryParameter(QRV_REGISTRATION_COMPLETE_QUERY_PARAM)

        registrationState?.let { registrationComplete ->
            if (registrationComplete == REGISTRATION_SUCCESS_PARAM_VALUE) {
                handleRegistrationSuccess()
            } else {
                checkRegistrationFailure(uri)
            }
        }
    }

    fun observeQrvCorporateEvents(
        scope: LifecycleOwner,
        eventFunction: (QrvCorporateWebEvents) -> Unit,
    ) {
        scope.lifecycleScope.launch {
            scope.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                qrvCorporateEvents.collect {
                    eventFunction(it)
                }
            }
        }
    }

    private fun initializeWebContent(url: String, title: String) {
        if (shouldAbortUrlLoad(url)) return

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
    }

    private fun checkRegistrationFailure(uri: Uri): Boolean {
        val errorCode = uri.getQueryParameter(QRV_ERROR_CODE_QUERY_PARAM)
        val errorStatus: QrvCorporateVerificationState? = errorCode?.let {
            when (it) {
                REGISTRATION_ERROR_CODE -> QrvCorporateVerificationState.REGISTRATION_FAILURE
                SEAMLESS_AUTH_ERROR_CODE -> QrvCorporateVerificationState.SEAMLESS_AUTH_FAILURE
                else -> null
            }
        }

        return errorStatus?.let {
            sendQrvCorporateEvent(
                event = QrvCorporateWebEvents.VerificationStatusUpdated(state = it),
            )
            true
        } ?: false
    }

    private fun handleRegistrationSuccess() {
        sendQrvCorporateEvent(
            event = QrvCorporateWebEvents.VerificationStatusUpdated(
                state = QrvCorporateVerificationState.REGISTRATION_SUCCESS,
            ),
        )
    }

    private fun sendQrvCorporateEvent(event: QrvCorporateWebEvents) {
        qrvCorporateEventsChannel.trySend(event)
    }
}
