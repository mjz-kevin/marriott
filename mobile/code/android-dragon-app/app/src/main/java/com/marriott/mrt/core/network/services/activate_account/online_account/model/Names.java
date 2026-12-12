package com.marriott.mrt.core.network.services.activate_account.online_account.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class Names implements Parcelable{

    @SerializedName("givenName")
    private String givenName;
    @SerializedName("surname")
    private String surname;

    /**
     * No args constructor for use in serialization
     */
    public Names() {
    }

    protected Names(Parcel in) {
        givenName = in.readString();
        surname = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(givenName);
        dest.writeString(surname);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Names> CREATOR = new Creator<Names>() {
        @Override
        public Names createFromParcel(Parcel in) {
            return new Names(in);
        }

        @Override
        public Names[] newArray(int size) {
            return new Names[size];
        }
    };

    public String getGivenName() {
        return givenName;
    }

    public void setGivenName(String givenName) {
        this.givenName = givenName;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

}