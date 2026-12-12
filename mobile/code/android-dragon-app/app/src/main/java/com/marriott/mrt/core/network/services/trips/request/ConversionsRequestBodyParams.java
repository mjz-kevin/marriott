package com.marriott.mrt.core.network.services.trips.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Conversion;

public class ConversionsRequestBodyParams extends GsonObject {

    @SerializedName("conversions")
    private Conversion conversion;

    public ConversionsRequestBodyParams() {
    }

    public void setConversion(Conversion conversion) {
        this.conversion = conversion;
    }
}
