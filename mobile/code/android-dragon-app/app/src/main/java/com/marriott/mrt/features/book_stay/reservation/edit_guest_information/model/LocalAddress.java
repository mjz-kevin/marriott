package com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by jmcbride on 7/22/16.
 */
public class LocalAddress implements Parcelable{

    @SerializedName("line1")
    private String line1;

    @SerializedName("line2")
    private String line2;

    @SerializedName("city")
    private String city;

    @SerializedName("stateProvince")
    private String stateProvince;

    @SerializedName("country")
    private Type country;

    @SerializedName("language")
    private BaseType language;

    public LocalAddress() {
    }


    protected LocalAddress(Parcel in) {
        line1 = in.readString();
        line2 = in.readString();
        city = in.readString();
        stateProvince = in.readString();
        country = in.readParcelable(Type.class.getClassLoader());
        language = in.readParcelable(BaseType.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(line1);
        dest.writeString(line2);
        dest.writeString(city);
        dest.writeString(stateProvince);
        dest.writeParcelable(country, flags);
        dest.writeParcelable(language, flags);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<LocalAddress> CREATOR = new Creator<LocalAddress>() {
        @Override
        public LocalAddress createFromParcel(Parcel in) {
            return new LocalAddress(in);
        }

        @Override
        public LocalAddress[] newArray(int size) {
            return new LocalAddress[size];
        }
    };

    public String getLine1() {
        return line1;
    }

    public void setLine1(String line1) {
        this.line1 = line1;
    }

    public String getLine2() {
        return line2;
    }

    public void setLine2(String line2) {
        this.line2 = line2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public BaseType getCountry() {
        return country;
    }

    public Type getCountryType() {
        return country;
    }

    public void setCountry(Type country) {
        this.country = country;
    }

    public BaseType getLanguage() {
        return language;
    }

    public void setLanguage(BaseType language) {
        this.language = language;
    }
}