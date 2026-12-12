package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by abarb345 on 2/7/17.
 */

public class TimeOffSet extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("time")
    private String time;

    @SerializedName("days")
    private Integer days;

    protected TimeOffSet(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        time = in.readString();
        days = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeString(time);
        dest.writeValue(days);
    }

    public static final Creator<TimeOffSet> CREATOR = new Creator<TimeOffSet>() {
        @Override
        public TimeOffSet createFromParcel(Parcel in) {
            return new TimeOffSet(in);
        }

        @Override
        public TimeOffSet[] newArray(int size) {
            return new TimeOffSet[size];
        }
    };

    public Type getType() {
        return type;
    }

    public String getTime() {
        return time;
    }

    public Integer getDays() {
        return days;
    }
}
