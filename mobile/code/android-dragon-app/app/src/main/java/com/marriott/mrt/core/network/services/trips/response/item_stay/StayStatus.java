package com.marriott.mrt.core.network.services.trips.response.item_stay;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jgarduno on 1/18/18.
 */

public class StayStatus extends GsonObject implements Parcelable {

    @SerializedName("code")
    private String code;

    @SerializedName("description")
    private String description;

    @SerializedName("lookup")
    private String lookup;

    private StayStatus(Parcel in) {
        code = in.readString();
        description = in.readString();
        lookup = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(code);
        dest.writeString(description);
        dest.writeString(lookup);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<StayStatus> CREATOR = new Creator<StayStatus>() {
        @Override
        public StayStatus createFromParcel(Parcel in) {
            return new StayStatus(in);
        }

        @Override
        public StayStatus[] newArray(int size) {
            return new StayStatus[size];
        }
    };

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getLookup() {
        return lookup;
    }
}