package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.display.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.PaymentMethod;

import java.util.ArrayList;
import java.util.List;

public class GetConsumerPaymentMethodsV3Response extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("paymentMethods")
    private List<PaymentMethod> paymentMethods = new ArrayList<>();

    public GetConsumerPaymentMethodsV3Response() {
    }

    protected GetConsumerPaymentMethodsV3Response(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        in.readList(paymentMethods, PaymentMethod.class.getClassLoader());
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
        dest.writeList(paymentMethods);
    }

    public static final Creator<GetConsumerPaymentMethodsV3Response> CREATOR = new Creator<GetConsumerPaymentMethodsV3Response>() {
        @Override
        public GetConsumerPaymentMethodsV3Response createFromParcel(Parcel in) {
            return new GetConsumerPaymentMethodsV3Response(in);
        }

        @Override
        public GetConsumerPaymentMethodsV3Response[] newArray(int size) {
            return new GetConsumerPaymentMethodsV3Response[size];
        }
    };

    public List<PaymentMethod> getPaymentMethods() {
        return paymentMethods;
    }
}
