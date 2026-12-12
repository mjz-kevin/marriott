package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by vvvsr705 on 3/8/2017.
 */

public class RewardBenefit extends GsonObject implements Parcelable {

    @SerializedName("descriptions")
    private List<String> descriptions = new ArrayList<>();

    @SerializedName("invoked")
    private boolean invoked;

    protected RewardBenefit(Parcel in) {
        in.readList(descriptions, String.class.getClassLoader());
        invoked = in.readByte() == 1;
    }

    public static final Creator<RewardBenefit> CREATOR = new Creator<RewardBenefit>() {
        @Override
        public RewardBenefit createFromParcel(Parcel in) {
            return new RewardBenefit(in);
        }

        @Override
        public RewardBenefit[] newArray(int size) {
            return new RewardBenefit[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(descriptions);
        dest.writeByte((byte) (invoked ? 1 : 0));

    }

    public boolean isInvoked() {
        return invoked;
    }

    public void setInvoked(boolean invoked) {
        this.invoked = invoked;
    }

    public List<String> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<String> descriptions) {
        this.descriptions = descriptions;
    }

}