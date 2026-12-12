package com.marriott.mrt.core.network.services.consumers.common.models.sna_rewards;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by pchau561 on 1/25/18.
 */

public class SNAExpired implements Parcelable {

    @SerializedName("count")
    private Integer count;

    private SNAExpired(Parcel in) {
        count = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(count);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SNAExpired> CREATOR = new Creator<SNAExpired>() {
        @Override
        public SNAExpired createFromParcel(Parcel in) {
            return new SNAExpired(in);
        }

        @Override
        public SNAExpired[] newArray(int size) {
            return new SNAExpired[size];
        }
    };
}
