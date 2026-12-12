package com.marriott.mrt.core.network.services.trips.response.item_stay;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jgarduno on 1/19/18.
 */

public class DigitalKeyStatus extends GsonObject implements Parcelable {

    public static final String KEY_STATUS_MOBILE_KEY_READY = "mobileKeyReady";
    public static final String KEY_STATUS_MOBILE_KEY_READY_NO_SKIP = "mobileKeyReadyNoSkip";
    public static final String KEY_STATUS_MOBILE_KEY_READY_REQUESTED = "requested";
    public static final String KEY_STATUS_NONE = "none";

    public static final String KEY_STATUS_DEVICE_REGISTERED = "Registered";
    public static final String KEY_STATUS_DEVICE_NOT_REGISTERED = "NotRegistered";
    public static final String KEY_STATUS_DEVICE_UNKNOWN = "Unknown";

    @SerializedName("code")
    private String code;

    @SerializedName("description")
    private String description;

    @SerializedName("lookup")
    private String lookup;

    public DigitalKeyStatus(String digitalKeyStatus) {
        code = digitalKeyStatus;
    }

    private DigitalKeyStatus(Parcel in) {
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

    public static final Creator<DigitalKeyStatus> CREATOR = new Creator<DigitalKeyStatus>() {
        @Override
        public DigitalKeyStatus createFromParcel(Parcel in) {
            return new DigitalKeyStatus(in);
        }

        @Override
        public DigitalKeyStatus[] newArray(int size) {
            return new DigitalKeyStatus[size];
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