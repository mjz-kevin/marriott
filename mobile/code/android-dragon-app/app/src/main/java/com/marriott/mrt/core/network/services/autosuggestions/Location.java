package com.marriott.mrt.core.network.services.autosuggestions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by abarb345 on 1/5/16.
 */
public class Location extends GsonObject implements Parcelable{

    private static final String LOG_TAG = Location.class.getSimpleName();

    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("longitude")
    private Double longitude;

    @SerializedName("city")
    private String city;

    @SerializedName("region")
    private Type region;

    @SerializedName("country")
    private Type country;

    public Location() {
    }

    protected Location(Parcel in) {
        this.latitude = (Double) in.readValue(Double.class.getClassLoader());
        this.longitude = (Double) in.readValue(Double.class.getClassLoader());
        this.city = in.readString();
        this.region = in.readParcelable(Type.class.getClassLoader());
        this.country = in.readParcelable(Type.class.getClassLoader());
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
        dest.writeParcelable(region, flags);
        dest.writeParcelable(country, flags);
    }

    public static final Creator<Location> CREATOR = new Creator<Location>() {
        @Override
        public Location createFromParcel(Parcel in) {
            return new Location(in);
        }

        @Override
        public Location[] newArray(int size) {
            return new Location[size];
        }
    };

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getCity() {
        return city;
    }

    public Type getRegion() {
        return region;
    }

    public Type getCountry() {
        return country;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setRegion(Type region) {
        this.region = region;
    }

    public void setCountry(Type country) {
        this.country = country;
    }
}