package com.marriott.mrt.features.join.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by jmcbride on 2/7/17.
 */

public class Address implements Parcelable {

    @SerializedName("primary")
    private boolean primary;

    @SerializedName("country")
    private Country country;

    @SerializedName("type")
    private Type type;

    @SerializedName("postalCode")
    private String postalCode;

    public Address(boolean primary, Country country, Type type, String postalCode) {
        this.primary = primary;
        this.country = country;
        this.type = type;
        this.postalCode = postalCode;
    }

    protected Address(Parcel in) {
        this.primary = in.readByte() != 0;
        this.country = in.readParcelable(Country.class.getClassLoader());
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.postalCode = in.readString();
    }

    public static final Creator<Address> CREATOR = new Creator<Address>() {
        @Override
        public Address createFromParcel(Parcel in) {
            return new Address(in);
        }

        @Override
        public Address[] newArray(int size) {
            return new Address[size];
        }
    };

    public boolean isPrimary() {
        return primary;
    }

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte((byte) (primary ? 1 : 0));
        dest.writeParcelable(country, flags);
        dest.writeParcelable(type, flags);
        dest.writeString(postalCode);
    }
}
