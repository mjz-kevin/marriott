package com.marriott.mrt.core.network.services.trips.response.total_pricing;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.common.models.RateAmount;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 */
public class TripsTotalPricingResponse extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmounts = new ArrayList<>();

    public TripsTotalPricingResponse() {

    }
    protected TripsTotalPricingResponse(Parcel in) {
        super(in);
        this.id = in.readString();
        in.readList(this.rateAmounts, RateAmount.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
    }

    public static final Creator<TripsTotalPricingResponse> CREATOR = new Creator<TripsTotalPricingResponse>() {
        @Override
        public TripsTotalPricingResponse createFromParcel(Parcel in) {
            return new TripsTotalPricingResponse(in);
        }

        @Override
        public TripsTotalPricingResponse[] newArray(int size) {
            return new TripsTotalPricingResponse[size];
        }
    };

    public void setRateAmounts(List<RateAmount> rateAmounts) {
        this.rateAmounts = rateAmounts;
    }

    public String getId() {
        return id;
    }

    public List<RateAmount> getRateAmounts() {
        return rateAmounts;
    }
}
