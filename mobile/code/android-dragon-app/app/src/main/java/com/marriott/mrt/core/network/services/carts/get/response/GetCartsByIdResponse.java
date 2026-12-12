package com.marriott.mrt.core.network.services.carts.get.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.common.models.RateAmount;
import com.marriott.mrt.core.network.services.trips.response.total_pricing.Fee;
import com.marriott.mrt.core.network.services.trips.response.total_pricing.Tax;

import java.util.ArrayList;
import java.util.List;

public class GetCartsByIdResponse extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("numberInParty")
    private Integer numberInParty;

    @SerializedName("childAges")
    private List<Integer> childAgesList = new ArrayList<>();

    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmountsList = new ArrayList<>();

    @SerializedName("fees")
    private List<Fee> feeList = new ArrayList<>();

    @SerializedName("taxes")
    private List<Tax> taxesList = new ArrayList<>();

    @SerializedName("additionalContent")
    private List<String> additionalContentList = new ArrayList<>();

    public GetCartsByIdResponse() {
    }

    private GetCartsByIdResponse(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        quantity = (Integer) in.readValue(Integer.class.getClassLoader());
        numberInParty = (Integer) in.readValue(Integer.class.getClassLoader());
        in.readList(childAgesList, Integer.class.getClassLoader());
        in.readList(rateAmountsList, RateAmount.class.getClassLoader());
        in.readList(feeList, Fee.class.getClassLoader());
        in.readList(taxesList, Tax.class.getClassLoader());
        in.readList(additionalContentList, String.class.getClassLoader());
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
        dest.writeString(href);
        dest.writeValue(quantity);
        dest.writeValue(numberInParty);
        dest.writeList(childAgesList);
        dest.writeList(rateAmountsList);
        dest.writeList(feeList);
        dest.writeList(taxesList);
        dest.writeList(additionalContentList);
    }

    public static final Creator<GetCartsByIdResponse> CREATOR = new Creator<GetCartsByIdResponse>() {
        @Override
        public GetCartsByIdResponse createFromParcel(Parcel in) {
            return new GetCartsByIdResponse(in);
        }

        @Override
        public GetCartsByIdResponse[] newArray(int size) {
            return new GetCartsByIdResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Integer getNumberInParty() {
        return numberInParty;
    }

    public List<Integer> getChildAgesList() {
        return childAgesList;
    }

    public List<RateAmount> getRateAmountsList() {
        return rateAmountsList;
    }

    public List<Fee> getFeeList() {
        return feeList;
    }

    public List<Tax> getTaxesList() {
        return taxesList;
    }

    public List<String> getAdditionalContentList() {
        return additionalContentList;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setRateAmountsList(List<RateAmount> rateAmountsList) {
        this.rateAmountsList = rateAmountsList;
    }
}
