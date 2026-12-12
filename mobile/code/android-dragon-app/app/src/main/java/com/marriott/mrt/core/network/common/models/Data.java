package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 8/9/16.
 */
public class Data extends GsonObject implements Parcelable {

    @SerializedName("code")
    private String code;

    @SerializedName("label")
    private String label;

    @SerializedName("description")
    private String description;

    @SerializedName("country")
    private String country;

    @SerializedName("level")
    private String level;

    @SerializedName("nightsRequired")
    private Integer nightsRequired;

    @SerializedName("allowedInProfile")
    private Boolean allowedInProfile;


    public Data() {
    }

    private Data(Parcel in) {
        code = in.readString();
        label = in.readString();
        description = in.readString();
        country = in.readString();
        level = in.readString();
        nightsRequired = (Integer) in.readValue(Integer.class.getClassLoader());
        this.allowedInProfile = (Boolean) in.readValue(Boolean.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(code);
        dest.writeString(label);
        dest.writeString(description);
        dest.writeString(country);
        dest.writeString(level);
        dest.writeValue(nightsRequired);
        dest.writeValue(allowedInProfile);
    }

    public static final Creator<Data> CREATOR = new Creator<Data>() {
        @Override
        public Data createFromParcel(Parcel in) {
            return new Data(in);
        }

        @Override
        public Data[] newArray(int size) {
            return new Data[size];
        }
    };

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public String getCountry() {
        return country;
    }

    public String getLevel() {
        return level;
    }

    public int getNightsRequired() {
        if (nightsRequired != null) {
            return nightsRequired;
        }
        return 0;
    }

    public Boolean getAllowedInProfile() {
        return allowedInProfile;
    }
}
