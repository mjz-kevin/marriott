package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.features.join.model.Country;

/**
 * Created by jmcbride on 7/20/16.
 */
public class Phone extends GsonObject implements Parcelable {

    @SerializedName("number")
    private String number;

    @SerializedName("type")
    private Type type;

    @SerializedName("country")
    private Country country;

    protected Phone(Parcel in) {
        this.number = in.readString();
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.country = in.readParcelable(Country.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(number);
        dest.writeParcelable(type, flags);
        dest.writeParcelable(country, flags);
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

    public Country getCountry() {
        return country;
    }
}
