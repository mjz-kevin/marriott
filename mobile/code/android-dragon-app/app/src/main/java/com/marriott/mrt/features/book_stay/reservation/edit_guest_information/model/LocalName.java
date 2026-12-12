package com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by skuma201 on 6/16/2017.
 */

public class LocalName extends GsonObject implements Parcelable {

    @SerializedName("surname")
    private String surname;

    @SerializedName("givenName")
    private String givenName;

    @SerializedName("language")
    private BaseType language;

    public LocalName() {
    }

    public LocalName(String surname, String givenName, BaseType localLanguage) {
        this.surname = surname;
        this.givenName = givenName;
        this.language = localLanguage;
    }

    protected LocalName(Parcel in) {
        surname = in.readString();
        givenName = in.readString();
        language = in.readParcelable(BaseType.class.getClassLoader());
    }

    public static final Creator<LocalName> CREATOR = new Creator<LocalName>() {
        @Override
        public LocalName createFromParcel(Parcel in) {
            return new LocalName(in);
        }

        @Override
        public LocalName[] newArray(int size) {
            return new LocalName[size];
        }
    };

    public String getSurname() {
        return surname;
    }

    public String getGivenName() {
        return givenName;
    }

    public BaseType getLanguage() {
        return language;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setGivenName(String givenName) {
        this.givenName = givenName;
    }

    public void setLanguage(BaseType language) {
        this.language = language;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(surname);
        dest.writeString(givenName);
        dest.writeParcelable(language, flags);
    }
}
