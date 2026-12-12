package com.marriott.mrt.features.join.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by jmcbride on 2/8/17.
 */

public class Phone implements Parcelable {
    @SerializedName("number")
    private String mNumber;

    @SerializedName("type")
    private Type mType;

    @SerializedName("country")
    private Country mCountry;

    public Phone(String number, Type type, Country country) {
        mNumber = number;
        mType = type;
        mCountry = country;
    }

    protected Phone(Parcel in) {
        mNumber = in.readString();
        mType = in.readParcelable(Type.class.getClassLoader());
        mCountry = in.readParcelable(Country.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mNumber);
        dest.writeParcelable(mType, flags);
        dest.writeParcelable(mCountry, flags);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Phone> CREATOR = new Creator<Phone>() {
        @Override
        public Phone createFromParcel(Parcel in) {
            return new Phone(in);
        }

        @Override
        public Phone[] newArray(int size) {
            return new Phone[size];
        }
    };

    public String getNumber() {
        return mNumber;
    }

    public void setNumber(String number) {
        mNumber = number;
    }

    public Type getType() {
        return mType;
    }

    public void setType(Type type) {
        mType = type;
    }

    public Country getCountry() {
        return mCountry;
    }

    public void setCountry(Country country) {
        mCountry = country;
    }
}
