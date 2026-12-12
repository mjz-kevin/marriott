package com.marriott.mrt.core.network.services.trips.response.payment_methods;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 */
public class TripsPaymentMethodsResponse extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("paymentMethods")
    private List<PaymentMethod> paymentMethodsResponse = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    public TripsPaymentMethodsResponse() {

    }
    protected TripsPaymentMethodsResponse(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(paymentMethodsResponse, PaymentMethod.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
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
        dest.writeList(paymentMethodsResponse);
        dest.writeList(links);
    }

    public static final Creator<TripsPaymentMethodsResponse> CREATOR = new Creator<TripsPaymentMethodsResponse>() {
        @Override
        public TripsPaymentMethodsResponse createFromParcel(Parcel in) {
            return new TripsPaymentMethodsResponse(in);
        }

        @Override
        public TripsPaymentMethodsResponse[] newArray(int size) {
            return new TripsPaymentMethodsResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<PaymentMethod> getPaymentMethodsResponse() {
        return paymentMethodsResponse;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public void setPaymentMethodsResponse(List<PaymentMethod> paymentMethodsResponse) {
        this.paymentMethodsResponse = paymentMethodsResponse;
    }
}
