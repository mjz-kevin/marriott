package com.tc.eo.clientattestation;

import androidx.annotation.Keep;

/**
 * Local compile-time stub for Tencent EdgeOne client attestation.
 * Replaces com.tencent.cloud:clientattest-ie, which is hosted on a private
 * Maven repository that requires credentials unavailable for local builds.
 * All behavior is inert; attestation is effectively disabled.
 */
@Keep
public final class ClientAttestation {

    private static final ClientAttestation INSTANCE = new ClientAttestation();

    private ClientAttestation() {
    }

    public static ClientAttestation getInstance() {
        return INSTANCE;
    }

    public void start() {
    }

    public String getAttestationToken() {
        return "";
    }

    public void attestWithParams(AttestParams params, AttestCallback callback) {
        if (callback != null) {
            callback.onError(-1, "clientattest stub: attestation disabled");
        }
    }
}
