package com.marriott.mrt.core.network.services.consumers.common.models.destinations;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by jmcbride on 7/27/16.
 */
public class Location extends GsonObject implements Parcelable {

    @SerializedName("city")
    private String city;

    @SerializedName("country")
    private Type country;

    protected Location(Parcel in) {
        this.city = in.readString();
        this.country = in.readParcelable(Type.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(city);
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

    public String getCity() {
        return city;
    }

    public Type getCountry() {
        return country;
    }
}
