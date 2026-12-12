package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.products.request.ProductsDescriptionsRequest;

import java.util.List;

public class ProductDescriptionsListResponse extends NetworkResponse {

    @SerializedName("id")
    private String id;

    @SerializedName(ProductsDescriptionsRequest.INCLUDE_PRODUCT_DESCRIPTIONS)
    private List<ProductsDescriptionResponse> productsDescriptionResponses;

    public ProductDescriptionsListResponse() {
    }

    protected ProductDescriptionsListResponse(Parcel in) {
        super(in);
        id = in.readString();
        productsDescriptionResponses = in.createTypedArrayList(ProductsDescriptionResponse.CREATOR);
    }

    public static final Creator<ProductDescriptionsListResponse> CREATOR = new Creator<ProductDescriptionsListResponse>() {
        @Override
        public ProductDescriptionsListResponse createFromParcel(Parcel in) {
            return new ProductDescriptionsListResponse(in);
        }

        @Override
        public ProductDescriptionsListResponse[] newArray(int size) {
            return new ProductDescriptionsListResponse[size];
        }
    };

    @Override
    public int describeContents() {
        return super.describeContents();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeTypedList(productsDescriptionResponses);
    }

    public List<ProductsDescriptionResponse> getProductsDescriptionResponses() {
        return productsDescriptionResponses;
    }

    public String getId() {
        return id;
    }
}
