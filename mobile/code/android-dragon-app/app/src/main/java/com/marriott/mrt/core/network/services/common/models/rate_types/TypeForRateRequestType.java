package com.marriott.mrt.core.network.services.common.models.rate_types;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by abarb345 on 3/22/16.
 */
public class TypeForRateRequestType extends GsonObject {

    @SerializedName("code")
    private String code;

    public TypeForRateRequestType() {
        this.code = "cluster";
    }

    public TypeForRateRequestType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}