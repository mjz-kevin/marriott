package com.marriott.mrt.core.network.services.activate_account.online_account.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class Address implements Parcelable{

    @SerializedName("country")
    private Country country;
    @SerializedName("postalCode")
    private String postalCode;
    @SerializedName("primary")
    private boolean primary;

    /**
     * No args constructor for use in serialization
     */
    public Address() {
    }

    protected Address(Parcel in) {
        country = in.readParcelable(Country.class.getClassLoader());
        postalCode = in.readString();
        primary = in.readByte() != 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(country, flags);
        dest.writeString(postalCode);
        dest.writeByte((byte) (primary ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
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

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public boolean isPrimary() {
        return primary;
    }

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

}