package com.tcbas.common.framework;

import androidx.annotation.Keep;

@Keep
public final class TCBasConfig {

    public static final int LOG_LEVEL_DEBUG = 0;

    private TCBasConfig() {
    }

    @Keep
    public static final class Builder {

        public Builder baseUrl(String baseUrl) {
            return this;
        }

        public Builder logLevel(int logLevel) {
            return this;
        }

        public TCBasConfig build() {
            return new TCBasConfig();
        }
    }
}
