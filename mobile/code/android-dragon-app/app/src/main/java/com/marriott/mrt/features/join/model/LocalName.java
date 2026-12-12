package com.marriott.mrt.features.join.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by skuma201 on 6/16/2017.
 */

public class LocalName extends GsonObject implements Parcelable {

    @SerializedName("title")
    private Type title;

    @SerializedName("surname")
    private String surname;

    @SerializedName("middleName")
    private String middleName;

    @SerializedName("givenName")
    private String givenName;

    @SerializedName("suffix")
    private Type suffix;

    @SerializedName("language")
    private Type language;

    public LocalName(String surname, String givenName, Type localLanguage) {
        this.surname = surname;
        this.givenName = givenName;
        this.language = localLanguage;
    }

    protected LocalName(Parcel in) {
        title = in.readParcelable(Type.class.getClassLoader());
        surname = in.readString();
        middleName = in.readString();
        givenName = in.readString();
        suffix = in.readParcelable(Type.class.getClassLoader());
        language = in.readParcelable(Type.class.getClassLoader());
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

    public Type getTitle() {
        return title;
    }

    public void setTitle(Type title) {
        this.title = title;
    }

    public String getSurname() {
        return surname;
    }

    public String getGivenName() {
        return givenName;
    }

    public Type getLanguage() {
        return language;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public void setGivenName(String givenName) {
        this.givenName = givenName;
    }

    public void setLanguage(Type language) {
        this.language = language;
    }

    public Type getSuffix() {
        return suffix;
    }

    public void setSuffix(Type suffix) {
        this.suffix = suffix;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(title, flags);
        dest.writeString(surname);
        dest.writeString(middleName);
        dest.writeString(givenName);
        dest.writeParcelable(suffix, flags);
        dest.writeParcelable(language, flags);
    }
}
