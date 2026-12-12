package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.Expiration;

/**
 * Response for the GET v3/payment-methods response (non-consumer)
 */
public class CreditCardV3Object extends GsonObject implements Parcelable {

    @SerializedName("number")
    private String number;

    @SerializedName("lastFourDigits")
    private String lastFourDigits;

    @Nullable
    @SerializedName("expiration")
    private Expiration expiration;

    @SerializedName("type")
    private Type type;

    @SerializedName("cardHolderName")
    private String cardHolderName;

    public CreditCardV3Object() {
    }

    protected CreditCardV3Object(Parcel in) {
        this.number = in.readString();
        this.lastFourDigits = in.readString();
        this.expiration = in.readParcelable(Expiration.class.getClassLoader());
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.cardHolderName = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(number);
        dest.writeString(lastFourDigits);
        dest.writeParcelable(expiration, flags);
        dest.writeParcelable(type, flags);
        dest.writeString(cardHolderName);
    }

    public static final Creator<CreditCardV3Object> CREATOR = new Creator<CreditCardV3Object>() {
        @Override
        public CreditCardV3Object createFromParcel(Parcel in) {
            return new CreditCardV3Object(in);
        }

        @Override
        public CreditCardV3Object[] newArray(int size) {
            return new CreditCardV3Object[size];
        }
    };

    public String getNumber() {
        return number;
    }

    public String getLastFourDigits() {
        return lastFourDigits;
    }

    @Nullable
    public Expiration getExpiration() {
        return expiration;
    }

    public Type getType() {
        return type;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }
}
