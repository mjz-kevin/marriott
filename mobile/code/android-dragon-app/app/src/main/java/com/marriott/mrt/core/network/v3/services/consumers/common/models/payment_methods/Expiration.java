package com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

public class Expiration extends GsonObject implements Parcelable {

    @Nullable
    @SerializedName("month")
    private Integer month;

    @Nullable
    @SerializedName("year")
    private Integer year;

    public Expiration() {

    }

    protected Expiration(Parcel in) {
        month = (Integer) in.readValue(Integer.class.getClassLoader());
        year = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeValue(month);
        dest.writeValue(year);
    }

    @Override
    public String toString() {
        return "Expiration{" +
                "month=" + month +
                ", year=" + year +
                '}';
    }

    public static final Creator<Expiration> CREATOR = new Creator<Expiration>() {
        @Override
        public Expiration createFromParcel(Parcel in) {
            return new Expiration(in);
        }

        @Override
        public Expiration[] newArray(int size) {
            return new Expiration[size];
        }
    };

    @Nullable
    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    @Nullable
    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }
}
