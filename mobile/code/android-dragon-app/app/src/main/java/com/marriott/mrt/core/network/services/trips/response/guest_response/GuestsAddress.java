package com.marriott.mrt.core.network.services.trips.response.guest_response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by abarb345 on 7/26/16.
 * <p/>
 * TODO switch Wrapper class types values for primitives where the network call is required to ->
 * TODO return a value. Wrappers should only be used where the value can be allowed null.
 */
public class GuestsAddress extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("primary")
    private Boolean primary;

    @SerializedName("line1")
    private String line1;

    @SerializedName("city")
    private String city;

    @SerializedName("stateProvince")
    private String stateProvince;

    @SerializedName("postalCode")
    private String postalCode;

    @SerializedName("country")
    private Type country;

    protected GuestsAddress(Parcel in) {
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.primary = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.line1 = in.readString();
        this.city = in.readString();
        this.stateProvince = in.readString();
        this.postalCode = in.readString();
        this.country = in.readParcelable(Type.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeValue(primary);
        dest.writeString(line1);
        dest.writeString(city);
        dest.writeString(stateProvince);
        dest.writeString(postalCode);
        dest.writeParcelable(country, flags);
    }

    public static final Creator<GuestsAddress> CREATOR = new Creator<GuestsAddress>() {
        @Override
        public GuestsAddress createFromParcel(Parcel in) {
            return new GuestsAddress(in);
        }

        @Override
        public GuestsAddress[] newArray(int size) {
            return new GuestsAddress[size];
        }
    };

    public Type getType() {
        return type;
    }

    public Boolean getPrimary() {
        return primary;
    }

    public String getLine1() {
        return line1;
    }

    public String getCity() {
        return city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public Type getCountry() {
        return country;
    }
}
