package com.marriott.mrt.core.network.services.trips.response.payment_methods;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.services.consumers.common.models.payment_methods.CreditCard;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 */
public class PaymentMethod extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("type")
    private Type type;

    @SerializedName("asPayment")
    private Boolean asPayment;

    @SerializedName("creditCards")
    private List<CreditCard> creditCards = new ArrayList<>();

    //  Default constructor.
    public PaymentMethod() {
    }

    protected PaymentMethod(Parcel in) {
        this.id = in.readString();
        this.href = in.readString();
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.asPayment = (Boolean) in.readValue(Boolean.class.getClassLoader());
        in.readList(creditCards, CreditCard.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(href);
        dest.writeParcelable(type, flags);
        dest.writeValue(asPayment);
        dest.writeList(creditCards);
    }

    public static final Creator<PaymentMethod> CREATOR = new Creator<PaymentMethod>() {
        @Override
        public PaymentMethod createFromParcel(Parcel in) {
            return new PaymentMethod(in);
        }

        @Override
        public PaymentMethod[] newArray(int size) {
            return new PaymentMethod[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Type getType() {
        return type;
    }

    public List<CreditCard> getCreditCardsResponse() {
        return creditCards;
    }

    public Boolean getAsPayment() {
        return asPayment;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setAsPayment(Boolean asPayment) {
        this.asPayment = asPayment;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setCreditCards(List<CreditCard> creditCards) {
        this.creditCards = creditCards;
    }
}
