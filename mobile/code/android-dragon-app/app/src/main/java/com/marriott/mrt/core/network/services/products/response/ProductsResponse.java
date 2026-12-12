package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.MultiStatus;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.products.request.ProductsRequest;
import com.marriott.mrt.core.network.services.trips.response.basic_information.ProductsBasicInformation;
import com.marriott.mrt.core.network.services.trips.response.total_pricing.TripsTotalPricingResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 1/13/17.
 */

public class ProductsResponse extends NetworkResponse implements Parcelable {

    /**
     * The top level that contains the list of the products. It doesn't really contain any useful
     * information. See {@link Products}
     */
    @SerializedName("products")
    private List<Products> productsList = new ArrayList<>();

    /**
     * See {@link ProductsBasicInformation}
     */
    @SerializedName(ProductsRequest.INCLUDE_BASIC_INFORMATION)
    private List<ProductsBasicInformation> productsBasicInformation;

    /**
     * See {@link AcceptedPaymentMethods}
     */
    @SerializedName(ProductsRequest.INCLUDE_ACCEPTED_PAYMENT_METHODS)
    private List<ProductsAcceptedPaymentMethods> acceptedPaymentMethodsList;

    /**
     * See {@link ProductsAvailabilityAttributes}
     */
    @SerializedName(ProductsRequest.INCLUDE_AVAILABILITY_ATTRIBUTES)
    private List<ProductsAvailabilityAttributes> productsAvailabilityAttributesList;

    /**
     * See {@link ProductsAvailableAddOns} For the Amenities button
     */
    @SerializedName(ProductsRequest.INCLUDE_AVAILABLE_ADD_ONS)
    private List<ProductsAvailableAddOns> productsAvailableAddOnsList;

    /**
     * See {@link ProductsRates} For the room types
     */
    @SerializedName(ProductsRequest.INCLUDE_RATES)
    private List<ProductsRates> ratesList;

    /**
     * See {@link ProductsRateDetails} For the room types
     */
    @SerializedName(ProductsRequest.INCLUDE_RATE_DETAILS)
    private List<ProductsRateDetails> rateDetailsList;

    /**
     * See {@link PropertyNotices} Contains the property's primary images
     */
    @SerializedName(ProductsRequest.INCLUDE_NOTICES)
    private List<PropertyNotices> propertyNoticesList;

    /**
     * See {@link PropertyNotices} Contains the property's primary images
     */
    @SerializedName(ProductsRequest.INCLUDE_TERMS_AND_CONDITIONS)
    private List<ProductsTermsAndConditions> productsTermsAndConditionsList;

    /**
     * See {@link ProductsAttributes} For the room attributes
     */
    @SerializedName(ProductsRequest.INCLUDE_ATTRIBUTES)
    private List<ProductsAttributes> attributesList;

    @SerializedName("multiStatus")
    private List<MultiStatus> multiStatus;

    /**
     * See {@link ProductsRates} For the room types
     */
    @SerializedName(ProductsRequest.INCLUDE_TOTAL_PRICING)
    private List<TripsTotalPricingResponse> totalRatesList;

    @SerializedName("total")
    private int total;

    public ProductsResponse() {
    }

    private ProductsResponse(Parcel in) {
        super(in);
        // initialize IncludeResponse Lists
        productsBasicInformation = new ArrayList<>();
        acceptedPaymentMethodsList = new ArrayList<>();
        productsAvailabilityAttributesList = new ArrayList<>();
        productsAvailableAddOnsList = new ArrayList<>();
        ratesList = new ArrayList<>();
        rateDetailsList = new ArrayList<>();
        propertyNoticesList = new ArrayList<>();
        productsTermsAndConditionsList = new ArrayList<>();
        attributesList = new ArrayList<>();
        multiStatus = new ArrayList<>();
        totalRatesList = new ArrayList<>();

        in.readList(productsList, Products.class.getClassLoader());
        in.readList(productsBasicInformation, ProductsBasicInformation.class.getClassLoader());
        in.readList(acceptedPaymentMethodsList, ProductsAcceptedPaymentMethods.class.getClassLoader());
        in.readList(productsAvailabilityAttributesList, ProductsAvailabilityAttributes.class.getClassLoader());
        in.readList(productsAvailableAddOnsList, ProductsAvailableAddOns.class.getClassLoader());
        in.readList(ratesList, ProductsRates.class.getClassLoader());
        in.readList(rateDetailsList, ProductsRateDetails.class.getClassLoader());
        in.readList(propertyNoticesList, PropertyNotices.class.getClassLoader());
        in.readList(productsTermsAndConditionsList, ProductsTermsAndConditions.class.getClassLoader());
        in.readList(attributesList, ProductsAttributes.class.getClassLoader());
        in.readList(multiStatus, MultiStatus.class.getClassLoader());
        in.readList(totalRatesList, TripsTotalPricingResponse.class.getClassLoader());
        total = in.readInt();
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeList(productsList);
        dest.writeList(productsBasicInformation);
        dest.writeList(acceptedPaymentMethodsList);
        dest.writeList(productsAvailabilityAttributesList);
        dest.writeList(productsAvailableAddOnsList);
        dest.writeList(ratesList);
        dest.writeList(rateDetailsList);
        dest.writeList(propertyNoticesList);
        dest.writeList(productsTermsAndConditionsList);
        dest.writeList(attributesList);
        dest.writeList(multiStatus);
        dest.writeList(totalRatesList);
        dest.writeInt(total);
    }

