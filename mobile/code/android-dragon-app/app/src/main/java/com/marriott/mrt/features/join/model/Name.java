package com.marriott.mrt.features.join.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by jmcbride on 2/7/17.
 */

public class Name implements Parcelable{

    @SerializedName("surname")
    private String surname;

    @SerializedName("givenName")
    private String givenName;

    @SerializedName("local")
    private LocalName local;

    // constructor
    public Name(String surname, String givenName) {
        this.surname = surname;
        this.givenName = givenName;
    }

    protected Name(Parcel in) {
        surname = in.readString();
        givenName = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(surname);
        dest.writeString(givenName);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Name> CREATOR = new Creator<Name>() {
        @Override
        public Name createFromParcel(Parcel in) {
            return new Name(in);
        }

        @Override
        public Name[] newArray(int size) {
            return new Name[size];
        }
    };

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getGivenName() {
        return givenName;
    }

    public void setGivenName(String givenName) {
        this.givenName = givenName;
    }

    public LocalName getLocal() {
        return local;
    }

    public void setLocal(LocalName localName) {
        this.local = localName;
    }

}
