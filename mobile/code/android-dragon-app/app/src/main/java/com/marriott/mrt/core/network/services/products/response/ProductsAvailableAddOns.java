package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 1/23/17.
 */

public class ProductsAvailableAddOns extends IncludeResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("addOns")
    private List<AddOns> addOnsList = new ArrayList<>();

    public ProductsAvailableAddOns() {
    }

    private ProductsAvailableAddOns(Parcel in) {
        super(in);
        in.readList(addOnsList, AddOns.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeList(addOnsList);
    }

    public static final Creator<ProductsAvailableAddOns> CREATOR = new Creator<ProductsAvailableAddOns>() {
        @Override
        public ProductsAvailableAddOns createFromParcel(Parcel in) {
            return new ProductsAvailableAddOns(in);
        }

        @Override
        public ProductsAvailableAddOns[] newArray(int size) {
            return new ProductsAvailableAddOns[size];
        }
    };

    public String getId() {
        return id;
    }

    public List<AddOns> getAddOnsList() {
        return addOnsList;
    }

    public void setAddOnsList(List<AddOns> addOnsList) {
        this.addOnsList = addOnsList;
    }
}
