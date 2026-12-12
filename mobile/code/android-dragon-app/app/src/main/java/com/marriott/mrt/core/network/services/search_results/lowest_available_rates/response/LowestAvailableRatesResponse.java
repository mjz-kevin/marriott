package com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

import java.util.ArrayList;
import java.util.List;


public class LowestAvailableRatesResponse extends NetworkResponse implements Parcelable {

    public static final Creator<LowestAvailableRatesResponse> CREATOR = new Creator<LowestAvailableRatesResponse>() {
        @Override
        public LowestAvailableRatesResponse createFromParcel(Parcel in) {
            return new LowestAvailableRatesResponse(in);
        }

        @Override
        public LowestAvailableRatesResponse[] newArray(int size) {
            return new LowestAvailableRatesResponse[size];
        }
    };
    @SerializedName("total")
    protected Integer total;
    @SerializedName("lowestAvailableRates")
    private List<LowestAvailableRates> lowestAvailableRates = new ArrayList<>();
    @SerializedName("fusionSearchId")
    private String fusionSearchId;

    public LowestAvailableRatesResponse() {
    }

    protected LowestAvailableRatesResponse(Parcel in) {
        super(in);
        in.readList(lowestAvailableRates, LowestAvailableRates.class.getClassLoader());
        total = (Integer) in.readValue(Integer.class.getClassLoader());
        fusionSearchId = in.readString();
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeList(lowestAvailableRates);
        dest.writeValue(total);
        dest.writeValue(fusionSearchId);
    }

    public List<LowestAvailableRates> getLowestAvailableRates() {
        return lowestAvailableRates;
    }

    @Nullable
    public String getFusionSearchId() {
        return fusionSearchId;
    }

}
