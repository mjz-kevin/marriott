package com.marriott.mrt.core.network.edgeone

import android.content.Context
import androidx.core.net.toUri
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.tc.eo.clientattestation.AttestCallback
import com.tc.eo.clientattestation.AttestParams
import com.tc.eo.clientattestation.ClientAttestation
import com.tcbas.common.framework.TCBas
import com.tcbas.common.framework.TCBasConfig
import com.tcbas.common.framework.TCBasConfig.LOG_LEVEL_DEBUG
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

const val EDGE_ONE_CHALLENGE_CODE = 428
private const val DO_ATTEST_TIMEOUT = 30000

class EdgeOneService {
    private val mutex = Mutex()

    companion object {
        fun init(context: Context, gqlEndpoint: String) {
            val options = TCBasConfig.Builder()
                .baseUrl(gqlEndpoint.toUri().host)
                .logLevel(LOG_LEVEL_DEBUG)
                .build()

            TCBas.init(context, options)
            ClientAttestation.getInstance().start()
        }
    }

    suspend fun doAttest(attestId: String?, oldToken: String?): Boolean? {
        return withTimeoutOrNull(DO_ATTEST_TIMEOUT.toLong()) {
            mutex.withLock {
                val currentToken = ClientAttestation.getInstance().attestationToken
                if (oldToken != currentToken && currentToken.isNullOrBlank().not()) true else refreshToken(attestId)
            }
        }
    }

    private suspend fun refreshToken(attestId: String?) = suspendCancellableCoroutine { continuation ->
        if (attestId.isNullOrBlank()) {
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }
        val attestParams = AttestParams.Builder()
            .attestId(attestId)
            .reqTimeoutMillis(DO_ATTEST_TIMEOUT)
            .build()

        ClientAttestation.getInstance().attestWithParams(
            attestParams,
            object : AttestCallback {
                override fun onSuccess(token: String?) {
                    continuation.resume(token.isNullOrBlank().not())
                }

                override fun onError(errorCode: Int, msg: String?) {
                    continuation.resume(false)
                    CrashReporter.logWarning("EdgeOne do attest Failed", "code: $errorCode, message: $msg")
                }
            }
        )
    }
}
