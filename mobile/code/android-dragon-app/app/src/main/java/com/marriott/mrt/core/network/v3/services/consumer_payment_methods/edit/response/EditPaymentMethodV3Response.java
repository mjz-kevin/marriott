package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.edit.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.PaymentMethod;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by vjoy121 on 08/28/19.
 */
public class EditPaymentMethodV3Response extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("paymentMethods")
    private List<PaymentMethod> paymentMethods = new ArrayList<>();

    public EditPaymentMethodV3Response() {
    }

    protected EditPaymentMethodV3Response(Parcel in) {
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

    public static final Creator<EditPaymentMethodV3Response> CREATOR = new Creator<EditPaymentMethodV3Response>() {
        @Override
        public EditPaymentMethodV3Response createFromParcel(Parcel in) {
            return new EditPaymentMethodV3Response(in);
        }

        @Override
        public EditPaymentMethodV3Response[] newArray(int size) {
            return new EditPaymentMethodV3Response[size];
        }
    };

    public List<PaymentMethod> getPaymentMethods() {
        return paymentMethods;
    }
}
