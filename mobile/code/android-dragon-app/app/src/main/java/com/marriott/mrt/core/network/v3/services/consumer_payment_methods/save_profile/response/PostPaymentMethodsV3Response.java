package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.R;
import com.marriott.mrt.core.network.response.Message;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.PaymentMethod;
import com.marriott.mrt.core.util.ResourceProvider;
import com.marriott.mrt.core.util.StringConstants.APIErrorReasonConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by vjoy121 on 09/09/19.
 */
public class PostPaymentMethodsV3Response extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("paymentMethods")
    private List<PaymentMethod> paymentMethods = new ArrayList<>();

    public PostPaymentMethodsV3Response() {
    }

    protected PostPaymentMethodsV3Response(Parcel in) {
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

    public static final Creator<PostPaymentMethodsV3Response> CREATOR = new Creator<PostPaymentMethodsV3Response>() {
        @Override
        public PostPaymentMethodsV3Response createFromParcel(Parcel in) {
            return new PostPaymentMethodsV3Response(in);
        }

        @Override
        public PostPaymentMethodsV3Response[] newArray(int size) {
            return new PostPaymentMethodsV3Response[size];
        }
    };

    /**
     * Return customized string in the error case of adding duplicate card to profile
     */
    @Override
    public String getUserFailureMessage() {
        Message message = getUserFailureMessageObject();
        if (message != null && (
                StringUtils.equalsIgnoreCase(message.getCodedetails(), APIErrorReasonConstants.REASON_ADDED_DUPLICATE_CREDIT_CARD)
                        || StringUtils.equalsIgnoreCase(message.getCodedetails(), APIErrorReasonConstants.REASON_ADDED_DUPLICATE_CREDIT_CARD_FREEDOMPAY)
        )) {
            return ResourceProvider.getString(R.string.CREDIT_CARD_ERROR_DUPLICATE_CARD);
        }
        return super.getUserFailureMessage();
    }

    /**
     * Return customized string in the error case of adding duplicate card to profile
     */
    @Override
    public String getAppErrorMessage() {
        Message message = getUserFailureMessageObject();
        if (message != null && (
                StringUtils.equalsIgnoreCase(message.getCodedetails(), APIErrorReasonConstants.REASON_ADDED_DUPLICATE_CREDIT_CARD)
                        || StringUtils.equalsIgnoreCase(message.getCodedetails(), APIErrorReasonConstants.REASON_ADDED_DUPLICATE_CREDIT_CARD_FREEDOMPAY)
        )) {
            return ResourceProvider.getString(R.string.CREDIT_CARD_ERROR_DUPLICATE_CARD);
        }
        return super.getAppErrorMessage();
    }

    public List<PaymentMethod> getPaymentMethods() {
        return paymentMethods;
    }
}
