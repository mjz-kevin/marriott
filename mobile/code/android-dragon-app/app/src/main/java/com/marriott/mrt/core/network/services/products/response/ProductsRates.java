package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.common.models.RateAmount;
import com.marriott.mrt.core.util.IntegerConstants;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.ArrayList;

/**
 * Created by abarb345 on 1/23/17.
 */

public class ProductsRates extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("rateName")
    private String rateName;

    @SerializedName("rateDescription")
    private String rateDescription;

    @SerializedName("rateAmounts")
    private ArrayList<RateAmount> rateAmountList = new ArrayList<>();

    public ProductsRates() {
    }

    private ProductsRates(Parcel in) {
        super(in);
        rateName = in.readString();
        rateDescription = in.readString();
        in.readList(rateAmountList, RateAmount.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(rateName);
        dest.writeString(rateDescription);
        dest.writeList(rateAmountList);
    }

    public static final Creator<ProductsRates> CREATOR = new Creator<ProductsRates>() {
        @Override
        public ProductsRates createFromParcel(Parcel in) {
            return new ProductsRates(in);
        }

        @Override
        public ProductsRates[] newArray(int size) {
            return new ProductsRates[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getRateName() {
        return rateName;
    }

    public String getRateDescription() {
        return rateDescription;
    }

    public ArrayList<RateAmount> getRateAmountList() {
        return rateAmountList;
    }

    public void setRateName(String rateName) {
        this.rateName = rateName;
    }

    public void setRateDescription(String rateDescription) {
        this.rateDescription = rateDescription;
    }

    public void setRateAmountList(ArrayList<RateAmount> rateAmountList) {
        this.rateAmountList = rateAmountList;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof ProductsRates)) {
            return false;
        }

        ProductsRates that = (ProductsRates) o;

        return new EqualsBuilder()
                .append(rateName, that.rateName)
                .append(rateDescription, that.rateDescription)
                .append(rateAmountList, that.rateAmountList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .append(rateName)
                .append(rateDescription)
                .append(rateAmountList)
                .toHashCode();
    }
}
