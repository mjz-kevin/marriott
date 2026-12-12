package com.marriott.mrt.core.network.services.carts.patch.request;

import com.google.gson.annotations.SerializedName;

public class ExtendCartSessionRequestBodyParams {

    @SerializedName("keepAlive")
    private Boolean keepAlive = true;

    public ExtendCartSessionRequestBodyParams() {
        super();
    }

    public static class Builder {
        public ExtendCartSessionRequestBodyParams bodyParams;

        public Builder() {
            super();
            bodyParams = new ExtendCartSessionRequestBodyParams();
        }

        public ExtendCartSessionRequestBodyParams build() {
            return bodyParams;
        }
    }

}
