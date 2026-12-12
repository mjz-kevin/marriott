package com.marriott.mrt.core.network.common.models;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 7/18/16.
 */
public class Affiliate extends GsonObject {

    @SerializedName("code")
    private String code;

    public Affiliate(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