    @Override
    public IncludeResponse[] getIncludeResponses() {
        List<IncludeResponse> includeResponses = new ArrayList<>();
        if (productsBasicInformation != null) {
            includeResponses.addAll(productsBasicInformation);
        }
        if (acceptedPaymentMethodsList != null) {
            includeResponses.addAll(acceptedPaymentMethodsList);
        }
        if (productsAvailabilityAttributesList != null) {
            includeResponses.addAll(productsAvailabilityAttributesList);
        }
        if (productsAvailableAddOnsList != null) {
            includeResponses.addAll(productsAvailableAddOnsList);
        }
        if (ratesList != null) {
            includeResponses.addAll(ratesList);
        }
        if (rateDetailsList != null) {
            includeResponses.addAll(rateDetailsList);
        }
        if (propertyNoticesList != null) {
            includeResponses.addAll(propertyNoticesList);
        }
        if (productsTermsAndConditionsList != null) {
            includeResponses.addAll(productsTermsAndConditionsList);
        }
        if (attributesList != null) {
            includeResponses.addAll(attributesList);
        }
        return includeResponses.toArray(new IncludeResponse[includeResponses.size()]);
    }

    public static final Creator<ProductsResponse> CREATOR = new Creator<ProductsResponse>() {
        @Override
        public ProductsResponse createFromParcel(Parcel in) {
            return new ProductsResponse(in);
        }

        @Override
        public ProductsResponse[] newArray(int size) {
            return new ProductsResponse[size];
        }
    };

    @Nullable
    public List<Products> getProductsList() {
        return productsList;
    }

    @Nullable
    public List<ProductsBasicInformation> getProductBasicInformation() {
        return productsBasicInformation;
    }

    @Nullable
    public List<ProductsAcceptedPaymentMethods> getAcceptedPaymentMethodsList() {
        return acceptedPaymentMethodsList;
    }

    @Nullable
    public List<ProductsAvailabilityAttributes> getProductsAvailabilityAttributesList() {
        return productsAvailabilityAttributesList;
    }

    @Nullable
    public List<ProductsAvailableAddOns> getProductsAvailableAddOnsList() {
        return productsAvailableAddOnsList;
    }

    @Nullable
    public List<ProductsRates> getRatesList() {
        return ratesList;
    }

    @Nullable
    public List<ProductsRateDetails> getRateDetailsList() {
        return rateDetailsList;
    }

    @Nullable
    public List<PropertyNotices> getPropertyNoticesList() {
        return propertyNoticesList;
    }

    @Nullable
    public List<ProductsTermsAndConditions> getProductsTermsAndConditionsList() {
        return productsTermsAndConditionsList;
    }

    public int getTotal() {
        return total;
    }

    public void setProductsList(List<Products> productsList) {
        this.productsList = productsList;
    }

    public void setProductsBasicInformation(List<ProductsBasicInformation> productsBasicInformation) {
        this.productsBasicInformation = productsBasicInformation;
    }

    public void setAcceptedPaymentMethodsList(List<ProductsAcceptedPaymentMethods> acceptedPaymentMethodsList) {
        this.acceptedPaymentMethodsList = acceptedPaymentMethodsList;
    }

    public void setProductsAvailabilityAttributesList(List<ProductsAvailabilityAttributes> productsAvailabilityAttributesList) {
        this.productsAvailabilityAttributesList = productsAvailabilityAttributesList;
    }

    public void setProductsAvailableAddOnsList(List<ProductsAvailableAddOns> productsAvailableAddOnsList) {
        this.productsAvailableAddOnsList = productsAvailableAddOnsList;
    }

    public void setRatesList(List<ProductsRates> ratesList) {
        this.ratesList = ratesList;
    }

    public void setRateDetailsList(List<ProductsRateDetails> rateDetailsList) {
        this.rateDetailsList = rateDetailsList;
    }

    public void setPropertyNoticesList(List<PropertyNotices> propertyNoticesList) {
        this.propertyNoticesList = propertyNoticesList;
    }

    public void setProductsTermsAndConditionsList(List<ProductsTermsAndConditions> productsTermsAndConditionsList) {
        this.productsTermsAndConditionsList = productsTermsAndConditionsList;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<ProductsRateDetails> rateDetailsList() {
        return rateDetailsList;
    }

    public List<ProductsAttributes> getAttributesList() {
        return attributesList;
    }

    @Nullable
    public List<TripsTotalPricingResponse> getTotalRatesList() {
        return totalRatesList;
    }

    public void setTotalRatesList(List<TripsTotalPricingResponse> totalRatesList) {
        this.totalRatesList = totalRatesList;
    }
}
