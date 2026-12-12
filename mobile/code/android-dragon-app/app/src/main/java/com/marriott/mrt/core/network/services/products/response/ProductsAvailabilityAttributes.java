package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response.RateCategory;

/**
 * Created by abarb345 on 1/23/17.
 */

public class ProductsAvailabilityAttributes extends IncludeResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("availableQuantity")
    private int availableQuantity;

    @SerializedName("rateCategory")
    private RateCategory rateCategory;

    public ProductsAvailabilityAttributes() {
    }

    private ProductsAvailabilityAttributes(Parcel in) {
        super(in);
        availableQuantity = in.readInt();
        rateCategory = in.readParcelable(RateCategory.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(availableQuantity);
        dest.writeParcelable(rateCategory, flags);
    }

    public static final Creator<ProductsAvailabilityAttributes> CREATOR =
            new Creator<ProductsAvailabilityAttributes>() {
                @Override
                public ProductsAvailabilityAttributes createFromParcel(Parcel in) {
                    return new ProductsAvailabilityAttributes(in);
                }

                @Override
                public ProductsAvailabilityAttributes[] newArray(int size) {
                    return new ProductsAvailabilityAttributes[size];
                }
            };

    public String getId() {
        return id;
    }

    public RateCategory getRateCategory() {
        return rateCategory;
    }

    public void setRateCategory(RateCategory rateCategory) {
        this.rateCategory = rateCategory;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }
}
