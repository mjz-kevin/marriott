package com.marriott.mrt.core.network.services.salesforce.response;

import android.os.Parcel;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

/**
 * Created by pchau561 on 6/7/17.
 */

public class TripsChatServiceRequestResponse extends NetworkResponse {

    @SerializedName("id")
    String id;

    public TripsChatServiceRequestResponse() {
    }

    protected TripsChatServiceRequestResponse(Parcel in) {
        super(in);
        id = in.readString();
    }

    public static final Creator<TripsChatServiceRequestResponse> CREATOR = new Creator<TripsChatServiceRequestResponse>() {
        @Override
        public TripsChatServiceRequestResponse createFromParcel(Parcel in) {
            return new TripsChatServiceRequestResponse(in);
        }

        @Override
        public TripsChatServiceRequestResponse[] newArray(int size) {
            return new TripsChatServiceRequestResponse[size];
        }
    };

    public String getCaseId() {
        return id;
    }

    @Override
    public int describeContents() {
        return super.describeContents();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
    }

    public void setId(String id) {
        this.id = id;
    }
}
