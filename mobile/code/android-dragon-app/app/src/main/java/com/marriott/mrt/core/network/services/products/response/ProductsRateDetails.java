package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;

/**
 * Created by abarb345 on 1/23/17.
 */

public class ProductsRateDetails extends IncludeResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("rateDetails")
    private ArrayList<RateDetails> rateDetailsList = new ArrayList<>();

    public ProductsRateDetails() {
    }

    private ProductsRateDetails(Parcel in) {
        super(in);
        in.readList(rateDetailsList, RateDetails.class.getClassLoader());

    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeList(rateDetailsList);
    }

    public static final Creator<ProductsRateDetails> CREATOR = new Creator<ProductsRateDetails>() {
        @Override
        public ProductsRateDetails createFromParcel(Parcel in) {
            return new ProductsRateDetails(in);
        }

        @Override
        public ProductsRateDetails[] newArray(int size) {
            return new ProductsRateDetails[size];
        }
    };

    public String getId() {
        return id;
    }

    public ArrayList<RateDetails> getRateDetailsList() {
        return rateDetailsList;
    }

    public void setRateDetailsList(ArrayList<RateDetails> rateDetailsList) {
        this.rateDetailsList = rateDetailsList;
    }
}
