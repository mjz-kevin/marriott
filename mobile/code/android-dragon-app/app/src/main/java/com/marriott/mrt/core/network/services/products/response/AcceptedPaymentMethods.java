package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by abarb345 on 1/17/17.
 */

public class AcceptedPaymentMethods extends GsonObject implements Parcelable {

    public static final String CODE_4_CC_DEPOSIT = "4.PMT";
    public static final String CODE_5_CC_GUARANTEE = "5.PMT";
    public static final String CODE_8_CC_DEPOSIT = "8.PMT";

    @SerializedName("type")
    private Type type;

    @SerializedName("asPayment")
    private Boolean asPayment;

    @SerializedName("asGuarantee")
    private Boolean asGuarantee;

    public AcceptedPaymentMethods() {
    }

    private AcceptedPaymentMethods(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        asPayment = (Boolean) in.readValue(Boolean.class.getClassLoader());
        asGuarantee = (Boolean) in.readValue(Boolean.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeValue(asPayment);
        dest.writeValue(asGuarantee);
    }

    public static final Creator<AcceptedPaymentMethods> CREATOR = new Creator<AcceptedPaymentMethods>() {
        @Override
        public AcceptedPaymentMethods createFromParcel(Parcel in) {
            return new AcceptedPaymentMethods(in);
        }

        @Override
        public AcceptedPaymentMethods[] newArray(int size) {
            return new AcceptedPaymentMethods[size];
        }
    };

    public Type getType() {
        return type;
    }

    public Boolean getAsPayment() {
        return asPayment;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setAsPayment(Boolean asPayment) {
        this.asPayment = asPayment;
    }

    public Boolean getAsGuarantee() {
        return asGuarantee;
    }
}
