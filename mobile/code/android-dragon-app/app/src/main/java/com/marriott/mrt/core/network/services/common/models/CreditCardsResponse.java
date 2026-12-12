package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.response.NetworkResponse;

/**
 * Response for the consumer payment methods GET /v3/consumers/{consumer-id}/payment-methods
 */
public class CreditCardsResponse extends NetworkResponse implements Parcelable {

    @SerializedName("number")
    private String number;

    @SerializedName("lastFourDigits")
    private String lastFourDigits;

    @SerializedName("expiryDate")
    private String expiryDate;

    @SerializedName("type")
    private Type type;

    @SerializedName("cardHolderName")
    private String cardHolderName;

    public CreditCardsResponse() {
    }

    protected CreditCardsResponse(Parcel in) {
        this.number = in.readString();
        this.lastFourDigits = in.readString();
        this.expiryDate = in.readString();
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.cardHolderName = in.readString();
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(number);
        dest.writeString(lastFourDigits);
        dest.writeString(expiryDate);
        dest.writeParcelable(type, flags);
        dest.writeString(cardHolderName);
    }

    public static final Creator<CreditCardsResponse> CREATOR = new Creator<CreditCardsResponse>() {
        @Override
        public CreditCardsResponse createFromParcel(Parcel in) {
            return new CreditCardsResponse(in);
        }

        @Override
        public CreditCardsResponse[] newArray(int size) {
            return new CreditCardsResponse[size];
        }
    };

    public String getNumber() {
        return number;
    }

    public String getLastFourDigits() {
        return lastFourDigits;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public Type getType() {
        return type;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }
}
