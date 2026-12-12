package com.marriott.mrt.core.network.services.consumers.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by sbagu369 on 11/13/17.
 */

public class JoinProgram extends GsonObject {

    private static final String JOIN_CODE_MRT = "HGA";

    @SerializedName("code")
    private String code;

    @SerializedName("preferred")
    private Boolean preferred = true;

    public JoinProgram() {
        code = JOIN_CODE_MRT;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Boolean getPreferred() {
        return preferred;
    }

    public void setPreferred(Boolean preferred) {
        this.preferred = preferred;
    }
}
