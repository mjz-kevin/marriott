package com.tc.eo.clientattestation;

import androidx.annotation.Keep;

@Keep
public final class AttestParams {

    private AttestParams() {
    }

    @Keep
    public static final class Builder {

        public Builder attestId(String attestId) {
            return this;
        }

        public Builder reqTimeoutMillis(int timeoutMillis) {
            return this;
        }

        public AttestParams build() {
            return new AttestParams();
        }
    }
}
