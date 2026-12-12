package com.marriott.mrt.core.network.services.inputs.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 8/11/16.
 */
public class HoursOfOperation extends GsonObject implements Parcelable{

    @SerializedName("open")
    private String open;

    @SerializedName("close")
    private String close;

    protected HoursOfOperation(Parcel in) {
        this.open = in.readString();
        this.close = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(open);
        dest.writeString(close);
    }

    public static final Creator<HoursOfOperation> CREATOR = new Creator<HoursOfOperation>() {
        @Override
        public HoursOfOperation createFromParcel(Parcel in) {
            return new HoursOfOperation(in);
        }

        @Override
        public HoursOfOperation[] newArray(int size) {
            return new HoursOfOperation[size];
        }
    };

    public String getOpen() {
        return open;
    }

    public String getClose() {
        return close;
    }
}
