package com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods;

import com.google.gson.annotations.SerializedName;

public class PaymentProcessAttribute {

    @SerializedName("key")
    private String key;

    @SerializedName("value")
    private String value;

    public PaymentProcessAttribute(String key, String value) {
        this.key = key;
        this.value = value;
    }
}
