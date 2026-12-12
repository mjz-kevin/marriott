package com.marriott.mrt.core.network.services.common.models.rate_types;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by abarb345 on 3/22/16.
 */
public class RateRequestTypes extends GsonObject {

    @SerializedName("type")
    private TypeForRateRequestType type;

    @SerializedName("value")
    private String value;

    public RateRequestTypes(String value) {
        this.type = new TypeForRateRequestType();
        this.value = value;
    }

    public RateRequestTypes(String value, String code) {
        this.type = new TypeForRateRequestType(code);
        this.value = value;
    }

    public TypeForRateRequestType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }
}