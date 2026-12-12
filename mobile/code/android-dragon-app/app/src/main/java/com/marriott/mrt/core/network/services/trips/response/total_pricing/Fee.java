package com.marriott.mrt.core.network.services.trips.response.total_pricing;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.services.common.models.RateAmount;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 */
public class Fee extends GsonObject implements Parcelable {

    @SerializedName("costType")
    private Type costType;

    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmountsList = new ArrayList<>();

    public Fee() {
    }

    protected Fee(Parcel in) {
        this.costType = in.readParcelable(Type.class.getClassLoader());
        in.readList(rateAmountsList, RateAmount.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(costType, flags);
        dest.writeList(rateAmountsList);
    }

    public static final Creator<Fee> CREATOR = new Creator<Fee>() {
        @Override
        public Fee createFromParcel(Parcel in) {
            return new Fee(in);
        }

        @Override
        public Fee[] newArray(int size) {
            return new Fee[size];
        }
    };

    public Type getCostType() {
        return costType;
    }

    public List<RateAmount> getRateAmountsList() {
        return rateAmountsList;
    }

    public void setCostType(Type costType) {
        this.costType = costType;
    }

    public void setRateAmountsList(List<RateAmount> rateAmountsList) {
        this.rateAmountsList = rateAmountsList;
    }
}
