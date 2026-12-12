package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 2/7/17.
 */

public class Rules extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("descriptions")
    private List<String> descriptionsList = new ArrayList<>();

    @SerializedName("timeOffSet")
    private TimeOffSet timeOffSet;

    @SerializedName("dateTime")
    private String dateTime;

    @SerializedName("nonRefundable")
    private Boolean nonRefundable;

    protected Rules(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        in.readList(descriptionsList, String.class.getClassLoader());
        timeOffSet = in.readParcelable(TimeOffSet.class.getClassLoader());
        dateTime = in.readString();
        nonRefundable = (Boolean) in.readValue(Boolean.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeList(descriptionsList);
        dest.writeParcelable(timeOffSet, flags);
        dest.writeString(dateTime);
        dest.writeValue(nonRefundable);
    }

    public static final Creator<Rules> CREATOR = new Creator<Rules>() {
        @Override
        public Rules createFromParcel(Parcel in) {
            return new Rules(in);
        }

        @Override
        public Rules[] newArray(int size) {
            return new Rules[size];
        }
    };

    public Type getType() {
        return type;
    }

    public List<String> getDescriptionsList() {
        return descriptionsList;
    }

    public TimeOffSet getTimeOffSet() {
        return timeOffSet;
    }

    public String getDateTime() {
        return dateTime;
    }

    public Boolean getNonRefundable() {
        return nonRefundable;
    }
}
