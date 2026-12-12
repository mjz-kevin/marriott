package com.marriott.mrt.core.network.services.carts.post.request;

import com.google.gson.annotations.SerializedName;

/**
 * Created by pchau561 on 5/1/17.
 */

public class RoomPreference {

    // Room preferences id
    @SerializedName("id")
    private String mId;

    @SerializedName("startDate")
    private String mStartDate;

    @SerializedName("endDate")
    private String mEndDate;

    // Room number
    @SerializedName("ordinal")
    private String ordinal;

    public RoomPreference(String id, String startDate, String endDate, String ordinal) {
        mId = id;
        mStartDate = startDate;
        mEndDate = endDate;
        this.ordinal = ordinal;
    }

    public String getId() {
        return mId;
    }

    public String getStartDate() {
        return mStartDate;
    }

    public String getEndDate() {
        return mEndDate;
    }

    public String getOrdinal() {
        return ordinal;
    }
}
