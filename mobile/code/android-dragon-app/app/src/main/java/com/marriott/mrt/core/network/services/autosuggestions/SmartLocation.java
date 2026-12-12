package com.marriott.mrt.core.network.services.autosuggestions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by abarb345 on 1/5/16.
 */
public class SmartLocation extends GsonObject implements Parcelable {

    private static final String LOG_TAG = SmartLocation.class.getSimpleName();

    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("longitude")
    private Double longitude;

    @SerializedName("city")
    private String city;

    @SerializedName("state")
    private String stateCode;

    @SerializedName("country")
    private String countryCode;

    @SerializedName("property")
    private String propertyCode;

    @SerializedName("brand")
    private String propertyBrandCode;

    protected SmartLocation(Parcel in) {
        this.latitude = (Double) in.readValue(Double.class.getClassLoader());
        this.longitude = (Double) in.readValue(Double.class.getClassLoader());
        this.city = in.readString();
        this.stateCode = in.readString();
        this.countryCode = in.readString();
        this.propertyCode = in.readString();
        this.propertyBrandCode = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeValue(latitude);
        dest.writeValue(longitude);
        dest.writeString(city);
        dest.writeString(stateCode);
        dest.writeString(countryCode);
        dest.writeString(propertyCode);
        dest.writeString(propertyBrandCode);
    }

    public static final Creator<SmartLocation> CREATOR = new Creator<SmartLocation>() {
        @Override
        public SmartLocation createFromParcel(Parcel in) {
            return new SmartLocation(in);
        }

        @Override
        public SmartLocation[] newArray(int size) {
            return new SmartLocation[size];
        }
    };

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    @Nullable
    public String getCity() {
        return city;
    }

    @Nullable
    public String getStateCode() {
        return stateCode;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getPropertyCode() {
        return propertyCode;
    }

    public String getPropertyBrandCode() {
        return propertyBrandCode;
    }

}