package com.marriott.mrt.core.network.services.trips.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.features.book_stay.reservation.add_card.model.CodeType;

/**
 * Created by vjoy121 on 11/7/17.
 */

public class AgentBodyParams extends GsonObject {
    @SerializedName("id")
    private String id;

    @SerializedName("type")
    private CodeType mCodeType;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public CodeType getCodeType() {
        return mCodeType;
    }

    public void setCodeType(CodeType codeType) {
        this.mCodeType = codeType;
    }
}
