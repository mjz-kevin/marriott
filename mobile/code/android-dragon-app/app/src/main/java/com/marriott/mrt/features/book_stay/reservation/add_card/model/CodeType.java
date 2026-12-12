package com.marriott.mrt.features.book_stay.reservation.add_card.model;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by dshad433 on 4/19/2017.
 */

public class CodeType extends GsonObject {

    @SerializedName("code")
    private String mCode;

    public CodeType(String code) {
        mCode = code;
    }

    public String getCode() {
        return mCode;
    }

    public void setCode(String code) {
        mCode = code;
    }
}
