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
public class Phone extends GsonObject implements Parcelable {

    @SerializedName("number")
    private String number;

    @SerializedName("type")
    private Type type;

    @SerializedName("country")
    private Type country;

    public Phone(String number, Type type, Type country) {
        this.number = number;
        this.type = type;
        this.country = country;
    }

    protected Phone(Parcel in) {
        this.number = in.readString();
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.country = in.readParcelable(Type.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(number);
        dest.writeParcelable(type, flags);
        dest.writeParcelable(type, flags);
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
        return number;
    }

    public Type getType() {
        return type;
    }

    public Type getCountry() {
        return country;
    }

    public void setTypeCode(String code) {
        this.type = new Type();
        type.setCode(code);
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public void setCountry(String countryCode) {
        this.country = new Type();
        country.setCode(countryCode);
    }
}
