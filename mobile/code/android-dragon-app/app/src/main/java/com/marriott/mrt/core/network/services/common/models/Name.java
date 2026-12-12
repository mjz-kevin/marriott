package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by abarb345 on 7/26/16.
 */
public class Name extends GsonObject implements Parcelable {

    @SerializedName("title")
    private Type title;

    @SerializedName("surname")
    private String surname;

    @SerializedName("givenName")
    private String givenName;

    public Name(String givenName, String surname) {
        this.givenName = givenName;
        this.surname = surname;
    }

    public Name() {

    }

    protected Name(Parcel in) {
        this.title = in.readParcelable(Type.class.getClassLoader());
        this.surname = in.readString();
        this.givenName = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(title, flags);
        dest.writeString(surname);
        dest.writeString(givenName);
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

    public Type getTitle() {
        return title;
    }

    public String getSurname() {
        return surname;
    }

    public String getGivenName() {
        return givenName;
    }

    public void setSurName(String surname) {
        this.surname = surname;
    }

    public void setGivenName(String givenName) {
        this.givenName = givenName;
    }
}
