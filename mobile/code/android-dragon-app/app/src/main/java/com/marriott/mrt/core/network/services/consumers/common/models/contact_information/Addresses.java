package com.marriott.mrt.core.network.services.consumers.common.models.contact_information;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by sms574 on 11/29/2018.
 */
public class Addresses extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("line1")
    private String line1;

    @SerializedName("line2")
    private String line2;

    @SerializedName("city")
    private String city;

    @SerializedName("stateProvince")
    private String stateProvince;

    @SerializedName("postalCode")
    private String postalCode;

    @SerializedName("country")
    private Type country;

    @SerializedName("primary")
    private Boolean primary;

    public Addresses() {
    }

    protected Addresses(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        line1 = in.readString();
        line2 = in.readString();
        city = in.readString();
        stateProvince = in.readString();
        postalCode = in.readString();
        country = in.readParcelable(Type.class.getClassLoader());
        this.primary = (Boolean) in.readValue(Boolean.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeString(line1);
        dest.writeString(line2);
        dest.writeString(city);
        dest.writeString(stateProvince);
        dest.writeString(postalCode);
        dest.writeParcelable(country, flags);
        dest.writeValue(primary);
    }

    public static final Creator<Addresses> CREATOR = new Creator<Addresses>() {
        @Override
        public Addresses createFromParcel(Parcel in) {
            return new Addresses(in);
        }

        @Override
        public Addresses[] newArray(int size) {
            return new Addresses[size];
        }
    };

    public String getLine1() {
        return line1;
    }

    public String getLine2() {
        return line2;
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

    public Type getType() {
        return type;
    }

    public void setLine1(String line1) {
        this.line1 = line1;
    }

    public void setLine2(String line2) {
        this.line2 = line2;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public void setCountry(Type country) {
        this.country = country;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setPrimary(boolean isPrimary) {
        this.primary = isPrimary;
    }
}
