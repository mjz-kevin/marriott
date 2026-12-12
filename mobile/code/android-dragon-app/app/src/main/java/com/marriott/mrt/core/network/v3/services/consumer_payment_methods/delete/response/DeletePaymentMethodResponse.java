package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.delete.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.marriott.mrt.core.network.response.NetworkResponse;

/**
 * Created by vjoy121 on 08/28/19.
 */
public class DeletePaymentMethodResponse extends NetworkResponse implements Parcelable {

    public DeletePaymentMethodResponse() {
    }

    protected DeletePaymentMethodResponse(Parcel in) {
        super(in);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
    }

    public static final Creator<DeletePaymentMethodResponse> CREATOR =
            new Creator<DeletePaymentMethodResponse>() {
                @Override
                public DeletePaymentMethodResponse createFromParcel(Parcel in) {
                    return new DeletePaymentMethodResponse(in);
                }

                @Override
                public DeletePaymentMethodResponse[] newArray(int size) {
                    return new DeletePaymentMethodResponse[size];
                }
            };
}